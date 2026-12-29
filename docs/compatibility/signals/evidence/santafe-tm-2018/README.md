# 현대 싼타페 TM 2018 · 표준형 5세대 블루링크

[신호별 주소표](../../santafe-tm-2018.md) · [마이컴 CAN 수신표](can-buffers.csv) · [그랜저 IG 대조](../grandeur-ig-standard/POWERTRAIN.md) · [차량 비교](../../index.html)

2026-12-29 · 국내 `TMAS.S5AMC.KR` 한 사양을 조사했다. 마이컴 두 파일에서 각각 메시지 4종, 필드 8개의 조립을 확인했다. 차량 CAN 후보는 19개 ID, 78개 필드다. 실제 장착 파일, Android 제품명·API·서비스와 실차 수신은 확인 전이다. REVIA 앱에는 연동하지 않았다.

## 시동과 주행

| 대상 | CAN ID · 최소 길이 | 슬롯 | STDGEN5 수신 RAM | DAUDIOPLUS 수신 RAM | 대조 결과 |
|---|---|---:|---|---|---|
| 계기판 속도 | `0x4F1` · 4 B | 89 | `0x40011C46` | `0x40011ADE` | 공개 TM 목록 9개 중 8개가 길이까지 일치 |
| 누적 거리 | `0x5B0` · 4 B | 46 | `0x40011C4A` | `0x40011AE2` | 8/9. 공개 DBC의 B2+B1+B0 × 0.1 km는 실차 대조 전 |
| 시동 스위치와 IGN1·2 | `0x541` · 8 B | 68 | `0x40011C0E` | `0x40011AA6` | 8/9. B0[2:0], B7[2], B7[3] 후보 |
| 엔진 상태 | `0x260` · 8 B | 126 | `0x40011CD0` | `0x40011B68` | 9/9. B3[6:4]의 실제 가동 코드 미확인 |
| RPM | `0x316` · 8 B | 122 | `0x40011CB0` | `0x40011B48` | 1/9. B3+B2 × 0.25는 EMS11 후보로만 기록 |
| 문 열림 조건 | `0x17F` · 4 B | 6 | `0x40011F3E` | `0x40011DD6` | 마이컴 코드에서 B0[1:0]이 1인지 검사 |

`0x5B0`의 4 B 버퍼가 두 파일에 모두 있다. STDGEN5의 `0x09E02C`와 DAUDIOPLUS의 `0x09C0FE`는 마지막 바이트 B3을 읽는다. 공개 누적 거리 후보인 B0~B2를 읽어 내비로 넘기는 경로는 이번 대조에서 찾지 못했다. 그랜저 IG에는 이 ID가 확인되지 않았다.

RPM 후보가 하나로 정해지지 않았다. 공개 TM 목록 8개는 `0x366` 길이 7 B를 사용하고 [공용 DBC](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L1619-L1624)는 8 B를 정의한다. 이번 두 수신표에서 `0x366`은 찾지 못했다. [EMS11](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L1241-L1250)의 `0x316`은 두 파일에 있으나 어느 구성이 국내 실차에 해당하는지는 미확인이다.

공개 [TM 일반형 구분](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L99-L100)은 2019~2020으로 표기돼 있다. [TM의 9개 정의](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L280-L298)와 [공용 DBC](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc)를 국내 2018 배포본의 두 수신표와 대조했다. CSV의 분수는 같은 ID와 바이트 수가 있는 공개 목록 수를 뜻한다. 모두 국내 실측값은 미확인이다. CAN 후보는 두 파일의 버퍼가 있고, 길이가 DBC 및 한 개 이상의 TM 정의와 일치하는 경우만 기록했다. 문 열림 조건은 두 파일의 명령을 직접 대조했다.

## 마이컴에서 확인한 메시지

길이는 헤더 8 B와 끝 검사 바이트를 뺀 값이다. B0은 첫 데이터 바이트다. 오른쪽 두 열은 각 마이컴 파일 시작부터 센 첫 데이터 조각의 저장 명령 위치다.

