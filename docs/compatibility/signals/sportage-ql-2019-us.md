<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 기아 스포티지 QL · 미국 2019~2020

[차량 비교](README.md) · [전체 근거](evidence/sportage-ql/README.md) · [CSV](sportage-ql-2019-us.csv)

0x8BC7 원문 120개 · 개별 읽기 후보 20개 · 원문만 확인한 후보 99개. 국내형과의 대응 및 실제 내비 수신은 미확인이다.

CAN 후보의 주소는 공개 자료의 차량 CAN ID입니다. 마이컴은 파일별 메시지 조립 위치입니다. 데이터 길이에서 헤더 8 B와 끝 1 B를 제외했습니다. MICO는 첫 데이터 조각을 쓰는 명령의 파일 위치입니다. B0이 첫 바이트이며 대괄호는 비트입니다. 여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. 파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.

기록 당시의 미연동 항목 중 일부는 개발 빌드에서 직접 시험할 수 있습니다. [C7 사양별 시험 범위](TRIAL.md)를 확인하세요.

## 주행

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 작동**<br>코드 | CAN 후보<br>`0x153` | `B1[2]`<br>8 B | `TCS11.ABS_ACT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L770 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 136 · RAM 0x40011FD4 · 0x8BC7 하위 0x5A 표 0x0BC208 · 원문 복사 · 개별 추출 미확인 |
| **HSCAN 레코드 수**<br>개 | 마이컴 미국<br>`0x8BC7` | `B2+B1`<br>255 B | `C7 레코드 수` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x047964`<br>B0은 0xC7. B3부터 번호·길이·원문이 반복된다. 번호별 대응은 수신표 참조 |
| **가속 페달**<br>% | CAN 후보<br>`0x329` | `B6`<br>8 B | `EMS12.PV_AV_CAN` | x × 0.3906<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1076 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 117 · RAM 0x40012084 · 0x8BC7 하위 0x73 표 0x0BC2D0 · 원문 복사 · 개별 추출 미확인 |
| **계기판 속도 소수부**<br>코드 | CAN 후보<br>`0x4F1` | `B0[7:6]`<br>4 B | `CLU11.CF_Clu_VanzDecimal` | x × 0.125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L103 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 85 · RAM 0x40011DAE · 0x8BC7 하위 0x10 표 0x0BBFB8 · 원문 복사 · 개별 추출 미확인 |
| **변속 레버**<br>위치 | CAN 후보<br>`0x52A` | `B1[4:1]`<br>8 B | `CLU15.CF_Clu_Gear` | 1 P · 2 R · 4 N · 8 D<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1031 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 70 · RAM 0x40011DC6 · 0x8BC7 하위 0x14 표 0x0BBFD8 · 원문 복사 · 개별 추출 미확인 · 차량별 기어 코드 대응 미확인 |
| **변속기 속도 소수부 코드**<br>코드 | CAN 후보<br>`0x112` | `B7`<br>8 B | `TCU12.VS_TCU_DECIMAL` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1316 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 140 · RAM 0x40011FF4 · 0x8BC7 하위 0x5F 표 0x0BC230 · 내부 0x145 첫 읽기 0x0A64DA · 1/128 배율의 유효 범위 미확인으로 원시 코드 유지 |
| **변속기 현재 기어 코드**<br>코드 | CAN 후보<br>`0x112` | `B1[3:0]`<br>8 B | `TCU12.CUR_GR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1306 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 140 · RAM 0x40011FF4 · 0x8BC7 하위 0x5F 표 0x0BC230 · 원문 복사 · 개별 추출 미확인 |
| **브레이크 압력**<br>bar | CAN 후보<br>`0x220` | `B4[5:0]+B3[7:2]`<br>8 B | `ESP12.CYL_PRES` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1227 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 130 · RAM 0x40011E96 · 0x8BC7 하위 0x30 표 0x0BC0B8 · 원문 복사 · 개별 추출 미확인 |
| **속도 단위**<br>단위 | CAN 후보<br>`0x4F1` | `B2[1]`<br>4 B | `CLU11.CF_Clu_SPEED_UNIT` | 0 km/h · 1 mph<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L105 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 85 · RAM 0x40011DAE · 0x8BC7 하위 0x10 표 0x0BBFB8 · 원문 복사 · 개별 추출 미확인 |
| **스로틀**<br>% | CAN 후보<br>`0x329` | `B5`<br>8 B | `EMS12.TPS` | x × 0.4694836 − 15.0234742<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1075 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 117 · RAM 0x40012084 · 0x8BC7 하위 0x73 표 0x0BC2D0 · 원문 복사 · 개별 추출 미확인 |
| **액티브 ECO**<br>코드 | CAN 후보<br>`0x50C` | `B4[7]`<br>8 B | `CLU13.CF_Clu_ActiveEcoSW` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1367 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 77 · RAM 0x40011DB6 · 0x8BC7 하위 0x12 표 0x0BBFC8 · 원문 복사 · 개별 추출 미확인 |
| **요레이트**<br>°/s | CAN 후보<br>`0x130` | `B1+B0`<br>8 B | `YRS11.CR_Yrs_Yr` | x × 0.005 − 163.84<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1598 · 공개 SPORTAGE_QL ID·길이 0/1 · 슬롯 138 · RAM 0x40012038 · 0x8BC7 하위 0x69 표 0x0BC280 · 원문 복사 · 개별 추출 미확인 |
| **요레이트**<br>코드 | CAN 후보<br>`0x220` | `B6[4:0]+B5`<br>8 B | `ESP12.YAW_RATE` | x × 0.01 − 40.95<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1230 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 130 · RAM 0x40011E96 · 0x8BC7 하위 0x30 표 0x0BC0B8 · 원문 복사 · 개별 추출 미확인 |
| **운전자 제동**<br>코드 | CAN 후보<br>`0x394` | `B6[7]`<br>8 B | `TCS13.DriverBraking` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L208 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 104 · RAM 0x40011FE0 · 0x8BC7 하위 0x5C 표 0x0BC218 · 원문 복사 · 개별 추출 미확인 |
| **정차 상태**<br>코드 | CAN 후보<br>`0x394` | `B5[7]`<br>8 B | `TCS13.StandStill` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L203 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 104 · RAM 0x40011FE0 · 0x8BC7 하위 0x5C 표 0x0BC218 · 원문 복사 · 개별 추출 미확인 |
| **조향 센서 상태**<br>코드 | CAN 후보<br>`0x2B0` | `B3`<br>5 B | `SAS11.SAS_Stat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L154 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 119 · RAM 0x40011F9E · 0x8BC7 하위 0x53 표 0x0BC1D0 · 원문 복사 · 개별 추출 미확인 |
| **조향 속도**<br>°/s | CAN 후보<br>`0x2B0` | `B2`<br>5 B | `SAS11.SAS_Speed` | x × 4<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L153 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 119 · RAM 0x40011F9E · 0x8BC7 하위 0x53 표 0x0BC1D0 · 원문 복사 · 개별 추출 미확인 |
| **조향각**<br>° | CAN 후보<br>`0x2B0` | `B1+B0`<br>5 B | `SAS11.SAS_Angle` | int16(x) × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L152 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 119 · RAM 0x40011F9E · 0x8BC7 하위 0x53 표 0x0BC1D0 · 원문 복사 · 개별 추출 미확인 |
| **종가속**<br>g | CAN 후보<br>`0x140` | `B1+B0`<br>8 B | `YRS12.CR_Yrs_LongAc` | x × 0.000127465 − 4.17677312<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1614 · 공개 SPORTAGE_QL ID·길이 0/1 · 슬롯 137 · RAM 0x40012040 · 0x8BC7 하위 0x6A 표 0x0BC288 · 원문 복사 · 개별 추출 미확인 |
| **종가속**<br>m/s² | CAN 후보<br>`0x220` | `B2+B1[7:5]`<br>8 B | `ESP12.LONG_ACCEL` | x × 0.01 − 10.23<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1224 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 130 · RAM 0x40011E96 · 0x8BC7 하위 0x30 표 0x0BC0B8 · 원문 복사 · 개별 추출 미확인 |
| **주행 모드 스위치**<br>코드 | CAN 후보<br>`0x50C` | `B2[1:0]`<br>8 B | `CLU13.CF_Clu_DrivingModeSwi` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1361 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 77 · RAM 0x40011DB6 · 0x8BC7 하위 0x12 표 0x0BBFC8 · 원문 복사 · 개별 추출 미확인 |
| **차량 속도**<br>km/h | CAN 후보<br>`0x112` | `B2`<br>8 B | `TCU12.VS_TCU` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1309 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 140 · RAM 0x40011FF4 · 0x8BC7 하위 0x5F 표 0x0BC230 · 원문 복사 · 개별 추출 미확인 |
| **차량 속도**<br>km/h 또는 mph | CAN 후보<br>`0x4F1` | `B2[0]+B1`<br>4 B | `CLU11.CF_Clu_Vanz` | x × 0.5<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L104 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 85 · RAM 0x40011DAE · 0x8BC7 하위 0x10 표 0x0BBFB8 · 원문 복사 · 개별 추출 미확인 |
| **차량 속도**<br>km/h | CAN 후보<br>`0x316` | `B6`<br>8 B | `EMS11.VS` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1253 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 118 · RAM 0x40011E18 · 0x8BC7 하위 0x20 표 0x0BC038 · 원문 복사 · 개별 추출 미확인 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 미국<br>`0x8131` | `B0+B1`<br>2 B | `채널 3 · 변경 시` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x055EEE`<br>변경·주기 메시지의 2바이트 값. 물리 단위 미확인 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 미국<br>`0x813D` | `B6+B7`<br>25 B | `채널 3 · 주기 상태` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x05742E`<br>변경·주기 메시지의 2바이트 값. 물리 단위 미확인 |
| **횡가속**<br>m/s² | CAN 후보<br>`0x220` | `B1[2:0]+B0`<br>8 B | `ESP12.LAT_ACCEL` | x × 0.01 − 10.23<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1221 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 130 · RAM 0x40011E96 · 0x8BC7 하위 0x30 표 0x0BC0B8 · 원문 복사 · 개별 추출 미확인 |

