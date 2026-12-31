#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# PolyForm Strict License 1.0.0 and ADDITIONAL_PERMISSION.md: see LICENSE / ADDITIONAL_PERMISSION.md.
"""Replace the two REVIA APKs inside one or more existing Korean LG upgrade.lgk images.

The base images are the released LG test images; this keeps the partition table,
system files, first-run entry script and reviasu helper intact, replaces only
/app/REVIA-API17.apk and /app/REVIA-My-Apps-API17.apk, and re-encrypts the LGK
container with its original key material and FNV slot. The APK versions are the
ones in the current source tree and the supplied APKs must match them.

Never connects to a vehicle. The base image is not modified unless --base and
--out name the same file; in that case the replacement is atomic after verify.
"""
import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(Path(__file__).resolve().parent))
import apk_info  # noqa: E402
import check_versions  # noqa: E402

APKS = {
    "dashboard": ("io.reikop.revia.dashboard", "/app/REVIA-API17.apk", "REVIA-API17.apk"),
    "hub": ("io.reikop.revia.carplayhub", "/app/REVIA-My-Apps-API17.apk", "REVIA-My-Apps-API17.apk"),
}
CRYPT = Path(__file__).resolve().parent / "lgk_crypt.mjs"
BOOTSTRAP = "/etc/install-recovery.sh"
ROOT_HELPER = "/bin/reviasu"


def run(argv, *, check=True):
    p = subprocess.run([str(x) for x in argv], stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, errors="replace")
    if check and p.returncode != 0:
        raise RuntimeError("command failed (%s):\n%s\n%s" % (" ".join(map(str, argv)), p.stdout, p.stderr))
    return p


def tool(name, env_name=None):
    candidates = []
    if env_name and os.environ.get(env_name):
        candidates.append(os.environ[env_name])
    path = shutil.which(name)
    if path:
        candidates.append(path)
    if name in ("debugfs", "dumpe2fs", "e2fsck"):
        candidates.append("/opt/homebrew/opt/e2fsprogs/sbin/" + name)
        candidates.append("/usr/sbin/" + name)
        candidates.append("/sbin/" + name)
    for c in candidates:
        if c and Path(c).is_file() and os.access(c, os.X_OK):
            return c
    raise SystemExit("missing required tool: " + name)


