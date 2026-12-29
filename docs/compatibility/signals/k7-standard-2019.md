<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 기아 K7 표준형 · 2019 · koecn

[차량 비교](README.md) · [전체 근거](evidence/k7-standard-2019/README.md) · [CSV](k7-standard-2019.csv)

LG 계기판의 대체 필드·주행 모드와 추가 원시값을 독립적으로 대조했다. 추가 코드는 단위와 실차 송신 여부가 미확인이다.

주소는 시험한 입력 기준입니다. B0이 첫 바이트이며 대괄호는 비트입니다. 여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. 파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.

## 주행

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **P 위치**<br>상태 | CarInfo<br>`getCarIF` | `문자 [9]` | `CarInfoManager.getCarIF` | 1 P<br>0, 1만 | 공용<br>키 11 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **P 위치**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 11 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 1 P<br>0, 1만 | 공용<br>CarIF 변경 알림 · 인수 1은 키 11 · 인수 2는 0 또는 1 |
| **P 위치**<br>상태 | LG IVI<br>`0x8610` | `B2[6]`<br>11 B | `PeriodicAvnStatus.carIf2` | 1 P<br>0, 1만 | 공용<br>ODEX `0x1ADD52`<br>MICOM `0x05BA8C`<br>PERIODIC_AVN_STATUS · CarIF 키 11 · getCarIF()[9] · 상태 비트 조립 위치 |
| **가속 페달**<br>코드 | LG IVI<br>`0x8813` | `B9`<br>10 B | `TmuEventCCanDataEMS2.CrEmsAccPedDepPc` | x<br>0~254 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1C79E6`<br>TMU_EVENT_C_CAN_DATA_EMS2 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **레버 보조 D**<br>위치 | LG IVI<br>`0x84A6` | `B6[0]`<br>8 B | `DatcPB01.cInhibitD` | 1 D<br>P/R/N/D 중 하나만 1 | 공용<br>ODEX `0x153EAA`<br>DATC_P_B_01 |
| **레버 보조 N**<br>위치 | LG IVI<br>`0x84A6` | `B6[1]`<br>8 B | `DatcPB01.cInhibitN` | 1 N<br>P/R/N/D 중 하나만 1 | 공용<br>ODEX `0x153E9A`<br>DATC_P_B_01 |
| **레버 보조 P**<br>위치 | LG IVI<br>`0x84A6` | `B6[2]`<br>8 B | `DatcPB01.cInhibitP` | 1 P<br>P/R/N/D 중 하나만 1 | 공용<br>ODEX `0x153E8A`<br>DATC_P_B_01 |
| **레버 보조 R**<br>위치 | LG IVI<br>`0x84A6` | `B6[3]`<br>8 B | `DatcPB01.cInhibitR` | 1 R<br>P/R/N/D 중 하나만 1 | 공용<br>ODEX `0x153E7A`<br>DATC_P_B_01 |
| **변속 레버**<br>위치 | LG IVI<br>`0x84D7` | `B0[3:0]`<br>8 B | `CanGwChassisPe1.cInhibitState` | 0 P · 1 L · 2 2단 위치 · 3 3단 위치 · 4 DS · 5 D · 6 N · 7 R · 8 M · 12 패들<br>열거된 값만 | 공용<br>ODEX `0x1462D2`<br>CAN_GW_CHASSIS_PE_1 · 실제 단수와 별도 · 공용 DS는 D, L·2·3·패들은 LG 화면만 |
| **속도 단위**<br>코드 | LG IVI<br>`0x84ED` | `B5[6:5]`<br>8 B | `GwCluP.CfCluSpeedUnit` | x<br>0~2 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x16F79C`<br>GW_CLU_P · 추가 원시값 · 실제 수신과 배율 미확인 |
| **주행 모드**<br>모드 | LG IVI<br>`0x84D5` | `B6[2:0]`<br>8 B | `CanCluPe01.cDrivingModeState` | 1 NORMAL · 2 SPORT · 3 ECO · 4 SNOW<br>1~4만 · 별도 표시 플래그 없음 | 공용<br>ODEX `0x13CBAE`<br>CAN_CLU_PE_01 · 0 예약 · 5 미확인 · 공용은 NORMAL·SPORT·ECO만 · 3초 만료 · 나머지 유효 모드는 LG 화면 전용 |
| **차량 속도**<br>km/h | CarInfo<br>`onPeriodicAVNStatusInfo` | `인수 1` | `ICarIFListener.onPeriodicAVNStatusInfo` | x<br>0~254 · IGN 켜짐 | 공용<br>IVI와 중복 제거 |
| **차량 속도**<br>km/h | LG IVI<br>`0x8610` | `B3`<br>11 B | `PeriodicAvnStatus.speed` | x<br>0~254 · IGN 켜짐 | 공용<br>ODEX `0x1ADD64`<br>MICOM `0x05D450`<br>PERIODIC_AVN_STATUS · 1.5초 만료 · GP−0x772D · 단위 기본 적용 |
| **차량 속도**<br>코드 | LG IVI<br>`0x84ED` | `B5[0]+B6`<br>8 B | `GwCluP.CfCluDisplaySpeed` | x<br>0~510 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x16F7C4`<br>GW_CLU_P · 추가 원시값 · 실제 수신과 배율 미확인 |
| **차량 속도**<br>코드 | LG IVI<br>`0x8812` | `B8`<br>10 B | `TmuEventCCanDataEMS1.CrEmsVehSpdKmh` | x<br>0~254 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1C739E`<br>TMU_EVENT_C_CAN_DATA_EMS1 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **후진 기어**<br>상태 | CarInfo<br>`getCarIF` | `문자 [3]` | `CarInfoManager.getCarIF` | 1 후진<br>0, 1만 | LG 전용<br>키 5 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **후진 기어**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 5 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 1 후진<br>0, 1만 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 5 · 인수 2는 0 또는 1 |
| **후진 기어**<br>상태 | LG IVI<br>`0x8610` | `B1[4]`<br>11 B | `PeriodicAvnStatus.carIf1` | 1 후진<br>0, 1만 | LG 전용<br>ODEX `0x1ADD40`<br>PERIODIC_AVN_STATUS · CarIF 키 5 · getCarIF()[3] · 개별 조립 위치 미확정 |

