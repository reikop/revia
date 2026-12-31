# REVIA USB·OTA 업데이트

> **LG 1.3.0에서는 USB·OTA로 1.4.3을 설치할 수 없습니다.** LG 시험 이미지 16개는 릴리즈마다 현재 앱으로 자동 갱신되며 현재 이미지에는 1.4.3이 들어 있습니다. 최신 이미지를 한 번 설치하면 두 앱이 1.4.3이 되어 이후 USB·OTA 업데이트를 사용할 수 있습니다.

## LG 1.4.0 설치 이후의 앱 업데이트

계기판과 내 앱이 모두 1.4.0 이상이면 LG용 서명이 포함된 1.4.3으로 갱신할 수 있습니다. 제품·기기명 `koecn`, API 17, `com.lge.ivi` 라이브러리와 `targets.bin`의 별도 서명 대상 `revia_koecn_api17`을 확인합니다. 기존 모비스용 서명만 있는 묶음은 거부합니다. USB 앱 업데이트는 PAN 없이 사용할 수 있습니다. OTA는 유효한 휴대폰 인터넷 연결이 필요합니다. [LG 기능별 안내](compatibility/koecn-features.md)

## 1.4.3 설치 및 업데이트

[처음 설치](../INSTALL.md) · [1.4.3 파일과 해시](https://github.com/reikop/revia/releases/tag/v1.4.3)

| 현재 설치 상태 | 1.4.3 설치 가능 경로 |
| --- | --- |
| 벨로스터 N 국내용 `jsn_kr` 두 앱 모두 1.0.0 이상 | USB 또는 OTA |
| `pd_kr`, `js_kr`, `adpe_kr`, `tlfl_kr`, `qx_kr` 두 앱 모두 1.1.0 이상 | USB 또는 OTA |
| 기타 호환 D-Audio Plus 두 앱 모두 1.2.0 이상 | USB 또는 OTA |
| 국내 LG `koecn` 두 앱 모두 1.4.0 이상 | 호환 조건과 LG용 서명을 확인한 후 USB 또는 OTA |
| 국내 LG `koecn` 1.3.0 | USB·OTA 전환 불가. 최신 LG 시험 이미지를 설치하거나 [설치 조건](../INSTALL.md)을 충족하는 기기에서 두 앱을 함께 설치 |
| 모비스 첫 설치, 업데이트 메뉴가 없거나 두 앱의 버전이 다른 경우 | [1.4.3 설치기](../INSTALL.md)로 두 앱을 한 번 함께 설치 |

같은 버전은 다시 설치하지 않습니다. 설치와 갱신은 정차 중에만 하세요. 실차 업데이트는 검증 전입니다. 독립 GPS는 별도 APK로 갱신합니다.

## 휴대폰 인터넷으로 업데이트

1. 정차 후 휴대폰의 블루투스 인터넷 공유를 켜고 계기판에서 **휴대폰 연결**을 엽니다.
2. 인터넷 연결 상태를 확인한 뒤 **앱 업데이트**에서 현재 버전과 정식 버전을 비교합니다. 1.4.3을 처음 설치한 직후에는 같은 버전이므로 새로 받을 내용이 없습니다.
3. 새 버전이 있으면 변경 내역을 확인한 뒤 다운로드하고 설치합니다. 완료 메시지와 설치된 앱 버전을 확인할 때까지 내비 전원을 유지하세요.

1.4.3부터 **연결 다시 확인**을 눌러도 이미 진행 중인 주소 할당은 계속됩니다. 장치 생성에 최대 6초, 그 뒤 주소 할당에 최대 18초가 걸릴 수 있습니다. 이전 버전에서 인터넷 연결이 반복해서 끊겨 OTA를 받기 어렵다면 아래 USB 방법을 이용하세요.

![모의 휴대폰으로 IP 주소를 기다리는 화면, 에뮬레이터](images/pan-dhcp-ko.png)

## USB 메모리로 업데이트

1. [revia-usb-update.zip](https://github.com/reikop/revia/releases/download/v1.4.3/revia-usb-update.zip)을 받고 같은 배포 페이지의 SHA256SUMS.txt와 대조합니다.
2. 압축을 풀고 USB 메모리 최상위에 `revia-update/` 폴더를 그대로 복사합니다. 파일명이나 내부 구조를 바꾸지 마세요.
3. 내비에서 **내 앱 → USB 업데이트**를 열어 대상과 버전을 확인합니다. 서명·제품·API·버전 검사에 실패하면 설치하지 말고 파일을 다시 확인하세요. 완료 전에는 USB를 분리하지 마세요.

`revia-release-notes.bin`은 차량에서 읽는 서명된 변경 내역입니다. 직접 실행할 필요가 없습니다. APK 서명과 업데이트 묶음의 서명은 서로 다릅니다. [보안과 데이터 사용](../SECURITY_ko.md)

## 1.2.0에서 넓어진 대상

기존 제품 6개를 유지합니다. 다른 제품은 1.2.0 설치 이후부터 API 17, 유효한 제품명, D-Audio Plus 모델(`daudioplus`) 또는 기기명(`daudioplus_`로 시작), `automotive` 공유 라이브러리를 확인합니다. 앞으로 같은 기기군을 허용하는 서명이 있는 업데이트를 받을 수 있습니다. 내비 모델 검색, 신호 판별 결과와 수동 선택은 업데이트 대상에 영향을 주지 않습니다.

`revia-update/targets.bin`은 두 APK 뒤에 있으며 기존 제품명과 기기군 표식 `revia_daudioplus_api17`을 포함합니다. 추가 대상은 이 파일의 서명과 본문 해시 연결까지 검증합니다. 이전 묶음으로 새 대상에 권한이 부여되지 않습니다. 설치된 앱의 서명과 버전, APK 무결성 검사도 유지합니다. USB는 추가 파일을 빼지 말고 폴더 전체를 복사하세요.

## English

**LG 1.3.0 cannot upgrade to 1.4.3 over USB or OTA.** The 16 LG test images are refreshed automatically with the current apps on every release, and the current images contain 1.4.3. Install the current LG image once or install both apps together; after that USB and OTA updates are available. Updating both LG apps requires the koecn product and device, API 17, the LG IVI library and a distinct signed LG scope in targets.bin. USB works without PAN. OTA requires phone internet. [LG requirements](compatibility/koecn-features.md#english)

On compatible Mobis units, both apps must be at least 1.0.0 on jsn_kr, 1.1.0 on the five additional products or 1.2.0 on other D-Audio Plus units. If the apps differ in version or lack an update menu, install both together with a [1.4.3 installer](../INSTALL.md#english). Park and keep power on. Connect Bluetooth tethering and open Phone connection → App update. For USB, extract the entire revia-update folder to the drive root and open My Apps → USB update.

In 1.4.3, **Retry** lets the current address check finish. Allow up to six seconds for the PAN interface and another 18 seconds for the IP address. If tethering keeps dropping on an earlier version, use the USB package.

![Waiting for a simulated phone to provide an IP address in the emulator](images/pan-dhcp-en.png)

Future updates for additional Mobis units require an API 17 D-Audio Plus device with a valid product, automotive library and a signed scope in targets.bin tied to the exact manifest. Vehicle labels do not grant access. The standalone GPS trial is updated separately. In-car validation is pending.
