<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 현대 아반떼 AD PE · 2019 · 5세대 블루링크

[차량 비교](README.md) · [전체 근거](evidence/avante-adpe-2019/README.md) · [CSV](avante-adpe-2019.csv)

ADBS.S5AMC.KR · 두 마이컴에서 하위 번호 120개와 읽기 항목 291개를 확인했다. RPM과 누적 거리 후보의 원문 복사 경로는 2017년형과 번호가 다르다. 실차·내비 수신은 미확인이다.

CAN 후보의 주소는 공개 자료의 차량 CAN ID입니다. 마이컴은 파일별 메시지 조립 위치입니다. 데이터 길이에서 헤더 8 B와 끝 1 B를 제외했습니다. MICO는 첫 데이터 조각을 쓰는 명령의 파일 위치입니다. B0이 첫 바이트이며 대괄호는 비트입니다. 여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. 파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.

기록 당시의 미연동 항목 중 일부는 개발 빌드에서 직접 시험할 수 있습니다. [C7 사양별 시험 범위](TRIAL.md)를 확인하세요.

## 주행

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 작동**<br>코드 | CAN 후보<br>`0x153` | `B1[2]`<br>8 B | `TCS11.ABS_ACT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L770 · Elantra 2017 ID·길이 일치 · 슬롯 136 · RAM 0x40011CDC / 0x40011B74 · 0x8BC7 하위 0x5A 표 0x0DA980 / 0x0D8A60 · 필드 단독 추출 미확인 |
| **HSCAN 레코드 수**<br>개 | 마이컴 DAUDIOPLUS<br>`0x8BC7` | `B2+B1`<br>255 B | `C7 레코드 수` | x<br>모의 프레임 검산 · 실차·내비 수신 미확인 | 미연동<br>MICOM `0x067964`<br>B0은 0xC7. B3부터 번호·길이·원문이 반복된다. 번호별 대응은 수신표 참조 |
| **HSCAN 레코드 수**<br>개 | 마이컴 STDGEN5<br>`0x8BC7` | `B2+B1`<br>255 B | `C7 레코드 수` | x<br>모의 프레임 검산 · 실차·내비 수신 미확인 | 미연동<br>MICOM `0x067964`<br>B0은 0xC7. B3부터 번호·길이·원문이 반복된다. 번호별 대응은 수신표 참조 |
| **가속 페달**<br>% | CAN 후보<br>`0x329` | `B6`<br>8 B | `EMS12.PV_AV_CAN` | x × 0.3906<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1076 · Elantra 2017 ID·길이 일치 · 슬롯 117 · RAM 0x40011D8C / 0x40011C24 · 0x8BC7 하위 0x73 표 0x0DAA48 / 0x0D8B28 · 필드 단독 추출 미확인 |
| **계기판 속도 소수부**<br>코드 | CAN 후보<br>`0x4F1` | `B0[7:6]`<br>4 B | `CLU11.CF_Clu_VanzDecimal` | x × 0.125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L103 · Elantra 2017 ID·길이 일치 · 슬롯 85 · RAM 0x40011AB6 / 0x4001194E · 0x8BC7 하위 0x10 표 0x0DA730 / 0x0D8810 · 필드 단독 추출 미확인 |
| **변속 레버**<br>위치 | CAN 후보<br>`0x52A` | `B1[4:1]`<br>8 B | `CLU15.CF_Clu_Gear` | 1 P · 2 R · 4 N · 8 D<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1031 · Elantra 2017 ID·길이 일치 · 슬롯 70 · RAM 0x40011ACE / 0x40011966 · 0x8BC7 하위 0x14 표 0x0DA750 / 0x0D8830 · 필드 단독 추출 미확인 |
| **변속기 현재 기어 코드**<br>코드 | CAN 후보<br>`0x112` | `B1[3:0]`<br>8 B | `TCU12.CUR_GR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1306 · Elantra 2017 ID·길이 일치 · 슬롯 140 · RAM 0x40011CFC / 0x40011B94 · 0x8BC7 하위 0x5F 표 0x0DA9A8 / 0x0D8A88 · 필드 단독 추출 미확인 |
| **브레이크 압력**<br>bar | CAN 후보<br>`0x220` | `B4[5:0]+B3[7:2]`<br>8 B | `ESP12.CYL_PRES` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1227 · Elantra 2017 ID·길이 일치 · 슬롯 130 · RAM 0x40011B9E / 0x40011A36 · 0x8BC7 하위 0x30 표 0x0DA830 / 0x0D8910 · 필드 단독 추출 미확인 |
| **속도 단위**<br>단위 | CAN 후보<br>`0x4F1` | `B2[1]`<br>4 B | `CLU11.CF_Clu_SPEED_UNIT` | 0 km/h · 1 mph<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L105 · Elantra 2017 ID·길이 일치 · 슬롯 85 · RAM 0x40011AB6 / 0x4001194E · 0x8BC7 하위 0x10 표 0x0DA730 / 0x0D8810 · 필드 단독 추출 미확인 |
| **스로틀**<br>% | CAN 후보<br>`0x329` | `B5`<br>8 B | `EMS12.TPS` | x × 0.4694836 − 15.0234742<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1075 · Elantra 2017 ID·길이 일치 · 슬롯 117 · RAM 0x40011D8C / 0x40011C24 · 0x8BC7 하위 0x73 표 0x0DAA48 / 0x0D8B28 · 필드 단독 추출 미확인 |
| **액티브 ECO**<br>코드 | CAN 후보<br>`0x50C` | `B4[7]`<br>8 B | `CLU13.CF_Clu_ActiveEcoSW` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1367 · Elantra 2017 ID·길이 일치 · 슬롯 77 · RAM 0x40011ABE / 0x40011956 · 0x8BC7 하위 0x12 표 0x0DA740 / 0x0D8820 · 필드 단독 추출 미확인 |
| **요레이트**<br>코드 | CAN 후보<br>`0x220` | `B6[4:0]+B5`<br>8 B | `ESP12.YAW_RATE` | x × 0.01 − 40.95<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1230 · Elantra 2017 ID·길이 일치 · 슬롯 130 · RAM 0x40011B9E / 0x40011A36 · 0x8BC7 하위 0x30 표 0x0DA830 / 0x0D8910 · 필드 단독 추출 미확인 |
| **운전자 제동**<br>코드 | CAN 후보<br>`0x394` | `B6[7]`<br>8 B | `TCS13.DriverBraking` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L208 · Elantra 2017 ID·길이 일치 · 슬롯 104 · RAM 0x40011CE8 / 0x40011B80 · 0x8BC7 하위 0x5C 표 0x0DA990 / 0x0D8A70 · 필드 단독 추출 미확인 |
| **정차 상태**<br>코드 | CAN 후보<br>`0x394` | `B5[7]`<br>8 B | `TCS13.StandStill` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L203 · Elantra 2017 ID·길이 일치 · 슬롯 104 · RAM 0x40011CE8 / 0x40011B80 · 0x8BC7 하위 0x5C 표 0x0DA990 / 0x0D8A70 · 필드 단독 추출 미확인 |
| **조향 센서 상태**<br>코드 | CAN 후보<br>`0x2B0` | `B3`<br>5 B | `SAS11.SAS_Stat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L154 · Elantra 2017 ID·길이 일치 · 슬롯 119 · RAM 0x40011CA6 / 0x40011B3E · 0x8BC7 하위 0x53 표 0x0DA948 / 0x0D8A28 · 필드 단독 추출 미확인 |
| **조향 속도**<br>°/s | CAN 후보<br>`0x2B0` | `B2`<br>5 B | `SAS11.SAS_Speed` | x × 4<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L153 · Elantra 2017 ID·길이 일치 · 슬롯 119 · RAM 0x40011CA6 / 0x40011B3E · 0x8BC7 하위 0x53 표 0x0DA948 / 0x0D8A28 · 필드 단독 추출 미확인 |
| **조향각**<br>° | CAN 후보<br>`0x2B0` | `B1+B0`<br>5 B | `SAS11.SAS_Angle` | int16(x) × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L152 · Elantra 2017 ID·길이 일치 · 슬롯 119 · RAM 0x40011CA6 / 0x40011B3E · 0x8BC7 하위 0x53 표 0x0DA948 / 0x0D8A28 · 필드 단독 추출 미확인 |
| **종가속**<br>m/s² | CAN 후보<br>`0x220` | `B2+B1[7:5]`<br>8 B | `ESP12.LONG_ACCEL` | x × 0.01 − 10.23<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1224 · Elantra 2017 ID·길이 일치 · 슬롯 130 · RAM 0x40011B9E / 0x40011A36 · 0x8BC7 하위 0x30 표 0x0DA830 / 0x0D8910 · 필드 단독 추출 미확인 |
| **주행 모드 스위치**<br>코드 | CAN 후보<br>`0x50C` | `B2[1:0]`<br>8 B | `CLU13.CF_Clu_DrivingModeSwi` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1361 · Elantra 2017 ID·길이 일치 · 슬롯 77 · RAM 0x40011ABE / 0x40011956 · 0x8BC7 하위 0x12 표 0x0DA740 / 0x0D8820 · 필드 단독 추출 미확인 |
| **차량 속도**<br>km/h | CAN 후보<br>`0x112` | `B2`<br>8 B | `TCU12.VS_TCU` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1309 · Elantra 2017 ID·길이 일치 · 슬롯 140 · RAM 0x40011CFC / 0x40011B94 · 0x8BC7 하위 0x5F 표 0x0DA9A8 / 0x0D8A88 · 필드 단독 추출 미확인 |
| **차량 속도**<br>km/h 또는 mph | CAN 후보<br>`0x4F1` | `B2[0]+B1`<br>4 B | `CLU11.CF_Clu_Vanz` | x × 0.5<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L104 · Elantra 2017 ID·길이 일치 · 슬롯 85 · RAM 0x40011AB6 / 0x4001194E · 0x8BC7 하위 0x10 표 0x0DA730 / 0x0D8810 · 필드 단독 추출 미확인 |
| **차량 속도**<br>km/h | CAN 후보<br>`0x316` | `B6`<br>8 B | `EMS11.VS` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1253 · Elantra 2017 ID·길이 일치 · 슬롯 118 · RAM 0x40011B20 / 0x400119B8 · 0x8BC7 하위 0x20 표 0x0DA7B0 / 0x0D8890 · 필드 단독 추출 미확인 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x8131` | `B0+B1`<br>2 B | `채널 3 · 변경 시` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x0755BA`<br>직전 값과 다를 때 조립. 펄스의 물리 단위 미확인 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B6+B7`<br>25 B | `채널 3 · 주기 상태` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076AC4`<br>0x8131과 같은 환산값. 계기판 속도와 구분 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 STDGEN5<br>`0x8131` | `B0+B1`<br>2 B | `채널 3 · 변경 시` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x075730`<br>직전 값과 다를 때 조립. 펄스의 물리 단위 미확인 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 STDGEN5<br>`0x813D` | `B6+B7`<br>25 B | `채널 3 · 주기 상태` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076C84`<br>0x8131과 같은 환산값. 계기판 속도와 구분 |
| **횡가속**<br>m/s² | CAN 후보<br>`0x220` | `B1[2:0]+B0`<br>8 B | `ESP12.LAT_ACCEL` | x × 0.01 − 10.23<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1221 · Elantra 2017 ID·길이 일치 · 슬롯 130 · RAM 0x40011B9E / 0x40011A36 · 0x8BC7 하위 0x30 표 0x0DA830 / 0x0D8910 · 필드 단독 추출 미확인 |

## 전원

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ACC**<br>상태 | 마이컴 DAUDIOPLUS<br>`0x8133` | `B0`<br>1 B | `ACC 상태 변경` | 1 꺼짐 · 2 켜짐<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x073FF4`<br>ACC 모드 변경 인수. 엔진 가동과 별도 |
| **ACC**<br>상태 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B0`<br>25 B | `ACC 주기 상태` | 0 꺼짐 · 1 켜짐<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076AAA`<br>상태 워드 최상위 비트. IGN1·IGN2와 별도 |
| **ACC**<br>상태 | 마이컴 STDGEN5<br>`0x8133` | `B0`<br>1 B | `ACC 상태 변경` | 1 꺼짐 · 2 켜짐<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x074098`<br>ACC 모드 변경 인수. 엔진 가동과 별도 |
| **ACC**<br>상태 | 마이컴 STDGEN5<br>`0x813D` | `B0`<br>25 B | `ACC 주기 상태` | 0 꺼짐 · 1 켜짐<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076C6A`<br>상태 워드 최상위 비트. IGN1·IGN2와 별도 |
| **배터리 SOC**<br>% | CAN 후보<br>`0x549` | `B2`<br>8 B | `BAT11.BAT_SOC` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L823 · Elantra 2017 ID·길이 일치 · 슬롯 60 · RAM 0x40011A74 / 0x4001190C · 0x8BC7 하위 0x07 표 0x0DA6E8 / 0x0D87C8 · 필드 단독 추출 미확인 |
| **배터리 SOH**<br>% | CAN 후보<br>`0x549` | `B6[6:0]`<br>8 B | `BAT11.BAT_SOH` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L827 · Elantra 2017 ID·길이 일치 · 슬롯 60 · RAM 0x40011A74 / 0x4001190C · 0x8BC7 하위 0x07 표 0x0DA6E8 / 0x0D87C8 · 필드 단독 추출 미확인 |
| **배터리 경고등**<br>코드 | CAN 후보<br>`0x492` | `B5[2]`<br>8 B | `EMS19.BAT_LAMP_STAT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L244 · Elantra 2017 ID·길이 일치 · 슬롯 94 · RAM 0x40011B50 / 0x400119E8 · 0x8BC7 하위 0x26 표 0x0DA7E0 / 0x0D88C0 · 필드 단독 추출 미확인 |
| **배터리 센서 무효 표시**<br>코드 | CAN 후보<br>`0x549` | `B6[7]`<br>8 B | `BAT11.BAT_SNSR_Invalid` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L828 · Elantra 2017 ID·길이 일치 · 슬롯 60 · RAM 0x40011A74 / 0x4001190C · 0x8BC7 하위 0x07 표 0x0DA6E8 / 0x0D87C8 · 필드 단독 추출 미확인 |
| **배터리 센서 오류**<br>코드 | CAN 후보<br>`0x549` | `B7[7]`<br>8 B | `BAT11.BAT_SNSR_Error` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L830 · Elantra 2017 ID·길이 일치 · 슬롯 60 · RAM 0x40011A74 / 0x4001190C · 0x8BC7 하위 0x07 표 0x0DA6E8 / 0x0D87C8 · 내부 0x0C5 읽기 0x0C4DA6 / 0x0C2E86 |
| **배터리 센서 온도**<br>온도 코드 | CAN 후보<br>`0x549` | `B5[6:0]+B4[7:6]`<br>8 B | `BAT11.BAT_SNSR_Temp` | int9(x) × 0.5 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L825 · Elantra 2017 ID·길이 일치 · 슬롯 60 · RAM 0x40011A74 / 0x4001190C · 0x8BC7 하위 0x07 표 0x0DA6E8 / 0x0D87C8 · 필드 단독 추출 미확인 |
| **배터리 전류**<br>A | CAN 후보<br>`0x549` | `B1+B0`<br>8 B | `BAT11.BAT_SNSR_I` | x × 0.01 − 327<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L822 · Elantra 2017 ID·길이 일치 · 슬롯 60 · RAM 0x40011A74 / 0x4001190C · 0x8BC7 하위 0x07 표 0x0DA6E8 / 0x0D87C8 · 필드 단독 추출 미확인 |
| **배터리 전압**<br>V | CAN 후보<br>`0x549` | `B4[5:0]+B3`<br>8 B | `BAT11.BAT_SNSR_V` | x × 0.001 + 6<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L824 · Elantra 2017 ID·길이 일치 · 슬롯 60 · RAM 0x40011A74 / 0x4001190C · 0x8BC7 하위 0x07 표 0x0DA6E8 / 0x0D87C8 · 필드 단독 추출 미확인 |
| **스타터 릴레이**<br>코드 | CAN 후보<br>`0x541` | `B5[4]`<br>8 B | `CGW1.CF_Gway_StarterRlyState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L941 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **시동 IGN1**<br>코드 | CAN 후보<br>`0x541` | `B7[2]`<br>8 B | `CGW1.CF_Gway_Ign1` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L952 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **시동 IGN2**<br>코드 | CAN 후보<br>`0x541` | `B7[3]`<br>8 B | `CGW1.CF_Gway_Ign2` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L953 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **시동 스위치**<br>코드 | CAN 후보<br>`0x541` | `B0[2:0]`<br>8 B | `CGW1.CF_Gway_IGNSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L913 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **엔진 제어기 시동 키**<br>코드 | CAN 후보<br>`0x316` | `B0[0]`<br>8 B | `EMS11.SWI_IGK` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1242 · Elantra 2017 ID·길이 일치 · 슬롯 118 · RAM 0x40011B20 / 0x400119B8 · 0x8BC7 하위 0x20 표 0x0DA7B0 / 0x0D8890 · 필드 단독 추출 미확인 |

## 센서

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 실내 온도**<br>온도 코드 | CAN 후보<br>`0x044` | `B5`<br>8 B | `DATC11.CF_Datc_IncarTemp` | x × 0.5 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L875 · Elantra 2017 ID·길이 일치 · 슬롯 145 · RAM 0x40011AF0 / 0x40011988 · 0x8BC7 하위 0x19 표 0x0DA778 / 0x0D8858 · 필드 단독 추출 미확인 |
| **빗물 센서 상태**<br>코드 | CAN 후보<br>`0x541` | `B3[6:4]`<br>8 B | `CGW1.CF_Gway_RainSnsState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L929 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **외기 온도**<br>°C | CAN 후보<br>`0x044` | `B3`<br>8 B | `DATC11.CR_Datc_OutTempC` | x × 0.5 − 41<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L873 · Elantra 2017 ID·길이 일치 · 슬롯 145 · RAM 0x40011AF0 / 0x40011988 · 0x8BC7 하위 0x19 표 0x0DA778 / 0x0D8858 · 필드 단독 추출 미확인 |

