# 기아 카니발 YP · 국내 순정 5세대

[국내 조사 순서](../../PRIORITY.md) · [기아 국내 모델 목록](https://update.kia.com/KR/KO/updateNoticeView/software-version) · [해외 YP PE 마이컴 대조](../carnival-yp-pe-na/README.md)

2026-12-29에 2017 경제형부터 국내 내비 4개 모델에 해당하는 배포 목록 3개를 대조했다. **국내형 마이컴 내부 주소는 미확인이다.** 국내 목록에 독립 마이컴 파일이 없었다. 미국·캐나다·중동용 파일은 별도 사양으로 기록했다.

| 국내 내비 | 내비 모델명 | 배포 버전 | 목록 행 수¹ | `upgrade.lgk` 파일 번호 | 크기(B) | 목록 CRC32 |
|---|---|---|---:|---:|---:|---|
| 올 뉴 카니발 2017 경제형 | `YPAS.S5ALN.KR` | `YP.KOR.SOP.049.241120` | 391 | 346349 | 968,241,803 | `0x5C3052A2` |
| 카니발 2018 경제형 | `YPBS.S5ALN.KR` | `YP_18MY.KOR.SOP.049.241120` | 391 | 346349 | 968,241,803 | `0x5C3052A2` |
| 더 뉴 카니발 표준형 UVO | `YPCS.S5ALC.KR`, `YPDS.S5ALC.KR` | `YP_PE.KOR.SOP.061.250114.STD_H` | 355 | 345588 | 1,811,654,349 | `0x9BB4FDDE` |

¹ 머리글 제외. 파일 번호·크기·CRC32는 배포 목록의 값이다. 두 경제형 목록에서 각 행의 배포 폴더 접두어만 제거하고 상대 경로·이름·번호·CRC32·크기·마지막 열을 순서대로 대조하니 **391행 모두 일치**했다. 펌웨어 본문이나 개별 마이컴 구간의 바이트 일치 여부, 기기별 구간 선택은 검증하지 않았다. UVO 두 모델에는 한 배포 항목이 연결된다.

## 대조한 파일

| 기아 KR 배포 목록 | 크기(B) | SHA-256 |
|---|---:|---|
| `All_New_Carnival_2017_Navigation.ver` | 46,024 | `14d28b79c23ba1bc82737dbc216400c54a96dc122d52f7c9b10eb1630b31b5b1` |
| `Carnival_2018_Navigation.ver` | 42,893 | `6058235a7e1b3d824944b266903a62509d9a1806150a6a1a9b80c8b2285e309a` |
| `The_New_Carnival_UVO.ver` | 32,495 | `fe9332634eef67384f75ae268345813cdc7f2111dabfec9b137fadc84f8ce610` |

파일명·경로에서 `MICO`, `micom`, `MCU`와 별도 시스템 이미지 항목을 확인했다. 내비 소프트웨어는 `upgrade.lgk`로 묶여 있다. 국내 MICO 원본, Android 제품명·API, 순정 서비스 응답, 실제 차종별 CAN ID와 내비 메시지의 연결은 확인하지 못했다. K7의 LG 메시지 위치나 [북미 세도나](../carnival-yp-pe-na/README.md)와 [중동 카니발](../carnival-yp-pe-mes/README.md)의 필드로 국내 값을 채우지 않았다.

## 시동 시점과 실차 대조 기준

[YP 버튼시동 정비 자료](https://www.kisedona.com/description_and_operation-1558.html)의 상태표에서는 엔진이 멈춘 IGN과 실제 엔진 가동 때 ACC·IGN1·IGN2 조합이 같다. [계기판 자료](https://www.kisedona.com/instrument_cluster_repair_procedures-1604.html)는 회전수의 출처를 엔진 제어기, 속도의 출처를 ABS/ESC로 구분한다. [AVN 단자표](https://www.kisedona.com/avn_audio_video_navigation_head_unit_components_and_components_location-1516.html)도 ACC·IGN1·속도를 별도 입력으로 표시한다. 이 정비 자료는 세부 연식과 국내 5세대 내비 모델의 대응이 불명확하다.

국내형을 이어서 확인할 때는 해당 사양의 평문 마이컴 파일이나 내비 수신 기록으로 신호 출처를 먼저 확인한다. 전원만 켠 상태, 시동 직후 정차, 주행 시작, 자동 정지와 재시동을 구분해 계기판과 비교한다. 특히 ACC 변화, RPM 수신, 첫 속도 수신은 각각 별도 시점으로 기록한다. 실차 송신·앱 연동·지원 목록 변경은 하지 않았다.

## 기록과 정리

카니발 전용 임시 작업 폴더 39,052 KiB(약 38.1 MiB)를 정리했다. 해외 마이컴 3개 사본, 배포 목록 사본, 분석 중간물·시험 입력·로그·브라우저 시험 프로필을 삭제했다. 비교 CSV, 파일 해시, 분석 문서와 회귀 검사는 저장소에 남겼다. 기존 보관 원본과 다른 차량 자료는 건드리지 않았다.
