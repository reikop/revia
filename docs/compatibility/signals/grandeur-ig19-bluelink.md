<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 현대 그랜저 IG · 2019 · 5세대 블루링크

[차량 비교](README.md) · [전체 근거](evidence/grandeur-ig19-bluelink/README.md) · [CSV](grandeur-ig19-bluelink.csv)

IGBS.S5AMC.KR · 125개 원문 복사 경로에서 회전수·속도·누적 거리·시동 후보를 확인했다. 내비 수신과 실차는 미확인이다.

CAN 후보의 주소는 공개 자료의 차량 CAN ID입니다. 마이컴은 파일별 메시지 조립 위치입니다. 데이터 길이에서 헤더 8 B와 끝 1 B를 제외했습니다. MICO는 첫 데이터 조각을 쓰는 명령의 파일 위치입니다. B0이 첫 바이트이며 대괄호는 비트입니다. 여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. 파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.

기록 당시의 미연동 항목 중 일부는 개발 빌드에서 직접 시험할 수 있습니다. [C7 사양별 시험 범위](TRIAL.md)를 확인하세요.

## 주행

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 작동**<br>코드 | CAN 후보<br>`0x153` | `B1[2]`<br>8 B | `TCS11.ABS_ACT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L770 · 5/5 ID·길이 일치 · 수신표 슬롯 155 · RAM 시작 STDGEN5 0x40011EB0 / DAUDIOPLUS 0x40011D44 · 0x8BC7 하위 0x5A 표 0x0C2EC4 / 0x0C10B4 · 필드 단독 추출 미확인 |
| **HSCAN 레코드 수**<br>개 | 마이컴 DAUDIOPLUS<br>`0x8BC7` | `B2+B1`<br>255 B | `C7 레코드 수` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x048550`<br>B0은 0xC7. B3부터 번호·길이·원문이 반복된다. 12 B 짧은 형식과 구분 |
| **HSCAN 레코드 수**<br>개 | 마이컴 STDGEN5<br>`0x8BC7` | `B2+B1`<br>255 B | `C7 레코드 수` | x<br>실차·내비 수신 미확인 | 미연동<br>MICOM `0x048550`<br>B0은 0xC7. B3부터 번호·길이·원문이 반복된다. 12 B 짧은 형식과 구분 |
| **가속 페달**<br>% | CAN 후보<br>`0x329` | `B6`<br>8 B | `EMS12.PV_AV_CAN` | x × 0.3906<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1076 · 5/5 ID·길이 일치 · 수신표 슬롯 136 · RAM 시작 STDGEN5 0x40011F60 / DAUDIOPLUS 0x40011DF4 · 0x8BC7 하위 0x73 표 0x0C2F8C / 0x0C117C · 필드 단독 추출 미확인 |
| **계기판 속도 소수부**<br>코드 | CAN 후보<br>`0x4F1` | `B0[7:6]`<br>4 B | `CLU11.CF_Clu_VanzDecimal` | x × 0.125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L103 · 5/5 ID·길이 일치 · 속도와 별도 필드 · 수신표 슬롯 102 · RAM 시작 STDGEN5 0x40011C8A / DAUDIOPLUS 0x40011B1E · 0x8BC7 하위 0x10 표 0x0C2C74 / 0x0C0E64 · 필드 단독 추출 미확인 |
| **변속 레버**<br>위치 | CAN 후보<br>`0x52A` | `B1[4:1]`<br>8 B | `CLU15.CF_Clu_Gear` | 1 P · 2 R · 4 N · 8 D<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1031 · 5/5 ID·길이 일치 · 표시 위치. 실제 변속 단수 미확인 · 수신표 슬롯 87 · RAM 시작 STDGEN5 0x40011CA2 / DAUDIOPLUS 0x40011B36 · 0x8BC7 하위 0x14 표 0x0C2C94 / 0x0C0E84 · 필드 단독 추출 미확인 |
| **변속기 현재 기어 코드**<br>코드 | CAN 후보<br>`0x112` | `B1[3:0]`<br>8 B | `TCU12.CUR_GR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1306 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 159 · RAM 시작 STDGEN5 0x40011ED0 / DAUDIOPLUS 0x40011D64 · 0x8BC7 하위 0x5F 표 0x0C2EEC / 0x0C10DC · 필드 단독 추출 미확인 |
| **브레이크 압력**<br>bar | CAN 후보<br>`0x220` | `B4[5:0]+B3[7:2]`<br>8 B | `ESP12.CYL_PRES` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1227 · 5/5 ID·길이 일치 · 상태·진단 비트를 별도 확인 · 수신표 슬롯 149 · RAM 시작 STDGEN5 0x40011D72 / DAUDIOPLUS 0x40011C06 · 0x8BC7 하위 0x30 표 0x0C2D74 / 0x0C0F64 · 필드 단독 추출 미확인 |
| **속도 단위**<br>단위 | CAN 후보<br>`0x4F1` | `B2[1]`<br>4 B | `CLU11.CF_Clu_SPEED_UNIT` | 0 km/h · 1 mph<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L105 · 5/5 ID·길이 일치 · OPKR 해석 · 수신표 슬롯 102 · RAM 시작 STDGEN5 0x40011C8A / DAUDIOPLUS 0x40011B1E · 0x8BC7 하위 0x10 표 0x0C2C74 / 0x0C0E64 · 필드 단독 추출 미확인 |
| **스로틀**<br>% | CAN 후보<br>`0x329` | `B5`<br>8 B | `EMS12.TPS` | x × 0.4694836 − 15.0234742<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1075 · 5/5 ID·길이 일치 · 수신표 슬롯 136 · RAM 시작 STDGEN5 0x40011F60 / DAUDIOPLUS 0x40011DF4 · 0x8BC7 하위 0x73 표 0x0C2F8C / 0x0C117C · 필드 단독 추출 미확인 |
| **액티브 ECO**<br>코드 | CAN 후보<br>`0x50C` | `B4[7]`<br>8 B | `CLU13.CF_Clu_ActiveEcoSW` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1367 · 5/5 ID·길이 일치 · 스위치 코드 · 수신표 슬롯 94 · RAM 시작 STDGEN5 0x40011C92 / DAUDIOPLUS 0x40011B26 · 0x8BC7 하위 0x12 표 0x0C2C84 / 0x0C0E74 · 필드 단독 추출 미확인 |
| **요레이트**<br>코드 | CAN 후보<br>`0x220` | `B6[4:0]+B5`<br>8 B | `ESP12.YAW_RATE` | x × 0.01 − 40.95<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1230 · 5/5 ID·길이 일치 · 상태·진단 비트를 별도 확인 · 수신표 슬롯 149 · RAM 시작 STDGEN5 0x40011D72 / DAUDIOPLUS 0x40011C06 · 0x8BC7 하위 0x30 표 0x0C2D74 / 0x0C0F64 · 필드 단독 추출 미확인 |
| **운전자 제동**<br>코드 | CAN 후보<br>`0x394` | `B6[7]`<br>8 B | `TCS13.DriverBraking` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L208 · 5/5 ID·길이 일치 · 수신표 슬롯 122 · RAM 시작 STDGEN5 0x40011EBC / DAUDIOPLUS 0x40011D50 · 0x8BC7 하위 0x5C 표 0x0C2ED4 / 0x0C10C4 · 필드 단독 추출 미확인 |
| **정차 상태**<br>코드 | CAN 후보<br>`0x394` | `B5[7]`<br>8 B | `TCS13.StandStill` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L203 · 5/5 ID·길이 일치 · 수신표 슬롯 122 · RAM 시작 STDGEN5 0x40011EBC / DAUDIOPLUS 0x40011D50 · 0x8BC7 하위 0x5C 표 0x0C2ED4 / 0x0C10C4 · 필드 단독 추출 미확인 |
| **조향 센서 상태**<br>코드 | CAN 후보<br>`0x2B0` | `B3`<br>5 B | `SAS11.SAS_Stat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L154 · 5/5 ID·길이 일치 · 수신표 슬롯 138 · RAM 시작 STDGEN5 0x40011E7A / DAUDIOPLUS 0x40011D0E · 0x8BC7 하위 0x53 표 0x0C2E8C / 0x0C107C · 필드 단독 추출 미확인 |
| **조향 속도**<br>°/s | CAN 후보<br>`0x2B0` | `B2`<br>5 B | `SAS11.SAS_Speed` | x × 4<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L153 · 5/5 ID·길이 일치 · OPKR 표시 기준 · 수신표 슬롯 138 · RAM 시작 STDGEN5 0x40011E7A / DAUDIOPLUS 0x40011D0E · 0x8BC7 하위 0x53 표 0x0C2E8C / 0x0C107C · 필드 단독 추출 미확인 |
| **조향각**<br>° | CAN 후보<br>`0x2B0` | `B1+B0`<br>5 B | `SAS11.SAS_Angle` | int16(x) × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L152 · 5/5 ID·길이 일치 · 부호 있는 16비트. 영점 보정 전 · 수신표 슬롯 138 · RAM 시작 STDGEN5 0x40011E7A / DAUDIOPLUS 0x40011D0E · 0x8BC7 하위 0x53 표 0x0C2E8C / 0x0C107C · 필드 단독 추출 미확인 |
| **종가속**<br>m/s² | CAN 후보<br>`0x220` | `B2+B1[7:5]`<br>8 B | `ESP12.LONG_ACCEL` | x × 0.01 − 10.23<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1224 · 5/5 ID·길이 일치 · 상태·진단 비트를 별도 확인 · 수신표 슬롯 149 · RAM 시작 STDGEN5 0x40011D72 / DAUDIOPLUS 0x40011C06 · 0x8BC7 하위 0x30 표 0x0C2D74 / 0x0C0F64 · 필드 단독 추출 미확인 |
| **주행 모드 스위치**<br>코드 | CAN 후보<br>`0x50C` | `B2[1:0]`<br>8 B | `CLU13.CF_Clu_DrivingModeSwi` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1361 · 5/5 ID·길이 일치 · 선택된 주행 모드와 구분 · 수신표 슬롯 94 · RAM 시작 STDGEN5 0x40011C92 / DAUDIOPLUS 0x40011B26 · 0x8BC7 하위 0x12 표 0x0C2C84 / 0x0C0E74 · 필드 단독 추출 미확인 |
| **차량 속도**<br>km/h | CAN 후보<br>`0x112` | `B2`<br>8 B | `TCU12.VS_TCU` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1309 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 159 · RAM 시작 STDGEN5 0x40011ED0 / DAUDIOPLUS 0x40011D64 · 0x8BC7 하위 0x5F 표 0x0C2EEC / 0x0C10DC · 필드 단독 추출 미확인 |
| **차량 속도**<br>km/h 또는 mph | CAN 후보<br>`0x4F1` | `B2[0]+B1`<br>4 B | `CLU11.CF_Clu_Vanz` | x × 0.5<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L104 · 5/5 ID·길이 일치 · 단위 비트를 함께 확인. 소수부 합산 보류 · 수신표 슬롯 102 · RAM 시작 STDGEN5 0x40011C8A / DAUDIOPLUS 0x40011B1E · 0x8BC7 하위 0x10 표 0x0C2C74 / 0x0C0E64 · 필드 단독 추출 미확인 |
| **차량 속도**<br>km/h | CAN 후보<br>`0x316` | `B6`<br>8 B | `EMS11.VS` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1253 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 137 · RAM 시작 STDGEN5 0x40011CF4 / DAUDIOPLUS 0x40011B88 · 0x8BC7 하위 0x20 표 0x0C2CF4 / 0x0C0EE4 · 필드 단독 추출 미확인 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x8131` | `B0+B1`<br>2 B | `채널 3 · 변경 시` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057EF0`<br>이전 값과 다를 때 조립. 차속 후보로 단위와 배율은 실차 대조 전 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B6+B7`<br>25 B | `채널 3 · 주기 상태` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x0593FA`<br>0x8131과 같은 16비트 값. CAN 계기판 속도와 별도 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 STDGEN5<br>`0x8131` | `B0+B1`<br>2 B | `채널 3 · 변경 시` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x058062`<br>이전 값과 다를 때 조립. 차속 후보로 단위와 배율은 실차 대조 전 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 STDGEN5<br>`0x813D` | `B6+B7`<br>25 B | `채널 3 · 주기 상태` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x0595B6`<br>0x8131과 같은 16비트 값. CAN 계기판 속도와 별도 |
| **횡가속**<br>m/s² | CAN 후보<br>`0x220` | `B1[2:0]+B0`<br>8 B | `ESP12.LAT_ACCEL` | x × 0.01 − 10.23<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1221 · 5/5 ID·길이 일치 · 상태·진단 비트를 별도 확인 · 수신표 슬롯 149 · RAM 시작 STDGEN5 0x40011D72 / DAUDIOPLUS 0x40011C06 · 0x8BC7 하위 0x30 표 0x0C2D74 / 0x0C0F64 · 필드 단독 추출 미확인 |