## 전원

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ACC**<br>상태 | CarInfo<br>`onACCInfo` | `인수 1` | `ICarIFListener.onACCInfo` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>IGN과 별도 · 메시지 바이트 미확정 |
| **배터리 SOC**<br>코드 | LG IVI<br>`0x84D7` | `B3`<br>8 B | `CanGwChassisPe1.batSoc` | x<br>0~254 · 아래 센서 상태 3개 모두 0 | 원시값<br>ODEX `0x146324`<br>CAN_GW_CHASSIS_PE_1 · 백분율 미확정 |
| **배터리 센서 무효 상태**<br>코드 | LG IVI<br>`0x84D7` | `B4[5:4]`<br>8 B | `CanGwChassisPe1.batSnsrInvalid` | x<br>0~2 · 3초 만료 | 원시값<br>ODEX `0x146334`<br>CAN_GW_CHASSIS_PE_1 · 센서 오류·상태·무효가 모두 0일 때만 SOC 허용 · 코드 3은 표시 보류 |
| **배터리 센서 상태**<br>코드 | LG IVI<br>`0x84D7` | `B4[3:2]`<br>8 B | `CanGwChassisPe1.batSnsrState` | x<br>0~2 · 3초 만료 | 원시값<br>ODEX `0x146344`<br>CAN_GW_CHASSIS_PE_1 · 센서 오류·상태·무효가 모두 0일 때만 SOC 허용 · 코드 3은 표시 보류 |
| **배터리 센서 응답 오류**<br>코드 | LG IVI<br>`0x84D7` | `B4[1:0]`<br>8 B | `CanGwChassisPe1.batSnsrError` | x<br>0~2 · 3초 만료 | 원시값<br>ODEX `0x146354`<br>CAN_GW_CHASSIS_PE_1 · 센서 오류·상태·무효가 모두 0일 때만 SOC 허용 · 코드 3은 표시 보류 |
| **배터리 전압**<br>V | LG IVI<br>`0x8610` | `B9+B10`<br>11 B | `PeriodicAvnStatus.battVoltagAd` | x×3.3/4096×6+0.05<br>1~4094 · 1.5초 만료 | 공용<br>ODEX `0x1ADDFA`<br>MICOM `0x05D48E`<br>PERIODIC_AVN_STATUS · GP−0x76FE · ADC도 표시 |
| **시동 IGN**<br>상태 | CarInfo<br>`getCarIF` | `문자 [14]` | `CarInfoManager.getCarIF` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>키 16 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **시동 IGN**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 16 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>CarIF 변경 알림 · 인수 1은 키 16 · 인수 2는 0 또는 1 |
| **시동 IGN**<br>상태 | LG IVI<br>`0x8610` | `B2[1]`<br>11 B | `PeriodicAvnStatus.carIf2` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>ODEX `0x1ADD52`<br>MICOM `0x05BA2A`<br>PERIODIC_AVN_STATUS · CarIF 키 16 · getCarIF()[14] · 상태 비트 조립 위치 |
| **전원 상태 코드**<br>코드 | LG IVI<br>`0x8610` | `B0`<br>11 B | `PeriodicAvnStatus.powerState` | x<br>0~254 · IGN 켜짐 · 1.5초 만료 | 원시값<br>ODEX `0x1ADD30`<br>MICOM `0x05D438`<br>PERIODIC_AVN_STATUS · IGN·ACC와 별도 · B0 저장 분기 중 하나 · 전원 코드별 의미 미확인 |

