# 현대 벨로스터 N JSN · 기존 코드 대조

[전체 주소](../veloster-n-jsn.md) · [다른 차량과 비교](../README.md) · [일반형·N 국내 마이컴 대조](veloster-js/README.md)

2026-12-29 REVIA 저장소의 국내형 `jsn_kr` 수신 코드를 기준으로 정리했다. 순정 라이브러리의 파일 오프셋은 이번에 대조하지 않았다. 주소 열에 API 이름, HSCAN 기능 번호 또는 응답 식별자를 썼다. 바이트 위치는 각 API에 전달된 데이터 기준이다.

| 근거 | 확인 범위 |
|---|---|
| [수신 서비스](../../../../apps/dashboard/src/io/reikop/revia/dashboard/VehicleDataClient.java) | BCM, VideoSetup, VehicleInfo, NMode, PGS 콜백명과 전달 인수 |
| [Telemetry](../../../../shared/src/io/reikop/revia/vehicle/Telemetry.java) | 속도 단위, 외기, 엔진, 페달, 조향, 압력, 타이어 온도, 경고등, 휠 데이터의 위치·변환·제외 조건 |
| [HSCAN 수신](../../../../apps/dashboard/src/io/reikop/revia/dashboard/HscanDataClient.java) | CID 0xC7과 하위 기능 번호. 표의 길이는 디코더가 분리한 항목 기준 |
| [에코 입력](../../../../shared/src/io/reikop/revia/vehicle/EcoReadings.java) | `accept`에서 읽는 원본의 위치. `에코` 표시는 에코 계산 또는 기록 경로에 사용한다는 뜻이다. |
| [이전 실차 기록](../../../RESEARCH_ko.md) · [환경](../../../STATUS.md) | 분리 전 JSN에서 계기판 공기압 psi 대조, 흡기 온도·배터리·조향 속도·휠 표시 기록이 있다. 제어 상태의 실제 개입 전환과 전체 신호의 정확도는 별도 검증이 필요하다. |

## 다른 차와 대조할 때

- `onNAddInfoReceived`에서 19 B와 40 B는 브레이크 압력 배치가 다르다. i30 PD에서 언급된 41 B 자료에는 이 배치를 적용하지 않는다.
- `0xC00B`는 BCM 응답의 식별자다. 타이어 온도는 23 B 응답의 헤더를 포함해 B8, B12, B16, B20 순으로 FL, FR, RR, RL이다. 공기압 배열은 FL, FR, RL, RR 순이다.
- 차속, 휠 속도, 후방 영상 표시와 후진 선택을 구분한다. 연료 부족 경고는 연료량이 아니다.
- 출력·토크·부스트처럼 여러 프레임에서 계산하는 표시는 단일 바이트 주소를 부여하지 않았다. 입력은 `Telemetry.rpm`, `gforce`, 계산은 `beginComputed`, `calculateObserved` 참조. e-LSD 후보값과 배기 온도도 확정 신호 목록에서 제외했다.
