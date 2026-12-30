# 국내 5세대 엔지니어링 모드 · Engineering mode in Korea

[모델별 조사 결과 / All 110 models](GEN5_MODELS.md) · [차종 검색 / Find your model](https://reikop.github.io/revia/#support) · [설치 안내 / Installation](../INSTALL.md)

**쏘렌토에서 기존 방법으로 진입하지 못했다는 제보가 있습니다.** 제보 차량의 연식과 내비 모델명은 미확인입니다. 국내 더 뉴 쏘렌토 UM 5세대에서 확인된 대체 동작은 아직 없습니다. [쏘렌토 조사 결과](#sorento)에서 내비 모델명을 대조하세요.

2026-12-30에 국내 30개 차종군의 내비 모델 110개를 조사했습니다. [현대 차종 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)과 [기아 차종 목록](https://update.kia.com/KR/KO/updateNoticeView/software-version)에서 차종·사양을 확인하고 배포 목록 117개 조합을 대조했습니다. 설정 앱을 대조한 범위와 실차에서 확인한 범위는 구분합니다.

**먼저 차를 세우고 순정 내비에서 플랫폼과 차량 모델을 확인하세요.** [현대 화면 안내](https://update.hyundai.com/KR/KO/cs/faq/2351)와 [기아 화면 안내](https://update.kia.com/KR/KO/cs/faq/2352)에 따르면 표준형·경제형은 홈에서 **전체 메뉴 → 설정 → 일반 → SW 정보/업데이트**로 이동합니다. 고급형도 전체 메뉴부터 같은 경로입니다. 이 단계에서는 업데이트 버튼을 누르지 않습니다.

### Sorento

[기아 표준형 5세대 설명서](https://ownersmanual.kia.com/ivi/STD_GEN5/AVNT/KOR/Korean/general.html)는 **SETUP → 일반 → SW 정보/업데이트**와 **SETUP → 일반 → 시스템 정보 → 저장 공간**을 별도 화면으로 안내합니다. 설명서의 화면 예시는 K7 계열이며 두 화면에서 엔지니어링 모드를 여는 조작은 안내하지 않습니다.

| 국내 쏘렌토 | 내비 모델명 | 확인 범위 |
| --- | --- | --- |
| 올 뉴 쏘렌토 · 2017 포함 | UMAS·UMBS의 S4AM 계열 | 표준형 4세대. 이 안내의 대상에서 제외 |
| 더 뉴 쏘렌토 일반형 | `UMAS.S5ALN.KR` | 표준형 5세대. 진입 동작 미확인 |
| 더 뉴 쏘렌토 UVO | `UMAS.S5ALC.KR` | 표준형 5세대. 진입 동작 미확인 |
| 더 뉴 쏘렌토 UVO · UM_19MY | `UMBS.S5ALC.KR`, `UMCS.S5ALC.KR` | 표준형 5세대. 진입 동작 미확인 |
| 쏘렌토 MQ4의 5W 사양 | 플랫폼에 5W 표시 | 별도 세대. 이 안내의 대상에서 제외 |

**순정 배포본 대조**　국내 일반형 1종과 UVO 3종의 배포 목록을 확인하고 서로 다른 LG 패키지 2개를 받았습니다. 각 목록에 별도로 실린 내비 APK는 실제로도 0바이트였습니다. 순정 설정 앱의 실행 코드는 확보하지 못했습니다.

**UVO의 단서**　세 모델 모두 국내 K3 UVO와 같은 시스템 패키지를 받습니다. [K3 설정 앱 분석 기록](https://github.com/qlazzarus/stinger-native/blob/2e2a7031826bc9dab33e58ccc97f7adb138ccab8/docs/STINGER_NATIVE_RESEARCH_HANDOFF.md#L1756-L1784)에 따르면 터치 입력을 8초 동안 집계하고 일부 경로는 오디오 모드와 음량도 확인합니다. [원본과 분석 이미지의 관계](https://github.com/qlazzarus/stinger-native/blob/2e2a7031826bc9dab33e58ccc97f7adb138ccab8/docs/STINGER_NATIVE_RESEARCH_HANDOFF.md#L2344-L2356)는 확인되지 않았습니다. 쏘렌토의 터치 위치와 순서, 음량 조건은 이 기록만으로 정할 수 없습니다. 일반형은 별도 패키지입니다.

**화면 제목을 먼저 확인하세요.** [국내 스팅어 UVO 사례](https://www.clien.net/service/board/cm_car/17522599)의 작성자는 본문에서 도착한 화면이 Dealer Mode였다고 설명합니다. 이 화면을 Engineering Mode로 간주하거나 다른 모드의 명령을 입력하지 마세요.

Kia documents **SETUP → General → SW Info/Update** and **General → System info → Storage** as separate screens. The three Korean Sorento UM UVO models share a download with the Korean K3 UVO. The non-UVO unit has a different package. The separately listed navigation APK was empty. We could not inspect the Sorento Settings code. A K3 report describes an eight-second input window and audio checks on one path. Neither the tap locations nor the audio conditions are verified on a Sorento. Check the screen title. Dealer Mode is a separate menu.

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

[모델별 표](GEN5_MODELS.md)에서 **미확인**으로 표시한 국내 107개 모델은 공식 설정 화면 이후의 동작을 해당 사양에서 확인하지 못했습니다. 자료가 추가되면 **차종·연식, 내비 모델명, 시작 화면과 마지막 모드 제목**을 함께 대조합니다. 사진에 차대번호·기기 일련번호·계정·인증 정보가 보이면 가려 주세요.

- **스팅어**의 [국내 실차 기록](https://github.com/qlazzarus/stinger-native/blob/master/docs/STINGER_NATIVE_RESEARCH_HANDOFF.md)은 진입 사례를 보고하지만 첫 조작을 공개하지 않았습니다. 쏘렌토나 K3에 적용할 근거도 없습니다.
- **코나 EV**의 [해외 2018년형 사례](https://n-cars.net/forums/threads/radio-engineer-mode-android.2406/post-43418)는 업데이트 버튼 양옆을 사용합니다. 국내 `OSAE.S5AMC.KR`의 절차로 확인되지 않았습니다.

For the remaining 107 Korean models, the manufacturer documents the SW information screen. We could not verify a gesture for the exact unit. The linked Stinger report confirms reaching the menu without publishing the first steps. Overseas Kona EV reports do not establish the Korean procedure. If sharing evidence, include the model year, navigation model, starting screen and final mode title. Hide personal information and service credentials.
