# 현대 코나 OS · OS19 · OSEV · OSSE

[비교표 열기](../../index.html) · [주요 값의 파일별 주소](focus.csv) · [국내 배포 목록과 파일별 지문](files.csv) · [전체 분석 순서](../../PRIORITY.md)

2026-12-29 · 내연기관 사양은 **RPM과 두 차속의 개별 읽기**, EV는 **계기판 차속과 누적거리의 4 B 원문 전달**을 확인했다. 신호명과 배율은 공개 자료와 비교한 후보다. 차량에서 실제로 선택한 파일, CAN 송신, Android API 17의 서비스·권한·수신, 표시값과 수신 주기는 검증하지 않았다. 모든 후보는 오프라인 비교용이며 REVIA 앱 연동과 지원 목록은 그대로다.

## 어느 표를 볼까

[현대 국내 내비 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)의 6개 사양을 3개 배포 묶음과 대조했다. 일반형 408행은 OS19, 블루링크 542행은 OSEV, 아이언맨 383행은 OSSE가 목록 머리글에 표시된다. 요청 모델과 머리글을 따로 기록하고 각 모델의 하위 경로로 파일을 구분했다. EV는 같은 내비 모델에도 두 가지 복사표가 있어 별도로 비교한다.

| 분석표 | 내비 모델 | 파일 순서 | 파일당 수신 슬롯 | 0x8BC7 번호 수 | 개별 읽기 후보 | 원문만 확인한 후보 |
|---|---|---|---:|---:|---:|---:|
| [OS 표준형](../../kona-os-standard.md) | OSAS.S5AMN.KR | os-m-std / os-m-da | 61 | 미확인 | 68 | 0 |
| [OS 블루링크](../../kona-os-bluelink.md) | OSAS.S5AMC.KR | os-h-std / os-h-da | 61 | 35 | 68 | 20 |
| [OS19 표준형](../../kona-os19-standard.md) | OSBS.S5AMN.KR | os19-m-std / os19-m-da | 63 | 미확인 | 68 | 0 |
| [OS19 블루링크](../../kona-os19-bluelink.md) | OSBS.S5AMC.KR | os19-h-std / os19-h-da | 63 | 35 | 68 | 20 |
| [EV 블루링크 · STDGEN5](../../kona-osev-std.md) | OSAE.S5AMC.KR | osev-h-std | 162 | 118 | 8 | 67 |
| [EV 블루링크 · DAUDIOPLUS](../../kona-osev-da.md) | OSAE.S5AMC.KR | osev-h-da | 126 | 82 | 8 | 67 |
| [아이언맨 OSSE · 블루링크](../../kona-osse.md) | OSCS.S5AMC.KR | osse-h-da | 63 | 35 | 68 | 20 |

비교표에서 나란히 적은 두 주소는 STDGEN5 / DAUDIOPLUS 순이다. 일반형 M의 두 번째 파일은 DAUDIOPLUS_M이다. OSSE의 유일한 DAUDIOPLUS는 OS19 블루링크의 **STDGEN5**와 전체 바이트가 같아 `os19-h-std`의 주소를 참조한다. 각 열은 경로별 건수다. 같은 값이 여러 CAN ID에 있을 수 있다. 복사 번호 수에는 의미가 밝혀지지 않은 원문도 포함된다.

## 주행·시동 신호

내연기관의 주소 예시는 `os-h-std`, EV는 `osev-h-std` 기준이다. B0부터 세며 `B3+B2`는 B3이 상위 바이트다. 첫 읽기와 복사표는 해당 파일 첫 바이트가 0인 오프셋이다. RAM은 수신 슬롯 시작 주소다. 다른 파일의 대응 위치는 [주요 값 표](focus.csv)에서 모델과 파일로 검색한다.

