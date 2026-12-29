# 현대 쏘나타 LF 뉴라이즈 · 국내 순정 5세대

[차종별 비교](../../index.html) · [파일별 주요 주소](focus.csv) · [국내 배포 목록](catalogs.csv) · [분석 순서](../../PRIORITY.md)

2026-12-29 · **하이브리드 표준형과 블루링크의 STDGEN5가 일치한다.** 두 DA 파일은 서로 다르다. 플러그인 하이브리드 두 파일도 별도로 대조했다. 표준형 요청의 응답 머리글은 LFFL이지만 실제 `lfflhev` 경로의 파일 번호로 확인했다.

- 5개 파일에서 `0x316`과 `0x541`은 각각 8 B 순차 복사다. 하위 `0x07`과 `0x04`에서 RPM·시동 후보를 오프라인으로 확인할 수 있다. 개별 비트 추출, 구동 가능 상태와 실제 내비 수신은 미확인이다.
- `0x4F1`과 `0x5B0`의 수신 슬롯은 찾지 못했다. [일반형](../sonata-lf-new-rise/README.md)의 계기판 속도·누적거리 해석은 연결하지 않았다.
- `0x8BC7` 개수 하위 바이트 저장 명령은 HEV `0x04838C`, PHEV `0x048390`이다. 상위 바이트는 각각 10바이트 뒤 명령에서 저장한다. 하위 `0x27`은 `0x5A0` 8 B 조건부 복사에 쓰인다.

CAN 신호명과 환산식은 후보이며 실제 장착 사양·실차 송신·Android API 17 서비스 구독·표시값은 검증 전이다. 앱 지원 여부와 설치 조건은 바꾸지 않았다.

## 사양별 주소표

사양을 선택하면 신호별 위치와 단위를 볼 수 있다. 원문 수는 하위 번호표에 연결된다. 파일이 두 개면 수신·읽기·원문 수는 각각 파일 한 개 기준이다. 개별 추출과 원문 복사로만 확인한 후보를 구분했다.

| 사양 | 주소 순서 | 수신 슬롯 | 읽기 함수 | 원문 수 | 개별 추출 후보 | 원문만 확인한 후보 |
|---|---|---:|---:|---:|---:|---:|
| [하이브리드 표준형](../../sonata-lf-hybrid-hev.md) | lfflhev-h-std / lfflhev-m-da | 84 | 268 | [40](hev-records.csv) | 2 | 40 |
| [하이브리드 블루링크](../../sonata-lf-hybrid-hev-bluelink.md) | lfflhev-h-std / lfflhev-h-da | 84 | 268 | [40](hev-bluelink-records.csv) | 2 | 40 |
| [플러그인 블루링크](../../sonata-lf-hybrid-phev.md) | lfflphev-h-std / lfflphev-h-da | 84 | 268 | [40](phev-records.csv) | 2 | 40 |

## 주행·시동 주요 값

각 사양의 첫 파일 기준이다. 주소는 파일 시작부터의 바이트 오프셋이고 RAM은 수신 슬롯의 시작 위치다. 첫 읽기가 비어 있으면 해당 비트의 개별 추출은 미확인이다. B0부터 세고 B3+B2는 B3이 상위 바이트다.

| 기준 파일 | 후보 | CAN ID · B | 위치 | 환산 · 단위 | 수신 RAM | 첫 읽기 | 하위 번호 | 복사표 |
|---|---|---|---|---|---|---|---|---|
| lfflhev-h-std | 시동 스위치 | 0x541 · 8 | B0[2:0] | x 코드 | 0x40011A70 | — | 0x04 | 0x0BD394 |
| lfflhev-h-std | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x40011A88 | — | 0x07 | 0x0BD3AC |
| lfflhev-h-std | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x40011A88 | — | 0x07 | 0x0BD3AC |
| lfflhev-h-std | 시동 스위치 | 0x541 · 8 | B0[2:0] | x 코드 | 0x40011A70 | — | 0x04 | 0x0BD394 |
| lfflhev-h-std | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x40011A88 | — | 0x07 | 0x0BD3AC |
| lfflhev-h-std | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x40011A88 | — | 0x07 | 0x0BD3AC |
| lfflhev-h-std | 시동 스위치 | 0x541 · 8 | B0[2:0] | x 코드 | 0x40011A70 | — | 0x04 | 0x0BD394 |
| lfflhev-h-std | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x40011A88 | — | 0x07 | 0x0BD3AC |
| lfflhev-h-std | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x40011A88 | — | 0x07 | 0x0BD3AC |
| lfflhev-h-std | 시동 스위치 | 0x541 · 8 | B0[2:0] | x 코드 | 0x40011A70 | — | 0x04 | 0x0BD394 |
| lfflhev-h-std | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x40011A88 | — | 0x07 | 0x0BD3AC |
| lfflhev-h-std | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x40011A88 | — | 0x07 | 0x0BD3AC |
| lfflphev-h-std | 시동 스위치 | 0x541 · 8 | B0[2:0] | x 코드 | 0x40011A68 | — | 0x04 | 0x0BCE78 |
| lfflphev-h-std | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x40011A80 | — | 0x07 | 0x0BCE90 |
| lfflphev-h-std | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x40011A80 | — | 0x07 | 0x0BCE90 |

