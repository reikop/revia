<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 현대 싼타페 TM · 2018 · 5세대 블루링크

[차량 비교](README.md) · [전체 근거](evidence/santafe-tm-2018/README.md) · [CSV](santafe-tm-2018.csv)

국내 TMAS.S5AMC.KR 배포본의 두 마이컴에서 메시지 4종의 필드 8개를 확인했다. CAN 후보는 수신표와 공개 DBC의 ID와 길이를 대조했다. 참고한 TM 목록의 연식은 2019~2020이다. 실차와 내비 수신은 미확인이다.

CAN 후보의 주소는 공개 자료의 차량 CAN ID입니다. 마이컴은 파일별 메시지 조립 위치입니다. 데이터 길이에서 헤더 8 B와 끝 1 B를 제외했습니다. MICO는 첫 데이터 조각을 쓰는 명령의 파일 위치입니다. B0이 첫 바이트이며 대괄호는 비트입니다. 여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. 파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.

## 주행

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 작동**<br>코드 | CAN 후보<br>`0x153` | `B1[2]`<br>8 B | `TCS11.ABS_ACT` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L770 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 140 · RAM 시작 STDGEN5 0x40011E6C / DAUDIOPLUS 0x40011D04 |
| **가속 페달**<br>% | CAN 후보<br>`0x329` | `B6`<br>8 B | `EMS12.PV_AV_CAN` | x × 0.3906<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1076 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 121 · RAM 시작 STDGEN5 0x40011F1C / DAUDIOPLUS 0x40011DB4 |
| **계기판 속도 소수부**<br>코드 | CAN 후보<br>`0x4F1` | `B0[7:6]`<br>4 B | `CLU11.CF_Clu_VanzDecimal` | x × 0.125<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L103 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 89 · RAM 시작 STDGEN5 0x40011C46 / DAUDIOPLUS 0x40011ADE · 속도와 별도 필드 |
| **변속 레버**<br>위치 | CAN 후보<br>`0x52A` | `B1[4:1]`<br>8 B | `CLU15.CF_Clu_Gear` | 1 P · 2 R · 4 N · 8 D<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1031 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 74 · RAM 시작 STDGEN5 0x40011C5E / DAUDIOPLUS 0x40011AF6 · 계기판 표시 후보. 공개 TM 코드가 이용하는 LVR12 경로는 수신표에서 미확인 |
| **브레이크 압력**<br>bar | CAN 후보<br>`0x220` | `B4[5:0]+B3[7:2]`<br>8 B | `ESP12.CYL_PRES` | x × 0.1<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1227 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 134 · RAM 시작 STDGEN5 0x40011D2E / DAUDIOPLUS 0x40011BC6 · 상태·진단 비트를 별도 확인 |
| **속도 단위**<br>단위 | CAN 후보<br>`0x4F1` | `B2[1]`<br>4 B | `CLU11.CF_Clu_SPEED_UNIT` | 0 km/h · 1 mph<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L105 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 89 · RAM 시작 STDGEN5 0x40011C46 / DAUDIOPLUS 0x40011ADE · OPKR 해석 |
| **스로틀**<br>% | CAN 후보<br>`0x329` | `B5`<br>8 B | `EMS12.TPS` | x × 0.4694836 − 15.0234742<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1075 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 121 · RAM 시작 STDGEN5 0x40011F1C / DAUDIOPLUS 0x40011DB4 |
| **액티브 ECO**<br>코드 | CAN 후보<br>`0x50C` | `B4[7]`<br>8 B | `CLU13.CF_Clu_ActiveEcoSW` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1367 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 81 · RAM 시작 STDGEN5 0x40011C4E / DAUDIOPLUS 0x40011AE6 · 스위치 코드 |
| **요레이트**<br>코드 | CAN 후보<br>`0x220` | `B6[4:0]+B5`<br>8 B | `ESP12.YAW_RATE` | x × 0.01 − 40.95<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1230 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 134 · RAM 시작 STDGEN5 0x40011D2E / DAUDIOPLUS 0x40011BC6 · 상태·진단 비트를 별도 확인 |
| **운전자 제동**<br>코드 | CAN 후보<br>`0x394` | `B6[7]`<br>8 B | `TCS13.DriverBraking` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L208 · TM 참고 목록 7/9 · 국내 마이컴 슬롯 108 · RAM 시작 STDGEN5 0x40011E78 / DAUDIOPLUS 0x40011D10 |
| **정차 상태**<br>코드 | CAN 후보<br>`0x394` | `B5[7]`<br>8 B | `TCS13.StandStill` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L203 · TM 참고 목록 7/9 · 국내 마이컴 슬롯 108 · RAM 시작 STDGEN5 0x40011E78 / DAUDIOPLUS 0x40011D10 |
| **종가속**<br>m/s² | CAN 후보<br>`0x220` | `B2+B1[7:5]`<br>8 B | `ESP12.LONG_ACCEL` | x × 0.01 − 10.23<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1224 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 134 · RAM 시작 STDGEN5 0x40011D2E / DAUDIOPLUS 0x40011BC6 · 상태·진단 비트를 별도 확인 |
| **주행 모드 스위치**<br>코드 | CAN 후보<br>`0x50C` | `B2[1:0]`<br>8 B | `CLU13.CF_Clu_DrivingModeSwi` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1361 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 81 · RAM 시작 STDGEN5 0x40011C4E / DAUDIOPLUS 0x40011AE6 · 선택된 주행 모드와 구분 |
| **차량 속도**<br>km/h 또는 mph | CAN 후보<br>`0x4F1` | `B2[0]+B1`<br>4 B | `CLU11.CF_Clu_Vanz` | x × 0.5<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L104 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 89 · RAM 시작 STDGEN5 0x40011C46 / DAUDIOPLUS 0x40011ADE · 단위 비트를 함께 확인. 소수부 합산 보류 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x8131` | `B0+B1`<br>2 B | `채널 3 · 변경 시` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x056530`<br>이전 값과 다를 때 조립. 차속 후보로 단위와 배율은 실차 대조 전 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B6+B7`<br>25 B | `채널 3 · 주기 상태` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057A3A`<br>0x8131과 같은 16비트 값. CAN 계기판 속도와 별도 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 STDGEN5<br>`0x8131` | `B0+B1`<br>2 B | `채널 3 · 변경 시` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x0566A8`<br>이전 값과 다를 때 조립. 차속 후보로 단위와 배율은 실차 대조 전 |
| **채널 3 펄스 환산값**<br>코드 | 마이컴 STDGEN5<br>`0x813D` | `B6+B7`<br>25 B | `채널 3 · 주기 상태` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057BFC`<br>0x8131과 같은 16비트 값. CAN 계기판 속도와 별도 |
| **횡가속**<br>m/s² | CAN 후보<br>`0x220` | `B1[2:0]+B0`<br>8 B | `ESP12.LAT_ACCEL` | x × 0.01 − 10.23<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1221 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 134 · RAM 시작 STDGEN5 0x40011D2E / DAUDIOPLUS 0x40011BC6 · 상태·진단 비트를 별도 확인 |

