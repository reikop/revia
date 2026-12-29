# 현대 i40 VF · 국내 순정 5세대

[차종별 비교](../../index.html) · [파일별 주요 주소](focus.csv) · [국내 배포 목록](catalogs.csv) · [분석 순서](../../PRIORITY.md)

2026-12-29 · **2017과 2018 배포 경로 10개 중 고유 파일 6개를 분석했다.** 2017은 VF와 VFSD 각각에서 표준형과 블루링크 두 파일 쌍이 일치했다. 2018 VFPE2와 VFPE2SD는 같은 모델명으로 표시되지만 요청 버전과 경로가 달라 분리했다.

`0x316 B3+B2` RPM과 B6 엔진 차속을 개별 추출하고 원문도 하위 `0x09`로 복사한다. `0x4F1`은 8 B라서 4 B 계기판 속도식을 제외했다. `0x541`과 `0x5B0` 수신 슬롯은 확인되지 않았다. 같은 36개 복사표를 쓰는 벨로스터 JS와도 번호가 다르다.

CAN 신호명과 환산식은 후보이며 실제 장착 사양·실차 송신·Android API 17 서비스 구독·표시값은 검증 전이다. 앱 지원 여부와 설치 조건은 바꾸지 않았다.

## 사양별 주소표

사양을 선택하면 신호별 위치와 단위를 볼 수 있다. 원문 수는 하위 번호표에 연결된다. 파일이 두 개면 수신·읽기·원문 수는 각각 파일 한 개 기준이다. 개별 추출과 원문 복사로만 확인한 후보를 구분했다.

| 사양 | 주소 순서 | 수신 슬롯 | 읽기 함수 | 원문 수 | 개별 추출 후보 | 원문만 확인한 후보 |
|---|---|---:|---:|---:|---:|---:|
| [2017 VF · 표준형 및 블루링크](../../i40-vf-2017.md) | vf-h-std / vf-h-da | 63 | 341 | [36](2017-records.csv) | 26 | 14 |
| [2017 VFSD · 표준형 및 블루링크](../../i40-vf-2017-saloon.md) | vfsd-h-std / vfsd-h-da | 63 | 341 | [36](2017-saloon-records.csv) | 26 | 14 |
| [2018 VFPE2 · 블루링크](../../i40-vf-2018.md) | vfpe2-h-da | 63 | 341 | [36](2018-records.csv) | 26 | 14 |
| [2018 VFPE2SD · 블루링크](../../i40-vf-2018-saloon.md) | vfpe2_sd-h-da | 63 | 341 | [36](2018-saloon-records.csv) | 26 | 14 |

## 주행·시동 주요 값

각 사양의 첫 파일 기준이다. 주소는 파일 시작부터의 바이트 오프셋이고 RAM은 수신 슬롯의 시작 위치다. 첫 읽기가 비어 있으면 해당 비트의 개별 추출은 미확인이다. B0부터 세고 B3+B2는 B3이 상위 바이트다.

| 기준 파일 | 후보 | CAN ID · B | 위치 | 환산 · 단위 | 수신 RAM | 첫 읽기 | 하위 번호 | 복사표 |
|---|---|---|---|---|---|---|---|---|
| vf-h-std | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x4001128C | 0x09DB42 | 0x09 | 0x0B8408 |
| vf-h-std | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x4001128C | 0x0A2AFE | 0x09 | 0x0B8408 |
| vfsd-h-std | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x4001128C | 0x09DB42 | 0x09 | 0x0B8408 |
| vfsd-h-std | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x4001128C | 0x0A2AFE | 0x09 | 0x0B8408 |
| vfpe2-h-da | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x40011290 | 0x09DC3E | 0x09 | 0x0B8504 |
| vfpe2-h-da | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x40011290 | 0x0A2BFA | 0x09 | 0x0B8504 |
| vfpe2_sd-h-da | 엔진 회전수 | 0x316 · 8 | B3+B2 | x × 0.25 rpm | 0x40011290 | 0x09DC3E | 0x09 | 0x0B8504 |
| vfpe2_sd-h-da | 차량 속도 | 0x316 · 8 | B6 | x km/h | 0x40011290 | 0x0A2BFA | 0x09 | 0x0B8504 |

## 전원과 차체

[전원·펄스 명령](power-pulse.csv) · [0x813D 상태 조건](body-conditions.csv) · [0xC40C 전 바이트](body.csv)

`0x8133 B0` 변경값은 1 꺼짐·2 켜짐, `0x813D B0` 주기값은 0 꺼짐·1 켜짐이다. ACC와 엔진 가동은 구별한다. 채널 3 펄스 `0x8131 B0+B1`과 `0x813D B6+B7`의 물리 단위는 미확인이다.

