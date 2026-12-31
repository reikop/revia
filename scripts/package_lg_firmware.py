#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# PolyForm Strict License 1.0.0 and ADDITIONAL_PERMISSION.md: see LICENSE / ADDITIONAL_PERMISSION.md.
"""Stage the 16 verified Korean LG minimal firmware images as release assets.

The images are large; prepared files stay under build/ and are not committed.
Nothing here connects to a vehicle. The full model list and procedure are in
docs/LG_FIRMWARE.md.
"""
import argparse
import hashlib
import os
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
VARIANTS = {
    "345588": ("revia-lg-345588-upgrade.lgk", 1811654349, "adecc41bfa30c8f76f15dfcfd1583cd6701fde7f53de6250e95ad56c25936e87"),
    "345945": ("revia-lg-345945-upgrade.lgk", 1220430577, "bb5aea7605efbcf15a87b364019afe29ca00c862b743447c4859ecab9d191301"),
    "345946": ("revia-lg-345946-upgrade.lgk", 1741294433, "9ca53293df3bc2cd4ab6631578ea1f5fadfa02491acacdd86c49e7f9144faba3"),
    "345947": ("revia-lg-345947-upgrade.lgk", 1206704697, "571593a813a066854fe35a990c00b28bd1cb841c2eaffc93cbdc9674c65e237c"),
    "345948": ("revia-lg-345948-upgrade.lgk", 1741294433, "9e51b6f645744c6f12e04cfd54e32273bb775c2a5aa0842dcf2b3e39fc71a0ec"),
    "345949": ("revia-lg-345949-upgrade.lgk", 1206704697, "445af9b30535732885b105c9417be8f2d69b2d17abd3083c25dbe2c982d56014"),
    "345950": ("revia-lg-345950-upgrade.lgk", 1722419397, "5facef445e2e8fdb4fd9c06b1e022aae9cec9b4eeb0a6cbcce0b9c411f30a805"),
    "345951": ("revia-lg-345951-upgrade.lgk", 1198315669, "5817500f15275435b669237fb4ac6fd140bced21582a5f174fc9dfbf90bdb118"),
    "345952": ("revia-lg-345952-upgrade.lgk", 1741294433, "436ff3e1e0d9332f70b086a0f08b2f943561184d8b3e935af6c4998e204f380c"),
    "345953": ("revia-lg-345953-upgrade.lgk", 1206704697, "f9635c6a614512d3ee27ede4d6cd713c9a83b4d7d5c38586c185af5899d851b2"),
    "345954": ("revia-lg-345954-upgrade.lgk", 938446423, "857b474d1ec0d9ba85040de895791d5fd086a3cd2f8d49100e9727ce1e958c41"),
    "346347": ("revia-lg-346347-upgrade.lgk", 936783447, "9085000ade5a249fbab2e10e575523794c7ae0f2798b051c6356912c073c2da2"),
    "346348": ("revia-lg-346348-upgrade.lgk", 942641179, "2d7784da00626921fa7ea6fbe5800faf906b5c48dc1d03c944c7882926b8a039"),
    "346349": ("revia-lg-346349-upgrade.lgk", 968241803, "1320093a4c58bab001d070138fc6b501401929e642f711a14608941268c1680c"),
    "346350": ("revia-lg-346350-upgrade.lgk", 936333763, "f2b1d94129cdf4834b30038a1d231df44667b32e089cb73362e7800edf58aee7"),
    "346351": ("revia-lg-346351-upgrade.lgk", 936333763, "2a34cf03fad6ff87eb252e38dffa4adf26fcafd2f28440e817542b56fc89f264"),
}
FROM_BUILD = {
    "345588": "build/lg-release/revia-lg-345588-upgrade.lgk",
    "345945": "build/lg-release/revia-lg-345945-upgrade.lgk",
    "345946": "build/lg-release/revia-lg-345946-upgrade.lgk",
    "345947": "build/lg-release/revia-lg-345947-upgrade.lgk",
    "345948": "build/lg-release/revia-lg-345948-upgrade.lgk",
    "345949": "build/lg-release/revia-lg-345949-upgrade.lgk",
    "345950": "build/lg-release/revia-lg-345950-upgrade.lgk",
    "345951": "build/lg-release/revia-lg-345951-upgrade.lgk",
    "345952": "build/lg-release/revia-lg-345952-upgrade.lgk",
    "345953": "build/lg-release/revia-lg-345953-upgrade.lgk",
    "345954": "build/lg-release/revia-lg-345954-upgrade.lgk",
    "346347": "build/lg-release/revia-lg-346347-upgrade.lgk",
    "346348": "build/lg-release/revia-lg-346348-upgrade.lgk",
    "346349": "build/lg-release/revia-lg-346349-upgrade.lgk",
    "346350": "build/lg-release/revia-lg-346350-upgrade.lgk",
    "346351": "build/lg-release/revia-lg-346351-upgrade.lgk",
}


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for block in iter(lambda: f.read(4 << 20), b""):
            h.update(block)
    return h.hexdigest()


