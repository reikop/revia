<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 기아 스포티지 QL · 중동 2017

[차량 비교](README.md) · [전체 근거](evidence/sportage-ql/README.md) · [CSV](sportage-ql-2017-me.csv)

0x8BC7 복사표 미확인 · 개별 읽기 후보 80개 · 원문만 확인한 후보 0개. 국내형과의 대응 및 실제 내비 수신은 미확인이다.

CAN 후보의 주소는 공개 자료의 차량 CAN ID입니다. 마이컴은 파일별 메시지 조립 위치입니다. 데이터 길이에서 헤더 8 B와 끝 1 B를 제외했습니다. MICO는 첫 데이터 조각을 쓰는 명령의 파일 위치입니다. B0이 첫 바이트이며 대괄호는 비트입니다. 여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. 파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.

## 주행

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **가속 페달**<br>% | CAN 후보<br>`0x080` | `B0`<br>8 B | `EMS_DCT11.PV_AV_CAN` | x × 0.3906<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L488 · 공개 SPORTAGE_QL ID·길이 0/1 · 슬롯 13 · RAM 0x40010F5A · 내부 0x05D 첫 읽기 0x0A09E8 |
| **가속 페달**<br>% | CAN 후보<br>`0x329` | `B6`<br>8 B | `EMS12.PV_AV_CAN` | x × 0.3906<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1076 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 42 · RAM 0x40010CF6 · 내부 0x137 첫 읽기 0x0A14C2 |
| **변속기 속도 소수부 코드**<br>코드 | CAN 후보<br>`0x112` | `B7`<br>8 B | `TCU12.VS_TCU_DECIMAL` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1316 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 50 · RAM 0x40010D92 · 내부 0x19C 첫 읽기 0x0A198C · 1/128 배율의 유효 범위 미확인으로 원시 코드 유지 |
| **변속기 현재 기어 코드**<br>코드 | CAN 후보<br>`0x112` | `B1[3:0]`<br>8 B | `TCU12.CUR_GR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1306 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 50 · RAM 0x40010D92 · 내부 0x192 첫 읽기 0x0A1912 |
| **브레이크 압력**<br>bar | CAN 후보<br>`0x220` | `B4[5:0]+B3[7:2]`<br>8 B | `ESP12.CYL_PRES` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1227 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40010D42 · 내부 0x160 첫 읽기 0x09CA7C |
| **속도 단위**<br>단위 | CAN 후보<br>`0x4F1` | `B2[1]`<br>4 B | `CLU11.CF_Clu_SPEED_UNIT` | 0 km/h · 1 mph<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L105 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 33 · RAM 0x40010CD2 · 내부 0x0F7 첫 읽기 0x0A11A2 |
| **스로틀**<br>% | CAN 후보<br>`0x329` | `B5`<br>8 B | `EMS12.TPS` | x × 0.4694836 − 15.0234742<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1075 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 42 · RAM 0x40010CF6 · 내부 0x136 첫 읽기 0x0A14B8 |
| **요레이트**<br>코드 | CAN 후보<br>`0x220` | `B6[4:0]+B5`<br>8 B | `ESP12.YAW_RATE` | x × 0.01 − 40.95<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1230 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40010D42 · 내부 0x163 첫 읽기 0x09CAB8 |
| **조향 센서 상태**<br>코드 | CAN 후보<br>`0x2B0` | `B3`<br>5 B | `SAS11.SAS_Stat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L154 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 44 · RAM 0x40010D70 · 내부 0x148 첫 읽기 0x0A157C |
| **조향 속도**<br>°/s | CAN 후보<br>`0x2B0` | `B2`<br>5 B | `SAS11.SAS_Speed` | x × 4<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L153 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 44 · RAM 0x40010D70 · 내부 0x147 첫 읽기 0x0A1572 |
| **조향각**<br>° | CAN 후보<br>`0x2B0` | `B1+B0`<br>5 B | `SAS11.SAS_Angle` | int16(x) × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L152 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 44 · RAM 0x40010D70 · 내부 0x146 첫 읽기 0x09C9DE |
| **종가속**<br>m/s² | CAN 후보<br>`0x220` | `B2+B1[7:5]`<br>8 B | `ESP12.LONG_ACCEL` | x × 0.01 − 10.23<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1224 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40010D42 · 내부 0x15D 첫 읽기 0x09CA40 |
| **차량 속도**<br>km/h | CAN 후보<br>`0x112` | `B2`<br>8 B | `TCU12.VS_TCU` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1309 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 50 · RAM 0x40010D92 · 내부 0x195 첫 읽기 0x0A193C |
| **차량 속도**<br>km/h 또는 mph | CAN 후보<br>`0x4F1` | `B2[0]+B1`<br>4 B | `CLU11.CF_Clu_Vanz` | x × 0.5<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L104 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 33 · RAM 0x40010CD2 · 내부 0x0F6 첫 읽기 0x09C82E |
| **차량 속도**<br>km/h | CAN 후보<br>`0x316` | `B6`<br>8 B | `EMS11.VS` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1253 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 43 · RAM 0x40010CEE · 내부 0x144 첫 읽기 0x0A155A |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 중동<br>`0x8131` | `B0+B1`<br>2 B | `채널 3 · 변경 시` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x054256`<br>변경·주기 메시지의 2바이트 값. 물리 단위 미확인 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 중동<br>`0x813D` | `B6+B7`<br>25 B | `채널 3 · 주기 상태` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x0557AA`<br>변경·주기 메시지의 2바이트 값. 물리 단위 미확인 |
| **횡가속**<br>m/s² | CAN 후보<br>`0x220` | `B1[2:0]+B0`<br>8 B | `ESP12.LAT_ACCEL` | x × 0.01 − 10.23<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1221 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40010D42 · 내부 0x15A 첫 읽기 0x09CA0E |