| 항목 | ID · 데이터 길이 | 필드 | STDGEN5 | DAUDIOPLUS |
|---|---|---|---|---|
| ACC 변경 | `0x8133` · 1 B | B0 · 1 꺼짐, 2 켜짐 | `0x054F9E` | `0x054EFA` |
| ACC 주기 | `0x813D` · 25 B | B0 · 0 꺼짐, 1 켜짐 | `0x057BE2` | `0x057A20` |
| 채널 3 펄스 환산값 · 변경 | `0x8131` · 2 B | B0+B1 | `0x0566A8` | `0x056530` |
| 채널 3 펄스 환산값 · 주기 | `0x813D` · 25 B | B6+B7 | `0x057BFC` | `0x057A3A` |
| 조명 펄스 보정값 | `0x813D` · 25 B | B3+B4 | `0x057BF4` | `0x057A32` |
| 문 열림 조건 코드 | `0xC40C` · 18 B | B3 · 2비트 원시값 | `0x047F90` | `0x047F90` |
| 문 열림 판정 | `0x813D` · 25 B | B15 · 0 또는 1 | `0x057C34` | `0x057A72` |
| 잠금 해제 등 복합 이벤트 | `0x813D` · 25 B | B14 · 0 또는 1 | `0x057C30` | `0x057A6E` |

### 시동과 주행 후보의 실제 읽기 위치

아래는 두 파일에서 각각 찾은 수신 버퍼의 읽기 명령이다. 공개 DBC가 제시하는 위치와 실제로 추출하는 위치를 비교했다. 16비트 읽기의 상위 바이트가 앞 번호다. 비트 번호는 각 바이트의 최하위가 0이다.

| ID | STDGEN5 | DAUDIOPLUS | 해당 경로에서 추출한 부분 | 찾는 값의 후보 |
|---|---|---|---|---|
| `0x541` | `0x0A642A`, `0x0A6438`, `0x0A6446` | `0x0A44FC`, `0x0A450A`, `0x0A4518` | B1[3:2], B1[7:6], B7[7:6] | 스위치 B0[2:0], IGN1·2 B7[2], B7[3] |
| `0x260` | `0x0A6762` | `0x0A4834` | B7[7:6] | 엔진 상태 B3[6:4] |
| `0x316` | `0x0A6732` | `0x0A4804` | B7 | RPM B3+B2 |
| `0x5B0` | `0x0A62A6` | `0x0A4378` | B3 | [누적 거리](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L148-L149) B2+B1+B0 |

네 ID 모두 표에 있는 읽기 경로만으로는 원하는 값을 확인할 수 없다. 버퍼가 존재해도 해당 필드가 갱신되는지, 내비에서 구독할 수 있는지는 별도로 확인해야 한다.

### RPM과 엔진 상태를 추가로 대조한 슬롯

실제 읽기 명령을 찾은 위치를 STDGEN5 / DAUDIOPLUS 순서로 적었다. 다음 7개 슬롯은 [수신표](can-buffers.csv)에만 남겼다. 국내 실차의 RPM·시동 신호로 분류하지 않았다.

