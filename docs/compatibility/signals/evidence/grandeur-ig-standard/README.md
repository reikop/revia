# 현대 그랜저 IG 표준형 5세대 · 일반형

[주소·변환식 전체](../../grandeur-ig-standard.md) · [CSV](../../grandeur-ig-standard.csv) · [신호 비교](../../README.md) · [판매량 순서](../../PRIORITY.md) · [내비 사양 목록](../../gen5-kr.csv)

[네 사양의 RPM·시동·누적 거리 비교와 합성 검산](VARIANTS.md) · [IG 블루링크](../grandeur-ig-bluelink/README.md) · [IG 2019 표준형](../grandeur-ig19-standard/README.md) · [IG 2019 블루링크](../grandeur-ig19-bluelink/README.md)

**2026-12-29 · 마이컴 2종에서 공통 메시지 4종, 필드 8개 확인 · 내비 수신 확인 0개**

[마이컴 메시지와 실제 명령 위치](MICOM.md)에서 ACC, 채널 3 펄스 환산값, 조명 펄스 보정값, 문 열림 조건과 복합 이벤트를 비교할 수 있다. [차량 비교표](../../index.html)에서 그랜저만 선택하고 **마이컴 기록만**으로 좁히면 두 파일의 기록 16개가 표시된다. 차량 CAN 후보는 21개 ID, 91개 항목, 92개 필드로 집계했다. 스타터 릴레이, 바퀴별 공기압 경고 4개, AEB 장착 후보와 마이컴의 ACU·배터리 센서 관련 6개를 추가했다.

국내 [현대차 업데이트 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)의 IG 그랜저 중 일반 표준형 `IGAS.S5AMN.KR`부터 확인했다. 내비 모델명은 Android 제품명과 구분한다. 펌웨어 식별 정보는 조사한 대상을 구분하는 데만 쓴다. 공개 IG 목록 기준 86개 필드에 마이컴 읽기와 공통 DBC 위치가 일치하는 6개 필드를 더했다. 전체 92개 중 13개 ID에 해당하는 70개 필드가 두 마이컴의 수신표에서 ID·길이와 일치한다. 개별 추출 위치와 폭까지 일치하는 필드는 7개다. 그랜저의 내비 서비스나 REVIA 앱에 연결한 항목은 없다.

[RPM·누적거리·시동 검증](POWERTRAIN.md) · [수신 RAM 전체 82개](all-buffers.csv) · [읽기 함수 461개](readers.csv) · [차체 메시지 17 B](body.csv)

## 차량 CAN 후보 · 시동과 주행 기록에 필요한 값

[차량 비교표](../../index.html)에서 **시동·출발**과 **CAN 후보만**을 선택하면 이 사양의 필드 10개를 볼 수 있다. **전체 항목**으로 바꾸면 K7의 내비 수신 경로와 나란히 비교할 수 있다. 바퀴별 속도는 **바퀴** 분류에 있다.

| 대조할 값 | 차량 CAN 후보 | 데이터 위치 | 확인할 점 |
|---|---|---|---|
| 시동 스위치 / IGN1 / IGN2 | `0x541` · 8 B | `B0[2:0]` / `B7[2]` / `B7[3]` | 세 필드가 바뀌는 시점과 ACC를 구분한다. |
| 스타터 릴레이 | `0x541` · 8 B | `B5[4]` | 시동 스위치와 별도인 원문 후보이며 실제 수신 미확인 |
| 엔진 상태 | `0x260` · 8 B | `B3[6:4]` | 시동 완료를 뜻하는 코드 미확인 |
| 정차 상태 | `0x394` · 8 B | `B5[7]` | 정차와 엔진 정지는 별개다. |
| 계기판 속도 / 단위 | `0x4F1` · 4 B | `B2[0]+B1` / `B2[1]` | 속도 × 0.5, 단위 0은 km/h, 1은 mph. `B0[7:6]` 소수부 합산은 보류했다. |
| 바퀴별 속도 | `0x386` · 8 B | 앞 왼쪽 `B1[5:0]+B0`부터 2 B씩 | 앞 왼쪽, 앞 오른쪽, 뒤 왼쪽, 뒤 오른쪽 순서로 각 원시값 × 0.03125 km/h |
| 누적 거리 | `0x5B0` · 4 B | `B2+B1+B0` | 원시값 × 0.1 km. 전 비트가 1인 값은 DBC 범위를 벗어난다. |
| 변속 레버 위치 | `0x52A` · 8 B | `B1[4:1]` | 계기판 P/R/N/D 표시용이다. 실제 변속 단수는 미확인이다. |

