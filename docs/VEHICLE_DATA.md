# REVIA 차량 데이터 수집

새 차종을 등록하려면 속도·RPM 등 차량 신호가 어떤 값으로 전달되는지 확인할 데이터가 필요합니다. 보내주신 데이터를 분석해 해당 차량에서 계기판이 정상 작동하도록 최대한 빠르게 지원하겠습니다.

REVIA 전용 수신 서버가 운영 중입니다. 모의 보고서의 저장과 중복 접수를 확인했습니다. 실차에서 전송하는 과정은 검증 전입니다.

계기판은 기본으로 켜지며 사용자가 직접 꺼 둔 설정을 유지합니다. 정차 중 **전체 목록 → 차량 데이터 수집**에서 계기판을 끄고 켤 수 있습니다. 비JSN의 **전체 조망**은 유효한 값만 표시합니다. 자료 수집과 전송은 별도입니다.

![자동 게이지의 신호 대기 화면, 에뮬레이터](images/auto-wait-ko.png)

### 언제 어떻게 모으나요?

1. `jsn_kr` 이외의 호환 내비에서는 **설치 후 첫 실행부터** 자동으로 모읍니다. 통합 설치기가 여는 **내 앱**이나 계기판에서 시작합니다. 별도 설치 시 처음 앱을 실행해야 합니다. 화면 이동, 재부팅과 재실행 후에도 저장한 구간을 이어서 수집합니다. 수집에 휴대폰 연결은 필요 없습니다.
2. 정차 후 **전체 목록 → 차량 데이터 수집**에서 남은 구간을 확인합니다. **일시 정지**는 다시 시작할 때까지 유지됩니다. **기록 삭제**는 자동 수집을 멈추고 내비의 원본 표본과 접수 기록을 지웁니다. 서버에 보낸 자료는 지워지지 않습니다. 이전 개발판의 60초 표본은 새 보고서에 섞지 않으며 기록 삭제 시 함께 제거됩니다.
3. REVIA 1.2.0은 제품명이 일치하면 해당 차종을 제안합니다. 예를 들어 `pd_kr`이면 i30 PD가 표시됩니다. 차종과 연식은 선택 사항입니다. 제품명만으로 연식·사양을 알 수 없으므로 가능하면 확인해 주세요. 차대번호와 연락처는 입력하지 마세요.
4. 평소 주행 중 다음 구간을 채웁니다. 표본을 얻기 위해 운전 습관을 바꾸거나 주행 중 화면을 조작할 필요는 없습니다.

| 구간 | 필요한 표본 | 순정 속도 원시값에 따른 분류 |
| --- | --- | --- |
| 정차 | 20초 | 모두 0 |
| 저속 | 20초 | 1~14 범위 |
| 일반 주행 | 40초 | 15 이상 |
| 가속 | 10초 | 마지막 값이 처음보다 2 이상 큼 |
| 감속 | 10초 | 마지막 값이 처음보다 2 이상 작음 |

속도 단위를 미리 가정하지 않습니다. 가감속을 먼저 분류하며 한 구간은 한 번만 집계합니다. 한 종류가 가득 차면 그 종류는 더 저장하지 않습니다. 각 1초에 700ms 이상에 걸친 유효 표본 4~32개가 필요합니다. 표본 사이 간격은 최대 400ms이며 신호 슬롯 3개 이상 중 2개 이상이 변해야 합니다. 각 표본에는 5초 이내에 받은 유효한 순정 속도값이 필요합니다. 단순히 100초가 지났거나 정차 중 카운터만 바뀌어서는 완료되지 않습니다.

완료 전에는 전송 버튼이 비활성화됩니다. 100개 구간의 형식, 체크섬, 신호 변화, 구간 분류와 압축 크기를 다시 확인한 뒤 수집을 멈추고 **분석 자료 전송**을 켭니다. 휴대폰이 연결되지 않았다면 버튼으로 연결 화면을 엽니다. 정차 상태에서 **분석 자료 전송 → 전송**을 선택하면 1개 보고서를 보냅니다. 자동 전송하지 않습니다. 실패 시 자료를 보관하며 같은 입력값으로 재시도하면 같은 접수번호를 사용합니다. 성공 후에는 접수번호를 표시하고 재전송을 막습니다.

![차량 데이터 수집과 배치 선택, 에뮬레이터](images/gauge-settings-ko.png)

## 전송 항목과 한계