def check(path, pid):
    name, size, digest = VARIANTS[pid]
    p = Path(path)
    if not p.is_file():
        raise SystemExit("missing %s image: %s" % (pid, p))
    if p.stat().st_size != size:
        raise SystemExit("%s size mismatch: %d != %d" % (pid, p.stat().st_size, size))
    got = sha256(p)
    if got != digest:
        raise SystemExit("%s SHA-256 mismatch: %s != %s" % (pid, got, digest))
    return name, p


def stage(pid, source, out):
    name, src = check(source, pid)
    out = Path(out)
    out.mkdir(parents=True, exist_ok=True)
    dst = out / name
    if dst.exists():
        if dst.stat().st_ino == src.stat().st_ino:
            return dst
        dst.unlink()
    try:
        os.link(src, dst)
    except OSError:
        shutil.copyfile(src, dst)
    if sha256(dst) != VARIANTS[pid][2]:
        raise SystemExit("staged copy mismatch: " + str(dst))
    return dst


def update_sums(path, entries):
    path = Path(path)
    lines = []
    names = {n for n, _ in entries}
    if path.exists():
        for line in path.read_text(encoding="utf-8").splitlines():
            parts = line.split()
            if len(parts) == 2 and parts[1] not in names:
                lines.append(line)
    for name, digest in entries:
        lines.append("%s  %s" % (digest, name))
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def main(argv=None):
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--source", action="append", default=[], metavar="PACKAGE_ID=PATH",
                   help="prepared upgrade.lgk for one package ID (repeat for all 16)")
    p.add_argument("--from-build", action="store_true", help="use the local build/vehicle-work outputs")
    p.add_argument("--tools", type=Path, help="directory containing the Windows/macOS USB tool ZIPs")
    p.add_argument("--out", type=Path, required=True)
    p.add_argument("--sums", type=Path, help="optional SHA256SUMS.txt to update")
    a = p.parse_args(argv)
    sources = dict(FROM_BUILD) if a.from_build else {}
    for item in a.source:
        if "=" not in item:
            raise SystemExit("--source must be PACKAGE_ID=PATH: " + item)
        pid, path = item.split("=", 1)
        sources[pid] = path
    missing = [pid for pid in VARIANTS if pid not in sources]
    if missing:
        raise SystemExit("missing sources for package IDs: " + ", ".join(missing) + " (use --from-build or --source)")
    entries = []
    for pid in sorted(VARIANTS, key=int):
        dst = stage(pid, sources[pid], a.out)
        entries.append((dst.name, VARIANTS[pid][2]))
        print(dst)
    if a.tools:
        for name in ("revia-usb-tool-windows.zip", "revia-usb-tool-mac.zip"):
            src = a.tools / name
            if not src.is_file():
                raise SystemExit("missing tool archive: " + str(src))
            dst = a.out / name
            if not dst.exists() or dst.stat().st_ino != src.stat().st_ino:
                if dst.exists():
                    dst.unlink()
                try:
                    os.link(src, dst)
                except OSError:
                    shutil.copyfile(src, dst)
            entries.append((name, sha256(dst)))
            print(dst)
    if a.sums:
        update_sums(a.sums, entries)
        print(a.sums)
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except OSError as error:
        print("FAIL: " + str(error), file=sys.stderr)
        sys.exit(1)
