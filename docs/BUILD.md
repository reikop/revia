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

`--include-common`을 지정하면 위 두 앱과 함께 API 17 이상용 [REVIA GPS](GPS.md)를 만듭니다. 새 출력 폴더를 사용하세요. 공개 AOSP 테스트 인증서로 서명합니다. v1.4.3 공개 후 같은 태그 소스에서 마지막 명령으로 APK 3개의 일치 여부를 확인할 수 있습니다. 기아 LG 기기의 설치와 서비스는 실차 확인 전입니다.

This optional local build adds `io.reikop.revia.common` to the two APKs above. The GPS trial is separate from the two-app installer and OTA bundle. After publication, run the last command from the v1.4.3 tag to verify all three APKs.

```sh
python3 scripts/vehicle_list.py --check
python3 scripts/reproduce.py --include-common --aapt2 "$ANDROID_HOME/build-tools/34.0.0/aapt2" --out build/gen5-gps
python3 scripts/apk_info.py build/gen5-gps/REVIA-GPS-API17.apk
python3 scripts/reproduce.py --include-common --aapt2 "$ANDROID_HOME/build-tools/34.0.0/aapt2" --release v1.4.3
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

- [GitHub Actions 릴리즈 워크플로](../.github/workflows/release.yml)가 버전 태그에서 차량용 두 APK, 설치기 4종, 독립 GPS 시험 앱, 서명된 USB·OTA 묶음, 변경 내역과 체크섬을 GitHub 호스팅 macOS 러너에서 모두 빌드해 발행합니다. 서명 키는 저장소 밖 GitHub Actions secrets `REVIA_OTA_KEY`, `REVIA_ANDROID_KEYSTORE`, `REVIA_ANDROID_KEYSTORE_PASSWORD`로만 전달합니다. 수동 실행은 태그를 지정해 빌드 산출물만 받아 볼 수 있으며 릴리즈를 발행하지 않습니다. v1.0.0~v1.4.3은 로컬 macOS 빌드로 발행했고, v1.4.3 이후 태그 릴리즈부터 Actions에서 빌드·출처 증명합니다.
- The Release workflow builds the complete release on GitHub-hosted macOS and Linux runners from a version tag: both car APKs, all four installers, the standalone GPS trial, the signed USB/OTA assets and checksums. Signing material comes only from repository secrets `REVIA_OTA_KEY`, `REVIA_ANDROID_KEYSTORE` and `REVIA_ANDROID_KEYSTORE_PASSWORD` outside the source tree. Manual runs build downloadable test artifacts without publishing. Releases through v1.4.3 were signed locally on macOS; tag releases after v1.4.3 use Actions builds with provenance attestations. It never deploys the original project's website.
- A signed local build via `scripts/build_release.sh` creates `build/release/release.json`. `scripts/verify_release.py` and the legacy command-line installer read that local inventory. This project does not ship historical installation APKs in the current tree.

## 설치기 4종, OTA와 독립 GPS 시험판 전체 빌드

macOS에서 JDK 17, Build Tools 34.0.0, platforms/android-34, osacompile, codesign을 준비합니다. 저장소 밖의 REVIA 전용 업데이트 키와 휴대폰 서명용 PKCS12를 사용합니다. 키스토어의 별칭은 `installer`입니다. 비밀값은 출력하거나 소스에 저장하지 마세요.

```sh
export UPDATE_KEY="$HOME/.config/revia/ota-signing.pem"
export KS="$HOME/.config/revia/phone-installer.p12"
export KS_PASS_FILE="$HOME/.config/revia/phone-installer.pass"
bash scripts/build_full_release.sh
```

The last line prints the verified folder. The script compares both embedded APKs in all four installers with the signed USB bundle, verifies the phone and standalone GPS signatures and writes one checksum list for all seven downloads. This is the same script the Release workflow runs on a GitHub-hosted macOS runner. The v1.0.0, v1.1.0, v1.2.0, v1.3.0, v1.4.0, v1.4.1, v1.4.2 and v1.4.3 full releases were signed locally on macOS and have no GitHub Actions build attestation. Publishing on a tag is handled by Actions; a local run does not publish.

## 별도 LG 시험 자료 · Separate LG test assets

LG 시험 이미지 16개는 릴리즈마다 현재 두 앱을 자동으로 넣어 갱신합니다. 기준 이미지는 1.4.0 릴리즈에 있는 16개이고, `.github/workflows/lg-firmware.yml`이 현재 소스의 APK를 빌드해 기준 이미지에서 두 APK만 교체하고 USB 도구 2종도 새 해시로 다시 빌드해 릴리즈와 SHA256SUMS.txt를 갱신합니다. 1.4.3은 재배포 범위를 확인한 1.4.2 이미지 16개를 사용해 로컬에서 갱신했습니다. 실차 동작은 검증 전입니다.

The 16 LG test images are refreshed automatically on every release. The base images are the 16 in the v1.4.0 release; `.github/workflows/lg-firmware.yml` builds the current APKs, replaces only the two APKs inside each base image, rebuilds both USB tools with the new hashes, and updates the release and SHA256SUMS.txt. The 1.4.3 release refreshed all 16 images locally from 1.4.2 after confirmation of redistribution rights. In-car operation remains unverified.

```sh
python3 scripts/refresh_lg_firmware.py --base-dir build/lg-release --out-dir build/lg-release \
  --dashboard build/revia-current/car/apks/REVIA-API17.apk \
  --hub build/revia-current/car/apks/REVIA-My-Apps-API17.apk \
  --receipt build/lg-refresh.json