## 전원

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ACC**<br>상태 | 마이컴 중동<br>`0x8133` | `B0`<br>1 B | `ACC 상태 변경` | 1 꺼짐 · 2 켜짐<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x052DAE`<br>ACC 모드 변경 인수. 엔진 가동과 별도 |
| **ACC**<br>상태 | 마이컴 중동<br>`0x813D` | `B0`<br>25 B | `ACC 주기 상태` | 0 꺼짐 · 1 켜짐<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x055790`<br>상태 워드 최상위 비트. IGN1·IGN2와 별도 |
| **배터리 SOC**<br>% | CAN 후보<br>`0x549` | `B2`<br>8 B | `BAT11.BAT_SOC` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L823 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 24 · RAM 0x40010CCA · 내부 0x09C 첫 읽기 0x0A0D02 |
| **배터리 SOH**<br>% | CAN 후보<br>`0x549` | `B6[6:0]`<br>8 B | `BAT11.BAT_SOH` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L827 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 24 · RAM 0x40010CCA · 내부 0x0A0 첫 읽기 0x0A0D22 |
| **배터리 경고등**<br>코드 | CAN 후보<br>`0x492` | `B5[2]`<br>8 B | `EMS19.BAT_LAMP_STAT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L244 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 34 · RAM 0x40010D16 · 내부 0x101 첫 읽기 0x0A1216 |
| **배터리 센서 무효 표시**<br>코드 | CAN 후보<br>`0x549` | `B6[7]`<br>8 B | `BAT11.BAT_SNSR_Invalid` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L828 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 24 · RAM 0x40010CCA · 내부 0x0A1 첫 읽기 0x0A0D30 |
| **배터리 센서 오류**<br>코드 | CAN 후보<br>`0x549` | `B7[7]`<br>8 B | `BAT11.BAT_SNSR_Error` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L830 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 24 · RAM 0x40010CCA · 내부 0x0A3 첫 읽기 0x0A0D4C |
| **배터리 센서 온도**<br>온도 코드 | CAN 후보<br>`0x549` | `B5[6:0]+B4[7:6]`<br>8 B | `BAT11.BAT_SNSR_Temp` | int9(x) × 0.5 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L825 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 24 · RAM 0x40010CCA · 내부 0x09E 첫 읽기 0x09C71E |
| **배터리 전류**<br>A | CAN 후보<br>`0x549` | `B1+B0`<br>8 B | `BAT11.BAT_SNSR_I` | x × 0.01 − 327<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L822 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 24 · RAM 0x40010CCA · 내부 0x09B 첫 읽기 0x09C6B2 |
| **배터리 전압**<br>V | CAN 후보<br>`0x549` | `B4[5:0]+B3`<br>8 B | `BAT11.BAT_SNSR_V` | x × 0.001 + 6<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L824 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 24 · RAM 0x40010CCA · 내부 0x09D 첫 읽기 0x09C6E6 |
| **스타터 릴레이**<br>코드 | CAN 후보<br>`0x541` | `B5[4]`<br>8 B | `CGW1.CF_Gway_StarterRlyState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L941 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0D2 첫 읽기 0x0A0FBA |
| **시동 스위치**<br>코드 | CAN 후보<br>`0x541` | `B0[2:0]`<br>8 B | `CGW1.CF_Gway_IGNSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L913 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0B6 첫 읽기 0x0A0E32 |
| **엔진 제어기 시동 키**<br>코드 | CAN 후보<br>`0x316` | `B0[0]`<br>8 B | `EMS11.SWI_IGK` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1242 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 43 · RAM 0x40010CEE · 내부 0x139 첫 읽기 0x0A14D6 |

## 센서

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **빗물 센서 상태**<br>코드 | CAN 후보<br>`0x541` | `B3[6:4]`<br>8 B | `CGW1.CF_Gway_RainSnsState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L929 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0C6 첫 읽기 0x0A0F12 |

