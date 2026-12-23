#!/usr/bin/env bash
# REVIA © 2026 reikop — https://github.com/reikop/revia
# GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
# Regenerate manifest-only test inputs with aapt2 and an Android platform jar.
set -euo pipefail
cd "$(dirname "$0")"
temp="$(mktemp -d)"
trap 'rm -rf "$temp"' EXIT
for app in dashboard carplayhub; do
  cat > "$temp/AndroidManifest.xml" <<XML
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="io.reikop.revia.$app" android:versionCode="1" android:versionName="1.0.0">
    <application android:hasCode="false" />
</manifest>
XML
  "${AAPT2:-aapt2}" link -I "${ANDROID_JAR:?set ANDROID_JAR}" --manifest "$temp/AndroidManifest.xml" -o "$temp/$app.apk"
  unzip -p "$temp/$app.apk" AndroidManifest.xml > "$app.axml"
done
