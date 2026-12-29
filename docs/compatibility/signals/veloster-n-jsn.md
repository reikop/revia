<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 현대 벨로스터 N · JSN · jsn_kr

[차량 비교](README.md) · [전체 근거](evidence/veloster-n-jsn.md) · [CSV](veloster-n-jsn.csv)

REVIA에 남아 있는 JSN 수신 코드 기준이다. 과거 실차 기록은 분리 전 프로젝트에 한정되며 REVIA의 새 검증으로 취급하지 않는다.

주소는 시험한 입력 기준입니다. B0이 첫 바이트이며 대괄호는 비트입니다. 여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. 파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.

## 주행

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 작동**<br>상태 | HSCAN<br>`0xC7 / 0x5A` | `B1[2]`<br>8 B | `Telemetry.hscanJsn` | 1 작동<br>전체 FF 제외 | 공용 |
| **ESC 작동**<br>상태 | HSCAN<br>`0xC7 / 0x5A` | `B1[6]`<br>8 B | `Telemetry.hscanJsn` | 1 작동<br>전체 FF 제외 | 공용 |
| **TCS 작동**<br>상태 | HSCAN<br>`0xC7 / 0x5A` | `B1[1]`<br>8 B | `Telemetry.hscanJsn` | 1 작동<br>전체 FF 제외 | 공용 |
| **가속 페달**<br>% | HSCAN<br>`0xC7 / 0x73` | `B6`<br>8 B | `EcoReadings.accept` | x×0.390625<br>255 제외 | 에코 |
| **브레이크 압력**<br>bar | NMode<br>`onNAddInfoReceived` | `B0`<br>19 B | `Telemetry.additional` | 부호 있는 8비트<br>음수 제외 | 공용 |
| **브레이크 압력**<br>bar | NMode<br>`onNAddInfoReceived` | `B0+B1`<br>40 B | `Telemetry.additional` | x×0.1<br>65535 제외 | 공용 |
| **속도 단위**<br>단위 | NMode<br>`onSpeedTempUnitTempReceived` | `B0[0]`<br>≥3 B | `Telemetry.units` | 0 km/h · 1 mph<br>0, 1만 | 판정용 |
| **스로틀**<br>% | NMode<br>`onNAddInfoReceived` | `B6+B7`<br>19/40 B | `Telemetry.additional` | min(100, x×0.3906)<br>65535 제외 | 공용 |
| **실제 변속 단수**<br>단 | NMode<br>`onNAddInfoReceived` | `B4`<br>19/40 B | `Telemetry.additional` | x<br>1~6 · B5≠1 · 후방 화면 아님 | 공용 |
| **조향 속도**<br>°/s | HSCAN<br>`0xC7 / 0x53` | `B2`<br>5 B | `Telemetry.hscanJsn` | x×4<br>255 제외 | 공용 |
| **조향각**<br>° | NMode<br>`onNAddInfoReceived` | `B20+B21`<br>40 B | `Telemetry.additional` | 부호 있는 16비트 ×0.1<br>화면은 부호 반전 | 공용 |
| **종가속**<br>G | NMode<br>`onGForceDataReceived` | `B4+B5`<br>≥8 B | `Telemetry.gforce` | −(x×0.000127465−4.17677312)<br>B2[7:4]=0 · 65535 제외 | 공용 |
| **주행 모드**<br>코드 | NMode<br>`onIndividualDriveModeChanged` | `mCurrentDrviceMode` | `VehicleDataClient` | 순정 DriveMode 값<br>mIsValid 확인 | 공용<br>LG 모드 표와 별도 |
| **차량 속도**<br>km/h | HSCAN<br>`0xC7 / 0x10` | `B2[0]+B1`<br>4 B | `EcoReadings.accept` | x×0.5 · B2[1]=1이면 ×1.609344<br>511 제외 | 에코 |
| **차량 속도**<br>km/h | VehicleInfo<br>`onVehicleSpeedChanged` | `인수 1` | `Telemetry.speed` | 단위 0 → x · 1 → x×1.609344<br>단위 수신 · 0~510 | 공용 |
| **횡가속**<br>G | NMode<br>`onGForceDataReceived` | `B0+B1`<br>≥8 B | `Telemetry.gforce` | (x×0.000127465−4.17677312)<br>B2[3:0]=0 · 65535 제외 | 공용 |

## 전원

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **배터리 SOC**<br>% | HSCAN<br>`0xC7 / 0x07` | `B2`<br>8 B | `Telemetry.hscanJsn` | x<br>0~100 · B6[7]과 B7[7] 모두 0 | 공용 |
| **배터리 전압**<br>V | HSCAN<br>`0xC7 / 0x07` | `B4[5:0]+B3`<br>8 B | `Telemetry.hscanJsn` | x×0.001+6<br>x≤12000 · B6[7]과 B7[7] 모두 0 | 공용 |
| **시동 IGN**<br>상태 | BCM<br>`onIgnitionChanged` | `인수 1` | `BCMPowerListener` | false 꺼짐 · true 켜짐<br>boolean | 공용 |