## 엔진

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ISG 보조 상태**<br>코드 | CAN 후보<br>`0x18F` | `B7[7:6]`<br>8 B | `EMS_H12.CF_Ems_IsgStat2` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L302 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 48 · RAM 0x40010D2A · 내부 0x17E 첫 읽기 0x0A180A · DBC 배율과 범위 불일치로 원시 코드 유지 |
| **ISG 상태**<br>코드 | CAN 후보<br>`0x18F` | `B4[5:3]`<br>8 B | `EMS_H12.CF_Ems_IsgStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L287 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 48 · RAM 0x40010D2A · 내부 0x16F 첫 읽기 0x0A173C |
| **OBD 카운터 코드**<br>코드 | CAN 후보<br>`0x547` | `B7+B6`<br>8 B | `EMS15.CTR_CDN_OBD` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L844 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 25 · RAM 0x40010D06 · 내부 0x0AE 첫 읽기 0x09C78A |
| **기준 토크 비율**<br>비율 | CAN 후보<br>`0x316` | `B7`<br>8 B | `EMS11.RATIO_TQI_BAS_MAX_STND` | x × 0.0078<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1254 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 43 · RAM 0x40010CEE · 내부 0x145 첫 읽기 0x0A1564 |
| **목표 공회전 회전수**<br>rpm | CAN 후보<br>`0x18F` | `B5`<br>8 B | `EMS_H12.R_NEngIdlTgC` | x × 10<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L290 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 48 · RAM 0x40010D2A · 내부 0x172 첫 읽기 0x0A1766 |
| **엔진 TQI**<br>% | CAN 후보<br>`0x080` | `B6`<br>8 B | `EMS_DCT11.TQI` | x × 0.390625<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L495 · 공개 SPORTAGE_QL ID·길이 0/1 · 슬롯 13 · RAM 0x40010F5A · 내부 0x063 첫 읽기 0x0A0A30 |
| **엔진 배기량**<br>L | CAN 후보<br>`0x329` | `B7`<br>8 B | `EMS12.ENG_VOL` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1077 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 42 · RAM 0x40010CF6 · 내부 0x138 첫 읽기 0x0A14CC |
| **엔진 상태 코드**<br>코드 | CAN 후보<br>`0x260` | `B3[6:4]`<br>8 B | `EMS16.ENG_STAT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L621 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 45 · RAM 0x40010D0E · 내부 0x152 첫 읽기 0x0A15F8 |
| **엔진 온도**<br>온도 코드 | CAN 후보<br>`0x329` | `B1`<br>8 B | `EMS12.TEMP_ENG` | x × 0.75 − 48<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1064 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 42 · RAM 0x40010CF6 · 내부 0x12B 첫 읽기 0x0A1426 |
| **엔진 정상 가동 신호**<br>코드 | CAN 후보<br>`0x18F` | `B7[5]`<br>8 B | `EMS_H12.CF_Ems_EngRunNorm` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L301 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 48 · RAM 0x40010D2A · 내부 0x17D 첫 읽기 0x0A17FC |
| **엔진 제어기 AclAct 코드**<br>코드 | CAN 후보<br>`0x260` | `B7[7:6]`<br>8 B | `EMS16.CF_Ems_AclAct` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L628 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 45 · RAM 0x40010D0E · 내부 0x159 첫 읽기 0x0A164E |
| **엔진 회전수**<br>rpm | CAN 후보<br>`0x316` | `B3+B2`<br>8 B | `EMS11.N` | x × 0.25<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1250 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 43 · RAM 0x40010CEE · 내부 0x141 첫 읽기 0x09C9AA |
| **엔진 회전수 플래그**<br>코드 | CAN 후보<br>`0x316` | `B0[1]`<br>8 B | `EMS11.F_N_ENG` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1243 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 43 · RAM 0x40010CEE · 내부 0x13A 첫 읽기 0x0A14E4 |
| **오일 온도**<br>온도 코드 | CAN 후보<br>`0x492` | `B4`<br>8 B | `EMS19.CR_Ems_EngOilTemp` | x × 0.75 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L242 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 34 · RAM 0x40010D16 · 내부 0x0FF 첫 읽기 0x0A11FE |