## 센서

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **온도 센서 1**<br>°C | LG IVI<br>`0x8610` | `B5+B6`<br>11 B | `PeriodicAvnStatus.tempSensorAd11` | √(2196200+(1.8639−v)×10⁶/3.88)−1481.96<br>1~4094 · −55~150°C | LG 전용<br>ODEX `0x1ADDA0`<br>MICOM `0x05D46A`<br>PERIODIC_AVN_STATUS · v=x×3.3/4096 · GP−0x7702 · 장착 위치 미상 · ADC도 표시 |
| **온도 센서 2**<br>°C | LG IVI<br>`0x8610` | `B7+B8`<br>11 B | `PeriodicAvnStatus.tempSensorAd12` | √(2196200+(1.8639−v)×10⁶/3.88)−1481.96<br>1~4094 · −55~150°C | LG 전용<br>ODEX `0x1ADDCC`<br>MICOM `0x05D47C`<br>PERIODIC_AVN_STATUS · v=x×3.3/4096 · GP−0x7700 · 장착 위치 미상 · ADC도 표시 |
| **외기 온도**<br>°C | LG IVI<br>`0x84A3` | `B0`<br>8 B | `DatcP2.datcAmbientTempC` | x×0.5−41<br>2~253 | 공용<br>ODEX `0x153672`<br>DATC_P_2 |
| **외기 온도**<br>°C | LG IVI<br>`0x84A7` | `B0`<br>8 B | `GwDatcP5.datcAmbientTempC` | x×0.5−41<br>2~253 | 공용<br>ODEX `0x16FBE6`<br>GW_DATC_P_5 |
| **외기 온도**<br>코드 | LG IVI<br>`0x84D5` | `B0`<br>8 B | `CanCluPe01.cluOutTempC` | x<br>0~254 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x13CB4C`<br>CAN_CLU_PE_01 · 추가 원시값 · 실제 수신과 배율 미확인 |

## 엔진

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공회전 목표**<br>코드 | LG IVI<br>`0x8813` | `B3`<br>10 B | `TmuEventCCanDataEMS2.CrEmsIdlTgtSpdRpm` | x<br>0~254 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1C794A`<br>TMU_EVENT_C_CAN_DATA_EMS2 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **냉각수 온도**<br>코드 | LG IVI<br>`0x8814` | `B3`<br>10 B | `TmuEventCCanDataEMS3.CrEmsEngColTempC` | x<br>0~254 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1C80E2`<br>TMU_EVENT_C_CAN_DATA_EMS3 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **엔진 상태 코드**<br>코드 | LG IVI<br>`0x84D7` | `B2[2:0]`<br>8 B | `CanGwChassisPe1.engStat` | x<br>0~6 | 원시값<br>ODEX `0x146312`<br>CAN_GW_CHASSIS_PE_1 · RPM과 별도 |
| **엔진 회전수**<br>코드 | LG IVI<br>`0x8812` | `B5+B4`<br>10 B | `TmuEventCCanDataEMS1.CrEmsEngSpdRpm` | x<br>0~65534 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1C7366`<br>TMU_EVENT_C_CAN_DATA_EMS1 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **오일 온도**<br>코드 | LG IVI<br>`0x8815` | `B3`<br>10 B | `TmuEventCCanDataEMS6.CrEmsEngoilTempC` | x<br>0~254 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1C8A44`<br>TMU_EVENT_C_CAN_DATA_EMS6 · 추가 원시값 · 실제 수신과 배율 미확인 |

## 트립

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **누적 거리**<br>코드 | LG IVI<br>`0x84ED` | `B1+B2+B3`<br>8 B | `GwCluP.COdometer` | x<br>0~16777214 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x16F764`<br>GW_CLU_P · 추가 원시값 · 실제 수신과 배율 미확인 |
| **누적 거리**<br>코드 | LG IVI<br>`0x84D6` | `B5+B6+B7`<br>8 B | `CanCluP05.cluOdometer` | x<br>0~16777214 | 원시값<br>ODEX `0x13BE3E`<br>CAN_CLU_P_05 · 환산 단위 미확정 |
| **순간 연비**<br>코드 | LG IVI<br>`0x84D6` | `B3[5:0]+B4[7:4]`<br>8 B | `CanCluP05.cluIfc` | x<br>0~1022 | 원시값<br>ODEX `0x13BE00`<br>CAN_CLU_P_05 · 환산 단위 미확정 |
| **연료 부족 경고**<br>상태 | CarInfo<br>`getCarIF` | `문자 [12]` | `CarInfoManager.getCarIF` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>키 14 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **연료 부족 경고**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 14 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>CarIF 변경 알림 · 인수 1은 키 14 · 인수 2는 0 또는 1 |
| **연료 부족 경고**<br>상태 | LG IVI<br>`0x84A4` | `B1[3:2]`<br>8 B | `DatcPe05.datcLowFuelWarn` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>ODEX `0x15925E`<br>DATC_PE_05 |
| **연료 부족 경고**<br>상태 | LG IVI<br>`0x8610` | `B2[3]`<br>11 B | `PeriodicAvnStatus.carIf2` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>ODEX `0x1ADD52`<br>MICOM `0x05BA60`<br>PERIODIC_AVN_STATUS · CarIF 키 14 · getCarIF()[12] · 상태 비트 조립 위치 |
| **연료 부족 경고**<br>상태 | LG IVI<br>`0x84D5` | `B5[4:3]`<br>8 B | `CanCluPe01.cfCluLowfuelWarning` | 0 꺼짐 · 1 켜짐<br>0, 1만 | 공용<br>ODEX `0x13CB7E`<br>CAN_CLU_PE_01 |
| **연료 소비 코드**<br>코드 | LG IVI<br>`0x8813` | `B6+B5`<br>10 B | `TmuEventCCanDataEMS2.CrEmsFueCon_uL` | x<br>0~65534 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1C79AC`<br>TMU_EVENT_C_CAN_DATA_EMS2 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **주행 가능 거리**<br>코드 | LG IVI<br>`0x84D6` | `B0+B1[7:4]`<br>8 B | `CanCluP05.cluDte` | x<br>0~4094 | 원시값<br>ODEX `0x13BD90`<br>CAN_CLU_P_05 · 환산 단위 미확정 |
| **주행 가능 거리 경고**<br>상태 | LG IVI<br>`0x84D6` | `B1[3:2]`<br>8 B | `CanCluP05.cluDteWarn` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x13BDA0`<br>CAN_CLU_P_05 |
| **트립 단위**<br>단위 | LG IVI<br>`0x84D6` | `B1[1:0]`<br>8 B | `CanCluP05.cluTripUnit` | 0 km · 1 mi<br>0, 1만 | 원시값<br>ODEX `0x13BDB0`<br>CAN_CLU_P_05 |
| **평균 연비**<br>코드 | LG IVI<br>`0x84D6` | `B2+B3[7:6]`<br>8 B | `CanCluP05.cluAfc` | x<br>0~1022 | 원시값<br>ODEX `0x13BDD8`<br>CAN_CLU_P_05 · 환산 단위 미확정 |

