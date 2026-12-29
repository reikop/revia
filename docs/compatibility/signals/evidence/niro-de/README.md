# 기아 니로 DE · 국내 5세대

[기아 공식 목록](https://update.kia.com/KR/KO/updateNoticeView/software-version) · [배포 목록과 해시](catalogs.csv) · [국내 분석 순서](../../PRIORITY.md) · [차종 비교표](../../index.html)

2026-12-29 · **전기차 UVO와 2019 하이브리드·플러그인 하이브리드 UVO는 배포 폴더가 다르지만 목록 본문은 355행 모두 같다.** 2018년형을 포함하는 경제형은 391행, 2019 일반 표준형은 별도 355행이다. 구동 방식별 신호와 기기의 파일 선택은 미확인이다.

내비 모델 7개에 대응하는 배포 항목·버전 조합 6개를 조회했다. 머리글을 포함한 전체 목록은 SHA-256 기준 4종이다.

| 공식 사양 | 내비 모델 | 요청 소프트웨어 | 목록 행 수 | upgrade.lgk 번호 |
|---|---|---|---:|---:|
| 니로 Electric [표준형 5세대 UVO] | `DEAE.S5ALC.KR` | `DE_EV.KOR.SOP.061.250114.STD_H` | 355 | 345588 |
| 니로 / 2018 포함 [경제형 5세대] | `DEAH.S5ALN.KR` | `DE_HEV.KOR.SOP.049.241120` | 391 | 346349 |
| 니로 2019 / Plug-in Hybrid 포함 [표준형 5세대 UVO] | `DEAP.S5ALC.KR` | `DE_PHEV.KOR.SOP.061.250114.STD_H` | 355 | 345588 |
| 니로 Electric [표준형 5세대 UVO] | `DEBE.S5ALC.KR` | `DE_EV.KOR.SOP.061.250114.STD_H` | 355 | 345588 |
| 니로 / 2018 포함 [경제형 5세대] | `DEBH.S5ALN.KR` | `DE_HEV_17MY.KOR.SOP.049.241120` | 391 | 346349 |
| 니로 2019 / Plug-in Hybrid 포함 [표준형 5세대 UVO] | `DECH.S5ALC.KR` | `DE_HEV_19MY.KOR.SOP.061.250114.STD_H` | 355 | 345588 |
| 니로 2019 [표준형 5세대] | `DECH.S5ALN.KR` | `DE_HEV_19MY.KOR.SOP.061.250114.STD_M` | 355 | 345945 |

## 파일별 대조

| 파일 번호 | 파일 크기(B) | 목록 CRC32 | 요청 모델 수 | 다른 차종과의 대조 |
|---:|---:|---|---:|---|
| 345588 | 1,811,654,349 | `9BB4FDDE` | 4 | [모닝](../morning-ja/README.md) · [K3](../k3-bd/README.md) · [K5](../k5-jf/README.md) · [스포티지](../sportage-ql/README.md) 355행 일치 |
| 346349 | 968,241,803 | `5C3052A2` | 2 | [모닝](../morning-ja/README.md) · [K3](../k3-bd/README.md) · [K5](../k5-jf/README.md) · [스포티지](../sportage-ql/README.md) 391행 일치 |
| 345945 | 1,220,430,577 | `3B8F60AD` | 1 | [모닝](../morning-ja/README.md) · [K3](../k3-bd/README.md) · [스포티지](../sportage-ql/README.md) 355행 일치 |

행 일치는 머리글과 각 경로의 첫 폴더명만 제외하고 원래 순서로 행마다 LF를 붙인 목록의 SHA-256 기준이다. 같은 목록 안에서도 차량이 선택하는 마이컴 블록이 다를 수 있다.

경제형 `DE_HEV_17MY` 요청은 `DE_HEV`, UVO `DE_HEV_19MY` 요청은 `DE_PHEV`가 머리글에 적혀 있었다. 각 요청과 응답의 버전은 CSV의 `version`과 `manifest_version`에 구분했다.

독립 마이컴 파일은 목록에 없었다. 이번 대조에서는 `upgrade.lgk` 본문을 받지 않아 파일 자체의 동일성과 마이컴 블록은 미확인이다.

**REVIA 미연동.** 이 차량의 CAN ID, 메시지 주소·단위, 순정 서비스의 응답과 실차 수신은 검증하지 않았다.

검산 후 차량별 임시 작업 폴더에서 목록 사본과 분석용 파일 등 13개(3,391,745 B)를 삭제했다. 보관 원본과 공유 도구는 유지했다.
