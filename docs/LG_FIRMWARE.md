# 국내 LG 내비 최소 펌웨어 업데이트 · Korean LG minimal firmware update

[문서 안내](README.md) · [지원 차량과 설치 경로](SUPPORT.md) · [설치 안내](../INSTALL.md) · [English](#english)

> **국내 LG 내비 `koecn` 61개 모델 전체(쏘렌토 UM 포함)에 적용합니다.**  
> 16개 배포본을 두 코드 세대(10개 패키지·39개 모델, 6개 패키지·22개 경제형 모델)로 전수 조사했고, 모델별 최소 `upgrade.lgk` 16개를 생성·검증했습니다.  
> 호환 모비스 D-Audio Plus, 올 뉴 쏘렌토(S4AM), 쏘렌토 MQ4, 고급형 P5(K9·넥쏘)에는 적용하지 않습니다.

이 경로는 일반 메뉴에서 ADB를 켤 수 없는 국내 양산 LG 내비에 REVIA 두 앱을 미리 넣은 **최소 `upgrade.lgk`**를 설치할 때 사용합니다. 별도 지도·VR 데이터는 넣지 않으며, 기존 지도 SD카드는 건드리지 않습니다.

**실차 검증 전입니다.** 정차한 상태에서 진행하고, 원본 순정 `upgrade.lgk`와 지도 SD카드를 보관하세요.

설치 전 최신 순정 내비 펌웨어로 업데이트할 것을 권장합니다. 최신 버전이 필수라는 근거는 확인되지 않았습니다. 도구는 펌웨어 버전이나 빌드 번호로 설치를 제한하지 않습니다. 최초 설치용 SD카드에는 전체 펌웨어 이미지가 들어 있어 기존 버전이 바뀔 수 있습니다. 차량에서 업데이트를 승인하기 전에 화면에 표시된 현재 버전과 설치할 버전을 확인하세요.

**설치 전 [LG 기능별 지원 범위](compatibility/koecn-features.md)를 확인하세요.** 아래 16개 이미지에는 계기판과 내 앱 1.3.0이 들어 있습니다. LG PAN 설정·계기판 글꼴·LG 대상 USB 및 OTA 앱 업데이트는 다음 공통 빌드의 기능입니다. 아래 1.3.0 이미지에는 포함되지 않았습니다.

## 모델별 이미지

정확한 전체 모델명은 내비의 **SETUP → 일반 → SW 정보/업데이트**에서 확인하세요. 아래 표의 모델명이 정확히 일치할 때만 해당 이미지를 사용합니다. 같은 표에 묶인 모델은 같은 원본 시스템 이미지를 공유합니다.

| 구분 | 이미지 파일 | 크기(B) | SHA-256 |
| --- | --- | ---: | --- |
| 국내 LG 공용 UVO (21개 모델, 쏘렌토 UM 포함) | [`revia-lg-345588-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345588-upgrade.lgk) | 1,811,654,349 | `b99bbf9193ca632f6b184fc5022c94fc9b5029a3ce0c80d82165b9e90cfd7d33` |
| 국내 LG 공용 표준형 (8개 모델, 쏘렌토 UM 포함) | [`revia-lg-345945-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345945-upgrade.lgk) | 1,220,430,577 | `996b33a6b4790d12bb075dc397d8177b7805a6a8f0b895dc4dc608d3f6cf1ebb` |
| 기아 스팅어 UVO (3개 모델) | [`revia-lg-345946-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345946-upgrade.lgk) | 1,741,294,433 | `023e7b209e38093deff9272fa72985ab3465c29f100ccc6bf9d14dc9ee045116` |
| 기아 스팅어 표준형 일반 | [`revia-lg-345947-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345947-upgrade.lgk) | 1,206,704,697 | `7a0d28628bc09dc01df6ee057175031860db54bbb6145d939e9ab3333cf3feb5` |
| 기아 K7 2019 UVO | [`revia-lg-345948-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345948-upgrade.lgk) | 1,741,294,433 | `77a061a3337c8bac4019d1ab42508f79a64393b3c927ef74aa7fc5952d59615f` |
| 기아 K7 2018·2019 표준형 일반 | [`revia-lg-345949-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345949-upgrade.lgk) | 1,206,704,697 | `69a279bf245d42a7cb3f48015ddae37313e6c3ab164317d4a8e319ddaf73922e` |
| 기아 K7 하이브리드 UVO | [`revia-lg-345950-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345950-upgrade.lgk) | 1,722,419,397 | `7596eb53ca732cdd1ce3419de454684fccffaeccd5c16bcca7dcc55f95828c33` |
| 기아 K7 하이브리드 표준형 일반 | [`revia-lg-345951-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345951-upgrade.lgk) | 1,198,315,669 | `47e6b2b39a9b35a91b888df10f13963f5d28137f22fe0fb3baa663b0528d1fdf` |
| 기아 K7 하이브리드 2018 UVO | [`revia-lg-345952-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345952-upgrade.lgk) | 1,741,294,433 | `a62decb9b4f959d5deeef65c1373b455b1bcaab5771e73ada066403f37b90bc8` |
| 기아 K7 하이브리드 2018 표준형 일반 | [`revia-lg-345953-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345953-upgrade.lgk) | 1,206,704,697 | `8eb8809cbe545c210f0b284054e3222f32be4a3639d78c595b7374ae95fb8773` |
| 현대 아반떼 AD·아이오닉 하이브리드 경제형 | [`revia-lg-345954-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345954-upgrade.lgk) | 938,446,423 | `8a81c4104a84c512c4946464abca428c7e9ffe0f45b7ae9ef5eb20d3c4b9de85` |
| 기아 K5 2015·스포티지 QL 2015 경제형 | [`revia-lg-346347-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346347-upgrade.lgk) | 936,783,447 | `0cb5d062a3044568dfe07bd45ffd598d2181d9319f85d47992e29f4f2b047819` |
| 현대 그랜드 스타렉스 2016·2018 경제형 | [`revia-lg-346348-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346348-upgrade.lgk) | 942,641,179 | `8d6710cc39b823d0defbfb60d4656649c28b77ae1304b50d34abe94810c47e02` |
| 기아 경제형 공용 (14개 모델) | [`revia-lg-346349-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346349-upgrade.lgk) | 968,241,803 | `af4ea27711ef42f0ef0c399f3be143d9678680c6643091059b5041cab4671538` |
| 기아 올 뉴 K7 경제형 | [`revia-lg-346350-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346350-upgrade.lgk) | 936,333,763 | `01f298af46f59c78049043a7bcb47a3b736ef36ffb03bef6a1861d2a156a5d87` |
| 기아 K7 2017 경제형 | [`revia-lg-346351-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346351-upgrade.lgk) | 936,333,763 | `6eefc28118a879d3b7c29df188074a723672a10e83fc1ad61ab76fcf3f04ce6f` |

### 모델명 대조표

| 구분 | 이미지 파일 | 대상 내비 모델명 |
| --- | --- | --- |
| 국내 LG 공용 UVO (21개 모델, 쏘렌토 UM 포함) | [`revia-lg-345588-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345588-upgrade.lgk) | `BDAS.S5ALC.KR`, `BDBS.S5ALC.KR`, `DEAE.S5ALC.KR`, `DEAP.S5ALC.KR`, `DEBE.S5ALC.KR`, `DECH.S5ALC.KR`, `HMAS.S5ALC.KR`, `HMBS.S5ALC.KR`, `JACS.S5ALC.KR`, `JFCH.S5ALC.KR`, `JFDS.S5ALC.KR`, `QLCS.S5ALC.KR`, `QLDS.S5ALC.KR`, `QLES.S5ALC.KR`, `QLFS.S5ALC.KR`, `UMAS.S5ALC.KR`, `UMBS.S5ALC.KR`, `UMCS.S5ALC.KR`, `YBCS.S5ALC.KR`, `YPCS.S5ALC.KR`, `YPDS.S5ALC.KR` |
| 국내 LG 공용 표준형 (8개 모델, 쏘렌토 UM 포함) | [`revia-lg-345945-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345945-upgrade.lgk) | `BDAS.S5ALN.KR`, `DECH.S5ALN.KR`, `JABS.S5ALN.KR`, `QLCS.S5ALN.KR`, `TAMAS.S5ALN.KR`, `TAMBS.S5ALN.KR`, `UMAS.S5ALN.KR`, `YBBS.S5ALN.KR` |
| 기아 스팅어 UVO (3개 모델) | [`revia-lg-345946-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345946-upgrade.lgk) | `CKAS.S5ALC.KR`, `CKBS.S5ALC.KR`, `CKCS.S5ALC.KR` |
| 기아 스팅어 표준형 일반 | [`revia-lg-345947-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345947-upgrade.lgk) | `CKAS.S5ALN.KR` |
| 기아 K7 2019 UVO | [`revia-lg-345948-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345948-upgrade.lgk) | `YGDS.S5ALC.KR` |
| 기아 K7 2018·2019 표준형 일반 | [`revia-lg-345949-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345949-upgrade.lgk) | `YGCS.S5ALN.KR` |
| 기아 K7 하이브리드 UVO | [`revia-lg-345950-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345950-upgrade.lgk) | `YGAH.S5ALC.KR` |
| 기아 K7 하이브리드 표준형 일반 | [`revia-lg-345951-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345951-upgrade.lgk) | `YGAH.S5ALN.KR` |
| 기아 K7 하이브리드 2018 UVO | [`revia-lg-345952-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345952-upgrade.lgk) | `YGBH.S5ALC.KR` |
| 기아 K7 하이브리드 2018 표준형 일반 | [`revia-lg-345953-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345953-upgrade.lgk) | `YGBH.S5ALN.KR` |
| 현대 아반떼 AD·아이오닉 하이브리드 경제형 | [`revia-lg-345954-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345954-upgrade.lgk) | `ADAS.S5ALN.KR`, `AEAH.S5ALN.KR` |
| 기아 K5 2015·스포티지 QL 2015 경제형 | [`revia-lg-346347-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346347-upgrade.lgk) | `JFAS.S5ALN.KR`, `QLAS.S5ALN.KR` |
| 현대 그랜드 스타렉스 2016·2018 경제형 | [`revia-lg-346348-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346348-upgrade.lgk) | `TQAS.S5ALN.KR`, `TQBS.S5ALN.KR` |
| 기아 경제형 공용 (14개 모델) | [`revia-lg-346349-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346349-upgrade.lgk) | `DEAH.S5ALN.KR`, `DEBH.S5ALN.KR`, `JAAS.S5ALN.KR`, `JFAH.S5ALN.KR`, `JFBH.S5ALN.KR`, `JFBS.S5ALN.KR`, `JFCS.S5ALN.KR`, `PSAS.S5ALN.KR`, `QLBS.S5ALN.KR`, `RPAS.S5ALN.KR`, `YBAS.S5ALN.KR`, `YDAS.S5ALN.KR`, `YPAS.S5ALN.KR`, `YPBS.S5ALN.KR` |
| 기아 올 뉴 K7 경제형 | [`revia-lg-346350-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346350-upgrade.lgk) | `YGAS.S5ALN.KR` |
| 기아 K7 2017 경제형 | [`revia-lg-346351-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-346351-upgrade.lgk) | `YGBS.S5ALN.KR` |

- 모든 이미지는 원본과 같은 크기이며 파티션을 늘리지 않습니다. 두 REVIA 앱, `/system/etc/install-recovery.sh`, setuid root 도우미 `/system/bin/reviasu`와 호환용 `/system/bin/amossu -> reviasu` 심볼릭 링크가 추가됩니다.
- [`revia-lg-345945-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345945-upgrade.lgk)에는 일반형 8개 모델(쏘렌토 UM 일반형 포함), [`revia-lg-345588-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345588-upgrade.lgk)에는 UVO 21개 모델(쏘렌토 UM UVO 포함)이 포함됩니다.
- 나머지 14개 이미지는 나머지 32개 모델을 덮습니다. 모델명이 다르면 다른 이미지를 쓰지 마세요.
- [SHA256SUMS.txt](https://github.com/reikop/revia/releases/latest/download/SHA256SUMS.txt)와 위 해시를 대조하세요.

## reviasu 루트 도우미

16개 이미지 모두에 **setuid root** 도우미 `/system/bin/reviasu`(mode `04755`, 정적 ARM 바이너리)가 들어 있습니다. 기존 REVIA 코드가 사용하는 `/system/bin/amossu` 경로는 `/system/bin/reviasu`를 가리키는 호환 심볼릭 링크로 제공됩니다.

```sh
reviasu -c 'id'
reviasu /data/local/tmp/script.sh
reviasu pm list packages
```

- `reviasu`는 root로 명령을 실행하므로 **기기 안의 앱이나 셸에서 호출할 수 있으면 root 권한을 얻습니다.** 신뢰할 수 있는 차량·테스트 환경에서만 사용하고, 필요 없으면 원래 순정 이미지로 되돌리세요.
- 소스는 `installer/reviasu/`, 빌드는 `bash scripts/build_reviasu.sh`입니다.
- 실차에서 setuid 실행은 아직 검증하지 않았습니다.`

## 준비물

- 정확한 내비 모델명 확인: **SETUP → 일반 → SW 정보/업데이트**
- **FAT32** 별도 SD카드 (4GB 이상 권장, 원래 지도 SD카드와 다른 카드)
- USB 카드 리더. 도구가 인터넷으로 선택한 모델의 이미지 한 개를 받으므로 이미지를 미리 받을 필요는 없습니다.
- REVIA USB 도구 ([Windows](https://github.com/reikop/revia/releases/latest/download/revia-usb-tool-windows.zip) · [macOS](https://github.com/reikop/revia/releases/latest/download/revia-usb-tool-mac.zip)) — 내장 SD 슬롯이 도구 목록에 보이지 않으면 USB SD카드 리더를 사용하세요.
  - 도구의 **국내 LG 내비 · 최초 설치 → 최초 설치 SD 만들기**를 엽니다. 차종명이나 내비 모델명으로 검색합니다. 예를 들어 쏘렌토 UM 일반형 `UMAS.S5ALN.KR`과 UVO `UMAS.S5ALC.KR`은 다른 이미지를 사용합니다. 전체 모델명을 대조한 뒤 확인란을 선택하세요.
  - 도구를 쓰지 않을 때는 표의 이미지 파일을 내려받아 이름을 `upgrade.lgk`로 바꿔 FAT32 SD카드 **맨 루트**에 복사하고, PC에서 SHA-256을 대조하세요.

![차종을 검색하고 순정 화면과 같은 전체 내비 모델명을 선택하는 예시](images/lg-sd-picker-ko.png)

이미 받아 둔 이미지가 있다면 배포 파일명을 유지하고 `REVIA-USB.exe` 또는 `REVIA USB.app`과 같은 폴더에 두세요. 도구는 선택한 모델에 맞는 파일이 없을 때만 정식 릴리스에서 받습니다. 로컬 파일의 크기나 SHA-256이 다르면 쓰지 않습니다. SD카드에서 다시 읽어 확인한 후 임시 다운로드를 지웁니다. 지도 파일 감지는 보조 검사입니다. 원본 지도 SD카드를 리더에 넣거나 포맷하지 마세요.

## 설치 순서

1. **원래 지도 SD카드를 빼서 안전하게 보관**합니다.
2. 모델에 맞는 최소 업데이트 이미지를 FAT32 SD카드에 넣습니다.
   - 도구에서 별도 FAT32 카드 선택 → **최초 설치 SD 만들기** → 차종 검색 → 전체 내비 모델명 선택 및 확인 → **선택한 이미지로 만들기** → 검증 완료 후 **꺼내기**
   - 수동: FAT32 루트에 `upgrade.lgk` 파일 하나만 복사
3. 차량을 **정차**하고 전원을 안정적으로 유지한 상태에서 SD카드를 꽂습니다.
4. 순정 업데이트 팝업이 뜨면 확인합니다. 팝업이 없으면 **SETUP → 일반 → SW 정보/업데이트**에서 **업데이트** 버튼을 누릅니다.
   - `업데이트 확인` 버튼은 버전 확인용이므로 이 단계에서는 누르지 않습니다.
5. 차량 화면의 변형/버전 안내를 확인하고 업데이트를 시작합니다.
   - 동일 버전 재설치 안내가 나올 수 있습니다.
   - 거부되거나 오류가 나오면 진행을 멈추고 화면 문구를 기록하세요.
6. 진행 중에는 **SD카드를 빼거나 전원을 끄지 않습니다.** 자동 재부팅이 끝날 때까지 기다립니다.
7. 첫 부팅은 시스템 검사·앱 최적화로 평소보다 오래 걸릴 수 있습니다. 부팅 후 **‘내 앱’이 자동으로 한 번 열리면** 화면의 바로가기 설정(가장자리 버튼/알림)을 켜고 저장합니다.
   - 설정을 저장하기 전까지는 부팅 후 ‘내 앱’이 한 번씩 자동으로 열립니다.
8. 업데이트가 끝나면 **원래 지도 SD카드를 다시 꽂아** 지도가 정상 표시되는지 확인합니다.

## 롤백

문제가 생기면 원본 순정 `upgrade.lgk`를 같은 방법(FAT32 SD 루트)으로 설치합니다. 원본 파일을 보관한 뒤 진행하세요. 업데이트로 지도 SD카드가 지워지지는 않지만, 원본 지도 SD카드를 포맷하지 말고 그대로 보관하세요. 원본 파일이 없으면 공식 배포본에서 같은 모델의 원본을 다시 준비하세요.

## 확인 범위와 주의

- 소스 분석으로 확인한 대상: 국내 LG `koecn` 61개 모델의 16개 배포본(두 코드 세대). 정상 메뉴에서 ADB를 켜는 경로가 확인되지 않았고, 같은 SD 최소 업데이트·리팩 구조와 첫 부팅 실행 훅이 모든 패키지에 있음을 확인했습니다.
- 원본 이미지에 두 REVIA 앱을 넣은 16개 최소 이미지를 생성하고, SYST 여유 공간·해시·앱 readback·부트스트랩·e2fsck·LGK 재암호화를 검증했습니다.
- **실차 미검증:** 모델별 `carType`·옵션·업데이트 수락, 동일 버전 재설치, `SNAP/SSNP` quickboot, 첫 부팅 시간, 실제 앱 실행과 차량 신호 수신은 테스트 차량에서 확인해야 합니다.
- SD카드 대신 USB만 꽂는 자동 팝업은 차량의 `misc.upgrade.engmode` 설정에 따라 달라질 수 있어 이 안내에서는 **FAT32 SD카드**를 사용합니다.
- LGE RSA 키로 다시 서명하지는 않았고 LGK 컨테이너의 FNV-1a·SHA-256·CRC32만 재계산했습니다. 거부/오류가 나오면 중단하고 화면 문구를 기록하세요.
- UART/복구 수단과 원본 순정 파일을 확보한 뒤 테스트 차량에서 먼저 확인하는 것을 권장합니다.

## English

**Applies to all 61 Korean LG `koecn` models, including the four Sorento UM models.** The 16 package groups were surveyed across two code generations (10 packages/39 models and 6 packages/22 Economy models), and 16 minimal `upgrade.lgk` images were built and verified. Do not use on compatible Mobis D-Audio Plus units, All New Sorento (S4AM), Sorento MQ4 or Premium P5 (K9/NEXO).

This route preinstalls the two REVIA apps in a minimal `upgrade.lgk` for production Korean LG units whose normal menu has no ADB activation path. The package omits map and VR data. **In-car validation is pending.** Park first and keep the original factory `upgrade.lgk` and map SD card for rollback.

We recommend updating to the latest factory navigation firmware first. We have not established that the latest version is required. The tool does not restrict installation by firmware version or build number. The first-install SD card contains a full firmware image that may change the installed version. Review the current and proposed versions shown by the head unit before confirming.

Read the [LG feature overview](compatibility/koecn-features.md#english) before installation. The 16 images contain the dashboard and My Apps 1.3.0. The next common build adds LG PAN settings, dashboard fonts and LG update support. The 1.3.0 images below do not include these changes.

### Image selection

Check the exact full model under **SETUP → General → SW Info/Update**, then match it to the table above. Never use an image whose model list does not match. The shared standard image ([`revia-lg-345945-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345945-upgrade.lgk), 8 models) includes Sorento UM non-UVO; the shared UVO image ([`revia-lg-345588-upgrade.lgk`](https://github.com/reikop/revia/releases/latest/download/revia-lg-345588-upgrade.lgk), 21 models) includes Sorento UM UVO. The other 14 images cover the remaining 32 models. Compare every download with [SHA256SUMS.txt](https://github.com/reikop/revia/releases/latest/download/SHA256SUMS.txt).

Search by vehicle or model code. Match the full identifier on the head unit and check the confirmation box. The tool checks for the exact release filename beside `REVIA-USB.exe` or `REVIA USB.app`. If absent, it downloads one image from a published release and removes its temporary download after the job. Map file detection is a precaution. Keep the original map card out of the reader.

![Selecting the complete head unit model for the first-install SD card](images/lg-sd-picker-en.png)

### Procedure

1. Check the exact navigation model and keep the original map SD card safe.
2. Prepare a separate **FAT32** SD card (4 GB or larger recommended).
3. Use the REVIA USB tool ([Windows](https://github.com/reikop/revia/releases/latest/download/revia-usb-tool-windows.zip) / [macOS](https://github.com/reikop/revia/releases/latest/download/revia-usb-tool-mac.zip)): connect the separate FAT32 card via a USB reader → **Create first-install SD** → search and select the exact model → confirm → **Create with selected image** → **Eject** after verification. The tool verifies size/SHA-256, writes the root `upgrade.lgk`, and reads it back. Alternatively download the matching image, rename it to `upgrade.lgk`, and copy it alone to the FAT32 root; verify its SHA-256 on the PC.
4. Park the vehicle, keep stable power, insert the update SD card, and confirm the factory update prompt. If no prompt appears, open **SETUP → General → SW Info/Update** and press **Update** (not **Check Updates**).
5. Confirm the variant/version shown by the head unit and start the update. Stop and record the on-screen message if rejected or if an error occurs.
6. Do not remove the card or cut power during the update. Wait for the automatic reboot; the first boot may take longer.
7. On first boot, My Apps opens once automatically until you save its shortcut setting. Configure the edge button/notification, then reinsert the original map SD card and confirm navigation maps.
8. Keep the original factory `upgrade.lgk` as rollback; reinstall it the same way. If missing, obtain the original package for the exact model from the official distribution.

In-car validation remains pending for model `carType`/option handling, update acceptance, same-version reinstall, `SNAP/SSNP` quickboot, first-boot time and live app/signal operation. Each image contains the two REVIA APKs, `/system/etc/install-recovery.sh`, the setuid-root `/system/bin/reviasu` helper and the compatibility symlink `/system/bin/amossu -> reviasu`. `reviasu` can run arbitrary root commands and must be treated accordingly. LGE RSA re-signing was not attempted; only the LGK container FNV-1a, SHA-256 and CRC32 values were recomputed. Keep UART/recovery available before testing on a vehicle.