## 엔진

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **DCT 계기판 회전수**<br>코드 | CAN 후보<br>`0x162` | `B2[6:0]+B1[7:2]`<br>3 B | `TCU_DCT13.Cluster_Engine_RPM` | x × 0.9766<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L605 · Elantra 2017 대응 미확인 · 슬롯 135 · RAM 0x40011D12 / 0x40011BAA · 0x8BC7 하위 0x62 표 0x0DA9C0 / 0x0D8AA0 · 필드 단독 추출 미확인 · DCT 사양별 전송 여부와 표시 단위 미확인 |
| **DCT 계기판 회전수 플래그**<br>코드 | CAN 후보<br>`0x162` | `B2[7]`<br>3 B | `TCU_DCT13.Cluster_Engine_RPM_Flag` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L606 · Elantra 2017 대응 미확인 · 슬롯 135 · RAM 0x40011D12 / 0x40011BAA · 0x8BC7 하위 0x62 표 0x0DA9C0 / 0x0D8AA0 · 내부 0x113 읽기 0x0C51AC / 0x0C328C · DCT 사양별 전송 여부와 표시 단위 미확인 |
| **ISG 보조 상태**<br>코드 | CAN 후보<br>`0x18F` | `B7[7:6]`<br>8 B | `EMS_H12.CF_Ems_IsgStat2` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L302 · Elantra 2017 ID·길이 일치 · 슬롯 132 · RAM 0x40011B78 / 0x40011A10 · 0x8BC7 하위 0x2B 표 0x0DA808 / 0x0D88E8 · 내부 0x110 읽기 0x0C5186 / 0x0C3266 · DBC 배율과 범위가 어긋나 원시 코드로 유지 |
| **ISG 상태**<br>코드 | CAN 후보<br>`0x18F` | `B4[5:3]`<br>8 B | `EMS_H12.CF_Ems_IsgStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L287 · Elantra 2017 ID·길이 일치 · 슬롯 132 · RAM 0x40011B78 / 0x40011A10 · 0x8BC7 하위 0x2B 표 0x0DA808 / 0x0D88E8 · 필드 단독 추출 미확인 |
| **목표 공회전 회전수**<br>rpm | CAN 후보<br>`0x18F` | `B5`<br>8 B | `EMS_H12.R_NEngIdlTgC` | x × 10<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L290 · Elantra 2017 ID·길이 일치 · 슬롯 132 · RAM 0x40011B78 / 0x40011A10 · 0x8BC7 하위 0x2B 표 0x0DA808 / 0x0D88E8 · 필드 단독 추출 미확인 |
| **엔진 상태 코드**<br>코드 | CAN 후보<br>`0x260` | `B3[6:4]`<br>8 B | `EMS16.ENG_STAT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L621 · Elantra 2017 ID·길이 일치 · 슬롯 122 · RAM 0x40011B40 / 0x400119D8 · 0x8BC7 하위 0x24 표 0x0DA7D0 / 0x0D88B0 · 필드 단독 추출 미확인 |
| **엔진 온도**<br>온도 코드 | CAN 후보<br>`0x329` | `B1`<br>8 B | `EMS12.TEMP_ENG` | x × 0.75 − 48<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1064 · Elantra 2017 ID·길이 일치 · 슬롯 117 · RAM 0x40011D8C / 0x40011C24 · 0x8BC7 하위 0x73 표 0x0DAA48 / 0x0D8B28 · 필드 단독 추출 미확인 |
| **엔진 정상 가동 신호**<br>코드 | CAN 후보<br>`0x18F` | `B7[5]`<br>8 B | `EMS_H12.CF_Ems_EngRunNorm` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L301 · Elantra 2017 ID·길이 일치 · 슬롯 132 · RAM 0x40011B78 / 0x40011A10 · 0x8BC7 하위 0x2B 표 0x0DA808 / 0x0D88E8 · 필드 단독 추출 미확인 |
| **엔진 회전수**<br>rpm | CAN 후보<br>`0x316` | `B3+B2`<br>8 B | `EMS11.N` | x × 0.25<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1250 · Elantra 2017 ID·길이 일치 · 슬롯 118 · RAM 0x40011B20 / 0x400119B8 · 0x8BC7 하위 0x20 표 0x0DA7B0 / 0x0D8890 · 필드 단독 추출 미확인 |
| **엔진 회전수 N_32**<br>rpm | CAN 후보<br>`0x280` | `B4`<br>8 B | `EMS13.N_32` | x × 32<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L481 · Elantra 2017 대응 미확인 · 슬롯 120 · RAM 0x40011B28 / 0x400119C0 · 0x8BC7 하위 0x21 표 0x0DA7B8 / 0x0D8898 · 필드 단독 추출 미확인 |
| **엔진 회전수 플래그**<br>코드 | CAN 후보<br>`0x316` | `B0[1]`<br>8 B | `EMS11.F_N_ENG` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1243 · Elantra 2017 ID·길이 일치 · 슬롯 118 · RAM 0x40011B20 / 0x400119B8 · 0x8BC7 하위 0x20 표 0x0DA7B0 / 0x0D8890 · 필드 단독 추출 미확인 |
| **오일 온도**<br>온도 코드 | CAN 후보<br>`0x492` | `B4`<br>8 B | `EMS19.CR_Ems_EngOilTemp` | x × 0.75 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L242 · Elantra 2017 ID·길이 일치 · 슬롯 94 · RAM 0x40011B50 / 0x400119E8 · 0x8BC7 하위 0x26 표 0x0DA7E0 / 0x0D88C0 · 필드 단독 추출 미확인 |