## 전원

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ACC**<br>상태 | 마이컴 DAUDIOPLUS<br>`0x8133` | `B0`<br>1 B | `ACC 상태 변경` | 1 꺼짐 · 2 켜짐<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x054EFA`<br>ACC 모드 조건. 엔진 가동과 IGN1·IGN2는 별도 |
| **ACC**<br>상태 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B0`<br>25 B | `ACC 주기 상태` | 0 꺼짐 · 1 켜짐<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057A20`<br>ACC 모드 조건. 엔진 가동과 IGN1·IGN2는 별도 |
| **ACC**<br>상태 | 마이컴 STDGEN5<br>`0x8133` | `B0`<br>1 B | `ACC 상태 변경` | 1 꺼짐 · 2 켜짐<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x054F9E`<br>ACC 모드 조건. 엔진 가동과 IGN1·IGN2는 별도 |
| **ACC**<br>상태 | 마이컴 STDGEN5<br>`0x813D` | `B0`<br>25 B | `ACC 주기 상태` | 0 꺼짐 · 1 켜짐<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057BE2`<br>ACC 모드 조건. 엔진 가동과 IGN1·IGN2는 별도 |
| **배터리 경고등**<br>코드 | CAN 후보<br>`0x492` | `B5[2]`<br>8 B | `EMS19.BAT_LAMP_STAT` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L244 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 98 · RAM 시작 STDGEN5 0x40011CE0 / DAUDIOPLUS 0x40011B78 · 전압과 잔량은 미확인 |
| **시동 IGN1**<br>코드 | CAN 후보<br>`0x541` | `B7[2]`<br>8 B | `CGW1.CF_Gway_Ign1` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L952 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 · 마이컴에서 확인한 읽기 위치는 B7[7:6]. 이 후보 필드 전달은 미확인 |
| **시동 IGN2**<br>코드 | CAN 후보<br>`0x541` | `B7[3]`<br>8 B | `CGW1.CF_Gway_Ign2` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L953 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 · 마이컴에서 확인한 읽기 위치는 B7[7:6]. 이 후보 필드 전달은 미확인 |
| **시동 스위치**<br>코드 | CAN 후보<br>`0x541` | `B0[2:0]`<br>8 B | `CGW1.CF_Gway_IGNSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L913 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 · 마이컴에서 확인한 읽기 위치는 B1[3:2], B1[7:6], B7[7:6]. 이 후보 필드 전달은 미확인 |