def sha256_file(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for b in iter(lambda: f.read(4 << 20), b""):
            h.update(b)
    return h.hexdigest()


def apk_metadata(label, path, expected_version):
    package, manifest_path, _ = APKS[label]
    p = Path(path)
    if not p.is_file() or p.read_bytes()[:2] != b"PK":
        raise SystemExit("missing or invalid APK for %s: %s" % (label, p))
    info = apk_info.manifest(p)
    if info.get("package") != package:
        raise SystemExit("%s APK package is %s, expected %s" % (label, info.get("package"), package))
    if info.get("versionName") != expected_version:
        raise SystemExit("%s APK version is %s, expected current source version %s" % (label, info.get("versionName"), expected_version))
    if not str(info.get("versionCode", "")).isdigit():
        raise SystemExit("%s APK has invalid versionCode %r" % (label, info.get("versionCode")))
    # API 17 system APKs need the v1 JAR signature; the build signer is public.
    import zipfile
    with zipfile.ZipFile(p) as z:
        names = z.namelist()
        if z.testzip() is not None:
            raise SystemExit("%s APK ZIP CRC failure" % label)
        if not any(re.fullmatch(r"META-INF/[^/]+\.RSA", n) for n in names):
            raise SystemExit("%s APK lacks a v1 RSA signature" % label)
        if "AndroidManifest.xml" not in names:
            raise SystemExit("%s APK lacks AndroidManifest.xml" % label)
    return {
        "package": package,
        "versionCode": int(info["versionCode"]),
        "versionName": info["versionName"],
        "bytes": p.stat().st_size,
        "sha256": sha256_file(p),
    }


def parse_lgk_images(decrypted_path):
    size = os.path.getsize(decrypted_path)
    with open(decrypted_path, "rb") as f:
        if f.read(7) != b"UPGRADE":
            raise SystemExit("decrypted LGK body does not start with UPGRADE")
    images = []
    off = 0x191
    with open(decrypted_path, "rb") as f:
        while off + 14 <= size - 32:
            f.seek(off)
            hdr = f.read(14)
            tag = hdr[:4]
            if len(hdr) != 14 or not all(0x20 <= c < 0x7f for c in tag):
                break
            body_size = int.from_bytes(hdr[10:14], "little")
            if body_size == 0 or off + 14 + body_size > size:
                raise SystemExit("invalid LGK image entry %r at 0x%x" % (tag, off))
            images.append({"tag": tag.decode("ascii"), "body_off": off + 14, "body_size": body_size})
            off += 14 + body_size
    if off != size - 32:
        raise SystemExit("LGK image table end does not match decrypted body end")
    tags = [x["tag"] for x in images]
    if tags[:6] != ["RECO", "BOOT", "BIMG", "SYST", "SNAP", "SSNP"]:
        raise SystemExit("unexpected LGK image table: %r" % tags)
    return images


def check_trailing_hash(path):
    size = os.path.getsize(path)
    if size <= 32:
        raise SystemExit("image too small: " + str(path))
    h = hashlib.sha256()
    with open(path, "rb") as f:
        rem = size - 32
        while rem:
            b = f.read(min(4 << 20, rem))
            if not b:
                raise SystemExit("unexpected EOF: " + str(path))
            h.update(b)
            rem -= len(b)
        tail = f.read(32)
    if h.digest() != tail:
        raise SystemExit("trailing SHA-256 mismatch: " + str(path))


def edit_ext4(syst_with_hash, apps, label_paths, temp_dir):
    debugfs = tool("debugfs")
    dumpe2fs = tool("dumpe2fs")
    e2fsck = tool("e2fsck")
    orig_size = os.path.getsize(syst_with_hash)
    if orig_size <= 32:
        raise SystemExit("SYST image too small")
    ext4 = Path(temp_dir) / "SYST.ext4"
    with open(syst_with_hash, "rb") as src, open(ext4, "wb") as dst:
        remaining = orig_size - 32
        h = hashlib.sha256()
        while remaining:
            b = src.read(min(4 << 20, remaining))
            if not b:
                raise SystemExit("unexpected EOF copying SYST")
            dst.write(b)
            h.update(b)
            remaining -= len(b)
        if h.digest() != src.read(32):
            raise SystemExit("SYST trailing SHA-256 mismatch before edit")
    head = run([dumpe2fs, "-h", ext4]).stdout
    blocks = int(re.search(r"Block count:\s+(\d+)", head).group(1))
    free = int(re.search(r"Free blocks:\s+(\d+)", head).group(1))
    block_size = int(re.search(r"Block size:\s+(\d+)", head).group(1))
    if os.path.getsize(ext4) != blocks * block_size:
        raise SystemExit("SYST ext4 size mismatch")
    # A stock image has no REVIA APKs; the released LG test images do. Remove
    # the old files first so their blocks are available for the replacements.
    total_new = sum(Path(p).stat().st_size for p in apps.values())
    for label in APKS:
        target = label_paths[label]
        st = run([debugfs, "-R", "stat " + target, ext4], check=False)
        text = st.stdout + st.stderr
        if "File not found" not in text:
            if "Type: regular" not in st.stdout:
                raise SystemExit("existing %s is not a regular file" % target)
            run([debugfs, "-w", "-R", "rm " + target, ext4])
    # Re-read free space after removing old APKs.
    head = run([dumpe2fs, "-h", ext4]).stdout
    free = int(re.search(r"Free blocks:\s+(\d+)", head).group(1))
    if free * block_size < total_new + 1024 * 1024:
        raise SystemExit("not enough free space in SYST image: free=%d need=%d" % (free * block_size, total_new))
    copied = []
    try:
        for label, src in apps.items():
            target = label_paths[label]
            tmp_apk = Path(temp_dir) / APKS[label][2]
            shutil.copyfile(src, tmp_apk)
            run([debugfs, "-w", "-R", "write %s %s" % (tmp_apk, target), ext4])
            for field, value in (("mode", "0100644"), ("uid", "0"), ("gid", "0")):
                run([debugfs, "-w", "-R", "sif %s %s %s" % (target, field, value), ext4])
            stat = run([debugfs, "-R", "stat " + target, ext4]).stdout
            if "Mode:  0644" not in stat or "User:     0   Group:     0" not in stat:
                raise SystemExit("debugfs metadata verification failed for " + label)
            check = Path(temp_dir) / (label + ".readback.apk")
            run([debugfs, "-R", "dump %s %s" % (target, check), ext4])
            if sha256_file(check) != sha256_file(src):
                raise SystemExit("debugfs readback mismatch for " + label)
            check.unlink()
            copied.append({"label": label, "path": target, "bytes": Path(src).stat().st_size, "sha256": sha256_file(src)})
        # Keep the existing first-run entry and root helper; never overwrite them.
        for path in (BOOTSTRAP, ROOT_HELPER):
            run([debugfs, "-R", "stat " + path, ext4])
        fsck = run([e2fsck, "-fn", ext4], check=False)
        if fsck.returncode != 0:
            raise SystemExit("e2fsck failed:\n" + fsck.stdout + "\n" + fsck.stderr)
        new_tail = hashlib.sha256()
        with open(ext4, "rb") as f:
            for b in iter(lambda: f.read(4 << 20), b""):
                new_tail.update(b)
        new_syst = Path(temp_dir) / "SYST.new.bin"
        with open(new_syst, "wb") as out, open(ext4, "rb") as f:
            for b in iter(lambda: f.read(4 << 20), b""):
                out.write(b)
            out.write(new_tail.digest())
        if os.path.getsize(new_syst) != orig_size:
            raise SystemExit("new SYST image size changed unexpectedly")
        return new_syst, copied
    finally:
        for p in temp_dir.glob("*.readback.apk"):
            p.unlink(missing_ok=True)


def refresh(base, out, dashboard, hub, expected_version):
    node = tool("node", "NODE")
    apks = {"dashboard": Path(dashboard), "hub": Path(hub)}
    meta = {label: apk_metadata(label, path, expected_version) for label, path in apks.items()}
    base = Path(base).resolve()
    out = Path(out).resolve()
    if not base.is_file():
        raise SystemExit("missing base image: " + str(base))
    base_sha = sha256_file(base)
    out.parent.mkdir(parents=True, exist_ok=True)
    tmp_dir = Path(tempfile.mkdtemp(prefix="revia-lg-", dir=str(out.parent)))
    try:
        dec = tmp_dir / "base.decrypted"
        run([node, CRYPT, "decrypt", base, dec])
        check_trailing_hash(dec)
        images = parse_lgk_images(dec)
        syst = next((x for x in images if x["tag"] == "SYST"), None)
        if syst is None:
            raise SystemExit("base LGK has no SYST image")
        syst_path = tmp_dir / "SYST.original.bin"
        with open(dec, "rb") as f, open(syst_path, "wb") as o:
            f.seek(syst["body_off"])
            remaining = syst["body_size"]
            while remaining:
                b = f.read(min(4 << 20, remaining))
                if not b:
                    raise SystemExit("unexpected EOF extracting SYST")
                o.write(b)
                remaining -= len(b)
        check_trailing_hash(syst_path)
        label_paths = {label: spec[1] for label, spec in APKS.items()}
        new_syst, copied = edit_ext4(syst_path, apks, label_paths, tmp_dir)
        with open(dec, "r+b") as f:
            f.seek(syst["body_off"])
            with open(new_syst, "rb") as src:
                for b in iter(lambda: src.read(4 << 20), b""):
                    f.write(b)
            f.flush()
            h = hashlib.sha256()
            f.seek(0)
            remaining = os.path.getsize(dec) - 32
            while remaining:
                b = f.read(min(4 << 20, remaining))
                if not b:
                    raise SystemExit("unexpected EOF rehashing decrypted LGK")
                h.update(b)
                remaining -= len(b)
            f.seek(-32, os.SEEK_END)
            f.write(h.digest())
        new_dec_sha = sha256_file(dec)
        tmp_out = tmp_dir / "out.lgk"
        run([node, CRYPT, "encrypt", dec, base, tmp_out])
        verify = run([node, CRYPT, "verify", tmp_out, new_dec_sha])
        if tmp_out.stat().st_size != base.stat().st_size:
            raise SystemExit("output LGK size differs from base")
        # Verify the output can be parsed and has the same image table.
        dec_check = tmp_dir / "check.decrypted"
        run([node, CRYPT, "decrypt", tmp_out, dec_check])
        if parse_lgk_images(dec_check) != images:
            raise SystemExit("output LGK image table changed")
        check_trailing_hash(dec_check)
        out_sha = sha256_file(tmp_out)
        os.replace(tmp_out, out)
        return {
            "ok": True,
            "base": {"path": str(base), "bytes": base.stat().st_size, "sha256": base_sha},
            "output": {"path": str(out), "bytes": out.stat().st_size, "sha256": out_sha},
            "apps": meta,
            "embedded": copied,
            "lguVerify": json.loads(verify.stdout),
            "decryptedSha256": new_dec_sha,
        }
    finally:
        shutil.rmtree(tmp_dir, ignore_errors=True)


def source_version():
    found = check_versions.versions()
    names = set(found.values())
    if len(names) != 1 or None in names:
        raise SystemExit("versions differ or missing: %r" % found)
    v = names.pop()
    if not re.fullmatch(r"\d+\.\d+\.\d+", v):
        raise SystemExit("invalid source version: %r" % v)
    return v


def main(argv=None):
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--base", type=Path, help="existing REVIA LG .lgk image")
    p.add_argument("--out", type=Path, help="output .lgk (may equal --base for atomic replacement)")
    p.add_argument("--base-dir", type=Path, help="directory of revia-lg-*-upgrade.lgk base images")
    p.add_argument("--out-dir", type=Path, help="directory for refreshed images")
    p.add_argument("--dashboard", type=Path, required=True)
    p.add_argument("--hub", type=Path, required=True)
    p.add_argument("--version", help="expected app version (default: current source tree)")
    p.add_argument("--receipt", type=Path, help="write the JSON receipt here")
    a = p.parse_args(argv)
    version = a.version or source_version()
    if a.base_dir or a.out_dir:
        if not a.base_dir or not a.out_dir or a.base or a.out:
            p.error("use either --base/--out or --base-dir/--out-dir")
        files = sorted(a.base_dir.glob("revia-lg-*-upgrade.lgk"))
        if not files:
            raise SystemExit("no revia-lg-*-upgrade.lgk in " + str(a.base_dir))
        results = []
        for base in files:
            out = a.out_dir / base.name
            r = refresh(base, out, a.dashboard, a.hub, version)
            results.append(r)
            print(json.dumps(r, ensure_ascii=False), flush=True)
        if a.receipt:
            a.receipt.write_text(json.dumps(results, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        return 0
    if not a.base or not a.out:
        p.error("--base and --out, or --base-dir and --out-dir, are required")
    r = refresh(a.base, a.out, a.dashboard, a.hub, version)
    if a.receipt:
        a.receipt.write_text(json.dumps(r, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(r, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (OSError, RuntimeError, ValueError, KeyError) as error:
        print("FAIL: " + str(error), file=sys.stderr)
        sys.exit(1)
