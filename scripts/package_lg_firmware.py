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
    "345588": ("revia-lg-345588-upgrade.lgk", 1811654349, "b99bbf9193ca632f6b184fc5022c94fc9b5029a3ce0c80d82165b9e90cfd7d33"),
    "345945": ("revia-lg-345945-upgrade.lgk", 1220430577, "996b33a6b4790d12bb075dc397d8177b7805a6a8f0b895dc4dc608d3f6cf1ebb"),
    "345946": ("revia-lg-345946-upgrade.lgk", 1741294433, "023e7b209e38093deff9272fa72985ab3465c29f100ccc6bf9d14dc9ee045116"),
    "345947": ("revia-lg-345947-upgrade.lgk", 1206704697, "7a0d28628bc09dc01df6ee057175031860db54bbb6145d939e9ab3333cf3feb5"),
    "345948": ("revia-lg-345948-upgrade.lgk", 1741294433, "77a061a3337c8bac4019d1ab42508f79a64393b3c927ef74aa7fc5952d59615f"),
    "345949": ("revia-lg-345949-upgrade.lgk", 1206704697, "69a279bf245d42a7cb3f48015ddae37313e6c3ab164317d4a8e319ddaf73922e"),
    "345950": ("revia-lg-345950-upgrade.lgk", 1722419397, "7596eb53ca732cdd1ce3419de454684fccffaeccd5c16bcca7dcc55f95828c33"),
    "345951": ("revia-lg-345951-upgrade.lgk", 1198315669, "47e6b2b39a9b35a91b888df10f13963f5d28137f22fe0fb3baa663b0528d1fdf"),
    "345952": ("revia-lg-345952-upgrade.lgk", 1741294433, "a62decb9b4f959d5deeef65c1373b455b1bcaab5771e73ada066403f37b90bc8"),
    "345953": ("revia-lg-345953-upgrade.lgk", 1206704697, "8eb8809cbe545c210f0b284054e3222f32be4a3639d78c595b7374ae95fb8773"),
    "345954": ("revia-lg-345954-upgrade.lgk", 938446423, "8a81c4104a84c512c4946464abca428c7e9ffe0f45b7ae9ef5eb20d3c4b9de85"),
    "346347": ("revia-lg-346347-upgrade.lgk", 936783447, "0cb5d062a3044568dfe07bd45ffd598d2181d9319f85d47992e29f4f2b047819"),
    "346348": ("revia-lg-346348-upgrade.lgk", 942641179, "8d6710cc39b823d0defbfb60d4656649c28b77ae1304b50d34abe94810c47e02"),
    "346349": ("revia-lg-346349-upgrade.lgk", 968241803, "af4ea27711ef42f0ef0c399f3be143d9678680c6643091059b5041cab4671538"),
    "346350": ("revia-lg-346350-upgrade.lgk", 936333763, "01f298af46f59c78049043a7bcb47a3b736ef36ffb03bef6a1861d2a156a5d87"),
    "346351": ("revia-lg-346351-upgrade.lgk", 936333763, "6eefc28118a879d3b7c29df188074a723672a10e83fc1ad61ab76fcf3f04ce6f"),
}
FROM_BUILD = {
    "345588": "build/vehicle-work/sorento-um-uvo/safe-package/upgrade.lgk",
    "345945": "build/vehicle-work/sorento-um-standard/safe-package/upgrade.lgk",
    "345946": "build/vehicle-work/lg-groups/345946/safe-package/upgrade.lgk",
    "345947": "build/vehicle-work/lg-groups/345947/safe-package/upgrade.lgk",
    "345948": "build/vehicle-work/lg-groups/345948/safe-package/upgrade.lgk",
    "345949": "build/vehicle-work/lg-groups/345949/safe-package/upgrade.lgk",
    "345950": "build/vehicle-work/lg-groups/345950/safe-package/upgrade.lgk",
    "345951": "build/vehicle-work/lg-groups/345951/safe-package/upgrade.lgk",
    "345952": "build/vehicle-work/lg-groups/345952/safe-package/upgrade.lgk",
    "345953": "build/vehicle-work/lg-groups/345953/safe-package/upgrade.lgk",
    "345954": "build/vehicle-work/lg-groups/345954/safe-package/upgrade.lgk",
    "346347": "build/vehicle-work/lg-groups/346347/safe-package/upgrade.lgk",
    "346348": "build/vehicle-work/lg-groups/346348/safe-package/upgrade.lgk",
    "346349": "build/vehicle-work/lg-groups/346349/safe-package/upgrade.lgk",
    "346350": "build/vehicle-work/lg-groups/346350/safe-package/upgrade.lgk",
    "346351": "build/vehicle-work/lg-groups/346351/safe-package/upgrade.lgk",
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
