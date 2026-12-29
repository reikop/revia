# REVIA 개발용 빌드 · Developer builds

차량이나 ADB 연결 없이 소스에서 APK를 만들고 검사합니다. JDK 17, Python 3, OpenSSL, curl, unzip, Android SDK Build Tools 34.0.0이 필요합니다. `JAVA_HOME`과 `ANDROID_HOME`을 먼저 지정하세요.

Build both Android API 17 applications with JDK 17, Python 3, OpenSSL, curl, unzip and Android SDK Build Tools 34.0.0. Set `JAVA_HOME` and `ANDROID_HOME`. No vehicle connection is needed.

```sh
python3 scripts/check_versions.py
python3 scripts/generate_translations.py --check
python3 scripts/test.py
python3 scripts/reproduce.py --aapt2 "$ANDROID_HOME/build-tools/34.0.0/aapt2" --out build/local
python3 scripts/apk_info.py build/local/*.apk
```

| App | Package | Output |
| --- | --- | --- |
| REVIA | `io.reikop.revia.dashboard` | `REVIA-API17.apk` |
| REVIA 내 앱 | `io.reikop.revia.carplayhub` | `REVIA-My-Apps-API17.apk` |
| Android installer | `io.reikop.revia.installer` | 별도 빌드 · separate build |

두 앱은 공개 AOSP 플랫폼 테스트 인증서를 사용합니다. 배포용 업데이트 서명키는 별개이며 저장소에 포함하지 않습니다.

## 공통 GPS 시험판 · Standalone GPS trial

`--include-common`을 지정하면 위 두 앱과 함께 API 17 이상용 [REVIA GPS](GPS.md)를 만듭니다. 새 출력 폴더를 사용하세요. 공개 AOSP 테스트 인증서로 서명합니다. v1.3.0 태그 소스에서 마지막 명령으로 공개한 APK 3개의 일치 여부를 확인할 수 있습니다. 기아 LG 기기의 설치와 서비스는 실차 확인 전입니다.

This optional local build adds `io.reikop.revia.common` to the two APKs above. The GPS trial is separate from the two-app installer and OTA bundle. Run the last command from the v1.3.0 tag to verify all three published APKs.

```sh
python3 scripts/vehicle_list.py --check
python3 scripts/reproduce.py --include-common --aapt2 "$ANDROID_HOME/build-tools/34.0.0/aapt2" --out build/gen5-gps
python3 scripts/apk_info.py build/gen5-gps/REVIA-GPS-API17.apk
python3 scripts/reproduce.py --include-common --aapt2 "$ANDROID_HOME/build-tools/34.0.0/aapt2" --release v1.3.0
```

## Tests

The full web tests also require Node.js, npm and the pinned OCR assets. See [CI](../.github/workflows/ci.yml) for all checks.

```sh
npm ci --prefix webapp/ocr --ignore-scripts --no-audit --no-fund
python3 webapp/ocr/package_reader.py --download
python3 -m unittest discover -s tests -p 'test_*.py'
python3 webapp/build.py
```

## 배포 경계 · Release boundaries

- [Ubuntu 워크플로](../.github/workflows/release.yml)는 REVIA 전용 `REVIA_OTA_KEY`가 설정된 경우에만 서명할 수 있습니다. 버전 태그는 정식 배포용이고 수동 실행은 시험 산출물만 만듭니다. 전체 설치판 v1.0.0, v1.1.0, v1.2.0, v1.3.0은 아래 macOS 빌드를 사용하며 태그 자동 배포에서 제외합니다.
- The OTA workflow requires REVIA's own update signing key. It produces `revia-usb-update.zip`, `revia-release-notes.bin` and `SHA256SUMS.txt`. It never deploys the original project's website. Tag publication is separate from a source push.
- A signed local build via `scripts/build_release.sh` creates `build/release/release.json`. `scripts/verify_release.py` and the legacy command-line installer read that local inventory. This project does not ship historical installation APKs in the current tree.

## 설치기 4종, OTA와 독립 GPS 시험판 전체 빌드

macOS에서 JDK 17, Build Tools 34.0.0, platforms/android-34, osacompile, codesign을 준비합니다. 저장소 밖의 REVIA 전용 업데이트 키와 휴대폰 서명용 PKCS12를 사용합니다. 키스토어의 별칭은 `installer`입니다. 비밀값은 출력하거나 소스에 저장하지 마세요.

```sh
export UPDATE_KEY="$HOME/.config/revia/ota-signing.pem"
export KS="$HOME/.config/revia/phone-installer.p12"
export KS_PASS_FILE="$HOME/.config/revia/phone-installer.pass"
bash scripts/build_full_release.sh
```

The last line prints the verified folder. The script compares both embedded APKs in all four installers with the signed USB bundle, verifies the phone and standalone GPS signatures and writes one checksum list for all seven downloads. The v1.0.0, v1.1.0, v1.2.0 and v1.3.0 full releases are signed locally on macOS and have no GitHub Actions build attestation. Publishing is separate.

## 대응 소스 · Corresponding Source

실행 파일과 동일한 커밋의 소스를 사용하세요. 릴리즈 본문에 해당 커밋의 소스 ZIP과 빌드 안내를 함께 게시합니다. [제7조 b항 고지](../ATTRIBUTION.md)와 [외부 자료](../NOTICE.md)의 개별 조건도 확인하세요. 소스 ZIP에는 아래 Java 라이브러리의 빌드된 JAR 파일이 들어갑니다. 라이브러리의 원본 소스도 같은 버전으로 보존해 제공해야 합니다.

Use the source ZIP linked with the binary for the exact revision. The APK build uses the pinned Java libraries below. These links point to their matching Maven source archives.

- [dexlib2 2.5.2](https://repo.maven.apache.org/maven2/org/smali/dexlib2/2.5.2/dexlib2-2.5.2-sources.jar)
- [Guava 27.1-android](https://repo.maven.apache.org/maven2/com/google/guava/guava/27.1-android/guava-27.1-android-sources.jar)
- [failureaccess 1.0.1](https://repo.maven.apache.org/maven2/com/google/guava/failureaccess/1.0.1/failureaccess-1.0.1-sources.jar)
- [Native HTTPS helper source versions, URLs and notices](../third_party/vnnet/THIRD_PARTY_NOTICES.txt)

For redistribution, keep equivalent source access available for as long as required by [GPLv3 section 6](../LICENSE). Check the rights and source materials for each dependency and each asset before shipping an APK. A source-only publication does not verify the suitability of the combined binary for distribution.
