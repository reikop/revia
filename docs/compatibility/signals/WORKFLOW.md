# 차량 한 대를 분석하고 기록하는 순서

[비교표](README.md) · [K7 경제형 작성 예](evidence/k7-economy-2017/README.md) · [K7 표준형 대조 예](evidence/k7-standard-2019/README.md) · [차종 목록 관리](../../VEHICLE_DATA.md)

## 1. 사양과 작업 공간 구분

[국내 5세대 분석 순서](PRIORITY.md)에서 판매량이 많은 차명부터 한 사양씩 선택한다. [내비 모델 검색](priority.html)에서 배포 항목, 소프트웨어와 내비 모델명을 함께 확인한다. 판매량이 집계된 단위는 차명이다. 같은 차명의 어느 내비가 더 많이 팔렸는지는 미확인이다.

같은 차량도 연식과 내비 사양을 확인하고 별도 식별자를 정한다. 예를 들어 K7 경제형은 `k7-economy-2017`, 표준형은 `k7-standard-2019`다. 두 사양 모두 제품명이 `koecn`이므로 제품명만으로 신호를 복사하지 않는다.

- 원본 배포 파일과 사용자가 보관하는 자료는 임시 작업 폴더와 분리한다.
- 해당 사양의 임시 파일은 저장소 아래 `build/vehicle-work/<id>/` 한 곳에 둔다. 다른 차의 분석 자료, 공용 도구, 서명키는 넣지 않는다.
- 이 폴더의 [vehicles.json](vehicles.json)에 `id`, `name`, `variant`, `state`, `summary`를 추가한다. 신호 대조 전에는 `source`와 `evidence`를 비워 둔다. 이 목록은 분석 기록용이다. 사용자가 보는 지원 목록은 [별도 파일](../../vehicles.json)이다.

### 중복 마이컴 먼저 확인

목록의 크기와 CRC32로 다운로드를 검증한 뒤, 분석 전에 저장소 루트에서 같은 종류의 전체 파일을 한 번에 비교한다. 아래 경로는 실제 작업 폴더에 맞춘다.

```sh
python3 scripts/micom_matches.py build/vehicle-work/example/STD/micom_sw.bin build/vehicle-work/example/DA/micom_sw.bin
python3 scripts/micom_matches.py --partition build/vehicle-work/example/06_MICO_micom.bin
python3 scripts/micom_matches.py --mico-block build/vehicle-work/example/micom_6ja.bin
```

| 결과 | 처리 |
|---|---|
| `REUSE` | 독립 마이컴 또는 2 MiB 블록의 바이트 수와 SHA-256이 같은 종류의 기존 기록과 일치한다. 새 사양의 배포 경로와 일치 근거를 기록하고 기존 주소표를 연결한 뒤 다음 파일로 넘어간다. |
| `NEW` | 일치하는 분석 기록이 없다. 새로 조사하고 검증한 전체 파일만 [체크섬 목록](micom-hashes.csv)에 종류·바이트 수·SHA-256·근거 폴더명·파일 구분을 한 행으로 남긴다. |
| `DUPLICATE` | 같은 실행에서 먼저 나온 `NEW` 파일과 동일하다. 첫 파일만 분석하고 결과를 공유한다. |
| `PARTITION` | 전체 MICO 파티션이 일치한다. 여러 사양이 함께 들어 있으므로 해당 차량이 선택하는 구간과 주소 기준을 별도로 확인한다. |

입력은 완전한 독립 파일(`standalone`), 전체 MICO 파티션(`--partition`) 또는 [모닝](evidence/morning-ja/MICOM.md)처럼 이름과 시작 위치가 확인된 2 MiB 데이터 블록 전체(`--mico-block`)다. 블록은 48 B 머리글을 제외하며 한쪽 1 MiB만 등록하지 않는다. 블록 시작과 파티션 시작을 기준으로 한 오프셋을 구분한다. 배포 목록, `upgrade.lgk`, 부분 구간은 제외한다. K7 2019 표준형은 기존 기록에 전체 파티션 크기가 없어 `--partition`으로 전체 SHA-256만 대조한다. 동일 파일이어도 실차 탑재, 실제 내비 수신과 앱 호환성은 사양별로 확인한다. 이 목록은 분석용이며 앱·설치기에서 참조하지 않는다.

## 2. 근거와 신호 표 작성

근거 문서를 `evidence/<id>/README.md`에 둔다. 시험 일자, 연식·옵션, 내비 제품, Android API, 시험 파일의 이름과 SHA-256, 주소의 기준점, 검증한 조건 및 남은 의문을 적는다. 필요한 화면은 개인 정보를 확인한 뒤 이 폴더 안에 보관한다. 원본 바이너리, 분해 코드, 개인 식별값, 연결 기록 전체는 문서에 넣지 않는다.

신호를 확인하면 [빈 CSV](template.csv)를 `<id>.csv`로 복사해 수신 경로마다 한 행을 채운다. 차량 항목에 `"source": "<id>.csv"`와 `"evidence": "evidence/<id>/README.md"`를 추가한다. UTF-8을 사용하고 쉼표를 포함한 셀은 따옴표로 감싼다.