## 센서

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 실내 온도**<br>온도 코드 | CAN 후보<br>`0x044` | `B5`<br>8 B | `DATC11.CF_Datc_IncarTemp` | x × 0.5 − 40<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L875 · TM 참고 목록 1/9 · 국내 마이컴 슬롯 149 · RAM 시작 STDGEN5 0x40011C80 / DAUDIOPLUS 0x40011B18 |
| **빗물 센서 상태**<br>코드 | CAN 후보<br>`0x541` | `B3[6:4]`<br>8 B | `CGW1.CF_Gway_RainSnsState` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L929 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **외기 온도**<br>°C | CAN 후보<br>`0x044` | `B3`<br>8 B | `DATC11.CR_Datc_OutTempC` | x × 0.5 − 41<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L873 · TM 참고 목록 1/9 · 국내 마이컴 슬롯 149 · RAM 시작 STDGEN5 0x40011C80 / DAUDIOPLUS 0x40011B18 · 필드명 기준. DBC 단위 표기 deg |

## 엔진

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **엔진 상태 코드**<br>코드 | CAN 후보<br>`0x260` | `B3[6:4]`<br>8 B | `EMS16.ENG_STAT` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L621 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 126 · RAM 시작 STDGEN5 0x40011CD0 / DAUDIOPLUS 0x40011B68 · 마이컴에서 확인한 읽기 위치는 B7[7:6]. 이 후보 필드 전달은 미확인 |
| **엔진 온도**<br>온도 코드 | CAN 후보<br>`0x329` | `B1`<br>8 B | `EMS12.TEMP_ENG` | x × 0.75 − 48<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1064 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 121 · RAM 시작 STDGEN5 0x40011F1C / DAUDIOPLUS 0x40011DB4 · 엔진 온도. 센서 위치와 실제 단위 확인 전 |
| **엔진 회전수**<br>rpm | CAN 후보<br>`0x316` | `B3+B2`<br>8 B | `EMS11.N` | x × 0.25<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1250 · TM 참고 목록 1/9 · 국내 마이컴 슬롯 122 · RAM 시작 STDGEN5 0x40011CB0 / DAUDIOPLUS 0x40011B48 · 9개 중 한 목록에만 있음. 실차 사용 보류 · 마이컴에서 확인한 읽기 위치는 B7. 이 후보 필드 전달은 미확인 |
| **오일 온도**<br>온도 코드 | CAN 후보<br>`0x492` | `B4`<br>8 B | `EMS19.CR_Ems_EngOilTemp` | x × 0.75 − 40<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L242 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 98 · RAM 시작 STDGEN5 0x40011CE0 / DAUDIOPLUS 0x40011B78 · 엔진 오일. 실제 단위 확인 전 |

