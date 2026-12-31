#!/usr/bin/env python3
"""Make the USB update bundle (revia-usb-update.zip) from the two signed release APKs and the update key.

    python3 scripts/usb_update.py --dashboard REVIA-API17.apk --hub REVIA-My-Apps-API17.apk \
        --key update-signing-key.pem --cert platform.x509.pem --out revia-usb-update.zip

The zip holds one folder, revia-update/, to unzip onto the top of a USB stick: manifest.txt (the release, the head unit
it is for, the APK signer and each app's versionCode / size / SHA-256 / file name), manifest.sig (RSA SHA-256 over
manifest.txt with the update key, via openssl), the APKs and a separately signed targets.bin for additional products. My Apps checks all of it before installing
(apps/hub/.../usb/UsbBundle.java has the format). Version numbers come from the app manifests in this tree, which
scripts/check_versions.py keeps equal to the release; the APKs must be the ones built from it.

The update key's private half is not in the repository (the release workflow takes it from the REVIA_OTA_KEY
secret); its public half is UsbUpdateKey.java. Never connects to a vehicle.
"""
import argparse
import base64
import hashlib
import json
import re
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APPS = (("io.reikop.revia.dashboard", "apps/dashboard/AndroidManifest.xml", "dashboard.apk"),
        ("io.reikop.revia.carplayhub", "apps/hub/AndroidManifest.xml", "hub.apk"))
PRODUCT, SDK = "jsn_kr", 17


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for block in iter(lambda: f.read(1 << 20), b""):
            h.update(block)
    return h.hexdigest()


def manifest_version(rel):
    text = (ROOT / rel).read_text(encoding="utf-8")
    code = re.search(r'android:versionCode="(\d+)"', text)
    name = re.search(r'android:versionName="([0-9]+\.[0-9]+\.[0-9]+)"', text)
    if not code or not name:
        raise SystemExit("no version in " + rel)
    return int(code.group(1)), name.group(1)


def cert_sha256(pem_path):
    text = Path(pem_path).read_text(encoding="ascii")
    body = re.search(r"-----BEGIN CERTIFICATE-----(.*?)-----END CERTIFICATE-----", text, re.S)
    if not body:
        raise SystemExit("not a PEM certificate: " + str(pem_path))
    return hashlib.sha256(base64.b64decode("".join(body.group(1).split()))).hexdigest()


def manifest_text(release, signer, apps, product=PRODUCT, sdk=SDK):
    lines = ["VNUSB1", "release=" + release, "product=" + product, "sdk=%d" % sdk, "signer=" + signer]
    for package, version, size, digest, name in apps:
        lines.append("app=%s,%d,%d,%s,%s" % (package, version, size, digest, name))
    return ("\n".join(lines) + "\n").encode("ascii")


def additional_targets():
    profiles = json.loads((ROOT / "docs/vehicles.json").read_text(encoding="utf-8"))
    targets = sorted({v["product"] for v in profiles if v.get("layout") in ("PD", "JS", "JFPE")})
    if not targets or PRODUCT in targets or any(not re.fullmatch(r"[a-z0-9_]{1,32}", x) for x in targets):
        raise ValueError("invalid update targets")
    # v1.1.0 readers still recognize the five original names. A v1.2+ reader also
    # checks D-Audio Plus and the automotive library before using this signed selector.
    selectors = ["revia_daudioplus_api17", "revia_koecn_api17"]
    if set(selectors).intersection(targets) or "koecn" in targets:
        raise ValueError("reserved update selector")
    return sorted(targets + selectors)


def sign(key, text):
    signed = subprocess.run(["openssl", "dgst", "-sha256", "-sign", str(key)], input=text,
                            stdout=subprocess.PIPE, check=True).stdout
    if len(signed) != 256:
        raise SystemExit("the update key must be RSA 2048")
    return signed


def build(dashboard, hub, key, cert, out, product=PRODUCT, sdk=SDK, include_targets=True):
    releases = set()
    apps = []
    for (package, rel, name), apk in zip(APPS, (dashboard, hub)):
        code, release = manifest_version(rel)
        releases.add(release)
        apps.append((package, code, Path(apk).stat().st_size, sha256(apk), name))
    if len(releases) != 1:
        raise SystemExit("the two apps have different releases: %s" % sorted(releases))
    release = releases.pop()
    text = manifest_text(release, cert_sha256(cert), apps, product, sdk)
    signature = sign(key, text)
    extension = None
    if product == PRODUCT and sdk == SDK and include_targets:
        # Keep the exact v1.0.0 JSN prefix and both APK offsets. Authorize the
        # extra products only for this manifest, including both APK digests.
        names = ",".join(additional_targets())
        payload = ("REVIA-TARGETS-1\n" + hashlib.sha256(text).hexdigest() + "\n" + names + "\n").encode("ascii")
        extension = sign(key, payload) + payload
        if len(extension) > 448:
            raise ValueError("target authorization exceeds the OTA range")
    out = Path(out)
    out.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(out, "w", zipfile.ZIP_STORED) as z:   # APKs are already compressed
        z.writestr("revia-update/manifest.txt", text)
        z.writestr("revia-update/manifest.sig", signature)
        z.write(dashboard, "revia-update/dashboard.apk")
        z.write(hub, "revia-update/hub.apk")
        if extension:
            z.writestr("revia-update/targets.bin", extension)
    return release, text


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--dashboard", type=Path, required=True)
    p.add_argument("--hub", type=Path, required=True)
    p.add_argument("--key", type=Path, required=True, help="the update key's private half (PEM)")
    p.add_argument("--cert", type=Path, required=True, help="the APK signing certificate (platform.x509.pem)")
    p.add_argument("--out", type=Path, required=True)
    p.add_argument("--product", default=PRODUCT, help=argparse.SUPPRESS)   # emulator tests only: the head unit is jsn_kr / API 17
    p.add_argument("--sdk", type=int, default=SDK, help=argparse.SUPPRESS)
    a = p.parse_args()
    release, text = build(a.dashboard, a.hub, a.key, a.cert, a.out, a.product, a.sdk)
    sys.stdout.write("revia-usb-update %s -> %s\n%s" % (release, a.out, text.decode("ascii")))


if __name__ == "__main__":
    main()
