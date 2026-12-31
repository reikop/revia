<!-- 비공개 분석 저장소에서 생성 -->

# 신호 시험에서 읽을 수 있는 항목 · Readable signals

**차량 데이터 수집 → 신호 시험**에서 직접 선택할 수 있는 사양입니다. ○는 시험할 수 있는 항목, —는 확인하지 못한 항목입니다. 순정 마이컴 분석과 모의 입력으로 확인한 범위이며 실차 수신과 단위는 검증 전입니다. [사용 방법](VEHICLE_DATA.md)

These configurations are selectable under **Vehicle data → Test signals**. ○ means a reading is available to try. They come from firmware analysis and synthetic input. In-car reception and units are unverified. [Instructions](VEHICLE_DATA.md#english)

그랜저 HEV 블루링크 두 사양은 현재 소스에 추가했습니다. 1.3.0에는 이 선택 항목이 없습니다. The two Grandeur HEV Bluelink variants are new in the current source and unavailable in release 1.3.0.

싼타페 TM(`tm_kr`)은 현재 소스의 [자동 게이지](VEHICLE_DATA.md#tm)에서 시험합니다. 아래 수동 선택 목록에는 없습니다. The Santa Fe TM trial uses [auto gauges](VEHICLE_DATA.md#tm-en) in the current source. It has no manual profile.

누적거리와 시동 코드는 시험 창에서만 확인할 수 있습니다. [차종별 전체 항목 비교 · Compare all signals](https://reikop.github.io/revia/#support)

## 국내 · Korea

| 차종 | 내비 사양 | RPM | 계기판 속도 | 엔진 제어기 속도 | 변속기 속도 | 바퀴 속도 | 조향각 | 브레이크 압력·G | 페달·스로틀 | 배터리 | 변속 레버 | 외기 온도 | 요레이트 | 누적거리 | 시동 코드 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 그랜저 | IGAS.S5AMC.KR | ○ | — | ○ | ○ | — | ○ | ○ | ○ | ○ | — | — | — | — | ○ |
| 그랜저 | IGBS.S5AMC.KR | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | — | ○ | ○ |
| 그랜저 | HEV · IGAH.S5AMC.KR / IGBH.S5AMC.KR | ○ | — | ○ | — | — | — | — | ○ | ○ | — | — | — | — | ○ |
| 쏘나타 | HEV · LFAH.S5AMN / S5AMC.KR | ○ | — | ○ | — | — | — | — | ○ | — | — | — | — | — | ○ |
| 쏘나타 | PHEV · LFAP.S5AMC.KR | ○ | — | ○ | — | — | — | — | ○ | — | — | — | — | — | ○ |
| 아반떼 | ADAS.S5AMN / S5AMC.KR | ○ | ○ | ○ | ○ | — | ○ | ○ | ○ | ○ | — | — | — | ○ | ○ |
| 아반떼 | ADBS.S5AMC.KR | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | — | ○ | ○ |
| 코나 | OSAS / OSBS / OSCS.S5AMC.KR | ○ | — | ○ | ○ | — | ○ | ○ | ○ | ○ | — | — | — | — | ○ |
| 코나 | EV · OSAE.S5AMC.KR · STDGEN5 | — | ○ | — | — | ○ | ○ | ○ | — | ○ | — | — | ○ | ○ | ○ |
| 코나 | EV · OSAE.S5AMC.KR · DAUDIOPLUS | — | ○ | — | — | ○ | ○ | ○ | — | ○ | — | — | ○ | ○ | ○ |
| 투싼 | TLAS.S5AMC.KR | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ |
| 베뉴 | QXAS.S5AMC.KR | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ |
| 아이오닉 | EV · AEAE.S5AMC.KR | — | — | — | — | — | — | — | — | — | — | — | — | — | ○ |
| 아이오닉 | HEV · AEAH.S5AMC.KR | ○ | — | ○ | — | — | — | — | ○ | ○ | — | — | — | — | ○ |
| 아이오닉 | PHEV · AEAP.S5AMC.KR | ○ | — | ○ | — | — | — | — | ○ | ○ | — | — | — | — | ○ |
| 벨로스터 | JSAS.S5AMC.KR | ○ | ○ | ○ | ○ | — | ○ | ○ | ○ | ○ | ○ | — | — | ○ | ○ |
| i30 | PDAS.S5AMN / S5AMC.KR | ○ | ○ | ○ | ○ | — | ○ | ○ | ○ | ○ | — | — | — | ○ | ○ |
| 맥스크루즈 | NCAS.S5AMC.KR | ○ | — | ○ | — | — | ○ | ○ | ○ | — | — | — | — | — | — |
| i40 | VFAS.S5AMN / S5AMC · VFBS.S5AMC.KR | ○ | — | ○ | — | — | ○ | ○ | ○ | — | — | — | — | — | — |

## 해외 · Export

US는 미국, CA는 캐나다, ME는 중동입니다. 국내 차량에 해외 사양을 선택하지 마세요.

| 차종 | 내비 사양 | RPM | 계기판 속도 | 엔진 제어기 속도 | 변속기 속도 | 바퀴 속도 | 조향각 | 브레이크 압력·G | 페달·스로틀 | 배터리 | 변속 레버 | 외기 온도 | 요레이트 | 누적거리 | 시동 코드 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Sedona | YP PE · US / CA | ○ | — | ○ | ○ | — | ○ | — | ○ | ○ | — | — | — | ○ | ○ |
| Sorento | UM 2019 · US / CA | ○ | — | ○ | ○ | — | ○ | ○ | ○ | ○ | — | — | — | — | ○ |
| Sorento | UM 2020 · US / CA | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | — | ○ | ○ |
| Forte | BD 4D 2019–2021 · US | ○ | ○ | ○ | ○ | ○ | — | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ |
| Forte | BD 4D / 5D 2018–2020 · ME | ○ | ○ | ○ | ○ | ○ | — | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ |
| Optima | JF 2018 · US | ○ | ○ | ○ | ○ | — | ○ | ○ | ○ | ○ | — | — | — | ○ | ○ |
| Optima | JF 2019–2020 · US | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ |
| Optima | JF HEV 2018 · US / ME | ○ | — | ○ | — | — | — | — | ○ | — | — | — | — | — | ○ |
| Optima | JF HEV 2019 · US | ○ | — | ○ | — | — | — | — | ○ | — | — | — | — | — | ○ |
| Sportage | QL 2018 · US | ○ | ○ | ○ | ○ | — | ○ | ○ | ○ | ○ | — | — | — | ○ | ○ |
| Sportage | QL 2019–2022 · US | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ | ○ |