## 트립

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **계기판 연료 표시**<br>코드 | CAN 후보<br>`0x50C` | `B2[6:2]`<br>8 B | `CLU13.CF_Clu_FuelDispLvl` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1362 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 81 · RAM 시작 STDGEN5 0x40011C4E / DAUDIOPLUS 0x40011AE6 |
| **누적 거리**<br>km | CAN 후보<br>`0x5B0` | `B2+B1+B0`<br>4 B | `CLU12.CF_Clu_Odometer` | x × 0.1<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L149 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 46 · RAM 시작 STDGEN5 0x40011C4A / DAUDIOPLUS 0x40011AE2 · DBC 상한 1677721.4 km. 0xFFFFFF는 범위 밖 · 마이컴에서 확인한 읽기 위치는 B3. 이 후보 필드 전달은 미확인 |
| **연료 부족 경고**<br>코드 | CAN 후보<br>`0x50C` | `B0[1:0]`<br>8 B | `CLU13.CF_Clu_LowfuelWarn` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1356 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 81 · RAM 시작 STDGEN5 0x40011C4E / DAUDIOPLUS 0x40011AE6 |
| **주행 가능 거리**<br>코드 | CAN 후보<br>`0x50C` | `B4[1:0]+B3`<br>8 B | `CLU13.CF_Clu_DTE` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1364 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 81 · RAM 시작 STDGEN5 0x40011C4E / DAUDIOPLUS 0x40011AE6 |
| **트립 단위**<br>코드 | CAN 후보<br>`0x50C` | `B4[3:2]`<br>8 B | `CLU13.CF_Clu_TripUnit` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1365 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 81 · RAM 시작 STDGEN5 0x40011C4E / DAUDIOPLUS 0x40011AE6 |

