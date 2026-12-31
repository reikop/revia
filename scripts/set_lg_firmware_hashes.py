#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# PolyForm Strict License 1.0.0 and ADDITIONAL_PERMISSION.md: see LICENSE / ADDITIONAL_PERMISSION.md.
"""Update the checked-in LG image sizes/hashes after refreshing the 16 images.

Accepts a receipt list from scripts/refresh_lg_firmware.py, a JSON mapping of
asset names to {bytes, sha256}, or a directory containing the 16 refreshed
revia-lg-<package>-upgrade.lgk files. It updates the USB tool catalog, the
staging verifier and the Korean/English LG firmware tables. Never connects to a
vehicle."""
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def sha256(path):
    import hashlib
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for b in iter(lambda: f.read(4 << 20), b""):
            h.update(b)
    return h.hexdigest()


def load_images(a):
    images = {}
    if a.images:
        for p in sorted(a.images.glob("revia-lg-*-upgrade.lgk")):
            m = re.fullmatch(r"revia-lg-(\d+)-upgrade\.lgk", p.name)
            if not m:
                continue
            images[p.name] = {"pid": m.group(1), "bytes": p.stat().st_size, "sha256": sha256(p)}
    if a.manifest:
        data = json.loads(Path(a.manifest).read_text(encoding="utf-8"))
        if isinstance(data, list):
            for r in data:
                out = r.get("output", r)
                p = out.get("path", "")
                name = Path(p).name
                m = re.fullmatch(r"revia-lg-(\d+)-upgrade\.lgk", name)
                if not m:
                    raise SystemExit("unexpected image name in manifest: " + name)
                images[name] = {"pid": m.group(1), "bytes": int(out["bytes"]), "sha256": str(out["sha256"]).lower()}
        elif isinstance(data, dict):
            for name, info in data.items():
                m = re.fullmatch(r"revia-lg-(\d+)-upgrade\.lgk", name)
                if not m:
                    raise SystemExit("unexpected image name in manifest: " + name)
                images[name] = {"pid": m.group(1), "bytes": int(info["bytes"]), "sha256": str(info["sha256"]).lower()}
        else:
            raise SystemExit("unsupported manifest format")
    if not images:
        raise SystemExit("provide --images DIR or --manifest FILE")
    for name, info in images.items():
        if not re.fullmatch(r"[0-9a-f]{64}", info["sha256"]):
            raise SystemExit("invalid SHA-256 for " + name)
    return images


def update(path, images, label):
    original = path.read_text(encoding="utf-8")
    text = original
    if path.name == "firmware.go":
        for name, info in images.items():
            pid = info["pid"]
            pat = re.compile(
                r'(Kind:\s*"' + re.escape(pid) + r'",.*?Asset:\s*"' + re.escape(name) +
                r'",.*?Bytes:\s*)\d+(,\s*\n\s*SHA256:\s*")[0-9a-fA-F]{64}(")', re.S)
            text, n = pat.subn(lambda m: m.group(1) + str(info["bytes"]) + m.group(2) + info["sha256"] + m.group(3), text)
            if n != 1:
                raise SystemExit("%s: expected one firmware.go entry for %s, got %d" % (label, pid, n))
    elif path.name == "package_lg_firmware.py":
        for name, info in images.items():
            pid = info["pid"]
            pat = re.compile(r'("' + re.escape(pid) + r'":\s*\(\s*"' + re.escape(name) +
                             r'",\s*)\d+(,\s*")[0-9a-fA-F]{64}(")')
            text, n = pat.subn(lambda m: m.group(1) + str(info["bytes"]) + m.group(2) + info["sha256"] + m.group(3), text)
            if n != 1:
                raise SystemExit("%s: expected one package_lg_firmware entry for %s, got %d" % (label, pid, n))
    elif path.name == "LG_FIRMWARE.md":
        for name, info in images.items():
            pat = re.compile(r'(\|\s*`' + re.escape(name) + r'`\s*\|\s*)[0-9,]+(\s*\|\s*`)([0-9a-fA-F]{64})(`\s*\|)')
            text, n = pat.subn(lambda m: m.group(1) + format(info["bytes"], ",") + m.group(2) + info["sha256"] + m.group(4), text)
            if n != 1:
                raise SystemExit("%s: expected one LG_FIRMWARE.md row for %s, got %d" % (label, name, n))
    else:
        raise SystemExit("unsupported target: " + str(path))
    if text != original:
        path.write_text(text, encoding="utf-8")
        print("updated", path.relative_to(ROOT))
    else:
        print("unchanged", path.relative_to(ROOT))


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--images", type=Path, help="directory containing revia-lg-*-upgrade.lgk")
    p.add_argument("--manifest", type=Path, help="refresh receipts JSON or asset mapping")
    p.add_argument("--firmware-go", type=Path, default=ROOT / "installer/usb-tool/firmware/firmware.go")
    p.add_argument("--package-script", type=Path, default=ROOT / "scripts/package_lg_firmware.py")
    p.add_argument("--docs", type=Path, default=ROOT / "docs/LG_FIRMWARE.md")
    a = p.parse_args()
    images = load_images(a)
    # The catalog tables are fixed to these 16 packages; require a complete set
    # unless the caller is updating only a subset whose files already exist.
    expected = 16
    if len(images) != expected:
        raise SystemExit("expected %d LG images, got %d" % (expected, len(images)))
    update(a.firmware_go, images, "firmware.go")
    update(a.package_script, images, "package_lg_firmware.py")
    update(a.docs, images, "LG_FIRMWARE.md")
    return 0


if __name__ == "__main__":
    sys.exit(main())