## 전원

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ACC**<br>상태 | 마이컴 미국<br>`0x8133` | `B0`<br>1 B | `ACC 상태 변경` | 1 꺼짐 · 2 켜짐<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x0549E2`<br>ACC 모드 변경 인수. 엔진 가동과 별도 |
| **ACC**<br>상태 | 마이컴 미국<br>`0x813D` | `B0`<br>25 B | `ACC 주기 상태` | 0 꺼짐 · 1 켜짐<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x057414`<br>상태 워드 최상위 비트. IGN1·IGN2와 별도 |
| **배터리 SOC**<br>% | CAN 후보<br>`0x549` | `B2`<br>8 B | `BAT11.BAT_SOC` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L823 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 60 · RAM 0x40011D6C · 0x8BC7 하위 0x07 표 0x0BBF70 · 원문 복사 · 개별 추출 미확인 |
| **배터리 SOH**<br>% | CAN 후보<br>`0x549` | `B6[6:0]`<br>8 B | `BAT11.BAT_SOH` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L827 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 60 · RAM 0x40011D6C · 0x8BC7 하위 0x07 표 0x0BBF70 · 원문 복사 · 개별 추출 미확인 |
| **배터리 경고등**<br>코드 | CAN 후보<br>`0x492` | `B5[2]`<br>8 B | `EMS19.BAT_LAMP_STAT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L244 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 94 · RAM 0x40011E48 · 0x8BC7 하위 0x26 표 0x0BC068 · 원문 복사 · 개별 추출 미확인 |
| **배터리 센서 무효 표시**<br>코드 | CAN 후보<br>`0x549` | `B6[7]`<br>8 B | `BAT11.BAT_SNSR_Invalid` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L828 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 60 · RAM 0x40011D6C · 0x8BC7 하위 0x07 표 0x0BBF70 · 원문 복사 · 개별 추출 미확인 |
| **배터리 센서 오류**<br>코드 | CAN 후보<br>`0x549` | `B7[7]`<br>8 B | `BAT11.BAT_SNSR_Error` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L830 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 60 · RAM 0x40011D6C · 0x8BC7 하위 0x07 표 0x0BBF70 · 내부 0x0F2 첫 읽기 0x0A609A |
| **배터리 센서 온도**<br>온도 코드 | CAN 후보<br>`0x549` | `B5[6:0]+B4[7:6]`<br>8 B | `BAT11.BAT_SNSR_Temp` | int9(x) × 0.5 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L825 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 60 · RAM 0x40011D6C · 0x8BC7 하위 0x07 표 0x0BBF70 · 원문 복사 · 개별 추출 미확인 |
| **배터리 전류**<br>A | CAN 후보<br>`0x549` | `B1+B0`<br>8 B | `BAT11.BAT_SNSR_I` | x × 0.01 − 327<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L822 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 60 · RAM 0x40011D6C · 0x8BC7 하위 0x07 표 0x0BBF70 · 원문 복사 · 개별 추출 미확인 |
| **배터리 전압**<br>V | CAN 후보<br>`0x549` | `B4[5:0]+B3`<br>8 B | `BAT11.BAT_SNSR_V` | x × 0.001 + 6<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L824 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 60 · RAM 0x40011D6C · 0x8BC7 하위 0x07 표 0x0BBF70 · 원문 복사 · 개별 추출 미확인 |
| **스타터 릴레이**<br>코드 | CAN 후보<br>`0x541` | `B5[4]`<br>8 B | `CGW1.CF_Gway_StarterRlyState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L941 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **시동 IGN1**<br>코드 | CAN 후보<br>`0x541` | `B7[2]`<br>8 B | `CGW1.CF_Gway_Ign1` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L952 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **시동 IGN2**<br>코드 | CAN 후보<br>`0x541` | `B7[3]`<br>8 B | `CGW1.CF_Gway_Ign2` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L953 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **시동 스위치**<br>코드 | CAN 후보<br>`0x541` | `B0[2:0]`<br>8 B | `CGW1.CF_Gway_IGNSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L913 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **엔진 제어기 시동 키**<br>코드 | CAN 후보<br>`0x316` | `B0[0]`<br>8 B | `EMS11.SWI_IGK` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1242 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 118 · RAM 0x40011E18 · 0x8BC7 하위 0x20 표 0x0BC038 · 원문 복사 · 개별 추출 미확인 |

## 센서

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 실내 온도**<br>온도 코드 | CAN 후보<br>`0x044` | `B5`<br>8 B | `DATC11.CF_Datc_IncarTemp` | x × 0.5 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L875 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 145 · RAM 0x40011DE8 · 0x8BC7 하위 0x19 표 0x0BC000 · 원문 복사 · 개별 추출 미확인 |
| **빗물 센서 상태**<br>코드 | CAN 후보<br>`0x541` | `B3[6:4]`<br>8 B | `CGW1.CF_Gway_RainSnsState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L929 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **외기 온도**<br>°C | CAN 후보<br>`0x044` | `B3`<br>8 B | `DATC11.CR_Datc_OutTempC` | x × 0.5 − 41<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L873 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 145 · RAM 0x40011DE8 · 0x8BC7 하위 0x19 표 0x0BC000 · 원문 복사 · 개별 추출 미확인 |