## 전원

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ACC**<br>상태 | 마이컴 DAUDIOPLUS<br>`0x8133` | `B0`<br>1 B | `ACC 상태 변경` | 1 꺼짐 · 2 켜짐<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x056984`<br>ACC 모드 조건. 엔진 가동과 IGN1·IGN2는 별도 |
| **ACC**<br>상태 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B0`<br>25 B | `ACC 주기 상태` | 0 꺼짐 · 1 켜짐<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x0593E0`<br>ACC 모드 조건. 엔진 가동과 IGN1·IGN2는 별도 |
| **ACC**<br>상태 | 마이컴 STDGEN5<br>`0x8133` | `B0`<br>1 B | `ACC 상태 변경` | 1 꺼짐 · 2 켜짐<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x056A24`<br>ACC 모드 조건. 엔진 가동과 IGN1·IGN2는 별도 |
| **ACC**<br>상태 | 마이컴 STDGEN5<br>`0x813D` | `B0`<br>25 B | `ACC 주기 상태` | 0 꺼짐 · 1 켜짐<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x05959C`<br>ACC 모드 조건. 엔진 가동과 IGN1·IGN2는 별도 |
| **배터리 SOC**<br>% | CAN 후보<br>`0x549` | `B2`<br>8 B | `BAT11.BAT_SOC` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L823 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 77 · RAM 시작 STDGEN5 0x40011C48 / DAUDIOPLUS 0x40011ADC · 0x8BC7 하위 0x07 표 0x0C2C2C / 0x0C0E1C · 필드 단독 추출 미확인 |
| **배터리 SOH**<br>% | CAN 후보<br>`0x549` | `B6[6:0]`<br>8 B | `BAT11.BAT_SOH` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L827 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 77 · RAM 시작 STDGEN5 0x40011C48 / DAUDIOPLUS 0x40011ADC · 0x8BC7 하위 0x07 표 0x0C2C2C / 0x0C0E1C · 필드 단독 추출 미확인 |
| **배터리 경고등**<br>코드 | CAN 후보<br>`0x492` | `B5[2]`<br>8 B | `EMS19.BAT_LAMP_STAT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L244 · 5/5 ID·길이 일치 · 전압과 잔량은 미확인 · 수신표 슬롯 111 · RAM 시작 STDGEN5 0x40011D24 / DAUDIOPLUS 0x40011BB8 · 0x8BC7 하위 0x26 표 0x0C2D24 / 0x0C0F14 · 필드 단독 추출 미확인 |
| **배터리 센서 무효 표시**<br>코드 | CAN 후보<br>`0x549` | `B6[7]`<br>8 B | `BAT11.BAT_SNSR_Invalid` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L828 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 77 · RAM 시작 STDGEN5 0x40011C48 / DAUDIOPLUS 0x40011ADC · 0x8BC7 하위 0x07 표 0x0C2C2C / 0x0C0E1C · 필드 단독 추출 미확인 |
| **배터리 센서 오류**<br>코드 | CAN 후보<br>`0x549` | `B7[7]`<br>8 B | `BAT11.BAT_SNSR_Error` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L830 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 77 · RAM 시작 STDGEN5 0x40011C48 / DAUDIOPLUS 0x40011ADC · 0x8BC7 하위 0x07 표 0x0C2C2C / 0x0C0E1C · 내부 0x15B 읽기 0x0AC198 / 0x0AA38A |
| **배터리 센서 온도**<br>온도 코드 | CAN 후보<br>`0x549` | `B5[6:0]+B4[7:6]`<br>8 B | `BAT11.BAT_SNSR_Temp` | int9(x) × 0.5 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L825 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 77 · RAM 시작 STDGEN5 0x40011C48 / DAUDIOPLUS 0x40011ADC · 0x8BC7 하위 0x07 표 0x0C2C2C / 0x0C0E1C · 필드 단독 추출 미확인 |
| **배터리 전류**<br>A | CAN 후보<br>`0x549` | `B1+B0`<br>8 B | `BAT11.BAT_SNSR_I` | x × 0.01 − 327<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L822 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 77 · RAM 시작 STDGEN5 0x40011C48 / DAUDIOPLUS 0x40011ADC · 0x8BC7 하위 0x07 표 0x0C2C2C / 0x0C0E1C · 필드 단독 추출 미확인 |
| **배터리 전압**<br>V | CAN 후보<br>`0x549` | `B4[5:0]+B3`<br>8 B | `BAT11.BAT_SNSR_V` | x × 0.001 + 6<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L824 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 77 · RAM 시작 STDGEN5 0x40011C48 / DAUDIOPLUS 0x40011ADC · 0x8BC7 하위 0x07 표 0x0C2C2C / 0x0C0E1C · 필드 단독 추출 미확인 |
| **스타터 릴레이**<br>코드 | CAN 후보<br>`0x541` | `B5[4]`<br>8 B | `CGW1.CF_Gway_StarterRlyState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L941 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **시동 IGN1**<br>코드 | CAN 후보<br>`0x541` | `B7[2]`<br>8 B | `CGW1.CF_Gway_Ign1` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L952 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **시동 IGN2**<br>코드 | CAN 후보<br>`0x541` | `B7[3]`<br>8 B | `CGW1.CF_Gway_Ign2` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L953 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **시동 스위치**<br>코드 | CAN 후보<br>`0x541` | `B0[2:0]`<br>8 B | `CGW1.CF_Gway_IGNSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L913 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **엔진 제어기 시동 키**<br>코드 | CAN 후보<br>`0x316` | `B0[0]`<br>8 B | `EMS11.SWI_IGK` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1242 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 137 · RAM 시작 STDGEN5 0x40011CF4 / DAUDIOPLUS 0x40011B88 · 0x8BC7 하위 0x20 표 0x0C2CF4 / 0x0C0EE4 · 필드 단독 추출 미확인 |

