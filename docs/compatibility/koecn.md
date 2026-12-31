# 국내 5세대 LG 내비의 차량 신호 · Korean LG Gen5

[모델별 신호 비교](https://reikop.github.io/revia/#support) · [PAN과 기능별 지원 범위](koecn-features.md) · [전체 내비 목록](../GEN5_MODELS.md) · [English](#english)

**현재 소스에서 61개 내비 모델의 LG 신호 경로를 대조했습니다.** 제품명 `koecn`을 여러 차량이 공유하므로, 순정 내비의 **설정 → 일반 → SW 정보/업데이트**에서 전체 모델명을 확인하세요. 설치, 장비별 수신과 센서 정확도는 실차 검증 전입니다. 아래 표에서 차종명이 같아도 다른 내비 사양에는 결과를 적용하지 않습니다.

설치 경로는 [지원 차량과 설치 경로](../SUPPORT.md)와 [국내 LG 내비 최소 펌웨어 업데이트](../LG_FIRMWARE.md)를 확인하세요. 61개 모델의 16개 배포본을 두 코드 세대로 전수 조사했으며, 두 세대 모두 정상 메뉴 ADB 경로가 없고 같은 최소 `upgrade.lgk` SD 업데이트 방식을 적용할 수 있음을 확인했습니다. 모델별 최소 이미지 16개를 생성·검증했고, 모델명 대조표와 SHA-256은 [LG 최소 펌웨어 안내](../LG_FIRMWARE.md)에 있습니다. 실차 확인 전에는 다른 모델용 이미지를 혼용하지 마세요.

<!-- gen5:start -->
| 차종 / Vehicle | 내비 모델명 / Head unit |
| --- | --- |
| 기아 올 뉴 K7 경제형 / Kia All New K7 Economy | `YGAS.S5ALN.KR` |
| 기아 K7 경제형 (2017) / Kia K7 Economy (2017) | `YGBS.S5ALN.KR` |
| 기아 K7 표준형 일반 (2019) / Kia K7 Standard (2019, non-UVO) | `YGCS.S5ALN.KR` |
| 기아 K7 표준형 UVO (2019) / Kia K7 Standard UVO (2019) | `YGDS.S5ALC.KR` |
| 기아 올 뉴 K7 하이브리드 일반형 / Kia All New K7 Hybrid (non-UVO) | `YGAH.S5ALN.KR` |
| 기아 올 뉴 K7 하이브리드 UVO / Kia All New K7 Hybrid UVO | `YGAH.S5ALC.KR` |
| 기아 K7 하이브리드 2018 일반형 / Kia K7 Hybrid 2018 (non-UVO) | `YGBH.S5ALN.KR` |
| 기아 K7 하이브리드 2018 UVO / Kia K7 Hybrid 2018 UVO | `YGBH.S5ALC.KR` |
| 기아 더 뉴 쏘렌토 UM 일반형 / Kia Sorento UM (Korea, non-UVO) | `UMAS.S5ALN.KR` |
| 기아 더 뉴 쏘렌토 UM UVO / Kia Sorento UM (Korea, UVO) | `UMAS.S5ALC.KR`, `UMBS.S5ALC.KR`, `UMCS.S5ALC.KR` |
| 현대 그랜드 스타렉스 TQ 경제형 / Hyundai Grand Starex TQ Economy | `TQAS.S5ALN.KR`, `TQBS.S5ALN.KR` |
| 현대 아반떼 AD 경제형 / Hyundai Avante AD Economy | `ADAS.S5ALN.KR` |
| 현대 아이오닉 하이브리드 경제형 / Hyundai IONIQ Hybrid Economy | `AEAH.S5ALN.KR` |
| 기아 더 뉴 K3 YD 경제형 / Kia K3 YD Economy | `YDAS.S5ALN.KR` |
| 기아 K5 JF 경제형 (2015·2017·2018) / Kia K5 JF Economy (2015, 2017, 2018) | `JFAS.S5ALN.KR`, `JFBS.S5ALN.KR`, `JFCS.S5ALN.KR` |
| 기아 K5 하이브리드 경제형 (2016·2018) / Kia K5 Hybrid Economy (2016, 2018) | `JFAH.S5ALN.KR`, `JFBH.S5ALN.KR` |
| 기아 니로 하이브리드 경제형 / Kia Niro Hybrid Economy | `DEAH.S5ALN.KR`, `DEBH.S5ALN.KR` |
| 기아 모닝 JA 경제형 (2017) / Kia Morning JA Economy (2017) | `JAAS.S5ALN.KR` |
| 기아 스토닉 YB 경제형 / Kia Stonic YB Economy | `YBAS.S5ALN.KR` |
| 기아 스팅어 CK 표준형 일반 / Kia Stinger CK Standard (non-UVO) | `CKAS.S5ALN.KR` |
| 기아 스팅어 CK 표준형 UVO / Kia Stinger CK Standard UVO | `CKAS.S5ALC.KR`, `CKBS.S5ALC.KR`, `CKCS.S5ALC.KR` |
| 기아 스포티지 QL 경제형 (2015·2017) / Kia Sportage QL Economy (2015, 2017) | `QLAS.S5ALN.KR`, `QLBS.S5ALN.KR` |
| 기아 더 뉴 쏘울 PS 경제형 / Kia Soul PS Economy | `PSAS.S5ALN.KR` |
| 기아 카니발 YP 경제형 (2017·2018) / Kia Carnival YP Economy (2017, 2018) | `YPAS.S5ALN.KR`, `YPBS.S5ALN.KR` |
| 기아 더 뉴 카렌스 RP 경제형 / Kia Carens RP Economy | `RPAS.S5ALN.KR` |
| 기아 올 뉴 K3 BD 표준형 일반 / Kia All New K3 BD Standard (non-UVO) | `BDAS.S5ALN.KR` |
| 기아 올 뉴 K3 BD 표준형 UVO / Kia All New K3 BD Standard UVO | `BDAS.S5ALC.KR` |
| 기아 올 뉴 K3 BD 2019 표준형 UVO / Kia All New K3 BD 2019 Standard UVO | `BDBS.S5ALC.KR` |
| 기아 더 뉴 K5 JF 2018 표준형 UVO / Kia The New K5 JF 2018 Standard UVO | `JFDS.S5ALC.KR` |
| 기아 더 뉴 K5 하이브리드 2018 표준형 UVO / Kia The New K5 Hybrid 2018 Standard UVO | `JFCH.S5ALC.KR` |
| 기아 니로 하이브리드 2019 표준형 일반 / Kia Niro Hybrid 2019 Standard (non-UVO) | `DECH.S5ALN.KR` |
| 기아 니로 하이브리드 2019 표준형 UVO / Kia Niro Hybrid 2019 Standard UVO | `DECH.S5ALC.KR` |
| 기아 니로 플러그인 하이브리드 2019 표준형 UVO / Kia Niro Plug-in Hybrid 2019 Standard UVO | `DEAP.S5ALC.KR` |
| 기아 니로 EV 표준형 UVO / Kia Niro Electric Standard UVO | `DEAE.S5ALC.KR`, `DEBE.S5ALC.KR` |
| 기아 더 뉴 레이 TAM 표준형 일반 / Kia The New Ray TAM Standard (non-UVO) | `TAMAS.S5ALN.KR`, `TAMBS.S5ALN.KR` |
| 기아 모닝 JA 2019 표준형 일반 / Kia Morning JA 2019 Standard (non-UVO) | `JABS.S5ALN.KR` |
| 기아 모닝 JA 2019 표준형 UVO / Kia Morning JA 2019 Standard UVO | `JACS.S5ALC.KR` |
| 기아 모하비 HM 2019 표준형 UVO / Kia Mohave HM 2019 Standard UVO | `HMAS.S5ALC.KR`, `HMBS.S5ALC.KR` |
| 기아 스토닉 YB 2019 표준형 일반 / Kia Stonic YB 2019 Standard (non-UVO) | `YBBS.S5ALN.KR` |
| 기아 스토닉 YB 2020 표준형 UVO / Kia Stonic YB 2020 Standard UVO | `YBCS.S5ALC.KR` |
| 기아 스포티지 QL 2017 표준형 일반 / Kia Sportage QL 2017 Standard (non-UVO) | `QLCS.S5ALN.KR` |
| 기아 스포티지 QL 2017 표준형 UVO / Kia Sportage QL 2017 Standard UVO | `QLCS.S5ALC.KR` |
| 기아 스포티지 QL 부분변경 표준형 UVO / Kia Sportage QL Facelift Standard UVO | `QLDS.S5ALC.KR`, `QLES.S5ALC.KR` |
| 기아 스포티지 QL 2020 표준형 UVO / Kia Sportage QL 2020 Standard UVO | `QLFS.S5ALC.KR` |
| 기아 더 뉴 카니발 YP 표준형 UVO / Kia The New Carnival YP Standard UVO | `YPCS.S5ALC.KR`, `YPDS.S5ALC.KR` |
<!-- gen5:end -->

## 사양별로 확인한 신호

현재 소스에서 속도와 시동, 변속 레버를 읽는 경로를 확인했습니다. 아래 수치는 중복 경로를 합친 **모델당 항목 수**입니다. 실제 수신은 차량 장비와 내비 서비스의 응답에 따라 달라집니다.

| 대상 | 모델 수 | 순정 메시지 | 앱 연동 | 원시 코드 | 판정용 |
| --- | ---: | ---: | ---: | ---: | ---: |
| 현대·기아 경제형 전체 | 22 | 12종 | 62 | 16 | 1 |
| 더 뉴 쏘렌토 UM, 올 뉴 K7 하이브리드, 아래 표준형 중 K5·니로 EV 제외 | 27 | 19종 | 60 | 24 | 0 |
| K7 하이브리드 2018, K7 2019, 스팅어, 더 뉴 K5 2018 UVO | 10 | 19종 | 59 | 24 | 0 |
| 니로 EV 표준형 UVO | 2 | 19종 | 59 | 15 | 0 |

**속도**는 km/h입니다. 시동과 ACC를 구분합니다. 경제형의 RPM은 미확인입니다. 표준형에서 확인한 RPM과 모든 사양의 누적거리는 원시 코드로만 표시합니다. 경제형의 판정용 항목은 주행 모드를 표시할 때 씁니다.

## 추가로 확인한 기아 표준형 25개 모델

| 차종 | 일반형 | UVO |
| --- | ---: | ---: |
| K3 | 1 | 2 |
| K5 | — | 2 |
| 니로 | 1 | 4 |
| 레이 | 2 | — |
| 모닝 | 1 | 1 |
| 모하비 | — | 2 |
| 스토닉 | 1 | 1 |
| 스포티지 | 1 | 4 |
| 카니발 | — | 2 |

- **니로**는 [모델 검색](https://reikop.github.io/revia/#support)에서 `니로 EV`, `니로 HEV`, `니로 PHEV`로 구분합니다. EV 표에서 엔진 회전수, 연료 부족 등 엔진과 연료 관련 항목은 확인 전입니다. RPM을 모터 회전수로 환산하지 않습니다.
- **독립 후진 상태**는 더 뉴 K5 2018 UVO 일반·하이브리드, K7 하이브리드 2018, K7 2019, 스팅어에서 미확인입니다. 변속 레버의 R 위치는 별도 메시지에서 읽습니다.
- **모닝 2019**는 일반형과 UVO에서 모두 순정 서비스의 속도와 시동 입력을 확인했습니다. UVO의 기존 미연동 항목은 실차 수신을 확인할 때까지 그대로 둡니다.
- 위 25개 모델은 일반형 7개, UVO 18개입니다. 두 배포본의 차량별 마이컴 구간 47개와 순정 수신 형식을 대조했습니다. 같은 파일을 사용해도 장착 옵션과 실제 수신은 차량마다 다를 수 있습니다.

## K7 하이브리드

[모델 검색](https://reikop.github.io/revia/#support)에서 `K7 하이브리드`를 입력하면 네 사양을 비교할 수 있습니다. 차량 코드가 같은 일반형과 UVO는 전체 내비 모델명으로 구분하세요.

| 사양 | 일반형 | UVO | 독립 후진 신호 |
| --- | --- | --- | --- |
| 올 뉴 K7 하이브리드 | `YGAH.S5ALN.KR` | `YGAH.S5ALC.KR` | 입력 경로 확인 |
| K7 하이브리드 2018 | `YGBH.S5ALN.KR` | `YGBH.S5ALC.KR` | 미확인 |

**배터리 SOC**는 공통 배터리 센서의 원시 코드입니다. 이 값으로 구동 배터리 잔량을 계산하지 않습니다. 시동 신호는 IGN을 뜻합니다. 하이브리드 시스템의 주행 준비 표시(READY)와 엔진의 실제 회전 여부는 별도로 확인해야 합니다.

순정 Android API 17 시스템 4개와 하이브리드용 마이컴 구간 6개를 대조했습니다. 모의 입력 7,016건으로 정수 필드를 32,496회 비교했고, 길이가 잘못된 입력 228건은 모두 거부됐습니다. 실제 차량의 장착 사양과 수신 여부는 검증 전입니다.

## Sorento

**현재 소스에서 추가한 국내 더 뉴 쏘렌토 UM 사양**입니다. 배포된 REVIA 1.3.0에는 확장된 초기 상태 응답 처리가 없습니다.

| 사양 | 내비 모델명 |
| --- | --- |
| 일반형 | `UMAS.S5ALN.KR` |
| UVO | `UMAS.S5ALC.KR`, `UMBS.S5ALC.KR`, `UMCS.S5ALC.KR` |

- **LG 차량 신호**에서 속도, 시동 상태, 변속 레버 위치, 전압, 외기 온도, 문·공조·좌석 표시 등을 확인합니다. 해외 쏘렌토용 C7 항목을 선택하지 마세요.
- 속도는 순정 처리 경로에서 km/h 단위를 대조했습니다. **RPM과 누적거리는 원시 코드**로만 확인합니다. 실제 주행값과의 일치는 검증 전입니다.
- 두 사양에서 순정 메시지 19종의 공개 정수 필드 90개를 대조했습니다. 차종별 비교표는 중복을 합쳐 앱 연동 60개, 원시 코드 24개로 표시합니다. 차량 사양과 실제 수신 여부에 따라 화면에서 볼 수 있는 항목은 달라집니다.
- [쏘렌토 설정 앱과 ADB 조사 결과](../ENGINEERING.md#sorento)에서 딜러 키패드와 USB 디버깅 메뉴의 차이를 확인하세요. 차량 신호를 분석한 결과로 처음 설치가 가능하다고 판단할 수는 없습니다.

## K7 사양별 차이

| 항목 | 올 뉴 K7·2017 경제형 | 2019 표준형 일반·UVO |
| --- | --- | --- |
| 운전석 문 | cDriverDoorSwitch | cDRVDRSW |
| 연료 부족 | cfCluLowFuelWarning | cfCluLowfuelWarning |
| 계기판 밝기 | cluRheostatLevel | cluRheostatLvl |
| 주행 모드 | 표시 플래그 1일 때 0~5 | 별도 플래그 없이 1~4만 표시 |
| 액티브 ECO, 계기판 전원 | 전용 필드에서 확인 | 해당 필드가 없어 —로 표시 |

메시지 이름과 공개 정수 필드가 있으면 **추가 원시값** 탭을 표시합니다. 엔진 회전수, 페달, 냉각수·오일 온도, 휠 속도, TPMS 경고 등 최대 16개 코드가 있습니다. 장비가 실제로 보내는 항목만 표시하며 3초가 지나면 만료됩니다. 이 값은 계기판 물리량, 미터기 속도, 주행 통계, 웹 전송에 사용하지 않습니다. TPMS 경고 코드는 공기압 수치와 별개입니다.

## 확인 방법

1. 1.3.0에서 REVIA를 열면 **LG 차량 신호**가 먼저 나타납니다. 계기판을 이미 켰다면 **전체 목록 → 차량 데이터 수집**으로 돌아옵니다.
2. **서비스 응답 대기 중**은 내비의 LG 서비스가 아직 응답하지 않는 상태입니다. **차량 신호 수신 대기 중**은 응답은 있으나 시동 신호를 확인하지 못한 상태입니다. 미수신 항목은 `—`입니다.
3. 속도 단위는 km/h입니다. **속도 사용 중 · 끄기**를 누르면 계기판과 플로팅의 속도 입력이 중단됩니다. 원시값은 계속 확인할 수 있습니다. 끈 설정은 다시 실행해도 유지되며, 다시 켜면 다음 유효한 신호부터 측정합니다.
4. **계기판 켜기**는 별도 선택입니다. 일반 계기판에 없는 LG 전용 신호는 아래 화면에서 확인합니다.

| 화면 | 확인할 수 있는 정보 |
| --- | --- |
| 주요 신호 | 속도, 변속 레버, 배터리 전압, 외기 온도, 시동, ACC, 주차 브레이크, 후진, 도어, 운전석 문, 연료 부족, 조명, 오토 홀드, 주행 모드, 미등, 주야간 상태 |
| 공조·센서 | 앞뒤 좌우 설정 온도, 조도 센서 장착 여부, 온도 센서 2개, 전원 상태 코드, 공조 표시 단위, 계기판 밝기 및 전원, 액티브 ECO, 주행 가능 거리 경고, 배터리 센서 오류·상태·무효 코드 |
| 냉난방 | 에어컨, 난방, 자동 공조, 좌우 독립, 내기 순환, 운전석 전용, 동기화, 풍량, 앞뒤 유리 성에 제거, 자동 김서림 제거, 스마트 환기 |
| 좌석·송풍 | 앞좌석 열선과 통풍 단계, 좌석별 풍향, 공기질 단계, CO₂ 감지 및 경고, 이온 클린 |
| 원시값 | 속도, 엔진 상태 코드, 배터리 SOC 코드, 트립 단위, ODO, DTE, AFC, IFC, 네 바퀴 코드, 조명 PWM, 온도·전압 ADC |
| 추가 원시값 | 엔진 회전수, 냉각수·오일 온도, 페달, 엔진 측 속도, 공회전, 연료 소비, 계기판 외기, 네 바퀴 속도, TPMS 경고, 누적 거리, 표시 속도와 단위 코드 |

옵션에 따라 일부 메시지만 올 수 있습니다. 공조와 좌석 정보는 순정 표시 상태입니다. 실제 좌석 온도, CO₂ 농도, 실내 온도를 측정하는 기능은 없습니다. 초기 상태, 예약 코드, 유효 범위 밖의 값은 제외합니다. 송풍 꺼짐과 0단은 구분합니다.

## 읽기 전용 데이터 경로

PC와 Android 설치기는 제품명과 기기명 `koecn`, API 17, `com.lge.ivi` 라이브러리를 확인합니다. 서비스 목록에서 아래 두 쌍 중 하나의 이름과 인터페이스가 정확히 일치해야 합니다.

- `com.lge.ivi.server.carinfo`와 `com.lge.ivi.carinfo.ICarInfoManager`
- `com.lge.ivi.server.Micom`과 `com.lge.ivi.IIVIMessageService`

서비스가 재시작하면 목록에 빈 인터페이스가 남을 수 있어 다시 확인합니다. 내비게이션 펌웨어를 최신 버전으로 업데이트하시길 권장합니다.

REVIA는 설치된 LG 라이브러리로 두 종류의 콜백을 받습니다. 컴파일용 선언은 APK에 포함하지 않습니다. 차량으로 제어 명령이나 특정 프레임 요청을 보내지 않습니다.

- `CarInfoManager.getCarIF()`는 키 2~17의 이진 상태 16개를 읽습니다. 쏘렌토처럼 뒤에 상태 4개가 붙는 형식도 검증하고, 해석할 때는 앞 16개만 씁니다. 경계가 불명확하거나 잘못된 값은 제외합니다. 키 16이 IGN이며 ACC는 별도 콜백으로 표시합니다. 진입할 때 시동이 이미 켜져 있으면 주행을 다시 시작하지 않습니다.
- `ICarIFListener`의 속도 콜백은 첫 인수가 속도, 둘째 인수가 조명 PWM입니다. 데이터가 없어도 0을 반환할 수 있는 속도 조회 함수는 쓰지 않습니다.
- `IVIMessageManager`는 내비에 있는 메시지 이름만 구독합니다. 주기 상태가 정상적으로 들어오면 이 경로를 우선 사용해 두 콜백으로 같은 속도를 중복 측정하지 않습니다.

| LG 메시지 | 해석 범위 |
| --- | --- |
| `PERIODIC_AVN_STATUS` | 전원 코드, 상태 비트, 속도, PWM, 배터리와 두 온도 채널의 ADC. 마이컴의 km/h 표시와 같은 값이 11바이트 상태의 네 번째 바이트로 전달됩니다. 속도는 0~254만 사용하며 1.5초가 지나면 속도와 전압, 전원 코드가 만료됩니다. |
| `CAN_GW_CHASSIS_PE_1` | 레버 위치, 주차 브레이크, 오토 홀드, 엔진 상태 코드, 배터리 센서 코드 3개와 유효한 SOC 원시값 |
| `CAN_GW_IPM_PE_1`, `CAN_CLU_PE_01` | 미등, 주차 브레이크, 운전석 문, 저연료 경고, 주행 모드, 계기판 표시 |
| `CAN_CLU_P_05`, `DATC_P_B_01` | 트립과 바퀴별 코드, 주행 가능 거리 경고, 단일 위치가 명확한 레버 신호 |
| `DATC_P_2`, `GW_DATC_P_5` | 외기 온도. 코드 2~253에 대해 0.5를 곱한 뒤 41을 뺀 섭씨 값입니다. |
| `DATC_PE_02`부터 `DATC_PE_05`까지 | 설정 온도, 공조·좌석 표시 코드, 주차 브레이크와 연료 부족 신호 |
| `GW_CLU_P` | 누적 거리, 계기판 속도와 단위의 원시 코드 |
| `TMU_EVENT_C_CAN_DATA_`로 시작하는 `EMS1/2/3/6`, `WHL_SPD11`, `TPMS11` | 엔진, 페달, 온도, 휠 속도, TPMS 경고 등 원시 코드. 차량별 송신 여부와 환산식은 확인 전입니다. |

공용 계기판에는 속도, 레버 위치, 전압, 외기 온도, 주차 브레이크, 운전석 문, 미등, 연료 부족 경고와 NORMAL·SPORT·ECO 주행 모드를 전달합니다. 나머지 유효 모드는 LG 화면에서 확인합니다. 공용 모드는 지원하는 값이 사라지거나 3초 동안 갱신되지 않으면 비웁니다.

전원 상태 코드는 시동이나 ACC 판정에 쓰지 않습니다. 조도 센서가 장착된 경우에만 주야간을 표시합니다. 배터리 센서의 오류·상태·무효 코드가 같은 메시지에서 모두 0일 때만 SOC 원시값을 보여 줍니다. 센서 코드 3은 해석을 보류해 `—`로 표시합니다.

레버 위치로 실제 변속 단수를 추정하지 않습니다. 온도 센서 두 개는 위치 미상입니다. 표준형의 RPM, 냉각수·오일 온도와 페달은 환산식과 실차 송신이 미확인입니다. 조향각, 타이어 공기압과 연료 잔량의 계측 경로도 확인 전입니다. 휠과 트립 원시값으로 공기압, 거리 또는 연비를 계산하지 않습니다.

시동이 꺼지거나 두 경로가 모두 끊어지면 이전 측정값을 지웁니다. 신호별 표시 유효 시간은 1.5초, 3초, 11초 또는 30초이며 실제 차의 송신 주기는 검증 전입니다. 벨로스터 N의 NMode 해석, HSCAN 수집, 100초 분석 자료 생성·전송은 이 경로에서 실행하지 않습니다. 기존 주행 기록, 웹앱 연결, 익명 통계 설정은 각각 유지됩니다.

## K7 2017 경제형 시험 범위

경제형 순정 Android 4.2.2 시스템 이미지에 에뮬레이터 커널과 가상 장치를 조합해 시험했습니다. LG 라이브러리에서 12개 메시지에 사용한 필드 77개의 이름과 정수 자료형을 확인했습니다. 모의 콜백으로 시동 전환, 중복 수신, 연결 해제, 재연결, 무효값, 신호 만료 및 메시지별 표시 경로를 시험했습니다.

최종 APK는 가상 내비에 직접 설치했으며 설치 전후의 SHA-256이 일치했습니다. 이때 CarInfo의 인터페이스는 비어 있었고 Micom 서비스가 IVI 메시지 12종을 등록했습니다. REVIA의 다섯 탭에서 미수신 항목은 모두 `—`로 표시됐습니다.

가상 내비에는 실물 마이컴과 차량 네트워크가 없습니다. 순정 LG 서비스가 재시작하거나 시동 정보 없이 응답하기도 했습니다. 호스트 Rosetta가 부팅 도중 한 차례 종료되어 다시 실행했습니다. 순정 안내창은 그대로 두고 REVIA의 800×480 앱 화면을 캡처했습니다. 이 결과로 실차 신호 유무, 센서 정확도, 연속 주행 거리, 요금 계산, 장시간 안정성을 보장할 수 없습니다.

## K7 2019 표준형 일반 시험 범위

가상 내비에서 표준형의 순정 파서 19종에 시험 입력 1,374개를 넣었습니다. 주소표에 기록한 공개 정수 필드 90개의 예상값과 순정 파서의 출력을 6,324회 비교했고 모두 일치했습니다.

첫 개발 APK는 일반 설치 후 원본과 대조했습니다. 실행 대기 명령은 시간 초과로 끝났지만 이후 앱 화면이 활성화됐습니다. 빈 콜백을 무시하도록 보완한 최종 APK는 별도 가상 사용자 디스크에 미리 넣어 시험했습니다. LG 서비스의 응답은 부팅 시점에 따라 달랐습니다. 기기에서 19종이 모두 구독 등록됐는지와 주행 중 수신 여부는 확인하지 못했습니다.

## English

The current source covers **61 Korean LG Gen5 head unit models**. Search the [model list](../GEN5_MODELS.md) with the full navigation model. Several units share the Android product name `koecn`. Installation, sensor calibration and live reception remain unverified. See [Supported vehicles and installation routes](../SUPPORT.md) and the [Korean LG minimal firmware update guide](../LG_FIRMWARE.md): all 61 LG models were surveyed across 16 packages and two code generations. Neither generation exposes a normal-menu ADB path, and both support the same minimal `upgrade.lgk` SD route. Sixteen model-specific minimal images have been built and verified; match the exact full model before flashing. Do not mix images between models before in-car verification.

**K7 Hybrid.** Search for `K7 Hybrid` and check the full model ID. The All New K7 Hybrid uses `YGAH.S5ALN.KR` (non-UVO) or `YGAH.S5ALC.KR` (UVO). The 2018 units use `YGBH.S5ALN.KR` or `YGBH.S5ALC.KR`, respectively. Across four API 17 systems we checked 32,496 field values from 7,016 synthetic inputs. Battery SOC is a raw sensor code. Traction battery charge and the hybrid READY indicator remain unverified.

**Other Kia Standard units.** We checked 25 more models across nine vehicle families, including seven non-UVO and 18 UVO units. Search for `Niro EV`, `Niro HEV` or `Niro PHEV` to distinguish the powertrains. Combustion and fuel fields are unconfirmed for the Niro EV.

All 22 Economy units have 62 linked readings, 16 raw codes and one internal flag. Of the 39 Standard units, 27 have 60 linked readings and 24 raw codes. Another ten have 59 linked readings and 24 raw codes. This group includes the 2018 K5 facelift UVO, 2018 K7 Hybrid, 2019 K7 and Stinger. Their selector reports R, but the independent reverse signal is unconfirmed. The two Niro EV units have 59 linked readings and 15 raw codes.

**Korean Sorento UM in the current source.** The four non-UVO and UVO models [listed above](#sorento) use the LG vehicle signals screen. The current source accepts the longer initial status reply in addition to the original 16 flags. This change is absent from release 1.3.0. The LG layouts cover 60 linked readings and 24 raw codes, including raw RPM and odometer codes. We compared 90 integer fields across 19 factory messages and checked the speed source against the factory km/h path. Actual reception and accuracy are unverified. Avoid selecting an export C7 profile on these Korean units.

REVIA 1.3.0 for the 2017 K7 Economy and 2019 K7 Standard reads the optional LG CarInfo and IVI services on API 17. The installers require the LG library and a matching CarInfo or Micom service interface. We recommend keeping your navigation firmware up to date. The product code alone cannot identify a vehicle or year. In-car validation is pending. This read-only path does not start Veloster N decoding or the 100-second analysis upload.

Open **LG vehicle signals** for the vehicle, sensors, climate, seats and raw data tabs. The dashboard is a separate opt-in. Speed defaults to km/h. The app remembers a user opt-out and waits for the next fresh sample when enabled again. Speed and voltage expire after 1.5 seconds. A dash means a usable signal is unavailable.

The shared dashboard receives speed, selector, battery voltage, outside temperature, parking brake, driver door, tail lamp, low fuel warning and the NORMAL, SPORT and ECO drive modes when available. Other valid modes appear on the LG screen only. A mode outside this shared set clears the dashboard mode immediately. The mode also expires after three seconds.

The **Sensors** tab shows the power code separately from IGN and ACC, the light sensor’s presence and three battery sensor codes. All three codes must be zero in the same message for raw SOC to appear. Code 3 displays as a dash. Seat and climate values describe the factory display. The two temperature probes have no verified physical location. Wheel, battery SOC, engine and trip codes remain local raw values. RPM, oil and coolant temperatures, pedal position, steering angle, tire pressure and fuel level remain unverified.

On the Standard system the cluster uses different door, low fuel, dimmer and drive mode fields. The **Extra codes** tab is available when the library exposes additional fields. These raw codes expire after three seconds and never drive the meter. See [signal coverage by model](../GEN5_MODELS.md).

We compared 90 public integer fields against 19 factory parsers using 1,374 synthetic inputs on a virtual Standard unit. All 6,324 comparisons matched. We confirmed an ordinary installation of the first development APK and tested the final APK on a separate virtual user disk with the app preloaded. All six tabs opened. Service availability varied, and registration of all 19 subscriptions and in-car reception remain unverified.

For the Economy system we checked the field names and types against the installed LG library. Synthetic callbacks covered all 12 message families, duplicate delivery, stale readings and ignition changes. An emulator running the factory Android system with a test kernel has no physical car inputs. The LG service sometimes restarted, and one boot stopped in host Rosetta. Real driving, timing, sensor accuracy, fare and long-running stability still require a vehicle test.