## 차체

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 경고등**<br>코드 | CAN 후보<br>`0x507` | `B0[0]`<br>4 B | `TCS15.ABS_W_LAMP` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1381 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 83 · RAM 시작 STDGEN5 0x40011E80 / DAUDIOPLUS 0x40011D18 |
| **TCS OFF 표시**<br>코드 | CAN 후보<br>`0x507` | `B0[2:1]`<br>4 B | `TCS15.TCS_OFF_LAMP` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1382 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 83 · RAM 시작 STDGEN5 0x40011E80 / DAUDIOPLUS 0x40011D18 |
| **계기판 밝기**<br>코드 | CAN 후보<br>`0x4F1` | `B2[7:3]`<br>4 B | `CLU11.CF_Clu_RheostatLevel` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L107 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 89 · RAM 시작 STDGEN5 0x40011C46 / DAUDIOPLUS 0x40011ADE |
| **동승석 문**<br>코드 | CAN 후보<br>`0x541` | `B4[3]`<br>8 B | `CGW1.CF_Gway_AstDrSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L933 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **동승석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[7:6]`<br>8 B | `CGW1.CF_Gway_AstSeatBeltSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L920 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **동승석 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[3]`<br>8 B | `CGW4.CF_Gway_AstWdwStat` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L659 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 59 · RAM 시작 STDGEN5 0x40011C26 / DAUDIOPLUS 0x40011ABE |
| **뒤 오른쪽 문**<br>코드 | CAN 후보<br>`0x553` | `B2[7]`<br>8 B | `CGW2.CF_Gway_RRDrSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L735 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 62 · RAM 시작 STDGEN5 0x40011C16 / DAUDIOPLUS 0x40011AAE |
| **뒤 오른쪽 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[2]`<br>8 B | `CGW4.CF_Gway_RRWdwState` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L658 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 59 · RAM 시작 STDGEN5 0x40011C26 / DAUDIOPLUS 0x40011ABE |
| **뒤 왼쪽 문**<br>코드 | CAN 후보<br>`0x553` | `B3[0]`<br>8 B | `CGW2.CF_Gway_RLDrSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L736 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 62 · RAM 시작 STDGEN5 0x40011C16 / DAUDIOPLUS 0x40011AAE |
| **뒤 왼쪽 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[1]`<br>8 B | `CGW4.CF_Gway_RLWdwState` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L657 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 59 · RAM 시작 STDGEN5 0x40011C26 / DAUDIOPLUS 0x40011ABE |
| **문 열림 조건**<br>0 또는 1 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B15`<br>25 B | `문 열림 상태 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057A72`<br>상태 워드 비트 11. 정지·대기 분기와 주기 갱신에서 기록 |
| **문 열림 조건**<br>코드 | 마이컴 DAUDIOPLUS<br>`0xC40C` | `B3`<br>18 B | `문 열림 입력 코드` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x047F90`<br>0x17F B0[1:0]을 복사. 문 열림 판정은 1일 때만 참 |
| **문 열림 조건**<br>0 또는 1 | 마이컴 STDGEN5<br>`0x813D` | `B15`<br>25 B | `문 열림 상태 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057C34`<br>상태 워드 비트 11. 정지·대기 분기와 주기 갱신에서 기록 |
| **문 열림 조건**<br>코드 | 마이컴 STDGEN5<br>`0xC40C` | `B3`<br>18 B | `문 열림 입력 코드` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x047F90`<br>0x17F B0[1:0]을 복사. 문 열림 판정은 1일 때만 참 |
| **문 잠금 해제 관련 표시**<br>0 또는 1 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B14`<br>25 B | `복합 이벤트 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057A6E`<br>잠금 해제 외 조건도 같은 비트를 설정. 현재 잠금 여부는 미확인 |
| **문 잠금 해제 관련 표시**<br>0 또는 1 | 마이컴 STDGEN5<br>`0x813D` | `B14`<br>25 B | `복합 이벤트 비트` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057C30`<br>잠금 해제 외 조건도 같은 비트를 설정. 현재 잠금 여부는 미확인 |
| **비상등 스위치**<br>코드 | CAN 후보<br>`0x541` | `B4[2:1]`<br>8 B | `CGW1.CF_Gway_HazardSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L932 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **상향등**<br>코드 | CAN 후보<br>`0x541` | `B4[0]`<br>8 B | `CGW1.CF_Gway_HeadLampHigh` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L931 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **스티어링 휠 열선**<br>코드 | CAN 후보<br>`0x559` | `B0[4]`<br>8 B | `CGW4.CF_Gway_StrgWhlHeatedState` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L652 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 59 · RAM 시작 STDGEN5 0x40011C26 / DAUDIOPLUS 0x40011ABE |
| **오토 홀드**<br>코드 | CAN 후보<br>`0x507` | `B3[7:5]`<br>4 B | `TCS15.AVH_LAMP` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L1391 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 83 · RAM 시작 STDGEN5 0x40011E80 / DAUDIOPLUS 0x40011D18 |
| **우측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B7[7:6]`<br>8 B | `CGW1.CF_Gway_TurnSigRh` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L955 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **운전석 문**<br>코드 | CAN 후보<br>`0x541` | `B1[1:0]`<br>8 B | `CGW1.CF_Gway_DrvDrSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L917 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **운전석 안전벨트**<br>코드 | CAN 후보<br>`0x541` | `B1[3:2]`<br>8 B | `CGW1.CF_Gway_DrvSeatBeltSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L918 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **운전석 창문**<br>코드 | CAN 후보<br>`0x559` | `B1[0]`<br>8 B | `CGW4.CF_Gway_DrvWdwStat` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L656 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 59 · RAM 시작 STDGEN5 0x40011C26 / DAUDIOPLUS 0x40011ABE |
| **자동 와이퍼 스위치**<br>코드 | CAN 후보<br>`0x541` | `B3[3]`<br>8 B | `CGW1.CF_Gway_WiperAutoSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L928 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **제동등**<br>코드 | CAN 후보<br>`0x394` | `B1[3]`<br>8 B | `TCS13.BrakeLight` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L191 · TM 참고 목록 7/9 · 국내 마이컴 슬롯 108 · RAM 시작 STDGEN5 0x40011E78 / DAUDIOPLUS 0x40011D10 |
| **조명 펄스 보정값**<br>코드 | 마이컴 DAUDIOPLUS<br>`0x813D` | `B3+B4`<br>25 B | `채널 4 · PULSE DUTY` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057A32`<br>입력 0이면 0, 나머지는 5를 더한 값. 밝기 단계와 구분 |
| **조명 펄스 보정값**<br>코드 | 마이컴 STDGEN5<br>`0x813D` | `B3+B4`<br>25 B | `채널 4 · PULSE DUTY` | x<br>내비 수신·실차 미확인 | 미연동<br>MICOM `0x057BF4`<br>입력 0이면 0, 나머지는 5를 더한 값. 밝기 단계와 구분 |
| **좌측 방향지시등**<br>코드 | CAN 후보<br>`0x541` | `B2[4:3]`<br>8 B | `CGW1.CF_Gway_TurnSigLh` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L923 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x394` | `B6[5]`<br>8 B | `TCS13.PBRAKE_ACT` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L206 · TM 참고 목록 7/9 · 국내 마이컴 슬롯 108 · RAM 시작 STDGEN5 0x40011E78 / DAUDIOPLUS 0x40011D10 · 작동 상태 |
| **주차 브레이크**<br>코드 | CAN 후보<br>`0x541` | `B7[5:4]`<br>8 B | `CGW1.CF_Gway_ParkBrakeSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L954 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 · 스위치 입력 |
| **트렁크 스위치**<br>코드 | CAN 후보<br>`0x541` | `B1[5:4]`<br>8 B | `CGW1.CF_Gway_TrunkTgSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L919 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **하향등**<br>코드 | CAN 후보<br>`0x541` | `B3[7]`<br>8 B | `CGW1.CF_Gway_HeadLampLow` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L930 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |
| **후드 스위치**<br>코드 | CAN 후보<br>`0x541` | `B2[2:1]`<br>8 B | `CGW1.CF_Gway_HoodSw` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L922 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 68 · RAM 시작 STDGEN5 0x40011C0E / DAUDIOPLUS 0x40011AA6 |

