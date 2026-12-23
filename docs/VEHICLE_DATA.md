# REVIA 차량 데이터 수집

새 차종을 등록하려면 속도·RPM 등 차량 신호가 어떤 값으로 전달되는지 확인할 데이터가 필요합니다. 보내주신 데이터를 분석해 해당 차량에서 계기판이 정상 작동하도록 최대한 빠르게 지원하겠습니다.

REVIA 전용 수신 서버는 아직 배포하지 않았습니다. 현재 수집과 로컬 삭제를 시험할 수 있습니다.

개발판에서 `jsn_kr` 이외의 지원 내비에 표시됩니다. 기존 계기판의 상단 전체 목록이나 설정 왼쪽에서 **차량 데이터 수집**을 누릅니다. 주행 기록과 즐겨찾기는 그대로 유지됩니다. 설치기에서 별도 모드를 고를 필요가 없습니다.

1. 정차한 상태에서 내비 제품명을 확인합니다. `pd_kr`이면 i30 PD를 제안합니다. 제품명으로 연식이나 차량 한 대를 특정할 수 없습니다. 차종과 연식 모두 선택 사항이며 잘못 표시되면 수정할 수 있습니다. 차대번호와 연락처는 입력하지 마세요.
2. **수집 시작**을 누릅니다. 이 화면을 벗어나면 수집이 멈추며 저장된 구간은 이어서 모을 수 있습니다. 블루투스 연결 없이도 수집됩니다.
3. 진행률은 내비에서 수신한 신호 중 분석할 수 있는 구간을 기준으로 합니다. 1초에 유효한 표본 4개 이상이 600ms 이상에 걸쳐 있고, 신호 슬롯이 3개 이상이며 그중 2개 이상의 값이 변해야 합니다. 60개 구간이 모이면 수집을 멈춥니다. 100%는 첫 분석용 분량을 채웠다는 뜻입니다. 특정 신호 해독이나 주행 여부를 보증하지 않습니다.
4. 서버가 열리면 정차 후 휴대폰 블루투스 인터넷을 연결하고 **분석 자료 전송**을 누릅니다. 안내를 확인하고 **전송**을 선택하면 휴대폰 데이터를 사용해 전송합니다. 실패하면 내비에 남겨 다시 보낼 수 있습니다. **기록 삭제**는 내비에 있는 표본을 삭제합니다. 서버에 이미 보낸 자료에는 영향을 주지 않습니다.

## 전송 항목과 한계

내비 제품명, 직접 확인한 입력값, 무작위 접수번호, 각 구간의 상대 시각과 원본 HSCAN 표본을 HTTPS로 `reikop.io/revia/diag.php`에 보냅니다. 별도로 VIN, GPS 좌표나 휴대폰 정보를 조회해 넣지 않습니다. 해석되지 않은 원본 신호에 차량 식별 정보 등이 들어 있을 수 있습니다. REVIA 진단 자료와 같은 저장 공간을 사용하며 서버 코드는 총 500건까지 저장하고 60일을 넘긴 파일을 주기적으로 정리합니다. 전송은 선택 사항입니다.

순정 서비스가 제공하는 264바이트 C7 형식만 수신합니다. 신호를 받을 수 없거나 형식이 다르면 진행률이 오르지 않습니다. 수집 화면은 ECU에 진단 요청이나 제어 명령을 보내지 않습니다. OBD 고장 코드 조회와 차종별 신호 해석은 포함하지 않습니다.

## English

To support a new model, we need samples to identify signals such as speed and RPM. We’ll analyze the data you send and work to get the dashboard running properly in your vehicle as soon as possible.

The REVIA server is pending deployment. Local capture and deletion are available for testing.

On supported non-JSN units, choose **Vehicle data** in the main screen list or the settings sidebar. Park before operating the screen. The product code can suggest a model, for example i30 PD for `pd_kr`. Both model and year are optional. Do not enter personal identifiers.

Tap **Start** to record while this screen is open. Progress counts 60 valid one-second samples with multiple changing signal slots. Completion indicates enough data for an initial review. It does not establish signal meanings or prove the car moved. The collector only listens for supported passive C7 frames. It does not query the ECU or read fault codes.

Once uploads open, connect a phone, tap **Send report** and confirm. The upload uses mobile data. It includes the product code, optional fields, a random report ID, relative timing and raw vehicle frames, which may contain identifiers. The destination is `reikop.io/revia/diag.php` over HTTPS. The shared diagnostic store retains up to 500 reports and periodically removes files older than 60 days. **Delete** removes local samples only.

<a id="vehicle-list"></a>

## 지원 차량 목록 관리 · Maintaining the list

[vehicles.json](vehicles.json)에 내비 제품명(`product`), 한영 차종명(`ko`, `en`), 상태(`status`)를 기록합니다. 같은 제품명을 쓰는 차종도 별도 행으로 관리할 수 있습니다. 연식·사양에 따라 범위가 다르면 차종명에 함께 적습니다. 이 목록은 안내용이며 설치·실행 조건에 사용하지 않습니다.

- `samples_needed` · 데이터 수집 필요
- `development` · 신호 분석 또는 구현 중
- `testing` · 실차 검증 중
- `verified` · REVIA로 실차에서 동작을 확인한 범위만 표시합니다. 확인한 차종·연식·사양과 검증 근거를 변경 내역에 남깁니다.

저장소 루트에서 `python3 scripts/vehicle_list.py`를 실행하고 한영 README와 `docs/index.html`을 함께 커밋합니다. CI가 원본과 표시 목록이 일치하는지 확인합니다. 전송된 원본 데이터와 접수번호는 공개 목록에 넣지 않습니다.

Edit [vehicles.json](vehicles.json), run `python3 scripts/vehicle_list.py` and commit both READMEs and the Pages index together. Use `verified` only for configurations tested in a vehicle with REVIA. Keep submissions and receipt IDs private.