## 트립

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **계기판 연료 표시**<br>코드 | CAN 후보<br>`0x50C` | `B2[6:2]`<br>8 B | `CLU13.CF_Clu_FuelDispLvl` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1362 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 29 · RAM 0x40010F6A · 내부 0x0E7 첫 읽기 0x0A10D6 |
| **누적 거리**<br>km | CAN 후보<br>`0x5B0` | `B2+B1+B0`<br>4 B | `CLU12.CF_Clu_Odometer` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L149 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 20 · RAM 0x40010CD6 · 내부 0x086 첫 읽기 0x09C60C |
| **연료 부족 경고**<br>코드 | CAN 후보<br>`0x50C` | `B0[1:0]`<br>8 B | `CLU13.CF_Clu_LowfuelWarn` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1356 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 29 · RAM 0x40010F6A · 내부 0x0E3 첫 읽기 0x0A10A8 |
| **연료 소비 코드**<br>µL | CAN 후보<br>`0x200` | `B1+B0`<br>6 B | `EMS20.FCO` | x × 0.128<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1427 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 47 · RAM 0x40010D1E · 내부 0x167 첫 읽기 0x09CAF0 |
| **주행 가능 거리**<br>코드 | CAN 후보<br>`0x50C` | `B4[1:0]+B3`<br>8 B | `CLU13.CF_Clu_DTE` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1364 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 29 · RAM 0x40010F6A · 내부 0x0E8 첫 읽기 0x09C7F6 |

