# REVIA USB·OTA 업데이트

> **국내 LG `koecn` 61개 모델(쏘렌토 UM 포함) 최소 펌웨어 설치**는 이 문서의 `revia-update/` 앱 업데이트가 아니라 [국내 LG 내비 최소 펌웨어 업데이트 안내](LG_FIRMWARE.md)를 따릅니다. 1.3.0 USB·OTA 묶음은 LG를 지원하지 않습니다.

## 다음 공통 빌드의 LG 앱 업데이트

LG용 지원이 포함된 계기판과 내 앱을 한 번 함께 설치하면 이후 LG용 서명 대상이 포함된 새 버전부터 갱신할 수 있습니다. 제품·기기명 `koecn`, API 17, `com.lge.ivi` 라이브러리와 `targets.bin`의 별도 서명 대상 `revia_koecn_api17`을 확인합니다. 기존 모비스용 서명만 있는 묶음은 거부합니다. USB 앱 업데이트는 PAN 없이 사용할 수 있습니다. OTA는 유효한 휴대폰 인터넷 연결이 필요합니다. [LG 기능별 안내](compatibility/koecn-features.md)

## 1.3.0 설치 및 업데이트

[처음 설치](../INSTALL.md) · [1.3.0 파일과 해시](https://github.com/reikop/revia/releases/tag/v1.3.0)

| 현재 설치 상태 | 1.3.0으로 갱신하는 방법 |
| --- | --- |
| 벨로스터 N 국내용 `jsn_kr` 1.0.0 또는 1.1.0 | USB 또는 OTA |
| `pd_kr`, `js_kr`, `adpe_kr`, `tlfl_kr`, `qx_kr` 두 앱 모두 1.1.0 | USB 또는 OTA |
| 호환 D-Audio Plus 두 앱 모두 1.2.0 | USB 또는 OTA |
| K7 LG 제품 koecn | 1.3.0 설치기 |
| 첫 설치, 업데이트 메뉴가 없던 호환 기기, 두 앱의 버전이 다른 기기 | [1.3.0 설치기](../INSTALL.md)로 두 앱을 한 번 함께 설치 |

같은 버전은 다시 설치하지 않습니다. 설치와 갱신은 정차 중에만 하세요. 실차 업데이트는 검증 전입니다. 독립 GPS는 별도 APK로 갱신합니다.

## 휴대폰 인터넷으로 업데이트

1. 정차 후 휴대폰의 블루투스 인터넷 공유를 켜고 계기판에서 **휴대폰 연결**을 엽니다.
2. 인터넷 연결 상태를 확인한 뒤 **앱 업데이트**에서 현재 버전과 정식 버전을 비교합니다. 1.3.0을 처음 설치한 직후에는 같은 버전이므로 새로 받을 내용이 없습니다.
3. 새 버전이 있으면 변경 내역을 확인한 뒤 다운로드하고 설치합니다. 완료 메시지와 설치된 앱 버전을 확인할 때까지 내비 전원을 유지하세요.

## USB 메모리로 업데이트

1. [revia-usb-update.zip](https://github.com/reikop/revia/releases/download/v1.3.0/revia-usb-update.zip)을 받고 같은 배포 페이지의 SHA256SUMS.txt와 대조합니다.
2. 압축을 풀고 USB 메모리 최상위에 `revia-update/` 폴더를 그대로 복사합니다. 파일명이나 내부 구조를 바꾸지 마세요.
3. 내비에서 **내 앱 → USB 업데이트**를 열어 대상과 버전을 확인합니다. 서명·제품·API·버전 검사에 실패하면 설치하지 말고 파일을 다시 확인하세요. 완료 전에는 USB를 분리하지 마세요.

`revia-release-notes.bin`은 차량에서 읽는 서명된 변경 내역입니다. 직접 실행할 필요가 없습니다. APK 서명과 업데이트 묶음의 서명은 서로 다릅니다. [보안과 데이터 사용](../SECURITY_ko.md)

## 1.2.0에서 넓어진 대상

기존 제품 6개를 유지합니다. 다른 제품은 1.2.0 설치 이후부터 API 17, 유효한 제품명, D-Audio Plus 모델(`daudioplus`) 또는 기기명(`daudioplus_`로 시작), `automotive` 공유 라이브러리를 확인합니다. 앞으로 같은 기기군을 허용하는 서명이 있는 업데이트를 받을 수 있습니다. 내비 모델 검색, 신호 판별 결과와 수동 선택은 업데이트 대상에 영향을 주지 않습니다.

`revia-update/targets.bin`은 두 APK 뒤에 있으며 기존 제품명과 기기군 표식 `revia_daudioplus_api17`을 포함합니다. 추가 대상은 이 파일의 서명과 본문 해시 연결까지 검증합니다. 이전 묶음으로 새 대상에 권한이 부여되지 않습니다. 설치된 앱의 서명과 버전, APK 무결성 검사도 유지합니다. USB는 추가 파일을 빼지 말고 폴더 전체를 복사하세요.

## English

For **all 61 Korean LG `koecn` models (including Sorento UM)** minimal firmware installation, use the dedicated [Korean LG minimal firmware update guide](LG_FIRMWARE.md), not the `revia-update/` app bundle below. The 1.3.0 USB/OTA bundle does not support LG. The next common build requires both updated apps, product and device koecn, API 17, the LG IVI library and a distinct signed LG scope in targets.bin. Older Mobis-only scopes do not qualify. USB needs no PAN. OTA needs phone internet.

For version 1.3.0 use the installer on compatible LG units. Compatible D-Audio Plus units running both 1.2.0 apps can update by USB or OTA. Use USB or OTA on jsn_kr from 1.0.0 and the five other listed products with both 1.1.0 apps. If the previous apps had no update menu, install both apps once with a [1.3.0 installer](../INSTALL.md#english). Park and keep power on. Connect Bluetooth tethering and open Phone connection → App update. For USB, extract the entire revia-update folder to the drive root and open My Apps → USB update.

Future updates for additional Mobis units require an API 17 D-Audio Plus device with a valid product, automotive library and a signed scope in targets.bin tied to the exact manifest. Vehicle labels do not grant access. The standalone GPS trial is updated separately. In-car validation is pending.