| 사양 · 후보 | CAN ID · 길이 | 위치 · 변환 | 수신 RAM | 첫 읽기 | 하위 번호 · 복사표 |
|---|---|---|---|---|---|
| 내연 RPM | 0x316 · 8 | B3+B2 × 0.25 rpm | 0x40011338 | 0x09EFB0 | 0x0B · 0x0BAA34 |
| 내연 엔진 차속 | 0x316 · 8 | B6 km/h | 0x40011338 | 0x0A48AE | 0x0B · 0x0BAA34 |
| 내연 변속기 차속 | 0x112 · 8 | B2 km/h | 0x400113C2 | 0x0A4C82 | 0x1D · 0x0BAAC4 |
| 내연 시동 스위치 | 0x541 · 8 | B0[2:0] 코드 | 0x40011318 | 0x0A41E2 | 0x07 · 0x0BAA14 |
| 내연 스타터 릴레이 | 0x541 · 8 | B5[4] 코드 | 0x40011318 | 0x0A436A | 0x07 · 0x0BAA14 |
| 내연 엔진 상태 | 0x260 · 8 | B3[6:4] 코드 | 0x40011358 | 0x0A494C | 0x0F · 0x0BAA54 |
| 내연 정상 가동 | 0x18F · 8 | B7[5] 코드 | 0x40011330 | 0x0A4B50 | 0x0A · 0x0BAA2C |
| 내연 의미 미확인 | 0x5D0 · 8 | B2+B1+B0 원시값 | 0x40011300 | 0x09EC1E | 0x02 · 0x0BA9EC |
| EV 계기판 차속 | 0x4F1 · 4 | (B2[0]+B1) × 0.5, B2[1]이 0이면 km/h, 1이면 mph | 0x40011C6A | 미확인 | 0x2B · 0x0DEE54 |
| EV 누적거리 | 0x5B0 · 4 | (B2+B1+B0) × 0.1 km | 0x40011C6E | 미확인 | 0x2C · 0x0DEE5C |

- [공통 DBC](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc)와 길이·비트 위치·폭·순서를 대조하고 [공개 코나 CAN 목록](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L225-L248)에서 같은 ID와 길이가 있는 표본 수를 셌다. 각 사양의 실측 자료는 없다. OSSE 전용 표본도 없어 OS를 참고했다.
- OS 표본 3개 모두 `0x541`과 `0x260`이 있고 `0x316`, `0x112`, `0x18F`는 없다. 반대로 표본에 있는 `0x4F1`과 `0x5B0`은 분석한 내연 마이컴의 수신 슬롯에서 찾지 못했다. `0x5D0`의 24비트 값과 `0x56E`의 B1+B2+B3은 단위가 불명확해 누적거리로 환산하지 않았다.
- EV 표본 8개 모두 `0x4F1`과 `0x5B0`이 있다. 개별 함수가 읽는 것은 각각 B3[7]뿐이다. 원문 복사와 별개로 속도·누적거리 필드를 추출하는 순정 함수는 미확인이다. `0x549`의 배터리 값을 구동 배터리로 간주하지 않는다. `0x372` 수신은 미확인이며 변속 레버, 엔진 회전수와 스타터 판정을 가져오지 않았다.

## 파일에서 주소를 대조한 방법

[표 시작과 크기](meta.csv) · [참조 명령](meta-refs.csv) · [그룹 경계](groups.csv) · [OS M](os-m-buffers.csv) · [OS H](os-h-buffers.csv) · [OS19 M](os19-m-buffers.csv) · [OS19 H 및 OSSE](os19-h-buffers.csv) · [EV STD](osev-h-std-buffers.csv) · [EV DA](osev-h-da-buffers.csv)

1. PowerPC VLE의 빅엔디언 표에서 일반 ID는 16비트 값의 상위 14비트, 별도표는 하위 11비트로 대조했다. 별도표는 빈 칸을 제외하고 원래 값의 표 크기 나머지가 인덱스와 같았다. 슬롯 번호로 길이와 4 B 포인터를 조회해 RAM이 지정된 784행을 기록했다. `0x111`은 내연기관에서 1 B와 8 B 두 그룹에 나타나며 H의 하위 `0x1C`는 8 B에만 일치한다.
2. [읽기 함수](readers.csv) 4,356개에 대해 명령에서 얻은 추출식을 영·전체 1·단일 비트 입력 263,944개와 복합 입력 21,780개로 검산했다. [파일별 집계](summary.csv)의 공통 DBC 일치 2,090행 중 기존 비교 항목과 대응되는 후보를 추렸다. [콜백 분류](callbacks.csv)에서 내연 주요 주행값과 EV 계기판의 해당 읽기 번호는 분류 0이며 처리 함수 포인터가 비어 있다. 다른 전송 경로는 별도 대조했다.
3. H의 `0x8BC7` 표는 RAM 4 B, 길이 1 B, 여백 3 B로 구성된다. 6개 파일 340행 모두 수신 RAM과 길이가 한 슬롯으로 연결된다. 내연 H의 생성 위치는 `0x0474E4`, EV는 `0x06757A`다. 카운터 하위 3비트가 0일 때 전체 표를 순회한다. 내연은 앞에 `0x21`, 조건에 따라 끝에 `0x22`를 복사하며 EV는 각각 `0x38`, `0x4A`다. M에서 같은 복사표는 찾지 못했다.
4. 내연 H의 35개 번호는 OS·OS19에서 같다. EV의 두 파일은 처음 82개 ID·길이가 같고 STD에 36개가 더 있다. **하위 `0x0B`는 내연 H에서 `0x316`, EV에서 `0x5F6`이며 둘 다 8 B다.** 길이만으로 차종을 고를 수 없다.

