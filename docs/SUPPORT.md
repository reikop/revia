# 지원 차량과 설치 경로 · Supported vehicles and installation routes

[문서 안내](README.md) · [설치 안내](INSTALL.md) · [모델 검색](https://reikop.github.io/revia/#support) · [English](#english)

**차량 이름만으로 설치 방법을 고르지 마세요.** 정차 후 순정 내비의 **설정 → 일반 → SW 정보/업데이트**에서 전체 내비 모델명을 확인하세요. 내비게이션 펌웨어는 최신 버전을 권장하며, 펌웨어 버전·빌드 번호로 기능을 막지 않습니다. 설치 전에 Android API 17과 순정 차량 서비스 응답을 확인합니다.

국내 5세대 내비 110개 모델을 설치 방법에 따라 세 묶음으로 구분합니다. **설치 경로**는 REVIA 두 앱을 넣는 공개 절차가 준비되었다는 뜻이며, 실차 검증 여부는 별도입니다.

| 묶음 | 모델 수 | 현재 확인 범위 | 설치 방법 |
| --- | ---: | --- | --- |
| 호환 모비스 D-Audio Plus | 44 | 신호 경로·설치기 | **A.** PC/휴대폰 설치기와 USB 디버깅 |
| 국내 LG `koecn` (쏘렌토 UM 포함) | 61 | 16개 배포본·두 코드 세대 전수 조사, 모델별 최소 이미지 16개 생성·검증. 실차 미검증 | **B.** FAT32 SD카드 최소 `upgrade.lgk` 업데이트 (모델별 이미지 선택) |
| 고급형 P5 (K9·넥쏘) | 5 | 별도 Teruten 패키지, 메뉴·ADB 미확인 | **C.** 미지원 — `.lgk` 적용 금지 |

<a id="mobis"></a>

## A. 호환 모비스 D-Audio Plus

- 대상: 국내 모비스 44개 모델. 이 중 6개 전용 제품은 `jsn_kr`, `pd_kr`, `js_kr`, `adpe_kr`, `tlfl_kr`, `qx_kr`이며 JS·AD PE·TL FL·QX 제품명은 추정입니다. 나머지 호환 기기는 설치기가 API 17, 제품명, `daudioplus` 기기 조건과 `automotive` 라이브러리를 확인합니다.
- 설치: [PC/휴대폰 설치기](https://github.com/reikop/revia/releases/latest)로 두 앱을 함께 설치합니다. 표준형 5세대(STDGEN5)는 **설정 → SW 정보/업데이트**의 왼쪽 숨은 영역 5회 → 오른쪽 1회(첫 터치부터 10초)로 엔지니어링 모드를 열고, **Diagnosis → Factory Test**에서 `0A 01` → `65 01` → `0A 02`를 각각 SEND합니다. 이미 ‘내 앱’이 있으면 **내 앱 → USB 디버깅 → ON**을 사용할 수 있습니다.
- 자세한 절차: [차종별 엔지니어링 모드](ENGINEERING.md#stdgen5) · [ADB 연결](ADB.md) · [설치·복귀](INSTALL.md)
- 확인 범위: 벨로스터 N `jsn_kr`의 구버전 설치 기록이 있으며, 1.3.0 이후 버전과 다른 모델의 실차 검증은 별도입니다. 엔지니어링 모드 진입은 화면 구성이 다르면 중단하고 정비 안내를 확인하세요.

<a id="lg"></a>

## B. 국내 LG `koecn` — 최소 펌웨어 업데이트

**[LG 기능별 지원 범위](compatibility/koecn-features.md) · [61개 모델별 표](compatibility/koecn-features.csv)**

기존 16개 이미지에는 1.3.0 두 앱이 들어 있습니다. 다음 공통 빌드는 LG PAN 서비스 설정과 LG 대상 USB·OTA 앱 업데이트를 추가합니다. PAN에는 시스템 권한과 실제 서비스 응답이 필요합니다. LG 차량 신호와 GPS 계기판은 PAN 없이 사용할 수 있습니다.

- 대상: 국내 LG 내비 `koecn` 61개 모델 전체(쏘렌토 UM 4개 모델 포함). 정확한 모델명은 **SETUP → 일반 → SW 정보/업데이트**에서 확인합니다.
- **전수 조사 완료:** 61개 모델의 16개 배포본을 두 코드 세대(10개 패키지·39개 모델, 6개 패키지·22개 경제형 모델)로 확인했습니다. 두 세대 모두 정상 메뉴로 ADB를 켜는 경로가 없고, 같은 SD카드 루트 `upgrade.lgk` 최소 업데이트·리팩 구조·첫 부팅 실행 훅을 적용할 수 있습니다.
- **이미지 준비 완료:** 16개 그룹별로 REVIA 두 앱, 첫 부팅 실행 스크립트, setuid root 도우미 `/system/bin/reviasu`(호환용 `/system/bin/amossu` 심볼릭 링크 포함)를 넣은 최소 `upgrade.lgk`를 생성·검증했습니다. `reviasu`는 root 명령을 실행하므로 신뢰 환경에서만 사용하세요. 공용 일반형(8개 모델, 쏘렌토 UM 일반형 포함)과 공용 UVO(21개 모델, 쏘렌토 UM UVO 포함) 이미지가 29개 모델을 덮고, 나머지 14개 이미지가 32개 모델을 덮습니다.
- 설치: **FAT32** 별도 SD카드(4GB 이상 권장)에 모델에 맞는 이미지를 넣습니다. REVIA USB 도구에서 차량 모델을 선택해 쓰고 다시 읽어 검증하거나, 이미지 이름을 `upgrade.lgk`로 바꿔 SD카드 **맨 루트**에 복사합니다. 원래 지도 SD카드는 빼서 보관합니다. 정차 후 SD카드를 꽂고 업데이트 팝업 또는 **SETUP → 일반 → SW 정보/업데이트 → 업데이트**를 실행합니다. 첫 부팅 뒤 ‘내 앱’ 바로가기를 설정하고 원래 지도 SD카드를 다시 꽂습니다. 롤백은 원본 순정 `upgrade.lgk`로 같은 방법으로 합니다.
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
3. 설치·업데이트 중에는 차를 주차하고 전원을 유지합니다. 문제가 생기면 진행을 멈추고 원본 펌웨어와 지도 SD카드를 보관한 뒤 [설치 안내](INSTALL.md)의 복구 절차를 확인합니다.
4. 릴리스 자산과 체크섬은 [최신 릴리스](https://github.com/reikop/revia/releases/latest)에서 확인합니다. LG 모델별 이미지 파일명과 SHA-256은 [LG 최소 펌웨어 안내](LG_FIRMWARE.md)에 있습니다.

## English

[Documentation](README.md) · [Installation](INSTALL.md#english) · [Model search](https://reikop.github.io/revia/?lang=en#support)

**Do not choose an installation route from the vehicle name alone.** Park, then check the full head-unit model under **Settings → General → SW Info/Update**. Keep the navigation firmware up to date; firmware versions and build numbers are not used as feature gates. Installation checks Android API 17 and the factory vehicle services.

The 110 Korean Gen5 models fall into three installation groups. **Installation route** means a public procedure for installing the two REVIA apps is prepared. In-car validation is separate.

| Group | Models | Current scope | Installation route |
| --- | ---: | --- | --- |
| Compatible Mobis D-Audio Plus | 44 | Signal paths and installers | **A.** PC/phone installer with USB debugging |
| Korean LG `koecn` (includes Sorento UM) | 61 | All 16 packages across two code generations surveyed; 16 model images built and verified; in-car unverified | **B.** Minimal `upgrade.lgk` on a FAT32 SD card (choose the matching model image) |
| Premium P5 (K9 and NEXO) | 5 | Separate Teruten package; menus and ADB unverified | **C.** Not supported — do not apply `.lgk` |

### A. Compatible Mobis D-Audio Plus

Targets are the 44 Korean Mobis models. Six dedicated products are `jsn_kr`, `pd_kr`, `js_kr`, `adpe_kr`, `tlfl_kr` and `qx_kr`; the JS, AD PE, TL FL and QX product names are provisional. For other compatible units the installer checks API 17, product identity, `daudioplus` device fields and the `automotive` library.

Install both apps with a [PC/phone installer](https://github.com/reikop/revia/releases/latest). On STDGEN5 units, open **Settings → SW Info/Update**, tap the hidden left area five times and the right area once within 10 seconds of the first tap, then use **Diagnosis → Factory Test** with `0A 01`, `65 01`, `0A 02`, sending each line separately. If My Apps is already installed, use **My Apps → USB debugging → ON**. See [engineering mode](ENGINEERING.md#stdgen5), [ADB connection](ADB.md) and [installation and recovery](INSTALL.md#english). Installation was recorded on an older `jsn_kr` build; newer releases and other models still need separate in-car checks.

### B. Korean LG `koecn` — minimal firmware update

See the [LG feature overview](compatibility/koecn-features.md#english). LG vehicle readings and GPS work independently of PAN. The 16 images contain 1.3.0. The next common build adds permission-dependent LG PAN control and signed LG USB/OTA app update support.

All 61 Korean LG `koecn` models, including the four Sorento UM models, are covered. All 16 packages were surveyed across two code generations (10 packages/39 models and 6 packages/22 Economy models). Neither generation exposes a normal-menu ADB path, and all support the same root `upgrade.lgk` SD layout, minimal repack structure and first-boot launcher hook.

Sixteen minimal `upgrade.lgk` images were built and verified. Each includes `/system/bin/reviasu`, a setuid-root helper (with `/system/bin/amossu` compatibility symlink) that can run root commands; use only in trusted environments. The shared standard image covers 8 models (including Sorento UM non-UVO) and the shared UVO image covers 21 models (including Sorento UM UVO); the other 14 images cover the remaining 32 models. Use the REVIA USB tool to select the exact model and write the image to a separate FAT32 SD card (4 GB or larger recommended), or rename the matching image to `upgrade.lgk` and copy it alone to the card root. Keep the original map SD card safe. Park, insert the card, confirm the update prompt or open **SETUP → General → SW Info/Update → Update**, wait for reboot, configure My Apps quick entry on first boot, and reinsert the map SD card. Roll back with the original factory `upgrade.lgk`.

See the [Korean LG minimal firmware update guide](LG_FIRMWARE.md) for the model-to-image table, all SHA-256 values and details. Do not use LG images on Mobis units, All New Sorento (S4AM), Sorento MQ4 or Premium P5. Model `carType`/option handling, update acceptance, same-version reinstall, quickboot and live operation remain **unverified in a vehicle**.

### C. Premium P5 — currently unsupported

Models: Kia K9 `RJAS.P5BLC.KR`, `RJBS.P5BLC.KR`, `RJCS.P5BLC.KR` and Hyundai NEXO `FEAF.P5BLC.KR`, `FECF.P5BLC.KR`. P5 packages contain no `upgrade.lgk`; they use `AppUpgrade`, `mango-rootfs.tar`, `mango-rwdata.tar`, `HU/firmware/update.tar.gz` and other files with a Teruten `TER` trailer. The internal OS, settings apps, engineering menus and ADB setting are unverified. Do not apply the `.lgk` SD procedure and do not list P5 as install-supported yet. See the [Premium engineering record](ENGINEERING.md#premium).