| 열 | 기준 |
|---|---|
| key, group, label | 의미가 같으면 기존 키, 분류, 표시명을 그대로 쓴다. 예를 들어 차량 속도는 `speed`, 레버 위치는 `selector`, 실제 단수는 `gear`다. |
| kind, address | LG IVI, HSCAN, Binder 콜백 등 경로 종류와 실제 식별자를 함께 적는다. CAN ID를 확인한 경우에만 CAN ID라고 쓴다. |
| length, position | 데이터 길이(B), 바이트와 비트 또는 인수 위치. B0은 첫 바이트다. B0[7:4]는 상위 네 비트다. B1+B0은 B1을 상위 바이트로 둔다. 콜백에 길이가 없으면 빈칸으로 둔다. |
| field | 순정 클래스와 필드명 또는 처리 메서드. 객체 내부 위치와 메시지 위치를 구분한다. |
| unit, formula, valid | 단위, 변환식, 비트 의미, 센티널·유효 조건을 적는다. 단위 미확정이면 `코드`를 쓰고 환산하지 않는다. |
| use | 공용, LG 전용, 판정용, 에코, 원시값, 미연동 등 사용 범위. 실차 검증 결과와 별도다. |
| odex, micom | 확인한 파일 오프셋만 `0x`와 대문자 16진수로 적는다. 기준 파일이 다르면 근거 문서에 대응 관계를 명시한다. 미확인이면 빈칸이다. |
| detail | 출처별 차이, 중복 경로 우선순위, 만료, 과거 실차 자료와의 차이를 적는다. |

차량 측 공개 자료를 참고할 때는 [그랜저 IG 예시](evidence/grandeur-ig-standard/README.md)처럼 출처의 버전과 차종, 메시지 길이, 필드 위치, 대조 범위를 남긴다. 표준 11비트 ID와 1~8 B 메시지의 후보는 `kind`에 `CAN 후보`, `use`에 `미연동`을 쓰고 `odex`와 `micom`은 비운다. 내비 수신을 확인하면 별도의 경로로 등록한다.

마이컴에서 2바이트 ID와 메시지 조립까지만 확인했다면 [그랜저 마이컴 기록](evidence/grandeur-ig-standard/MICOM.md)처럼 `kind`에 `마이컴 파일구분`, `use`에 `미연동`을 쓴다. `length`는 순수 데이터 길이, `micom`은 필드의 첫 바이트를 쓰는 명령의 파일 오프셋이다. `odex`는 비워 둔다. 같은 값이 여러 파일에 있으면 파일별로 기록한다. 문자열 위치만 확인한 경우는 근거 문서에 한정한다.

실차 확인 시 **동일 시점의 순정 표시·원시값·REVIA 환산값**을 함께 기록한다. 정지·주행, 시동 전후, 수신 간격, 장비 미장착, 무효값과 재연결을 구분하고 실측하지 않은 칸은 미확인으로 유지한다.

## 3. 생성과 검사

[사양별 목록](gen5-kr.csv)의 해당 행에만 진행 상태(`state`)와 근거 문서 경로(`record`)를 적는다. 배포본까지만 확인했다면 자료가 필요한 이유를 남긴다. 기기 모델명이나 배포 버전이 같아도 다른 행의 상태를 함께 바꾸지 않는다. 차종을 추가할 때는 [차명별 판매량](sales-kr.csv)과 [집계 근거](SALES_SOURCES.md)를 대조한다. 판매량은 연식·내비 사양마다 중복 입력하지 않는다.

순정 라이브러리에 독립적으로 호출할 수 있는 공개 파서가 있다면 격리한 시험 환경에서 CSV의 위치를 검산한다. 메시지 길이에 맞춘 전체 0, 전체 1 및 한 비트씩만 1인 입력으로 필드의 예상값과 파서 출력을 비교한다. 원시 필드 안의 개별 상태 비트 해석과 단위는 별도의 근거를 남긴다. 실제 차량에 데이터를 보내지 않는다. 파서 대조, 앱 구독, 실차 수신은 각각 따로 기록한다.

저장소 루트에서 다음 검사를 실행한다. Python 표준 라이브러리만 사용한다.

```sh
python3 scripts/vehicle_signals.py
python3 scripts/vehicle_signals.py --check
python3 scripts/gen5_profiles.py --check
python3 -m unittest discover -s tests -p test_micom_matches.py
python3 -m unittest discover -s tests -p test_vehicle_signals.py
python3 -m unittest discover -s tests -p test_firmware_policy.py
```

[HTML](index.html), 비교표 README와 차종별 Markdown은 자동 생성된다. 두 차종 선택, 주소 검색, 공통 항목, 단위, 원시값과 CSV 저장을 확인한다. 검사는 형식과 자료 일관성을 확인하므로 실차 수신을 증명하지 않는다.

개발 빌드의 [C7 시험표](TRIAL.md)는 별도 선택 목록이다. 추가할 사양은 복사표와 필드·단위 근거를 검토하고 `scripts/gen5_profiles.py`의 목록에 직접 넣는다. `python3 scripts/gen5_profiles.py`로 시험표와 Java 코드를 함께 생성한다. 같은 차종의 사양을 묶을 때 원문 길이와 표시할 필드가 모두 일치해야 한다. `python3 scripts/test.py`로 합성 프레임, 만료와 오류 처리를 확인한다.

## 4. 차량별 정리

기록과 테스트를 보존한 뒤 시험 VM과 분석 도구를 종료한다. 현재 차량 전용 작업 폴더의 실제 경로와 내용, 다른 차종과 공유한 파일이 없는지 확인한다. 임시 디스크, 파티션 사본, 분석 중간 파일, 임시 APK, 로그와 중복 화면을 삭제한다. 원본 보관 여부는 사용자의 지시를 따른다. 다른 차량의 폴더나 저장소 전체 `build/`를 일괄 삭제하지 않는다.

정리 후 다시 `--check`를 실행하고 문서 링크와 화면을 확인한다. 제거한 데이터의 범위와 용량, 남은 원본과 미검증 항목을 결과에 기록한다.
