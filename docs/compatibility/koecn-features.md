# 국내 LG 내비에서 쓸 수 있는 REVIA 기능

[61개 모델별 결과 CSV](koecn-features.csv) · [차량 신호](koecn.md) · [모델과 이미지 대조표](../LG_FIRMWARE.md) · [English](#english)

**REVIA 1.4.0에는 LG 순정 PAN 서비스 켜기·복원 기능이 있습니다.** 61개 모델 중 실제 휴대폰 인터넷 연결을 실차에서 확인한 모델은 아직 없습니다. SD 이미지도 릴리즈마다 최신 앱으로 자동 갱신되며 현재 이미지에는 1.4.3이 들어 있습니다. 기존 1.3.0 이미지에는 이 기능이 없습니다.

2026-12-31에 표준형 39개 모델의 이미지 10개와 경제형 22개 모델의 이미지 6개를 확인했습니다. 이미지 16개는 릴리즈마다 현재 두 앱으로 자동 갱신되며 현재 1.4.3 이미지가 제공됩니다. 순정 PAN 서비스는 기본으로 꺼져 있습니다. 차량에서의 설치, 첫 실행, 센서 수신 및 실제 출력은 검증 전입니다.

## 1.4.0에서 달라지는 기능

1. 정차 후 블루투스를 켜고 **LG 차량 신호 → 휴대폰 연결**에서 상태를 확인합니다. 순정 PAN이 이미 켜져 있으면 페어링한 휴대폰을 선택합니다.
2. **LG PAN 켜기**가 표시되면 내용을 읽고 확인합니다. Android가 필요한 시스템 권한을 부여하고 순정 서비스가 기본 상태일 때만 사용할 수 있습니다. 권한이 없거나 시스템에서 별도로 사용 중지한 경우 그 설정을 유지합니다.
3. 휴대폰의 테더링을 켜고 페어링한 휴대폰을 선택합니다. **지금 연결**과 **시동 시 자동 연결** 모두 LG 시동 신호를 사용합니다. 신호가 없거나 오래되면 연결을 기다립니다. 서비스가 켜졌어도 휴대폰 연결, 주소 할당, 인터넷 확인은 각각 실패할 수 있습니다.
4. REVIA가 켠 경우 같은 화면의 **LG PAN 복원**으로 기본 설정으로 돌아갑니다. 블루투스 APK와 페어링 데이터는 변경하지 않습니다.

| 기능 | 사용 조건 |
| --- | --- |
| 실시간 웹 계기판 | 유효한 PAN 주소와 휴대폰 연결이 필요합니다. 인터넷 접속 성공 여부와 로컬 웹 전송은 별개입니다. |
| USB 앱 업데이트 | 새 지원 코드가 포함된 두 앱이 설치돼 있고 업데이트 묶음이 LG를 명시적으로 허용해야 합니다. PAN은 필요 없습니다. |
| OTA 앱 업데이트 | 같은 서명 조건과 실제 휴대폰 인터넷 경로가 필요합니다. 차량 모뎀과 경로가 충돌하면 다운로드가 제한될 수 있습니다. 설치 전 시동 상태와 사용자 확인이 필요합니다. [업데이트 안내](../USB_UPDATE.md) |
| 글꼴 | **계기판 → 설정 → 글꼴**에서 앱에 포함된 글꼴을 고르거나 기본 글꼴로 복원합니다. 계기판의 일반 텍스트와 LG 차량 신호 화면에 적용됩니다. 내비 시스템 글꼴과 전용 그래픽 글꼴은 유지됩니다. |
| 밝기·음향·버튼·기기 연결 | **내 앱**에서 LG 순정 설정 화면을 엽니다. **EQ → 순정 음향 설정**과 Android 출력 EQ는 별도입니다. LG가 해당 화면의 외부 실행을 허용해야 하며 실제 선택지는 차량에 따라 다릅니다. |

## PAN 없이 확인할 수 있는 기능

| 기능 | 동작 조건과 한계 |
| --- | --- |
| LG 차량 신호 | LG 서비스가 응답하면 속도·시동·변속 레버·전압·외기 온도 등의 유효한 값을 표시합니다. 수신하지 못한 항목은 `—`로 표시합니다. |
| 일반·플로팅 계기판 | 처음에는 **LG 차량 신호**가 열립니다. **계기판 켜기**를 선택할 수 있습니다. 플로팅은 별도 설정과 다른 앱 위 표시 권한이 필요합니다. |
| GPS 계기판 | 16개 이미지에 GPS 구성 요소가 있습니다. 위치 권한과 유효한 GPS 수신이 필요합니다. |
| 내 앱 | 앱 목록 편집·실행과 언어 선택이 구현돼 있습니다. 가장자리 버튼과 알림은 표시 권한, 재부팅 후 복원은 부팅 알림 수신이 필요합니다. Android 설정은 해당 화면이 외부 실행을 허용해야 합니다. |
| 블루투스 검색·페어링 | Android 블루투스 어댑터와 권한이 필요합니다. 페어링 성공만으로 인터넷 공유를 확인할 수 없습니다. |
| Android 10밴드 EQ | 편집과 저장이 가능합니다. 16개 이미지에 Android EQ 효과가 등록돼 있습니다. 실제 음질 변경은 효과 제어권과 오디오 출력 경로에 따라 달라집니다. |
| 휴대폰 웹앱의 차계부·즐겨찾기 | 휴대폰에 저장한 자료는 차량에 연결하지 않아도 사용할 수 있습니다. 차량 실시간 연동과 백업에는 별도 연결이 필요합니다. |

## 남은 제한

| 기능 | 확인한 제한 |
| --- | --- |
| 기존 모비스용 블루투스 APK 패치 | 16개 모두 기존 패치에 필요한 실행 도구가 없습니다. LG에서는 위의 순정 서비스 설정만 제공합니다. |
| 1.3.0에서 LG USB·OTA로 전환 | 1.3.0 앱과 기존 업데이트 묶음은 새 LG 대상을 인식하지 못합니다. 최신 LG 시험 이미지를 한 번 설치하거나 두 앱을 모두 1.4.0 이상으로 함께 설치하세요. |
| 내비 패치·계기판 위 순정 길 안내·시스템 글꼴 변경 | 표준형·경제형 모두 현 패치가 요구하는 순정 내비 파일이나 글꼴 적용 도구가 없습니다. |
| 차량 공통 3밴드 EQ·전체 화면 밝기·☆ 버튼 지정·내 앱의 USB 디버깅 전환 | 현재 앱이 호출하는 모비스 전용 인터페이스가 LG 시스템에 없습니다. |
| 모비스 신호 시험·100초 데이터 수집·벨로스터 N 전용 기능 | LG는 별도의 차량 신호 화면과 수신 경로를 사용합니다. |

## 모델별 차이

CSV의 **연동 항목 수**는 현재 소스의 신호 목록에서 중복 경로를 합친 값입니다. 61개 모델 공통 58개, 모델별 59~62개입니다. 실제 수신 개수는 장착 옵션과 서비스 응답에 따라 달라집니다. 누적 거리는 모두 원시 코드입니다. 엔진 RPM은 표준형 37개에서 원시 코드이며 니로 EV 2개와 경제형 22개에서는 미확인입니다.

기존 1.3.0 이미지의 모델명 표시 목록에는 표준형 39개가 있습니다. 현재 1.4.3 이미지와 소스는 경제형 22개를 더하고 쏘렌토 UM의 확장된 초기 상태 응답도 처리합니다. 모델명 목록은 표시용이며 기능을 허용하거나 차단하지 않습니다.

## English

The [model table](koecn-features.csv) covers 39 Standard and 22 Economy units. The 16 LG test images are refreshed automatically with the current apps on every release; the current images contain both 1.4.3 apps. Installation, PAN connectivity, readings and output remain unverified in a vehicle.

- **Phone → Enable LG PAN** is offered when Android grants permission and the factory service is in its default disabled state. Restore LG PAN reverses REVIA’s own change. The Bluetooth APK and pairings stay untouched. Both connection modes use fresh LG ignition data. A working profile and assigned PAN address are still required for live web data.
- **App updates** require both apps at 1.4.0 or later and a signed bundle explicitly covering LG. USB works independently of PAN. OTA also requires a working phone internet route. Version 1.3.0 cannot bootstrap this change through USB or OTA; install a current LG test image or both apps together once.
- My Apps can open the available factory settings for display, sound, buttons and connectivity. Bundled fonts apply to dashboard text without changing system fonts or rebooting.
- **Local features** include the LG signal screen, optional dashboard and overlay, GPS dashboard, app launcher, shortcuts, Bluetooth discovery and Android EQ. Each needs the relevant service, permissions or output path. Locally saved phone records and favourites work offline.
- **Unsupported** features include system font and navigation patches, patched guidance cards, direct Mobis EQ and brightness controls, direct star-key assignment, the My Apps USB debugging switch and Mobis-specific signal tools.
- Current source lists 59–62 linked signals per model, with 58 in common. Odometer values and any available engine RPM remain raw. The 1.4.3 images cover the extended 22 Economy labels and handle extended initial status replies on Sorento UM; the 1.3.0 image labels covered 39 Standard units. Labels do not control features.