## 트립

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **계기판 연료 표시**<br>코드 | CAN 후보<br>`0x50C` | `B2[6:2]`<br>8 B | `CLU13.CF_Clu_FuelDispLvl` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1362 · Elantra 2017 ID·길이 일치 · 슬롯 77 · RAM 0x40011ABE / 0x40011956 · 0x8BC7 하위 0x12 표 0x0DA740 / 0x0D8820 · 필드 단독 추출 미확인 |
| **누적 거리**<br>km | CAN 후보<br>`0x5B0` | `B2+B1+B0`<br>4 B | `CLU12.CF_Clu_Odometer` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L149 · Elantra 2017 ID·길이 일치 · 슬롯 42 · RAM 0x40011ABA / 0x40011952 · 0x8BC7 하위 0x11 표 0x0DA738 / 0x0D8818 · 필드 단독 추출 미확인 · 0xFFFFFF는 DBC 범위 밖 |
| **연료 부족 경고**<br>코드 | CAN 후보<br>`0x50C` | `B0[1:0]`<br>8 B | `CLU13.CF_Clu_LowfuelWarn` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1356 · Elantra 2017 ID·길이 일치 · 슬롯 77 · RAM 0x40011ABE / 0x40011956 · 0x8BC7 하위 0x12 표 0x0DA740 / 0x0D8820 · 필드 단독 추출 미확인 |
| **주행 가능 거리**<br>코드 | CAN 후보<br>`0x50C` | `B4[1:0]+B3`<br>8 B | `CLU13.CF_Clu_DTE` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1364 · Elantra 2017 ID·길이 일치 · 슬롯 77 · RAM 0x40011ABE / 0x40011956 · 0x8BC7 하위 0x12 표 0x0DA740 / 0x0D8820 · 필드 단독 추출 미확인 |
| **트립 단위**<br>코드 | CAN 후보<br>`0x50C` | `B4[3:2]`<br>8 B | `CLU13.CF_Clu_TripUnit` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1365 · Elantra 2017 ID·길이 일치 · 슬롯 77 · RAM 0x40011ABE / 0x40011956 · 0x8BC7 하위 0x12 표 0x0DA740 / 0x0D8820 · 필드 단독 추출 미확인 |