위치와 변환식은 [공용 DBC](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc)의 필드 정의를 따른다. [속도와 단위 선택](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/carstate.py#L154-L164), [그랜저의 계기판 기어 사용](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L747), [위치 코드](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L1664)도 따로 대조했다. 주차 브레이크는 스위치 입력과 작동 상태가 서로 다른 ID여서 한 항목에 두 필드를 기록했다.

**일반 표준형은 RPM 해석을 보류했다.** `0x316` 슬롯은 있지만 읽기 함수 `0x1C0`은 B7[7]만 꺼낸다. 블루링크 두 사양에서는 원문 복사 경로를 별도로 확인했다. [공개 구현의 RPM 참조](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/carstate.py#L304-L306)는 `EMS_366.N`을 사용한다. [메시지 정의](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L1619-L1624)에서 `0x366`은 8 B지만 [그랜저 IG의 다섯 목록](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L309-L319)에는 모두 7 B로 나온다. 길이를 임의로 바꾸거나 다른 차량의 RPM 공식을 적용하지 않았다.

## 공개 자료 대조와 검산

1. openpilotkr/openpilot의 [차종 구분](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L44-L47)에서 `CAR.GRANDEUR_IG`만 골랐다. 하이브리드와 부분변경 모델은 제외했다. 이 차종에 연결된 [공용 DBC 이름](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L849)을 확인했다. 자료는 모두 같은 커밋 `c768090aad6e86b9b2629d774e113a6cc8809931` 기준이다.
2. CSV의 `5/5`는 공개 ID 목록 5개 모두에서 ID와 바이트 수가 DBC와 일치한다는 뜻이다. 다섯 대의 실차 시험을 의미하지 않는다. 각 목록에는 내비 모델명과의 대응 관계가 없다. `OPKR DBC L번호`는 위 DBC의 필드 행 번호다.
3. 최초 19개 ID의 80개 필드 검증에서는 ID별로 전체 0, 전체 1, 한 비트만 1인 합성 입력을 만들었다. DBC의 시작 비트와 폭으로 추출한 값과 CSV의 바이트 조각을 이어 붙인 값을 비교하고 부호·배율·오프셋을 대조했다. **합성 입력 1,118개, 필드 대조 4,856회, 불일치 0회**였다. 범위 밖 입력은 계산 검사용이다. 단위 코드와 레버 위치의 의미는 자료에서 별도로 대조했다.
4. 추가한 12개 필드를 포함해 현재 92개 필드의 바이트 위치와 폭을 같은 방식으로 5,584회 검산했다. 공개 IG 목록과 일치하지 않는 6개 필드는 CSV에 `0/5`로 표시했다. 이 검사는 표의 위치와 산술식만 검증한다. 실차에서의 송신 여부, 유효 범위, 장비 옵션, 수신 주기와 내비 전달 경로는 미확인이다. 차량 CAN ID를 LG IVI 메시지 ID나 HSCAN 하위 기능 번호로 사용하지 않는다. 외부 소스와 DBC 원본은 저장소에 포함하지 않았다.

## 대상 구분

| 차량 구분 | 표준형 | 표준형 블루링크 |
|---|---|---|
| IG | **IGAS.S5AMN.KR** | IGAS.S5AMC.KR |
| IG 2019 | IGBS.S5AMN.KR | IGBS.S5AMC.KR |
| IG 하이브리드 | IGAH.S5AMN.KR | IGAH.S5AMC.KR |
| IG 하이브리드 2019 | 별도 항목 미확인 | IGBH.S5AMC.KR |

일반형 배포 항목은 `IG_Grandeur_2019_Hybrid_Standard_Gen5`이다. 선택한 소프트웨어는 `IG.KOR.SOP.V141.260114.STD_M`이다. 배포 파일 목록 첫 줄에는 IGHEV 버전이 적혀 있지만 하위 경로에는 `ig`, `ig19`, `ighev`가 따로 있다. 이 문서의 개별 주소는 일반형 `ig`에 한정한다. 블루링크와 2019년형은 각각 별도 문서로 대조했고 하이브리드는 배포 목록만 확인했다.

## 7개 사양의 배포 목록

각 사양을 따로 선택해 받은 파일 목록(`.ver`)을 바이트 단위로 대조했다. 일반형 3개는 서로 같은 목록, 블루링크형 4개도 서로 같은 목록이다. 모델명별 마이컴 항목의 CRC32는 14개가 모두 다르다. 하나의 목록을 공유하더라도 신호 호환성까지 같다고 볼 수 없다.

| 내비 모델명 | 차량 코드 | STDGEN5 폴더 | STDGEN5 CRC32 | DAUDIO 계열 CRC32 |
|---|---|---|---|---|
| `IGAS.S5AMN.KR` | `ig` | `hyundailowK` | `2202D1E7` | `C8E2C0C7` |
| `IGBS.S5AMN.KR` | `ig19` | `hyundailowK` | `01713DB0` | `9500B2A7` |
| `IGAH.S5AMN.KR` | `ighev` | `hyundailowK` | `A82D8803` | `7217DC3F` |
| `IGAS.S5AMC.KR` | `ig` | `hyundaiD` | `ED90A4EF` | `9059BBC4` |
| `IGBS.S5AMC.KR` | `ig19` | `hyundaiG` | `AAA27B40` | `DFDD95C2` |
| `IGAH.S5AMC.KR` | `ighev` | `hyundaiD` | `7B222431` | `1DF7C782` |
| `IGBH.S5AMC.KR` | `ighev19` | `hyundaiG` | `DF040EA5` | `B10D31A8` |

경로는 모두 한국판 기준이다. STDGEN5는 `STDGEN5/kor/<폴더>/update/micom/<차량 코드>/micom_sw.bin`이다. DAUDIO 계열은 일반형 `DAUDIOPLUS_M`, 블루링크형 `DAUDIOPLUS` 아래의 `kor/<차량 코드>/update/micom/micom_sw.bin`이다. 이 표의 CRC32는 배포 목록에 기재된 값이다. 아래 두 파일은 문구 위치까지 기록했고, 나머지 내연기관 사양의 마이컴 본문은 [사양별 기록](VARIANTS.md)에 정리했다.

블루링크 배포 항목은 `IG_Grandeur_2019_Hybrid_Standard_Gen5_Bluelink`다. 배포 목록의 SHA-256은 `86f418779dbb7b1087aa13ca5699910b046d0392f08334725ab88c3c1333c11a`이다.

## 일반형 IG 파일과 검증 범위

공식 한국 배포 목록의 길이와 CRC32를 각 파일에 대조했다. 두 경로 모두 들어 있어 이름만으로 어느 쪽이 실제 장착됐는지 판별할 수 없다.

| 배포 경로 | 설정에 적힌 버전 | 시스템 ZIP 크기 / CRC32 | 마이컴 크기 / CRC32 |
|---|---|---|---|
| `STDGEN5/kor/hyundailowK/update` | `HYUNDAILOWK.KOR.0000.V141.260114` | 248,351,349 B / `A4700839` | 1,048,452 B / `2202D1E7` |
| `DAUDIOPLUS_M/kor/ig/update` | `IG.KOR.0000.V119.200731` | 230,943,044 B / `AA93D7C6` | 1,048,452 B / `C8E2C0C7` |

두 시스템 ZIP에서 내부 파일의 암호화 표시를 확인했다. 내부 Android 서비스, 제품명, API, 구독과 앱 설치는 검증 전이다. 별도로 제공된 마이컴 파일에서는 아래 문구를 확인했다. 같은 크기의 두 파일도 내용과 위치가 다르다.

### 마이컴 내부 문구 위치

0부터 세는 파일 바이트 오프셋이며, 각 문구가 들어 있는 문자열의 시작 위치다. 문구 오프셋과 메시지 ID, 신호 비트, RAM 주소는 별개다. 이후 명령을 추적한 결과는 [마이컴 상세 기록](MICOM.md)에 정리했다.

| 문구 | STDGEN5 · `micom/ig/micom_sw.bin` | DAUDIOPLUS_M · `micom/micom_sw.bin` |
|---|---|---|
| `SYS_TEMPERATURE` | `0x0C1010` | `0x0BF2C8` |
| `VIDEO_BRIGHT_ILL_INTERACTION` | `0x0C1310` | `0x0BF5C8` |
| `STOP_DOOR_OPEN` | `0x0C18E0` | `0x0BFB98` |
| `STOP_BAT_SOC` | `0x0C1934` | `0x0BFBEC` |
| `ACC MODE` | `0x0C1A00` | `0x0BFC9C` |
| `WIRE_RHEO_LEVEL_VEHICLE` | `0x0C1E68` | `0x0C0174` |

이 문구만으로 시동 상태, 배터리 잔량, 도어 상태가 내비에 전달된다고 판단할 수 없다. 특히 시스템 온도를 외기 온도나 냉각수 온도로 해석하지 않는다. K7이나 벨로스터 N의 주소와 변환식도 사용하지 않았다.

### 다음 확인에 필요한 자료

- 해당 내비의 모델명과 함께 저장한 [REVIA 분석 자료](../../../../VEHICLE_DATA.md) 또는 제조사가 제공한 평문 차량 서비스 인터페이스 자료.
- 같은 시점의 순정 표시와 내비 수신 값. 플로팅만 실행한 경우와 계기판을 연 경우의 시동 시각, 첫 유효 속도 수신, 정차·출발, 누적 거리 변화를 구분해 대조한다. 검증된 내비 경로는 CAN 후보와 별도 행으로 기록한다.

### SHA-256 대조 기록

| 파일 | SHA-256 |
|---|---|
| `IG_Grandeur_2019_Hybrid_Standard_Gen5.ver` | `d98e207cfe218a0123e698f690742de7b48cb0fc44f000e9ae5ae2a9d6236e1d` |
| `STDGEN5/kor/hyundailowK/update/micom/ig/micom_sw.bin` | `dc4896dc375e26829489a3ad6d803daab00f6a11eab84f7581bc4590b264131a` |
| `DAUDIOPLUS_M/kor/ig/update/micom/micom_sw.bin` | `72cad423f0f4248e96132c27741e337b59b1c9331dc3182d62fe7e7604825e51` |
| `STDGEN5/kor/hyundailowK/update/system/update_package.zip` | `b06e5ee1454ac6b55e3214820a5439cd3a37697271b702bc9e09ea6e90b86a27` |
| `DAUDIOPLUS_M/kor/ig/update/system/update_package.zip` | `45d33528b1c4796d144b0fc21103224667a20882d3d1fe56ab6bca3c08c54496` |
| `DAUDIOPLUS_M/kor/ig/update/update.ini` | `b87d335f51654cdea1c45adc67d5f2499ec8c95746468cd756b5799ec8ec2d72` |
| `STDGEN5/kor/hyundailowK/update/update.ini` | `f4004bb5e828ebbfd1f0ffd25a0d594c44c58bccb5951c6ccda5b572798940c3` |

## 정리

2026-12-29에 두 파일의 문구 위치 12곳, 파일 해시 8개, 일곱 사양의 배포 목록 대조 결과를 확인했다. 그랜저 조사 중 받은 임시 사본과 중간 파일 약 2.04 GiB, 판매량 순서표 생성·화면 시험용 임시 자료 약 9.6 MiB를 삭제했다. 원래 보관 중이던 다른 차량의 원본과 공용 도구는 유지했다.

공개 CAN 후보 대조를 마친 뒤 그랜저 전용 임시 자료 약 9.8 MiB를 추가로 삭제했다. 중간 필드 목록, 검산용 스크립트와 테스트 로그, 브라우저 시험용 사본·화면·프로필이 대상이다. 비교표와 주소표, 근거와 회귀 테스트를 보존했다.

마이컴을 다시 대조한 뒤 이번 임시 파일 약 30.4 MiB를 삭제했다. 배포본 사본, 다운로드 중간 파일, 명령 목록, 검산 도구, 시험용 브라우저 프로필과 로그가 포함된다. [메시지별 명령과 해석](MICOM.md), 주소표와 테스트는 보존했다.

RPM·누적 거리·ACC를 추가 대조한 뒤 재수집한 마이컴 사본과 명령 목록, 임시 분석 파일 약 18.5 MiB를 삭제했다. [검증 결과](POWERTRAIN.md)와 [수신표](can-buffers.csv)를 보존했다.