내비 제품명, 직접 확인한 입력값, 무작위 접수번호, 구간 분류, 각 표본의 상대 시각, 순정 속도 원시값과 수신 후 경과 시간, 원본 HSCAN 표본을 HTTPS로 `reikop.io/revia/diag.php`에 보냅니다. 별도로 VIN, GPS 좌표나 휴대폰 정보를 조회해 넣지 않습니다. 해석되지 않은 원본 신호에 차량 식별 정보 등이 들어 있을 수 있습니다. REVIA 진단 자료와 같은 저장 공간을 사용하며 서버 코드는 총 500건까지 저장하고 60일을 넘긴 파일은 다음 유효 보고서 접수 시 정리합니다. 전송은 선택 사항입니다.

순정 서비스가 제공하는 264바이트 C7 형식만 수신합니다. 신호를 받을 수 없거나 형식이 다르면 진행률이 오르지 않습니다. 수집 화면은 ECU에 진단 요청이나 제어 명령을 보내지 않습니다. 수집 자료에는 OBD 고장 코드나 계기판의 해석값을 넣지 않습니다.

<a id="trial"></a>

## 1.2.0 자동 게이지

[차종과 내비 제조사 자동 판별](GPS.md)은 표시 기능입니다. [내비 모델명 83개](GEN5_MODELS.md)가 모두 아래 신호 시험 대상에 해당하지는 않습니다. 기아 LG 내비의 실차 신호는 아직 확인되지 않았습니다.

정차 후 **전체 조망**을 여세요. 벨로스터 N 국내용은 원래 화면을 유지합니다. 다른 기기는 사용 가능한 신호만 표시합니다. **차량 데이터 수집 → 기본 배치로 전환**으로 기존 배치를 쓰거나, **전체 목록 → 차량 데이터 수집 → 자동 게이지로 전환**으로 돌아갑니다. 계기판을 직접 껐다면 **계기판 켜기**를 누르세요. 일반 신호는 2초가 지나거나 판별이 풀리면 숨깁니다. 타이어 온도는 별도 유효 시간을 적용합니다.

![15개 게이지 모의 입력, 800×480 에뮬레이터](images/auto-gauges-ko.png)

### 제품별 신호표가 없는 기기

이미 실행 중인 로컬 서비스에서 신호를 읽습니다. 264바이트 C7 프레임의 길이·체크섬·패딩과 슬롯별 길이를 검사합니다. [참조 형식 12가지](GPS.md) 중 하나만 일치하고 최근 2초 안의 전체 단서가 세 차례 독립적으로 확인돼야 합니다. PD·JS·JF PE 형식이면 속도·공기압 등 추가 항목도 별도 검사합니다. 나머지 아홉 형식은 회전수·냉각수 온도·전압 추정값만 표시합니다. 형식이 모순되거나 연결이 끊기면 재판별합니다. 타이어 온도를 요청하거나 N 모드 서비스를 사용하지 않습니다.

제품명 없이 공개 i30 PD 기록을 재생한 호스트 시험에서 7,172개 중 7,166개 프레임이 자동 판별 후 처리됐습니다. 속도 등 15개 항목에서 각각 3,579건을 읽었습니다. 아래 제품명 지정 시험과 구분하세요. 실제 LG 기기 등에서 신호 서비스가 없으면 **GPS 계기판**으로 위치 기반 속도와 거리를 볼 수 있습니다.

### 제품별 신호표가 있는 추가 5개 제품

| 대상 | 정확한 내비 제품명 | 검증 자료 |
| --- | --- | --- |
| i30 PD | `pd_kr` | 공개 주행 기록 재생과 모의 시험 |
| 벨로스터 JS | `js_kr` 추정 | 순정 JS 신호표와 모의 시험 |
| 아반떼 AD PE · 투싼 TL FL · 베뉴 QX | `adpe_kr` · `tlfl_kr` · `qx_kr` 추정 | 순정 JFPE 계열 신호표와 모의 시험 |

제품명과 264바이트 C7 형식을 확인하고 최근 2초 안에 차종별 CLU11·EMS11·EMS12·ECS11의 슬롯과 길이가 모두 맞아야 값을 표시합니다. 사용자가 입력하는 차종명이나 연식은 해석 방식을 바꾸지 않습니다. 순정 신호표에 해당 메시지가 있어도 사양에 따라 실제로 수신되지 않을 수 있습니다. 원본 수집은 그대로 유지됩니다.

