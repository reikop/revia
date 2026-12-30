#!/usr/bin/env bash
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
# macOS, JDK 17 and Android SDK 34. No publishing or vehicle access.
set -euo pipefail
cd "$(dirname "$0")/.."
: "${JAVA_HOME:?JDK 17}" "${ANDROID_HOME:?SDK 34}" "${UPDATE_KEY:?REVIA OTA PEM}" "${KS:?REVIA Android installer keystore}"
test -s "$KS" || { echo "Create the persistent REVIA phone keystore first" >&2; exit 1; }
version=$(python3 scripts/check_versions.py)
mkdir -p build
stage=$(mktemp -d "$PWD/build/revia-$version-XXXXXXXX")
echo "Stage: $stage"
OUT="$stage/car" bash scripts/build_release.sh
export APKS="$stage/car/apks"
out="$stage/car/assets"
phone="$out/revia-installer-android.apk"
OUT="$phone" bash installer/android/build.sh
"$JAVA_HOME/bin/java" -jar "$ANDROID_HOME/build-tools/34.0.0/lib/apksigner.jar" verify --verbose --print-certs "$phone"
python3 scripts/package_installer.py --out "$out" --apks "$APKS" --android-apk "$phone"
# Independent GPS trial. Keep it outside the two-app installers and USB bundle.
tools="${TOOLS:-$PWD/build/ci-tools}"
python3 scripts/build.py common --android-jar "$tools/android.jar" --r8-jar "$tools/r8.jar" \
    --aapt2 "$ANDROID_HOME/build-tools/34.0.0/aapt2" --java "$JAVA_HOME/bin/java" --out "$stage/build-common"
python3 scripts/sign_apk_v1_legacy.py --key "$tools/platform.pk8" --cert "$tools/platform.x509.pem" \
    "$stage/build-common/common-UNSIGNED.apk" "$out/REVIA-GPS-API17.apk"
"$JAVA_HOME/bin/java" -jar "$ANDROID_HOME/build-tools/34.0.0/lib/apksigner.jar" verify --min-sdk-version 17 "$out/REVIA-GPS-API17.apk"
python3 - "$out" <<'PY'
from pathlib import Path
from zipfile import ZipFile
import hashlib, sys
folder = Path(sys.argv[1])
with ZipFile(folder / 'revia-usb-update.zip') as ota:
    expected = {name: ota.read('revia-update/' + app + '.apk') for name, app in
                [('REVIA-API17.apk','dashboard'), ('REVIA-My-Apps-API17.apk','hub')]}
for os in ['windows.zip','linux.zip','mac.zip','android.apk']:
    with ZipFile(folder / ('revia-installer-' + os)) as z:
        if z.testzip(): raise SystemExit('CRC: ' + os)
        for name, data in expected.items():
            files = [s for s in z.namelist() if s.split('/')[-1] == name]
            if not files or any(z.read(s) != data for s in files):
                raise SystemExit('Wrong APK: ' + os + ' ' + name)
files = sorted(p for p in folder.iterdir() if p.name != 'SHA256SUMS.txt')
if len(files) != 7: raise SystemExit('Unexpected release assets')
(folder/'SHA256SUMS.txt').write_text(''.join(hashlib.sha256(p.read_bytes()).hexdigest()+'  '+p.name+'\n' for p in files))
PY
(cd "$out" && shasum -a 256 -c SHA256SUMS.txt)
echo "Verified: $out"