## 차체

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 경고등**<br>코드 | CAN 후보<br>`0x507` | `B0[0]`<br>4 B | `TCS15.ABS_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1381 · Elantra 2017 ID·길이 일치 · 슬롯 79 · RAM 0x40011CF0 / 0x40011B88 · 0x8BC7 하위 0x5D 표 0x0DA998 / 0x0D8A78 · 필드 단독 추출 미확인 |
| **ACU SAB 상태**<br>코드 | CAN 후보<br>`0x5A0` | `B4[5:4]`<br>8 B | `ACU11.CF_Acu_ExtOfSab` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L173 · Elantra 2017 ID·길이 일치 · 슬롯 44 · RAM 0x40011A3E / 0x400118D6 · 0x8BC7 하위 0x77 표 0x0DAA68 / 0x0D8B48 · 내부 0x0B3 읽기 0x0C4CC6 / 0x0C2DA6 |
| **ACU SWL 표시**<br>코드 | CAN 후보<br>`0x5A0` | `B4[1:0]`<br>8 B | `ACU11.CF_SWL_Ind` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L171 · Elantra 2017 ID·길이 일치 · 슬롯 44 · RAM 0x40011A3E / 0x400118D6 · 0x8BC7 하위 0x77 표 0x0DAA68 / 0x0D8B48 · 내부 0x0B1 읽기 0x0C4CAA / 0x0C2D8A |
| **ACU 고장 상태**<br>코드 | CAN 후보<br>`0x5A0` | `B4[3:2]`<br>8 B | `ACU11.CF_Acu_FltStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L172 · Elantra 2017 ID·길이 일치 · 슬롯 44 · RAM 0x40011A3E / 0x400118D6 · 0x8BC7 하위 0x77 표 0x0DAA68 / 0x0D8B48 · 내부 0x0B2 읽기 0x0C4CB8 / 0x0C2D98 |
| **ACU 고장 수**<br>코드 | CAN 후보<br>`0x5A0` | `B7`<br>8 B | `ACU11.CF_Acu_NumOfFlt` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L175 · Elantra 2017 ID·길이 일치 · 슬롯 44 · RAM 0x40011A3E / 0x400118D6 · 0x8BC7 하위 0x77 표 0x0DAA68 / 0x0D8B48 · 내부 0x0B5 읽기 0x0C4CD8 / 0x0C2DB8 |
| **ACU 진단 코드**<br>코드 | CAN 후보<br>`0x5A0` | `B6+B5`<br>8 B | `ACU11.CF_Acu_Dtc` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L174 · Elantra 2017 ID·길이 일치 · 슬롯 44 · RAM 0x40011A3E / 0x400118D6 · 0x8BC7 하위 0x77 표 0x0DAA68 / 0x0D8B48 · 내부 0x0B4 읽기 0x0C0102 / 0x0BE1E2 |
| **AEB 장착 코드**<br>코드 | CAN 후보<br>`0x394` | `B7[7]`<br>8 B | `TCS13.AEB_EQUIP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L214 · Elantra 2017 ID·길이 일치 · 슬롯 104 · RAM 0x40011CE8 / 0x40011B80 · 0x8BC7 하위 0x5C 표 0x0DA990 / 0x0D8A70 · 내부 0x0F4 읽기 0x0C501C / 0x0C30FC |
| **TCS OFF 표시**<br>코드 | CAN 후보<br>`0x507` | `B0[2:1]`<br>4 B | `TCS15.TCS_OFF_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1382 · Elantra 2017 ID·길이 일치 · 슬롯 79 · RAM 0x40011CF0 / 0x40011B88 · 0x8BC7 하위 0x5D 표 0x0DA998 / 0x0D8A78 · 필드 단독 추출 미확인 |
| **계기판 밝기**<br>코드 | CAN 후보<br>`0x4F1` | `B2[7:3]`<br>4 B | `CLU11.CF_Clu_RheostatLevel` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L107 · Elantra 2017 ID·길이 일치 · 슬롯 85 · RAM 0x40011AB6 / 0x4001194E · 0x8BC7 하위 0x10 표 0x0DA730 / 0x0D8810 · 필드 단독 추출 미확인 |
| **동승석 문**<br>코드 | CAN 후보<br>`0x541` | `B4[3]`<br>8 B | `CGW1.CF_Gway_AstDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L933 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **동승석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[7:6]`<br>8 B | `CGW1.CF_Gway_AstSeatBeltSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L920 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 내부 0x0CA 읽기 0x0C4DDE / 0x0C2EBE |
| **동승석 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[3]`<br>8 B | `CGW4.CF_Gway_AstWdwStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L659 · Elantra 2017 ID·길이 일치 · 슬롯 55 · RAM 0x40011A96 / 0x4001192E · 0x8BC7 하위 0x0C 표 0x0DA710 / 0x0D87F0 · 필드 단독 추출 미확인 |
| **뒤 오른쪽 문**<br>코드 | CAN 후보<br>`0x553` | `B2[7]`<br>8 B | `CGW2.CF_Gway_RRDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L735 · Elantra 2017 ID·길이 일치 · 슬롯 58 · RAM 0x40011A86 / 0x4001191E · 0x8BC7 하위 0x0A 표 0x0DA700 / 0x0D87E0 · 필드 단독 추출 미확인 |
| **뒤 오른쪽 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[2]`<br>8 B | `CGW4.CF_Gway_RRWdwState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L658 · Elantra 2017 ID·길이 일치 · 슬롯 55 · RAM 0x40011A96 / 0x4001192E · 0x8BC7 하위 0x0C 표 0x0DA710 / 0x0D87F0 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 문**<br>코드 | CAN 후보<br>`0x553` | `B3[0]`<br>8 B | `CGW2.CF_Gway_RLDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L736 · Elantra 2017 ID·길이 일치 · 슬롯 58 · RAM 0x40011A86 / 0x4001191E · 0x8BC7 하위 0x0A 표 0x0DA700 / 0x0D87E0 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[1]`<br>8 B | `CGW4.CF_Gway_RLWdwState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L657 · Elantra 2017 ID·길이 일치 · 슬롯 55 · RAM 0x40011A96 / 0x4001192E · 0x8BC7 하위 0x0C 표 0x0DA710 / 0x0D87F0 · 필드 단독 추출 미확인 |
| **문 열림 조건**<br>0 또는 1 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B15`<br>25 B | `문 열림 상태 비트` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076AFC`<br>0x15D B0[2]과 상태 워드 비트 11. 문 위치 미확인 |
| **문 열림 조건**<br>0 또는 1 | 마이컴 STDGEN5<br>`0x813D` | `B15`<br>25 B | `문 열림 상태 비트` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076CBC`<br>0x15D B0[2]과 상태 워드 비트 11. 문 위치 미확인 |
| **문 잠금 해제 관련 표시**<br>0 또는 1 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B14`<br>25 B | `잠금 해제 등 복합 조건` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076AF8`<br>0x15E B0[2]와 내부 상태가 관여. 단독 의미 미확인 |
| **문 잠금 해제 관련 표시**<br>0 또는 1 | 마이컴 STDGEN5<br>`0x813D` | `B14`<br>25 B | `잠금 해제 등 복합 조건` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076CB8`<br>0x15E B0[2]와 내부 상태가 관여. 단독 의미 미확인 |
| **비상등 스위치**<br>코드 | CAN 후보<br>`0x541` | `B4[2:1]`<br>8 B | `CGW1.CF_Gway_HazardSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L932 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **상향등**<br>코드 | CAN 후보<br>`0x541` | `B4[0]`<br>8 B | `CGW1.CF_Gway_HeadLampHigh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L931 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **스티어링 휠 열선**<br>코드 | CAN 후보<br>`0x559` | `B0[4]`<br>8 B | `CGW4.CF_Gway_StrgWhlHeatedState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L652 · Elantra 2017 ID·길이 일치 · 슬롯 55 · RAM 0x40011A96 / 0x4001192E · 0x8BC7 하위 0x0C 표 0x0DA710 / 0x0D87F0 · 필드 단독 추출 미확인 |
| **오토 홀드**<br>코드 | CAN 후보<br>`0x507` | `B3[7:5]`<br>4 B | `TCS15.AVH_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L1391 · Elantra 2017 ID·길이 일치 · 슬롯 79 · RAM 0x40011CF0 / 0x40011B88 · 0x8BC7 하위 0x5D 표 0x0DA998 / 0x0D8A78 · 내부 0x0DA 읽기 0x0C4EB4 / 0x0C2F94 |
| **우측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B7[7:6]`<br>8 B | `CGW1.CF_Gway_TurnSigRh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L955 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 내부 0x0CB 읽기 0x0C4DEC / 0x0C2ECC |
| **운전석 문**<br>코드 | CAN 후보<br>`0x541` | `B1[1:0]`<br>8 B | `CGW1.CF_Gway_DrvDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L917 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **운전석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[3:2]`<br>8 B | `CGW1.CF_Gway_DrvSeatBeltSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L918 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 내부 0x0C9 읽기 0x0C4DD0 / 0x0C2EB0 |
| **운전석 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[0]`<br>8 B | `CGW4.CF_Gway_DrvWdwStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L656 · Elantra 2017 ID·길이 일치 · 슬롯 55 · RAM 0x40011A96 / 0x4001192E · 0x8BC7 하위 0x0C 표 0x0DA710 / 0x0D87F0 · 필드 단독 추출 미확인 |
| **자동 와이퍼 스위치**<br>코드 | CAN 후보<br>`0x541` | `B3[3]`<br>8 B | `CGW1.CF_Gway_WiperAutoSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L928 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **제동등**<br>코드 | CAN 후보<br>`0x394` | `B1[3]`<br>8 B | `TCS13.BrakeLight` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L191 · Elantra 2017 ID·길이 일치 · 슬롯 104 · RAM 0x40011CE8 / 0x40011B80 · 0x8BC7 하위 0x5C 표 0x0DA990 / 0x0D8A70 · 필드 단독 추출 미확인 |
| **조명 펄스 보정값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B3+B4`<br>25 B | `채널 4 · PULSE DUTY` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076ABC`<br>입력 0이면 0, 아니면 5를 더한 값. 실제 밝기 단계 미확인 |
| **조명 펄스 보정값**<br>코드 | 마이컴 STDGEN5<br>`0x813D` | `B3+B4`<br>25 B | `채널 4 · PULSE DUTY` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x076C7C`<br>입력 0이면 0, 아니면 5를 더한 값. 실제 밝기 단계 미확인 |
| **좌측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B2[4:3]`<br>8 B | `CGW1.CF_Gway_TurnSigLh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L923 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x394` | `B6[5]`<br>8 B | `TCS13.PBRAKE_ACT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L206 · Elantra 2017 ID·길이 일치 · 슬롯 104 · RAM 0x40011CE8 / 0x40011B80 · 0x8BC7 하위 0x5C 표 0x0DA990 / 0x0D8A70 · 필드 단독 추출 미확인 |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x541` | `B7[5:4]`<br>8 B | `CGW1.CF_Gway_ParkBrakeSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L954 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **차체 메시지 B2**<br>0 또는 1 | 마이컴 DAUDIOPLUS<br>`0xC40C` | `B2`<br>17 B | `차체 상태 원시 비트` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x067E02`<br>0x168 B2[2] 복사. 물리적 의미 미확인 |
| **차체 메시지 B2**<br>0 또는 1 | 마이컴 STDGEN5<br>`0xC40C` | `B2`<br>17 B | `차체 상태 원시 비트` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x067E02`<br>0x168 B2[2] 복사. 물리적 의미 미확인 |
| **트렁크 스위치**<br>코드 | CAN 후보<br>`0x541` | `B1[5:4]`<br>8 B | `CGW1.CF_Gway_TrunkTgSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L919 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **하향등**<br>코드 | CAN 후보<br>`0x541` | `B3[7]`<br>8 B | `CGW1.CF_Gway_HeadLampLow` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L930 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |
| **후드 스위치**<br>코드 | CAN 후보<br>`0x541` | `B2[2:1]`<br>8 B | `CGW1.CF_Gway_HoodSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L922 · Elantra 2017 ID·길이 일치 · 슬롯 64 · RAM 0x40011A7E / 0x40011916 · 0x8BC7 하위 0x09 표 0x0DA6F8 / 0x0D87D8 · 필드 단독 추출 미확인 |

