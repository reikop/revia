# REVIA 설치 상태

**현대·기아 순정 5세대 내비게이션용 개발판**입니다. 정식 배포 전이라 내려받을 설치기나 OTA는 없습니다. 기존 벨로스터 N 설치 파일은 [원본 프로젝트](https://github.com/reikop/veloster-n-dashboard)에서 관리합니다.

설치 후 내 앱 또는 계기판을 처음 열면 `jsn_kr` 이외의 호환 제품에서 순정 속도와 원본 차량 신호를 내비에 자동 저장합니다. **차량 데이터 수집**에서 정지·삭제할 수 있습니다. 전송은 직접 확인해야 합니다. [수집 항목과 한계](docs/VEHICLE_DATA.md)

## 호환성

- 설치기 소스는 Android API 17과 제품 정보를 확인합니다. 국내 벨로스터 N(`jsn_kr`) 외에는 D-Audio Plus 식별 정보와 `automotive` 라이브러리를 확인합니다. 펌웨어 빌드 차이는 경고만 표시합니다.
- 현재 서명 묶음의 대상은 `jsn_kr`입니다. 다른 제품의 지원 신호는 [차량 데이터 수집](docs/VEHICLE_DATA.md)으로 조사합니다. 같은 내비 세대라도 차종별 신호 해석이 다릅니다.
- 두 프로젝트의 앱과 데이터는 독립적입니다. 핸들 별 버튼, 순정 서비스, 시스템 글꼴 등은 차량에서 공유하므로 두 앱의 동시 사용은 검증하지 않았습니다.

[개발용 빌드](docs/BUILD.md) · [프로젝트 소개](README.md)

## English

On compatible non-JSN units, My Apps or the dashboard starts local background collection of factory speed and raw signals at first launch. Pause or delete in **Vehicle data**. Sending requires confirmation. [Details](docs/VEHICLE_DATA.md#english)

REVIA targets Hyundai and Kia fifth-generation factory navigation systems. No public installer or OTA is available yet. The installer checks Android API 17 and the product. Additional D-Audio Plus units require the automotive library. Firmware build differences only produce warnings. Signed update bundles currently target `jsn_kr`. Running both projects on the same head unit is untested.