## 차체

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 경고등**<br>코드 | CAN 후보<br>`0x507` | `B0[0]`<br>4 B | `TCS15.ABS_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1381 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 30 · RAM 0x40010D86 · 내부 0x0EB 첫 읽기 0x0A1104 |
| **ACU SAB 상태**<br>코드 | CAN 후보<br>`0x5A0` | `B4[5:4]`<br>8 B | `ACU11.CF_Acu_ExtOfSab` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L173 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 21 · RAM 0x40010F62 · 내부 0x08A 첫 읽기 0x0A0C3C |
| **ACU SWL 표시**<br>코드 | CAN 후보<br>`0x5A0` | `B4[1:0]`<br>8 B | `ACU11.CF_SWL_Ind` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L171 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 21 · RAM 0x40010F62 · 내부 0x088 첫 읽기 0x0A0C20 |
| **ACU 고장 상태**<br>코드 | CAN 후보<br>`0x5A0` | `B4[3:2]`<br>8 B | `ACU11.CF_Acu_FltStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L172 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 21 · RAM 0x40010F62 · 내부 0x089 첫 읽기 0x0A0C2E |
| **ACU 고장 수**<br>코드 | CAN 후보<br>`0x5A0` | `B7`<br>8 B | `ACU11.CF_Acu_NumOfFlt` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L175 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 21 · RAM 0x40010F62 · 내부 0x08C 첫 읽기 0x0A0C4E |
| **ACU 진단 코드**<br>코드 | CAN 후보<br>`0x5A0` | `B6+B5`<br>8 B | `ACU11.CF_Acu_Dtc` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L174 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 21 · RAM 0x40010F62 · 내부 0x08B 첫 읽기 0x09C64A |
| **AEB 장착 코드**<br>코드 | CAN 후보<br>`0x394` | `B7[7]`<br>8 B | `TCS13.AEB_EQUIP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L214 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 37 · RAM 0x40010D7E · 내부 0x10D 첫 읽기 0x0A12BA |
| **동승석 문**<br>코드 | CAN 후보<br>`0x541` | `B4[3]`<br>8 B | `CGW1.CF_Gway_AstDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L933 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0CA 첫 읽기 0x0A0F4A |
| **동승석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[7:6]`<br>8 B | `CGW1.CF_Gway_AstSeatBeltSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L920 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0BD 첫 읽기 0x0A0E94 |
| **비상등 스위치**<br>코드 | CAN 후보<br>`0x541` | `B4[2:1]`<br>8 B | `CGW1.CF_Gway_HazardSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L932 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0C9 첫 읽기 0x0A0F3C |
| **상향등**<br>코드 | CAN 후보<br>`0x541` | `B4[0]`<br>8 B | `CGW1.CF_Gway_HeadLampHigh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L931 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0C8 첫 읽기 0x0A0F2E |
| **우측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B7[7:6]`<br>8 B | `CGW1.CF_Gway_TurnSigRh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L955 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0DD 첫 읽기 0x0A1054 |
| **운전석 문**<br>코드 | CAN 후보<br>`0x541` | `B1[1:0]`<br>8 B | `CGW1.CF_Gway_DrvDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L917 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0BA 첫 읽기 0x0A0E6A |
| **운전석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[3:2]`<br>8 B | `CGW1.CF_Gway_DrvSeatBeltSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L918 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0BB 첫 읽기 0x0A0E78 |
| **자동 와이퍼 스위치**<br>코드 | CAN 후보<br>`0x541` | `B3[3]`<br>8 B | `CGW1.CF_Gway_WiperAutoSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L928 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0C5 첫 읽기 0x0A0F04 |
| **조명 펄스 보정값**<br>코드 | 마이컴 중동<br>`0x813D` | `B3+B4`<br>25 B | `채널 4 · PULSE DUTY` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x0557A2`<br>두 바이트의 주기 상태값. 물리 단위 미확인 |
| **좌측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B2[4:3]`<br>8 B | `CGW1.CF_Gway_TurnSigLh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L923 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0C0 첫 읽기 0x0A0EBE |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x394` | `B6[5]`<br>8 B | `TCS13.PBRAKE_ACT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L206 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 37 · RAM 0x40010D7E · 내부 0x10C 첫 읽기 0x0A12AC |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x541` | `B7[5:4]`<br>8 B | `CGW1.CF_Gway_ParkBrakeSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L954 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0DC 첫 읽기 0x0A1046 |
| **차체 메시지 B2**<br>0 또는 1 | 마이컴 중동<br>`0xC40C` | `B2`<br>17 B | `차체 상태 원시 비트` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x04756C`<br>0x168 B2[2] 복사. 물리적 의미 미확인 |
| **차체 상태 B14**<br>0 또는 1 | 마이컴 중동<br>`0x813D` | `B14`<br>25 B | `주기 상태 워드 +8의 최상위 비트` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x0557DE`<br>내부 상태 워드 비트 31. 물리적 의미 미확인 |
| **차체 상태 B15**<br>0 또는 1 | 마이컴 중동<br>`0x813D` | `B15`<br>25 B | `주기 상태 워드 0의 비트 11` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x0557E2`<br>내부 상태 워드 비트 11. 물리적 의미 미확인 |
| **트렁크 스위치**<br>코드 | CAN 후보<br>`0x541` | `B1[5:4]`<br>8 B | `CGW1.CF_Gway_TrunkTgSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L919 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0BC 첫 읽기 0x0A0E86 |
| **하향등**<br>코드 | CAN 후보<br>`0x541` | `B3[7]`<br>8 B | `CGW1.CF_Gway_HeadLampLow` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L930 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0C7 첫 읽기 0x0A0F20 |
| **후드 스위치**<br>코드 | CAN 후보<br>`0x541` | `B2[2:1]`<br>8 B | `CGW1.CF_Gway_HoodSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L922 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 27 · RAM 0x40010E0E · 내부 0x0BF 첫 읽기 0x0A0EB0 |