## 바퀴

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **TPMS 경고 코드**<br>코드 | CAN 후보<br>`0x593` | `B0[1:0]`<br>6 B | `TPMS11.TPMS_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L217 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **공기압 단위**<br>코드 | CAN 후보<br>`0x593` | `B1[4:3]`<br>6 B | `TPMS11.UNIT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L224 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **뒤 오른쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B5`<br>6 B | `TPMS11.PRESSURE_RR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L228 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 내부 0x0B7 읽기 0x0C4CF0 / 0x0C2DD0 |
| **뒤 오른쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[7]`<br>6 B | `TPMS11.POS_RR_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L222 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **뒤 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B7[5:0]+B6`<br>8 B | `WHL_SPD11.WHL_SPD_RR` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L358 · Elantra 2017 ID·길이 일치 · 슬롯 111 · RAM 0x40011D64 / 0x40011BFC · 0x8BC7 하위 0x6E 표 0x0DAA20 / 0x0D8B00 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B4`<br>6 B | `TPMS11.PRESSURE_RL` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L227 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[6]`<br>6 B | `TPMS11.POS_RL_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L221 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B5[5:0]+B4`<br>8 B | `WHL_SPD11.WHL_SPD_RL` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L357 · Elantra 2017 ID·길이 일치 · 슬롯 111 · RAM 0x40011D64 / 0x40011BFC · 0x8BC7 하위 0x6E 표 0x0DAA20 / 0x0D8B00 · 필드 단독 추출 미확인 |
| **앞 오른쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B3`<br>6 B | `TPMS11.PRESSURE_FR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L226 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **앞 오른쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[5]`<br>6 B | `TPMS11.POS_FR_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L220 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **앞 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B3[5:0]+B2`<br>8 B | `WHL_SPD11.WHL_SPD_FR` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L356 · Elantra 2017 ID·길이 일치 · 슬롯 111 · RAM 0x40011D64 / 0x40011BFC · 0x8BC7 하위 0x6E 표 0x0DAA20 / 0x0D8B00 · 필드 단독 추출 미확인 |
| **앞 왼쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B2`<br>6 B | `TPMS11.PRESSURE_FL` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L225 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **앞 왼쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[4]`<br>6 B | `TPMS11.POS_FL_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L219 · Elantra 2017 ID·길이 일치 · 슬롯 46 · RAM 0x40011D2E / 0x40011BC6 · 0x8BC7 하위 0x66 표 0x0DA9E0 / 0x0D8AC0 · 필드 단독 추출 미확인 |
| **앞 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B1[5:0]+B0`<br>8 B | `WHL_SPD11.WHL_SPD_FL` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L355 · Elantra 2017 ID·길이 일치 · 슬롯 111 · RAM 0x40011D64 / 0x40011BFC · 0x8BC7 하위 0x6E 표 0x0DAA20 / 0x0D8B00 · 필드 단독 추출 미확인 |

