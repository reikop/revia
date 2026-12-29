<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->

# 현대·기아 국내 순정 5세대 분석 순서

[차종·내비 모델 검색](priority.html) · [집계 기준과 출처](SALES_SOURCES.md) · [판매량 CSV](sales-kr.csv) · [내비 사양 CSV](gen5-kr.csv) · [신호 비교](README.md)

2018~2019년 국내 **차명별 판매량** 합계가 큰 순서다. 동일 차명의 다른 세대와 내비 미장착 차량을 포함한다. 5세대 내비의 실제 장착 대수와 사양별 판매량은 공개 자료에서 구분되지 않는다.

**30개 차명, 117개 세부 조합 중 117개**에 확인 기록이 있다. 배포 목록 대조만으로는 국내 마이컴의 신호나 내비 수신 여부를 알 수 없다. 실차 지원 여부는 [REVIA 차종 목록](../../VEHICLE_DATA.md)에서 확인한다.

| 순위 | 차명 | 2018년 | 2019년 | 합계 | 배포 항목 / 세부 조합 | 사양별 기록 |
|---:|---|---:|---:|---:|---:|---|
| 1 | 현대 그랜저 | 113,101 | 103,349 | **216,450** | 2 / 7 | [`IGAS.S5AMN.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/grandeur-ig-standard/README.md)<br>[3개 사양 배포 목록 대조](evidence/grandeur-ig-standard/README.md)<br>[`IGAS.S5AMC.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/grandeur-ig-bluelink/README.md)<br>[`IGBS.S5AMC.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/grandeur-ig19-bluelink/README.md)<br>[`IGBS.S5AMN.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/grandeur-ig19-standard/README.md) |
| 2 | 현대 싼타페 | 107,202 | 86,198 | **193,400** | 1 / 1 | [`TMAS.S5AMC.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/santafe-tm-2018/README.md) |
| 3 | 현대 쏘나타 | 65,846 | 100,003 | **165,849** | 4 / 5 | [3개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/sonata-lf-hybrid/README.md)<br>[`LFAS.S5AMC.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/sonata-lf-new-rise-bluelink/README.md)<br>[`LFAS.S5AMN.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/sonata-lf-new-rise/README.md) |
| 4 | 기아 카니발 | 76,362 | 63,706 | **140,068** | 3 / 4 | [4개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/carnival-yp-2017/README.md) |
| 5 | 현대 아반떼 | 75,831 | 62,104 | **137,935** | 4 / 4 | [`ADAS.S5ALN.KR` 경제형 배포 목록 대조 · 마이컴 미확인](evidence/avante-ad-2017/README.md)<br>[`ADAS.S5AMC.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/avante-ad-2017-bluelink/README.md)<br>[`ADAS.S5AMN.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/avante-ad-2017/README.md)<br>[`ADBS.S5AMC.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/avante-adpe-2019/README.md) |
| 6 | 기아 쏘렌토 | 67,200 | 52,325 | **119,525** | 2 / 4 | [4개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/sorento-um/README.md) |
| 7 | 기아 모닝 | 59,042 | 50,364 | **109,406** | 3 / 3 | [2개 사양 국내 마이컴 대조 · 내비 미검증](evidence/morning-ja/README.md)<br>[`JACS.S5ALC.KR` 국내 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/morning-ja/README.md) |
| 8 | 기아 K7 | 40,978 | 55,839 | **96,817** | 9 / 9 | [6개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/k7-yg/README.md)<br>[`YGBS.S5ALN.KR` 가상 내비 구독](evidence/k7-economy-2017/README.md)<br>[`YGCS.S5ALN.KR` 2019 표준형 패키지 일치 · 탑재 미확인](evidence/k7-yg/README.md)<br>[`YGCS.S5ALN.KR` 순정 파서 검산](evidence/k7-standard-2019/README.md) |
| 9 | 현대 코나 | 50,468 | 42,649 | **93,117** | 3 / 6 | [6개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/kona-os/README.md) |
| 10 | 현대 그랜드 스타렉스 | 50,180 | 40,867 | **91,047** | 3 / 8 | [2개 사양 배포 목록 대조 · 독립 마이컴 미확인](evidence/starex-tq/README.md)<br>[6개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/starex-tq/README.md) |
| 11 | 기아 K3 | 44,514 | 44,387 | **88,901** | 3 / 4 | [4개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/k3-bd/README.md) |
| 12 | 기아 K5 | 48,503 | 39,668 | **88,171** | 7 / 8 | [8개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/k5-jf/README.md) |
| 13 | 현대 투싼 | 42,623 | 36,758 | **79,381** | 1 / 1 | [`TLAS.S5AMC.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/tucson-tl/README.md) |
| 14 | 기아 스포티지 | 37,373 | 28,271 | **65,644** | 4 / 7 | [7개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/sportage-ql/README.md) |
| 15 | 기아 레이 | 27,021 | 27,831 | **54,852** | 1 / 2 | [2개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/ray-tam/README.md) |
| 16 | 기아 니로 | 22,811 | 26,246 | **49,057** | 4 / 7 | [7개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/niro-de/README.md) |
| 17 | 기아 스토닉 | 16,305 | 8,276 | **24,581** | 3 / 3 | [3개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/stonic-yb/README.md) |
| 18 | 기아 K9 | 11,843 | 10,878 | **22,721** | 1 / 3 | [3개 사양 국내 P5 파일 대조 · 마이컴 미확인](evidence/k9-rj/README.md) |
| 19 | 기아 모하비 | 7,837 | 9,238 | **17,075** | 1 / 2 | [2개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/mohave-hm/README.md) |
| 20 | 현대 베뉴 | 0 | 16,867 | **16,867** | 1 / 1 | [`QXAS.S5AMC.KR` 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/venue-qx/README.md) |
| 21 | 현대 아이오닉 | 9,426 | 6,027 | **15,453** | 3 / 4 | [3개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/ioniq-ae/README.md)<br>[`AEAH.S5ALN.KR` 국내 배포 목록 대조 · 마이컴 미확인](evidence/ioniq-ae/README.md) |
| 22 | 현대 엑센트 | 5,698 | 4,094 | **9,792** | 1 / 4 | [4개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/accent-rb/README.md) |
| 23 | 기아 스팅어 | 5,700 | 3,644 | **9,344** | 2 / 4 | [4개 사양 국내 배포 목록 대조 · 마이컴 미확인](evidence/stinger-ck/README.md) |
| 24 | 기아 쏘울 | 2,406 | 5,564 | **7,970** | 1 / 1 | [`PSAS.S5ALN.KR` 국내 배포 목록 대조 · 마이컴 미확인](evidence/soul-ps/README.md) |
| 25 | 현대 벨로스터 | 4,254 | 2,175 | **6,429** | 2 / 2 | [2개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/veloster-js/README.md) |
| 26 | 현대 넥쏘 | 727 | 4,194 | **4,921** | 1 / 2 | [2개 사양 국내 P5 파일 대조 · 마이컴 미확인](evidence/nexo-fe/README.md) |
| 27 | 현대 i30 | 3,225 | 1,427 | **4,652** | 2 / 2 | [2개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/i30-pd/README.md) |
| 28 | 현대 맥스크루즈 | 1,765 | 0 | **1,765** | 2 / 2 | [2개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/maxcruz-nc/README.md) |
| 29 | 기아 카렌스 | 1,712 | 0 | **1,712** | 1 / 1 | [`RPAS.S5ALN.KR` 국내 배포 목록 대조 · 마이컴 미확인](evidence/carens-rp/README.md) |
| 30 | 현대 i40 | 213 | 63 | **276** | 3 / 6 | [6개 사양 마이컴 대조 · CAN 후보 · 내비 미검증](evidence/i40-vf/README.md) |
