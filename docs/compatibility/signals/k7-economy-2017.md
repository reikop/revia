<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 기아 K7 경제형 · 2017 · koecn

[차량 비교](README.md) · [전체 근거](evidence/k7-economy-2017/README.md) · [CSV](k7-economy-2017.csv)

LG IVI 12종의 ID, 필드 77개의 위치, CarInfo 콜백을 대조했다. 주행 중 수신과 센서 정확도는 실차 확인 전이다.

주소는 시험한 입력 기준입니다. B0이 첫 바이트이며 대괄호는 비트입니다. 여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. 파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.

## 주행

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **P 위치**<br>상태 | CarInfo<br>`getCarIF` | `문자 [9]` | `CarInfoManager.getCarIF` | 1 P<br>0, 1만 | 공용<br>키 11 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **P 위치**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 11 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 1 P<br>0, 1만 | 공용<br>CarIF 변경 알림 · 인수 1은 키 11 · 인수 2는 0 또는 1 |
| **P 위치**<br>상태 | LG IVI<br>`0x8610` | `B2[6]`<br>11 B | `PeriodicAvnStatus.carIf2` | 1 P<br>0, 1만 | 공용<br>ODEX `0x17436A`<br>MICOM `0x25C4D2`<br>PERIODIC_AVN_STATUS · CarIF 키 11 · getCarIF()[9] · 상태 비트 조립 위치 |
| **레버 보조 D**<br>위치 | LG IVI<br>`0x84A6` | `B6[0]`<br>8 B | `DatcPB01.cInhibitD` | 1 D<br>P/R/N/D 중 하나만 1 | 공용<br>ODEX `0x1195CA`<br>DATC_P_B_01 |
| **레버 보조 N**<br>위치 | LG IVI<br>`0x84A6` | `B6[1]`<br>8 B | `DatcPB01.cInhibitN` | 1 N<br>P/R/N/D 중 하나만 1 | 공용<br>ODEX `0x1195BA`<br>DATC_P_B_01 |
| **레버 보조 P**<br>위치 | LG IVI<br>`0x84A6` | `B6[2]`<br>8 B | `DatcPB01.cInhibitP` | 1 P<br>P/R/N/D 중 하나만 1 | 공용<br>ODEX `0x1195AA`<br>DATC_P_B_01 |
| **레버 보조 R**<br>위치 | LG IVI<br>`0x84A6` | `B6[3]`<br>8 B | `DatcPB01.cInhibitR` | 1 R<br>P/R/N/D 중 하나만 1 | 공용<br>ODEX `0x11959A`<br>DATC_P_B_01 |
| **변속 레버**<br>위치 | LG IVI<br>`0x84D7` | `B0[3:0]`<br>8 B | `CanGwChassisPe1.cInhibitState` | 0 P · 1 L · 2 2단 위치 · 3 3단 위치 · 4 DS · 5 D · 6 N · 7 R · 8 M · 12 패들<br>열거된 값만 | 공용<br>ODEX `0x1093AA`<br>CAN_GW_CHASSIS_PE_1 · 실제 단수와 별도 · 공용 DS는 D, L·2·3·패들은 LG 화면만 |
| **액티브 ECO**<br>표시 | LG IVI<br>`0x84D5` | `B7[1:0]`<br>8 B | `CanCluPe01.cCluActiveEcoSw` | 1 꺼짐 · 2 켜짐<br>1, 2만 | LG 전용<br>ODEX `0x0FE1DC`<br>CAN_CLU_PE_01 |
| **주행 모드**<br>모드 | LG IVI<br>`0x84D5` | `B6[2:0]`<br>8 B | `CanCluPe01.cDrivingModeState` | 0 기본 · 1 NORMAL · 2 SPORT · 3 ECO · 4 SNOW · 5 COMFORT<br>표시 1 · 값 0~5 | 공용<br>ODEX `0x0FE1AC`<br>CAN_CLU_PE_01 · 공용은 NORMAL·SPORT·ECO만 · 3초 만료 · 나머지 유효 모드는 LG 화면 전용 |
| **주행 모드 표시**<br>상태 | LG IVI<br>`0x84D5` | `B7[5:4]`<br>8 B | `CanCluPe01.cDrivingModeOn` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 판정용<br>ODEX `0x0FE1BC`<br>CAN_CLU_PE_01 |
| **차량 속도**<br>km/h | CarInfo<br>`onPeriodicAVNStatusInfo` | `인수 1` | `ICarIFListener.onPeriodicAVNStatusInfo` | x<br>0~254 · IGN 켜짐 | 공용<br>IVI와 중복 제거 |
| **차량 속도**<br>km/h | LG IVI<br>`0x8610` | `B3`<br>11 B | `PeriodicAvnStatus.speed` | x<br>0~254 · IGN 켜짐 | 공용<br>ODEX `0x17437C`<br>MICOM `0x25DE76`<br>PERIODIC_AVN_STATUS · 1.5초 만료 · GP−0x7BF8 · 단위 기본 적용 |
| **후진 기어**<br>상태 | CarInfo<br>`getCarIF` | `문자 [3]` | `CarInfoManager.getCarIF` | 1 후진<br>0, 1만 | LG 전용<br>키 5 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **후진 기어**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 5 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 1 후진<br>0, 1만 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 5 · 인수 2는 0 또는 1 |
| **후진 기어**<br>상태 | LG IVI<br>`0x8610` | `B1[4]`<br>11 B | `PeriodicAvnStatus.carIf1` | 1 후진<br>0, 1만 | LG 전용<br>ODEX `0x174358`<br>MICOM `0x25C412`<br>PERIODIC_AVN_STATUS · CarIF 키 5 · getCarIF()[3] · 상태 비트 조립 위치 |