## 바퀴

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **TPMS 경고 코드**<br>코드 | CAN 후보<br>`0x593` | `B0[1:0]`<br>6 B | `TPMS11.TPMS_W_LAMP` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L217 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 50 · RAM 시작 STDGEN5 0x40011EBE / DAUDIOPLUS 0x40011D56 |
| **공기압 단위**<br>코드 | CAN 후보<br>`0x593` | `B1[4:3]`<br>6 B | `TPMS11.UNIT` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L224 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 50 · RAM 시작 STDGEN5 0x40011EBE / DAUDIOPLUS 0x40011D56 |
| **뒤 오른쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B5`<br>6 B | `TPMS11.PRESSURE_RR` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L228 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 50 · RAM 시작 STDGEN5 0x40011EBE / DAUDIOPLUS 0x40011D56 · 단위 코드와 실측 압력 대조 필요 |
| **뒤 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B7[5:0]+B6`<br>8 B | `WHL_SPD11.WHL_SPD_RR` | x × 0.03125<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L358 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 115 · RAM 시작 STDGEN5 0x40011EF4 / DAUDIOPLUS 0x40011D8C · 네 바퀴별 값. 계기판 속도와 구분 |
| **뒤 왼쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B4`<br>6 B | `TPMS11.PRESSURE_RL` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L227 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 50 · RAM 시작 STDGEN5 0x40011EBE / DAUDIOPLUS 0x40011D56 · 단위 코드와 실측 압력 대조 필요 |
| **뒤 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B5[5:0]+B4`<br>8 B | `WHL_SPD11.WHL_SPD_RL` | x × 0.03125<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L357 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 115 · RAM 시작 STDGEN5 0x40011EF4 / DAUDIOPLUS 0x40011D8C · 네 바퀴별 값. 계기판 속도와 구분 |
| **앞 오른쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B3`<br>6 B | `TPMS11.PRESSURE_FR` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L226 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 50 · RAM 시작 STDGEN5 0x40011EBE / DAUDIOPLUS 0x40011D56 · 단위 코드와 실측 압력 대조 필요 |
| **앞 오른쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B3[5:0]+B2`<br>8 B | `WHL_SPD11.WHL_SPD_FR` | x × 0.03125<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L356 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 115 · RAM 시작 STDGEN5 0x40011EF4 / DAUDIOPLUS 0x40011D8C · 네 바퀴별 값. 계기판 속도와 구분 |
| **앞 왼쪽 공기압**<br>코드 | CAN 후보<br>`0x593` | `B2`<br>6 B | `TPMS11.PRESSURE_FL` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L225 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 50 · RAM 시작 STDGEN5 0x40011EBE / DAUDIOPLUS 0x40011D56 · 단위 코드와 실측 압력 대조 필요 |
| **앞 왼쪽 휠**<br>km/h | CAN 후보<br>`0x386` | `B1[5:0]+B0`<br>8 B | `WHL_SPD11.WHL_SPD_FL` | x × 0.03125<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L355 · TM 참고 목록 8/9 · 국내 마이컴 슬롯 115 · RAM 시작 STDGEN5 0x40011EF4 / DAUDIOPLUS 0x40011D8C · 네 바퀴별 값. 계기판 속도와 구분 |

