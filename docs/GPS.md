# REVIA GPS 0.1.3 · 공통 계기판 시험판

[English](#english) · [차종과 내비 모델명 전체 목록](GEN5_MODELS.md) · [내비 모델 검색](https://reikop.github.io/revia/#support)

**통합 REVIA 1.3.0**의 비JSN 전체 조망에서 GPS 계기판을 열 수 있습니다. [독립 GPS 시험 앱 0.1.3](https://github.com/reikop/revia/releases/download/v1.3.0/REVIA-GPS-API17.apk)는 별도로 설치합니다. 공통 신호 판별 코드를 갱신했으며 독립 앱에서 엔진 수신은 직접 시작해야 합니다. 실차 검증은 아직 끝나지 않았습니다.

공개된 REVIA 1.3.0과 GPS 0.1.3의 판별 목록은 국내 표준형 5세대 83개입니다. **현재 소스의 GPS 계기판과 PC 판별 도구**는 경제형 22개와 고급형 5개를 더해 현대·기아 각 15개 차종군의 모델명 110개를 구분합니다. [현대](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)·[기아](https://update.kia.com/KR/KO/updateNoticeView/software-version)의 국내 5세대 목록에서 같은 모델명을 합쳤습니다. 5세대 와이드와 해외 사양은 제외했습니다.

같은 차량 코드라도 내비 사양이 다를 수 있습니다. 예를 들어 아반떼 AD에는 표준형과 경제형이 모두 있습니다. 차종 선택 화면에서 순정 내비의 모델명과 사양을 함께 확인하세요. 넥쏘와 K9의 고급형 모델명만으로 내비 제조사나 Android 설치 가능 여부를 판단하지 않습니다.

### 차종과 내비 제조사 자동 판별

GPS 시험 앱의 첫 실행은 **자동 판별**입니다. GPS 계기판의 왼쪽 위에 차종, 오른쪽 위에 모비스·LG 등 내비 제조사와 모델을 표시합니다. REVIA 1.3.0에서도 **설정 → 정보**와 **차량 데이터 수집**에서 차종·제조사를 확인할 수 있습니다. 판별은 내비에 설정된 차량 사양을 기준으로 하며 내비를 바꿔 장착한 차량과 실제 차체가 다를 수 있습니다.

| 벨로스터 N 실차 속성 재생 | 기아 K5 모델명 모의 입력 |
| --- | --- |
| ![모비스와 벨로스터 N 자동 판별](images/gps-jsn-ko.png) | ![LG와 기아 K5 자동 판별](images/gps-ko.png) |

두 화면은 800×480 에뮬레이터에서 판별 입력을 재현한 예입니다. 속도는 모의 GPS입니다. K5 화면은 해당 내비가 모델명을 제공한다는 가정으로 시험했습니다.

- **차종 선택 → 자동 판별**을 누르면 다시 읽습니다. 이전에 직접 고른 모델 또는 미지정은 유지합니다. 자동으로 돌아가려면 이 메뉴를 선택하세요. **신호 확인**에서 수동 선택과 별개로 감지된 차종과 차량 코드를 볼 수 있습니다.
- **내비 모델 후보 보기**는 차종이 일치해도 세부 모델이 여러 개일 때 나타납니다. 예를 들어 i30 PD는 연결 서비스 사양을 알 수 없으면 두 모델을 모두 보여 줍니다. 모델명이 직접 확인되지 않았는데 후보가 하나면 ‘추정’으로 표시합니다.
- 정보가 없으면 미확인, 서로 충돌하면 불일치로 표시합니다. LG 계열이라는 정보만으로는 K3·스팅어·K5를 구분할 수 없습니다. 수동으로 차종을 바꿔도 감지한 제조사는 유지합니다.
- 기기 제조사·제품명·기기명·모델, 순정 차량 코드와 모델 식별값, LG 공유 라이브러리·순정 앱 여부만 대조합니다. 이 판별 과정은 VIN, 기기 일련번호, 펌웨어 버전, 차량 신호를 읽지 않습니다. 결과를 밖으로 전송하지 않습니다.

![i30 PD의 내비 세부 모델 후보 2개](images/gps-pd-ko.png)

**LG 차량 코드** · 현재 소스의 계기판, 독립 GPS 앱과 PC 도구는 `koecn` 내비가 실제로 제공한 `misc.configuration.carType`을 LG 모델 목록과 대조합니다. 예를 들어 `CK_20MY`는 스팅어의 모델 추정에 쓰입니다. 빈 값과 `NONE`은 무시하고 같은 코드를 쓰는 여러 모델은 후보로 유지합니다. 이 표시는 설치 조건, 신호 해석이나 수동 선택을 바꾸지 않습니다.

LG 내비에서 후보들의 동력 방식이 일치하면 차명 옆에 하이브리드, PHEV 또는 EV를 표시합니다. 예를 들어 `DE`만으로는 니로의 동력 방식을 구분할 수 없습니다.

**K7 하이브리드**는 후보가 모두 하이브리드일 때만 차명에 표시합니다. `YG`만 있으면 K7으로 표시합니다. `YG_HEV`만으로는 2018년형도 후보에 남고, `YG_HEV_18MY`는 2018년형 일반형과 UVO가 같은 코드입니다. 정확한 사양은 내비의 전체 모델명으로 확인하세요.

### 설치 전 PC에서 판별하기

JDK 17과 Python 3이 있으면 같은 판별기를 쓸 수 있습니다. 프로젝트 루트에서 실행합니다. 첫 명령은 기존 속성 파일을 로컬에서 읽습니다. 둘째는 이미 USB 디버깅이 허용된 기기 한 대의 정해진 속성과 라이브러리·시스템 앱 유무만 ADB로 조회합니다. 기기 설정을 바꾸거나 앱을 설치하지 않습니다. 전체 속성 파일은 개인 식별 정보를 포함할 수 있어 공유하지 마세요.

```sh
python3 scripts/identify_vehicle.py --properties /path/to/getprop.txt
python3 scripts/identify_vehicle.py --serial YOUR_ADB_SERIAL
```

저장된 속성 파일은 앱·라이브러리 목록이 없어 기기에서 직접 확인할 때보다 단서가 적을 수 있습니다. [국내 LG 기기 자료](https://github.com/qlazzarus/stinger-native/blob/master/docs/STINGER_NATIVE_RESEARCH_HANDOFF.md)와 [스팅어 관찰 기록](https://github.com/qlazzarus/stinger-native/blob/master/docs/STG01_KR_VEHICLE_LOG_EVIDENCE_REPORT.md)은 플랫폼 비교에 참고했습니다. `koecn`만 있으면 LG 추정으로, `TCC893X_EVM`만 있으면 제조사 미확인으로 둡니다.

### 실행 방법과 조건

- **독립 시험 앱**은 Android API 17 이상에서 일반 앱 설치와 실행이 허용돼야 합니다. 패키지는 `io.reikop.revia.common`이고 파일은 `REVIA-GPS-API17.apk`입니다. 필수 제조사 공유 라이브러리, 내 앱, 부팅 서비스, USB·OTA 기능이 없습니다. 위치 권한만 요청합니다. 통합 설치기와 별도로 받습니다. 기아 LG 순정 기기의 설치·실행 권한과 GPS 제공 여부는 미확인입니다.
- **REVIA 1.3.0**에서는 차량 데이터 수집 화면이 있는 기기에서 **차량 데이터 수집 → GPS 계기판**으로 엽니다. 기존 앱의 필수 `automotive` 조건과 [별도 차량 신호 수집](VEHICLE_DATA.md)은 유지됩니다. GPS 화면을 여는 동작으로 기존 수집을 중지할 수는 없습니다.
- 수동 지정이 필요하면 정차 중 **차종 선택 → 현대 또는 기아 → 차종 → 내비 모델명**을 선택하세요. 판별 결과와 선택은 화면 표시에만 적용됩니다. 신호 해석, 타이어 온도 조회, 설치 및 서명 업데이트 대상과 무관합니다.
- **GPS**는 화면이 활성화된 동안 위치 제공자가 보내는 속도와 방향을 사용합니다. 유효한 속도 표본 사이만 적분해 구간 거리·평균 속도·측정 시간을 계산합니다. 정지 시간도 유효한 표본이 있으면 포함합니다. 정확도 35m 초과, 속도 누락, 3.5초 이상 지난 신호는 사용하지 않습니다. 중단 구간을 더하지 않습니다. **구간 초기화**로 이번 기록을 지울 수 있습니다.
- 좌표·주행 경로·시험값을 파일로 저장하거나 전송하지 않습니다. 독립 앱에는 인터넷 권한이 없습니다. 모델명·언어 선택과 권한 요청 여부만 기기에 남습니다. 시험 중에는 순정 계기판을 기준으로 하세요.

### 정차 중 선택하는 시험

| 조작 | 확인하는 항목 | 표시 조건 |
| --- | --- | --- |
| 신호 확인 → LG 신호 시험 | 공개 차속 읽기 메서드 후보를 한 번 호출 | 숫자 원시값만 표시합니다. 단위가 미확인이라 GPS 속도·구간 계산에 섞지 않습니다. |
| 엔진 시험 → 수신 시작 | 이미 동작 중인 로컬 `hscan_mux`의 C7 수신 | 조건이 맞으면 오른쪽에 엔진 회전수·냉각수 온도·전압 추정값을 표시합니다. |
| 구간 보기 또는 화면 이탈 | 엔진 수신 중지 | GPS와 엔진은 독립적으로 동작합니다. GPS 구간 계산은 화면을 떠나면 중지됩니다. |

![합성 C7 신호를 주입한 에뮬레이터 예시. K5 실차 측정값이 아닙니다.](images/gps-engine-ko.png)

위 화면은 **API 36 에뮬레이터의 합성 신호**입니다. 기아 K5 모델명과 LG 기기 정보를 모의 입력했습니다. 국내 LG 내비의 실제 통신 규격과 장착 차량별 측정값은 확인 전입니다.

### 기술 범위와 근거

- [차속 API 사례](https://link.springer.com/article/10.1007/s11416-022-00430-5)를 바탕으로 `CarInfoManager.getCarSpeed()`를 실험합니다. 두 클래스 경로와 객체 생성 방식은 가설입니다. 권한, 단위, 서비스 유무는 기기에서 확인해야 합니다. 시험 결과가 없더라도 GPS는 계속 동작합니다.
- 엔진 시험은 차량에 요청을 보내지 않습니다. 264바이트 프레임 헤더·체크섬·길이·패딩을 검사합니다. 12가지 참조 형식 중 한 가지만 맞고 2초 이내에 모인 전체 슬롯과 길이가 독립적으로 세 번 확인돼야 합니다. EMS11·12·14를 읽고 EMS15와 그 밖의 슬롯은 형식을 확인하는 데 씁니다. 엔진 정지, 범위 오류, 형식 충돌, 2초 이상 된 필수 신호는 값을 숨깁니다. 같은 길이의 다른 신호를 완전히 구분할 수 없어 시험용으로만 씁니다. 전기차·하이브리드 전용 신호는 지원을 확정하지 않았습니다.
- [공개 i30 PD 기록](https://github.com/sung9155/i30-pd-dashboard/tree/aa371f30e503e04a8329d33fd20cce7ac0549bec/i30pd_port) 7,172프레임을 80ms 간격으로 재생했습니다. 초기 대기 후 7,167개 시점에서 추정값이 나왔습니다. 나머지 형식은 합성 시험만 했습니다. 이 결과로 설치·기기 권한·다른 차종의 호환성을 확정할 수 없습니다.
- [자동 게이지](VEHICLE_DATA.md#trial)는 위 신호 형식을 통합 계기판에서 확인합니다. 전용 신호표가 없는 제품에서는 차종 표시와 무관하게 신호 자체를 확인합니다. 실제 값과 단위는 순정 계기와 대조해야 합니다.

## English

REVIA 1.3.0 supports automatic identification and a GPS trial screen. [Download the standalone GPS 0.1.3 trial](https://github.com/reikop/revia/releases/download/v1.3.0/REVIA-GPS-API17.apk). [Look up a model](https://reikop.github.io/revia/?lang=en#support). The independent test app targets Android API 17 and later where app installation and launch are permitted. It is separate from the v1.3.0 installer and USB/OTA packages. Installation on Korean LG units and in-car data are unverified. The full dashboard also provides **Vehicle data → GPS dash** where that screen is available. Its original platform requirements and [separate data collection](VEHICLE_DATA.md) still apply.

The app starts with **Auto-detect**. Vehicle and head unit maker are identified separately from local product fields and LG system components. Previous manual selections are preserved. Choose **Vehicle → Auto-detect** to read again, or pick a model under Hyundai or Kia. When a family has multiple matching units, **Choose detected variant** narrows the list. Model estimates are labelled. Missing or conflicting identifiers remain unresolved. The full dashboard also shows the result under **Settings → Info** and **Vehicle data**.

The current source reads the optional `misc.configuration.carType` property on `koecn` units. It compares the value with LG model codes for display only. Missing or unknown values do not supply a default vehicle. Matching variants remain candidates until a full model is available.

On LG units the vehicle label shows Hybrid, PHEV or EV when the candidates agree. For example, `DE` alone leaves the Niro powertrain unspecified.

The K7 label includes **Hybrid** only when every candidate is a hybrid. The generic `YG` code identifies the K7 family. `YG_HEV` can also match 2018 models, and both 2018 options share `YG_HEV_18MY`. Check the complete head unit model ID to distinguish UVO from non-UVO.

The [read-only PC tool](../scripts/identify_vehicle.py) takes a local properties file or an explicitly selected, authorized ADB device. Use the commands above with `--lang en`. It requires Python 3 and JDK 17. Never share a full property dump.

The published REVIA 1.3.0 and GPS 0.1.3 builds identify 83 Korean Standard Gen5 models. The GPS dashboard and PC tool in the current source add 22 Economy and 5 Premium models, covering [110 head units in 30 families](GEN5_MODELS.md). Wide Gen5 and export units are excluded. Check the exact model and type when several units share a vehicle code, as on the Avante AD. Premium NEXO and K9 labels alone cannot establish the manufacturer or Android compatibility. Model selection affects display only and leaves signal decoding and update eligibility unchanged.

![Emulator with mock Kia K5 product fields and simulated GPS](images/gps-en.png)

- Grant location access for foreground GPS speed, course, integrated distance, average speed and sample time. Gaps and pauses are excluded. **Reset trip** clears the current interval. The standalone app has no internet permission. It saves the model, language and permission prompt state. Coordinates, journeys and test readings are never saved or sent by this screen.
- While parked, **Signals → Test LG signal** attempts one public speed read. Class names, access and units are unconfirmed. A raw number never changes the gauges.
- **Engine test → Listen** passively checks an existing local C7 feed. Three complete matching sets are required. Missing, conflicting or stale data blank the estimates. **Show trip** or leave the screen to stop. Treat the factory instruments as authoritative.
- All screenshots use simulated data on an 800×480 API 36 emulator. The separate i30 PD replay used a public drive log. No vehicle has completed REVIA validation.
