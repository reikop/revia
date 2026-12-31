#!/usr/bin/env bash
# REVIA © 2026 reikop — https://github.com/reikop/revia
# PolyForm Strict License 1.0.0 and ADDITIONAL_PERMISSION.md: see LICENSE / ADDITIONAL_PERMISSION.md.
# Build the static ARMv7 API17 setuid helper embedded in Korean LG firmware images.
set -euo pipefail
REPO="$(cd "$(dirname "$0")/.." && pwd)"; cd "$REPO"
OUT="${1:-$REPO/build/reviasu/reviasu}"
CLANG="${CLANG:-clang}"
LLD="${LLD:-ld.lld}"
mkdir -p "$(dirname "$OUT")"
work="$(mktemp -d "${TMPDIR:-/tmp}/reviasu.XXXXXX")"
trap 'rm -rf "$work"' EXIT
"$CLANG" --target=armv7a-linux-gnueabi -marm -mfloat-abi=softfp -mfpu=vfpv3-d16 \
  -O2 -ffreestanding -fno-builtin -fno-stack-protector -fno-pic -nostdlib \
  -c installer/reviasu/start.S -o "$work/start.o"
"$CLANG" --target=armv7a-linux-gnueabi -marm -mfloat-abi=softfp -mfpu=vfpv3-d16 \
  -O2 -ffreestanding -fno-builtin -fno-stack-protector -fno-pic -nostdlib \
  -c installer/reviasu/reviasu.c -o "$work/reviasu.o"
"$LLD" -m armelf_linux_eabi -static -e _start --gc-sections \
  -o "$OUT" "$work/start.o" "$work/reviasu.o"
chmod 0755 "$OUT"
file "$OUT"
if command -v llvm-readelf >/dev/null 2>&1; then
  llvm-readelf -h "$OUT" | grep -E 'Class:|Type:|Machine:|Entry'
elif [ -x /opt/homebrew/opt/llvm/bin/llvm-readelf ]; then
  /opt/homebrew/opt/llvm/bin/llvm-readelf -h "$OUT" | grep -E 'Class:|Type:|Machine:|Entry'
fi