## 차체

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **계기판 밝기**<br>단계 | LG IVI<br>`0x84D5` | `B6[7:3]`<br>8 B | `CanCluPe01.cluRheostatLvl` | x<br>1~20 | LG 전용<br>ODEX `0x13CB9E`<br>CAN_CLU_PE_01 |
| **도어 종합**<br>상태 | CarInfo<br>`getCarIF` | `문자 [13]` | `CarInfoManager.getCarIF` | 0 닫힘 · 1 열림<br>0, 1만 | LG 전용<br>키 15 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **도어 종합**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 15 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 닫힘 · 1 열림<br>0, 1만 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 15 · 인수 2는 0 또는 1 |
| **도어 종합**<br>상태 | LG IVI<br>`0x8610` | `B2[2]`<br>11 B | `PeriodicAvnStatus.carIf2` | 0 닫힘 · 1 열림<br>0, 1만 | LG 전용<br>ODEX `0x1ADD52`<br>MICOM `0x05BA48`<br>PERIODIC_AVN_STATUS · CarIF 키 15 · getCarIF()[13] · 상태 비트 조립 위치 |
| **미등**<br>표시 | LG IVI<br>`0x84D8` | `B3[3:2]`<br>8 B | `CanGwIpmPe1.cTailLampActivity` | 1 꺼짐 · 2 켜짐<br>1, 2만 | 공용<br>ODEX `0x14B510`<br>CAN_GW_IPM_PE_1 |
| **오토 홀드**<br>표시 | LG IVI<br>`0x84D7` | `B5[2:0]`<br>8 B | `CanGwChassisPe1.avhLamp` | 0 OFF · 1 이상 · 2 작동 · 3 대기<br>0~3 | LG 전용<br>ODEX `0x146366`<br>CAN_GW_CHASSIS_PE_1 |
| **운전석 문**<br>상태 | LG IVI<br>`0x84D5` | `B5[1:0]`<br>8 B | `CanCluPe01.cDRVDRSW` | 0 닫힘 · 1 열림<br>0, 1만 | 공용<br>ODEX `0x13CB8E`<br>CAN_CLU_PE_01 |
| **조도 센서 유무**<br>상태 | CarInfo<br>`getCarIF` | `문자 [15]` | `CarInfoManager.getCarIF` | 0 미장착 · 1 장착<br>0, 1만 | LG 전용<br>키 17 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **조도 센서 유무**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 17 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 미장착 · 1 장착<br>0, 1만 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 17 · 인수 2는 0 또는 1 |
| **조도 센서 유무**<br>상태 | LG IVI<br>`0x8610` | `B2[0]`<br>11 B | `PeriodicAvnStatus.carIf2` | 0 미장착 · 1 장착<br>0, 1만 | LG 전용<br>ODEX `0x1ADD52`<br>MICOM `0x05BA12`<br>PERIODIC_AVN_STATUS · CarIF 키 17 · getCarIF()[15] · 상태 비트 조립 위치 |
| **조명**<br>상태 | CarInfo<br>`getCarIF` | `문자 [1]` | `CarInfoManager.getCarIF` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>키 3 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **조명**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 3 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 3 · 인수 2는 0 또는 1 |
| **조명**<br>상태 | LG IVI<br>`0x8610` | `B1[6]`<br>11 B | `PeriodicAvnStatus.carIf1` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x1ADD40`<br>MICOM `0x05B98C`<br>PERIODIC_AVN_STATUS · CarIF 키 3 · getCarIF()[1] · 상태 비트 조립 위치 |
| **조명 PWM**<br>코드 | CarInfo<br>`onPeriodicAVNStatusInfo` | `인수 2` | `ICarIFListener.onPeriodicAVNStatusInfo` | x<br>0~255 | 원시값<br>조명 PWM |
| **조명 PWM**<br>코드 | LG IVI<br>`0x8610` | `B4`<br>11 B | `PeriodicAvnStatus.illPwm` | x<br>0~255 | 원시값<br>ODEX `0x1ADD76`<br>MICOM `0x05D458`<br>PERIODIC_AVN_STATUS · GP−0x7714 · 백분율로 환산하지 않음 |
| **주야간**<br>상태 | CarInfo<br>`getCarIF` | `문자 [7]` | `CarInfoManager.getCarIF` | 0 야간 · 1 주간<br>키 17 = 1 | LG 전용<br>키 9 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **주야간**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 9 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 야간 · 1 주간<br>키 17 = 1 | LG 전용<br>CarIF 변경 알림 · 인수 1은 키 9 · 인수 2는 0 또는 1 |
| **주야간**<br>상태 | LG IVI<br>`0x8610` | `B1[0]`<br>11 B | `PeriodicAvnStatus.carIf1` | 0 야간 · 1 주간<br>키 17 = 1 | LG 전용<br>ODEX `0x1ADD40`<br>MICOM `0x05BA06`<br>PERIODIC_AVN_STATUS · CarIF 키 9 · getCarIF()[7] · 상태 비트 조립 위치 |
| **주차 브레이크**<br>상태 | CarInfo<br>`getCarIF` | `문자 [2]` | `CarInfoManager.getCarIF` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>키 4 · 16자 이진 문자열 · 첫 문자 인덱스 0 · 주기 IVI 수신 중에는 조회값 무시 |
| **주차 브레이크**<br>상태 | CarInfo<br>`onETCStatusChangeInfo` | `키 4 · 인수 2` | `ICarIFListener.onETCStatusChangeInfo` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>CarIF 변경 알림 · 인수 1은 키 4 · 인수 2는 0 또는 1 |
| **주차 브레이크**<br>상태 | LG IVI<br>`0x84D8` | `B0[3:2]`<br>8 B | `CanGwIpmPe1.cParkingBrakeSw` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>ODEX `0x14B49E`<br>CAN_GW_IPM_PE_1 |
| **주차 브레이크**<br>상태 | LG IVI<br>`0x84D7` | `B0[5:4]`<br>8 B | `CanGwChassisPe1.cPBrakeStatus` | 1 해제 · 2 작동<br>1, 2만 | 공용<br>ODEX `0x1462C2`<br>CAN_GW_CHASSIS_PE_1 |
| **주차 브레이크**<br>상태 | LG IVI<br>`0x84A4` | `B1[1:0]`<br>8 B | `DatcPe05.datcParkingBrake` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>ODEX `0x15926E`<br>DATC_PE_05 |
| **주차 브레이크**<br>상태 | LG IVI<br>`0x8610` | `B1[5]`<br>11 B | `PeriodicAvnStatus.carIf1` | 0 해제 · 1 작동<br>0, 1만 | 공용<br>ODEX `0x1ADD40`<br>MICOM `0x05B9AA`<br>PERIODIC_AVN_STATUS · CarIF 키 4 · getCarIF()[2] · 상태 비트 조립 위치 |

## 바퀴

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **TPMS 경고 코드**<br>코드 | LG IVI<br>`0x880D` | `B2[1:0]`<br>10 B | `TmuEventCCanDataTPMS11.TpmsWLamp` | x<br>0~2 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1D6176`<br>TMU_EVENT_C_CAN_DATA_TPMS11 · 추가 원시값 · 실제 수신과 배율 미확인 · 압력값과 별도 |
| **뒤 오른쪽 휠**<br>코드 | LG IVI<br>`0x84A6` | `B4[3:0]+B5`<br>8 B | `DatcPB01.cWheelRr` | x<br>0~4094 | 원시값<br>ODEX `0x153E6A`<br>DATC_P_B_01 · 속도·공기압 환산 미확정 |
| **뒤 오른쪽 휠**<br>코드 | LG IVI<br>`0x882E` | `B9[5:0]+B8`<br>10 B | `TmuEventCCanDataWHL_SPD11.WhlSpdRR` | x<br>0~16382 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1D6BD8`<br>TMU_EVENT_C_CAN_DATA_WHL_SPD11 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **뒤 왼쪽 휠**<br>코드 | LG IVI<br>`0x84A6` | `B3+B4[7:4]`<br>8 B | `DatcPB01.cWheelRl` | x<br>0~4094 | 원시값<br>ODEX `0x153E42`<br>DATC_P_B_01 · 속도·공기압 환산 미확정 |
| **뒤 왼쪽 휠**<br>코드 | LG IVI<br>`0x882E` | `B7[5:0]+B6`<br>10 B | `TmuEventCCanDataWHL_SPD11.WhlSpdRL` | x<br>0~16382 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1D6BA2`<br>TMU_EVENT_C_CAN_DATA_WHL_SPD11 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **앞 오른쪽 휠**<br>코드 | LG IVI<br>`0x84A6` | `B1[3:0]+B2`<br>8 B | `DatcPB01.cWheelFr` | x<br>0~4094 | 원시값<br>ODEX `0x153E1A`<br>DATC_P_B_01 · 속도·공기압 환산 미확정 |
| **앞 오른쪽 휠**<br>코드 | LG IVI<br>`0x882E` | `B5[5:0]+B4`<br>10 B | `TmuEventCCanDataWHL_SPD11.WhlSpdFR` | x<br>0~16382 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1D6B70`<br>TMU_EVENT_C_CAN_DATA_WHL_SPD11 · 추가 원시값 · 실제 수신과 배율 미확인 |
| **앞 왼쪽 휠**<br>코드 | LG IVI<br>`0x84A6` | `B0+B1[7:4]`<br>8 B | `DatcPB01.cWheelFl` | x<br>0~4094 | 원시값<br>ODEX `0x153DF2`<br>DATC_P_B_01 · 속도·공기압 환산 미확정 |
| **앞 왼쪽 휠**<br>코드 | LG IVI<br>`0x882E` | `B3[5:0]+B2`<br>10 B | `TmuEventCCanDataWHL_SPD11.WhlSpdFL` | x<br>0~16382 · 전 비트 1 제외 · 3초 만료 | 원시값<br>ODEX `0x1D6B3E`<br>TMU_EVENT_C_CAN_DATA_WHL_SPD11 · 추가 원시값 · 실제 수신과 배율 미확인 |

## 공조

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공조 표시 단위**<br>단위 | LG IVI<br>`0x84A1` | `B0[5:4]`<br>8 B | `DatcPe03.datcTempUnit` | 0 °C · 1 °F<br>0, 1만 | LG 전용<br>ODEX `0x155F32`<br>DATC_PE_03 |
| **난방**<br>상태 | LG IVI<br>`0x84A1` | `B6[5:4]`<br>8 B | `DatcPe03.datcHeatDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x15608A`<br>DATC_PE_03 |
| **내기 순환**<br>상태 | LG IVI<br>`0x84A1` | `B1[3:2]`<br>8 B | `DatcPe03.datcIntakeDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x155F72`<br>DATC_PE_03 |
| **동기화**<br>표시 | LG IVI<br>`0x84A4` | `B3[3:0]`<br>8 B | `DatcPe05.datcSyncDisp` | 1 켜짐 · 2 꺼짐<br>1, 2만 | LG 전용<br>ODEX `0x1592AE`<br>DATC_PE_05 |
| **동승석 설정 온도**<br>°C | LG IVI<br>`0x84A0` | `B4`<br>8 B | `DatcPe02.datcPsTempDispC` | 14+x×0.5<br>2~52 · 앱 표시 범위 | LG 전용<br>ODEX `0x1547FA`<br>DATC_PE_02 · 실내 실측 온도와 별도 |
| **동승석 자동**<br>상태 | LG IVI<br>`0x84A2` | `B4[7:6]`<br>8 B | `DatcPe04.datcAutoDispPs` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x157A4A`<br>DATC_PE_04 |
| **뒷유리 열선**<br>상태 | LG IVI<br>`0x84A4` | `B6[1:0]`<br>8 B | `DatcPe05.datcRrDefLed` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x159336`<br>DATC_PE_05 |
| **보조 송풍**<br>단계 | LG IVI<br>`0x84A1` | `B6[3:0]`<br>8 B | `DatcPe03.datcSubBlowerDisp` | 0 OFF · 1~9 → 0~8단<br>0~9 | LG 전용<br>ODEX `0x15609C`<br>DATC_PE_03 |
| **스마트 환기**<br>표시 | LG IVI<br>`0x84A1` | `B4[7:6]`<br>8 B | `DatcPe03.datcSmartVentDisp` | 0 OFF · 1 ON · 2 CO₂<br>0~2 | LG 전용<br>ODEX `0x156008`<br>DATC_PE_03 |
| **앞유리 성에 제거**<br>상태 | LG IVI<br>`0x84A1` | `B4[5:4]`<br>8 B | `DatcPe03.datcFrDefLed` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x156018`<br>DATC_PE_03 |
| **에어컨**<br>상태 | LG IVI<br>`0x84A1` | `B2[1:0]`<br>8 B | `DatcPe03.datcAcDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x155FC2`<br>DATC_PE_03 |
| **운전석 설정 온도**<br>°C | LG IVI<br>`0x84A0` | `B0`<br>8 B | `DatcPe02.datcDrTempDispC` | 14+x×0.5<br>2~52 · 앱 표시 범위 | LG 전용<br>ODEX `0x1547B4`<br>DATC_PE_02 · 실내 실측 온도와 별도 |
| **운전석 전용**<br>상태 | LG IVI<br>`0x84A1` | `B4[3:2]`<br>8 B | `DatcPe03.datcDriverOnlyDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x156028`<br>DATC_PE_03 |
| **자동 공조**<br>상태 | LG IVI<br>`0x84A1` | `B1[1:0]`<br>8 B | `DatcPe03.datcAutoDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x155F82`<br>DATC_PE_03 |
| **자동 김서림 제거**<br>상태 | LG IVI<br>`0x84A1` | `B5[3:2]`<br>8 B | `DatcPe03.datcAdsDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x156068`<br>DATC_PE_03 |
| **좌우 독립**<br>상태 | LG IVI<br>`0x84A1` | `B3[1:0]`<br>8 B | `DatcPe03.datcDualDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x155FF8`<br>DATC_PE_03 |
| **주 송풍**<br>단계 | LG IVI<br>`0x84A1` | `B7[3:0]`<br>8 B | `DatcPe03.datcMainBlowerDisp` | 0 OFF · 1~9 → 0~8단<br>0~9 | LG 전용<br>ODEX `0x1560C0`<br>DATC_PE_03 |
| **후석 송풍**<br>단계 | LG IVI<br>`0x84A4` | `B2[3:0]`<br>8 B | `DatcPe05.datcRearBlowerDisp` | 0 OFF · 1~9 → 0~8단<br>0~9 | LG 전용<br>ODEX `0x15928E`<br>DATC_PE_05 |
| **후석 우측 설정 온도**<br>°C | LG IVI<br>`0x84A0` | `B5`<br>8 B | `DatcPe02.datcRearPsTempDispC` | 14+x×0.5<br>2~52 · 앱 표시 범위 | LG 전용<br>ODEX `0x15480C`<br>DATC_PE_02 · 실내 실측 온도와 별도 |
| **후석 자동**<br>상태 | LG IVI<br>`0x84A4` | `B1[7:6]`<br>8 B | `DatcPe05.datcRearAutoDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x15923E`<br>DATC_PE_05 |
| **후석 좌측 설정 온도**<br>°C | LG IVI<br>`0x84A0` | `B1`<br>8 B | `DatcPe02.datcRearDrTempDispC` | 14+x×0.5<br>2~52 · 앱 표시 범위 | LG 전용<br>ODEX `0x1547C4`<br>DATC_PE_02 · 실내 실측 온도와 별도 |

