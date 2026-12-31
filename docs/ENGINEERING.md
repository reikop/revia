# 국내 5세대 엔지니어링 모드 · Engineering mode in Korea

[모델별 조사 결과 / All 110 models](GEN5_MODELS.md) · [차종 검색 / Find your model](https://reikop.github.io/revia/#support) · [지원 차량과 설치 경로 / Supported vehicles](../SUPPORT.md) · [설치 안내 / Installation](../INSTALL.md)

**국내 더 뉴 쏘렌토 UM**의 순정 일반형·UVO 앱에서 [딜러 키패드 요청과 ADB 메뉴](#sorento)를 확인했습니다. 벨로스터 N의 조작으로는 이 두 앱에서 엔지니어링 모드가 열리지 않습니다. 일반 운전자가 처음부터 USB 디버깅을 켤 수 있는 절차는 아직 확인하지 못했습니다.

2026-12-30에 국내 30개 차종군의 내비 모델 110개를 조사했습니다. [현대 차종 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)과 [기아 차종 목록](https://update.kia.com/KR/KO/updateNoticeView/software-version)에서 차종·사양을 확인하고 배포 목록 117개 조합을 대조했습니다. 설정 앱을 대조한 범위와 실차에서 확인한 범위는 구분합니다.

**먼저 차를 세우고 순정 내비에서 플랫폼과 차량 모델을 확인하세요.** [현대 화면 안내](https://update.hyundai.com/KR/KO/cs/faq/2351)와 [기아 화면 안내](https://update.kia.com/KR/KO/cs/faq/2352)에 따르면 표준형·경제형은 홈에서 **전체 메뉴 → 설정 → 일반 → SW 정보/업데이트**로 이동합니다. 고급형은 [차종별 메뉴 이름](#premium)을 확인하세요. 이 단계에서는 업데이트 버튼을 누르지 않습니다.

### Sorento

[기아 표준형 5세대 설명서](https://ownersmanual.kia.com/ivi/STD_GEN5/AVNT/KOR/Korean/general.html)는 **SETUP → 일반 → SW 정보/업데이트**와 **SETUP → 일반 → 시스템 정보 → 저장 공간**을 별도 화면으로 안내합니다. 설명서의 화면 예시는 K7 계열이며 두 화면에서 엔지니어링 모드를 여는 조작은 안내하지 않습니다.

| 국내 쏘렌토 | 내비 모델명 | 확인 범위 |
| --- | --- | --- |
| 올 뉴 쏘렌토 · 2017 포함 | UMAS·UMBS의 S4AM 계열 | 표준형 4세대. 이 안내의 대상에서 제외 |
| 더 뉴 쏘렌토 일반형 | `UMAS.S5ALN.KR` | 표준형 5세대 · 설정 앱 분석 |
| 더 뉴 쏘렌토 UVO | `UMAS.S5ALC.KR` | 표준형 5세대 · 설정 앱 분석 |
| 더 뉴 쏘렌토 UVO · UM_19MY | `UMBS.S5ALC.KR`, `UMCS.S5ALC.KR` | 표준형 5세대 · 설정 앱 분석 |
| 쏘렌토 MQ4의 5W 사양 | 플랫폼에 5W 표시 | 별도 세대. 이 안내의 대상에서 제외 |

**왜 기존 동작으로 열리지 않나요?** 일반형과 UVO에서 `Setting.apk`와 실행 코드 `Setting.odex`가 각각 동일했습니다. 하단 빈 영역은 오른쪽 입력을 먼저 세며, 왼쪽부터 5번 누르는 동작은 요청을 만들지 않습니다. 기본 엔지니어링 모드 경로는 AV 꺼짐 상태와 메인 미디어 음량을 검사하고, 조사한 양산 설정에서는 이 조건이 맞아도 앱 실행 전에 종료합니다. 라디오 음량만 바꾸면 해결된다고 안내할 근거가 없습니다.

**딜러 키패드 요청** · 정차 후 아래 항목이 보일 때만 확인하세요. 이 동작으로 엔지니어링 모드나 USB 디버깅이 열리는지는 확인되지 않았습니다.

1. **SETUP → 일반 → SW 정보/업데이트**를 엽니다.
2. 오른쪽 목록에서 **펌웨어 버전**과 **플랫폼** 행을 찾습니다. **소프트웨어 버전**은 별도 항목입니다. 아래의 **업데이트 확인**과 **업데이트** 버튼은 누르지 않습니다.
3. 첫 터치부터 **3초 이내**에 **펌웨어 버전 5회 → 플랫폼 1회**를 짧게 누르면 설정 앱이 딜러 키패드를 요청합니다. 키패드가 뜨면 여기서 멈추세요. 이후 절차는 해당 차량의 정비 안내를 따르세요.

두 사양의 실행 코드에서 카운터와 타이머 입력을 각각 12가지로 모의 재생했습니다. 3초를 넘기거나 펌웨어 버전을 4번 또는 6번 누른 경우에는 요청이 없었습니다. 앞서 다른 차종 자료에서 인용했던 8초를 이 화면에 적용하지 않습니다.

#### 쏘렌토의 USB 디버깅

| 현재 보이는 화면 | 순정 앱에서 확인한 범위 |
| --- | --- |
| 숫자 키패드 | 정비용 인증을 요청한 단계입니다. 인증 정보는 차량 정비 안내를 따르세요. |
| Dealer Mode | 목록에 Diagnosis가 있어도 ADB Connect Type은 없습니다. 벨로스터 N의 Factory Test 입력을 사용하지 마세요. |
| Engineering Mode | 검토한 양산 사양은 일반 목록에 ADB 항목을 추가하지 않습니다. 별도 권한으로 목록이 보이는 경우에도 이 앱은 USB 선택 행을 숨깁니다. |
| CTS Test | **이미 정식 접근 권한이 있는 경우**에 한해, 별도 시험 앱의 **ADB Connect Type → USB(Device Mode)**에서 USB 전환을 요청합니다. 일반 운전자 메뉴에서 이 앱을 여는 절차는 확인되지 않았습니다. |

두 배포본의 순정 앱을 분석한 결과입니다. **실차에서 전환과 통신은 미검증**입니다. REVIA 내 앱의 기존 USB 디버깅 스위치는 모비스 서비스용입니다. 이 LG 내비의 최초 연결 수단으로 안내하지 않습니다.

정식 절차로 USB 연결이 허용된 경우 PC의 [Android 플랫폼 도구](https://developer.android.com/tools/adb?hl=ko)에서 `adb devices -l`로 상태를 확인하세요. 내비가 `device`로 표시돼야 ADB가 연결된 상태입니다. `unauthorized`는 내비에서 해당 PC를 승인해야 하는 상태이며 `offline`은 아직 통신할 수 없는 상태입니다. USB 충전이나 화면의 선택 표시만으로는 연결을 확인할 수 없습니다.

**설치 경로:** 일반 메뉴로 ADB를 열 수 없는 양산 국내 LG 내비 61개 모델에는 [국내 LG 내비 최소 펌웨어 업데이트 안내](LG_FIRMWARE.md)를 사용합니다. 16개 배포본·두 코드 세대 전수 조사에서 정상 메뉴 ADB 경로는 확인되지 않았고, 같은 최소 `upgrade.lgk` SD 방식이 적용 가능했습니다. 모델별 최소 이미지 16개를 생성·검증했으며, 실차 확인 전까지 다른 모델용 이미지를 혼용하지 않습니다. [지원 차량과 설치 경로](SUPPORT.md)

[국내 쏘렌토 LG 신호 범위](compatibility/koecn.md#sorento) · [국내 LG 최소 펌웨어](LG_FIRMWARE.md) · [지원 차량과 설치 경로](SUPPORT.md)

The two Korean Sorento UM packages have identical Settings layouts and executable code. The Veloster N sequence produces no request here. The reviewed production configuration also stops the basic engineering launch even if its audio checks pass.

**Dealer keypad request only.** While parked, open **SETUP → General → SW Info/Update**. If both rows are visible, tap **Firmware Version five times, then Platform once**, within **three seconds** of the first tap. Software Version is a separate row. Leave the update buttons untouched. Stop at the prompt. We replayed the counters offline. In-car entry, Engineering Mode access and USB debugging remain unverified.

**USB debugging.** The reviewed Dealer Mode and production Engineering Mode menus omit ADB. The engineering app also hides its USB option on these units. A separate **CTS Test** app offers **ADB Connect Type → USB(Device Mode)** for authorized service use. We could not establish a normal driver menu path into that app. The existing My Apps switch uses a Mobis service. After an authorized connection, check for `device` in [`adb devices -l`](https://developer.android.com/tools/adb). The selected option alone does not confirm a connection.

### LG

배포 목록에서 아래 25개 모델은 해당 쏘렌토 사양과 **같은 LG 시스템 파일**을 가리킵니다. 쏘렌토 UM 2개 공용 패키지(일반형 8개, UVO 21개)에는 29개 모델이 포함됩니다. 나머지 32개 모델은 14개 별도 패키지이며, 61개 전체 배포본 조사에서도 두 코드 세대 모두 정상 메뉴 ADB 경로가 확인되지 않았습니다. 차량에 실제로 설치된 설정 앱과 옵션, 해당 모델의 실차 업데이트 수락 여부는 별도 확인 전까지 미확인입니다. 모델별 최소 이미지 16개는 [국내 LG 최소 펌웨어 안내](LG_FIRMWARE.md)에 정리했습니다.

| 공통 배포본 / Shared download | 해당 차종 / Vehicle | 내비 모델명 앞부분 / Model prefix |
| --- | --- | --- |
| 일반형 · `S5ALN.KR` | K3, 니로, 레이, 모닝, 스토닉, 스포티지 | BDAS, DECH, TAMAS, TAMBS, JABS, YBBS, QLCS |
| UVO · `S5ALC.KR` | K3, K5, 니로, 모닝, 모하비, 스토닉, 스포티지, 카니발 | BDAS, BDBS, JFCH, JFDS, DEAE, DEAP, DEBE, DECH, JACS, HMAS, HMBS, YBCS, QLCS, QLDS, QLES, QLFS, YPCS, YPDS |

These 25 Korean units point to the same two LG downloads as the Sorento (29 models across the two shared packages). The other 32 models use 14 separate packages. The full 61-model package survey found no normal-menu ADB path in either of the two code generations. Installed configuration, option handling, in-car update acceptance and vehicle data still need separate evidence for each model. Match the full model in the [catalogue](GEN5_MODELS.md).

### Stinger

스팅어 **`CKCS.S5ALC.KR`**은 [보고된 기기](https://github.com/qlazzarus/stinger-native/blob/2e2a7031826bc9dab33e58ccc97f7adb138ccab8/docs/STINGER_NATIVE_RESEARCH_HANDOFF.md#L59-L66)에서 [엔지니어링 모드 진입 사례](https://github.com/qlazzarus/stinger-native/blob/2e2a7031826bc9dab33e58ccc97f7adb138ccab8/docs/STINGER_NATIVE_RESEARCH_HANDOFF.md#L143)가 있습니다. 첫 조작은 공개되지 않았습니다. 이 결과를 다른 스팅어나 쏘렌토에 적용할 수 없습니다. [다른 스팅어 사례](https://www.clien.net/service/board/cm_car/17522599)는 본문에서 Dealer Mode로 설명합니다. 화면 제목을 확인하세요.

An external report confirms entry on one CKCS unit. It does not publish the first steps or establish that REVIA runs there. Dealer Mode and Engineering Mode have different titles.

### Premium

- **K9 RJ** · [기아 차종별 설명서](https://ownersmanual.kia.com/ivi/PREM_GEN5/AVNT/RJ/KOR/Korean/system008.html)는 **홈 → 설정 → 일반 → 소프트웨어 정보**로 안내합니다.
- **넥쏘 FE** · [현대 차종별 설명서](https://ownersmanual.hyundai.com/ivi/PREM_GEN5/AVNT/FE/KOR/Korean/system008.html)는 **홈 → 설정 → 일반 → SW 정보/업데이트**로 안내합니다.

두 차종 모두 인증창 진입 동작은 미확인입니다. 하단 버튼 수만으로 진입 방법을 판단할 수 없습니다.

2026-12-31 · K9의 국내 P5 배포본 전체(152개 파일)를 검산했습니다. `.lgk` 항목은 없고 `AppUpgrade`, `mango-rootfs.tar`, `mango-rwdata.tar`, `HU/firmware/update.tar.gz` 등으로 구성됩니다. 152개 중 148개가 Teruten `TER` 꼬리로 덮여 있고, 꼬리는 5세대W TE2와 같은 메타데이터 계열이지만 본문 AES 키는 차량 키 파일(CredMan)에서 공급되고(16 B 키를 RSA로 감싼 `0x4000` B 키 파일), P5 공개키는 배포 지역이 달라도 같지만 본문 키는 지역별로 따로 있어 배포본만으로는 해제하지 못했습니다. 패키지 구성은 LGE Mango 계열과 일치하나 내부 설정 앱과 메뉴 구성은 아직 확인하지 못했습니다. 기존 `.lgk` SD 업데이트 절차를 P5에 적용하지 않습니다. 넥쏘는 같은 배포 목록만 대조했습니다.

For Korean Premium Gen5, open **Home → Settings → General**, then **Software Information** on the K9 or **SW Info/Update** on the NEXO. The manuals establish the visible settings screens only. The K9 P5 package was verified as 152 files; 148 carry a Teruten `TER` trailer of the same metadata family as Gen5W TE2, but the body AES key is supplied from the vehicle key file (CredMan; a `0x4000`-byte file wrapping a 16-byte key with RSA), and is absent from the public package. The P5 public key is shared across regions, while the body key differs by region. The package layout matches LGE Mango, while the internal settings apps and menus remain unverified. Do not apply the `.lgk` SD update procedure to P5.

### STDGEN5

다음 세 모델의 **STDGEN5 시스템**에서 같은 설정 앱을 사용하는 배포본을 확인했습니다. 세 파일 전체가 일치하고, 설정 앱에서 아래 동작을 처리하는 코드와 화면 배치를 확인했습니다. 각 차량의 실제 탑재 파일과 실차 진입은 미확인입니다.

| 차종 / Vehicle | 내비 모델명 / Model | 조사 범위 / Scope |
| --- | --- | --- |
| 현대 벨로스터 N / Veloster N | `JSNAS.S5AMC.KR` | STDGEN5 |
| 현대 아반떼 AD PE / Avante AD PE | `ADBS.S5AMC.KR` | STDGEN5 |
| 현대 코나 2019 / Kona OS19 | `OSBS.S5AMC.KR` | STDGEN5 |

1. **SW 정보/업데이트** 화면 아래쪽에서 업데이트 버튼이 있는 줄의 양 끝을 확인합니다. [위치 그림](../INSTALL.md#first-install)을 참고하세요.
2. 첫 터치부터 **10초 안에 왼쪽 끝 빈 영역을 짧게 5번, 오른쪽 끝 빈 영역을 1번** 누릅니다. 가운데 버튼은 누르지 않습니다.
3. 입력창이 표시되면 해당 내비에 허용된 정비용 인증 절차를 따릅니다. 화면 구성이 다르거나 인증 절차를 모르면 여기서 멈춥니다.

같은 차명의 다른 모델이나 **D-Audio Plus**용 시스템에는 별도 확인이 필요합니다. 코나 EV와 일반 벨로스터도 위 표에 포함되지 않습니다. 이 결과는 신호 시험 사양이나 설치 가능 여부와 무관합니다.

The three **STDGEN5** packages above share the same system file. The Settings layout and handler support this gesture in the reviewed package. In-car operation remains unverified. Park first. On **SW Info/Update**, tap the blank area at the left end of the bottom Update row **five times**, then the right end **once within 10 seconds** of the first tap. Leave Update untouched. Use the authorized service sign-in for your unit. Stop if the screen differs or you lack those instructions. This finding does not cover separate D-Audio Plus packages or other variants.

### Unconfirmed

[모델별 표](GEN5_MODELS.md)에서 **미확인**으로 표시한 사양은 엔지니어링 모드 진입 동작을 확인하지 못했습니다. 자료가 추가되면 **차종·연식, 내비 모델명, 시작 화면과 마지막 모드 제목**을 함께 대조합니다. 사진에 차대번호·기기 일련번호·계정·인증 정보가 보이면 가려 주세요.

- **코나 EV**의 [해외 2018년형 사례](https://n-cars.net/forums/threads/radio-engineer-mode-android.2406/post-43418)는 업데이트 버튼 양옆을 사용합니다. 국내 `OSAE.S5AMC.KR`의 절차로 확인되지 않았습니다.

Unconfirmed means the entry gesture has not been verified for that exact unit. Overseas Kona EV reports do not establish the Korean procedure. If sharing evidence, include the model year, navigation model, starting screen and final mode title. Hide personal information and service credentials.
