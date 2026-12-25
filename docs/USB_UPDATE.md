# REVIA USB·OTA 업데이트

[처음 설치](../INSTALL.md) · [1.0.0 파일과 해시](https://github.com/reikop/revia/releases/tag/v1.0.0)

정식판 v1.0.0은 계기판과 내 앱이 이미 설치된 국내 벨로스터 N 순정 내비(`jsn_kr`, API 17)가 대상입니다. 일반 D-Audio Plus는 새 버전의 설치기로 갱신합니다. 다른 프로젝트의 파일을 섞지 마세요. 실차 업데이트는 검증 전입니다.

## 휴대폰 인터넷으로 업데이트

1. 정차 후 휴대폰의 블루투스 인터넷 공유를 켜고 계기판에서 **휴대폰 연결**을 엽니다.
2. 인터넷 연결 상태를 확인한 뒤 **앱 업데이트**에서 현재 버전과 정식 버전을 비교합니다. 1.0.0을 처음 설치한 직후에는 같은 버전이므로 새로 받을 내용이 없습니다.
3. 새 버전이 있으면 변경 내역을 확인한 뒤 다운로드하고 설치합니다. 완료 메시지와 설치된 앱 버전을 확인할 때까지 내비 전원을 유지하세요.

## USB 메모리로 업데이트

1. [revia-usb-update.zip](https://github.com/reikop/revia/releases/download/v1.0.0/revia-usb-update.zip)을 받고 같은 배포 페이지의 SHA256SUMS.txt와 대조합니다.
2. 압축을 풀고 USB 메모리 최상위에 `revia-update/` 폴더를 그대로 복사합니다. 파일명이나 내부 구조를 바꾸지 마세요.
3. 내비에서 **내 앱 → USB 업데이트**를 열어 대상과 버전을 확인합니다. 서명·제품·API·버전 검사에 실패하면 설치하지 말고 파일을 다시 확인하세요. 완료 전에는 USB를 분리하지 마세요.

`revia-release-notes.bin`은 차량에서 읽는 서명된 변경 내역입니다. 직접 실행할 필요가 없습니다. APK 서명과 업데이트 묶음의 서명은 서로 다릅니다. [보안과 데이터 사용](../SECURITY_ko.md)

## 개발판의 추가 차종

[시험 대상 5개 차종](VEHICLE_DATA.md#trial)에서는 새 형식을 지원하는 계기판과 내 앱을 먼저 함께 설치해야 합니다. v1.0.0에서는 해당 차종의 OTA를 시작할 수 없습니다. 새 형식을 지원하는 정식 설치기와 업데이트는 아직 배포되지 않았습니다.

새 USB 묶음은 기존 `jsn_kr`용 목록·서명과 두 APK 뒤에 `revia-update/targets.bin`을 추가합니다. 추가 차종은 목록의 SHA-256과 정확한 제품명을 담은 이 파일의 서명까지 확인합니다. API 17, 설치된 앱의 서명, 버전, APK 해시 검사도 유지합니다. 기존 JSN은 추가 파일 없이도 원래 방식으로 동작합니다. 추가 파일을 생략하는 이전 USB 도구 대신 폴더 전체를 복사하거나 새 형식을 지원하는 도구를 사용하세요.

## English

Install both apps first. Signed v1.0.0 OTA and USB updates target `jsn_kr` on API 17. Park and keep power on. With Bluetooth tethering, open Phone connection → App update. For USB, extract the complete `revia-update/` folder to the drive root and open My Apps → USB update. Other compatible units need a newer installer. In-car updates remain unverified.

The five trial products require a future installer that updates both car apps once. Their updates also require a signed `revia-update/targets.bin` tied to the main manifest digest and exact product. Keep the entire folder when copying it. Older USB tools can omit that file. The original JSN update path works without it. No multi-product release has been published.