## 전원·차체

[전원과 펄스](power-pulse.csv) · [주기 상태 보관 조건](body-conditions.csv) · [0xC40C 전 바이트](body.csv)

- `0x8133 B0`의 ACC 변경값은 1이 꺼짐, 2가 켜짐이다. `0x813D B0`의 주기값은 0이 꺼짐, 1이 켜짐이다. ACC만으로 엔진 가동이나 EV READY를 판정하지 않는다. 채널 3 펄스는 `0x8131 B0+B1`과 `0x813D B6+B7`에서 확인했고 거리·속도 환산은 보류했다.
- `0x813D`의 B14, B15에는 내연의 `0x15E B0[2]`, `0x15D B0[2]` 또는 EV의 `0x17F B1[1:0]`, `0x17F B0[1:0]` 등이 보관 조건을 거쳐 반영된다. 물리적 의미는 미확인이다.
- `0xC40C`는 내연 17 B, EV 60 B로 10개 파일의 전체 256바이트 중 고정값 94개와 입력값 162개를 구분했다. 내연 B7과 B8은 같은 `0x15D B1[6]`에서 유래한다. EV B17~58은 0xFF이고 B59는 `0x55E B4[3:0]` 중 0~4의 보관값이다.

## 오프라인 검산

```sh
python3 scripts/decode_signals.py kona-os-bluelink --record 0x0B 0000A00F00003C00
python3 scripts/decode_signals.py kona-os-standard --can 0x112 00003C0000000000
python3 scripts/decode_signals.py kona-osev-std --record 0x2B 00780000
python3 scripts/decode_signals.py kona-osev-da --record 0x2C 40E20100
```

예상값은 1,000 rpm과 60 km/h, 변속기 60 km/h, EV 60 km/h, EV 12,345.6 km다. 기존 REVIA 분석 프레임 형식으로 5개 프로필에 대해 모든 복사 번호와 앞뒤 추가 번호를 넣었다. Python과 Java `HscanFrameDecoder.analysis`에서 정상 모의 프레임 15개를 수용하고 XOR 또는 길이가 잘못된 30개를 거부했다. Java에는 19 B씩 분할해 넣었다. 실물에서 캡처한 데이터는 없다.

## 체크섬

독립 `micom_sw.bin` 11개는 각 1,048,452 B다. 목록의 크기·CRC32 확인 후 SHA-256으로 비교했다. `osse-h-da`는 파일 번호 349131, CRC32 6A75BEFA로 아래 `os19-h-std`와 전체 비교까지 일치했다. [공통 체크섬 목록](../../micom-hashes.csv)에는 중복을 뺀 10개만 등록했다.

| 파일 | 파일 번호 | CRC32 | SHA-256 |
|---|---:|---|---|
| os-h-da | 348916 | 9FFD13EC | `5d4943172ab4831140ce3c5200d926b3a003474dda89dffd2477d588076d6da7` |
| os-h-std | 349010 | 269E8322 | `dfc4879bbb3e10fcd19837acbbdb3978d97e4dacd0302bb204ad48c239245b2b` |
| os-m-da | 349076 | 8B9046CD | `c85d0c8b78f3974e683843367bb37ad90ef4bf2bede6d8000438444b4db1c4d7` |
| os-m-std | 349111 | 3A15FC86 | `b70a8e0d1f87879e139230ccc64e0ac72f9ca0b8731071761e81fada483df73e` |
| os19-h-da | 348944 | 0A9FDCB9 | `fde7d67c3d6e1efec51d6f5ae59686fd38eb7007ac5eb3aa5c274a42e9abadd6` |
| os19-h-std | 349049 | 6A75BEFA | `d99be7c931fe92666dea47a769105f5e8ec3698d407b05a1821756a9ce8dc904` |
| os19-m-da | 349090 | 2E25995B | `cae279fc11a1ae787ea366a76d694a82788bc5966263af0e9ac503a82db79620` |
| os19-m-std | 349115 | 32DB9676 | `ed6d966f2fdc23e622071c85298551c83eaea13d619050717cba035c0e9bca7d` |
| osev-h-da | 348888 | AB2D43A1 | `9faf73bed36db23fb6b433408351a4b3bcc10b0fba365e3d450f337f44453b4c` |
| osev-h-std | 348972 | 54880796 | `0b97caafeec722bda0686f0501f9e0b10310f661be2548e4ec9a96fd5b8145f9` |

검산 후 이 차량용 배포 목록 사본, 마이컴 11개, 분석 환경, 시험 출력과 로그 등 임시 파일 2,266개(71,178,587 B)를 삭제했다. 기존 보관 원본과 공유 도구는 유지했다.