| ID · 슬롯 | 공개 정의 | 실제 읽기 명령과 보류 이유 |
|---|---|---|
| `0x162` · 139 | [계기판 RPM과 플래그](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L603-L606) | `0x0A6806` / `0x0A48D8`에서 B2[7] 한 비트를 추출한다. 플래그 위치만 일치하며, B2[6:0]+B1[7:2]의 13비트 수치 추출은 미확인이다. |
| `0x080` · 20 | [EMS_DCT11.N](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L487-L492) | `0x0A5F54`, `0x0A5F5E` / `0x0A4026`, `0x0A4030`에서 B2와 B3을 따로 읽는다. 첫 번째 그룹에 속한다. 두 바이트를 RPM으로 결합하는지 미확인이다. |
| `0x080` · 147 | 위와 같은 ID | 세 번째 그룹이다. `0x0A6866` / `0x0A4938`에서 B7[7:4]를 읽는다. 서로 다른 버퍼의 입력을 합치지 않았다. |
| `0x081` · 146 | [엔진 운전 상태](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L433-L438) | `0x0A6858` / `0x0A492A`에서 B7[7:4]를 읽는다. B1의 엔진 운전 상태 전달은 미확인이다. |
| `0x280` · 124 | [N_32](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L471-L483) | `0x0A674A` / `0x0A481C`의 읽기 대상은 B7이다. B4의 값은 미확인이다. |
| `0x18F` · 136 | [ISG와 공회전 목표값](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L281-L293) | `0x0A67E0` / `0x0A48B2`의 읽기 대상은 B7[7:6]이다. B4[5:3]의 ISG 상태 전달은 미확인이다. B5는 목표값으로 현재 회전수와 구분한다. |
| `0x556` · 61 | [EngFrzFrm11](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L680-L684) | `0x0A1088` / `0x09F15A`부터 B7+B6을 조합한다. B3+B2의 진단용 RPM은 실시간 측정 근거가 없다. |