## 전원

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ACC**<br>상태 | CarInfo<br>`onACCInfo` | `인수 1` | `ICarIFListener.onACCInfo` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>IGN과 별도 · 메시지 바이트 미확정 |
| **계기판 전원**<br>표시 | LG IVI<br>`0x84D5` | `B5[6:5]`<br>8 B | `CanCluPe01.cluPowerInfo` | 0 OFF · 1 IGN<br>0, 1만 | LG 전용<br>ODEX `0x0FE16C`<br>CAN_CLU_PE_01 |
| **배터리 SOC**<br>코드 | LG IVI<br>`0x84D7` | `B3`<br>8 B | `CanGwChassisPe1.batSoc` | x<br>0~254 · 아래 센서 상태 3개 모두 0 | 원시값<br>ODEX `0x1093FC`<br>CAN_GW_CHASSIS_PE_1 · 백분율 미확정 |
| **배터리 센서 무효 상태**<br>코드 | LG IVI<br>`0x84D7` | `B4[5:4]`<br>8 B | `CanGwChassisPe1.batSnsrInvalid` | x<br>0~2 · 3초 만료 | 원시값<br>ODEX `0x10940C`<br>CAN_GW_CHASSIS_PE_1 · 센서 오류·상태·무효가 모두 0일 때만 SOC 허용 · 코드 3은 표시 보류 |
| **배터리 센서 상태**<br>코드 | LG IVI<br>`0x84D7` | `B4[3:2]`<br>8 B | `CanGwChassisPe1.batSnsrState` | x<br>0~2 · 3초 만료 | 원시값<br>ODEX `0x10941C`<br>CAN_GW_CHASSIS_PE_1 · 센서 오류·상태·무효가 모두 0일 때만 SOC 허용 · 코드 3은 표시 보류 |
| **배터리 센서 응답 오류**<br>코드 | LG IVI<br>`0x84D7` | `B4[1:0]`<br>8 B | `CanGwChassisPe1.batSnsrError` | x<br>0~2 · 3초 만료 | 원시값<br>ODEX `0x10942C`<br>CAN_GW_CHASSIS_PE_1 · 센서 오류·상태·무효가 모두 0일 때만 SOC 허용 · 코드 3은 표시 보류 |
| **배터리 전압**<br>V | LG IVI<br>`0x8610` | `B9+B10`<br>11 B | `PeriodicAvnStatus.battVoltagAd` | x×3.3/4096×6+0.05<br>1~4094 · 1.5초 만료 | 공용<br>ODEX `0x174412`<br>MICOM `0x25DEB4`<br>PERIODIC_AVN_STATUS · GP−0x7BCA · ADC도 표시 |
| **시동 IGN**<br>상태 | CarInfo<br>`getCarIF` | `문자 [14]` | `CarInfoManager.getCarIF` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>키 16 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **시동 IGN**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 16 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>CarIF 변경 알림 · 인수 1은 키 16 · 인수 2는 0 또는 1 |
| **시동 IGN**<br>상태 | LG IVI<br>`0x8610` | `B2[1]`<br>11 B | `PeriodicAvnStatus.carIf2` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>ODEX `0x17436A`<br>MICOM `0x25C470`<br>PERIODIC_AVN_STATUS · CarIF 키 16 · getCarIF()[14] · 상태 비트 조립 위치 |
| **전원 상태 코드**<br>코드 | LG IVI<br>`0x8610` | `B0`<br>11 B | `PeriodicAvnStatus.powerState` | x<br>0~254 · IGN 켜짐 · 1.5초 만료 | 원시값<br>ODEX `0x174348`<br>MICOM `0x25DE5E`<br>PERIODIC_AVN_STATUS · IGN·ACC와 별도 · B0 저장 분기 중 하나 · 전원 코드별 의미 미확인 |

