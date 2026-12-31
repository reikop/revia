# 지원 차량과 설치 경로 · Supported vehicles and installation routes

[문서 안내](README.md) · [설치 안내](../INSTALL.md) · [모델 검색](https://reikop.github.io/revia/#support) · [English](#english)

**차량 이름만으로 설치 방법을 고르지 마세요.** 정차 후 순정 내비의 **설정 → 일반 → SW 정보/업데이트**에서 전체 내비 모델명을 확인하세요. 내비게이션 펌웨어는 최신 버전을 권장하며, 펌웨어 버전·빌드 번호로 기능을 막지 않습니다. 설치 전에 Android API 17과 순정 차량 서비스 응답을 확인합니다.

국내 5세대 내비 110개 모델을 세 묶음으로 구분합니다. 모델명 판별과 설치, 실차 수신은 별개입니다. **1.4.2는 계기판과 내 앱을 갱신합니다.** LG 시험 이미지 16개와 SD 제작 도구는 릴리즈마다 최신 앱을 자동으로 넣어 갱신합니다.

| 묶음 | 모델 수 | 현재 확인 범위 | 설치 방법 |
| --- | ---: | --- | --- |
| 모비스 D-Audio Plus | 44 | 제품·서비스 확인 필요 | **A.** USB 디버깅이 가능한 호환 내비에서 PC·휴대폰 설치기 사용 |
| 국내 LG `koecn` (쏘렌토 UM 포함) | 61 | 서비스·권한과 실차 설치 확인 필요 | **B.** SD카드(시험) · 최신 이미지에 현재 앱 자동 포함 · LG 1.3.0은 USB·OTA 불가 |
| 고급형 P5 (K9·넥쏘) | 5 | 별도 Teruten 패키지, 메뉴·ADB 미확인 | **C.** 미지원 — `.lgk` 적용 금지 |

<a id="mobis"></a>

## A. 호환 모비스 D-Audio Plus

- 대상: 국내 모비스 44개 모델. 이 중 6개 전용 제품은 `jsn_kr`, `pd_kr`, `js_kr`, `adpe_kr`, `tlfl_kr`, `qx_kr`이며 JS·AD PE·TL FL·QX 제품명은 추정입니다. 나머지 호환 기기는 설치기가 API 17, 제품명, `daudioplus` 기기 조건과 `automotive` 라이브러리를 확인합니다.
- 설치: [PC/휴대폰 설치기](https://github.com/reikop/revia/releases/latest)로 두 앱을 함께 설치합니다. 표준형 5세대(STDGEN5)는 **설정 → SW 정보/업데이트**의 왼쪽 숨은 영역 5회 → 오른쪽 1회(첫 터치부터 10초)로 엔지니어링 모드를 열고, **Diagnosis → Factory Test**에서 `0A 01` → `65 01` → `0A 02`를 각각 SEND합니다. 이미 ‘내 앱’이 있으면 **내 앱 → USB 디버깅 → ON**을 사용할 수 있습니다.
- 자세한 절차: [차종별 엔지니어링 모드](ENGINEERING.md#stdgen5) · [ADB 연결](ADB.md) · [설치·복귀](../INSTALL.md)
- 확인 범위는 벨로스터 N `jsn_kr`의 구버전 설치 기록과 [싼타페 TM 사용자의 1.3 업데이트 제보](https://github.com/reikop/revia/issues/2#issuecomment-8204896981)입니다. 1.4.2는 실차 검증 전입니다.

<a id="lg"></a>

## B. 국내 LG `koecn`

**[LG 기능별 지원 범위](compatibility/koecn-features.md) · [61개 모델별 표](compatibility/koecn-features.csv)**

LG 시험 이미지 16개에는 릴리즈마다 현재 두 앱이 자동으로 들어가며 현재 1.4.2 이미지가 제공됩니다. LG 1.3.0에서 USB·OTA로 1.4.2을 바로 설치할 수는 없으므로 최신 이미지를 한 번 설치하거나 두 앱을 함께 설치하세요. 1.4.0 이상은 LG PAN 서비스 설정과 LG 대상 USB·OTA 앱 업데이트를 지원합니다. PAN에는 시스템 권한과 실제 서비스 응답이 필요합니다. LG 차량 신호와 GPS 계기판은 PAN 없이 사용할 수 있습니다.

- 대상: 국내 LG 내비 `koecn` 61개 모델 전체(쏘렌토 UM 4개 모델 포함). 정확한 모델명은 **SETUP → 일반 → SW 정보/업데이트**에서 확인합니다.
- **전수 조사 완료:** 61개 모델의 16개 배포본을 두 코드 세대(10개 패키지·39개 모델, 6개 패키지·22개 경제형 모델)로 확인했습니다. 두 세대 모두 정상 메뉴로 ADB를 켜는 경로가 없고, 같은 SD카드 루트 `upgrade.lgk` 최소 업데이트·리팩 구조·첫 부팅 실행 훅을 적용할 수 있습니다.
- **최신 시험 이미지**에는 시스템 관리자 권한으로 명령을 실행할 수 있는 도구가 포함되어 있습니다. 해당 이미지의 실차 동작과 배포 조건은 확인 전입니다.
- **1.4.2 설치기**는 USB 디버깅 연결과 호환되는 LG 서비스가 필요합니다. 양산 내비의 일반 메뉴에서는 이 연결을 켜는 방법이 확인되지 않았습니다. [앱 설치 조건](../INSTALL.md)과 [업데이트 범위](USB_UPDATE.md)를 확인하세요.
- 자세한 절차·모델명 대조표·이미지별 SHA-256: [국내 LG 내비 최소 펌웨어 업데이트](LG_FIRMWARE.md)
- **적용 금지:** 호환 모비스, 올 뉴 쏘렌토(S4AM), 쏘렌토 MQ4, 고급형 P5에는 적용하지 않습니다. 다른 모델용 이미지를 복사하지 마세요.
- 확인 범위: 배포본 분석·최소 이미지 생성·해시/파일시스템/재암호화 검증까지이며 **실차 미검증**입니다. 모델별 `carType`·옵션·업데이트 수락, 동일 버전 재설치, 첫 부팅 시간, `SNAP/SSNP` quickboot, 실제 앱 실행과 차량 신호 수신은 테스트 차량에서 확인해야 합니다.

<a id="p5"></a>

## C. 고급형 P5 — 현재 미지원

- 대상 5개 모델: 기아 K9 `RJAS.P5BLC.KR`, `RJBS.P5BLC.KR`, `RJCS.P5BLC.KR`; 현대 넥쏘 `FEAF.P5BLC.KR`, `FECF.P5BLC.KR`.
- P5 배포본에는 `upgrade.lgk`가 없습니다. `AppUpgrade`, `mango-rootfs.tar`, `mango-rwdata.tar`, `HU/firmware/update.tar.gz` 등으로 구성된 별도 패키지이며 주요 파일이 Teruten `TER` 꼬리로 덮여 있습니다.
- 내부 OS·설정 앱·엔지니어링 메뉴·ADB 허용 여부는 아직 확인하지 못했습니다. **기존 `.lgk` SD 업데이트 절차를 적용하지 말고, REVIA 설치 지원으로 안내하지 마세요.**
- 조사 기록: [차종별 엔지니어링 모드 Premium 절](ENGINEERING.md#premium)

## 설치 전 공통 확인

1. 정차 후 **설정 → 일반 → SW 정보/업데이트**에서 전체 내비 모델명을 확인합니다. 같은 차명·연식도 내비 모델에 따라 설치 방법이 다릅니다.
2. 내비게이션 펌웨어를 최신 버전으로 업데이트하는 것을 권장합니다. 설치기는 펌웨어 버전·빌드 번호를 조건으로 사용하지 않고 실제 제품·API·서비스·파일을 검사합니다.
3. 설치·업데이트 중에는 차를 주차하고 전원을 유지합니다. 문제가 생기면 진행을 멈추고 원본 펌웨어와 지도 SD카드를 보관한 뒤 [설치 안내](../INSTALL.md)의 복구 절차를 확인합니다.
4. 앱 파일과 해당 체크섬은 [최신 릴리즈](https://github.com/reikop/revia/releases/latest)에서 확인합니다. 기존 LG 시험 자료의 체크섬과 구분하세요.

## English

[Documentation](README.md) · [Installation](../INSTALL.md#english) · [Model search](https://reikop.github.io/revia/?lang=en#support)

**Do not choose an installation route from the vehicle name alone.** Park, then check the full head-unit model under **Settings → General → SW Info/Update**. Keep the navigation firmware up to date; firmware versions and build numbers are not used as feature gates. Installation checks Android API 17 and the factory vehicle services.

The 110 Korean Gen5 models fall into three groups. Check model identification, installation and live reception separately. **1.4.2 updates the two car apps.** The 16 LG test images and SD tools remain in 1.4.0.

| Group | Models | Current scope | Installation route |
| --- | ---: | --- | --- |
| Mobis D-Audio Plus | 44 | Check product and factory services | **A.** PC or phone installer on compatible units with USB debugging |
| Korean LG `koecn` (includes Sorento UM) | 61 | Service, permission and in-car checks pending | **B.** SD card (test) · Current apps included automatically · No direct USB/OTA upgrade from LG 1.3.0 |
| Premium P5 (K9 and NEXO) | 5 | Separate Teruten package; menus and ADB unverified | **C.** Not supported — do not apply `.lgk` |

### A. Compatible Mobis D-Audio Plus

Targets are the 44 Korean Mobis models. Six dedicated products are `jsn_kr`, `pd_kr`, `js_kr`, `adpe_kr`, `tlfl_kr` and `qx_kr`; the JS, AD PE, TL FL and QX product names are provisional. For other compatible units the installer checks API 17, product identity, `daudioplus` device fields and the `automotive` library.

Install both apps with a [PC/phone installer](https://github.com/reikop/revia/releases/latest). On STDGEN5 units, open **Settings → SW Info/Update**, tap the hidden left area five times and the right area once within 10 seconds of the first tap, then use **Diagnosis → Factory Test** with `0A 01`, `65 01`, `0A 02`, sending each line separately. If My Apps is already installed, use **My Apps → USB debugging → ON**. See [engineering mode](ENGINEERING.md#stdgen5), [ADB connection](ADB.md) and [installation and recovery](../INSTALL.md#english). Installation was recorded on an older `jsn_kr` build; newer releases and other models still need separate in-car checks.

A [Santa Fe TM owner reported an update to 1.3](https://github.com/reikop/revia/issues/2#issuecomment-8204896981). In-car validation of 1.4.2 is pending.

### B. Korean LG `koecn`

See the [LG feature overview](compatibility/koecn-features.md#english). LG vehicle readings and GPS work independently of PAN. The 16 images are refreshed with the current apps on every release and the current images contain 1.4.2. LG 1.3.0 cannot upgrade by USB or OTA directly; install a current image or both apps together once. Version 1.4.0 and later add permission-dependent LG PAN control and signed LG USB/OTA app update support.

All 61 Korean LG `koecn` models, including the four Sorento UM models, are covered. All 16 packages were surveyed across two code generations (10 packages/39 models and 6 packages/22 Economy models). Neither generation exposes a normal-menu ADB path, and all support the same root `upgrade.lgk` SD layout, minimal repack structure and first-boot launcher hook.

The separate test images include a helper that can run commands with system administrator privileges. In-car operation and redistribution terms remain unverified. The helper is included in the LG test images in the 1.4.0 release. The [1.4.2 installer](../INSTALL.md#english) needs a USB debugging connection and supported LG services. Enabling this connection through normal menus remains unconfirmed on retail units.

See the [Korean LG minimal firmware update guide](LG_FIRMWARE.md) for the model-to-image table, all SHA-256 values and details. Do not use LG images on Mobis units, All New Sorento (S4AM), Sorento MQ4 or Premium P5. Model `carType`/option handling, update acceptance, same-version reinstall, quickboot and live operation remain **unverified in a vehicle**.

### C. Premium P5 — currently unsupported

Models: Kia K9 `RJAS.P5BLC.KR`, `RJBS.P5BLC.KR`, `RJCS.P5BLC.KR` and Hyundai NEXO `FEAF.P5BLC.KR`, `FECF.P5BLC.KR`. P5 packages contain no `upgrade.lgk`; they use `AppUpgrade`, `mango-rootfs.tar`, `mango-rwdata.tar`, `HU/firmware/update.tar.gz` and other files with a Teruten `TER` trailer. The internal OS, settings apps, engineering menus and ADB setting are unverified. Do not apply the `.lgk` SD procedure and do not list P5 as install-supported yet. See the [Premium engineering record](ENGINEERING.md#premium).
