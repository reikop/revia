#!/usr/bin/env bash
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
# Build the two API17 APKs and the three OTA release assets on Linux.
# Requires JDK 17, python3, openssl, ANDROID_HOME (build-tools 34.0.0)
# and UPDATE_KEY (the private USB/OTA signing key, PEM, outside the repo).
set -euo pipefail
REPO="$(cd "$(dirname "$0")/.." && pwd)"; cd "$REPO"
VERSION="$(python3 scripts/check_versions.py ${TAG:+--tag "$TAG"})"
: "${UPDATE_KEY:?set UPDATE_KEY to the USB/OTA signing key path}"
test -s "docs/releases/v$VERSION.md" || { echo "Missing release notes for $VERSION" >&2; exit 1; }
TOOLS="${TOOLS:-$REPO/build/ci-tools}"; OUT="${OUT:-$REPO/build/release}"
SDK="${ANDROID_HOME:?set ANDROID_HOME}"; AAPT2="$SDK/build-tools/34.0.0/aapt2"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"
bash scripts/ci_tools.sh "$TOOLS"
rm -rf "$OUT"; mkdir -p "$OUT/apks" "$OUT/assets"
for app in dashboard hub; do
  # the dashboard carries the platform test key for 설정 → 내비 → 내비 패치 (it signs the car's own patched navigation)
  python3 scripts/build.py "$app" --android-jar "$TOOLS/android.jar" --r8-jar "$TOOLS/r8.jar" --aapt2 "$AAPT2" --java "$JAVA" --out "$OUT/build-$app" \
    --platform-key "$TOOLS/platform.pk8" --platform-cert "$TOOLS/platform.x509.pem"
done
python3 scripts/sign_apk_v1_legacy.py --key "$TOOLS/platform.pk8" --cert "$TOOLS/platform.x509.pem" "$OUT/build-dashboard/dashboard-UNSIGNED.apk" "$OUT/apks/REVIA-API17.apk"
python3 scripts/sign_apk_v1_legacy.py --key "$TOOLS/platform.pk8" --cert "$TOOLS/platform.x509.pem" "$OUT/build-hub/hub-UNSIGNED.apk" "$OUT/apks/REVIA-My-Apps-API17.apk"
python3 scripts/usb_update.py --dashboard "$OUT/apks/REVIA-API17.apk" --hub "$OUT/apks/REVIA-My-Apps-API17.apk" \
  --key "$UPDATE_KEY" --cert "$TOOLS/platform.x509.pem" --out "$OUT/assets/revia-usb-update.zip"
python3 scripts/release_notes.py --version "$VERSION" --key "$UPDATE_KEY" --out "$OUT/assets/revia-release-notes.bin"

# Check the signatures, signed prefix and range offsets with the vehicle's own reader.
mkdir -p "$OUT/check-ota"
"${JAVA_HOME:+$JAVA_HOME/bin/}javac" -cp "$OUT/build-dashboard/classes" -d "$OUT/check-ota" pan/tests/BundleCheck.java
"$JAVA" -cp "$OUT/build-dashboard/classes:$OUT/check-ota" io.reikop.revia.dashboard.BundleCheck \
  "$OUT/assets/revia-usb-update.zip" "$VERSION" "$OUT/apks/REVIA-API17.apk" "$OUT/apks/REVIA-My-Apps-API17.apk" "$OUT/assets/revia-release-notes.bin"
python3 scripts/apk_info.py --release "$OUT"
(cd "$OUT/assets" && shasum -a 256 revia-usb-update.zip revia-release-notes.bin > SHA256SUMS.txt)
echo "release $VERSION:"; cat "$OUT/assets/SHA256SUMS.txt"
