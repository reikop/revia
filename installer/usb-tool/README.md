> **REVIA 개발 자료** · 배포 전입니다. 아래 경로와 절차는 개발용입니다. 원본 프로젝트의 설치기, OTA, 서버에 적용하지 마세요.

# REVIA USB 도구

[USB 업데이트](../../docs/USB_UPDATE.md)용 USB 메모리와 **국내 LG 내비 61개 모델용 최소 펌웨어 SD카드**를 준비하는 Windows·맥 프로그램입니다.

## 다운로드 용량

생성기 ZIP에는 내비 이미지가 없습니다. **모델을 선택하면 파일 크기가 표시되고, 최종 확인 후 선택한 이미지 한 개만 받습니다.** 모델 검색, 선택 변경, 취소 중에는 이미지를 받지 않습니다. 같은 폴더에 해당 파일이 있으면 검증 후 재사용합니다.

기존 시험 이미지 16개를 합하면 약 20.46 GB이고, 사용자 한 명이 선택하는 파일은 약 0.94~1.81 GB입니다. 이 수치는 1.3.0 기반 시험 자료 기준입니다. 1.4.0 앱 배포에는 생성기와 시험 이미지가 포함되지 않습니다.

## 기능
- 꽂힌 USB 메모리 목록 (내장 디스크는 나오지 않음)
- USB에 든 업데이트 파일의 버전 확인, 최신 릴리스와 비교
- 검사: FAT32·MBR·남은 공간·쓰기, 디스크 오류 검사
- FAT32 포맷: `포맷`을 입력해야 진행됩니다. 256 GB보다 큰 디스크는 포맷하지 않습니다. Windows에서 32 GB보다 큰 USB는 32 GB만 씁니다.
- 최신 버전 넣기: 서명·해시를 확인한 뒤에만 USB에 씁니다. USB의 다른 파일은 그대로 둡니다.
- **LG 최초 설치 SD 만들기**에서는 모델별 이미지의 크기와 SHA-256, 릴리스의 SHA-256을 대조합니다. 앱 전용 릴리스가 나온 뒤에도 이전 정식 릴리스에서 해당 파일을 찾습니다.
- 꺼내기, 자동 업데이트(시작할 때 새 버전 확인)

## 국내 LG 최초 설치 SD

1. 원래 지도 카드는 따로 보관하고 별도 FAT32 SD카드를 USB 카드 리더에 넣습니다.
2. 도구에서 카드를 선택하고 **최초 설치 SD 만들기**를 누릅니다.
3. 차종명 또는 내비 모델명으로 검색합니다. 순정 **설정 → 일반 → SW 정보/업데이트**의 전체 모델명과 같은 행을 선택하고 확인합니다.
4. **선택한 이미지로 만들기**를 누릅니다. 도구는 카드 루트의 `upgrade.lgk`만 교체합니다. 검증이 끝나면 **꺼내기**를 누릅니다.

이미 받아 둔 파일은 배포 파일명을 유지한 채 Windows의 `REVIA-USB.exe` 또는 macOS의 `REVIA USB.app`과 같은 폴더에 두세요. 해당 모델의 파일이 있을 때는 크기와 SHA-256을 확인해 사용합니다. 잘못된 파일이면 쓰기를 중단합니다.

지도 파일이 감지되면 SD 이미지 쓰기를 중단합니다. 별도 포맷 기능은 파일을 모두 지우므로 원본 카드는 연결하지 마세요. [모델 대조표와 화면 예시](../../docs/LG_FIRMWARE.md)

## 실행
[릴리스](https://github.com/reikop/revia)에서 받습니다.
- **Windows**: `revia-usb-tool-windows.zip` → `REVIA-USB.exe`. 관리자 권한을 묻습니다. SmartScreen 경고가 뜨면 **추가 정보 → 실행**을 누르세요.
- **맥**: `revia-usb-tool-mac.zip` → `REVIA USB.app`. 처음에는 **우클릭 → 열기**로 엽니다.

포맷이나 쓰기 중에는 창이 닫히지 않습니다.

## 명령줄
```
revia-usb-tool list                      USB 목록
revia-usb-tool check ID                  검사
revia-usb-tool write ID [--zip FILE]     최신 버전 넣기
revia-usb-tool firmware list                              지원 모델·이미지 목록
revia-usb-tool firmware ID --kind MODEL_OR_CODE --yes [--image FILE]
                                                          국내 LG 최소 업데이트 SD카드 만들기
revia-usb-tool format ID --size N --yes  FAT32 포맷 (N: list의 size=)
revia-usb-tool eject ID                  꺼내기
```

## 개발
Go 1.24 이상. `go test ./...`, 실제 포맷 시험은 `test/mac.sh`(디스크 이미지)·`test/windows.ps1`(VHD), 릴리스 빌드는 `scripts/build_usb_tool.sh`.