## 엔진

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **DCT 계기판 회전수**<br>코드 | CAN 후보<br>`0x162` | `B2[6:0]+B1[7:2]`<br>3 B | `TCU_DCT13.Cluster_Engine_RPM` | x × 0.9766<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L605 · 공개 SPORTAGE_QL ID·길이 0/1 · 슬롯 135 · RAM 0x4001200A · 0x8BC7 하위 0x62 표 0x0BC248 · 원문 복사 · 개별 추출 미확인 |
| **DCT 계기판 회전수 플래그**<br>코드 | CAN 후보<br>`0x162` | `B2[7]`<br>3 B | `TCU_DCT13.Cluster_Engine_RPM_Flag` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L606 · 공개 SPORTAGE_QL ID·길이 0/1 · 슬롯 135 · RAM 0x4001200A · 0x8BC7 하위 0x62 표 0x0BC248 · 내부 0x140 첫 읽기 0x0A64A0 |
| **ISG 보조 상태**<br>코드 | CAN 후보<br>`0x18F` | `B7[7:6]`<br>8 B | `EMS_H12.CF_Ems_IsgStat2` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L302 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 132 · RAM 0x40011E70 · 0x8BC7 하위 0x2B 표 0x0BC090 · 내부 0x13D 첫 읽기 0x0A647A · DBC 배율과 범위 불일치로 원시 코드 유지 |
| **ISG 상태**<br>코드 | CAN 후보<br>`0x18F` | `B4[5:3]`<br>8 B | `EMS_H12.CF_Ems_IsgStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L287 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 132 · RAM 0x40011E70 · 0x8BC7 하위 0x2B 표 0x0BC090 · 원문 복사 · 개별 추출 미확인 |
| **OBD 카운터 코드**<br>코드 | CAN 후보<br>`0x547` | `B7+B6`<br>8 B | `EMS15.CTR_CDN_OBD` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L844 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 61 · RAM 0x40011E30 · 0x8BC7 하위 0x23 표 0x0BC050 · 내부 0x0F3 첫 읽기 0x09FFA2 |
| **기준 토크 비율**<br>비율 | CAN 후보<br>`0x316` | `B7`<br>8 B | `EMS11.RATIO_TQI_BAS_MAX_STND` | x × 0.0078<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1254 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 118 · RAM 0x40011E18 · 0x8BC7 하위 0x20 표 0x0BC038 · 내부 0x12F 첫 읽기 0x0A63CC |
| **목표 공회전 회전수**<br>rpm | CAN 후보<br>`0x18F` | `B5`<br>8 B | `EMS_H12.R_NEngIdlTgC` | x × 10<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L290 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 132 · RAM 0x40011E70 · 0x8BC7 하위 0x2B 표 0x0BC090 · 원문 복사 · 개별 추출 미확인 |
| **엔진 배기량**<br>L | CAN 후보<br>`0x329` | `B7`<br>8 B | `EMS12.ENG_VOL` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1077 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 117 · RAM 0x40012084 · 0x8BC7 하위 0x73 표 0x0BC2D0 · 내부 0x12E 첫 읽기 0x0A63C2 |
| **엔진 상태 코드**<br>코드 | CAN 후보<br>`0x260` | `B3[6:4]`<br>8 B | `EMS16.ENG_STAT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L621 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 122 · RAM 0x40011E38 · 0x8BC7 하위 0x24 표 0x0BC058 · 원문 복사 · 개별 추출 미확인 |
| **엔진 온도**<br>온도 코드 | CAN 후보<br>`0x329` | `B1`<br>8 B | `EMS12.TEMP_ENG` | x × 0.75 − 48<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1064 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 117 · RAM 0x40012084 · 0x8BC7 하위 0x73 표 0x0BC2D0 · 원문 복사 · 개별 추출 미확인 |
| **엔진 정상 가동 신호**<br>코드 | CAN 후보<br>`0x18F` | `B7[5]`<br>8 B | `EMS_H12.CF_Ems_EngRunNorm` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L301 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 132 · RAM 0x40011E70 · 0x8BC7 하위 0x2B 표 0x0BC090 · 원문 복사 · 개별 추출 미확인 |
| **엔진 제어기 AclAct 코드**<br>코드 | CAN 후보<br>`0x260` | `B7[7:6]`<br>8 B | `EMS16.CF_Ems_AclAct` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L628 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 122 · RAM 0x40011E38 · 0x8BC7 하위 0x24 표 0x0BC058 · 내부 0x133 첫 읽기 0x0A63FC |
| **엔진 회전수**<br>rpm | CAN 후보<br>`0x316` | `B3+B2`<br>8 B | `EMS11.N` | x × 0.25<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1250 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 118 · RAM 0x40011E18 · 0x8BC7 하위 0x20 표 0x0BC038 · 원문 복사 · 개별 추출 미확인 |
| **엔진 회전수 N_32**<br>rpm | CAN 후보<br>`0x280` | `B4`<br>8 B | `EMS13.N_32` | x × 32<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L481 · 공개 SPORTAGE_QL ID·길이 0/1 · 슬롯 120 · RAM 0x40011E20 · 0x8BC7 하위 0x21 표 0x0BC040 · 원문 복사 · 개별 추출 미확인 |
| **엔진 회전수 플래그**<br>코드 | CAN 후보<br>`0x316` | `B0[1]`<br>8 B | `EMS11.F_N_ENG` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1243 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 118 · RAM 0x40011E18 · 0x8BC7 하위 0x20 표 0x0BC038 · 원문 복사 · 개별 추출 미확인 |
| **오일 온도**<br>온도 코드 | CAN 후보<br>`0x492` | `B4`<br>8 B | `EMS19.CR_Ems_EngOilTemp` | x × 0.75 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L242 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 94 · RAM 0x40011E48 · 0x8BC7 하위 0x26 표 0x0BC068 · 원문 복사 · 개별 추출 미확인 |