## 센서

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **온도 센서 1**<br>°C | LG IVI<br>`0x8610` | `B5+B6`<br>11 B | `PeriodicAvnStatus.tempSensorAd11` | √(2196200+(1.8639−v)×10⁶/3.88)−1481.96<br>1~4094 · −55~150°C | LG 전용<br>ODEX `0x1743B8`<br>MICOM `0x25DE90`<br>PERIODIC_AVN_STATUS · v=x×3.3/4096 · GP−0x7BCE · 장착 위치 미상 · ADC도 표시 |
| **온도 센서 2**<br>°C | LG IVI<br>`0x8610` | `B7+B8`<br>11 B | `PeriodicAvnStatus.tempSensorAd12` | √(2196200+(1.8639−v)×10⁶/3.88)−1481.96<br>1~4094 · −55~150°C | LG 전용<br>ODEX `0x1743E4`<br>MICOM `0x25DEA2`<br>PERIODIC_AVN_STATUS · v=x×3.3/4096 · GP−0x7BCC · 장착 위치 미상 · ADC도 표시 |
| **외기 온도**<br>°C | LG IVI<br>`0x84A3` | `B0`<br>8 B | `DatcP2.datcAmbientTempC` | x×0.5−41<br>2~253 | 공용<br>ODEX `0x118CBE`<br>DATC_P_2 |
| **외기 온도**<br>°C | LG IVI<br>`0x84A7` | `B0`<br>8 B | `GwDatcP5.datcAmbientTempC` | x×0.5−41<br>2~253 | 공용<br>ODEX `0x139FB6`<br>GW_DATC_P_5 |

## 엔진

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **엔진 상태 코드**<br>코드 | LG IVI<br>`0x84D7` | `B2[2:0]`<br>8 B | `CanGwChassisPe1.engStat` | x<br>0~6 | 원시값<br>ODEX `0x1093EA`<br>CAN_GW_CHASSIS_PE_1 · RPM과 별도 |

