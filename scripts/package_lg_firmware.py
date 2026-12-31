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
    "345588": ("revia-lg-345588-upgrade.lgk", 1811654349, "1c5fe787304901fdedfa1a6ccc3cea137cb5b44d76ba5f4d44c4339b178534d9"),
    "345945": ("revia-lg-345945-upgrade.lgk", 1220430577, "be3f286139e89b60d5bcdf5abf1532ba05065b036aa561dfc0b0496e78038adc"),
    "345946": ("revia-lg-345946-upgrade.lgk", 1741294433, "d6973efbdb0a144c7dafefcfc8f5c82206be334361950155bfba68ca8dcc4a55"),
    "345947": ("revia-lg-345947-upgrade.lgk", 1206704697, "e6769ab26c3356b91a4a204e97c900792378b5fdb6462e214d4d70de45b31b5c"),
    "345948": ("revia-lg-345948-upgrade.lgk", 1741294433, "d16adc370b22b6a2a6f6ab6df5f753429c21c5c537ee28f0917b2403958206c2"),
    "345949": ("revia-lg-345949-upgrade.lgk", 1206704697, "0c51ea084cc462b1c37eaf69ceeba883cc9eba7f74abf96e9e1f8b8078c04ac7"),
    "345950": ("revia-lg-345950-upgrade.lgk", 1722419397, "5d6d00bdc0f3082858bf8e18e52b5615864f4328e5776777d1d305f7084ff6fc"),
    "345951": ("revia-lg-345951-upgrade.lgk", 1198315669, "341883cac35f7613832a859670fe364a11289d2d1b64ab5fb6c308ea35830edb"),
    "345952": ("revia-lg-345952-upgrade.lgk", 1741294433, "b5942aee0efc2a1ec37e7401461672eb4e9342722106a8e3989370aafa7502e9"),
    "345953": ("revia-lg-345953-upgrade.lgk", 1206704697, "bdf9062aa79833a0eaefcbb4318f5e81d4caf23675fb3d7042e98e6452db6dfe"),
    "345954": ("revia-lg-345954-upgrade.lgk", 938446423, "ffe7ff3de6b70edda210bb075eb13795f16483298c566992be2de2b2b27d318e"),
    "346347": ("revia-lg-346347-upgrade.lgk", 936783447, "14a1b5337372d5fbf6fb6e1ad7ac7015e9cd1042aac827d29b372a90e498d9f5"),
    "346348": ("revia-lg-346348-upgrade.lgk", 942641179, "7fa8e21a42cd1156f052730ac8b0e3ad4cf873131bf1bf1f31ddd567311339f4"),
    "346349": ("revia-lg-346349-upgrade.lgk", 968241803, "2cc4e0e905fddd6ec58aef50740d82874f189419dff686f0997d5315a0c9eef5"),
    "346350": ("revia-lg-346350-upgrade.lgk", 936333763, "eb8ab09b43c33eec8bda54efca46bab39b1911ef58d7ac171631af1ece14d70f"),
    "346351": ("revia-lg-346351-upgrade.lgk", 936333763, "a8845a4964ad30704677afd1820b8f7d3edb15811b659e7c1071d7bf8ef3391f"),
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
