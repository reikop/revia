# 현대 LF 쏘나타 뉴라이즈 · 일반형 표준형 5세대 블루링크

[블루링크 주소표](../../sonata-lf-new-rise-bluelink.md) · [차량 비교](../../index.html) · [분석 근거와 파일별 해시](../sonata-lf-new-rise/README.md) · [수신 RAM](../sonata-lf-new-rise/can-buffers.csv) · [읽기 함수 469개](../sonata-lf-new-rise/readers.csv)

2026-12-29 · `LFAS.S5AMC.KR`의 `LFSONATA_NewRise_Bluelink`에서 `LFFL.KOR.SOP.V141.260114.STD_H`를 선택했다. 아래 두 파일을 표준 내비와 별도로 받아 배포 목록의 크기 및 CRC32를 검증했다.

| 블루링크 파일 | CRC32 | 표준 내비와의 대조 |
|---|---|---|
| `STDGEN5/kor/hyundaiB/update/micom/lffl/micom_sw.bin` | `292BB650` | hyundailowJ의 lffl과 전체 바이트 동일 |
| `DAUDIOPLUS/kor/lffl/update/micom/micom_sw.bin` | `B6A10B90` | DAUDIOPLUS_M의 lffl과 전체 바이트 동일 |

같은 파일의 분석을 중복 집계하지 않도록 수신표와 내부 읽기 함수표를 공유한다. 블루링크 주소표의 DA는 DAUDIOPLUS다. 각 내비의 신호 비교 화면에는 사양을 따로 표시한다.

RPM과 누적 거리의 원시 추출, 시동 관련 비트와 ACC 메시지 조립을 대조했다. 실제 장착 파일, Android 제품명·API, 내비 서비스 구독, 실차 수신은 확인되지 않았다. [HEV와 PHEV](../sonata-lf-hybrid/README.md)는 별도 사양이다. 임시 파일 정리 내역은 [공통 기록](../sonata-lf-new-rise/README.md)에 남긴다.