## 전원과 차체

[전원·펄스 명령](power-pulse.csv) · [0x813D 상태 조건](body-conditions.csv) · [0xC40C 전 바이트](body.csv)

`0x8133 B0` 변경값은 1 꺼짐·2 켜짐, `0x813D B0` 주기값은 0 꺼짐·1 켜짐이다. ACC와 엔진 가동은 구별한다. 채널 3 펄스 `0x8131 B0+B1`과 `0x813D B6+B7`의 물리 단위는 미확인이다.

| 파일 | ACC 변경 저장 | ACC 주기 저장 | 0xC40C B2 입력 | B2 저장 | 0x8BC7 생성 | 호출 |
|---|---|---|---|---|---|---|
| lfflhev-h-da | 0x056098 | 0x058A50 | 0x168 B2[2] | 0x0487F8 | 0x04811E | 0x04DA22 |
| lfflhev-h-std | 0x05613A | 0x058B7A | 0x168 B2[2] | 0x0487F8 | 0x04811E | 0x04DA22 |
| lfflhev-m-da | 0x056098 | 0x058A50 | 0x168 B2[2] | 0x0487F8 | 0x04811E | 0x04DA22 |
| lfflphev-h-da | 0x056538 | 0x058EF0 | 0x168 B2[2] | 0x0487FE | 0x048122 | 0x04DEC2 |
| lfflphev-h-std | 0x0565DA | 0x05901A | 0x168 B2[2] | 0x0487FE | 0x048122 | 0x04DEC2 |

## 배포 파일과 검산

[현대 공식 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version) · [배포 경로와 파일 번호 대조](files.csv) · [공통 체크섬 표](../../micom-hashes.csv)

| 내비 모델 | 요청 버전 | 목록 행 | 같은 목록의 대상 파일 번호 또는 패키지 번호 |
|---|---|---:|---|
| LFAH.S5AMC.KR | LFFLHEV.KOR.SOP.V141.260114.STD_H | 425 | 348640 348672 |
| LFAH.S5AMN.KR | LFFLHEV.KOR.SOP.V141.260114.STD_M | 408 | 348613 348632 |
| LFAP.S5AMC.KR | LFFLPHEV.KOR.SOP.V141.260114.STD_H | 425 | 348712 348749 |

한 목록에 여러 사양의 파일이 함께 있을 수 있다. 경로의 차종 구분으로 분리한 뒤 각 `micom_sw.bin` 1,048,452 B의 크기·CRC32와 전체 SHA-256을 확인했다. 같은 파일은 기준 파일 이름을 표시했다.

| 파일 | 번호 | CRC32 | SHA-256 또는 동일 기준 파일 |
|---|---:|---|---|
| lfflhev-h-da | 348640 | 840143EB | `d3be6f2934269554fd565b6472176b2ae4256831da154cd8b34f9e6c703e8002` |
| lfflhev-h-std | 348672 | BE3A8A52 | `1199fd51b14f2bff3d5448d2a7d26d482c366b9b2f495e2960265c3103fd58cd` |
| lfflhev-m-da | 348613 | E5162957 | `295ab80a756c83d7c71a230016a5ab674ca4db53ed53ca0d239ae7bd4eb7c95e` |
| lfflhev-m-std | 348632 | BE3A8A52 | lfflhev-h-std |
| lfflphev-h-da | 348712 | 522DB1A0 | `5d1c78e5839d1967ded09804bc882f1bded3bff19491f55aaf2de40bbea049d6` |
| lfflphev-h-std | 348749 | 818F4B8F | `27a457256439e268f8c2aafab9fed6664de029a1e573ad7539e8fcccc5b40da8` |

[수신 슬롯](can-buffers.csv) · [표 시작](meta.csv) · [그룹 경계](groups.csv) · [명령·호출 위치](meta-refs.csv) · [읽기 함수](readers.csv) · [파일별 집계](summary.csv) · [콜백](callbacks.csv) · [주요 필드별 처리 분기](handler.csv)

PowerPC VLE 빅엔디언 표의 슬롯별 수신 RAM·길이를 대조했다. 읽기 함수 1,340개의 추출식에 영·전체 1·단일 비트 입력 70,360개와 복합 입력 6,700개를 대입했다. [공통 DBC](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc)의 길이·위치·폭·순서를 비교했다. 처리 분기 0은 확인한 콜백의 함수 포인터가 비어 있음을 뜻한다. 원문 복사 여부는 별도 확인했다.

검산 후 차량별 임시 작업 폴더에서 목록 사본과 분석용 파일 등 38개(13,518,875 B)를 삭제했다. 보관 원본과 공유 도구는 유지했다.