## 트립

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **계기판 연료 표시**<br>코드 | CAN 후보<br>`0x50C` | `B2[6:2]`<br>8 B | `CLU13.CF_Clu_FuelDispLvl` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1362 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 77 · RAM 0x40011DB6 · 0x8BC7 하위 0x12 표 0x0BBFC8 · 원문 복사 · 개별 추출 미확인 |
| **누적 거리**<br>km | CAN 후보<br>`0x5B0` | `B2+B1+B0`<br>4 B | `CLU12.CF_Clu_Odometer` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L149 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 42 · RAM 0x40011DB2 · 0x8BC7 하위 0x11 표 0x0BBFC0 · 원문 복사 · 개별 추출 미확인 |
| **연료 부족 경고**<br>코드 | CAN 후보<br>`0x50C` | `B0[1:0]`<br>8 B | `CLU13.CF_Clu_LowfuelWarn` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1356 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 77 · RAM 0x40011DB6 · 0x8BC7 하위 0x12 표 0x0BBFC8 · 원문 복사 · 개별 추출 미확인 |
| **연료 소비 코드**<br>µL | CAN 후보<br>`0x200` | `B1+B0`<br>6 B | `EMS20.FCO` | x × 0.128<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1427 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 131 · RAM 0x40012098 · 0x8BC7 하위 0x76 표 0x0BC2E8 · 원문 복사 · 개별 추출 미확인 |
| **주행 가능 거리**<br>코드 | CAN 후보<br>`0x50C` | `B4[1:0]+B3`<br>8 B | `CLU13.CF_Clu_DTE` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1364 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 77 · RAM 0x40011DB6 · 0x8BC7 하위 0x12 표 0x0BBFC8 · 원문 복사 · 개별 추출 미확인 |
| **트립 단위**<br>코드 | CAN 후보<br>`0x50C` | `B4[3:2]`<br>8 B | `CLU13.CF_Clu_TripUnit` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1365 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 77 · RAM 0x40011DB6 · 0x8BC7 하위 0x12 표 0x0BBFC8 · 원문 복사 · 개별 추출 미확인 |