## 좌석·공기

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **CO₂ 감지**<br>상태 | LG IVI<br>`0x84A2` | `B0[7:6]`<br>8 B | `DatcPe04.datcCo2OnOffStatus` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x1579BA`<br>DATC_PE_04 |
| **CO₂ 경고**<br>상태 | LG IVI<br>`0x84A1` | `B5[7:6]`<br>8 B | `DatcPe03.datcCo2Warning` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x156048`<br>DATC_PE_03 |
| **공기질 단계**<br>단계 | LG IVI<br>`0x84A2` | `B2[7:4]`<br>8 B | `DatcPe04.datcAqsLevelOut` | 0 OFF · 1~5 단계<br>0~5 | LG 전용<br>ODEX `0x157A0A`<br>DATC_PE_04 |
| **공기질 센서 표시**<br>상태 | LG IVI<br>`0x84A1` | `B2[3:2]`<br>8 B | `DatcPe03.datcAqsDisp` | 0 꺼짐 · 1 켜짐<br>0, 1만 | LG 전용<br>ODEX `0x155FB2`<br>DATC_PE_03 |
| **동승석 열선**<br>단계 | LG IVI<br>`0x84A4` | `B4[6:4]`<br>8 B | `DatcPe05.datcPsSeatWarmerDisp` | 1 OFF · 2~4 → 1~3단<br>1~4 · 0 초기화 제외 | LG 전용<br>ODEX `0x1592C0`<br>DATC_PE_05 |
| **동승석 통풍**<br>단계 | LG IVI<br>`0x84A4` | `B5[6:4]`<br>8 B | `DatcPe05.datcPsVentSeatDisp` | 1 OFF · 2~4 → 1~3단<br>1~4 · 0 초기화 제외 | LG 전용<br>ODEX `0x1592E4`<br>DATC_PE_05 |
| **동승석 풍향**<br>표시 | LG IVI<br>`0x84A1` | `B7[7:4]`<br>8 B | `DatcPe03.datcPsModeDisp` | 0 OFF · 1 상체 · 2 상체/발 · 3 발 · 4 유리/발 · 5 최대 제습 · 6 자동 제습 · 7 유리/상체 · 8 유리/발 · 9 전체 · 10 유리<br>0~10 | LG 전용<br>ODEX `0x1560AE`<br>DATC_PE_03 |
| **운전석 열선**<br>단계 | LG IVI<br>`0x84A4` | `B2[6:4]`<br>8 B | `DatcPe05.datcDrSeatWarmerDisp` | 1 OFF · 2~4 → 1~3단<br>1~4 · 0 초기화 제외 | LG 전용<br>ODEX `0x15927E`<br>DATC_PE_05 |
| **운전석 통풍**<br>단계 | LG IVI<br>`0x84A4` | `B5[2:0]`<br>8 B | `DatcPe05.datcDrVentSeatDisp` | 1 OFF · 2~4 → 1~3단<br>1~4 · 0 초기화 제외 | LG 전용<br>ODEX `0x1592F6`<br>DATC_PE_05 |
| **운전석 풍향**<br>표시 | LG IVI<br>`0x84A1` | `B0[3:0]`<br>8 B | `DatcPe03.datcModeDisp` | 0 OFF · 1 상체 · 2 상체/발 · 3 발 · 4 유리/발 · 5 최대 제습 · 6 자동 제습 · 7 유리/상체 · 8 유리/발 · 9 전체 · 10 유리<br>0~10 | LG 전용<br>ODEX `0x155F42`<br>DATC_PE_03 |
| **이온 클린**<br>표시 | LG IVI<br>`0x84A1` | `B5[5:4]`<br>8 B | `DatcPe03.datcIonClean` | 0 OFF · 1 CLEAN · 2 ION<br>0~2 | LG 전용<br>ODEX `0x156058`<br>DATC_PE_03 |
| **후석 우측 풍향**<br>표시 | LG IVI<br>`0x84A2` | `B3[7:4]`<br>8 B | `DatcPe04.datcRearPsModeDisp` | 0 OFF · 1 상체 · 2 상체/발 · 3 발<br>0~3 | LG 전용<br>ODEX `0x157A2A`<br>DATC_PE_04 |
| **후석 좌측 풍향**<br>표시 | LG IVI<br>`0x84A2` | `B3[3:0]`<br>8 B | `DatcPe04.datcRearModeDisp` | 0 OFF · 1 상체 · 2 상체/발 · 3 발<br>0~3 | LG 전용<br>ODEX `0x157A3A`<br>DATC_PE_04 |
