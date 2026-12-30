#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""로컬 마이컴 전체 파일의 크기와 SHA-256을 비교한다. 차량 호환성은 판정하지 않는다."""
import argparse
import csv
import hashlib
from pathlib import Path
import re

BASE = Path(__file__).resolve().parents[1] / "docs/compatibility/signals"
SCOPES = ("standalone", "partition", "mico-block")
BLOCK_BYTES = 2 * 1024 * 1024


def registry(base=BASE):
    records = {}
    with (base / "micom-hashes.csv").open(encoding="utf-8-sig", newline="") as f:
        for row in csv.DictReader(f):
            scope, digest = row["scope"], row["sha256"]
            # Some early full-partition records have a digest but no recorded size.
            size = None if scope == "partition" and not row["bytes"] else int(row["bytes"])
            key = scope, size, digest
            if (scope not in SCOPES or (size is not None and size <= 0) or key in records
                    or (scope == "mico-block" and size != BLOCK_BYTES)
                    or not re.fullmatch("[0-9a-f]{64}", digest)
                    or not re.fullmatch("[a-z0-9-]+", row["evidence"]) or not row["variant"]):
                raise ValueError(f"micom-hashes.csv 오류 {row}")
            records[key] = (base / "evidence" / row["evidence"] / "README.md", row["variant"])
    return records


def compare(paths, scope="standalone", base=BASE):
    if scope not in SCOPES:
        raise ValueError(scope)
    known = registry(base)
    first = {}
    for path in paths:
        if path.suffix.lower() != ".bin" or not path.is_file():
            raise ValueError(f"전체 마이컴 .bin 파일이 필요합니다. {path}")
        if scope != "partition" and "_mico_" in path.name.lower():
            raise ValueError(f"전체 MICO 파티션에는 --partition을 지정하세요. {path}")
        sha = hashlib.sha256()
        size = 0
        with path.open("rb") as f:
            for chunk in iter(lambda: f.read(1024 * 1024), b""):
                sha.update(chunk)
                size += len(chunk)
        if not size:
            raise ValueError(f"빈 파일 {path}")
        if scope == "mico-block" and size != BLOCK_BYTES:
            raise ValueError(f"머리글을 제외한 MICO 2 MiB 블록 전체가 필요합니다. {path}")
        digest = sha.hexdigest()
        key = scope, size, digest
        match = known.get(key)
        if not match and scope == "partition":
            match = known.get((scope, None, digest))
        if match:
            evidence, variant = match
            if digest not in evidence.read_text(encoding="utf-8"):
                raise ValueError(f"근거 문서에 SHA-256 누락 {evidence}")
            action = "PARTITION" if scope == "partition" else "REUSE"
            source = f"{variant} {evidence}"
        elif key in first:
            action, source = "DUPLICATE", first[key]
        else:
            first[key] = path
            action, source = "NEW", ""
        yield action, path, size, digest, source


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    scope = parser.add_mutually_exclusive_group()
    scope.add_argument("--partition", dest="scope", action="store_const", const="partition",
                       help="전체 MICO 파티션끼리 비교한다. 적용 구간은 별도 확인")
    scope.add_argument("--mico-block", dest="scope", action="store_const", const="mico-block",
                       help="머리글을 제외한 2 MiB MICO 블록 전체끼리 비교한다.")
    parser.set_defaults(scope="standalone")
    parser.add_argument("files", nargs="+", type=Path, help="완전한 .bin 파일 경로")
    args = parser.parse_args()
    try:
        for result in compare(args.files, args.scope):
            print(*result, sep="\t")
    except (ValueError, OSError) as error:
        parser.error(str(error))


if __name__ == "__main__":
    main()