## 센서

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **외기 온도**<br>°C | NMode<br>`onSpeedTempUnitTempReceived` | `B1 또는 B2`<br>≥3 B | `Telemetry.units` | 단위 1 → B1−40 · 2 → (B2−72)×5/9<br>B0[2:1]=1, B1≤100 또는 2, B2≤180 | 공용 |

## 엔진

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **공회전 목표**<br>rpm | HSCAN<br>`0xC7 / 0x2B` | `B5`<br>8 B | `EcoReadings.accept` | x×10<br>1~254 · 코드 기준 | 에코 |
| **냉각수 온도**<br>°C | NMode<br>`onOilCoolantTemperature` | `B1`<br>≥2 B | `Telemetry.temperatures` | x×0.75−48<br>255 제외 | 공용 |
| **단기 연료 보정**<br>% | HSCAN<br>`0xC7 / 0x2D` | `B0`<br>8 B | `EcoReadings.accept` | x×0.78125−100<br>1~254 | 에코 |
| **엔진 부하**<br>% | HSCAN<br>`0xC7 / 0x2C` | `B0`<br>8 B | `EcoReadings.accept` | x×100/255<br>동반 B3+B2가 1~65534 · 추정 | 에코 |
| **엔진 회전수**<br>rpm | HSCAN<br>`0xC7 / 0x20` | `B3+B2`<br>8 B | `EcoReadings.accept` | x×0.25<br>65535 제외 | 에코 |
| **엔진 회전수**<br>rpm | NMode<br>`onPowerTorqueTurboBoostReceived` | `B1+B2`<br>≥8 B | `Telemetry.rpm` | x×0.25<br>65535 제외 | 공용 |
| **연료 레일 압력**<br>bar | HSCAN<br>`0xC7 / 0x2D` | `B6+B5`<br>8 B | `EcoReadings.accept` | x×0.1<br>1~65534 | 에코 |
| **오일 온도**<br>°C | NMode<br>`onOilCoolantTemperature` | `B0`<br>≥2 B | `Telemetry.temperatures` | x×0.75−40<br>255 제외 | 공용 |
| **장기 연료 보정**<br>% | HSCAN<br>`0xC7 / 0x2D` | `B1`<br>8 B | `EcoReadings.accept` | x×0.78125−100<br>1~254 | 에코 |
| **점화 시기**<br>° | HSCAN<br>`0xC7 / 0x24` | `B6`<br>8 B | `EcoReadings.accept` | x×0.375−35.625<br>1~254 | 에코 |
| **흡기 매니폴드 절대압**<br>kPa | HSCAN<br>`0xC7 / 0x2D` | `B4`<br>8 B | `EcoReadings.accept` | x<br>1~254 | 에코 |
| **흡기 온도**<br>°C | HSCAN<br>`0xC7 / 0x23` | `B2`<br>8 B | `Telemetry.hscanJsn` | x×0.75−48<br>255 제외 | 공용 |

## 트립

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **연료 부족 경고**<br>상태 | HSCAN<br>`0xC7 / 0x12` | `B0[1:0]`<br>8 B | `Telemetry.hscanJsn` | 1 경고<br>경고등 판정만 | 공용 |
| **연료 유량**<br>L/h | HSCAN<br>`0xC7 / 0x76` | `B1+B0`<br>6 B | `EcoReadings.accept` | 누적 창 평균×0.04608<br>최소 20개 · 65535 제외 | 에코 |
| **주행 가능 거리**<br>km | HSCAN<br>`0xC7 / 0x12` | `B4[1:0]+B3`<br>8 B | `EcoReadings.accept` | x<br>B4[3:2]=1 · 1023 제외 | 에코 |
| **평균 연비**<br>환산값 | HSCAN<br>`0xC7 / 0x12` | `B1+B0[7:6]`<br>8 B | `EcoReadings.accept` | x×0.1<br>B0[4:3]=0 · 1023 제외 | 에코 |

## 차체

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **ABS 경고등**<br>표시 | HSCAN<br>`0xC7 / 0x5D` | `B0[0]`<br>4 B | `Telemetry.hscanJsn` | 1 켜짐<br>B0≠255 | 공용 |
| **TCS OFF 표시**<br>표시 | HSCAN<br>`0xC7 / 0x5D` | `B0[2:1]`<br>4 B | `Telemetry.hscanJsn` | 1 켜짐<br>B0≠255 | 공용 |
| **엔진 경고등**<br>표시 | HSCAN<br>`0xC7 / 0x22` | `B0[1]`<br>8 B | `Telemetry.hscanJsn` | 1 켜짐<br>B0≠255 | 공용 |
| **조명**<br>상태 | VideoSetup<br>`onIlluminateStatusChanged` | `인수 1` | `DayNight.oemIllum` | false 꺼짐 · true 켜짐<br>boolean | 공용 |
| **후방 카메라**<br>상태 | PGS<br>`onRVMViewStatusChanged` | `인수 1` | `Telemetry.rearView` | 1 또는 3 표시<br>후진 기어와 별도 | 공용 |

