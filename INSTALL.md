# REVIA 1.4.3 설치 가이드

[내비에서 엔지니어링 모드 열기](#first-install) · [USB 연결 확인](#connect) · [English](#english) · [지원 차종](README.md#지원-차량-목록) · [변경 내역](docs/releases/v1.4.3.md) · [소스에서 빌드](docs/BUILD.md)

현대·기아 순정 5세대 내비용 비공식 앱입니다. **REVIA 실차 검증은 아직 끝나지 않았습니다.** Android 4.2.2(API 17)와 지원 서비스가 필요합니다. 설치기는 국내 벨로스터 N(`jsn_kr`) 외에 D-Audio Plus 제품 정보와 `automotive` 라이브러리가 모두 확인되는 내비를 대상으로 합니다. [국내 LG 내비](docs/compatibility/koecn.md)은 제품과 기기명 모두 koecn이고 com.lge.ivi 라이브러리와 LG CarInfo 또는 Micom 메시지 서비스 중 하나가 확인돼야 합니다. 내비게이션 펌웨어를 최신 버전으로 업데이트하시길 권장합니다. 차종에 따라 수신 가능한 값이 다릅니다.

[국내 5세대 차종과 모델명 검색](https://reikop.github.io/revia/#support)은 판별 목록입니다. 설치 가능 여부는 위 조건을 확인하세요. 1.4.3은 **설정 → 정보**에 차종과 내비 제조사를 표시합니다. **차량 데이터 수집 → GPS 계기판**도 제공합니다. 국내 LG 내비는 설치와 실차 신호 모두 확인 전입니다.

**GPS만 시험하려면** 일반 앱 설치·실행이 허용된 Android API 17 이상 기기에서 [REVIA-GPS-API17.apk](https://github.com/reikop/revia/releases/download/v1.4.3/REVIA-GPS-API17.apk)를 설치하세요. 내비용 독립 앱으로 위치 권한만 요청합니다. 휴대폰용 설치기와 구분하세요. [시험 범위와 제한](docs/GPS.md)

**국내 LG 내비**는 [기능별 조건](docs/compatibility/koecn-features.md)을 먼저 확인하세요. 아래 모비스용 메뉴 순서는 적용되지 않습니다. LG 1.3.0에서는 USB·OTA로 1.4.3을 설치할 수 없으므로 최신 LG 시험 이미지(릴리즈마다 최신 앱 자동 포함)를 한 번 설치하거나 두 앱을 함께 설치하세요. [LG 최소 펌웨어 안내](docs/LG_FIRMWARE.md) 고급형 P5와 5세대 와이드는 지원하지 않습니다.

## 1. 설치기 하나만 받으세요

[REVIA v1.4.3 배포 파일](https://github.com/reikop/revia/releases/tag/v1.4.3)에서 **설치에 사용할 기기**에 맞춰 선택합니다. 설치기마다 계기판과 내 앱 두 개가 들어 있습니다. 처음 설치할 때 USB 업데이트 ZIP이나 Source code는 필요하지 않습니다.

| 설치에 사용할 기기 | 받을 파일 | 실행 방법 |
|---|---|---|
| Windows | [Windows ZIP](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-windows.zip) | 모두 압축 풀기 후 `REVIA설치.cmd` |
| macOS | [Mac ZIP](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-mac.zip) | 압축을 풀고 `REVIA 설치.app` 또는 `설치.command` |
| Linux | [Linux ZIP](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-linux.zip) | 압축을 푼 폴더에서 `bash install.sh` |
| Android 8.0 이상 휴대폰 | [휴대폰 APK](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-android.apk) | 휴대폰에 **REVIA 설치** 앱 설치. USB 호스트(OTG) 지원 필요 |

[SHA256SUMS.txt](https://github.com/reikop/revia/releases/download/v1.4.3/SHA256SUMS.txt)와 파일 해시를 대조하세요. Windows는 PowerShell에서 `Get-FileHash 파일명`, Mac은 `shasum -a 256 파일명`, Linux는 `sha256sum 파일명`을 실행합니다. 값이 다르면 실행하지 마세요. Mac 앱은 임시 서명이며 Apple 공증은 받지 않았습니다. PC에 ADB가 없으면 처음에 인터넷이 필요할 수 있습니다.

<a id="first-install"></a>

## 2. 처음 설치할 때 내비에서 할 일

**호환 모비스 기기용 절차입니다.** PC와 안드로이드폰 모두 내비에서 먼저 USB 디버깅을 켜야 합니다. 아래는 국내 벨로스터 N 순정 5세대 내비의 메뉴 구성 예시입니다. REVIA를 모든 차종에서 확인한 절차는 아닙니다.

- 차를 안전한 곳에 세우고 내비 전원을 유지하세요. 설치용 USB 케이블은 아직 연결하지 마세요.
- 호환 모비스 내비에 이미 **내 앱**이 있다면 **내 앱 → USB 디버깅 → ON**을 선택한 뒤 [3단계 연결](#connect)로 이동하세요.
- 기존 벨로스터 N 계기판 이용자는 필요한 기록과 설정을 먼저 백업하세요. 두 앱을 동시에 사용하는 환경은 검증 전입니다.

### 2-1. 엔지니어링 모드 열기

**[차종별 진입 방법과 확인 범위](docs/ENGINEERING.md)**에서 모델명을 먼저 확인하세요. [국내 더 뉴 쏘렌토 UM](docs/ENGINEERING.md#sorento)의 두 설정 앱에서는 아래 벨로스터 N 동작으로 엔지니어링 모드가 열리지 않습니다. 딜러 키패드가 떠도 아래 명령을 입력하지 마세요. 이 LG 내비에서는 내 앱의 USB 스위치를 사용할 수 없으며, 일반 사용자가 ADB를 켜는 경로는 미확인입니다.

1. 내비에서 **설정 → SW 정보/업데이트**를 엽니다. 화면 아래쪽에서 **업데이트** 버튼이 있는 줄을 찾으세요.
2. 그 줄에서 버튼 **왼쪽 빈 영역을 짧게 5번**, 이어서 **오른쪽 빈 영역을 1번** 누르세요. 첫 터치부터 마지막 터치까지 **10초 이내**입니다. 가운데 업데이트 버튼을 누르거나 길게 누르지 마세요.

   | 왼쪽 빈 영역 | 가운데 | 오른쪽 빈 영역 |
   | :---: | :---: | :---: |
   | **① 5번 터치** | 업데이트 버튼은 그대로 | **② 1번 터치** |

   [위치 안내 그림 크게 보기](https://reikop.github.io/revia/#engineering) · 화면 전체 모서리가 아니라 **버튼과 같은 줄**을 기준으로 보세요. 실제 여백 크기는 달라질 수 있습니다.

3. **암호 입력창**이 뜨면 해당 내비에 맞는 정비용 인증 절차를 따르세요. 내비에 설정된 달력 연도에 따라 인증 정보가 다를 수 있습니다. 인증을 마치고 **Engineering Mode** 메뉴가 보이면 다음으로 넘어갑니다.
4. 입력창이 뜨지 않으면 손을 떼고 10초 이상 기다렸다가 화면 이름과 위치를 확인하세요. 터치 횟수를 늘리거나 암호를 추측하지 마세요. 메뉴가 다르거나 인증 정보를 모르면 해당 내비의 정비 안내를 먼저 확인하세요.

### 2-2. USB 디버깅 켜기

**Engineering Mode → Diagnosis → Factory Test**로 들어갑니다. 입력칸과 **SEND** 버튼이 있는 화면을 찾으세요. **DTC for Developer**는 다른 메뉴입니다. Variant Coding, 초기화, 펌웨어 업데이트는 사용하지 않습니다.

내비의 입력칸에 아래 값을 **한 줄씩** 입력합니다. 두 묶음 사이에는 **공백 한 칸**을 넣으세요. 매번 **SEND**를 한 번 누르고, 이전 입력값을 지운 뒤 다음 줄을 입력합니다.

| 순서 | 내비에 입력 | 누를 버튼 | 동작 |
| --- | --- | --- | --- |
| 1 | `0A 01` | SEND | 공장 모드 진입 |
| 2 | `65 01` | SEND | USB 디버깅 켜기 |
| 3 | `0A 02` | SEND | 공장 모드 종료 |

첫 글자는 숫자 **0**입니다. 세 번째 줄까지 보내야 공장 모드에서 나옵니다. USB 디버깅은 켜진 상태로 유지됩니다. 화면이 다르거나 오류가 표시되면 다른 명령을 시험하지 마세요.

<a id="connect"></a>

## 3. USB 연결과 설치 완료 확인

1. **내비의 데이터 USB 포트**에 연결하세요. 충전 전용 포트나 케이블은 사용할 수 없습니다. 해당 내비의 서비스 연결용으로 확인된 케이블과 어댑터를 사용하세요. 안드로이드폰은 휴대폰 쪽에 OTG 어댑터를 연결하고 USB 접근 요청을 허용합니다.
2. PC 또는 휴대폰의 **REVIA 설치**에서 **설치**를 누릅니다. Linux는 압축을 푼 폴더에서 `bash install.sh`를 실행합니다. 내비에 USB 디버깅 허용 창이 뜨면 본인이 연결한 기기인지 확인하고 허용하세요.
3. 설치 기록에서 **차 연결됨**과 내비 제품 정보를 확인하세요. PC에서 직접 확인할 때는 [Android 플랫폼 도구](https://developer.android.com/tools/adb?hl=ko)의 `adb devices -l` 결과에서 내비가 **device**로 표시되면 연결된 상태입니다. 설치기를 쓰는 경우 명령어를 따로 입력할 필요는 없습니다.
4. **전송 → 설치**가 끝나고 내비에 **REVIA 내 앱**이 열릴 때까지 전원과 연결을 유지하세요. 내 앱에서 **REVIA**를 눌러 계기판 또는 **차량 데이터 수집** 화면이 열리면 설치가 끝난 것입니다.
5. 호환 모비스 내비는 설치가 끝나면 **내 앱 → USB 디버깅 → OFF**를 선택하고 케이블을 분리하세요. 휴대폰에서 허용한 외부 앱 설치 권한도 되돌리세요. 벨로스터 N에서 설치를 중단해 내 앱이 없다면 위와 같은 Factory Test 화면에서 `0A 01` → `65 00` → `0A 02`를 각각 SEND해 끕니다. 끌 때만 가운데 값이 `65 00`입니다.

### 어느 단계에서 멈췄나요?

| 증상 | 먼저 확인할 내용 |
| --- | --- |
| Diagnosis 또는 Factory Test가 없음 | 차종·연식·내비 사양에 따라 메뉴가 다릅니다. 유사한 이름의 메뉴에 명령을 입력하지 마세요. |
| 충전은 되는데 설치기가 계속 대기함 | 케이블을 분리하고 USB 디버깅 상태, 데이터 포트와 케이블, 휴대폰 OTG 연결 방향을 확인한 뒤 다시 연결하세요. |
| `unauthorized` | 내비 화면에 디버깅 허용 요청이 있는지 확인하세요. |
| `offline` | 케이블을 다시 연결하고 설치기를 다시 여세요. |
| 연결된 장치가 여러 대임 | 설치 대상 내비 외에 PC에 연결한 휴대폰이나 다른 ADB 장치를 분리하세요. |
| 지원하지 않는 제품 또는 API | 설치를 멈추고 제품명과 Android API를 확인하세요. |
| 기존 앱과 서명이 다름 | 삭제 후 재설치하면 설정과 기록이 지워질 수 있습니다. 백업 전에는 취소하세요. |

## 4. 처음 열리는 화면

- `jsn_kr` 이외의 호환 D-Audio Plus 내비에서는 내 앱 또는 REVIA를 처음 실행하면 순정 속도와 원본 신호가 내비에 자동 저장됩니다. 원본 신호에 차량 식별 정보가 들어 있을 수 있습니다. **전체 목록 → 차량 데이터 수집**에서 일시 정지하거나 삭제할 수 있습니다.
- 호환 기기의 계기판은 기본으로 켜집니다. 직접 꺼 둔 경우에는 **차량 데이터 수집 → 계기판 켜기**를 선택하세요. 비JSN의 **전체 조망**은 유효한 신호만 표시합니다. 신호가 없으면 GPS 계기판을 열거나 차량 데이터 수집에서 기본 배치로 전환할 수 있습니다. [자동 게이지 사용법](docs/VEHICLE_DATA.md#trial)
- 정차·저속·일반 주행·가속·감속 구간이 모두 채워지면 수집이 멈춥니다. 100%는 수집 완료 표시입니다. [수집 항목, 보관 기간과 전송 방법](docs/VEHICLE_DATA.md)을 확인하세요. 전송은 직접 동의할 때만 진행합니다. 정차 후 휴대폰 인터넷을 연결하고 **분석 자료 전송 → 전송**을 누릅니다. 접수번호가 표시되면 완료입니다. 실패하면 같은 입력값으로 재시도하세요.

## 5. 업데이트와 삭제

두 앱이 모두 국내 벨로스터 N은 1.0.0 이상, [추가 5개 제품](docs/VEHICLE_DATA.md#trial)은 1.1.0 이상, 기타 호환 D-Audio Plus는 1.2.0 이상이면 [USB·OTA](docs/USB_UPDATE.md)로 갱신할 수 있습니다. 버전이 다르거나 업데이트 메뉴가 없다면 호환되는 설치기로 두 앱을 함께 설치하세요. LG는 두 앱 모두 1.4.0 이상이고 LG용 서명이 있는 경우에 갱신할 수 있습니다.

- **삭제** 전 내 앱에서 별 버튼 연결과 밝기를 순정으로 되돌리고 필요한 기록을 백업하세요. 설치기의 **삭제** 또는 Linux의 `bash uninstall.sh`를 사용합니다. 내비에서 지운 자료와 이미 전송된 자료는 별개입니다.
- 해결되지 않으면 **진단 기록**을 만들고 기록을 직접 검토하세요. 공개 게시물에 원본 로그, 차대번호나 연락처를 올리지 마세요.

## English

This unofficial Gen5 build has not yet been validated in a car. It requires Android API 17 and a supported head unit. The installers support jsn_kr and compatible D-Audio Plus units with the automotive library. For [Korean LG models](docs/compatibility/koecn.md#english), the installer checks for the koecn product and device, the com.lge.ivi library and either the LG CarInfo or Micom message service. We recommend keeping your navigation firmware up to date.

Download one [v1.4.3 installer](https://github.com/reikop/revia/releases/tag/v1.4.3) for your computer or Android 8+ OTG phone. Verify SHA256SUMS.txt. Both car apps are included. Extract desktop ZIPs fully. The Mac app is ad-hoc signed and not notarized.

[Search the Korean Gen5 catalogue](https://reikop.github.io/revia/?lang=en#support). A match does not establish compatibility. Version 1.4.3 provides identification under **Settings → Info** and a GPS dashboard in **Vehicle data**. The separate [GPS 0.1.4 trial APK](https://github.com/reikop/revia/releases/download/v1.4.3/REVIA-GPS-API17.apk) is for API 17+ units that allow app installation and launch. It requests location access only. [Trial limits](docs/GPS.md#english). Installation and live data on Korean LG units remain unverified.

Check [LG feature requirements](docs/compatibility/koecn-features.md#english) before using an LG unit. The Mobis menu instructions below do not apply. LG 1.3.0 cannot upgrade to 1.4.3 over USB or OTA; install the current LG minimal firmware image (refreshed automatically with the latest apps on every release) once or install both apps together. [LG firmware guide](docs/LG_FIRMWARE.md#english) Premium P5 and Gen5W are unsupported.

### First installation on a compatible Mobis head unit

Check [engineering mode by model](docs/ENGINEERING.md) first. The [Korean Gen5 Sorento UM Settings apps](docs/ENGINEERING.md#sorento) do not open Engineering Mode with the Veloster N gesture below. Do not enter service commands in a dealer keypad. The My Apps USB switch depends on Mobis services. A driver-accessible path to turn on ADB on these LG units remains unconfirmed.

Park, maintain power and leave the USB cable disconnected. Back up existing records. On compatible Mobis units with My Apps installed, select **My Apps → USB debugging → ON** and skip to the connection instructions. The following menu layout is based on the Korean Veloster N Gen5 unit. Other models can differ.

1. Open **Settings → SW Info/Update**. Find the row with the Update button. Tap the blank area to its left **five times**, then the blank area to its right **once**, all within **10 seconds**. Leave Update untouched. [View the diagram](https://reikop.github.io/revia/?lang=en#engineering).
2. If no prompt appears, wait at least 10 seconds and check the screen and tap positions. Complete the authorized service sign-in for your unit. The calendar year on the unit can affect authentication. Stop if you lack the correct credentials or the menus differ.
3. Open **Engineering Mode → Diagnosis → Factory Test**. Look for the input field and **SEND**. Avoid DTC for Developer, variant coding and factory reset.
4. Enter the following on the head unit. Use one space between the two groups. Press **SEND** after each entry and clear the field before the next one.

| Step | Input | Action |
| --- | --- | --- |
| 1 | `0A 01` | Enter factory mode |
| 2 | `65 01` | Enable USB debugging |
| 3 | `0A 02` | Exit factory mode with debugging enabled |

### Connect and install

Connect the data port using a service cable suitable for your unit. On an Android phone use USB host mode (OTG) and allow USB access. Select **설치** (Install) or run `bash install.sh` on Linux. Authorize only the device you connected. Look for **차 연결됨** in the installer. With [ADB](https://developer.android.com/tools/adb), `adb devices -l` should show **device**. For **unauthorized**, check the prompt on the head unit. For **offline**, reconnect and restart the installer.

Wait until both apps finish installing. Open REVIA from My Apps. A dashboard or Vehicle data screen confirms that it launched. On compatible Mobis units, turn **USB debugging → OFF** and disconnect. If installation stopped before My Apps was available, use the same Factory Test screen and send `0A 01`, `65 00`, `0A 02` individually to turn debugging off.

### After installation

- On compatible non-JSN D-Audio Plus units the first launch of either app starts local collection of factory speed and raw frames, which may contain identifiers. Pause or delete in **Vehicle data**. Upload is optional. [Data and retention](docs/VEHICLE_DATA.md). Unsupported gauges may show zero or a dash.
- On non-JSN D-Audio Plus units, **Overview** shows available readings by default. Explicitly disabled dashboards stay off. Use **Vehicle data → Enable dashboard** to turn yours back on. **GPS dash** is available when no vehicle data arrives.
- [USB and OTA](docs/USB_UPDATE.md#english) require both apps at 1.0.0 or later on jsn_kr, 1.1.0 or later on the [five listed products](docs/VEHICLE_DATA.md#trial-en), or 1.2.0 or later on other compatible D-Audio Plus units. For different app versions or a missing update menu, install both together with a compatible installer. LG updates require both apps at 1.4.0 or later and a signed LG target.
- Restore stock shortcuts and brightness before **삭제** (Uninstall). Back up first, as removal can erase data.
