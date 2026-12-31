<h1 align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/revia-dark.svg">
    <img src="docs/images/revia-light.svg" alt="REVIA" width="336">
  </picture>
</h1>
<p align="center"><strong>현대·기아 순정 5세대 내비게이션용 앱</strong><br>
<a href="https://reikop.github.io/revia/">21개 화면 둘러보기</a> · <a href="https://reikop.github.io/revia/#support">내 차 내비 찾기</a> · <a href="INSTALL.md">호환성</a> · <a href="README_en.md">English</a></p>

REVIA는 순정 내비 화면에 주행 정보와 음악을 표시합니다. 계기판의 **전체 목록**에서 화면을 고르고 **설정 → 화면**에서 즐겨찾기를 정하세요. **REVIA 내 앱**에서 음장과 밝기를 조절하고 자주 쓰는 앱을 열 수 있습니다.

**[REVIA 1.4.3 변경 내역](docs/releases/v1.4.3.md)** · [최신 정식판](https://github.com/reikop/revia/releases/latest) · [설치 방법과 삭제](INSTALL.md) · [USB·OTA 업데이트](docs/USB_UPDATE.md) · [1.4.3 소스 ZIP](https://github.com/reikop/revia/archive/refs/tags/v1.4.3.zip)

**첫 설치**　[Windows](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-windows.zip) · [macOS](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-mac.zip) · [Linux](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-linux.zip) · [Android](https://github.com/reikop/revia/releases/download/v1.4.3/revia-installer-android.apk)

아래 설명은 **1.4.3** 기준입니다. 다운로드 전에 [정식판](https://github.com/reikop/revia/releases/latest)의 버전을 확인하세요. 호환되는 내비에는 설치기 하나로 계기판과 내 앱을 함께 설치합니다. **1.4.3은 실차 검증 전입니다.** JSN 외의 호환 D-Audio Plus는 첫 실행부터 원본 신호를 내비에 저장합니다. 전송 전에는 사용자가 확인합니다. [수집 중지와 삭제](docs/VEHICLE_DATA.md)

### 내비에 처음 설치하시나요?

[차량별 설치 조건](docs/SUPPORT.md)에서 내비 모델명을 먼저 확인하세요. USB 디버깅을 지원하는 모비스 기기는 [설치 안내](INSTALL.md)를 따르세요. **국내 LG 61개 모델**은 순정 서비스와 권한을 따로 확인해야 합니다. **LG SD 시험 이미지 16개와 SD 제작 도구는 릴리즈마다 최신 두 앱을 자동으로 넣어 갱신합니다.** 현재 이미지에는 1.4.3이 들어 있으며, LG 1.3.0에서 USB·OTA로 바로 1.4.3을 설치할 수는 없으므로 최신 이미지를 한 번 설치하거나 두 앱을 함께 설치하세요. [LG 기능별 조건](docs/compatibility/koecn-features.md)

[차종별 엔지니어링 모드](docs/ENGINEERING.md) · [벨로스터 N 터치 위치와 SEND 순서](https://reikop.github.io/revia/#engineering) · [연결 확인과 문제 해결](INSTALL.md#connect)

| 계기판 전체 목록 | REVIA 내 앱 |
| --- | --- |
| ![기본 20개 화면과 차량 데이터 수집](docs/images/screens-ko.png) | ![REVIA 내 앱](docs/images/my-apps-ko.png) |

### LG SD카드 생성기 미리보기

개발 중인 생성기에서 내비 모델을 고르면 예상 다운로드 용량이 표시됩니다. **최종 확인 후 선택한 이미지 한 개만** 받습니다. 기존 시험 파일은 모델에 따라 약 0.94~1.81 GB이며, 아래 쏘렌토 UM UVO 예시는 약 1.81 GB입니다.

![LG SD카드 생성기에서 쏘렌토 UM UVO를 선택해 이미지 1개와 예상 용량 1.81 GB를 확인하는 화면](docs/images/lg-sd-picker-ko.png)

## 지원 차량 목록

[차종·내비 모델명 검색](https://reikop.github.io/revia/#support) · [지원 차량과 설치 경로](docs/SUPPORT.md) · [모델별 신호 지원 현황](docs/GEN5_MODELS.md) · [자동 판별 방식과 시험 결과](docs/GPS.md)

REVIA 1.4.3은 **국내 30개 차종군의 5세대 내비 110개**를 구분합니다. 싼타페 TM 시험 표시를 포함해 90개 모델에서 신호를 하나 이상 읽는 경로가 있습니다. 같은 차종도 내비 사양에 따라 읽을 수 있는 신호가 다릅니다. 순정 내비의 **설정 → SW 정보/업데이트**에서 모델명을 확인하세요.

<!-- gen5:start -->
| 내비 사양 | 모델 수 | 현대 | 기아 |
| --- | ---: | --- | --- |
| 표준형 | 83 | i30, i40, 그랜드 스타렉스, 그랜저, 맥스크루즈, 베뉴, 벨로스터, 싼타페, 쏘나타, 아반떼, 아이오닉, 엑센트, 코나, 투싼 | K3, K5, K7, 니로, 레이, 모닝, 모하비, 스토닉, 스팅어, 스포티지, 쏘렌토, 카니발 |
| 경제형 | 22 | 그랜드 스타렉스, 아반떼, 아이오닉 | K3, K5, K7, 니로, 모닝, 스토닉, 스포티지, 쏘울, 카니발, 카렌스 |
| 고급형 | 5 | 넥쏘 | K9 |
<!-- gen5:end -->

**1.4.0**에서 경제형 22개와 고급형 5개를 추가했습니다. 모델을 고르면 표시만 바뀝니다. 설치에는 Android API 17과 호환되는 순정 차량 서비스가 필요합니다. K9·넥쏘의 고급형 P5와 5세대 와이드(Gen5W)는 설치를 지원하지 않습니다. [신호 시험 대상](docs/SIGNALS.md)

[![아반떼 AD 표준형 모비스와 경제형 LG의 첫 설치 방법 및 RPM 신호 비교](docs/images/model-compare-ko.png)](https://reikop.github.io/revia/?compare=ADAS.S5AMN.KR,ADAS.S5ALN.KR#support)

그림을 누르면 아반떼 AD 두 사양의 비교표가 열립니다. **내비 제조사**에서 모비스와 LG를 구분할 수 있습니다. 모비스는 PC·휴대폰 설치기, LG는 시험용 SD카드로 표시됩니다. [그랜저 IG 하이브리드 세 사양 비교](https://reikop.github.io/revia/?compare=IGAH.S5AMC.KR,IGBH.S5AMC.KR,IGAH.S5AMN.KR#support)

### 자동 게이지

벨로스터 N(`jsn_kr`) 외의 호환 기기에서 **전체 조망**을 열면 지금 받을 수 있는 값만 보입니다. 신호가 없으면 **GPS 계기판**으로 속도와 거리를 확인하세요. 직접 꺼 둔 계기판과 저장한 시작 화면은 그대로 유지합니다.

| 신호 수신 중 | 신호가 끊긴 뒤 |
| --- | --- |
| ![자동 게이지의 유효 항목 15개](docs/images/auto-gauges-ko.png) | ![신호 대기와 GPS 계기판 버튼](docs/images/auto-wait-ko.png) |

두 화면은 800×480 에뮬레이터의 모의 입력입니다. 제품별 프로필이 없어도 C7 신호가 12가지 참조 형식 중 하나와 반복해서 맞으면 시험값을 표시합니다. 3가지 형식은 속도·공기압 등을 포함한 계기를, 9가지 형식은 회전수·냉각수 온도·전압을 지원합니다. [판별 기준과 한계](docs/VEHICLE_DATA.md#trial)

**싼타페 TM · 1.4.1에서 추가**　`tm_kr` 주행 보고서 두 건을 재생해 자동 게이지에 배터리 전압·SOC, 속도, RPM, 냉각수 온도, 가속 페달, 오일 온도 시험 표시를 추가했습니다. 배터리 외의 표본은 드물었고 오일 온도는 한 건에서만 읽혔습니다. 조향각은 이번 자료로 확인하지 못했습니다. **보고서를 전송하지 않아도 게이지가 작동합니다.** [시험 범위와 수집 방식](docs/VEHICLE_DATA.md#tm)

![싼타페 TM 전체 조망과 자동 게이지 7개, 에뮬레이터 모의 입력](docs/images/tm-gauges-ko.png)

**전체 조망 → 자동 게이지**의 모의 신호 예시입니다. 실차에서는 최근에 수신한 유효값만 표시합니다. 1.4.1부터 여러 신호가 한꺼번에 들어오면 오래 저장하지 못한 항목을 먼저 기록합니다. 기존 보고서는 다시 보내지 않아도 됩니다.

### REVIA GPS 0.1.4와 자동 판별

REVIA 1.4.3은 **설정 → 정보**에서 차종과 내비 제조사를 따로 표시합니다. LG 내비가 순정 차량 코드를 제공하면 차종 판별에 사용합니다. 공통 기기명만 확인되면 미확인으로 남깁니다. **차량 데이터 수집 → GPS 계기판**에서는 i30 PD처럼 후보가 여러 개일 때 직접 모델을 선택할 수 있습니다. 선택은 표시용입니다. [PC에서 판별하기](docs/GPS.md)

[독립 GPS 시험 앱 0.1.4 다운로드](https://github.com/reikop/revia/releases/download/v1.4.3/REVIA-GPS-API17.apk) · 내비에서 일반 앱 설치와 실행이 허용된 경우에만 사용하세요. 위치 권한만 요청합니다. 전체 설치기와 USB·OTA에 별도 APK가 들어 있지는 않습니다.

| 벨로스터 N · 실차 기기 정보 재생 | 기아 K5 · LG 기기 정보 모의 입력 |
| --- | --- |
| ![벨로스터 N과 모비스 판별 예시](docs/images/gps-jsn-ko.png) | ![K5와 LG 판별 예시](docs/images/gps-ko.png) |

두 화면은 에뮬레이터에서 모의 GPS를 사용했습니다.

### 내비 제품별 차량 신호 개발 현황

아래 차량은 차량 신호 해석을 개발 중입니다. 벨로스터 JS·아반떼 AD PE·투싼 TL FL·베뉴 QX의 내비 제품명은 추정값입니다.

<!-- vehicles:start -->
**REVIA 실차 확인 완료 · 0개 차종**

| 차종 | 내비 제품명 | 내비 제조사 | 첫 설치 방법 | 지원 상태 |
| --- | --- | --- | --- | --- |
| 현대 벨로스터 N (JSN) | `jsn_kr` | 모비스 | PC·휴대폰 설치기 | 개발 중 |
| 현대 i30 (PD) | `pd_kr` | 모비스 | PC·휴대폰 설치기 | 개발 중 |
| 현대 벨로스터 2018 (JS) | `js_kr` | 모비스 | PC·휴대폰 설치기 | 개발 중 · 제품명 추정 |
| 현대 아반떼 2019 (AD PE) | `adpe_kr` | 모비스 | PC·휴대폰 설치기 | 개발 중 · 제품명 추정 |
| 현대 투싼 2018 (TL FL) | `tlfl_kr` | 모비스 | PC·휴대폰 설치기 | 개발 중 · 제품명 추정 |
| 현대 베뉴 (QX) | `qx_kr` | 모비스 | PC·휴대폰 설치기 | 개발 중 · 제품명 추정 |
| 현대 싼타페 TM | `tm_kr` | 모비스 | PC·휴대폰 설치기 | 개발 중 |
| 기아 올 뉴 K7 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 K7 경제형 (2017) | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 K7 표준형 일반 (2019) | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 K7 표준형 UVO (2019) | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 올 뉴 K7 하이브리드 일반형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 올 뉴 K7 하이브리드 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 K7 하이브리드 2018 일반형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 K7 하이브리드 2018 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 쏘렌토 UM 일반형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 쏘렌토 UM UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 현대 그랜드 스타렉스 TQ 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 현대 아반떼 AD 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 현대 아이오닉 하이브리드 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 K3 YD 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 K5 JF 경제형 (2015·2017·2018) | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 K5 하이브리드 경제형 (2016·2018) | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 니로 하이브리드 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 모닝 JA 경제형 (2017) | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스토닉 YB 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스팅어 CK 표준형 일반 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스팅어 CK 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스포티지 QL 경제형 (2015·2017) | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 쏘울 PS 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 카니발 YP 경제형 (2017·2018) | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 카렌스 RP 경제형 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 올 뉴 K3 BD 표준형 일반 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 올 뉴 K3 BD 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 올 뉴 K3 BD 2019 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 K5 JF 2018 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 K5 하이브리드 2018 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 니로 하이브리드 2019 표준형 일반 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 니로 하이브리드 2019 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 니로 플러그인 하이브리드 2019 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 니로 EV 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 레이 TAM 표준형 일반 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 모닝 JA 2019 표준형 일반 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 모닝 JA 2019 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 모하비 HM 2019 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스토닉 YB 2019 표준형 일반 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스토닉 YB 2020 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스포티지 QL 2017 표준형 일반 | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스포티지 QL 2017 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스포티지 QL 부분변경 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 스포티지 QL 2020 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
| 기아 더 뉴 카니발 YP 표준형 UVO | `koecn` | LG | SD카드(시험) | 개발 중 |
<!-- vehicles:end -->

i30 PD는 공개 주행 기록을 재생했고 JS·AD PE·TL FL·QX는 모의 신호로 시험했습니다. 연식과 사양, 실제 수신 형식에 따라 표시값이 달라질 수 있습니다. [시험 범위와 한계](docs/VEHICLE_DATA.md#trial)

**업데이트**　두 앱이 모두 벨로스터 N 국내용 1.0.0 이상, 추가 5개 제품 1.1.0 이상, 기타 호환 D-Audio Plus 1.2.0 이상이면 [USB·OTA](docs/USB_UPDATE.md)를 사용할 수 있습니다. LG는 두 앱 모두 1.4.0 이상이고 LG용 서명이 있는 경우에 갱신할 수 있습니다. [호환성 확인](INSTALL.md) · [목록 관리 방법](docs/VEHICLE_DATA.md#vehicle-list)

### 1.4.3에서 달라진 휴대폰 연결

**연결 다시 확인**을 눌러도 내비가 IP 주소를 받는 동안 연결을 유지합니다. 장치 생성은 최대 6초, 이후 주소 할당은 최대 18초 기다립니다. 이전 버전에서 테더링이 계속 끊겨 업데이트를 받기 어렵다면 [USB 업데이트](docs/USB_UPDATE.md#usb-메모리로-업데이트)를 이용하세요.

![블루투스 인터넷 주소 할당을 기다리는 휴대폰 연결 화면, 에뮬레이터 모의 입력](docs/images/pan-dhcp-ko.png)

### 차량 신호 시험하기

**1.4.0에서 추가** · 그랜저 IG 하이브리드 블루링크 `IGAH.S5AMC.KR`와 `IGBH.S5AMC.KR`은 **그랜저 · HEV**를 선택하세요. 속도는 **엔진 제어기 · EMS11**을 직접 선택하세요. 일반형 `IGAH.S5AMN.KR`의 전달 경로는 미확인입니다.

내비게이션 펌웨어를 최신 버전으로 업데이트하시길 권장합니다.

호환 D-Audio Plus 내비에서 정차 후 **전체 목록 → 차량 데이터 수집 → 신호 시험**을 여세요. [국내 11개·해외 5개 차종의 시험표](docs/SIGNALS.md)에서 지역과 내비 사양이 맞는 항목을 선택하면 **신호 상세**에서 수신값과 주소를 함께 볼 수 있습니다. 30개 선택 항목으로 묶은 41개 분석 사양 중 40개에서 C7 속도 입력을 시험할 수 있습니다. 자동 게이지와 별개로 직접 선택한 입력을 우선합니다. [사용법](docs/VEHICLE_DATA.md) · [차종별 비교](https://reikop.github.io/revia/#support)

![합성 입력으로 시험한 쏘나타 LF HEV의 신호 상세](docs/images/gen5-details-ko.png)

**[국내 LG 내비 61개 모델](docs/compatibility/koecn.md)**에서 속도·시동·변속 레버 등을 읽는 경로를 대조했습니다. 쏘렌토 UM의 긴 초기 응답도 처리합니다. RPM은 표준형 37개에서 원시 코드이며 니로 EV 2개와 경제형 22개에서는 미확인입니다. 국내 LG에서는 해외형 C7 프로필을 선택하지 마세요. 실차 수신은 검증 전입니다.

**LG 차량 신호 → 휴대폰 연결**에서 시스템 권한이 있는 경우 순정 PAN 서비스를 켜거나 복원할 수 있습니다. 계기판 글꼴을 앱에서 변경하고 내 앱에서 지원되는 순정 설정 화면을 열 수 있습니다. [기능별 제한](docs/compatibility/koecn-features.md)

플로팅 창만 쓰는 동안에도 수신값을 바탕으로 주행을 측정합니다. 휴대폰 웹앱과 설치기의 한·영 표시를 보완했습니다. [이용 통계](docs/USAGE.md)는 기본으로 꺼져 있으며 설정에서 참여하거나 중단할 수 있습니다.

### 내 차가 목록에 없나요?

새 차종을 등록하려면 속도·RPM 등 차량 신호가 어떤 값으로 전달되는지 확인할 데이터가 필요합니다. 보내주신 데이터를 분석해 해당 차량에서 계기판이 정상 작동하도록 최대한 빠르게 지원하겠습니다.

1. 벨로스터 N 외의 호환 D-Audio Plus 내비에서 설치 후 **내 앱 또는 REVIA가 처음 열리면 자동 수집**이 시작됩니다. 화면을 닫아도 이어지며 자료는 내비에만 저장됩니다. 정차 후 **전체 목록 → 차량 데이터 수집**에서 남은 구간을 보거나 일시 정지·삭제할 수 있습니다. 차종과 연식은 선택 사항입니다.
2. 평소처럼 운전하세요. 정차 20초, 저속 20초, 일반 주행 40초, 가속과 감속 각 10초의 유효 표본을 확인합니다. 조건을 채우려고 별도로 운전할 필요는 없습니다. 순정 속도 또는 원본 신호를 받지 못하면 진행이 멈춥니다.
3. **100%**가 되면 자동 수집이 멈추고 **분석 자료 전송**이 활성화됩니다. 정차 후 휴대폰 인터넷을 연결하고 내용을 확인해 한 번에 보내세요. 성공하면 접수번호가 표시됩니다. [수집 항목과 삭제 방법](docs/VEHICLE_DATA.md)

100%는 분석 자료가 준비되었다는 뜻입니다. **완벽 호환**은 해당 차종·연식·사양에서 표시값과 기능을 실차로 검증한 뒤 표시합니다.

## 차량 연결 없이 쓰는 웹앱

**내 차 → GPS 계기판**에서 측정 시작을 누르고 위치 권한을 허용하면 휴대폰으로 속도·거리·시간·평균 속도를 확인할 수 있습니다. 위치를 저장하거나 전송하지 않으며 화면을 떠나면 측정을 일시 정지합니다.

**내 차 → 소모품 관리**에서 현재 누적 거리와 교체할 항목을 등록하세요. 예정일과 예정 거리 중 먼저 다가오는 기준으로 30일 또는 500km 이내에 앱에서 알려드립니다. 일정은 이 브라우저에만 저장됩니다.

<p><img src="docs/images/phone-gps.png" width="235" alt="휴대폰 GPS 계기판 예시"> <img src="docs/images/phone-care.png" width="235" alt="소모품 교체 일정 예시"></p>

[웹앱 빌드 안내](webapp/README.md) · 전용 경로 `/revia/` · 서버 공개 전입니다. 웹앱 **설정 → 차량 게이지 / 서킷**에서 필요한 화면만 켤 수 있습니다.

## 계기판 21개

전체 조망의 **차량 데이터 수집 → 기본 배치로 전환**을 누르면 기존 배치가 열립니다. **전체 목록 → 차량 데이터 수집 → 자동 게이지로 전환**으로 복원하세요. 같은 메뉴에서 계기판만 끄거나 켤 수 있습니다. 원본 신호 수집은 별도입니다. 기존 배치의 미수신 값은 0 또는 —로 보일 수 있습니다. 벨로스터 N 국내용은 원래 배치를 유지합니다.

처음에는 20개 화면을 표시합니다. 서킷과 와인딩은 **설정 → 화면 → 서킷**을 체크하면 사용할 수 있습니다. 기존 화면 설정과 기록은 유지됩니다.

[화면을 하나씩 넘겨 보기](https://reikop.github.io/revia/#screens) · 계기판에서 표시할 값은 정차 후 설정하세요.

<table>
<tr>
<td width="33%"><img src="docs/images/screens/ko/01-overview.png" alt="전체 조망" width="100%"><br><b>01　전체 조망</b></td>
<td width="33%"><img src="docs/images/screens/ko/02-f1.png" alt="F1" width="100%"><br><b>02　F1</b></td>
<td width="33%"><img src="docs/images/screens/ko/03-gauges.png" alt="게이지" width="100%"><br><b>03　게이지</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/ko/04-graphs.png" alt="그래프" width="100%"><br><b>04　그래프</b></td>
<td width="33%"><img src="docs/images/screens/ko/06-taxi.png" alt="택시" width="100%"><br><b>05　택시</b></td>
<td width="33%"><img src="docs/images/screens/ko/07-records.png" alt="기록" width="100%"><br><b>06　기록</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/ko/08-race.png" alt="레이스" width="100%"><br><b>07　레이스</b></td>
<td width="33%"><img src="docs/images/screens/ko/09-lambda.png" alt="람다" width="100%"><br><b>08　람다</b></td>
<td width="33%"><img src="docs/images/screens/ko/10-tacho.png" alt="타코" width="100%"><br><b>09　타코</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/ko/12-night.png" alt="나이트" width="100%"><br><b>10　나이트</b></td>
<td width="33%"><img src="docs/images/screens/ko/14-hud.png" alt="HUD" width="100%"><br><b>11　HUD</b></td>
<td width="33%"><img src="docs/images/screens/ko/15-gcircle.png" alt="G 원" width="100%"><br><b>12　G 원</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/ko/16-warp.png" alt="워프" width="100%"><br><b>13　워프</b></td>
<td width="33%"><img src="docs/images/screens/ko/17-drag.png" alt="드래그" width="100%"><br><b>14　드래그</b></td>
<td width="33%"><img src="docs/images/screens/ko/18-cassette.png" alt="카세트" width="100%"><br><b>15　카세트</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/ko/19-show.png" alt="쇼" width="100%"><br><b>16　쇼</b></td>
<td width="33%"><img src="docs/images/screens/ko/20-circuit.png" alt="서킷" width="100%"><br><b>17　서킷</b></td>
<td width="33%"><img src="docs/images/screens/ko/22-retro-6.png" alt="레트로" width="100%"><br><b>18　레트로</b></td>
</tr>
<tr>
<td width="33%"><img src="docs/images/screens/ko/24-racer.png" alt="DF게이지" width="100%"><br><b>19　DF게이지</b></td>
<td width="33%"><img src="docs/images/screens/ko/25-eco.png" alt="ECO" width="100%"><br><b>20　ECO</b></td>
<td width="33%"><img src="docs/images/screens/ko/26-namp.png" alt="레트로오디오" width="100%"><br><b>21　레트로오디오</b></td>
</tr>
</table>

## 레트로오디오와 카세트

**레트로오디오**에서 버튼과 조절기를 피해 왼쪽으로 밀면 다음 스킨, 오른쪽으로 밀면 이전 스킨으로 바뀝니다. 곡 목록에서도 좌우로 전환하고 위아래로 스크롤할 수 있습니다. 로고나 제목줄을 눌러도 됩니다. Winamp는 왼쪽 제목줄을 누르세요. 마지막 선택은 저장됩니다.

Winamp와 제트오디오는 **EQ**를 누르면 차량 게이지와 10밴드 조절기를 전환합니다. **ON**을 켠 상태에서 조절기나 프리셋을 바꾸면 바로 적용됩니다. 아래 제트오디오는 10밴드 응답을 가정한 예시입니다.

<table>
<tr><td width="50%"><img src="docs/images/screens/ko/26-audio-1.png" alt="거원 제트오디오 · EQ" width="100%"><br>거원 제트오디오 · EQ</td><td width="50%"><img src="docs/images/screens/ko/26-audio-2.png" alt="RealPlayer 8" width="100%"><br>RealPlayer 8</td></tr>
<tr><td width="50%"><img src="docs/images/screens/ko/26-audio-3.png" alt="Windows Media Player" width="100%"><br>Windows Media Player</td><td width="50%"><img src="docs/images/screens/ko/26-audio-4.png" alt="곰플레이어" width="100%"><br>곰플레이어</td></tr>
</table>

**카세트**는 같은 앨범에서 곡만 바꾸면 테이프를 유지합니다. 앨범이 바뀌면 테이프를 들어 올리고 새 표지가 준비되면 다시 넣습니다. 장착 후에도 데크와 조명이 보입니다. 표지가 없으면 기본 테이프를 씁니다. USB·Bluetooth·iPod에서 재생 파형을 받을 때 RMS와 피크를 표시합니다. 램프 기준은 RMS −6 dB, 피크 −1 dB이며 피크를 0.1초 유지합니다. 값은 내비가 제공하는 파형 기준이며 신호가 없으면 — dB로 표시합니다.

## 엔진음 팩 받기

정차 후 휴대폰 인터넷을 연결하고 계기판 **설정 → 사운드 → 음원팩 받기 · 2.1 MB**를 누르세요. 이전에 실패했다면 **다시 받기**를 누르세요. 1.0.0~1.3.0에서 앱을 다시 설치할 필요가 없습니다.

<img src="docs/images/engine-pack-ko.png" width="600" alt="사운드 설정 오른쪽의 음원팩 받기 버튼">

받은 뒤 **엔진 사운드 → 켜기**를 선택하세요. RPM이 수신되지 않거나 후진 중이면 소리가 나지 않습니다. [엔진음 6종과 원본](third_party/nemesis_audio/README.md)은 별도로 제공하며, 다운로드 주소의 `v1.19.6`은 음원팩 전용 태그입니다.

## REVIA 내 앱

| 음장 설정 | 화면 밝기 |
| --- | --- |
| ![10밴드 편집](docs/images/my-apps-eq-ko.png) | ![순정 설정과 상황별 밝기](docs/images/my-apps-brightness-ko.png) |

- **EQ → 안드로이드 출력**에서 Winamp·제트오디오와 공유하는 31 Hz~16 kHz 곡선을 편집하고 저장합니다. 처음에는 꺼져 있습니다. **출력 적용**을 누르면 내비가 지원하는 대역에 맞춰 적용합니다. **출력 해제**로 끄며 재부팅 후 자동 적용되지 않습니다. 지원하지 않아도 편집과 저장은 가능합니다.
- **EQ → 차량 공통**은 순정 AV의 저음·중음·고음을 바로 조절합니다. **처음 값 복원**으로 되돌립니다. AUX 또는 순정 값을 확인할 수 없는 상태에서는 변경하지 않습니다.
- **화면 밝기**는 순정 설정이 기본입니다. 주차 후 대낮·낮에 미등 켬·야간 밝기를 맞추고 **상황별 밝기 → 적용**을 누르면 순정 지도와 다른 앱에도 적용됩니다. 서울 기준 낮 시간과 순정 조명 신호를 사용합니다. 재부팅 뒤에도 유지됩니다. 해제하거나 앱을 삭제하기 전에는 **순정 설정**으로 돌리세요.

내 앱 화면은 에뮬레이터 예시입니다. 실제 음원별 효과와 밝기 제어는 차종별로 확인이 필요합니다.

## 개발과 문서

[빌드·검사](docs/BUILD.md) · [설치 가이드](INSTALL.md) · [보안과 데이터 사용](SECURITY_ko.md) · [1.4.3 변경 내역](docs/releases/v1.4.3.md) · [외부 자료와 라이선스](NOTICE.md)

## 라이선스와 출처

**REVIA © 2026 reikop — https://github.com/reikop/revia**

[PolyForm Strict License 1.0.0](LICENSE) · [개인 수정 허용 고지](ADDITIONAL_PERMISSION.md)

계기판의 **설정 → 정보 → 라이선스**와 **내 앱 → 사용 안내 → 라이선스**에서 오프라인으로 확인할 수 있습니다. 이전에 GPLv3나 MIT로 공개한 버전의 허가는 유지됩니다. 지도, 글꼴, 로고에는 [별도 이용 조건](NOTICE.md)이 적용됩니다. 현대자동차·기아의 공식 제품이 아닙니다.