변속 레버의 `0x52A`는 [계기판 표시 코드](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L1663-L1664) 후보로만 남겼다. 공개 자료의 [차종별 선택](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L747-L754)과 [변속 위치 처리](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/carstate.py#L344-L360)에서 일반형 TM은 LVR12를 사용한다. 두 파일의 수신표에서 LVR12와 LVR11의 ID `0x367`, `0x368`을 찾지 못했다.

### ACC와 메시지 조립 근거

| 동작 | STDGEN5 | DAUDIOPLUS |
|---|---|---|
| ACC 콜백 등록 | `0x0047BC` | `0x004830` |
| 콜백 인수 2 / 1 | `0x083DBE` / `0x083E06` | `0x08229E` / `0x0822E6` |
| 2와 비교 / 상태 워드 RAM | `0x054E64` / `0x4000EBC4` | `0x054DC0` / `0x4000EAB4` |
| ACC 모드 진입 조건 → ACC MODE 기록 | `0x059DEE` → `0x05AC6E` | `0x059B0A` → `0x05A6F6` |
| 채널 3 환산 / 결과 RAM | `0x082A1E` / `0x40011FEA` | `0x080EFE` / `0x40011E7C` |
| 채널 4 보정값 저장 | `0x05D904` | `0x05D370` |
| 문 조건 판정 → STOP_DOOR_OPEN 기록 | `0x05DA42` → `0x05A9EA` | `0x05D4AE` → `0x05A47A` |

- ACC 변경 시 원래 인수를 보내고, 주기 상태에는 상태 워드의 최상위 비트를 복사한다. 엔진 가동과 시동 시작 시점은 ACC만으로 판단할 수 없다.
- 채널 3은 입력에 141을 곱하고 100으로 나눈 정수값을 사용한다. 실제 차속과의 관계는 미확인이다. 채널 4의 값은 0이면 0, 그 외에는 5를 더한다.
- 두 파일 모두 `0x047F8C`에서 `0x17F`의 B0 하위 2비트를 추출한다. `0xC40C` B3에 원시 코드를 쓰고, 문 열림 조건은 코드가 1일 때 성립한다. 그랜저 IG는 같은 ID의 길이가 17 B이며 1비트를 쓴다. `0x813D` B14에는 잠금 해제 외의 조건도 관여한다.

## 수신표와 검증

Ghidra의 PowerPC 빅엔디언 VLE 모드에서 파일 시작을 0으로 두고 확인했다. 그룹 경계는 0, 41, 51, 112다. 일반 표의 112개 항목은 16비트 값을 4로 나눠 CAN ID를 얻는다. 추가 표 521칸에서 유효한 슬롯이 있는 74칸은 하위 11비트를 읽었다. 양쪽 모두 슬롯 0~185의 중복·누락이 없고 ID와 길이가 일치했다. 154개 슬롯에 저장 포인터가 있었다. [CSV](can-buffers.csv)에 공개 후보 19종과 문 입력 1종, 추가 대조한 7개 슬롯까지 파일별로 27개씩 기록했다.

| 파일 내 기준 위치 | STDGEN5 | DAUDIOPLUS |
|---|---|---|
| 그룹 경계 / 일반 ID 표 | `0x0C835C` / `0x0C8C44` | `0x0C63BC` / `0x0C6CA4` |
| 추가 ID 표 / 추가 슬롯 표 | `0x0C8830` / `0x0C8D24` | `0x0C6890` / `0x0C6D84` |
| 일반 슬롯 표 | `0x0C9136` | `0x0C7196` |
| 길이 표 / 포인터 표 | `0x0C9218` / `0x0C92D4` | `0x0C7278` / `0x0C7334` |
| ID 표 참조 / 슬롯 표 참조 | `0x0AA4D8` / `0x0A9EE8` | `0x0A85AA` / `0x0A7FBA` |
| 길이 읽기 / 포인터 표 참조 | `0x0A9500` / `0x0A955A` | `0x0A75D2` / `0x0A762C` |

두 파일에서 메시지 ID의 상·하위 바이트, 데이터 길이와 끝 1 B를 더한 길이, 필드 저장 위치를 대조했다. 파일당 8개 필드의 11개 바이트 저장 명령이 표와 일치했다.

CAN 후보 19개 ID에 대해 전체 0, 전체 1, 한 비트씩만 1인 합성 입력 1,142개로 CSV의 바이트 위치와 공개 DBC의 시작 비트·폭을 비교했다. 필드 대조 4,796회에서 불일치가 없었다. 수치형 항목은 부호와 배율, 오프셋도 비교했다. 속도 단위와 변속 레버는 원시 코드까지만 자동 비교했다. 이 검사는 표의 일관성만 확인한다.

## 시험 자료

[현대 내비게이션 업데이트 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)에서 국내 `SantaFe_2018_BlueLink`의 `TM.KOR.SOP.V141.260114.STD_H`를 기준으로 삼았다. 배포 목록에 있는 두 경로의 마이컴만 확인했다. 각 파일의 CRC32가 배포 목록과 일치했다.

| 파일 | 크기(B) | CRC32 | SHA-256 |
|---|---:|---|---|
| `SantaFe_2018_BlueLink.ver` | 38,569 | `2F3DA064` | `ef7833de20f07e5873f520be76e3ffed9742f269c8750090f6be34804d789f4f` |
| `STDGEN5/kor/hyundaiC/update/micom/tm/micom_sw.bin` | 1,048,452 | `FA92E12F` | `56e15588caa00bed25afefe2e161ef22c0de4b399a7c0776ab194a664e5d8a05` |
| `DAUDIOPLUS/kor/tm/update/micom/micom_sw.bin` | 1,048,452 | `E635A463` | `77edd75cf2f50c7f5d9cb838bbc3367a5390bb8015d446bafd2169e28eac857e` |

실차에서 ACC, IGN ON, 엔진 가동, 정지, 종료 시점의 내비 수신 기록과 계기판을 같은 시각에 대조해야 한다. 누적 거리는 단위와 자릿수 변화, RPM은 정지와 공회전에서의 값과 무효값을 확인하기 전까지 미연동으로 유지한다.

## 정리

싼타페 전용 임시 작업 자료 약 28.6 MiB를 삭제했다. 배포 목록과 마이컴 사본, 명령 목록, 검산용 스크립트와 테스트 로그, 브라우저 시험용 사본·화면·프로필이 대상이다. 원본 바이너리는 저장소에 보관하지 않았다. 주소표, 파일 해시, 검증 근거와 테스트를 남기고 공용 도구와 다른 차량의 원본은 유지했다.