## 차체

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 경고등**<br>코드 | CAN 후보<br>`0x507` | `B0[0]`<br>4 B | `TCS15.ABS_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1381 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 79 · RAM 0x40011FE8 · 0x8BC7 하위 0x5D 표 0x0BC220 · 원문 복사 · 개별 추출 미확인 |
| **ACU SAB 상태**<br>코드 | CAN 후보<br>`0x5A0` | `B4[5:4]`<br>8 B | `ACU11.CF_Acu_ExtOfSab` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L173 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 44 · RAM 0x40011D36 · 0x8BC7 하위 0x77 표 0x0BC2F0 · 내부 0x0E0 첫 읽기 0x0A5FBA |
| **ACU SWL 표시**<br>코드 | CAN 후보<br>`0x5A0` | `B4[1:0]`<br>8 B | `ACU11.CF_SWL_Ind` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L171 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 44 · RAM 0x40011D36 · 0x8BC7 하위 0x77 표 0x0BC2F0 · 내부 0x0DE 첫 읽기 0x0A5F9E |
| **ACU 고장 상태**<br>코드 | CAN 후보<br>`0x5A0` | `B4[3:2]`<br>8 B | `ACU11.CF_Acu_FltStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L172 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 44 · RAM 0x40011D36 · 0x8BC7 하위 0x77 표 0x0BC2F0 · 내부 0x0DF 첫 읽기 0x0A5FAC |
| **ACU 고장 수**<br>코드 | CAN 후보<br>`0x5A0` | `B7`<br>8 B | `ACU11.CF_Acu_NumOfFlt` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L175 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 44 · RAM 0x40011D36 · 0x8BC7 하위 0x77 표 0x0BC2F0 · 내부 0x0E2 첫 읽기 0x0A5FCC |
| **ACU 진단 코드**<br>코드 | CAN 후보<br>`0x5A0` | `B6+B5`<br>8 B | `ACU11.CF_Acu_Dtc` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L174 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 44 · RAM 0x40011D36 · 0x8BC7 하위 0x77 표 0x0BC2F0 · 내부 0x0E1 첫 읽기 0x09FF3A |
| **AEB 장착 코드**<br>코드 | CAN 후보<br>`0x394` | `B7[7]`<br>8 B | `TCS13.AEB_EQUIP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L214 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 104 · RAM 0x40011FE0 · 0x8BC7 하위 0x5C 표 0x0BC218 · 내부 0x121 첫 읽기 0x0A6310 |
| **TCS OFF 표시**<br>코드 | CAN 후보<br>`0x507` | `B0[2:1]`<br>4 B | `TCS15.TCS_OFF_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1382 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 79 · RAM 0x40011FE8 · 0x8BC7 하위 0x5D 표 0x0BC220 · 원문 복사 · 개별 추출 미확인 |
| **계기판 밝기**<br>코드 | CAN 후보<br>`0x4F1` | `B2[7:3]`<br>4 B | `CLU11.CF_Clu_RheostatLevel` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L107 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 85 · RAM 0x40011DAE · 0x8BC7 하위 0x10 표 0x0BBFB8 · 원문 복사 · 개별 추출 미확인 |
| **동승석 문**<br>코드 | CAN 후보<br>`0x541` | `B4[3]`<br>8 B | `CGW1.CF_Gway_AstDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L933 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **동승석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[7:6]`<br>8 B | `CGW1.CF_Gway_AstSeatBeltSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L920 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 내부 0x0F7 첫 읽기 0x0A60D2 |
| **동승석 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[3]`<br>8 B | `CGW4.CF_Gway_AstWdwStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L659 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 55 · RAM 0x40011D8E · 0x8BC7 하위 0x0C 표 0x0BBF98 · 원문 복사 · 개별 추출 미확인 |
| **뒤 오른쪽 문**<br>코드 | CAN 후보<br>`0x553` | `B2[7]`<br>8 B | `CGW2.CF_Gway_RRDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L735 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 58 · RAM 0x40011D7E · 0x8BC7 하위 0x0A 표 0x0BBF88 · 원문 복사 · 개별 추출 미확인 |
| **뒤 오른쪽 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[2]`<br>8 B | `CGW4.CF_Gway_RRWdwState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L658 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 55 · RAM 0x40011D8E · 0x8BC7 하위 0x0C 표 0x0BBF98 · 원문 복사 · 개별 추출 미확인 |
| **뒤 왼쪽 문**<br>코드 | CAN 후보<br>`0x553` | `B3[0]`<br>8 B | `CGW2.CF_Gway_RLDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L736 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 58 · RAM 0x40011D7E · 0x8BC7 하위 0x0A 표 0x0BBF88 · 원문 복사 · 개별 추출 미확인 |
| **뒤 왼쪽 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[1]`<br>8 B | `CGW4.CF_Gway_RLWdwState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L657 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 55 · RAM 0x40011D8E · 0x8BC7 하위 0x0C 표 0x0BBF98 · 원문 복사 · 개별 추출 미확인 |
| **비상등 스위치**<br>코드 | CAN 후보<br>`0x541` | `B4[2:1]`<br>8 B | `CGW1.CF_Gway_HazardSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L932 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **상향등**<br>코드 | CAN 후보<br>`0x541` | `B4[0]`<br>8 B | `CGW1.CF_Gway_HeadLampHigh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L931 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **스티어링 휠 열선**<br>코드 | CAN 후보<br>`0x559` | `B0[4]`<br>8 B | `CGW4.CF_Gway_StrgWhlHeatedState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L652 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 55 · RAM 0x40011D8E · 0x8BC7 하위 0x0C 표 0x0BBF98 · 원문 복사 · 개별 추출 미확인 |
| **오토 홀드**<br>코드 | CAN 후보<br>`0x507` | `B3[7:5]`<br>4 B | `TCS15.AVH_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1391 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 79 · RAM 0x40011FE8 · 0x8BC7 하위 0x5D 표 0x0BC220 · 내부 0x107 첫 읽기 0x0A61A8 |
| **우측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B7[7:6]`<br>8 B | `CGW1.CF_Gway_TurnSigRh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L955 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 내부 0x0F8 첫 읽기 0x0A60E0 |
| **운전석 문**<br>코드 | CAN 후보<br>`0x541` | `B1[1:0]`<br>8 B | `CGW1.CF_Gway_DrvDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L917 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **운전석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[3:2]`<br>8 B | `CGW1.CF_Gway_DrvSeatBeltSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L918 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 내부 0x0F6 첫 읽기 0x0A60C4 |
| **운전석 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[0]`<br>8 B | `CGW4.CF_Gway_DrvWdwStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L656 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 55 · RAM 0x40011D8E · 0x8BC7 하위 0x0C 표 0x0BBF98 · 원문 복사 · 개별 추출 미확인 |
| **자동 와이퍼 스위치**<br>코드 | CAN 후보<br>`0x541` | `B3[3]`<br>8 B | `CGW1.CF_Gway_WiperAutoSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L928 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **제동등**<br>코드 | CAN 후보<br>`0x394` | `B1[3]`<br>8 B | `TCS13.BrakeLight` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L191 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 104 · RAM 0x40011FE0 · 0x8BC7 하위 0x5C 표 0x0BC218 · 원문 복사 · 개별 추출 미확인 |
| **조명 펄스 보정값**<br>코드 | 마이컴 미국<br>`0x813D` | `B3+B4`<br>25 B | `채널 4 · PULSE DUTY` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x057426`<br>두 바이트의 주기 상태값. 물리 단위 미확인 |
| **좌측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B2[4:3]`<br>8 B | `CGW1.CF_Gway_TurnSigLh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L923 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x394` | `B6[5]`<br>8 B | `TCS13.PBRAKE_ACT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L206 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 104 · RAM 0x40011FE0 · 0x8BC7 하위 0x5C 표 0x0BC218 · 원문 복사 · 개별 추출 미확인 |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x541` | `B7[5:4]`<br>8 B | `CGW1.CF_Gway_ParkBrakeSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L954 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **차체 메시지 B2**<br>0 또는 1 | 마이컴 미국<br>`0xC40C` | `B2`<br>17 B | `차체 상태 원시 비트` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x047DCC`<br>0x168 B2[2] 복사. 물리적 의미 미확인 |
| **차체 상태 B14**<br>0 또는 1 | 마이컴 미국<br>`0x813D` | `B14`<br>25 B | `주기 상태 워드 +8의 최상위 비트` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x057462`<br>내부 상태 워드 비트 31. 물리적 의미 미확인 |
| **차체 상태 B15**<br>0 또는 1 | 마이컴 미국<br>`0x813D` | `B15`<br>25 B | `주기 상태 워드 0의 비트 11` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x057466`<br>내부 상태 워드 비트 11. 물리적 의미 미확인 |
| **트렁크 스위치**<br>코드 | CAN 후보<br>`0x541` | `B1[5:4]`<br>8 B | `CGW1.CF_Gway_TrunkTgSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L919 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **하향등**<br>코드 | CAN 후보<br>`0x541` | `B3[7]`<br>8 B | `CGW1.CF_Gway_HeadLampLow` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L930 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |
| **후드 스위치**<br>코드 | CAN 후보<br>`0x541` | `B2[2:1]`<br>8 B | `CGW1.CF_Gway_HoodSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L922 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 64 · RAM 0x40011D76 · 0x8BC7 하위 0x09 표 0x0BBF80 · 원문 복사 · 개별 추출 미확인 |

## 바퀴

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **TPMS 경고 코드**<br>코드 | CAN 후보<br>`0x593` | `B0[1:0]`<br>6 B | `TPMS11.TPMS_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L217 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **공기압 단위**<br>코드 | CAN 후보<br>`0x593` | `B1[4:3]`<br>6 B | `TPMS11.UNIT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L224 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **뒤 오른쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B5`<br>6 B | `TPMS11.PRESSURE_RR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L228 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 내부 0x0E4 첫 읽기 0x0A5FE4 |
| **뒤 오른쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[7]`<br>6 B | `TPMS11.POS_RR_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L222 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **뒤 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B7[5:0]+B6`<br>8 B | `WHL_SPD11.WHL_SPD_RR` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L358 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 111 · RAM 0x4001205C · 0x8BC7 하위 0x6E 표 0x0BC2A8 · 원문 복사 · 개별 추출 미확인 |
| **뒤 왼쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B4`<br>6 B | `TPMS11.PRESSURE_RL` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L227 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **뒤 왼쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[6]`<br>6 B | `TPMS11.POS_RL_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L221 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **뒤 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B5[5:0]+B4`<br>8 B | `WHL_SPD11.WHL_SPD_RL` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L357 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 111 · RAM 0x4001205C · 0x8BC7 하위 0x6E 표 0x0BC2A8 · 원문 복사 · 개별 추출 미확인 |
| **앞 오른쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B3`<br>6 B | `TPMS11.PRESSURE_FR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L226 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **앞 오른쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[5]`<br>6 B | `TPMS11.POS_FR_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L220 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **앞 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B3[5:0]+B2`<br>8 B | `WHL_SPD11.WHL_SPD_FR` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L356 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 111 · RAM 0x4001205C · 0x8BC7 하위 0x6E 표 0x0BC2A8 · 원문 복사 · 개별 추출 미확인 |
| **앞 왼쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B2`<br>6 B | `TPMS11.PRESSURE_FL` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L225 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **앞 왼쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[4]`<br>6 B | `TPMS11.POS_FL_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L219 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 46 · RAM 0x40012026 · 0x8BC7 하위 0x66 표 0x0BC268 · 원문 복사 · 개별 추출 미확인 |
| **앞 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B1[5:0]+B0`<br>8 B | `WHL_SPD11.WHL_SPD_FL` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L355 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 111 · RAM 0x4001205C · 0x8BC7 하위 0x6E 표 0x0BC2A8 · 원문 복사 · 개별 추출 미확인 |

## 공조

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 표시 단위**<br>코드 | CAN 후보<br>`0x043` | `B0[1:0]`<br>8 B | `DATC13.CF_Datc_TempDispUnit` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L878 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
| **내기 순환**<br>코드 | CAN 후보<br>`0x043` | `B1[3:2]`<br>8 B | `DATC13.CF_Datc_IntakeDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L882 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
| **앞유리 성에 제거**<br>코드 | CAN 후보<br>`0x043` | `B1[7:6]`<br>8 B | `DATC13.CF_Datc_FrDefLed` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L884 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
| **에어컨**<br>코드 | CAN 후보<br>`0x043` | `B2[7:6]`<br>8 B | `DATC13.CF_Datc_AcDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L888 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
| **자동 공조**<br>코드 | CAN 후보<br>`0x043` | `B1[5:4]`<br>8 B | `DATC13.CF_Datc_AutoDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L883 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
| **좌우 독립**<br>코드 | CAN 후보<br>`0x043` | `B3[7:6]`<br>8 B | `DATC13.CF_Datc_DualDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L891 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
| **주 송풍**<br>코드 | CAN 후보<br>`0x043` | `B7[7:4]`<br>8 B | `DATC13.CF_Datc_FrontBlwDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L901 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 내부 0x14B 첫 읽기 0x0A652A |
| **후석 송풍**<br>코드 | CAN 후보<br>`0x043` | `B6[7:4]`<br>8 B | `DATC13.CF_Datc_RearBlwDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L899 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
| **후석 자동**<br>코드 | CAN 후보<br>`0x043` | `B5[1:0]`<br>8 B | `DATC13.CF_Datc_RearAutoDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L894 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |

## 좌석·공기

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공기질 센서 표시**<br>코드 | CAN 후보<br>`0x043` | `B2[5:4]`<br>8 B | `DATC13.CF_Datc_AqsDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L887 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
| **이온 클린**<br>코드 | CAN 후보<br>`0x043` | `B0[7:6]`<br>8 B | `DATC13.CF_Datc_IonClean` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L880 · 공개 SPORTAGE_QL ID·길이 1/1 · 슬롯 146 · RAM 0x40011DF8 · 0x8BC7 하위 0x1B 표 0x0BC010 · 원문 복사 · 개별 추출 미확인 |