python3 scripts/set_lg_firmware_hashes.py --manifest build/lg-refresh.json
OUT=build/usb-tool-lg bash scripts/build_usb_tool.sh
python3 scripts/package_lg_firmware.py --from-build --tools build/usb-tool-lg \
  --out build/lg-release --sums build/lg-release/SHA256SUMS.txt
```

`scripts/refresh_lg_firmware.py`는 기존 이미지의 `/app/REVIA-API17.apk`, `/app/REVIA-My-Apps-API17.apk`만 현재 빌드 APK로 교체하고 기존 `install-recovery.sh`, `reviasu`, 파티션 크기와 LGU 암호화·FNV를 유지한 채 검증합니다. `scripts/set_lg_firmware_hashes.py`는 16개 이미지의 새 크기·SHA-256을 `firmware.go`, `package_lg_firmware.py`, `docs/LG_FIRMWARE.md`에 반영합니다. 기준 이미지와 APK는 릴리즈에 커밋하지 않고 빌드 산출물로만 다룹니다.

이미지에 들어가는 setuid root 도우미는 다음처럼 빌드합니다.

```sh
bash scripts/build_reviasu.sh
```

`scripts/package_lg_firmware.py`는 16개 이미지의 크기와 SHA-256을 확인하고 `revia-lg-<패키지>-upgrade.lgk`로 복사하며, 도구 ZIP도 같은 디렉터리에 넣습니다. 다른 빌드 환경에서는 `--source <패키지번호>=/path/to/upgrade.lgk`를 반복해 16개를 지정합니다. 도구 ZIP도 같은 릴리스에 올리고 체크섬 목록에 포함하세요. 모델별 파일명·SHA-256·대상 차종과 설치 절차는 [국내 LG 최소 펌웨어 업데이트](LG_FIRMWARE.md)에 정리합니다.

Build the setuid helper with `bash scripts/build_reviasu.sh`; its source is in `installer/reviasu/`.
The 16 Korean LG minimal firmware images are release assets, not committed binaries. The refresh script replaces only the two APKs inside existing images, verifies the filesystem and re-encrypts the LGK container; the hash-update script writes the new sizes/hashes into the tool catalog, staging verifier and firmware tables. The staging script then verifies every exact image size/SHA-256 value, adds the USB tool ZIPs and writes `SHA256SUMS.txt`. Publish all 16 images, both USB tool ZIPs, the installers and the OTA files together in the same release. The model-to-image table and procedure are in the [Korean LG firmware guide](LG_FIRMWARE.md).

태그 릴리즈에서는 `lg-firmware.yml` 워크플로가 같은 작업을 자동으로 실행합니다. 수동 실행 시 `release_tag`(갱신할 릴리즈)와 `base_tag`(기본 `v1.4.0`)를 지정합니다. USB 도구는 최신 릴리스에 선택한 이미지가 없을 때 이전 정식 릴리즈를 검색하며, 도구에 등록된 이미지의 해시와 같아야 합니다. 수동 다운로드 링크는 실제 이미지가 올라간 태그를 사용하세요. USB 도구의 모델명은 `docs/vehicles.json`에서 `python3 scripts/vehicle_list.py`로 갱신합니다.

On tag releases, the `lg-firmware.yml` workflow performs the same refresh automatically. Manual runs take `release_tag` (the release to update) and `base_tag` (default `v1.4.0`). The USB tool checks earlier published releases for the selected file if it is absent from the latest release. Only images matching the built-in digest are accepted. Pin manual links to the tag containing the images.

## 빌드한 소스 · Source for a build

실행 파일과 동일한 커밋의 소스를 사용하세요. 릴리즈 본문에 해당 커밋의 소스 ZIP과 빌드 안내를 함께 게시합니다. [라이선스](../LICENSE), [개인 수정 허용 고지](../ADDITIONAL_PERMISSION.md)와 [외부 자료](../NOTICE.md)의 개별 조건도 확인하세요. 소스 ZIP에는 아래 Java 라이브러리의 빌드된 JAR 파일이 들어갑니다. 라이브러리의 원본 소스도 같은 버전으로 보존해 제공해야 합니다.

Use the source ZIP linked with the binary for the exact revision. The APK build uses the pinned Java libraries below. These links point to their matching Maven source archives.

- [dexlib2 2.5.2](https://repo.maven.apache.org/maven2/org/smali/dexlib2/2.5.2/dexlib2-2.5.2-sources.jar)
- [Guava 27.1-android](https://repo.maven.apache.org/maven2/com/google/guava/guava/27.1-android/guava-27.1-android-sources.jar)
- [failureaccess 1.0.1](https://repo.maven.apache.org/maven2/com/google/guava/failureaccess/1.0.1/failureaccess-1.0.1-sources.jar)
- [Native HTTPS helper source versions, URLs and notices](../third_party/vnnet/THIRD_PARTY_NOTICES.txt)

The [additional permission for private changes](../ADDITIONAL_PERMISSION.md) supplements the [PolyForm Strict License](../LICENSE). Neither permits redistribution. Before publishing an official APK, check the rights and source materials for each dependency and each asset. A source-only publication does not verify the suitability of the combined binary for distribution.