## 트립

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **누적 거리**<br>코드 | LG IVI<br>`0x84D6` | `B5+B6+B7`<br>8 B | `CanCluP05.cluOdometer` | x<br>0~16777214 | 원시값<br>ODEX `0x0FCEF2`<br>CAN_CLU_P_05 · 환산 단위 미확정 |
| **순간 연비**<br>코드 | LG IVI<br>`0x84D6` | `B3[5:0]+B4[7:4]`<br>8 B | `CanCluP05.cluIfc` | x<br>0~1022 | 원시값<br>ODEX `0x0FCEB4`<br>CAN_CLU_P_05 · 환산 단위 미확정 |
| **연료 부족 경고**<br>상태 | CarInfo<br>`getCarIF` | `문자 [12]` | `CarInfoManager.getCarIF` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>키 14 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **연료 부족 경고**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 14 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>CarIF 변경 알림 · 인수 1은 키 14 · 인수 2는 0 또는 1 |
| **연료 부족 경고**<br>상태 | LG IVI<br>`0x84A4` | `B1[3:2]`<br>8 B | `DatcPe05.datcLowFuelWarn` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>ODEX `0x11FAAA`<br>DATC_PE_05 |
| **연료 부족 경고**<br>상태 | LG IVI<br>`0x8610` | `B2[3]`<br>11 B | `PeriodicAvnStatus.carIf2` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>ODEX `0x17436A`<br>MICOM `0x25C4A6`<br>PERIODIC_AVN_STATUS · CarIF 키 14 · getCarIF()[12] · 상태 비트 조립 위치 |
| **연료 부족 경고**<br>상태 | LG IVI<br>`0x84D5` | `B5[4:3]`<br>8 B | `CanCluPe01.cfCluLowFuelWarning` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>ODEX `0x0FE17C`<br>CAN_CLU_PE_01 |
| **주행 가능 거리**<br>코드 | LG IVI<br>`0x84D6` | `B0+B1[7:4]`<br>8 B | `CanCluP05.cluDte` | x<br>0~4094 | 원시값<br>ODEX `0x0FCE44`<br>CAN_CLU_P_05 · 환산 단위 미확정 |
| **주행 가능 거리 경고**<br>상태 | LG IVI<br>`0x84D6` | `B1[3:2]`<br>8 B | `CanCluP05.cluDteWarn` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x0FCE54`<br>CAN_CLU_P_05 |
| **트립 단위**<br>단위 | LG IVI<br>`0x84D6` | `B1[1:0]`<br>8 B | `CanCluP05.cluTripUnit` | 0 km · 1 mi<br>0, 1만 | 원시값<br>ODEX `0x0FCE64`<br>CAN_CLU_P_05 |
| **평균 연비**<br>코드 | LG IVI<br>`0x84D6` | `B2+B3[7:6]`<br>8 B | `CanCluP05.cluAfc` | x<br>0~1022 | 원시값<br>ODEX `0x0FCE8C`<br>CAN_CLU_P_05 · 환산 단위 미확정 |

## 차체

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **계기판 밝기**<br>단계 | LG IVI<br>`0x84D5` | `B6[7:3]`<br>8 B | `CanCluPe01.cluRheostatLevel` | x<br>1~20 | LG 전용<br>ODEX `0x0FE19C`<br>CAN_CLU_PE_01 |
| **도어 종합**<br>상태 | CarInfo<br>`getCarIF` | `문자 [13]` | `CarInfoManager.getCarIF` | 0 닫힘 · 1 열림<br>0, 1만 | LG 전용<br>키 15 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **도어 종합**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 15 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 닫힘 · 1 열림<br>0, 1만 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 15 · 인수 2는 0 또는 1 |
| **도어 종합**<br>상태 | LG IVI<br>`0x8610` | `B2[2]`<br>11 B | `PeriodicAvnStatus.carIf2` | 0 닫힘 · 1 열림<br>0, 1만 | LG 전용<br>ODEX `0x17436A`<br>MICOM `0x25C48E`<br>PERIODIC_AVN_STATUS · CarIF 키 15 · getCarIF()[13] · 상태 비트 조립 위치 |
| **미등**<br>표시 | LG IVI<br>`0x84D8` | `B3[3:2]`<br>8 B | `CanGwIpmPe1.cTailLampActivity` | 1 꺼짐 · 2 켜짐<br>1, 2만 | 공용<br>ODEX `0x10F874`<br>CAN_GW_IPM_PE_1 |
| **오토 홀드**<br>표시 | LG IVI<br>`0x84D7` | `B5[2:0]`<br>8 B | `CanGwChassisPe1.avhLamp` | 0 OFF · 1 이상 · 2 작동 · 3 대기<br>0~3 | LG 전용<br>ODEX `0x10943E`<br>CAN_GW_CHASSIS_PE_1 |
| **운전석 문**<br>상태 | LG IVI<br>`0x84D5` | `B5[1:0]`<br>8 B | `CanCluPe01.cDriverDoorSwitch` | 0 닫힘 · 1 열림<br>0, 1만 | 공용<br>ODEX `0x0FE18C`<br>CAN_CLU_PE_01 |
| **조도 센서 유무**<br>상태 | CarInfo<br>`getCarIF` | `문자 [15]` | `CarInfoManager.getCarIF` | 0 미장착 · 1 장착<br>0, 1만 | LG 전용<br>키 17 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **조도 센서 유무**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 17 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 미장착 · 1 장착<br>0, 1만 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 17 · 인수 2는 0 또는 1 |
| **조도 센서 유무**<br>상태 | LG IVI<br>`0x8610` | `B2[0]`<br>11 B | `PeriodicAvnStatus.carIf2` | 0 미장착 · 1 장착<br>0, 1만 | LG 전용<br>ODEX `0x17436A`<br>MICOM `0x25C458`<br>PERIODIC_AVN_STATUS · CarIF 키 17 · getCarIF()[15] · 상태 비트 조립 위치 |
| **조명**<br>상태 | CarInfo<br>`getCarIF` | `문자 [1]` | `CarInfoManager.getCarIF` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>키 3 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **조명**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 3 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 3 · 인수 2는 0 또는 1 |
| **조명**<br>상태 | LG IVI<br>`0x8610` | `B1[6]`<br>11 B | `PeriodicAvnStatus.carIf1` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x174358`<br>MICOM `0x25C3C6`<br>PERIODIC_AVN_STATUS · CarIF 키 3 · getCarIF()[1] · 상태 비트 조립 위치 |
| **조명 PWM**<br>코드 | CarInfo<br>`onPeriodicAVNStatusInfo` | `인수 2` | `ICarIFListener.onPeriodicAVNStatusInfo` | x<br>0~255 | 원시값<br>조명 PWM |
| **조명 PWM**<br>코드 | LG IVI<br>`0x8610` | `B4`<br>11 B | `PeriodicAvnStatus.illPwm` | x<br>0~255 | 원시값<br>ODEX `0x17438E`<br>MICOM `0x25DE7E`<br>PERIODIC_AVN_STATUS · GP−0x7BE0 · 백분율로 환산하지 않음 |
| **주야간**<br>상태 | CarInfo<br>`getCarIF` | `문자 [7]` | `CarInfoManager.getCarIF` | 0 야간 · 1 주간<br>키 17 = 1 | LG 전용<br>키 9 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **주야간**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 9 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 야간 · 1 주간<br>키 17 = 1 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 9 · 인수 2는 0 또는 1 |
| **주야간**<br>상태 | LG IVI<br>`0x8610` | `B1[0]`<br>11 B | `PeriodicAvnStatus.carIf1` | 0 야간 · 1 주간<br>키 17 = 1 | LG 전용<br>ODEX `0x174358`<br>MICOM `0x25C44C`<br>PERIODIC_AVN_STATUS · CarIF 키 9 · getCarIF()[7] · 상태 비트 조립 위치 |
| **주차 브레이크**<br>상태 | CarInfo<br>`getCarIF` | `문자 [2]` | `CarInfoManager.getCarIF` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>키 4 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **주차 브레이크**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 4 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>CarIF 변경 알림 · 인수 1은 키 4 · 인수 2는 0 또는 1 |
| **주차 브레이크**<br>상태 | LG IVI<br>`0x84D8` | `B0[3:2]`<br>8 B | `CanGwIpmPe1.cParkingBrakeSw` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>ODEX `0x10F802`<br>CAN_GW_IPM_PE_1 |
| **주차 브레이크**<br>상태 | LG IVI<br>`0x84D7` | `B0[5:4]`<br>8 B | `CanGwChassisPe1.cPBrakeStatus` | 1 해제 · 2 작동<br>1, 2만 | 공용<br>ODEX `0x10939A`<br>CAN_GW_CHASSIS_PE_1 |
| **주차 브레이크**<br>상태 | LG IVI<br>`0x84A4` | `B1[1:0]`<br>8 B | `DatcPe05.datcParkingBrake` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>ODEX `0x11FABA`<br>DATC_PE_05 |
| **주차 브레이크**<br>상태 | LG IVI<br>`0x8610` | `B1[5]`<br>11 B | `PeriodicAvnStatus.carIf1` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>ODEX `0x174358`<br>MICOM `0x25C3E4`<br>PERIODIC_AVN_STATUS · CarIF 키 4 · getCarIF()[2] · 상태 비트 조립 위치 |

