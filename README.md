# REVIA 엔진음 팩 1 · NEMESIS engine recordings

이 태그는 REVIA 1.0.0~1.3.0에서 요청하는 엔진음 6종 전용입니다.
앱은 [최신 정식 릴리스](https://github.com/reikop/revia/releases/latest)에서 받으세요.
휴대폰 인터넷을 연결하고 정차 상태에서 **설정 → 사운드 → 음원팩 받기**를 누르세요.
이전에 실패했다면 **다시 받기**를 누르면 됩니다. 재설치가 필요 없습니다.
엔진음을 재생하려면 엔진 사운드를 켜고 차량에서 유효한 RPM이 들어와야 합니다.

REVIA uses this fixed tag to download the six engine sound profiles separately.
It contains no app or OTA update. When parked, connect the phone's internet
and select **Settings → Sound → Get recording pack** or retry a previous download.
Enable engine sound and check for valid RPM readings before expecting playback.

## 출처와 제작 방법 / Source and reproduction

- 원본 녹음 / Original recordings — [xwtk/hmg_nemesis](https://github.com/xwtk/hmg_nemesis/tree/ce60530efca9932f4474a25fb742fce80cfedd1d), [AGPL-3.0-only](LICENSE-AGPL-3.0.txt).
- 2026-12-29 — 기존 배포본의 녹음 34개를 다시 검증해 같은 내용으로 배포했습니다. The conversion from stereo 44.1 kHz to mono 11.025 kHz PCM reproduces the [earlier sound pack](https://github.com/reikop/veloster-n-dashboard/releases/tag/v1.19.6) byte for byte.
- [원본 녹음과 변환 스크립트 / Original PCM and conversion script](https://github.com/reikop/revia/releases/download/v1.19.6/nemesis-v1-source.zip)
- [제작 방법 / Reproduction instructions](third_party/nemesis_audio/README.md) · [입력 목록 / Source manifest](third_party/nemesis_audio/source.json)
- The REVIA preparation tool is distributed under [GPL-3.0-only](LICENSE) with [attribution terms](ATTRIBUTION.md). The recordings retain their separate license.
