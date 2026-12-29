# 현대 아반떼 AD 2017 · 표준형 5세대 블루링크

[블루링크 주소표](../../avante-ad-2017-bluelink.md) · [차량 비교](../../index.html) · [공통 분석 및 시험 기록](../avante-ad-2017/README.md) · [연식별 복사표](../avante-ad-2017/hscan-compare.csv)

2026-12-29 · [현대자동차 국내 목록](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)의 `ADAS.S5AMC.KR`, `AVANTE_AD_2017_Bluelink`, `AD.KOR.SOP.V141.260114.STD_H`를 확인했다. 각각 1,048,452 B인 두 파일을 별도로 받아 목록의 크기와 CRC32를 대조했다.

| 블루링크 자료 | CRC32 | SHA-256 |
|---|---|---|
| `AVANTE_AD_2017_Bluelink.ver` | — | `69cadcf15825fef749dc86fcb1aebf8c12d7434d571cd08f119c245d0bcfe817` |
| `STDGEN5/kor/hyundaiA/update/micom/ad/micom_sw.bin` | `FD8BE70F` | `b13f1bb0181ae8a2c844ffbed19a7bcc9ac9ccb456d0683807f76c478da5f886` |
| `DAUDIOPLUS/kor/ad/update/micom/micom_sw.bin` | `197D2F46` | `f74715b73220aa7f0f88bb5a13ad1db520d9556e700c37384b4043f793068017` |

STDGEN5는 `hyundailowI`의 AD 파일과, DAUDIOPLUS는 DAUDIOPLUS_M의 AD 파일과 전체 바이트가 각각 같았다. 이 근거로 [수신 슬롯 64개와 RAM](../avante-ad-2017/can-buffers.csv), [읽기 함수 465개](../avante-ad-2017/readers.csv), [차체 17 B](../avante-ad-2017/body.csv)를 함께 사용한다. 오프셋은 위 각 파일의 시작이 0이다. STD와 DA의 주소는 서로 다르다.

`0x8BC7`의 계기판 속도 `0x02`, 누적 거리 `0x03`, 회전수 `0x08`, 시동 스위치·스타터 `0x01`은 원문 복사와 필드 추출을 모두 확인했다. [블루링크 CSV](../../avante-ad-2017-bluelink.csv)는 CAN 후보 97행과 파일별 마이컴 기록 9행씩을 담고 있다. 같은 파일의 합성 검사를 독립된 실차 검증으로 집계하지 않았다. 실제 장착 파일, Android 버전·API 17 서비스, 내비 수신, 신호 단위와 최초 측정 시각은 미확인이다. 경제형과 2019년형은 이 해석 범위에서 제외했다.
