> **REVIA 1.0.0** · 차량 자료 수신용 `diag.php`를 운영합니다. 나머지 서비스는 개발용입니다.

# REVIA 카카오맵 검색 서버

`search.php`는 PHP 8.1 이상과 cURL을 사용한다. [카카오맵 REST API](https://developers.kakao.com/docs/ko/kakaomap/rest-api)의 키워드 장소 검색과 주소 검색에만 연결한다. 클라이언트에서 제공하는 외부 URL은 받지 않는다.

## 서버 설치

1. [카카오디벨로퍼스](https://developers.kakao.com/)에서 해당 앱의 카카오맵 API를 켜고 [무료 쿼터 적용 여부](https://developers.kakao.com/docs/ko/kakaomap/common)를 확인한다. 플랫폼 키 화면의 REST API 키를 사용한다.
2. 웹 문서 루트 밖에 PHP 전용 디렉터리를 만든다. PHP가 읽을 수 있는 `kakao.key`에 키 한 줄을 저장하고, 같은 디렉터리에 요청 횟수를 기록할 수 있게 한다. 키는 APK·웹앱·배포 압축 파일·저장소에 포함하지 않는다.
3. PHP 실행 환경의 `REVIA_SEARCH_DIR`을 해당 디렉터리의 절대경로로 지정한다. 환경 변수를 쓸 수 없으면 배포용 사본의 `__REVIA_SEARCH_DIRECTORY__`만 절대경로로 바꾼다. PHP가 처리되는 HTTPS 사이트의 `/revia/search.php`로 게시한다.
4. 허용된 출처는 설치형 사이트 `https://reikop.io`와 차량 화면 `http://revia.local:8797`, 같은 포트를 쓰는 사설 IPv4 HTTP 주소다. 설치형 앱은 같은 디렉터리의 검색 서버로 요청한다. 차량용 앱에서 운영 주소를 바꿀 때는 화면의 검색 URL과 Stream의 연결 정책을 함께 변경한다.
5. `python3 webapp/tests/search.py`로 임시 모의 서버를 시험할 수 있다. PHP 경로를 지정하려면 환경 변수 `PHP`를 사용한다. 실제 키는 필요 없다.

## 운영 기준

- 요청 본문은 `{"q":"검색어"}` 형식이다. 서버는 형식에 따라 주소 또는 장소 검색을 먼저 요청하고 후보가 없으면 다른 API를 한 번 호출한다. 기본 검색과 입력 중 추천은 위치를 보내지 않는다. 거리순 검색에 동의하면 `{"q":"주유소","near":{"lat":37.555,"lon":126.971}}` 형식을 쓴다. 휴대폰에서 소수점 셋째 자리까지 반올림하며 서버도 범위와 자릿수를 확인한다. 키워드 검색에는 경도 x, 위도 y와 `sort=distance`를 사용한다. 주소 API에는 위치를 전달하지 않고 받은 주소 후보 간의 직선거리를 브라우저에서 비교한다. 차량 식별값은 보내지 않는다.
- 출처 검사만으로 공개 서버의 호출자를 식별할 수 없다. 서버 전체에서 분당 60회, 한국 시간 하루 10,000회까지 검색 요청을 받는다. 검색 1회당 카카오 API 호출은 최대 두 번이다. 이 수치는 앱 서버의 자체 설정이다. 429는 호출 제한, 503은 키·권한·서버 설정, 502는 외부 서비스나 서버 오류를 나타낸다.
- 서버는 검색어·검색 기준 위치·응답을 파일로 보관하지 않는다. 횟수 파일에는 시간대와 건수만 기록한다. 프록시에서도 본문과 인증 헤더를 로그에 남기지 않는다.
- [카카오 안내](https://devtalk.kakao.com/t/id/153403)에 따라 앱은 검색 결과를 일시적으로 표시한다. 카카오에서 받은 이름·주소·좌표는 즐겨찾기·CSV·백업에 넣지 않는다. 기존 저장 장소와 사용자가 직접 입력한 좌표는 별도로 유지한다.

## 영수증 인식 파일 (`ocr.php`)

차량 화면(`http://revia.local:8797`과 사설 IPv4 `:8797`)이 블루투스 대신 인터넷으로 인식기를 받도록 같은 폴더의 `paddle-1.bin`~`paddle-9.bin`만 CORS 헤더와 함께 내려준다. 다른 경로는 404다. 정적 파일은 `scripts/deploy_revia.py`가 올리고, `ocr.php`는 별도로 한 번 올린다. 차량 화면은 첫 접속 후 한 번만 받아 APK에 내장된 해시로 검증한 뒤 저장하고 이후 다시 받지 않는다.

## 차량 데이터와 블루투스 진단

PHP 8.1 이상과 zlib이 필요합니다. HTTPS 사이트에 `/revia/diag.php`를 배치하고 웹 루트 밖의 쓰기 가능한 비공개 경로를 `REVIA_SEARCH_DIR`에 지정하세요. 환경 변수가 없으면 배포 사본의 `__REVIA_SEARCH_DIRECTORY__`만 바꾸세요. 관리자 계정이나 검색 API 키는 필요 없습니다.

- 차량 앱은 최대 2 MiB raw deflate 보고서를 직접 POST합니다. 접수번호는 `X-N-Diag: v1 <번호>`로 보냅니다. HSCAN2 보고서 내부 번호도 일치해야 합니다. 블루투스 진단 QR 조립은 같은 HTTPS 출처의 페이지에서 처리합니다.
- 수신 파일은 지정한 경로 아래 `revia/diag/`에 접수번호를 붙인 gzip으로 저장합니다. 웹에서 내려받을 수 없습니다. 같은 번호와 같은 원문은 재저장하지 않으며 내용이 다르면 HTTP 409가 됩니다. 최대 500건, 60일을 넘긴 파일은 다음 유효 보고서 접수 시 정리합니다. 장기간 미사용 시에도 정리하려면 운영자가 이 폴더의 만료 파일을 정기 삭제하세요.
- `php -l webapp/search/diag.php`와 `python3 webapp/tests/diag.py`로 로컬 수신과 중복·충돌 응답을 확인합니다. GET 성공만으로 저장 가능 여부를 판단할 수 없습니다. 실차 자료 대신 식별 가능한 합성 시험 보고서를 이용하세요.

### 소유자 클라우드 알림

`intake-status.php`는 Mac이 꺼져 있을 때도 소유자의 클라우드 작업이 접수함을 확인하도록 제공하는 읽기 전용 경로입니다. 배포 사본에 비공개 저장 경로와 별도 256비트 토큰의 SHA-256을 설정합니다. 웹사이트 배포 비밀번호를 클라우드 작업에 넣지 않습니다. 조회 토큰은 `Authorization: Bearer` 헤더로만 전달합니다. 실제 접수번호·제품명·차종·원본 신호는 응답하지 않으며 알림용 불투명 식별자, 자료 종류와 접수 시각만 반환합니다. 명시적인 모의 보고서는 제외합니다.

별도 비공개 저장소 `reikop/revia-intake-watch`의 GitHub Actions는 매시 37분 실행을 요청하고, ChatGPT 클라우드 작업은 매시 25분에 해당 저장소의 `state/intake.json`을 읽습니다. GitHub 예약 실행에는 지연·누락이 있으며 실제로 약 5~8시간 간격이 관찰돼, 매시간 갱신이나 알림 도착을 보장하지 않습니다. 정상 요약의 유효 기간은 원본·중계 조회 시각 중 이른 쪽부터 12시간이며 `fresh_until`에 함께 기록합니다. 조회 토큰은 해당 저장소의 Actions secret에 보관합니다. ChatGPT 작업은 마지막으로 알린 접수 시각과 같은 시각의 불투명 식별자를 비공개 작업 상태에 저장해 중복을 막습니다. 실제 조회 오류는 바로 별도 판정하고, 정상 요약의 12시간 초과는 서버 장애가 아닌 갱신 지연으로 알립니다. 같은 장애·지연에는 한 번만 알리고, 더 새로운 정상 원본 조회가 확인돼야 알림 상태를 초기화합니다. 오래된 요약이나 조회 실패를 현재 접수 0건으로 처리하지 않습니다. 이 경로는 파일 생성·삭제·만료 정리를 하지 않습니다. `python3 webapp/tests/intake_status.py`로 인증, 개인정보 제외, 모의 자료 제외와 읽기 전용 동작을 확인합니다. 조회 토큰은 소스에 넣지 않습니다.

`intake-status.php` exposes authenticated, read-only metadata while the Mac is off. Configure the private storage path and a separate token hash in the deployed copy. Only bearer-header authentication is accepted. A GitHub Actions job in the separate private repository `reikop/revia-intake-watch` requests hourly refreshes at minute 37; actual schedule delivery can be delayed or dropped, and observed gaps were about 5-8 hours. Hourly delivery is not guaranteed. Valid snapshots expire 12 hours after the earlier source or relay check, recorded in `fresh_until`. The ChatGPT cloud task reads them through the authenticated GitHub connector. Failed reads and delayed refreshes are distinct from an empty inbox, and each ongoing incident is reported once until a newer successful source check proves recovery. The token stays in an Actions secret. Responses contain opaque cursors, report types and receipt times, excluding explicit synthetic reports. Receipt IDs, model names and raw signals are never returned. No diagnostic files are changed. Private task state prevents repeat notifications. Run `python3 webapp/tests/intake_status.py` for local checks.

## 서킷 순위 (`laps.php`)

`where.php`와 같은 전용 디렉터리(`REVIA_SEARCH_DIR`)를 쓰고, PHP 8.1 이상과 PDO SQLite가 필요하다. `/revia/laps.php`로 한 번 게시한다(정적 배포 대상이 아니다).

- 처음 요청 때 같은 디렉터리에 `laps.key`(차대번호 HMAC 키, 0600)와 `laps.sqlite`를 만든다. 키를 잃으면 모든 차가 기존 순위와 분리되므로 디렉터리를 백업한다.
- 쓰기는 내비만 한다(`Origin` 헤더가 있는 POST는 거부). 읽기(GET)는 설치형 앱, 차량 화면, 사설 IPv4 `:8797`에서 허용한다. 분당 240회 쓰기 제한, 차 5,000대 제한.
- `python3 webapp/tests/laps.py`로 임시 서버에서 차대번호 해시 저장, 닉네임 중복, 토큰 소유, 최고 기록 갱신, 순위, CORS를 시험한다.

## 와인딩 순위 (`laps.php`)

- PHP 8.1 이상, PDO SQLite, mbstring이 필요하다. `python3 webapp/tests/laps.py`로 임시 디렉터리의 로컬 서버에서 검증한다.
- 정적 웹앱 ZIP과 별도로 `/revia/laps.php`에 설치한다. 서킷 순위 서버가 있다면 같은 `REVIA_SEARCH_DIR`의 `laps.key` 및 `laps.sqlite`를 유지한다. 서버는 최초 요청 때 없는 파일과 `drives` 테이블을 만든다. 이 디렉터리는 웹 루트 밖에서 PHP 계정만 접근하도록 하고 키와 데이터베이스를 함께 백업한다. 요청 본문과 인증 헤더는 로그에서 제외한다.
- 공개 읽기는 `GET ?road=hangye_ab`처럼 코스 ID와 방향을 지정한다. `lists[0]`은 완주, 나머지는 A 쪽부터 매긴 섹터별 순위다. 내비는 등록 후 소유 토큰과 누적 횟수를 전송한다. 각 항목은 기존 값보다 클 때만 갱신해 재전송 시 중복을 막는다. 서버는 토큰 소유와 입력 형식을 검증하며 실제 주행 여부는 내비의 GPS 판정에 의존한다.

## 드래그 순위

같은 `laps.php`에서 `GET ?drag=1`로 종목별 20명까지 조회한다. 별도 참여 동의를 받은 내비가 `op=drag`로 각 종목 최고 기록과 해당 주행의 요약을 보낸다. `drag`와 `drag_runs`는 차량·종목 키로 연결한다. 한 종목의 기록이 개선되면 그 종목의 주행 요약만 같은 트랜잭션에서 교체한다.

`best` 배열은 반응·0–60·0–100·201 m 시간(ms)과 통과 속도(km/h) 순서다. 각 `runs` 항목의 쉼표 구분 정수는 해당 주행의 다섯 결과, 출발 RPM, 최고 RPM, 최고 속도에 이어 최대 8개의 변속을 담는다. 각 변속은 이전 단·새 단·경과 ms·km/h·변속 전 RPM·변속 후 RPM 순이다. 미수신은 -1이다.