## 바퀴

| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |
|---|---|---|---|---|---|
| **뒤 오른쪽 공기압**<br>psi | NMode<br>`onNAddInfoReceived` | `B34+B35`<br>40 B | `Telemetry.pressures` | x<br>B22=1 · B23=0 · 0~100 | 공용<br>분리 전 JSN에서 계기판과 대조 |
| **뒤 오른쪽 타이어 온도**<br>°C | BCM 응답<br>`0xC00B` | `B16`<br>23 B | `Telemetry.tyreReply` | x−50<br>62 C0 0B 헤더 · 0과 255 제외 | 공용<br>사용자 선택 · 응답 시작 기준 · FL/FR/RR/RL 순서 |
| **뒤 오른쪽 휠**<br>km/h | HSCAN<br>`0xC7 / 0x6E` | `B7[5:0]+B6`<br>8 B | `Telemetry.hscanJsn` | x×0.03125<br>x<16352 | 공용<br>WHL_SPD11 · 상위 2비트 제외 |
| **뒤 오른쪽 휠**<br>km/h | NMode<br>`onNModeZeroSpeedChanged` | `B6+B7`<br>≥8 B | `Telemetry.wheels` | x×0.03125<br>환산값 511 미만 | 공용 |
| **뒤 왼쪽 공기압**<br>psi | NMode<br>`onNAddInfoReceived` | `B32+B33`<br>40 B | `Telemetry.pressures` | x<br>B22=1 · B23=0 · 0~100 | 공용<br>분리 전 JSN에서 계기판과 대조 |
| **뒤 왼쪽 타이어 온도**<br>°C | BCM 응답<br>`0xC00B` | `B20`<br>23 B | `Telemetry.tyreReply` | x−50<br>62 C0 0B 헤더 · 0과 255 제외 | 공용<br>사용자 선택 · 응답 시작 기준 · FL/FR/RR/RL 순서 |
| **뒤 왼쪽 휠**<br>km/h | HSCAN<br>`0xC7 / 0x6E` | `B5[5:0]+B4`<br>8 B | `Telemetry.hscanJsn` | x×0.03125<br>x<16352 | 공용<br>WHL_SPD11 · 상위 2비트 제외 |
| **뒤 왼쪽 휠**<br>km/h | NMode<br>`onNModeZeroSpeedChanged` | `B4+B5`<br>≥8 B | `Telemetry.wheels` | x×0.03125<br>환산값 511 미만 | 공용 |
| **앞 오른쪽 공기압**<br>psi | NMode<br>`onNAddInfoReceived` | `B30+B31`<br>40 B | `Telemetry.pressures` | x<br>B22=1 · B23=0 · 0~100 | 공용<br>분리 전 JSN에서 계기판과 대조 |
| **앞 오른쪽 타이어 온도**<br>°C | BCM 응답<br>`0xC00B` | `B12`<br>23 B | `Telemetry.tyreReply` | x−50<br>62 C0 0B 헤더 · 0과 255 제외 | 공용<br>사용자 선택 · 응답 시작 기준 · FL/FR/RR/RL 순서 |
| **앞 오른쪽 휠**<br>km/h | HSCAN<br>`0xC7 / 0x6E` | `B3[5:0]+B2`<br>8 B | `Telemetry.hscanJsn` | x×0.03125<br>x<16352 | 공용<br>WHL_SPD11 · 상위 2비트 제외 |
| **앞 오른쪽 휠**<br>km/h | NMode<br>`onNModeZeroSpeedChanged` | `B2+B3`<br>≥8 B | `Telemetry.wheels` | x×0.03125<br>환산값 511 미만 | 공용 |
| **앞 왼쪽 공기압**<br>psi | NMode<br>`onNAddInfoReceived` | `B28+B29`<br>40 B | `Telemetry.pressures` | x<br>B22=1 · B23=0 · 0~100 | 공용<br>분리 전 JSN에서 계기판과 대조 |
| **앞 왼쪽 타이어 온도**<br>°C | BCM 응답<br>`0xC00B` | `B8`<br>23 B | `Telemetry.tyreReply` | x−50<br>62 C0 0B 헤더 · 0과 255 제외 | 공용<br>사용자 선택 · 응답 시작 기준 · FL/FR/RR/RL 순서 |
| **앞 왼쪽 휠**<br>km/h | HSCAN<br>`0xC7 / 0x6E` | `B1[5:0]+B0`<br>8 B | `Telemetry.hscanJsn` | x×0.03125<br>x<16352 | 공용<br>WHL_SPD11 · 상위 2비트 제외 |
| **앞 왼쪽 휠**<br>km/h | NMode<br>`onNModeZeroSpeedChanged` | `B0+B1`<br>≥8 B | `Telemetry.wheels` | x×0.03125<br>환산값 511 미만 | 공용 |