## 바퀴

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **뒤 오른쪽 휠**<br>코드 | LG IVI<br>`0x84A6` | `B4[3:0]+B5`<br>8 B | `DatcPB01.cWheelRr` | x<br>0~4094 | 원시값<br>ODEX `0x11958A`<br>DATC_P_B_01 · 속도·공기압 환산 미확정 |
| **뒤 왼쪽 휠**<br>코드 | LG IVI<br>`0x84A6` | `B3+B4[7:4]`<br>8 B | `DatcPB01.cWheelRl` | x<br>0~4094 | 원시값<br>ODEX `0x119562`<br>DATC_P_B_01 · 속도·공기압 환산 미확정 |
| **앞 오른쪽 휠**<br>코드 | LG IVI<br>`0x84A6` | `B1[3:0]+B2`<br>8 B | `DatcPB01.cWheelFr` | x<br>0~4094 | 원시값<br>ODEX `0x11953A`<br>DATC_P_B_01 · 속도·공기압 환산 미확정 |
| **앞 왼쪽 휠**<br>코드 | LG IVI<br>`0x84A6` | `B0+B1[7:4]`<br>8 B | `DatcPB01.cWheelFl` | x<br>0~4094 | 원시값<br>ODEX `0x119512`<br>DATC_P_B_01 · 속도·공기압 환산 미확정 |