- 기본 시험 항목은 차량 속도, 엔진 회전수, 냉각수·흡기 온도, 가속 페달(기존 스로틀 항목), 브레이크 압력, 횡·종가속도, 조향각·조향 속도, 배터리 전압, 네 바퀴 공기압입니다. 공기압의 바퀴별 순서는 추정이며 순정 계기와 대조가 필요합니다. JFPE 계열은 휠 속도도 시험합니다. N 모드 전용 서비스는 `jsn_kr`에서만 사용합니다.
- i30 PD의 **설정 → 주행 모드 → 타이어 온도**는 기본으로 꺼져 있습니다. 직접 켜고 유효한 공기압이 들어올 때만 BCM에 온도를 조회합니다. 확인한 23바이트 형식만 사용합니다. 온도는 [2026-11-18 후속 신호표](https://github.com/sung9155/i30-pd-dashboard/blob/aa371f30e503e04a8329d33fd20cce7ac0549bec/i30pd_port/SIGNALS.md#L87-L88)의 앞좌·앞우·뒤우·뒤좌 순서로 해석합니다. 나머지 신규 4개 차종에는 온도 조회를 보내지 않습니다.
- [i30 PD 공개 자료](https://github.com/sung9155/i30-pd-dashboard/blob/aa371f30e503e04a8329d33fd20cce7ac0549bec/i30pd_port/HSCAN_DECODE.md)의 10분 기록을 재생해 C7 7,172개와 위 15개 항목별 3,582개 값을 읽었습니다. 같은 프레임의 계기판 차속(CLU11)에서 엔진 ECU 차속(EMS11 VS)을 뺀 값은 평균 +4.80km/h, 범위 −2.38~+9.25km/h입니다. 계기판 차속을 그대로 사용합니다. 파일에는 별도 순정 속도 콜백과 온도 조회 응답이 없습니다. [온도 응답](https://github.com/sung9155/i30-pd-dashboard/blob/aa371f30e503e04a8329d33fd20cce7ac0549bec/i30pd_port/OBD_PROBE.md)은 별도 표본으로 시험했습니다. REVIA를 설치한 실차에서의 정확도는 미확인입니다.

## English

To support a new model, we need samples to identify signals such as speed and RPM. We’ll analyze the data you send and work to get the dashboard running properly in your vehicle as soon as possible.

The endpoint is live. Synthetic upload and duplicate handling have been tested. In-car delivery is unverified.

On supported non-JSN units, choose **Vehicle data** in the main screen list or the settings sidebar. Park before operating the screen. The product code can suggest a model, for example i30 PD for `pd_kr`. Both model and year are optional. Do not enter personal identifiers.

Local capture starts when My Apps or the dashboard first opens after installation. It runs in the background and resumes after reboot. Pause persists until you resume. Delete stops capture and removes local samples and receipt details. No phone is needed to collect.

Drive normally. Coverage requires 20 stationary seconds, 20 at low speed, 40 cruising, 10 accelerating and 10 decelerating. Each interval must contain changing, valid C7 samples and recent factory speed readings. Completion requires rechecking every interval and the compressed report size. Background collection makes no active ECU queries. Completion indicates readiness for analysis. Full compatibility requires in-car testing.

At 100%, capture stops and **Send report** is enabled. Park, connect a phone and confirm one upload. The report includes the product, optional model and year, receipt ID, interval type and relative timing, raw factory speed, sample age and raw vehicle frames, which may contain identifiers. Sending uses mobile data and HTTPS to `reikop.io/revia/diag.php`. The shared diagnostic store retains up to 500 reports and removes files older than 60 days at the next valid submission. Failed uploads can be retried. Successful uploads show the receipt and disable repeat sending.

![Layout and capture controls on an emulator](images/gauge-settings-en.png)

<a id="trial-en"></a>

## Auto gauges in 1.2.0

[Automatic identification](GPS.md#english) labels the vehicle and head unit. The [83 model names](GEN5_MODELS.md) cover a wider range than the signal profiles under test. Kia LG live data remains unverified.

On non-JSN units, Overview shows available readings. Choose **Vehicle data → Use classic layout** or **Use auto gauges** to switch. Explicitly disabled dashboards stay off. Capture is independent. Missing ordinary signals expire after two seconds.

![Simulated readings on an 800×480 emulator](images/auto-gauges-en.png)

The five trial products above check four recent C7 message shapes. Other products require three independent matches of one unique layout among 12. PD, JS and JF PE layouts can support extra gauges. Nine others display engine speed, coolant temperature and voltage estimates only. Changing a label never authorizes a decoder or tyre temperature request. Replaying the PD log without a model identified 7,166 of 7,172 frames after detection and 3,579 readings per channel. The next paragraph covers replay with the PD profile selected.

We replayed 7,172 frames from a public i30 PD drive and obtained 3,582 readings per channel for 15 channels. The displayed cluster speed averaged 4.80 km/h above the engine ECU speed. The wheel order for pressure needs confirmation. The PD temperature query is off by default. If enabled under **Settings → Drive mode → Tyre temperature**, it requires valid pressure and a matching BCM response. The PD temperature order is front left, front right, rear right, rear left, following the correction dated 2026-11-18. The four other trial models use provisional product names, have synthetic tests only and send no temperature queries. All five need in-car checks.

## 오프라인 표본 비교 · Offline replay

[개발용 빌드](BUILD.md)를 만든 뒤 저장소 루트에서 JDK 17로 실행합니다. `pd_kr`을 보고서의 실제 제품명으로 바꾸세요. 원본은 저장소 밖에 보관하세요.

After a [local build](BUILD.md), use JDK 17 and the exact product from the report. Keep reports outside the repository.

```sh
classes=build/local/build-dashboard/classes
javac -cp "$classes" -d build/replay scripts/VehicleReplay.java
java -cp "build/replay:$classes" io.reikop.revia.dashboard.VehicleReplay pd_kr /path/to/report.txt.gz
java -cp "build/replay:$classes" io.reikop.revia.dashboard.VehicleReplay auto /path/to/report.txt.gz
```

`VNDIAG1 HSCAN2` 보고서(일반 텍스트 또는 gzip)는 100개 구간별로 수신 상태를 초기화합니다. 500ms 이내에 받은 순정 속도 원시값과 정차·이동 여부를 비교합니다. `speedPairs`는 비교 쌍 수이고 `stopDisagreements`는 한쪽이 0이고 다른 쪽이 2 이상인 횟수입니다. 순정 원시값에 특정 단위를 가정하지 않습니다. PD 공개 `RAW` 로그의 시각은 재생용으로 80ms 간격을 부여합니다. 자동 보정이나 지원 상태 변경은 하지 않습니다.

The tool reads plain or gzipped HSCAN2 reports and prints aggregates. Each interval starts a fresh match. It compares stopped versus moving with recent OEM speed samples, without assuming their unit. PD RAW logs use synthetic 80 ms spacing and lack OEM callbacks. A separate comparison uses the PD engine ECU vehicle speed in km/h from the same frame. No changes are made to profiles, calibration or verification status.

<a id="vehicle-list"></a>

## 지원 차량 목록 관리 · Maintaining the list

[vehicles.json](vehicles.json)에 내비 제품명(`product`), 한영 차종명(`ko`, `en`), 상태(`status`)를 기록합니다. 같은 제품명을 쓰는 차종도 별도 행으로 관리할 수 있습니다. 연식·사양에 따라 범위가 다르면 차종명에 함께 적습니다. 이 목록은 제품별 신호표와 추천 차종을 관리합니다. 계기판의 기본 켜짐, 수신 신호에 따른 자동 판별과 기기군별 서명 업데이트는 별도입니다.

- `samples_needed` · 데이터 수집 필요
- `development` · 신호 분석 또는 구현 중
- `testing` · 실차 검증 중
- `verified` · REVIA로 실차에서 동작을 확인한 범위만 표시합니다. 확인한 차종·연식·사양과 검증 근거를 변경 내역에 남깁니다.

- `full` · 완벽 호환. 실차에서 아래 항목을 확인한 차종·연식·사양만 등록합니다. `docs/compatibility/` 아래에 개인 정보가 없는 검증 기록을 만들고 `evidence`에 파일명을 입력해야 목록을 생성할 수 있습니다.

**완벽 호환 확인 항목** — 실제 사양과 REVIA 버전, 시동·재시작 후 자동 연결과 복구, 주요 표시값과 단위의 순정 계기 비교, 주행 상태 전환, 지원 센서·경고·문 상태, 후방 화면 복귀와 내 앱·오디오 등 제공하는 기능을 확인합니다. 미확인 또는 오표시 항목이 있으면 검증 중으로 유지합니다. 표본만으로 해석할 수 없는 신호에는 추가 확인이 필요할 수 있습니다.

저장소 루트에서 `python3 scripts/vehicle_list.py`를 실행하고 한영 README, `docs/index.html`과 생성된 `VehicleProduct.java`의 신호표와 추천 차종을 함께 커밋합니다. `layout`은 제품별 해석 방식과 서명할 기존 제품 목록에 연결됩니다. 제품명이 추정이면 `provisional`을 유지하세요. 같은 제품명을 공유하는 행은 `layout`과 `suggest`가 일치해야 합니다. CI가 원본과 표시 목록이 일치하는지 확인합니다. 전송된 원본 데이터와 접수번호는 공개 목록에 넣지 않습니다.

Edit [vehicles.json](vehicles.json), run `python3 scripts/vehicle_list.py` and commit both READMEs, the Pages index and the generated dashboard defaults together. Use `verified` only for configurations tested in a vehicle with REVIA. Keep submissions and receipt IDs private.
