# 국내 5세대 내비 분석 순서의 근거

[전체 순위](PRIORITY.md) · [차명별 연간 판매량](sales-kr.csv) · [공식 배포 항목과 내비 모델명](gen5-kr.csv)

## 목록의 범위

2026-12-29 한국 업데이트 목록을 대조했다. [현대자동차](https://update.hyundai.com/KR/KO/updateNoticeView/software-version)와 [기아](https://update.kia.com/KR/KO/updateNoticeView/software-version)에서 **경제형·표준형·고급형 5세대**로 분류한 항목을 포함했다. 블루링크, UVO, Kia Connect 표기가 붙은 사양도 포함한다. 별도 분류인 5W세대, ccNC 및 제네시스 브랜드는 제외했다.

| 기준 | 현대 | 기아 | 합계 |
|---|---:|---:|---:|
| 차명 | 15 | 15 | 30 |
| 배포 항목 | 33 | 45 | 78 |
| 배포 항목과 소프트웨어 버전의 조합 | 54 | 54 | 108 |
| 배포 항목, 버전, 내비 모델명의 조합 | 55 | 62 | 117 |

업데이트 카탈로그와 제조사 표를 차명, 배포명과 소프트웨어로 맞췄다. 한 버전에 모델명이 여러 개면 각 행을 유지했다. 반대로 공식 배포 항목이 다르면 같은 버전과 내비 모델명이 여러 번 나올 수 있다. 예를 들어 K7 2018과 2019 일반 표준형은 모델명이 `YGCS.S5ALN.KR`로 같다. 2019 시험 결과는 2019 행에만 연결했다. 이 목록은 연구 순서를 정하는 용도이며 설치·표시·배포 조건에 쓰지 않는다.

## 판매량으로 정렬하는 기준

5세대 내비 탑재 차종이 함께 판매된 2018~2019년 국내 연간 판매량을 더해 차명별로 정렬했다. 연도는 조사 기준으로 선택했다. 신차 판매 종료 후에도 쓰는 내비가 많으므로 최근 신차 실적만으로 순서를 정하면 단종 차종이 빠진다. 같은 차명의 일반형·하이브리드·연식 변경을 포함한다. 판매량은 한 차명에 한 번만 집계한다. 내비 장착 대수, 현존 등록 대수, 세부 사양별 판매량은 이 자료에서 알 수 없다.

차명 전체 순위와 세부 모델의 보급 규모가 다를 수 있다. [현대차 연간 실적](https://www.hyundai.com/worldwide/en/company/ir/ir-resources/sales-results)과 [엔카의 세부 집계](https://www.encar.com/mg/post.do?method=view&pagetype=home&postid=123241&subid=special)를 보면 다음과 같은 차이가 있다.

| 차명 | 두 해 합계 | 대상 모델을 구분할 때 |
|---|---:|---|
| 그랜저 | 216,450 | 2019년 더 뉴 그랜저 14,674대를 빼면 201,776대다. 이 수치도 하이브리드와 다른 내비 옵션을 포함한다. |
| 싼타페 | 193,400 | TM은 185,341대다. 나머지 8,059대는 이전 모델이다. |
| 쏘나타 | 165,849 | LF 계열은 100,605대다. 2019년 DN8 판매량 65,244대도 차명 전체에 들어 있다. |
| 벨로스터 | 6,429 | N은 2,161대다. 기존 JSN 기록을 일반 JS에 적용하지 않는다. |

## 자료와 검산

- 현대는 [2018년 모델별 실적](https://www.hyundai.com/content/dam/hyundai/ww/en/images/company/investor-relations/ir-resources/sales-results-report/2018/2018-sales-by-model.xlsx)과 [2019년 모델별 실적](https://www.hyundai.com/content/dam/hyundai/ww/en/images/company/investor-relations/ir-resources/sales-results-report/2019/2019-sales-by-model.xlsx)의 국내 판매 합계 기준이다. 그랜드 스타렉스는 [동아일보 2018년 결산](https://www.donga.com/news/amp/all/20190104/93554342/1)과 [서울신문 2019년 결산](https://www.seoul.co.kr/news/economy/car/2020/01/03/20200103500153)을 대조했다.
- 기아는 [DB금융투자 도표 3](https://ssl.pstatic.net/imgstock/upload/research/industry/1578014339150.pdf#page=3)의 연간 열을 사용했다. 승용 소계에서 모닝·레이·K3·K5·K7·K9을 뺀 스팅어는 2018년 5,700대, 2019년 3,644대다.
- 스팅어, 쏘울 및 카렌스는 [해당 연도 7월 누계](https://file.mk.co.kr/imss/write/20190802112130__00.pdf#page=4)에 나머지 달을 합산해 확인했다. 2018년은 [8월](https://bizn.donga.com/health/List/3/all/20180903/91816795/1), [9~10월](https://file.mk.co.kr/imss/write/20181102112707__00.pdf#page=4), [11~12월](https://file.truefriend.com/Storage/research/research07/20190102130915037_ko.pdf#page=4)을 더했다. 2019년은 [8~9월](https://file.truefriend.com/Storage/research/research07/20191001153052687_ko.pdf#page=3), [10~11월](https://file.mk.co.kr/imss/write/20191203103724__00.pdf#page=3), [12월](https://www.samsungpop.com/common.do?cmd=down&contentType=application%2Fpdf&fileName=2020%2F2021010416193773K_01_05.pdf&saveKey=research.pdf#page=8)을 확인했다. [2018년 단종된 카렌스](https://www.autoherald.co.kr/news/articleView.html?idxno=33094)는 2019년 0대로 처리했다.
