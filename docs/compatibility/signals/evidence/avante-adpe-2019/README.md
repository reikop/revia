# 현대 아반떼 AD PE 2019 · 표준형 5세대 블루링크

[주소표](../../avante-adpe-2019.md) · [차량 비교](../../index.html) · [2017 AD와 비교](../avante-ad-2017/README.md) · [전체 하위 번호 대조](../avante-ad-2017/hscan-compare.csv) · [수신 RAM](can-buffers.csv) · [읽기 함수](readers.csv) · [차체 17 B](body.csv)

2026-12-29 · [현대자동차 국내 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)의 `ADBS.S5AMC.KR`, `AVANTE_2019_Bluelink`, `ADPE.KOR.SOP.V141.260114.STD_H`를 사용했다. 두 마이컴에서 `0x8BC7`로 복사하는 원문 120개를 확인했다. **회전수·속도·누적 거리·시동 후보의 바이트는 전송용 원문에 포함된다.** 291개 읽기 항목에서 이 네 필드를 따로 추출하는 동작은 찾지 못했다. Android 버전·API 17 서비스, 실제 장착 파일과 내비 수신, 신호 단위·무효값은 미확인이다.

## 원문과 개별 읽기의 차이

아래의 위치는 각 CAN 원문의 첫 바이트를 B0으로 센다. `+`는 왼쪽이 상위다. RAM과 복사표는 STDGEN5 / DAUDIOPLUS 순서다. 마지막 열은 마이컴의 개별 읽기 항목이 같은 슬롯에서 실제로 꺼낸 비트다.

| 후보와 위치 | CAN ID · 길이 | 슬롯 · 하위 번호 | 수신 RAM | 복사표 오프셋 | 내부 번호와 개별 읽기 |
|---|---|---|---|---|---|
| RPM B3+B2 × 0.25 | `0x316` · 8 B | 118 · `0x20` | `0x40011B20 / 0x400119B8` | `0x0DA7B0 / 0x0D8890` | `0x102` B7 |
| 속도 B2[0]+B1 × 0.5 | `0x4F1` · 4 B | 85 · `0x10` | `0x40011AB6 / 0x4001194E` | `0x0DA730 / 0x0D8810` | `0x0E1` B3[7:4] |
| 누적 거리 B2+B1+B0 × 0.1 km | `0x5B0` · 4 B | 42 · `0x11` | `0x40011ABA / 0x40011952` | `0x0DA738 / 0x0D8818` | `0x0AA` B3 |
| 시동 B0[2:0] · 스타터 B5[4] | `0x541` · 8 B | 64 · `0x09` | `0x40011A7E / 0x40011916` | `0x0DA6F8 / 0x0D87D8` | `0x0C9`~`0x0CB` B1[3:2]·B1[7:6]·B7[7:6] |
| 레버 B1[4:1] | `0x52A` · 8 B | 70 · `0x14` | `0x40011ACE / 0x40011966` | `0x0DA750 / 0x0D8830` | `0x0D1` B7[7] |
| 휠 속도 4개 | `0x386` · 8 B | 111 · `0x6E` | `0x40011D64 / 0x40011BFC` | `0x0DAA20 / 0x0D8B00` | `0x0FB` B7[7:6] |