## 공조

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 표시 단위**<br>코드 | CAN 후보<br>`0x043` | `B0[1:0]`<br>8 B | `DATC13.CF_Datc_TempDispUnit` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L878 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
| **내기 순환**<br>코드 | CAN 후보<br>`0x043` | `B1[3:2]`<br>8 B | `DATC13.CF_Datc_IntakeDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L882 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
| **앞유리 성에 제거**<br>코드 | CAN 후보<br>`0x043` | `B1[7:6]`<br>8 B | `DATC13.CF_Datc_FrDefLed` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L884 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
| **에어컨**<br>코드 | CAN 후보<br>`0x043` | `B2[7:6]`<br>8 B | `DATC13.CF_Datc_AcDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L888 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
| **자동 공조**<br>코드 | CAN 후보<br>`0x043` | `B1[5:4]`<br>8 B | `DATC13.CF_Datc_AutoDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L883 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
| **좌우 독립**<br>코드 | CAN 후보<br>`0x043` | `B3[7:6]`<br>8 B | `DATC13.CF_Datc_DualDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L891 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
| **주 송풍**<br>코드 | CAN 후보<br>`0x043` | `B7[7:4]`<br>8 B | `DATC13.CF_Datc_FrontBlwDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L901 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 내부 0x11E 읽기 0x0C5236 / 0x0C3316 |
| **후석 송풍**<br>코드 | CAN 후보<br>`0x043` | `B6[7:4]`<br>8 B | `DATC13.CF_Datc_RearBlwDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L899 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
| **후석 자동**<br>코드 | CAN 후보<br>`0x043` | `B5[1:0]`<br>8 B | `DATC13.CF_Datc_RearAutoDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L894 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |

## 좌석·공기

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공기질 센서 표시**<br>코드 | CAN 후보<br>`0x043` | `B2[5:4]`<br>8 B | `DATC13.CF_Datc_AqsDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L887 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
| **이온 클린**<br>코드 | CAN 후보<br>`0x043` | `B0[7:6]`<br>8 B | `DATC13.CF_Datc_IonClean` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>공통 DBC L880 · Elantra 2017 ID·길이 일치 · 슬롯 146 · RAM 0x40011B00 / 0x40011998 · 0x8BC7 하위 0x1B 표 0x0DA788 / 0x0D8868 · 필드 단독 추출 미확인 |