## 바퀴

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **TPMS 경고 코드**<br>코드 | CAN 후보<br>`0x593` | `B0[1:0]`<br>6 B | `TPMS11.TPMS_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L217 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 22 · RAM 0x40010DA6 · 내부 0x08D 첫 읽기 0x0A0C58 |
| **뒤 오른쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[7]`<br>6 B | `TPMS11.POS_RR_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L222 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 22 · RAM 0x40010DA6 · 내부 0x092 첫 읽기 0x0A0C9E |
| **뒤 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B7[5:0]+B6`<br>8 B | `WHL_SPD11.WHL_SPD_RR` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L358 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 38 · RAM 0x40010DAC · 내부 0x111 첫 읽기 0x09C974 |
| **뒤 왼쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[6]`<br>6 B | `TPMS11.POS_RL_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L221 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 22 · RAM 0x40010DA6 · 내부 0x091 첫 읽기 0x0A0C90 |
| **뒤 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B5[5:0]+B4`<br>8 B | `WHL_SPD11.WHL_SPD_RL` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L357 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 38 · RAM 0x40010DAC · 내부 0x110 첫 읽기 0x09C93E |
| **앞 오른쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[5]`<br>6 B | `TPMS11.POS_FR_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L220 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 22 · RAM 0x40010DA6 · 내부 0x090 첫 읽기 0x0A0C82 |
| **앞 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B3[5:0]+B2`<br>8 B | `WHL_SPD11.WHL_SPD_FR` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L356 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 38 · RAM 0x40010DAC · 내부 0x10F 첫 읽기 0x09C908 |
| **앞 왼쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[4]`<br>6 B | `TPMS11.POS_FL_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L219 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 22 · RAM 0x40010DA6 · 내부 0x08F 첫 읽기 0x0A0C74 |
| **앞 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B1[5:0]+B0`<br>8 B | `WHL_SPD11.WHL_SPD_FL` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L355 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 38 · RAM 0x40010DAC · 내부 0x10E 첫 읽기 0x09C8D2 |

## 공조

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 표시 단위**<br>코드 | CAN 후보<br>`0x043` | `B0[1:0]`<br>8 B | `DATC13.CF_Datc_TempDispUnit` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L878 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 53 · RAM 0x40010CE2 · 내부 0x1AB 첫 읽기 0x0A1A40 |
| **앞유리 성에 제거**<br>코드 | CAN 후보<br>`0x043` | `B1[7:6]`<br>8 B | `DATC13.CF_Datc_FrDefLed` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L884 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 53 · RAM 0x40010CE2 · 내부 0x1AC 첫 읽기 0x0A1A4E |
| **주 송풍**<br>코드 | CAN 후보<br>`0x043` | `B7[7:4]`<br>8 B | `DATC13.CF_Datc_FrontBlwDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L901 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 53 · RAM 0x40010CE2 · 내부 0x1AD 첫 읽기 0x0A1A5C |