## 센서

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 실내 온도**<br>온도 코드 | CAN 후보<br>`0x044` | `B5`<br>8 B | `DATC11.CF_Datc_IncarTemp` | x × 0.5 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L875 · 5/5 ID·길이 일치 · 수신표 슬롯 164 · RAM 시작 STDGEN5 0x40011CC4 / DAUDIOPLUS 0x40011B58 · 0x8BC7 하위 0x19 표 0x0C2CBC / 0x0C0EAC · 필드 단독 추출 미확인 |
| **빗물 센서 상태**<br>코드 | CAN 후보<br>`0x541` | `B3[6:4]`<br>8 B | `CGW1.CF_Gway_RainSnsState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L929 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **외기 온도**<br>°C | CAN 후보<br>`0x044` | `B3`<br>8 B | `DATC11.CR_Datc_OutTempC` | x × 0.5 − 41<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L873 · 5/5 ID·길이 일치 · 필드명 기준. DBC 단위 표기 deg · 수신표 슬롯 164 · RAM 시작 STDGEN5 0x40011CC4 / DAUDIOPLUS 0x40011B58 · 0x8BC7 하위 0x19 표 0x0C2CBC / 0x0C0EAC · 필드 단독 추출 미확인 |

## 엔진

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **DCT 계기판 회전수**<br>코드 | CAN 후보<br>`0x162` | `B2[6:0]+B1[7:2]`<br>3 B | `TCU_DCT13.Cluster_Engine_RPM` | x × 0.9766<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L605 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · DCT 사양별 전송과 단위 미확인 · 수신표 슬롯 154 · RAM 시작 STDGEN5 0x40011EE6 / DAUDIOPLUS 0x40011D7A · 0x8BC7 하위 0x62 표 0x0C2F04 / 0x0C10F4 · 필드 단독 추출 미확인 |
| **DCT 계기판 회전수 플래그**<br>코드 | CAN 후보<br>`0x162` | `B2[7]`<br>3 B | `TCU_DCT13.Cluster_Engine_RPM_Flag` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L606 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · DCT 사양별 전송과 단위 미확인 · 수신표 슬롯 154 · RAM 시작 STDGEN5 0x40011EE6 / DAUDIOPLUS 0x40011D7A · 0x8BC7 하위 0x62 표 0x0C2F04 / 0x0C10F4 · 내부 0x1A9 읽기 0x0AC59E / 0x0AA790 |
| **ISG 보조 상태**<br>코드 | CAN 후보<br>`0x18F` | `B7[7:6]`<br>8 B | `EMS_H12.CF_Ems_IsgStat2` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L302 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · DBC 배율과 범위가 어긋나 원시 코드로 유지 · 수신표 슬롯 151 · RAM 시작 STDGEN5 0x40011D4C / DAUDIOPLUS 0x40011BE0 · 0x8BC7 하위 0x2B 표 0x0C2D4C / 0x0C0F3C · 내부 0x1A6 읽기 0x0AC578 / 0x0AA76A |
| **ISG 상태**<br>코드 | CAN 후보<br>`0x18F` | `B4[5:3]`<br>8 B | `EMS_H12.CF_Ems_IsgStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L287 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 151 · RAM 시작 STDGEN5 0x40011D4C / DAUDIOPLUS 0x40011BE0 · 0x8BC7 하위 0x2B 표 0x0C2D4C / 0x0C0F3C · 필드 단독 추출 미확인 |
| **목표 공회전 회전수**<br>rpm | CAN 후보<br>`0x18F` | `B5`<br>8 B | `EMS_H12.R_NEngIdlTgC` | x × 10<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L290 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 151 · RAM 시작 STDGEN5 0x40011D4C / DAUDIOPLUS 0x40011BE0 · 0x8BC7 하위 0x2B 표 0x0C2D4C / 0x0C0F3C · 필드 단독 추출 미확인 |
| **엔진 상태 코드**<br>코드 | CAN 후보<br>`0x260` | `B3[6:4]`<br>8 B | `EMS16.ENG_STAT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L621 · 5/5 ID·길이 일치 · 수신표 슬롯 141 · RAM 시작 STDGEN5 0x40011D14 / DAUDIOPLUS 0x40011BA8 · 0x8BC7 하위 0x24 표 0x0C2D14 / 0x0C0F04 · 필드 단독 추출 미확인 |
| **엔진 온도**<br>온도 코드 | CAN 후보<br>`0x329` | `B1`<br>8 B | `EMS12.TEMP_ENG` | x × 0.75 − 48<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1064 · 5/5 ID·길이 일치 · 엔진 온도. 센서 위치와 실제 단위 확인 전 · 수신표 슬롯 136 · RAM 시작 STDGEN5 0x40011F60 / DAUDIOPLUS 0x40011DF4 · 0x8BC7 하위 0x73 표 0x0C2F8C / 0x0C117C · 필드 단독 추출 미확인 |
| **엔진 정상 가동 신호**<br>코드 | CAN 후보<br>`0x18F` | `B7[5]`<br>8 B | `EMS_H12.CF_Ems_EngRunNorm` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L301 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 151 · RAM 시작 STDGEN5 0x40011D4C / DAUDIOPLUS 0x40011BE0 · 0x8BC7 하위 0x2B 표 0x0C2D4C / 0x0C0F3C · 필드 단독 추출 미확인 |
| **엔진 회전수**<br>rpm | CAN 후보<br>`0x316` | `B3+B2`<br>8 B | `EMS11.N` | x × 0.25<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1250 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 137 · RAM 시작 STDGEN5 0x40011CF4 / DAUDIOPLUS 0x40011B88 · 0x8BC7 하위 0x20 표 0x0C2CF4 / 0x0C0EE4 · 필드 단독 추출 미확인 |
| **엔진 회전수 N_32**<br>rpm | CAN 후보<br>`0x280` | `B4`<br>8 B | `EMS13.N_32` | x × 32<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L481 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 139 · RAM 시작 STDGEN5 0x40011CFC / DAUDIOPLUS 0x40011B90 · 0x8BC7 하위 0x21 표 0x0C2CFC / 0x0C0EEC · 필드 단독 추출 미확인 |
| **엔진 회전수 플래그**<br>코드 | CAN 후보<br>`0x316` | `B0[1]`<br>8 B | `EMS11.F_N_ENG` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1243 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 137 · RAM 시작 STDGEN5 0x40011CF4 / DAUDIOPLUS 0x40011B88 · 0x8BC7 하위 0x20 표 0x0C2CF4 / 0x0C0EE4 · 필드 단독 추출 미확인 |
| **오일 온도**<br>온도 코드 | CAN 후보<br>`0x492` | `B4`<br>8 B | `EMS19.CR_Ems_EngOilTemp` | x × 0.75 − 40<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L242 · 5/5 ID·길이 일치 · 엔진 오일. 실제 단위 확인 전 · 수신표 슬롯 111 · RAM 시작 STDGEN5 0x40011D24 / DAUDIOPLUS 0x40011BB8 · 0x8BC7 하위 0x26 표 0x0C2D24 / 0x0C0F14 · 필드 단독 추출 미확인 |

## 트립

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **계기판 연료 표시**<br>코드 | CAN 후보<br>`0x50C` | `B2[6:2]`<br>8 B | `CLU13.CF_Clu_FuelDispLvl` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1362 · 5/5 ID·길이 일치 · 수신표 슬롯 94 · RAM 시작 STDGEN5 0x40011C92 / DAUDIOPLUS 0x40011B26 · 0x8BC7 하위 0x12 표 0x0C2C84 / 0x0C0E74 · 필드 단독 추출 미확인 |
| **누적 거리**<br>km | CAN 후보<br>`0x5B0` | `B2+B1+B0`<br>4 B | `CLU12.CF_Clu_Odometer` | x × 0.1<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L149 · 5/5 ID·길이 일치 · DBC 상한 1677721.4 km. 0xFFFFFF는 범위 밖 · 수신표 슬롯 57 · RAM 시작 STDGEN5 0x40011C8E / DAUDIOPLUS 0x40011B22 · 0x8BC7 하위 0x11 표 0x0C2C7C / 0x0C0E6C · 필드 단독 추출 미확인 |
| **연료 부족 경고**<br>코드 | CAN 후보<br>`0x50C` | `B0[1:0]`<br>8 B | `CLU13.CF_Clu_LowfuelWarn` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1356 · 5/5 ID·길이 일치 · 수신표 슬롯 94 · RAM 시작 STDGEN5 0x40011C92 / DAUDIOPLUS 0x40011B26 · 0x8BC7 하위 0x12 표 0x0C2C84 / 0x0C0E74 · 필드 단독 추출 미확인 |
| **주행 가능 거리**<br>코드 | CAN 후보<br>`0x50C` | `B4[1:0]+B3`<br>8 B | `CLU13.CF_Clu_DTE` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1364 · 5/5 ID·길이 일치 · 수신표 슬롯 94 · RAM 시작 STDGEN5 0x40011C92 / DAUDIOPLUS 0x40011B26 · 0x8BC7 하위 0x12 표 0x0C2C84 / 0x0C0E74 · 필드 단독 추출 미확인 |
| **트립 단위**<br>코드 | CAN 후보<br>`0x50C` | `B4[3:2]`<br>8 B | `CLU13.CF_Clu_TripUnit` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1365 · 5/5 ID·길이 일치 · 수신표 슬롯 94 · RAM 시작 STDGEN5 0x40011C92 / DAUDIOPLUS 0x40011B26 · 0x8BC7 하위 0x12 표 0x0C2C84 / 0x0C0E74 · 필드 단독 추출 미확인 |

## 차체

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 경고등**<br>코드 | CAN 후보<br>`0x507` | `B0[0]`<br>4 B | `TCS15.ABS_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1381 · 5/5 ID·길이 일치 · 수신표 슬롯 96 · RAM 시작 STDGEN5 0x40011EC4 / DAUDIOPLUS 0x40011D58 · 0x8BC7 하위 0x5D 표 0x0C2EDC / 0x0C10CC · 필드 단독 추출 미확인 |
| **ACU SAB 상태**<br>코드 | CAN 후보<br>`0x5A0` | `B4[5:4]`<br>8 B | `ACU11.CF_Acu_ExtOfSab` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L173 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 59 · RAM 시작 STDGEN5 0x40011C12 / DAUDIOPLUS 0x40011AA6 · 0x8BC7 하위 0x77 표 0x0C2FAC / 0x0C119C · 내부 0x147 읽기 0x0AC09C / 0x0AA28E |
| **ACU SWL 표시**<br>코드 | CAN 후보<br>`0x5A0` | `B4[1:0]`<br>8 B | `ACU11.CF_SWL_Ind` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L171 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 59 · RAM 시작 STDGEN5 0x40011C12 / DAUDIOPLUS 0x40011AA6 · 0x8BC7 하위 0x77 표 0x0C2FAC / 0x0C119C · 내부 0x145 읽기 0x0AC080 / 0x0AA272 |
| **ACU 고장 상태**<br>코드 | CAN 후보<br>`0x5A0` | `B4[3:2]`<br>8 B | `ACU11.CF_Acu_FltStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L172 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 59 · RAM 시작 STDGEN5 0x40011C12 / DAUDIOPLUS 0x40011AA6 · 0x8BC7 하위 0x77 표 0x0C2FAC / 0x0C119C · 내부 0x146 읽기 0x0AC08E / 0x0AA280 |
| **ACU 고장 수**<br>코드 | CAN 후보<br>`0x5A0` | `B7`<br>8 B | `ACU11.CF_Acu_NumOfFlt` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L175 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 59 · RAM 시작 STDGEN5 0x40011C12 / DAUDIOPLUS 0x40011AA6 · 0x8BC7 하위 0x77 표 0x0C2FAC / 0x0C119C · 내부 0x149 읽기 0x0AC0AE / 0x0AA2A0 |
| **ACU 진단 코드**<br>코드 | CAN 후보<br>`0x5A0` | `B6+B5`<br>8 B | `ACU11.CF_Acu_Dtc` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L174 · 공개 IG 목록 0/5 · 마이컴 기준 후보 · 수신표 슬롯 59 · RAM 시작 STDGEN5 0x40011C12 / DAUDIOPLUS 0x40011AA6 · 0x8BC7 하위 0x77 표 0x0C2FAC / 0x0C119C · 내부 0x148 읽기 0x0A4D4A / 0x0A2F3C |
| **AEB 장착 코드**<br>코드 | CAN 후보<br>`0x394` | `B7[7]`<br>8 B | `TCS13.AEB_EQUIP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L214 · 5/5 ID·길이 일치 · 수신표 슬롯 122 · RAM 시작 STDGEN5 0x40011EBC / DAUDIOPLUS 0x40011D50 · 0x8BC7 하위 0x5C 표 0x0C2ED4 / 0x0C10C4 · 내부 0x189 읽기 0x0AC400 / 0x0AA5F2 |
| **TCS OFF 표시**<br>코드 | CAN 후보<br>`0x507` | `B0[2:1]`<br>4 B | `TCS15.TCS_OFF_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1382 · 5/5 ID·길이 일치 · 수신표 슬롯 96 · RAM 시작 STDGEN5 0x40011EC4 / DAUDIOPLUS 0x40011D58 · 0x8BC7 하위 0x5D 표 0x0C2EDC / 0x0C10CC · 필드 단독 추출 미확인 |
| **계기판 밝기**<br>코드 | CAN 후보<br>`0x4F1` | `B2[7:3]`<br>4 B | `CLU11.CF_Clu_RheostatLevel` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L107 · 5/5 ID·길이 일치 · 수신표 슬롯 102 · RAM 시작 STDGEN5 0x40011C8A / DAUDIOPLUS 0x40011B1E · 0x8BC7 하위 0x10 표 0x0C2C74 / 0x0C0E64 · 필드 단독 추출 미확인 |
| **동승석 문**<br>코드 | CAN 후보<br>`0x541` | `B4[3]`<br>8 B | `CGW1.CF_Gway_AstDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L933 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **동승석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[7:6]`<br>8 B | `CGW1.CF_Gway_AstSeatBeltSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L920 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **동승석 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[3]`<br>8 B | `CGW4.CF_Gway_AstWdwStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L659 · 5/5 ID·길이 일치 · 수신표 슬롯 72 · RAM 시작 STDGEN5 0x40011C6A / DAUDIOPLUS 0x40011AFE · 0x8BC7 하위 0x0C 표 0x0C2C54 / 0x0C0E44 · 필드 단독 추출 미확인 |
| **뒤 오른쪽 문**<br>코드 | CAN 후보<br>`0x553` | `B2[7]`<br>8 B | `CGW2.CF_Gway_RRDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L735 · 5/5 ID·길이 일치 · 수신표 슬롯 75 · RAM 시작 STDGEN5 0x40011C5A / DAUDIOPLUS 0x40011AEE · 0x8BC7 하위 0x0A 표 0x0C2C44 / 0x0C0E34 · 필드 단독 추출 미확인 |
| **뒤 오른쪽 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[2]`<br>8 B | `CGW4.CF_Gway_RRWdwState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L658 · 5/5 ID·길이 일치 · 수신표 슬롯 72 · RAM 시작 STDGEN5 0x40011C6A / DAUDIOPLUS 0x40011AFE · 0x8BC7 하위 0x0C 표 0x0C2C54 / 0x0C0E44 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 문**<br>코드 | CAN 후보<br>`0x553` | `B3[0]`<br>8 B | `CGW2.CF_Gway_RLDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L736 · 5/5 ID·길이 일치 · 수신표 슬롯 75 · RAM 시작 STDGEN5 0x40011C5A / DAUDIOPLUS 0x40011AEE · 0x8BC7 하위 0x0A 표 0x0C2C44 / 0x0C0E34 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[1]`<br>8 B | `CGW4.CF_Gway_RLWdwState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L657 · 5/5 ID·길이 일치 · 수신표 슬롯 72 · RAM 시작 STDGEN5 0x40011C6A / DAUDIOPLUS 0x40011AFE · 0x8BC7 하위 0x0C 표 0x0C2C54 / 0x0C0E44 · 필드 단독 추출 미확인 |
| **문 열림 조건**<br>0 또는 1 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B15`<br>25 B | `문 열림 상태 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x059432`<br>상태 워드 비트 11. 정지·대기 분기와 주기 갱신에서 기록 |
| **문 열림 조건**<br>0 또는 1 | 마이컴 DAUDIOPLUS<br>`0xC40C` | `B3`<br>17 B | `문 열림 입력 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x048B2A`<br>0x15D B0[2] 직접 복사. 어느 좌석의 문인지는 미확인 |
| **문 열림 조건**<br>0 또는 1 | 마이컴 STDGEN5<br>`0x813D` | `B15`<br>25 B | `문 열림 상태 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x0595EE`<br>상태 워드 비트 11. 정지·대기 분기와 주기 갱신에서 기록 |
| **문 열림 조건**<br>0 또는 1 | 마이컴 STDGEN5<br>`0xC40C` | `B3`<br>17 B | `문 열림 입력 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x048B2A`<br>0x15D B0[2] 직접 복사. 어느 좌석의 문인지는 미확인 |
| **문 잠금 해제 관련 표시**<br>0 또는 1 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B14`<br>25 B | `복합 이벤트 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x05942E`<br>잠금 해제 외 조건도 같은 비트를 설정. 현재 잠금 여부는 미확인 |
| **문 잠금 해제 관련 표시**<br>0 또는 1 | 마이컴 STDGEN5<br>`0x813D` | `B14`<br>25 B | `복합 이벤트 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x0595EA`<br>잠금 해제 외 조건도 같은 비트를 설정. 현재 잠금 여부는 미확인 |
| **비상등 스위치**<br>코드 | CAN 후보<br>`0x541` | `B4[2:1]`<br>8 B | `CGW1.CF_Gway_HazardSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L932 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **상향등**<br>코드 | CAN 후보<br>`0x541` | `B4[0]`<br>8 B | `CGW1.CF_Gway_HeadLampHigh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L931 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **스티어링 휠 열선**<br>코드 | CAN 후보<br>`0x559` | `B0[4]`<br>8 B | `CGW4.CF_Gway_StrgWhlHeatedState` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L652 · 5/5 ID·길이 일치 · 수신표 슬롯 72 · RAM 시작 STDGEN5 0x40011C6A / DAUDIOPLUS 0x40011AFE · 0x8BC7 하위 0x0C 표 0x0C2C54 / 0x0C0E44 · 필드 단독 추출 미확인 |
| **오토 홀드**<br>코드 | CAN 후보<br>`0x507` | `B3[7:5]`<br>4 B | `TCS15.AVH_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L1391 · 5/5 ID·길이 일치 · 수신표 슬롯 96 · RAM 시작 STDGEN5 0x40011EC4 / DAUDIOPLUS 0x40011D58 · 0x8BC7 하위 0x5D 표 0x0C2EDC / 0x0C10CC · 내부 0x16E 읽기 0x0AC28A / 0x0AA47C |
| **우측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B7[7:6]`<br>8 B | `CGW1.CF_Gway_TurnSigRh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L955 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 내부 0x15F 읽기 0x0AC1C2 / 0x0AA3B4 |
| **운전석 문**<br>코드 | CAN 후보<br>`0x541` | `B1[1:0]`<br>8 B | `CGW1.CF_Gway_DrvDrSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L917 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **운전석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[3:2]`<br>8 B | `CGW1.CF_Gway_DrvSeatBeltSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L918 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **운전석 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[0]`<br>8 B | `CGW4.CF_Gway_DrvWdwStat` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L656 · 5/5 ID·길이 일치 · 수신표 슬롯 72 · RAM 시작 STDGEN5 0x40011C6A / DAUDIOPLUS 0x40011AFE · 0x8BC7 하위 0x0C 표 0x0C2C54 / 0x0C0E44 · 필드 단독 추출 미확인 |
| **자동 와이퍼 스위치**<br>코드 | CAN 후보<br>`0x541` | `B3[3]`<br>8 B | `CGW1.CF_Gway_WiperAutoSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L928 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **제동등**<br>코드 | CAN 후보<br>`0x394` | `B1[3]`<br>8 B | `TCS13.BrakeLight` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L191 · 5/5 ID·길이 일치 · 수신표 슬롯 122 · RAM 시작 STDGEN5 0x40011EBC / DAUDIOPLUS 0x40011D50 · 0x8BC7 하위 0x5C 표 0x0C2ED4 / 0x0C10C4 · 필드 단독 추출 미확인 |
| **조명 펄스 보정값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B3+B4`<br>25 B | `채널 4 · PULSE DUTY` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x0593F2`<br>입력 0이면 0, 나머지는 5를 더한 값. 밝기 단계와 구분 |
| **조명 펄스 보정값**<br>코드 | 마이컴 STDGEN5<br>`0x813D` | `B3+B4`<br>25 B | `채널 4 · PULSE DUTY` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x0595AE`<br>입력 0이면 0, 나머지는 5를 더한 값. 밝기 단계와 구분 |
| **좌측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B2[4:3]`<br>8 B | `CGW1.CF_Gway_TurnSigLh` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L923 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x394` | `B6[5]`<br>8 B | `TCS13.PBRAKE_ACT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L206 · 5/5 ID·길이 일치 · 작동 상태 · 수신표 슬롯 122 · RAM 시작 STDGEN5 0x40011EBC / DAUDIOPLUS 0x40011D50 · 0x8BC7 하위 0x5C 표 0x0C2ED4 / 0x0C10C4 · 필드 단독 추출 미확인 |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x541` | `B7[5:4]`<br>8 B | `CGW1.CF_Gway_ParkBrakeSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L954 · 5/5 ID·길이 일치 · 스위치 입력 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **트렁크 스위치**<br>코드 | CAN 후보<br>`0x541` | `B1[5:4]`<br>8 B | `CGW1.CF_Gway_TrunkTgSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L919 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **하향등**<br>코드 | CAN 후보<br>`0x541` | `B3[7]`<br>8 B | `CGW1.CF_Gway_HeadLampLow` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L930 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |
| **후드 스위치**<br>코드 | CAN 후보<br>`0x541` | `B2[2:1]`<br>8 B | `CGW1.CF_Gway_HoodSw` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L922 · 5/5 ID·길이 일치 · 수신표 슬롯 81 · RAM 시작 STDGEN5 0x40011C52 / DAUDIOPLUS 0x40011AE6 · 0x8BC7 하위 0x09 표 0x0C2C3C / 0x0C0E2C · 필드 단독 추출 미확인 |

## 바퀴

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **TPMS 경고 코드**<br>코드 | CAN 후보<br>`0x593` | `B0[1:0]`<br>6 B | `TPMS11.TPMS_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L217 · 5/5 ID·길이 일치 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **공기압 단위**<br>코드 | CAN 후보<br>`0x593` | `B1[4:3]`<br>6 B | `TPMS11.UNIT` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L224 · 5/5 ID·길이 일치 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **뒤 오른쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B5`<br>6 B | `TPMS11.PRESSURE_RR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L228 · 5/5 ID·길이 일치 · 단위 코드와 실측 압력 대조 필요 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 내부 0x14B 읽기 0x0AC0C6 / 0x0AA2B8 |
| **뒤 오른쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[7]`<br>6 B | `TPMS11.POS_RR_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L222 · 5/5 ID·길이 일치 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **뒤 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B7[5:0]+B6`<br>8 B | `WHL_SPD11.WHL_SPD_RR` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L358 · 5/5 ID·길이 일치 · 네 바퀴별 값. 계기판 속도와 구분 · 수신표 슬롯 129 · RAM 시작 STDGEN5 0x40011F38 / DAUDIOPLUS 0x40011DCC · 0x8BC7 하위 0x6E 표 0x0C2F64 / 0x0C1154 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B4`<br>6 B | `TPMS11.PRESSURE_RL` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L227 · 5/5 ID·길이 일치 · 단위 코드와 실측 압력 대조 필요 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[6]`<br>6 B | `TPMS11.POS_RL_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L221 · 5/5 ID·길이 일치 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **뒤 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B5[5:0]+B4`<br>8 B | `WHL_SPD11.WHL_SPD_RL` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L357 · 5/5 ID·길이 일치 · 네 바퀴별 값. 계기판 속도와 구분 · 수신표 슬롯 129 · RAM 시작 STDGEN5 0x40011F38 / DAUDIOPLUS 0x40011DCC · 0x8BC7 하위 0x6E 표 0x0C2F64 / 0x0C1154 · 필드 단독 추출 미확인 |
| **앞 오른쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B3`<br>6 B | `TPMS11.PRESSURE_FR` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L226 · 5/5 ID·길이 일치 · 단위 코드와 실측 압력 대조 필요 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **앞 오른쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[5]`<br>6 B | `TPMS11.POS_FR_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L220 · 5/5 ID·길이 일치 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **앞 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B3[5:0]+B2`<br>8 B | `WHL_SPD11.WHL_SPD_FR` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L356 · 5/5 ID·길이 일치 · 네 바퀴별 값. 계기판 속도와 구분 · 수신표 슬롯 129 · RAM 시작 STDGEN5 0x40011F38 / DAUDIOPLUS 0x40011DCC · 0x8BC7 하위 0x6E 표 0x0C2F64 / 0x0C1154 · 필드 단독 추출 미확인 |
| **앞 왼쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B2`<br>6 B | `TPMS11.PRESSURE_FL` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L225 · 5/5 ID·길이 일치 · 단위 코드와 실측 압력 대조 필요 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **앞 왼쪽 공기압 경고**<br>코드 | CAN 후보<br>`0x593` | `B0[4]`<br>6 B | `TPMS11.POS_FL_W_LAMP` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L219 · 5/5 ID·길이 일치 · 수신표 슬롯 61 · RAM 시작 STDGEN5 0x40011F02 / DAUDIOPLUS 0x40011D96 · 0x8BC7 하위 0x66 표 0x0C2F24 / 0x0C1114 · 필드 단독 추출 미확인 |
| **앞 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B1[5:0]+B0`<br>8 B | `WHL_SPD11.WHL_SPD_FL` | x × 0.03125<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L355 · 5/5 ID·길이 일치 · 네 바퀴별 값. 계기판 속도와 구분 · 수신표 슬롯 129 · RAM 시작 STDGEN5 0x40011F38 / DAUDIOPLUS 0x40011DCC · 0x8BC7 하위 0x6E 표 0x0C2F64 / 0x0C1154 · 필드 단독 추출 미확인 |

## 공조

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 표시 단위**<br>코드 | CAN 후보<br>`0x043` | `B0[1:0]`<br>8 B | `DATC13.CF_Datc_TempDispUnit` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L878 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
| **내기 순환**<br>코드 | CAN 후보<br>`0x043` | `B1[3:2]`<br>8 B | `DATC13.CF_Datc_IntakeDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L882 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
| **앞유리 성에 제거**<br>코드 | CAN 후보<br>`0x043` | `B1[7:6]`<br>8 B | `DATC13.CF_Datc_FrDefLed` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L884 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
| **에어컨**<br>코드 | CAN 후보<br>`0x043` | `B2[7:6]`<br>8 B | `DATC13.CF_Datc_AcDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L888 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
| **자동 공조**<br>코드 | CAN 후보<br>`0x043` | `B1[5:4]`<br>8 B | `DATC13.CF_Datc_AutoDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L883 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
| **좌우 독립**<br>코드 | CAN 후보<br>`0x043` | `B3[7:6]`<br>8 B | `DATC13.CF_Datc_DualDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L891 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
| **주 송풍**<br>코드 | CAN 후보<br>`0x043` | `B7[7:4]`<br>8 B | `DATC13.CF_Datc_FrontBlwDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L901 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 내부 0x1B4 읽기 0x0AC628 / 0x0AA81A |
| **후석 송풍**<br>코드 | CAN 후보<br>`0x043` | `B6[7:4]`<br>8 B | `DATC13.CF_Datc_RearBlwDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L899 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
| **후석 자동**<br>코드 | CAN 후보<br>`0x043` | `B5[1:0]`<br>8 B | `DATC13.CF_Datc_RearAutoDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L894 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |

## 좌석·공기

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공기질 센서 표시**<br>코드 | CAN 후보<br>`0x043` | `B2[5:4]`<br>8 B | `DATC13.CF_Datc_AqsDisp` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L887 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
| **이온 클린**<br>코드 | CAN 후보<br>`0x043` | `B0[7:6]`<br>8 B | `DATC13.CF_Datc_IonClean` | x<br>실차 의미·배율·무효값 및 내비 수신 미확인 | 미연동<br>OPKR DBC L880 · 5/5 ID·길이 일치 · 공조 표시 · 수신표 슬롯 165 · RAM 시작 STDGEN5 0x40011CD4 / DAUDIOPLUS 0x40011B68 · 0x8BC7 하위 0x1B 표 0x0C2CCC / 0x0C0EBC · 필드 단독 추출 미확인 |