## 공조

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 표시 단위**<br>코드 | CAN 후보<br>`0x043` | `B0[1:0]`<br>8 B | `DATC13.CF_Datc_TempDispUnit` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L878 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **내기 순환**<br>코드 | CAN 후보<br>`0x043` | `B1[3:2]`<br>8 B | `DATC13.CF_Datc_IntakeDisp` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L882 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **앞유리 성에 제거**<br>코드 | CAN 후보<br>`0x043` | `B1[7:6]`<br>8 B | `DATC13.CF_Datc_FrDefLed` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L884 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **에어컨**<br>코드 | CAN 후보<br>`0x043` | `B2[7:6]`<br>8 B | `DATC13.CF_Datc_AcDisp` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L888 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **자동 공조**<br>코드 | CAN 후보<br>`0x043` | `B1[5:4]`<br>8 B | `DATC13.CF_Datc_AutoDisp` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L883 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **좌우 독립**<br>코드 | CAN 후보<br>`0x043` | `B3[7:6]`<br>8 B | `DATC13.CF_Datc_DualDisp` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L891 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **주 송풍**<br>코드 | CAN 후보<br>`0x043` | `B7[7:4]`<br>8 B | `DATC13.CF_Datc_FrontBlwDisp` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L901 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **후석 송풍**<br>코드 | CAN 후보<br>`0x043` | `B6[7:4]`<br>8 B | `DATC13.CF_Datc_RearBlwDisp` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L899 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **후석 자동**<br>코드 | CAN 후보<br>`0x043` | `B5[1:0]`<br>8 B | `DATC13.CF_Datc_RearAutoDisp` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L894 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |

## 좌석·공기

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공기질 센서 표시**<br>코드 | CAN 후보<br>`0x043` | `B2[5:4]`<br>8 B | `DATC13.CF_Datc_AqsDisp` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L887 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
| **이온 클린**<br>코드 | CAN 후보<br>`0x043` | `B0[7:6]`<br>8 B | `DATC13.CF_Datc_IonClean` | x<br>내비 수신·무효값 미확인 | 미연동<br>OPKR DBC L880 · TM 참고 목록 9/9 · 국내 마이컴 슬롯 150 · RAM 시작 STDGEN5 0x40011C90 / DAUDIOPLUS 0x40011B28 · 공조 표시 |
