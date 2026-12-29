# REVIA 이용 통계

## 참여와 중단

**설정 → 정보 → 익명 통계 → 동의하고 참여**를 선택하면 통계 전송을 시작합니다. 기본값은 꺼짐입니다. 같은 화면의 **참여 중단**을 누르면 전송 대기 자료와 월별 값을 삭제합니다. 설치, 계기판, 휴대폰 연결과 OTA는 참여 여부에 관계없이 사용할 수 있습니다. 이 설정은 차량의 설정 백업에 포함되지 않습니다.

기존 1.2.0 이하 앱은 이 기능을 지원하지 않습니다. 과거 기록은 소급해서 만들지 않습니다. 휴대폰 인터넷 연결이 없으면 전송이 늦어지거나 누락될 수 있습니다. 날짜는 한국 시간 기준입니다.

| 항목 | 집계 기준 |
|---|---|
| 설치 확인 | Android에서 실제 실행 중인 REVIA 계기판의 설치 버전을 확인합니다. 참여할 때의 버전과 이후 새로 확인한 버전을 각각 한 번 셉니다. 업데이트도 포함됩니다. 실행되지 않은 설치, 단순 다운로드, 같은 버전 덮어쓰기는 확인할 수 없습니다. |
| 첫 사용 | 참여 후 계기판·플로팅·웹앱을 처음 사용한 경우입니다. 앱 데이터를 유지한 채 다시 참여해도 첫 사용이 늘지 않습니다. |
| 일간·월간 활성 | 해당 날짜 또는 해당 달에 계기판, 플로팅이나 연결된 웹앱을 사용한 기기를 중복 없이 추정합니다. 휴대폰 인터넷만 자동 연결된 경우는 활성에서 제외합니다. |
| 앱 연결 | 내비가 휴대폰 웹앱 사용을 감지한 횟수입니다. 30초 이내의 재연결은 이어서 셉니다. 앱을 차와 연결하지 않고 휴대폰에서만 사용한 횟수는 빠집니다. |
| 휴대폰 연결 | 선택한 휴대폰과 블루투스 인터넷 공유가 연결되어 내비에 주소가 할당된 횟수입니다. 주소가 바뀌면 새 연결로 셀 수 있습니다. |
| 버전·차종 분포 | 각 활성 기기의 가장 최근 사용일 기준입니다. 같은 날 버전이 여러 개면 높은 버전으로 한 번 셉니다. 차종은 내비 제품에 따른 추정 분류입니다. 목록과 일치하지 않으면 기타로 표시합니다. |
| OTA 설치 | 설치를 요청한 뒤 패키지 버전과 파일 검증 결과를 셉니다. 설치 실패·취소·검증 실패는 실패에 포함합니다. 버전 조회나 다운로드만 한 경우는 제외합니다. |

## 개인정보와 보관

내비는 통계 전용 무작위 값을 월마다 새로 만들고, 날짜·앱 버전·차종 분류와 위의 일별 누적값을 HTTPS로 `reikop.io/revia/usage.php`에 보냅니다. 같은 달의 요청을 연결해 중복을 줄이므로 월 단위로 가명 처리된 통계입니다. 앱 데이터 초기화, 재설치 또는 참여 중단 후 재참여 시에는 중복될 수 있습니다.

통계 요청에는 차대번호, 전화번호, 위치, 기기 일련번호, 블루투스 주소, 원본 차량 신호, 진단 번호, 순위 토큰을 넣지 않습니다. 통신 과정에서 서버와 네트워크 중계자는 접속 IP를 볼 수 있습니다. 이 통계 서비스는 IP를 데이터베이스에 저장하지 않습니다.

전송 대상은 오늘과 지난 7일입니다. 앱은 집계와 전송 시 오래된 자료를 정리합니다. 참여 중단 후에도 같은 설치와 첫 사용을 다시 세지 않기 위해 내비에는 버전 코드와 첫 사용 여부만 남습니다. 이미 전송된 자료에는 중단 처리가 소급되지 않습니다. 서버는 월별 무작위 값을 비밀 키로 변환해 저장하고 조회·접수 때 최근 40일만 유지합니다. 비공개 알림 저장소와 ChatGPT 보고서에는 집계 결과만 남으며 각각의 기록 보관 기간이 적용됩니다. 소규모 그룹은 한 대일 수도 있습니다.

## 운영 확인

- 서버에는 `webapp/search/usage.php`를 별도로 배포합니다. 웹 루트 밖의 전용 저장 경로 아래 `revia/`에 SQLite를 사용합니다. 배포 사본에 저장 경로와 별도 256비트 소유자 조회 토큰의 SHA-256을 설정합니다. 요청 본문과 인증 헤더는 로그에서 제외합니다.
- 조회는 인증 헤더가 있는 GET만 받습니다. POST는 입력 형식과 요청량을 제한하고 기기별 하루 누적값의 최댓값을 저장합니다. 참여 기기를 서버에서 인증하지 않으므로 위조 가능성이 있어 통계는 참고용입니다.
- 비공개 클라우드 작업은 매시 17분에 갱신을 요청합니다. 예약 실행은 지연될 수 있습니다. 저녁 보고서는 원본 확인 시각을 표시하고 최신 조회 실패나 12시간 초과 시 집계 불가로 처리합니다. 당일 수치는 중간 집계이며 지연 전송으로 과거 수치도 달라질 수 있습니다.
- 로컬에서 `python3 webapp/tests/usage.py`와 `python3 -m unittest discover -s tests -p test_usage.py`를 실행해 검증합니다. 운영 집계에는 시험 자료를 전송하지 않습니다.

## English

Choose **Settings → About → Usage stats → Agree and share** to participate. Sharing is off by default. **Stop sharing** clears queued counts and monthly tags. The choice is independent of other features and excluded from settings exports. Releases up to 1.2.0 do not send these counts.

An install confirmation counts a dashboard version observed through Android after consent, including upgrades. First use counts the first participating session per app data store. Active devices are estimated from dashboard, floating or connected web app use. The phone internet link and actual web app sessions are separate counts. Browser reconnects within 30 seconds count as one session. Version and model groups use the most recent active day and the highest version that day. Model groups are approximate. OTA counts cover installation outcomes, including verification after a restart.

Each HTTPS submission to `reikop.io/revia/usage.php` carries a new random tag each calendar month, the Korean date, app version, model group and daily counters. Reports can be linked within that month. Rejoining, reinstalling or clearing app data may inflate estimates. No VIN, phone number, GPS, device serial, Bluetooth address, raw readings, diagnostic ID or ranking token is sent in usage reports. The network and server can see the connection IP. The usage database does not store it.

The app sends only today and the prior seven days. On withdrawal it keeps only a version code and a first-use flag to avoid double counting. Already submitted reports are unaffected. The server stores a keyed digest of the monthly tag and prunes rows older than the latest 40 calendar days on reads and writes. Only totals reach the private report repository and ChatGPT, each with its own history. Small groups may contain a single device. The counts are voluntary, unauthenticated estimates. An unavailable or stale report is distinct from zero.