| 파일 | ACC 변경 저장 | ACC 주기 저장 | 0xC40C B2 입력 | B2 저장 | 0x8BC7 생성 | 호출 |
|---|---|---|---|---|---|---|
| vf-h-da | 0x053B50 | 0x056504 | 0x104 B1[1] | 0x047BFC | 0x0474E4 | 0x04BA3E |
| vf-h-std | 0x053BB6 | 0x0565F2 | 0x104 B1[1] | 0x047BFC | 0x0474E4 | 0x04BA3E |
| vfpe2-h-da | 0x053C3C | 0x056678 | 0x104 B1[1] | 0x047BFC | 0x0474E4 | 0x04BA3E |
| vfpe2_sd-h-da | 0x053C3C | 0x056678 | 0x104 B1[1] | 0x047BFC | 0x0474E4 | 0x04BA3E |
| vfsd-h-da | 0x053B50 | 0x056504 | 0x104 B1[1] | 0x047BFC | 0x0474E4 | 0x04BA3E |
| vfsd-h-std | 0x053BB6 | 0x0565F2 | 0x104 B1[1] | 0x047BFC | 0x0474E4 | 0x04BA3E |

## 배포 파일과 검산

[현대 공식 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version) · [배포 경로와 파일 번호 대조](files.csv) · [공통 체크섬 표](../../micom-hashes.csv)

| 내비 모델 | 요청 버전 | 목록 행 | 같은 목록의 대상 파일 번호 또는 패키지 번호 |
|---|---|---:|---|
| VFAS.S5AMC.D4KR | VFSD.KOR.SOP.V141.260114.STD_H | 451 | 349734 349744 349774 349802 |
| VFAS.S5AMC.D5KR | VF.KOR.SOP.V141.260114.STD_H | 451 | 349734 349744 349774 349802 |
| VFAS.S5AMN.D4KR | VFSD.KOR.SOP.V141.260114.STD_M | 403 | 349815 349829 349844 349848 |
| VFAS.S5AMN.D5KR | VF.KOR.SOP.V141.260114.STD_M | 403 | 349815 349829 349844 349848 |
| VFBS.S5AMC.D5KR | VFPE2.KOR.SOP.V141.260114.STD_H | 411 | 349879 349907 |
| VFBS.S5AMC.D5KR | VFPE2SD.KOR.SOP.V141.260114.STD_H | 411 | 349879 349907 |

한 목록에 여러 사양의 파일이 함께 있을 수 있다. 경로의 차종 구분으로 분리한 뒤 각 `micom_sw.bin` 1,048,452 B의 크기·CRC32와 전체 SHA-256을 확인했다. 같은 파일은 기준 파일 이름을 표시했다.

| 파일 | 번호 | CRC32 | SHA-256 또는 동일 기준 파일 |
|---|---:|---|---|
| vf-h-da | 349774 | 94B20EFB | `e166d2f6a38fb0cb6584122151ffe4790a76dfeba9d7c501031100283064d5ae` |
| vf-h-std | 349734 | 57E5019E | `b96a3a0c35a01031bb4df85139e26ef1704c874fe800f9635ee295f79e0bd957` |
| vf-m-da | 349815 | 94B20EFB | vf-h-da |
| vf-m-std | 349844 | 57E5019E | vf-h-std |
| vfpe2-h-da | 349907 | 9F40DC74 | `e0428ce73bb1e576af08a7badf1be35db654fc8cf34a12f1e3a99dfed77ed955` |
| vfpe2_sd-h-da | 349879 | 8E6E5115 | `b14fd666baa00877e50710b8a2453c9ea02d1532c5f0a97af212b78d19c3fd25` |
| vfsd-h-da | 349802 | 427C7A24 | `377f0a6b922c02dc27edd7c8365d6026b5e27c0854450cf07d409128ee76c1de` |
| vfsd-h-std | 349744 | C6F97EE8 | `532d5f62e25e96d0904f270d7f87b3e7cf88102363b0fb1dc9abc255d2035333` |
| vfsd-m-da | 349829 | 427C7A24 | vfsd-h-da |
| vfsd-m-std | 349848 | C6F97EE8 | vfsd-h-std |

[수신 슬롯](can-buffers.csv) · [표 시작](meta.csv) · [그룹 경계](groups.csv) · [명령·호출 위치](meta-refs.csv) · [읽기 함수](readers.csv) · [파일별 집계](summary.csv) · [콜백](callbacks.csv) · [주요 필드별 처리 분기](handler.csv)

PowerPC VLE 빅엔디언 표의 슬롯별 수신 RAM·길이를 대조했다. 읽기 함수 2,046개의 추출식에 영·전체 1·단일 비트 입력 117,468개와 복합 입력 10,230개를 대입했다. [공통 DBC](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc)의 길이·위치·폭·순서를 비교했다. 처리 분기 0은 확인한 콜백의 함수 포인터가 비어 있음을 뜻한다. 원문 복사 여부는 별도 확인했다.

검산 후 차량별 임시 작업 폴더에서 목록 사본과 분석용 파일 등 52개(20,670,926 B)를 삭제했다. 보관 원본과 공유 도구는 유지했다.