## 공조

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 표시 단위**<br>단위 | LG IVI<br>`0x84A1` | `B0[5:4]`<br>8 B | `DatcPe03.datcTempUnit` | 0 °C · 1 °F<br>0, 1만 | LG 전용<br>ODEX `0x11BA42`<br>DATC_PE_03 |
| **난방**<br>상태 | LG IVI<br>`0x84A1` | `B6[5:4]`<br>8 B | `DatcPe03.datcHeatDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BB8A`<br>DATC_PE_03 |
| **내기 순환**<br>상태 | LG IVI<br>`0x84A1` | `B1[3:2]`<br>8 B | `DatcPe03.datcIntakeDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BA72`<br>DATC_PE_03 |
| **동기화**<br>표시 | LG IVI<br>`0x84A4` | `B3[3:0]`<br>8 B | `DatcPe05.datcSyncDisp` | 1 켜짐 · 2 꺼짐<br>1, 2만 | LG 전용<br>ODEX `0x11FAFA`<br>DATC_PE_05 |
| **동승석 설정 온도**<br>°C | LG IVI<br>`0x84A0` | `B4`<br>8 B | `DatcPe02.datcPsTempDispC` | 14+x×0.5<br>2~52 · 앱 표시 범위 | LG 전용<br>ODEX `0x11A2DE`<br>DATC_PE_02 · 실내 실측 온도와 별도 |
| **동승석 자동**<br>상태 | LG IVI<br>`0x84A2` | `B4[7:6]`<br>8 B | `DatcPe04.datcAutoDispPs` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11DCF2`<br>DATC_PE_04 |
| **뒷유리 열선**<br>상태 | LG IVI<br>`0x84A4` | `B6[1:0]`<br>8 B | `DatcPe05.datcRrDefLed` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11FB82`<br>DATC_PE_05 |
| **보조 송풍**<br>단계 | LG IVI<br>`0x84A1` | `B6[3:0]`<br>8 B | `DatcPe03.datcSubBlowerDisp` | 0 OFF · 1~9 → 0~8단<br>0~9 | LG 전용<br>ODEX `0x11BB9C`<br>DATC_PE_03 |
| **스마트 환기**<br>표시 | LG IVI<br>`0x84A1` | `B4[7:6]`<br>8 B | `DatcPe03.datcSmartVentDisp` | 0 OFF · 1 ON · 2 CO₂<br>0~2 | LG 전용<br>ODEX `0x11BB08`<br>DATC_PE_03 |
| **앞유리 성에 제거**<br>상태 | LG IVI<br>`0x84A1` | `B4[5:4]`<br>8 B | `DatcPe03.datcFrDefLed` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BB18`<br>DATC_PE_03 |
| **에어컨**<br>상태 | LG IVI<br>`0x84A1` | `B2[1:0]`<br>8 B | `DatcPe03.datcAcDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BAC2`<br>DATC_PE_03 |
| **운전석 설정 온도**<br>°C | LG IVI<br>`0x84A0` | `B0`<br>8 B | `DatcPe02.datcDrTempDispC` | 14+x×0.5<br>2~52 · 앱 표시 범위 | LG 전용<br>ODEX `0x11A298`<br>DATC_PE_02 · 실내 실측 온도와 별도 |
| **운전석 전용**<br>상태 | LG IVI<br>`0x84A1` | `B4[3:2]`<br>8 B | `DatcPe03.datcDriverOnlyDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BB28`<br>DATC_PE_03 |
| **자동 공조**<br>상태 | LG IVI<br>`0x84A1` | `B1[1:0]`<br>8 B | `DatcPe03.datcAutoDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BA82`<br>DATC_PE_03 |
| **자동 김서림 제거**<br>상태 | LG IVI<br>`0x84A1` | `B5[3:2]`<br>8 B | `DatcPe03.datcAdsDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BB68`<br>DATC_PE_03 |
| **좌우 독립**<br>상태 | LG IVI<br>`0x84A1` | `B3[1:0]`<br>8 B | `DatcPe03.datcDualDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BAF8`<br>DATC_PE_03 |
| **주 송풍**<br>단계 | LG IVI<br>`0x84A1` | `B7[3:0]`<br>8 B | `DatcPe03.datcMainBlowerDisp` | 0 OFF · 1~9 → 0~8단<br>0~9 | LG 전용<br>ODEX `0x11BBC0`<br>DATC_PE_03 |
| **후석 송풍**<br>단계 | LG IVI<br>`0x84A4` | `B2[3:0]`<br>8 B | `DatcPe05.datcRearBlowerDisp` | 0 OFF · 1~9 → 0~8단<br>0~9 | LG 전용<br>ODEX `0x11FADA`<br>DATC_PE_05 |
| **후석 우측 설정 온도**<br>°C | LG IVI<br>`0x84A0` | `B5`<br>8 B | `DatcPe02.datcRearPsTempDispC` | 14+x×0.5<br>2~52 · 앱 표시 범위 | LG 전용<br>ODEX `0x11A2F0`<br>DATC_PE_02 · 실내 실측 온도와 별도 |
| **후석 자동**<br>상태 | LG IVI<br>`0x84A4` | `B1[7:6]`<br>8 B | `DatcPe05.datcRearAutoDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11FA8A`<br>DATC_PE_05 |
| **후석 좌측 설정 온도**<br>°C | LG IVI<br>`0x84A0` | `B1`<br>8 B | `DatcPe02.datcRearDrTempDispC` | 14+x×0.5<br>2~52 · 앱 표시 범위 | LG 전용<br>ODEX `0x11A2A8`<br>DATC_PE_02 · 실내 실측 온도와 별도 |

## 좌석·공기

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **CO₂ 감지**<br>상태 | LG IVI<br>`0x84A2` | `B0[7:6]`<br>8 B | `DatcPe04.datcCo2OnOffStatus` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11DC62`<br>DATC_PE_04 |
| **CO₂ 경고**<br>상태 | LG IVI<br>`0x84A1` | `B5[7:6]`<br>8 B | `DatcPe03.datcCo2Warning` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BB48`<br>DATC_PE_03 |
| **공기질 단계**<br>단계 | LG IVI<br>`0x84A2` | `B2[7:4]`<br>8 B | `DatcPe04.datcAqsLevelOut` | 0 OFF · 1~5 단계<br>0~5 | LG 전용<br>ODEX `0x11DCB2`<br>DATC_PE_04 |
| **공기질 센서 표시**<br>상태 | LG IVI<br>`0x84A1` | `B2[3:2]`<br>8 B | `DatcPe03.datcAqsDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x11BAB2`<br>DATC_PE_03 |
| **동승석 열선**<br>단계 | LG IVI<br>`0x84A4` | `B4[6:4]`<br>8 B | `DatcPe05.datcPsSeatWarmerDisp` | 1 OFF · 2~4 → 1~3단<br>1~4 · 0 초기화 제외 | LG 전용<br>ODEX `0x11FB0C`<br>DATC_PE_05 |
| **동승석 통풍**<br>단계 | LG IVI<br>`0x84A4` | `B5[6:4]`<br>8 B | `DatcPe05.datcPsVentSeatDisp` | 1 OFF · 2~4 → 1~3단<br>1~4 · 0 초기화 제외 | LG 전용<br>ODEX `0x11FB30`<br>DATC_PE_05 |
| **동승석 풍향**<br>표시 | LG IVI<br>`0x84A1` | `B7[7:4]`<br>8 B | `DatcPe03.datcPsModeDisp` | 0 OFF · 1 상체 · 2 상체/발 · 3 발 · 4 유리/발 · 5 최대 제습 · 6 자동 제습 · 7 유리/상체 · 8 유리/발 · 9 전체 · 10 유리<br>0~10 | LG 전용<br>ODEX `0x11BBAE`<br>DATC_PE_03 |
| **운전석 열선**<br>단계 | LG IVI<br>`0x84A4` | `B2[6:4]`<br>8 B | `DatcPe05.datcDrSeatWarmerDisp` | 1 OFF · 2~4 → 1~3단<br>1~4 · 0 초기화 제외 | LG 전용<br>ODEX `0x11FACA`<br>DATC_PE_05 |
| **운전석 통풍**<br>단계 | LG IVI<br>`0x84A4` | `B5[2:0]`<br>8 B | `DatcPe05.datcDrVentSeatDisp` | 1 OFF · 2~4 → 1~3단<br>1~4 · 0 초기화 제외 | LG 전용<br>ODEX `0x11FB42`<br>DATC_PE_05 |
| **운전석 풍향**<br>표시 | LG IVI<br>`0x84A1` | `B0[3:0]`<br>8 B | `DatcPe03.datcModeDisp` | 0 OFF · 1 상체 · 2 상체/발 · 3 발 · 4 유리/발 · 5 최대 제습 · 6 자동 제습 · 7 유리/상체 · 8 유리/발 · 9 전체 · 10 유리<br>0~10 | LG 전용<br>ODEX `0x11BA52`<br>DATC_PE_03 |
| **이온 클린**<br>표시 | LG IVI<br>`0x84A1` | `B5[5:4]`<br>8 B | `DatcPe03.datcIonClean` | 0 OFF · 1 CLEAN · 2 ION<br>0~2 | LG 전용<br>ODEX `0x11BB58`<br>DATC_PE_03 |
| **후석 우측 풍향**<br>표시 | LG IVI<br>`0x84A2` | `B3[7:4]`<br>8 B | `DatcPe04.datcRearPsModeDisp` | 0 OFF · 1 상체 · 2 상체/발 · 3 발<br>0~3 | LG 전용<br>ODEX `0x11DCD2`<br>DATC_PE_04 |
| **후석 좌측 풍향**<br>표시 | LG IVI<br>`0x84A2` | `B3[3:0]`<br>8 B | `DatcPe04.datcRearModeDisp` | 0 OFF · 1 상체 · 2 상체/발 · 3 발<br>0~3 | LG 전용<br>ODEX `0x11DCE2`<br>DATC_PE_04 |