레버 후보는 [공통 DBC의 CLU15](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L1031)와 [코드 정의](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/opendbc/hyundai_kia_generic.dbc#L1664) 기준으로 1 P, 2 R, 4 N, 8 D다. [openpilotkr의 AVANTE_AD 분류](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/values.py#L747)와 [계기판 기어 처리](https://github.com/openpilotkr/openpilot/blob/c768090aad6e86b9b2629d774e113a6cc8809931/selfdrive/car/hyundai/carstate.py#L344-L348)도 참고했다. 이 자료만으로 국내 AD PE 전 사양에 적용할 수 없다. `0x112` 8 B의 B1[3:0]은 변속기 단수 후보이며 같은 ID의 4 B 슬롯은 별도다. `0x366`과 `0x522`는 두 연식의 수신 버퍼 표에서 찾지 못했다.

[2017 Elantra 공개 목록](https://github.com/commaai/openpilot/blob/v0.8.12/selfdrive/car/hyundai/values.py#L78-L80)과 ID·길이가 일치하는 슬롯은 150개 중 57개, 복사표에서는 120개 중 57개다. 연식·시장이 다른 비교 자료다. [비교 CSV](../../avante-adpe-2019.csv)에 26개 ID의 111개 CAN 후보와 마이컴 파일당 9개 경로를 기록했다. 후보 111개 모두 원문 복사를 확인했고 그중 15개는 개별 추출과도 맞는다. 위치와 폭을 합성 입력 6,758개로 검산했다.

## 마이컴 주소와 기록 기준

두 파일을 PowerPC VLE 빅엔디언으로 해석했다. 표는 각 파일 첫 바이트를 0으로 한 16진 오프셋이며 [AD와 같은 방법](../avante-ad-2017/README.md)으로 검산했다. 일반 ID 앞의 별도 521칸에서 74개가 유효했다. 총 181슬롯 중 포인터가 있는 150개에 대해 원문 복사표와 읽기 함수를 대조했다.

| AD PE 표 | STD / DA 시작 | STD / DA 참조 명령 |
|---|---|---|
| 그룹 경계 0, 40, 46, 107 | `0x0E66C4 / 0x0E4730` | — |
| 일반 ID 107개 | `0x0E6F28 / 0x0E4F94` | `0x0C8CA8 / 0x0C6D88` |
| 슬롯 | `0x0E7000 / 0x0E506C` | `0x0C86B8 / 0x0C6798` |
| 최소 길이 | `0x0E74E8 / 0x0E5554` | `0x0C7CC8 / 0x0C5DA8` |
| 수신 포인터 | `0x0E75A0 / 0x0E560C` | `0x0C7D2A / 0x0C5E0A` |
| 내부 읽기 함수 | `0x0E5198 / 0x0E3204` | `0x0C4302 / 0x0C23E2` |
| 원문 복사 | `0x0DA6B0 / 0x0D8790` | `0x0677B0` 공통 |

291개 읽기 항목이 150슬롯 전부를 참조한다. B2~B7을 순차 복사하는 1개를 포함해 파일당 16,790개 입력으로 명령의 연산 결과를 검산했다. 69개 항목은 공통 DBC의 ID·길이·위치·폭이 일치했다. 이 수는 비교표에 선별한 111개 후보와 별도로 집계했다.

`0x8133`의 ACC 변경 코드는 1 꺼짐, 2 켜짐이다. `0x813D` B0은 0 꺼짐, 1 켜짐이다. B15 문 열림 조건에는 `0x15D` B0[2], B14 잠금 해제 관련 조건에는 `0x15E` B0[2]와 내부 상태가 관여한다. `0xC40C` B2 출처는 AD와 같은 `0x168` B2[2]다. B12는 `0x107` B6[1]에서 읽고 B14는 상수 0이다. 물리적 의미는 미확인이다.

## 합성 프레임과 적용 범위

- 호출부 `0x06B68E`에서 `0x06765E`로 이어진다. 조건을 통과할 때 `0x76` 6 B와 `0x5A` 8 B를 넣고 횟수가 8의 배수일 때 120개를 복사한다. `0x0677C4`에 번호, `0x0677CC`에 길이를 쓰고 `0x0677D8`에서 복사한다. `0x0677FA`에서 경계를 확인했다. 초기 조건에 따라 `0x77`이 한 번 더 들어간다.
- `0x067884`에서 264 B 프레임 조립을 시작한다. `0x06790C`에서 레코드를 넣고 `0x067964 / 0x06796A`에서 개수의 하위·상위 바이트를 기록한다. `0x06797A`에서 XOR을 계산하고 `0x06798A`에서 조건부 전송 경로로 이어진다.
- [REVIA 분석 디코더](../../../../../apps/dashboard/src/io/reikop/revia/dashboard/HscanFrameDecoder.java)에 파일별 합성 프레임 11개를 19 B씩 입력했다. 27+27+28+28+26+1건과 27+27+28+28+26건을 합쳐 273건, 고유 번호 120개를 확인했다. AD와 같은 네 종류의 시험 데이터를 복원했고 XOR 오류와 길이 0은 거부됐다.
- 주행 필터를 켜면 21개 번호가 남았다. RPM `0x20`, 속도 `0x10`, 시동 `0x09`는 통과했고 누적 거리 `0x11`은 빠졌다. 실제 차에서 전송 분기가 열리는지, 플로팅 단독 실행에서 첫 수신이 언제인지 확인되지 않았다. 벨로스터 N 해석을 자동 적용하지 않았다.

## 배포 파일

| 자료 | CRC32 | SHA-256 |
|---|---|---|
| `AVANTE_2019_Bluelink.ver` | — | `e03e14ab3c31e4177f00c05e37aa858c06051307d2baf7694c7ab1e1266c6dc1` |
| `STDGEN5/kor/hyundaiF/update/micom/adpe/micom_sw.bin` | `BABE1D4F` | `65823d0876b0cf82b09ac36864d7679ebbf6ce3bc5b4b8aa4efdd14899050540` |
| `DAUDIOPLUS/kor/adpe/update/micom/micom_sw.bin` | `2A4E350C` | `93f07176a09c669356429cde271536b32e9662a9f9a8b15b427b3d61b7166367` |

두 파일 모두 1,048,452 B이고 목록의 CRC32와 일치했다. 별도로 보관 중이던 `hyundaiF`의 `adpe` 파일도 STD와 SHA-256이 같았다. 빌드 번호는 시험 환경 기록에만 사용했다. 작업 파일 정리 내역은 [AD 공통 기록](../avante-ad-2017/README.md)에 남겼다.
