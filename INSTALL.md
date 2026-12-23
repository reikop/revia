# REVIA 1.0.0 설치 가이드

[English](#english) · [지원 차종](README.md#지원-차량-목록) · [변경 내역](docs/releases/v1.0.0.md) · [소스에서 빌드](docs/BUILD.md)

현대·기아 순정 5세대 내비용 비공식 앱입니다. **REVIA 실차 검증은 아직 끝나지 않았습니다.** Android 4.2.2(API 17)와 지원 서비스가 필요합니다. 설치기는 국내 벨로스터 N(`jsn_kr`) 외에 D-Audio Plus 제품 정보와 `automotive` 라이브러리가 모두 확인되는 내비를 대상으로 합니다. 펌웨어 빌드 번호 차이는 경고만 표시합니다. 차종에 따라 수신 가능한 값이 다릅니다.

## 1. 설치기 하나만 받으세요

[REVIA v1.0.0 배포 파일](https://github.com/reikop/revia/releases/tag/v1.0.0)에서 **설치에 사용할 기기**에 맞춰 선택합니다. 설치기마다 계기판과 내 앱 두 개가 들어 있습니다. 처음 설치할 때 USB 업데이트 ZIP이나 Source code는 필요하지 않습니다.

| 설치에 사용할 기기 | 받을 파일 | 실행 방법 |
|---|---|---|
| Windows | [Windows ZIP](https://github.com/reikop/revia/releases/download/v1.0.0/revia-installer-windows.zip) | 모두 압축 풀기 후 `REVIA설치.cmd` |
| macOS | [Mac ZIP](https://github.com/reikop/revia/releases/download/v1.0.0/revia-installer-mac.zip) | 압축을 풀고 `REVIA 설치.app` 또는 `설치.command` |
| Linux | [Linux ZIP](https://github.com/reikop/revia/releases/download/v1.0.0/revia-installer-linux.zip) | 압축을 푼 폴더에서 `bash install.sh` |
| Android 8.0 이상 휴대폰 | [휴대폰 APK](https://github.com/reikop/revia/releases/download/v1.0.0/revia-installer-android.apk) | 휴대폰에 **REVIA 설치** 앱 설치. USB 호스트(OTG) 지원 필요 |

[SHA256SUMS.txt](https://github.com/reikop/revia/releases/download/v1.0.0/SHA256SUMS.txt)와 파일 해시를 대조하세요. Windows는 PowerShell에서 `Get-FileHash 파일명`, Mac은 `shasum -a 256 파일명`, Linux는 `sha256sum 파일명`을 실행합니다. 값이 다르면 실행하지 마세요. Mac 앱은 임시 서명이며 Apple 공증은 받지 않았습니다. PC에 ADB가 없으면 처음에 인터넷이 필요할 수 있습니다.

## 2. 차에서 연결하고 설치하기

1. 안전한 곳에 주차하고 내비 전원이 유지되는 상태에서 진행하세요. 기존 앱 설정과 기록은 먼저 백업하세요. 기존 벨로스터 N 계기판과 설정을 공유하지 않으며 두 앱을 함께 사용하는 환경은 검증 전입니다.
2. 내비에서 USB 디버깅을 켭니다. 이미 내 앱이 있으면 **내 앱 → USB 디버깅 → ON**을 사용하세요. 처음이라면 해당 제품에서 지원하는 [USB 연결 안내](docs/ADB.md)를 확인하세요. 이 자료는 기존 국내 벨로스터 N 사례입니다. 다른 내비의 메뉴가 다르거나 연결 방법이 불확실하면 진행을 멈추세요.
3. 내비의 데이터 USB 포트와 설치할 기기를 연결합니다. 휴대폰은 OTG와 USB 접근 허용이 필요합니다. USB 디버깅 허용 창이 뜨면 연결한 기기가 맞는지 확인하세요.
4. 설치기에서 **설치**를 선택합니다. Linux는 터미널 안내를 따릅니다. 대상 내비가 하나만 표시되는지 확인하고, 두 앱의 설치가 끝나 **REVIA 내 앱**이 열릴 때까지 연결을 유지하세요.
5. 내 앱에서 **REVIA**를 열어 전체 목록을 확인합니다. 설치가 끝나면 USB 디버깅을 끄고 케이블을 분리하세요. 휴대폰에서 설치를 위해 허용한 외부 앱 설치 권한도 되돌리세요.

## 3. 처음 열리는 화면

- `jsn_kr` 이외의 호환 내비에서는 내 앱 또는 REVIA를 처음 실행하면 순정 속도와 원본 신호가 내비에 자동 저장됩니다. 원본 신호에 차량 식별 정보가 들어 있을 수 있습니다. **전체 목록 → 차량 데이터 수집**에서 일시 정지하거나 삭제할 수 있습니다.
- 지원 확인 전에는 계기판 표시가 기본으로 꺼질 수 있습니다. **차량 데이터 수집 → 계기판 켜기**로 직접 켤 수 있으며 수신되지 않는 값은 0 또는 –로 표시됩니다. 표시가 되더라도 정확성이 검증된 것은 아닙니다.
- 정차·저속·일반 주행·가속·감속 구간이 모두 채워지면 수집이 멈춥니다. 100%는 수집 완료 표시입니다. [수집 항목, 보관 기간과 전송 방법](docs/VEHICLE_DATA.md)을 확인하세요. 전송은 직접 동의할 때만 진행합니다. 정차 후 휴대폰 인터넷을 연결하고 **분석 자료 전송 → 전송**을 누릅니다. 접수번호가 표시되면 완료입니다. 실패하면 같은 입력값으로 재시도하세요.

## 4. 업데이트와 삭제

[USB·OTA 안내](docs/USB_UPDATE.md)를 확인하세요. 현재 서명된 업데이트는 `jsn_kr` API 17 전용입니다. 다른 호환 제품은 새 설치기가 나오면 그 버전의 설치기를 다시 실행하세요.

- **차가 안 보일 때**는 내비의 디버깅 상태, 데이터 케이블과 포트, USB 허용 창을 확인하세요. 휴대폰이나 다른 ADB 장치는 분리합니다.
- **지원하지 않는 제품·API**가 표시되면 설치를 중단하세요. **서명 충돌** 시 삭제 후 재설치하면 기존 앱 데이터가 지워질 수 있습니다. 중요한 기록을 확인하기 전에는 취소하세요.
- **삭제** 전 내 앱에서 별 버튼 연결과 밝기를 순정으로 되돌리고 필요한 기록을 백업하세요. 설치기의 **삭제** 또는 Linux의 `bash uninstall.sh`를 사용합니다. 내비에서 지운 자료와 이미 전송된 자료는 별개입니다.
- 해결되지 않으면 **진단 기록**을 만들고 기록을 직접 검토하세요. 공개 게시물에 원본 로그, 차대번호나 연락처를 올리지 마세요.

## English

This unofficial Gen5 build has not yet been validated in a car. It requires Android API 17 and either `jsn_kr` or a compatible D-Audio Plus head unit with the automotive library. A different firmware build only triggers a warning.

1. Download one [v1.0.0 installer](https://github.com/reikop/revia/releases/tag/v1.0.0) for your computer or Android 8+ OTG phone. Verify SHA256SUMS.txt. Both car apps are included. Extract desktop ZIPs fully. The Mac app is ad-hoc signed and not notarized.
2. Park, maintain power, back up your records and enable USB debugging using the procedure for your head unit. Connect its data port and authorize only your device. Run the file in the table above and select **설치** (Install). Wait for My Apps, open REVIA, then disable debugging and disconnect.
3. On compatible non-JSN units the first launch of either app starts local collection of factory speed and raw frames, which may contain identifiers. Pause or delete in **Vehicle data**. Upload is optional. [Data and retention](docs/VEHICLE_DATA.md). Unsupported gauges may show zero or a dash.
4. Signed USB and OTA bundles target `jsn_kr` only. Use newer installers for other supported products. Restore stock shortcuts and brightness before **삭제** (Uninstall). Back up first, as removal can erase data.
