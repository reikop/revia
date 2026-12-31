<#
  REVIA changes © 2026 reikop. See LICENSE for these changes and NOTICE.md for the original MIT code.
  REVIA 설치 — PowerShell. 사용자는 "설치.cmd"를 더블클릭한다(이 파일을 직접 열 필요 없음).
  연결 확인 · 설치 · '내 앱' 실행을 대신 한다. 엔지니어링 모드 · Factory Test는 차 화면에서 사람이 해야 하므로
  안내만 한다(docs/ADB.md). 순정 내비가 아닌 기기, API 17이 아닌 내비에는 설치하지 않는다.
  i30 PD 포팅(sung9155/i30-pd-dashboard, MIT)의 설치기를 벨로스터 N JSN에 맞게 고친 것이다.

  무서명 .exe 가 SmartScreen/백신에 막히던 문제를 없애려고 배치 + PowerShell 로 바꿨다. powershell.exe 는
  Microsoft 서명본이라 SmartScreen 평판 차단이 없고, .cmd 는 파란 차단창 없이 노란 경고 한 번만 뜬다.

  앱 파일: 설치기 ZIP에 든 REVIA-API17.apk · REVIA-My-Apps-API17.apk 만 설치한다. 옆의 bundle.txt(scripts/apk_info.py가 만듦)에
  적힌 패키지·SHA-256과 다르면 설치하지 않는다. 앱을 인터넷에서 받지 않는다(adb가 없을 때만 받음). 테스트 버전은 'test' 사전 배포의 다른 ZIP.
  테스트 인자: -AdbPath <adb 경로>  -Yes(확인 모두 예, 대기/프롬프트 생략)  -Uninstall(두 앱 삭제)
              -Diag(설치하지 않고 진단 기록 파일만 만든다)
  창 설치기(gui.ps1)용: -Gui  묻지 않고(Enter 대기 없음) 차를 스스로 기다리며, 줄 단위로 찍고 아래 상태 줄을 낸다.
                 @@STEP <제목>  @@WAIT <초> <안내>  @@ASK <질문>(표준 입력에서 y/n 한 줄을 읽음)  @@FILE <경로>  @@DONE ok|fail <내용>
  업데이트: -CheckUpdate  최신 릴리스가 이 설치기보다 새것이면 '@@UPDATE <버전>' 한 줄만 찍는다(인터넷이 없으면 아무것도 안 찍음).
            -Update  최신 릴리스의 revia-installer-windows.zip을 받아 SHA256SUMS.txt로 확인하고 %LOCALAPPDATA%\revia-installer\update\<버전>에
                     푼다. -Gui면 '@@OPEN <새 REVIA설치.cmd>'를 찍고, 콘솔이면 새 설치.cmd를 연다. 시험용: VN_RELEASES(릴리스 주소)
#>
param([string]$AdbPath, [switch]$Yes, [switch]$Uninstall, [switch]$Diag, [switch]$Gui, [switch]$CheckUpdate, [switch]$Update)

# 'Continue' (not 'Stop'): adb writes its progress to stderr, and under 'Stop' a native
# command's stderr turns into a terminating error (NativeCommandError) that aborts the
# script mid-install. Cmdlets that need try/catch get -ErrorAction Stop explicitly.
$uiCulture = if ($env:REVIA_LANG) { $env:REVIA_LANG } else { [Globalization.CultureInfo]::CurrentUICulture.Name }
function UiText([string]$ko, [string]$en) {
    if ($uiCulture -like 'ko*') { return $ko }
    return $en
}

$ErrorActionPreference = 'Continue'
# 한글이 두 번씩 찍히던 문제(2026-11-04 사진, Windows 터미널): Invoke-WebRequest의 진행률 상자가 창 위쪽을 덮었다가
# 원래 글자를 다시 써 넣을 때, 2칸 글자(한글)의 오른쪽 반 칸이 글자로 한 번 더 그려진다. 진행률 상자를 띄우지 않는다
# (받는 중 안내는 이 스크립트가 직접 찍고, PowerShell 5.1에서는 받기도 훨씬 빨라진다).
$ProgressPreference = 'SilentlyContinue'
try { [Console]::OutputEncoding = [Text.Encoding]::UTF8 } catch {}
# 긴 한글 줄이 겹쳐 찍히던 문제: UTF-8 코드 페이지의 구형 Windows 콘솔은 창 끝에서 줄을 넘길 때 한글(2칸)을 1칸으로 세어,
# 넘어간 부분을 앞 글자 위에 겹쳐 찍고 다음 줄까지 밀어 겹친다(2026-11-03 Windows 10 PC 사진, 노란 경고 두 줄).
# 그래서 이 스크립트의 Write-Host는 모두 아래를 거친다. 창 폭보다 긴 줄은 화면 칸(한글·기호 2칸)으로 세어 띄어쓰기에서
# 직접 나눈 뒤 찍으므로 콘솔이 줄을 넘길 일이 없다. -NoNewline(진행 표시)은 그대로 넘긴다.
function CellWidth([char]$ch){
  $n = [int]$ch
  if($n -eq 0xB7){ return 2 }   # 가운뎃점: 한국어 콘솔 글꼴에서 2칸
  if($n -lt 0x1100){ return 1 }
  if($n -le 0x115F -or ($n -ge 0x2010 -and $n -le 0x2BFF) -or ($n -ge 0x2E80 -and $n -le 0xA4CF) -or ($n -ge 0xAC00 -and $n -le 0xD7A3) -or
     ($n -ge 0xF900 -and $n -le 0xFAFF) -or ($n -ge 0xFE30 -and $n -le 0xFE4F) -or ($n -ge 0xFF00 -and $n -le 0xFF60) -or ($n -ge 0xFFE0 -and $n -le 0xFFE6)){ return 2 }
  return 1
}
function Fit([string]$m, [int]$max = 0){
  if($Gui){ return ,@($m) }   # 창 설치기가 줄을 직접 나눈다
  if($max -le 0){ $max = 78; try { $w = [Console]::WindowWidth; if($w -ge 40){ $max = $w - 2 } } catch {} }
  $out = New-Object System.Collections.Generic.List[string]
  $indent = ''; if($m -match '^( +)'){ $indent = $Matches[1] + '  ' }   # 이어지는 줄은 원래 들여쓰기 + 2칸
  $line = ''; $cells = 0; $space = -1
  foreach($ch in $m.ToCharArray()){
    $cw = CellWidth $ch
    if($cells + $cw -gt $max -and $line.Length -gt $indent.Length){
      if($space -gt $indent.Length){ $out.Add($line.Substring(0, $space)); $line = $indent + $line.Substring($space + 1) }
      else { $out.Add($line); $line = $indent }
      $cells = 0; foreach($c in $line.ToCharArray()){ $cells += CellWidth $c }
      $space = $line.LastIndexOf(' '); if($space -le $indent.Length){ $space = -1 }
    }
    if($ch -eq ' ' -and $line.Length -gt $indent.Length){ $space = $line.Length }
    $line += $ch; $cells += $cw
  }
  $out.Add($line)
  return ,$out.ToArray()
}
function Write-Host {
  param([Parameter(Position=0)][object]$Object = '', [ConsoleColor]$ForegroundColor, [switch]$NoNewline)
  $p = @{}; if($PSBoundParameters.ContainsKey('ForegroundColor')){ $p['ForegroundColor'] = $ForegroundColor }
  if($NoNewline){ Microsoft.PowerShell.Utility\Write-Host $Object -NoNewline @p; return }
  foreach($part in ([string]$Object -split "`r?`n")){ foreach($l in (Fit $part)){ Microsoft.PowerShell.Utility\Write-Host $l @p } }
}
$ROOT = Split-Path -Parent $MyInvocation.MyCommand.Path
$InstallerVersion = '1.4.3'   # 릴리스 버전(MAJOR.MINOR.PATCH). 화면 맨 위에 찍혀, 스크린샷만으로 옛 설치기인지 알 수 있다. 고칠 때마다 올린다.
$Product = 'jsn_kr'                              # 벨로스터 N 국내 사양 내비
$PT_URL = 'https://dl.google.com/android/repository/platform-tools-latest-windows.zip'
$USB_URL = 'https://dl.google.com/android/repository/usb_driver_r13-windows.zip'
# APK를 폴더에서 못 찾으면 공개 배포 레포에서 받는다: 안정화 = 최신 정식 릴리스, 테스트 = 'test' 사전 배포(덮어쓰며 갱신).
$Releases = 'https://github.com/reikop/revia/releases'
if($env:VN_RELEASES){ $Releases = $env:VN_RELEASES.TrimEnd('/') }   # 시험용: 가짜 릴리스 서버
$Apps = @(
  [pscustomobject]@{ apk='REVIA-API17.apk'; pkg='io.reikop.revia.dashboard'; name='REVIA' },
  [pscustomobject]@{ apk='REVIA-My-Apps-API17.apk';     pkg='io.reikop.revia.carplayhub'; name=(UiText "'내 앱'" "My Apps") }
)
$script:adbExe = $null
# 차에 깔린 두 앱의 버전 한 줄.
function Versions {
  ($Apps | ForEach-Object {
    $n = if([string](Adb '-s' $serial 'shell' 'dumpsys' 'package' $_.pkg) -match 'versionName=(\S+)'){ $Matches[1] } else { (UiText '없음' 'None') }
    "$($_.name) " + $n
  }) -join ' · '
}
$LogDir = Join-Path $env:LOCALAPPDATA 'revia-installer'
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null
$Log = Join-Path $LogDir ("install_{0}.log" -f (Get-Date -Format yyyyMMdd_HHmmss))

function Log($m){ Add-Content -LiteralPath $Log -Value $m -Encoding UTF8 }   # 기록 파일에만 (문제 제보용)
function Note($m,[string]$c='Gray'){ Write-Host $m -ForegroundColor $c; Log $m }
function Head($m){ $t = Get-Date -Format HH:mm:ss; Write-Host ''; if($Gui){ Write-Host "@@STEP $m" }; Write-Host "$m   [$t]" -ForegroundColor Cyan; Log "== $m == $t" }
function Die($m,$code){
  Write-Host ''; Write-Host $m -ForegroundColor Red; Log "ERROR: $m"
  Write-Host (UiText "기록 파일: $Log" "Log: ${Log}") -ForegroundColor Yellow
  Write-Host (UiText '문제를 알릴 때 이 기록 파일을 함께 보내 주세요.' 'Include this log when reporting a problem.') -ForegroundColor Yellow
  if($Gui){ Write-Host "@@FILE $Log"; Write-Host ('@@DONE fail ' + ([string]$m -split "`r?`n")[0]) }
  elseif(-not $Yes){ try { Start-Process explorer.exe "/select,`"$Log`"" } catch {} }
  exit $code
}
function Done(){ if($Gui){ Write-Host '@@DONE ok' }; exit 0 }
function UsbOffNote(){
  Note (UiText 'USB 디버깅 끄기: 시동을 껐다 켜면 저절로 꺼집니다. 바로 끄려면 Factory Test에서  0A 01 → 65 00 → 0A 02' 'USB debugging turns off at next ignition. To disable now, use Factory Test  0A 01 → 65 00 → 0A 02') Gray
  Note (UiText "  (또는 '내 앱' → USB 디버깅 → OFF). 끄면 노트북 연결이 끊깁니다." "  (or My Apps → USB debugging → OFF). Disabling disconnects the computer.") Gray
}
# 진단 기록에서 사람을 가릴 수 있는 것: MAC 주소, 휴대폰 번호, 메일 주소, adb 기기 번호, 경로 속 Windows 사용자 이름.
function Mask([string]$t){
  $t = $t -replace '\b(?:[0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}\b','<MAC>'
  $t = $t -replace '\b01[016789][-. ]?\d{3,4}[-. ]?\d{4}\b',(UiText '<전화번호>' '<phone>')
  $t = $t -replace '[\w.+-]+@[\w-]+(?:\.[\w-]+)+',(UiText '<메일>' '<email>')
  if($serial){ $t = $t.Replace($serial,(UiText '<기기번호>' '<device>')) }
  if($env:USERPROFILE){ $t = $t.Replace($env:USERPROFILE,'%USERPROFILE%') }
  return $t
}
# -Gui: 창 설치기가 예/아니오 창을 띄우고 답 한 줄(y/n)을 표준 입력으로 보낸다. 답이 없으면(창이 닫힘) 아니오.
function Ask($m){
  # 답 앞에 BOM이 붙어 올 수 있다: 콘솔 입력 인코딩이 UTF-8인 Windows("UTF-8 사용" 설정, GitHub Actions)에서 예전 gui.ps1의 첫 쓰기에
  # BOM이 붙고, 이쪽은 OEM 코드 페이지로 읽어 '∩╗┐y'가 된다. 답은 y/n뿐이니 앞의 ASCII 아닌 글자를 뗀다(2026-11-25 windows-latest에서 발견).
  if($Gui){ Write-Host "@@ASK $m"; $r = (([string][Console]::In.ReadLine()) -replace '^[^\x21-\x7E]+', '').Trim(); Log "$m → $r"; return ($r -match '^[Yy]') }
  if($Yes){ return $true }; $r = Read-Host "$m [Y/n]"; return ($r -eq '' -or $r -match '^[Yy]') }
function Adb([Parameter(ValueFromRemainingArguments=$true)]$a){
  $o = & $script:adbExe @a 2>&1 | Out-String
  Add-Content -LiteralPath $Log -Value ("> adb " + ($a -join ' ') + "`n" + $o) -Encoding UTF8
  return $o
}
# 오래 걸릴 수 있는 adb(전송·설치)는 제한 시간 안에서 돌리고, 기다리는 동안 경과 초를 같은 줄에 찍는다:
# 멈춘 화면의 스크린샷만 봐도 어느 단계에서 몇 초째 멈췄는지 보이게. 시간 초과면 $null.
function AdbWait([int]$sec,[string]$what,[string[]]$a){
  $out = Join-Path $LogDir 'adb_out.txt'; $err = Join-Path $LogDir 'adb_err.txt'
  $line = ($a | ForEach-Object { if($_ -match '\s'){ '"' + $_ + '"' } else { $_ } }) -join ' '
  Log (UiText "> adb $line  (최대 ${sec}초)" "> adb ${line}  (timeout ${sec}s)")
  $p = Start-Process -FilePath $script:adbExe -ArgumentList $line -NoNewWindow -PassThru -RedirectStandardOutput $out -RedirectStandardError $err
  if($Gui){ Write-Host "@@WAIT 0 $what" }
  Write-Host "  $what " -NoNewline
  $t0 = Get-Date; $shown = 0
  while(-not $p.WaitForExit(1000)){
    $s = [int]((Get-Date) - $t0).TotalSeconds
    if($s -ge $shown + 5){ $shown = $s - $s % 5; Write-Host "${shown}s " -NoNewline -ForegroundColor DarkGray }
    if($s -ge $sec){
      & taskkill.exe /T /F /PID $p.Id *> $null   # 하위 프로세스까지 끝내야 창이 바로 닫힌다
      Write-Host (UiText "멈춤(${sec}초)" "Stopped (${sec}s)") -ForegroundColor Red; Log (UiText "  → ${sec}초 넘게 응답 없음, 중단" "  → No response for ${sec}s. Stopped"); return $null
    }
  }
  $o = [string](Get-Content -Raw $out -ErrorAction SilentlyContinue) + [string](Get-Content -Raw $err -ErrorAction SilentlyContinue)
  $s = [math]::Round(((Get-Date) - $t0).TotalSeconds, 1)
  Write-Host (UiText "(${s}초)" "(${s}s)") -ForegroundColor DarkGray
  Log ((UiText "$o  (${s}초)" "${o}  (${s}s)"))
  return $o
}
# 전송·설치가 멈췄을 때: 멈춘 곳과 할 일, 내비의 설치 로그 끝부분을 화면에 띄우고 끝낸다.
function Stuck($where,$hint){
  Note (UiText "멈춘 곳: $where" "Stopped at ${where}") Red
  Note "  $hint" Yellow
  $lc = AdbWait 15 (UiText '내비 설치 로그 읽는 중' 'Reading installation log') @('-s',$serial,'logcat','-d','-t','300','-s','PackageManager:*','PackageParser:*','installd:*','DefContainerService:*','dalvikvm:E')
  if($lc){ Note (UiText '  설치 로그(마지막 줄):' '  Last installation log lines:') DarkGray; ($lc -split "`r?`n" | Where-Object { $_.Trim() } | Select-Object -Last 12) | ForEach-Object { Note "    $_" DarkGray } }
  Die (UiText "$where 단계에서 멈췄습니다. 이 화면을 찍어 보내 주시면 원인을 볼 수 있습니다." "Stopped at ${where}. Send a screenshot to help diagnose it.") 1
}

# --- 업데이트: 최신 정식 릴리스(releases/latest가 가리키는 태그 vX.Y.Z)와 비교하고, 새 설치기를 받아 확인 후 푼다 -------------
function LatestVersion(){
  try {
    try { [Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12 } catch {}
    $r = [Net.HttpWebRequest]::Create("$Releases/latest"); $r.AllowAutoRedirect = $false; $r.Timeout = 8000; $r.UserAgent = 'revia-installer'
    $resp = $r.GetResponse(); $loc = [string]$resp.Headers['Location']; $resp.Close()
    if($loc -match '/tag/v(\d+\.\d+\.\d+)$'){ return $Matches[1] }
    Log (UiText "최신 릴리스 주소를 읽지 못함: $loc" "Cannot read latest release URL: ${loc}")
  } catch { Log (UiText "최신 릴리스 확인 실패: $($_.Exception.Message)" "Release check failed: $($_.Exception.Message)") }
  return $null
}
# 숫자로 비교한다(1.11.0 > 1.9.0).
function Newer([string]$v){ $a = $null; $b = $null; return ([version]::TryParse($v, [ref]$a) -and [version]::TryParse($InstallerVersion, [ref]$b) -and $a -gt $b) }
function DoUpdate([string]$v){
  Head (UiText "새 설치기 $v 받기" "Download installer ${v}")
  try { [Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12 } catch {}
  $up = Join-Path $LogDir 'update'; New-Item -ItemType Directory -Force -Path $up | Out-Null
  $zip = Join-Path $up "revia-installer-windows-$v.zip"; $sums = Join-Path $up "SHA256SUMS-$v.txt"; $dir = Join-Path $up $v
  Note (UiText "받는 중: $Releases/download/v$v/revia-installer-windows.zip" "Downloading ${Releases}/download/v${v}/revia-installer-windows.zip") Gray
  try {
    Invoke-WebRequest -Uri "$Releases/download/v$v/revia-installer-windows.zip" -OutFile $zip -UseBasicParsing -TimeoutSec 120 -ErrorAction Stop
    Invoke-WebRequest -Uri "$Releases/download/v$v/SHA256SUMS.txt" -OutFile $sums -UseBasicParsing -TimeoutSec 30 -ErrorAction Stop
  } catch { Die (UiText "새 설치기를 받지 못했습니다: $($_.Exception.Message)" "Download failed: $($_.Exception.Message)") 2 }
  $want = (Get-Content -LiteralPath $sums | Where-Object { $_ -match '^([0-9a-f]{64})\s+revia-installer-windows\.zip$' } | Select-Object -First 1) -replace '\s.*$',''
  $got = (Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash.ToLower()
  if(-not $want -or $got -ne $want){ Remove-Item -LiteralPath $zip -ErrorAction SilentlyContinue; Die (UiText "받은 파일의 SHA-256이 릴리스 목록과 다릅니다(받은 것 $got). 설치기를 바꾸지 않았습니다." "SHA-256 mismatch (received ${got}). Installer unchanged.") 2 }
  Note (UiText "SHA-256 확인: $got" "SHA-256 verified: ${got}") DarkGray
  if(Test-Path -LiteralPath $dir){ Remove-Item -LiteralPath $dir -Recurse -Force }
  try { Expand-Archive -LiteralPath $zip -DestinationPath $dir -Force -ErrorAction Stop } catch { Die (UiText "압축 해제 실패: $($_.Exception.Message)" "Extraction failed: $($_.Exception.Message)") 2 }
  $gui = Join-Path $dir 'REVIA설치.cmd'
  if(-not (Test-Path -LiteralPath $gui)){ Die (UiText "받은 설치기에 REVIA설치.cmd가 없습니다: $dir" "Missing REVIA설치.cmd in download: ${dir}") 2 }
  Note (UiText "새 설치기: $dir" "New installer: ${dir}") Green
  Note (UiText '이제 새 설치기를 엽니다. 예전 설치기 폴더는 지워도 됩니다.' 'Opening new installer. You can delete the old installer folder.') Gray
  if($Gui){ Write-Host "@@OPEN $gui"; Done }
  try { Start-Process -FilePath (Join-Path $dir '설치.cmd') -WorkingDirectory $dir } catch { try { Start-Process explorer.exe "`"$dir`"" } catch {} }
  exit 0
}
if($CheckUpdate){ $v = LatestVersion; if($v -and (Newer $v)){ Write-Host "@@UPDATE $v" }; exit 0 }
if($Update){
  Note (UiText "Windows 설치기 $InstallerVersion — 업데이트 확인" "Windows installer ${InstallerVersion} — Update check") White
  $v = LatestVersion
  if(-not $v){ Die (UiText "최신 버전을 확인하지 못했습니다. 인터넷 연결을 확인하세요($Releases/latest)." "Cannot check latest version. Check internet (${Releases}/latest).") 2 }
  if(-not (Newer $v)){ Note (UiText "이미 최신 설치기입니다($InstallerVersion)." "Installer up to date (${InstallerVersion}).") Green; Done }
  DoUpdate $v
}

Write-Host ''
try { $Host.UI.RawUI.WindowTitle = (UiText "REVIA — Windows 설치기 $InstallerVersion" "REVIA — Windows installer ${InstallerVersion}") } catch {}   # 창 제목이 cmd 경로 대신 이 이름으로
Write-Host $(if($Uninstall){ (UiText "  REVIA 삭제   (Windows 설치기 $InstallerVersion)" "  Remove REVIA (Windows installer ${InstallerVersion})") } elseif($Diag){ (UiText "  REVIA 진단 기록   (Windows 설치기 $InstallerVersion)" "  REVIA diagnostics (Windows installer ${InstallerVersion})") } else { (UiText "  REVIA 설치   (Windows 설치기 $InstallerVersion)" "  Install REVIA (Windows installer ${InstallerVersion})") }) -ForegroundColor White
Write-Host '  ----------------------' -ForegroundColor DarkGray
Note (UiText '현대자동차 공식 앱이 아닙니다. 순정 시스템에 앱을 설치하는 작업이라 보증/AS 불이익이 있을 수 있고,' 'Independent app. Installing apps on the factory system may affect warranty or service.') Yellow
Note (UiText '책임은 본인에게 있습니다. 모든 작업은 정차 · 시동 켠 상태에서 하세요.' 'Use at your own risk. Park with the ignition on.') Yellow
Note (UiText "기록: $Log" "Log: ${Log}") DarkGray

# --- adb 찾기/받기 ------------------------------------------------------------
Head (UiText '1) adb 준비' '1) Prepare adb')
if($AdbPath){ $script:adbExe = $AdbPath }
if(-not $script:adbExe){
  foreach($c in @((Join-Path $ROOT 'platform-tools\adb.exe'), (Join-Path $ROOT 'adb.exe'))){
    if(Test-Path $c){ $script:adbExe = $c; break }
  }
}
if(-not $script:adbExe){
  $w = Get-Command adb.exe -ErrorAction SilentlyContinue
  if($w){ $script:adbExe = $w.Source }
}
if(-not $script:adbExe){
  Note (UiText 'adb(platform-tools)가 없습니다.' 'adb (platform-tools) is missing.') Gray
  if(-not (Ask (UiText 'Google 공식 주소에서 받을까요?' 'Download from Google?'))){ Die (UiText 'adb가 없어 중단합니다.' 'Stopped. Missing adb.') 2 }
  $zip = Join-Path $LogDir 'platform-tools.zip'
  Note (UiText '내려받는 중...' 'Downloading…') Gray
  try { Invoke-WebRequest -Uri $PT_URL -OutFile $zip -UseBasicParsing -ErrorAction Stop } catch { Die (UiText "다운로드 실패: $($_.Exception.Message)" "Download failed: $($_.Exception.Message)") 2 }
  try { Expand-Archive -LiteralPath $zip -DestinationPath $ROOT -Force -ErrorAction Stop } catch { Die (UiText "압축 해제 실패: $($_.Exception.Message)" "Extraction failed: $($_.Exception.Message)") 2 }
  $script:adbExe = Join-Path $ROOT 'platform-tools\adb.exe'
  if(-not (Test-Path $script:adbExe)){ Die (UiText 'adb를 준비하지 못했습니다.' 'Could not prepare adb.') 2 }
}
Note "adb: $script:adbExe" DarkGray
Log ((UiText "환경: Windows $([Environment]::OSVersion.Version) / PowerShell $($PSVersionTable.PSVersion) / " "Environment: Windows $([Environment]::OSVersion.Version) / PowerShell $($PSVersionTable.PSVersion) / ") + ((& $script:adbExe version 2>&1 | Select-Object -First 1) -join ''))

# --- 새 설치기 확인 (막지는 않는다, 인터넷이 없으면 조용히 넘어간다) -----------------
# 최신 정식 릴리스가 더 새것이면 알리고, 콘솔에서는 지금 받을지 묻는다(창 설치기는 [업데이트] 단추가 따로 있다).
$latest = LatestVersion
if($latest -and (Newer $latest)){
  Note (UiText "새 설치기 $latest 가 있습니다(지금 $InstallerVersion)." "Installer ${latest} available (current ${InstallerVersion}).") Yellow
  if(-not $Gui -and -not $Yes -and (Ask (UiText "새 설치기 $latest 를 받아 쓸까요? (아니오: 이번에는 그대로 계속)" "Download installer ${latest}? Choose No to continue with this version."))){ DoUpdate $latest }
}

# --- 동봉 APK 확인: bundle.txt에 적힌 패키지·SHA-256과 같은 파일만 설치한다 ------------
$Bundle = Join-Path $ROOT 'bundle.txt'   # 파일 패키지 versionCode versionName sha256 (탭 구분)
$bundled = $null
if(-not $Uninstall -and -not $Diag){
  Head (UiText '0) 앱 파일 확인' '0) Check app files')
  if(-not (Test-Path -LiteralPath $Bundle)){ Die (UiText '이 설치기에 든 앱 목록(bundle.txt)이 없습니다. 릴리스에서 설치기 ZIP을 다시 받아 압축을 푼 뒤 실행하세요.' 'Missing bundle.txt. Download and unpack the installer ZIP again.') 2 }
  $rows = @{}
  foreach($l in (Get-Content -LiteralPath $Bundle -Encoding UTF8)){ if($l -and -not $l.StartsWith('#')){ $f = $l -split "`t"; if($f.Count -ge 5){ $rows[$f[0]] = $f } } }
  foreach($app in $Apps){
    $r = $rows[$app.apk]
    if(-not $r -or $r[1] -ne $app.pkg){ Die (UiText "bundle.txt에 $($app.apk) 이(가) 없거나 패키지가 다릅니다. 설치기 ZIP을 다시 받으세요." "Missing $($app.apk) or package mismatch in bundle.txt. Download the ZIP again.") 2 }
    $path = Join-Path $ROOT $app.apk
    if(-not (Test-Path -LiteralPath $path)){ Die (UiText "$($app.apk) 이(가) 설치기 폴더에 없습니다. 설치기 ZIP을 다시 받아 압축을 푼 뒤 실행하세요." "Missing $($app.apk) in installer folder. Download and unpack the ZIP again.") 2 }
    $h = (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.ToLower(); Log "$($app.apk) sha256 $h"
    if($h -ne $r[4].Trim().ToLower()){ Die (UiText "$($app.apk) 이(가) 이 설치기에 든 파일과 다릅니다(SHA-256 불일치). 설치하지 않습니다.`n설치기 ZIP을 다시 받아 압축을 푼 뒤 실행하세요." "$($app.apk) SHA-256 mismatch. Installation stopped.`nDownload and unpack the installer ZIP again.") 2 }
    $app | Add-Member -NotePropertyName path -NotePropertyValue $path -Force
    $app | Add-Member -NotePropertyName ver -NotePropertyValue $r[3] -Force
  }
  $bundled = ($Apps | ForEach-Object { "$($_.name) $($_.ver)" }) -join ' · '
  Note (UiText "이 설치기에 든 버전: $bundled" "Included versions: ${bundled}") Green
}

# --- 차 화면 안내 + 연결 대기 -------------------------------------------------
Head (UiText '2) 차 화면에서 먼저 (사람이 직접)' '2) On the car screen')
Note (UiText '  (1) 설정 → SW 정보/업데이트 화면 (자세히: docs/ADB.md)' '  (1) Settings → Software info/update (see docs/ADB.md)') Gray
Note (UiText '  (2) 아래 업데이트 버튼 줄의 왼쪽 숨은 영역 5회 → 오른쪽 숨은 영역 1회 (10초 안에, 엔지니어링 모드)' '  (2) Tap the hidden left area of the update row 5 times, then right once within 10 seconds for engineering mode.') Gray
Note (UiText '  (3) 암호(2026년 0567) → Diagnosis → Factory Test 에서  0A 01 → 65 01 → 0A 02  를 한 줄씩 SEND' '  (3) Enter password (0567 in 2026) → Diagnosis → Factory Test. SEND each line  0A 01 → 65 01 → 0A 02') Gray
Note (UiText "      ('내 앱'이 이미 깔려 있으면 '내 앱' → USB 디버깅 → ON 으로 대신할 수 있습니다)" "      (Alternatively, if installed, My Apps → USB debugging → ON)") Gray
Note (UiText '  (4) USB 케이블 연결' '  (4) Connect USB cable') Gray
if(-not $Yes -and -not $Gui){ Read-Host (UiText '위 단계가 끝나고 USB를 연결했으면 Enter' 'Press Enter when ready and USB is connected') | Out-Null }

Head (UiText '3) 차 연결 확인' '3) Check car connection')
& $script:adbExe start-server *> $null

# adb에 안 보일 때 Windows 장치 목록으로 원인을 가른다. 차는 USB 디버깅을 켜면 Google VID 18D1로 잡힌다(검증 차:
# PID D00D = adb 단독; init.rc상 mass_storage,adb는 DEED, accessory,adb는 2D01 — 블루링크 없는 모델 등 기기가 다르면
# 다를 수 있다). Google USB 드라이버 INF에 이 PID들이 없어 드라이버가 자동으로 안 붙는다("알 수 없는 장치").
# VID_0000&PID_0002는 "장치 설명자 요청 실패"(코드 43) = USB 연결 자체가 안 된 것이라 드라이버로는 못 고친다.
# 오류 상태인 USB 장치 ID는 화면·기록에 남겨, 모르는 기기라도 사용자가 그대로 알려 줄 수 있게 한다.
# 기록 파일에는 USB 장치 목록 전체를 바뀔 때마다 시각과 함께 남긴다(케이블을 꽂는 순간 무엇이 나타났는지 보이게).
$script:badIds = ''; $script:usbLast = ''
function UsbProblem(){
  $usbAll = @(Get-CimInstance Win32_PnPEntity -ErrorAction SilentlyContinue | Where-Object { $_.PNPDeviceID -match '^USB\\' } | Sort-Object PNPDeviceID)
  $txt = ($usbAll | ForEach-Object { (UiText "$($_.PNPDeviceID) [$($_.Name)] $($_.Status) 코드 $($_.ConfigManagerErrorCode)" "$($_.PNPDeviceID) [$($_.Name)] $($_.Status) code $($_.ConfigManagerErrorCode)") }) -join "`n  "
  if($txt -ne $script:usbLast){ Log ((UiText "[{0:HH:mm:ss}] USB 장치 목록:`n  {1}" "[{0:HH:mm:ss}] USB devices:`n  {1}") -f (Get-Date), $txt); $script:usbLast = $txt }
  $bad = @($usbAll | Where-Object { $_.ConfigManagerErrorCode -ne 0 })
  $script:badIds = ($bad | ForEach-Object { (UiText "$($_.PNPDeviceID) [$($_.Name)] 코드 $($_.ConfigManagerErrorCode)" "$($_.PNPDeviceID) [$($_.Name)] code $($_.ConfigManagerErrorCode)") }) -join "`n  "
  if(@($bad | Where-Object { $_.PNPDeviceID -match 'VID_18D1&PID_' }).Count){ return 'driver' }
  if(@($bad | Where-Object { $_.PNPDeviceID -match 'VID_0000&PID_0002' }).Count){ return 'cable' }
  if($bad.Count){ return 'other' }
  return $null
}
function DriverHelp(){
  Note (UiText '→ 차는 연결됐지만 Windows에 드라이버가 없습니다(장치 관리자에 "알 수 없는 장치"/"DiPO"/"Telechips").' '→ Connected but Windows needs a driver. Check Device Manager for Unknown device, DiPO or Telechips.') Yellow
  Note (UiText "  오류 장치: $script:badIds" "  Device error: $script:badIds") DarkGray
  Note (UiText '  Google 드라이버 목록에 이 장치 번호가 없어 자동으로 안 잡힙니다. 한 번만 직접 지정하면 됩니다:' '  Select the driver manually once. The device ID is absent from the Google driver list.') Yellow
  Note (UiText '  장치 관리자 → 그 장치 우클릭 → 드라이버 업데이트 → 내 컴퓨터에서 드라이버 찾아보기' '  Device Manager → Right-click device → Update driver → Browse my computer') Gray
  Note (UiText '  → 컴퓨터의 사용 가능한 드라이버 목록에서 직접 선택 → (모든 장치 표시) → 디스크 있음' '  → Let me pick from available drivers → Show all devices → Have Disk') Gray
  Note (UiText '  → 아래 android_winusb.inf → Android ADB Interface → "호환되지 않을 수 있음" 경고에 예' '  → Choose android_winusb.inf below → Android ADB Interface → Accept the compatibility warning') Gray
  Note (UiText '  (하드웨어 ID 끝에 &MI_01 처럼 MI_ 가 붙어 있으면 Android Composite ADB Interface 를 고릅니다.)' '  (For IDs ending in MI_ such as &MI_01, select Android Composite ADB Interface.)') Gray
  Note (UiText '  (INF 파일에 장치 번호를 직접 추가하지 마세요 — 서명이 깨져 Windows가 설치를 거부합니다.)' '  (Editing the device ID in the INF breaks the signature and Windows will refuse installation.)') DarkGray
  $inf = Join-Path $LogDir 'usb_driver\android_winusb.inf'
  if(-not (Test-Path $inf) -and (Ask (UiText 'Google 공식 USB 드라이버를 받을까요?' 'Download the official Google USB driver?'))){
    $zip = Join-Path $LogDir 'usb_driver.zip'
    try { Invoke-WebRequest -Uri $USB_URL -OutFile $zip -UseBasicParsing -ErrorAction Stop; Expand-Archive -LiteralPath $zip -DestinationPath $LogDir -Force -ErrorAction Stop }
    catch { Note (UiText "드라이버 다운로드 실패: $($_.Exception.Message)" "Driver download failed: $($_.Exception.Message)") Yellow }
  }
  if(Test-Path $inf){ Note (UiText "  드라이버 파일: $inf" "  Driver file: ${inf}") White }
  if(Ask (UiText '장치 관리자를 열까요?' 'Open Device Manager?')){ Start-Process devmgmt.msc }
}

$serial = $null
$tries = 0
$hinted = $null
# 기다리는 동안 같은 안내를 5초마다 다시 찍지 않는다: 바뀔 때만 새 줄, 같으면 그 줄 끝의 경과 초만 고친다.
$script:waitMsg = $null; $waitT0 = Get-Date
function Wait($m,[string]$c='Gray'){
  if($Gui){ if($m -ne $script:waitMsg){ Log $m; $script:waitMsg = $m }; Write-Host ("@@WAIT {0} {1}" -f [int]((Get-Date) - $waitT0).TotalSeconds, $m); return }
  if($m -ne $script:waitMsg){ if($script:waitMsg){ Write-Host '' }; Log $m; $script:waitMsg = $m }
  Write-Host ((UiText "`r{0}  {1}초 " "`r{0}  {1}s ") -f $m, [int]((Get-Date) - $waitT0).TotalSeconds) -NoNewline -ForegroundColor $c
}
function WaitEnd(){ if($script:waitMsg){ if(-not $Gui){ Write-Host '' }; $script:waitMsg = $null } }
while(-not $serial){
  $dl = & $script:adbExe devices -l 2>&1 | Out-String
  Add-Content -LiteralPath $Log -Value $dl -Encoding UTF8
  $pd = @(); $others = @()
  foreach($line in ($dl -split "`r?`n")){
    if($line -match '^(\S+)\s+device\b'){
      $sn = $Matches[1]   # capture before the next -match overwrites $Matches
      if($line -cmatch '\s(product:jsn_kr|product:koecn|model:daudioplus|device:daudioplus_\S+)(\s|$)'){ $pd += $sn } else { $others += $sn }
    }
  }
  if($pd.Count -gt 1){ Die (UiText '한 번에 내비 한 대만 연결하세요.' 'Connect only one head unit at a time.') 1 }
  if($pd.Count -gt 0){ $serial = $pd[0]; break }
  if($Yes){ Die (UiText "지원하는 순정 내비를 찾지 못했습니다." "No supported factory navigation found.") 1 }
  $usb = UsbProblem
  if($dl -match 'unauthorized'){ Wait (UiText '→ 차 화면에 "USB 디버깅 허용" 창이 뜨면 [항상 허용] 하세요.' '→ Select Always allow when prompted for USB debugging in the car.') Yellow }
  elseif($usb -eq 'driver'){ if($hinted -ne 'driver'){ WaitEnd; DriverHelp; $hinted='driver' } else { Wait (UiText '→ 드라이버 지정을 기다리는 중... (위 안내 참고)' '→ Waiting for driver selection. See above.') } }
  elseif($usb -eq 'cable' -and $hinted -ne 'cable'){
    WaitEnd
    Note (UiText '→ USB 장치 하나가 연결에 실패했습니다("알 수 없는 USB 장치(장치 설명자 요청 실패)").' '→ USB connection failed. Unknown USB Device (Device Descriptor Request Failed).') Yellow
    Note (UiText '  가장 흔한 원인은 Factory Test 입력 실수입니다: 케이블을 빼고  0A 01 / 65 01 / 0A 02  를 띄어쓰기까지 정확히,' '  Check Factory Test. Disconnect USB and enter 0A 01 / 65 01 / 0A 02 with spaces,') Yellow
    Note (UiText '  한 줄씩 지우고 입력해 SEND 한 뒤 다시 꽂으세요(실제 사례: 코드를 고쳐 입력하자 바로 설치됨).' '  clearing each line and pressing SEND before reconnecting.') Yellow
    Note (UiText '  차라면 드라이버 문제가 아니라 연결 문제입니다. 케이블(데이터 지원, 성공 사례는 A-A)이나 PC 포트를 바꿔 보세요.' '  Check connection. Try a different data cable (A-to-A) or PC port.') Yellow
    Note (UiText '  차 쪽도 확인: 음악 USB가 재생되는 데이터 포트인지, 폰(카플레이)을 빼고 재시동 후 Factory Test를 다시 했는지.' '  Check the USB music port. Disconnect the phone, restart and retry Factory Test.') Yellow
    Note (UiText '  같은 케이블·PC로 다른 차는 된다면 이 차의 USB 포트·배선 쪽입니다(블루링크 없는 내비도 설치된 사례가 있습니다).' '  If another car works with this setup, check the USB port and wiring. Cars without Bluelink have also worked.') Yellow
    $hinted='cable'
  }
  elseif($usb -eq 'other' -and $hinted -ne 'other'){
    WaitEnd
    Note (UiText '→ 오류 상태인 USB 장치가 있습니다. 차를 꽂은 뒤 생긴 장치라면 아래 ID를 Issues에 알려 주세요(차종·블루링크 유무와 함께).' '→ USB device error. If it appeared on connection, report its ID, car model and Bluelink availability in Issues.') Yellow
    Note "  $script:badIds" DarkGray
    $hinted='other'
  }
  elseif($others.Count -gt 0){
    if($hinted -ne 'others'){
      WaitEnd
      Note (UiText "  지원하는 순정 내비로 확인되지 않은 기기입니다." "  Unrecognized factory navigation.") Gray
      foreach($line in ($dl -split "`r?`n")){ if($line -match '^\S+\s+device\b'){ Note "  $line" DarkGray } }
      $hinted='others'
    }
    Wait (UiText '→ 차가 아닌 기기만 보입니다(휴대폰 등). 그 기기는 건드리지 않습니다.' '→ Only unrelated devices found. They will be left alone.') Yellow
  }
  else { Wait (UiText '→ 차를 기다리는 중... USB 디버깅/Factory Test(0A 01/65 01/0A 02) 다시 확인.' '→ Waiting for car… Check USB debugging and Factory Test (0A 01/65 01/0A 02).') }
  $tries++
  # 5초 간격으로 1분. 사람이 할 일이 남았으면(드라이버 지정, 차 화면 허용) 3분까지 기다린다.
  $limit = if($hinted -eq 'driver' -or $dl -match 'unauthorized'){ 36 } else { 12 }
  if($Gui){ $limit = 60 }   # 창 설치기: Enter로 준비를 알리지 않으므로 차 화면 단계를 할 시간까지 5분 기다린다
  if($tries -ge $limit){
    WaitEnd
    # 못 찾음: 마지막 상태를 한눈에 요약한다(자세한 시간순 기록은 기록 파일에).
    $why = if($dl -match 'unauthorized'){ (UiText '차 화면에서 USB 디버깅 허용을 누르지 않음' 'USB debugging not approved in car') }
      elseif($usb -eq 'driver'){ (UiText '차는 보였지만 Windows 드라이버가 지정되지 않음' 'Car detected but Windows driver missing') }
      elseif($usb -eq 'cable'){ (UiText 'USB 연결 실패(장치 설명자 요청 실패) — Factory Test 입력부터 다시, 그다음 케이블·포트' 'USB descriptor failure. Retry Factory Test then check cable and port.') }
      elseif($others.Count -gt 0){ (UiText "지원하는 순정 내비를 찾지 못함" "No supported factory system found") }
      elseif($usb -eq 'other'){ (UiText '오류 상태인 USB 장치만 있음' 'Only USB errors') }
      else { (UiText 'PC에 차가 전혀 나타나지 않음 — Factory Test(0A 01/65 01/0A 02)·케이블·포트 확인' 'Car not detected. Check Factory Test (0A 01/65 01/0A 02), cable and port.') }
    Note (UiText "마지막 상태: $why" "Last status: ${why}") Yellow
    if($script:badIds){ Note (UiText "  오류 장치: $script:badIds" "  Device error: $script:badIds") DarkGray }
    Die (UiText "시간 초과($($limit*5)초). 차를 찾지 못했습니다. 위 상태를 고친 뒤 설치.cmd를 다시 실행하세요." "Timed out after $($limit*5)s. Car not found. Resolve the issue and rerun the installer.") 1
  }
  Start-Sleep -Seconds 5
}
WaitEnd
Note (UiText "차 연결됨: $serial" "Car connected: ${serial}") Green

# --- 내비 정보 · 호환성 확인 -------------------------------------------------------
# 정해 둔 항목만 읽는다: getprop 전체에는 시리얼·블루투스 주소 등 개인 정보가 있어, 공개 Issues에 올라갈 기록 파일에 넣지 않는다.
$pv = @{}
$keys = @('ro.product.name','ro.product.device','sys.usb.state','ro.build.version.sdk')
if($Diag){
  $keys += @('ro.build.product','ro.build.version.incremental','ro.build.fingerprint',
             'sys.usb.config','persist.sys.usb.config','persist.sys.dipo.state')
}
foreach($k in $keys){
  $pv[$k] = (Adb '-s' $serial 'shell' 'getprop' $k).Trim()
}
$device = $pv['ro.product.device']
$sdk = $pv['ro.build.version.sdk']
$Product = $pv['ro.product.name']
if($Product -ceq 'koecn'){
  if($device -cne 'koecn'){ Die (UiText 'LG 내비 제품과 기기명이 일치하지 않습니다.' 'LG device identity mismatch.') 1 }
  if(-not $Uninstall -and -not $Diag){
    $lgReady = $false
    if((Adb '-s' $serial 'shell' 'pm' 'list' 'libraries') -cmatch '(?m)^library:com\.lge\.ivi\r?$'){
      for($attempt=1; $attempt -le 3; $attempt++){
        if((Adb '-s' $serial 'shell' 'service' 'list') -cmatch '(?m)^[0-9]+[ \t]+com\.lge\.ivi\.server\.(carinfo: \[com\.lge\.ivi\.carinfo\.ICarInfoManager\]|Micom: \[com\.lge\.ivi\.IIVIMessageService\])\r?$'){
          $lgReady = $true
          break
        }
        if($attempt -lt 3){ Start-Sleep -Seconds 2 }
      }
    }
    if(-not $lgReady){
      Die (UiText 'LG 차량 서비스를 확인할 수 없습니다. 내비 부팅 후 다시 시도하세요.' 'LG vehicle services unavailable. Retry after boot.') 1
    }
    Note (UiText 'LG 차량 신호는 읽기 전용입니다. 속도는 km/h로 표시되며 LG 차량 신호 화면에서 끌 수 있습니다.' 'LG signals are read-only. Speed is in km/h. You can turn it off on the LG vehicle signals screen.') Gray
  }
} elseif($Product -cne 'jsn_kr'){
  $model = (Adb '-s' $serial 'shell' 'getprop' 'ro.product.model').Trim()
  if((-not $Product) -or (($model -cne 'daudioplus') -and ($device -cnotlike 'daudioplus_*')) -or
      ((Adb '-s' $serial 'shell' 'pm' 'list' 'libraries') -cnotmatch '(?m)^library:automotive\r?$')){
    Die (UiText "지원하는 순정 내비를 확인하지 못했습니다($Product)." "Supported factory navigation unconfirmed (${Product}).") 1
  }
  Note (UiText '첫 실행부터 차량 신호와 속도를 내비에 자동 저장합니다. 메뉴 → 차량 데이터 수집에서 정지·삭제할 수 있으며 전송은 직접 확인해야 합니다.' 'Vehicle signals and speed are stored locally from first launch. Stop or delete in Menu → Vehicle data. Sending requires confirmation.') Gray
}
Note (UiText "내비: $Product ($device) / API $sdk / USB $($pv['sys.usb.state'])" "Navigation: ${Product} (${device}) / API ${sdk} / USB $($pv['sys.usb.state'])") DarkGray
$cur = Versions
Note (UiText "차에 깔린 버전: $cur" "Installed in car: ${cur}") DarkGray
if($bundled){ Note (UiText "설치할 버전: $bundled" "To install: ${bundled}") DarkGray }

# --- 진단 기록 모드: 읽기만 한다 -------------------------------------------------
# 정해 둔 속성, 두 앱의 버전, 우리 앱 태그·충돌·설치 기록만. 차 기록 전체에는 블루투스로 붙은 폰 이름·번호·연락처가 섞인다.
if($Diag){
  Head (UiText '진단 기록 모으기 (차에는 아무것도 바꾸지 않습니다)' 'Collect diagnostics (read only)')
  $sb = New-Object Text.StringBuilder
  [void]$sb.AppendLine((UiText "REVIA 진단 기록 — $(Get-Date -Format 'yyyy-MM-dd HH:mm') / PC 설치기 $InstallerVersion (Windows)" "REVIA diagnostics — $(Get-Date -Format 'yyyy-MM-dd HH:mm') / Desktop installer ${InstallerVersion} (Windows)")).AppendLine().AppendLine((UiText '[내비]' '[Navigation]'))
  foreach($k in ($pv.Keys | Sort-Object)){ [void]$sb.AppendLine("${k}: $($pv[$k])") }
  [void]$sb.AppendLine((UiText "시각: $((Adb '-s' $serial 'shell' 'date').Trim())" "Time: $((Adb '-s' $serial 'shell' 'date').Trim())")).AppendLine().AppendLine((UiText '[앱]' '[Apps]'))
  foreach($app in $Apps){
    $v = @((Adb '-s' $serial 'shell' 'dumpsys' 'package' $app.pkg) -split "`r?`n" | Where-Object { $_ -match '(versionCode|versionName|firstInstallTime|lastUpdateTime|codePath)=' } | ForEach-Object { '  ' + $_.Trim() } | Select-Object -Unique)
    [void]$sb.AppendLine("$($app.name) ($($app.pkg))")
    if($v.Count){ $v | ForEach-Object { [void]$sb.AppendLine($_) } } else { [void]$sb.AppendLine((UiText '  설치돼 있지 않음' '  Not installed')) }
  }
  Note (UiText '기록 읽는 중...' 'Reading logs…') Gray
  $tags = @('VehicleDash:V','VNCarPlayHub:V','VNQuickEntry:V','NDashboard:V','ReviaLG:V','N-PAN:V','BtPatch:V','AndroidRuntime:E','PackageManager:I')
  $lc = & $script:adbExe -s $serial shell logcat -d -v time -s @tags 2>&1 | Out-String   # 설치기 기록에는 안 남긴다(아래에 그 기록을 붙임)
  [void]$sb.AppendLine().AppendLine((UiText "[기록: $($tags -join ' ')]" "[Log: $($tags -join ' ')]")).AppendLine(((($lc -split "`r?`n") | Select-Object -Last 3000) -join "`r`n"))
  [void]$sb.AppendLine().AppendLine((UiText '[이 PC 설치기 기록]' '[Desktop installer log]')).Append((Get-Content -Raw -LiteralPath $Log -Encoding UTF8))
  $desk = [Environment]::GetFolderPath('Desktop'); if(-not $desk -or -not (Test-Path $desk)){ $desk = $LogDir }
  $out = Join-Path $desk ("vn_진단기록_{0}.txt" -f (Get-Date -Format yyyyMMdd_HHmmss))
  [IO.File]::WriteAllText($out, (Mask $sb.ToString()), (New-Object Text.UTF8Encoding $true))
  Note (UiText "만든 파일: $out" "Created: ${out}") Green
  Note (UiText '문제를 알릴 때 이 파일을 보내 주세요. 증상(언제, 어떤 화면에서, 무엇이)도 함께 알려 주세요.' 'Include this file and describe what happened, when and on which screen.') White
  if($Gui){ Write-Host "@@FILE $out" } elseif(-not $Yes){ Start-Process explorer.exe "/select,`"$out`"" }
  UsbOffNote; Done
}
# 지원 제품과 API 17을 확인한다. 내비 펌웨어 버전은 설치 조건에 포함하지 않는다.
if(-not $Uninstall -and $sdk -ne '17'){
  Die (UiText "지원하지 않는 내비입니다(API $sdk). 이 설치기는 API 17 내비에만 설치합니다." "Unsupported system (API ${sdk}). Installation requires API 17.") 1
}
if(-not $Uninstall){
  Note (UiText '내비게이션 펌웨어를 최신 버전으로 업데이트하시길 권장합니다.' 'We recommend keeping your navigation firmware up to date.') Gray
}

# --- 삭제 모드 --------------------------------------------------------------
if($Uninstall){
  Head (UiText '앱 삭제' 'Remove apps')
  foreach($app in $Apps){
    $o = AdbWait 60 (UiText "$($app.name) 삭제" "Remove $($app.name)") @('-s',$serial,'uninstall',$app.pkg)
    if($null -eq $o){ Stuck (UiText "$($app.name) 삭제(내비)" "Remove $($app.name) (car)") (UiText '차 화면에 확인 창이 떠 있으면 누르고, 없으면 시동을 껐다 켠 뒤 다시 실행하세요.' 'Confirm any prompt in the car or restart the car and retry.') }
    if($o -match 'Success'){ Note (UiText "$($app.name): 삭제됨" "$($app.name) removed") Green; continue }
    # Not Success: either it was never installed or the uninstall failed. pm path tells the two apart.
    $p = AdbWait 30 (UiText "$($app.name) 확인" "Check $($app.name)") @('-s',$serial,'shell','pm','path',$app.pkg)
    if($null -ne $p -and $p -match 'package:'){ Die (UiText "$($app.name) 삭제 실패 (앱이 아직 차에 있습니다):`n$($o.Trim())" "$($app.name) removal failed (still installed):`n$($o.Trim())") 1 }
    # pm path prints nothing for an app that is not there. Anything else (an adb error, no answer) is a lost connection, not a removed app.
    if($null -eq $p -or $p.Trim() -ne ''){ Die (UiText "차와 연결이 끊긴 것 같습니다. $($app.name) 삭제를 확인하지 못했습니다.`n케이블을 확인하고 다시 실행하세요.`n$("$p".Trim())" "Disconnected. Removal of $($app.name) unconfirmed.`nCheck cable and retry.`n$("$p".Trim())") 1 }
    Note (UiText "$($app.name): 설치돼 있지 않음" "$($app.name) not installed") Gray
  }
  Note (UiText '삭제 완료. 순정 상태로 돌아갔습니다(순정 시스템은 원래 건드리지 않습니다).' 'Removed. Factory system unchanged.') Green; UsbOffNote; Done
}

# --- 설치 -------------------------------------------------------------------
Head (UiText '4) 앱 설치' '4) Install apps')
# adb install 대신 ① 전송(push) ② 설치(pm install) 두 단계로 나눠, 멈추면 USB 쪽인지 내비 쪽인지 바로 갈린다.
$pushHint = (UiText 'USB로 파일을 보내다 멈췄습니다. 케이블·노트북 포트(USB 2.0 권장)를 바꾸고 Factory Test부터 다시 한 뒤 실행하세요.' 'USB transfer stopped. Change cable or port (USB 2.0 recommended) and retry from Factory Test.')
$pmHint = (UiText '내비가 설치를 끝내지 않았습니다. 차 화면에 확인 창이 떠 있으면 누르고, 없으면 시동을 껐다 켠 뒤 다시 실행하세요.' 'Installation did not finish. Confirm any prompt in the car or restart the car and retry.')
foreach($app in $Apps){
  $apk = $app.path; $remote = "/data/local/tmp/$($app.apk)"
  # 내비는 설치한 APK를 바이트 그대로 보관한다: 받아 와서 같으면 같은 버전이니 건너뛴다.
  $pp = ((Adb '-s' $serial 'shell' 'pm' 'path' $app.pkg) -replace '\s','') -replace '^package:',''
  $have = Join-Path $LogDir "installed_$($app.apk)"; Remove-Item -LiteralPath $have -ErrorAction SilentlyContinue
  if($pp -match '^/.+\.apk$' -and $null -ne (AdbWait 60 (UiText "$($app.name) 설치된 파일 비교" "Compare installed $($app.name)") @('-s',$serial,'pull',$pp,$have)) -and
     (Test-Path $have) -and (Get-FileHash $have).Hash -eq (Get-FileHash $apk).Hash){
    Note (UiText "$($app.name): 이미 같은 버전이 설치돼 있습니다 — 건너뜀" "$($app.name) already installed. Skipping.") Green; continue
  }
  Note ("{0} ({1} KB)" -f $app.name, [math]::Round((Get-Item $apk).Length / 1KB)) White
  $o = AdbWait 60 (UiText '① 전송 (USB)' '① Transfer (USB)') @('-s',$serial,'push',$apk,$remote)
  if($null -eq $o){ Stuck (UiText "$($app.name) ① 전송" "$($app.name) ① Transfer") $pushHint }
  if($o -match 'error|failed|No such'){ Die (UiText "$($app.name) 전송 실패:`n$($o.Trim())" "$($app.name) transfer failed:`n$($o.Trim())") 1 }
  $o = AdbWait 120 (UiText '② 설치 (내비)' '② Install (car)') @('-s',$serial,'shell','pm','install','-r',$remote)
  if($null -eq $o){ Stuck (UiText "$($app.name) ② 설치" "$($app.name) ② Install") $pmHint }
  # Only a signature clash is fixed by uninstalling; any other failure (storage full, ...) must not remove the working app.
  if($o -match 'INCONSISTENT_CERTIFICATES|UPDATE_INCOMPATIBLE'){
    Note (UiText "$($app.name): 기존에 다른 서명으로 설치돼 있습니다." "$($app.name) installed with a different signature.") Yellow
    if(Ask (UiText '지우고 다시 설치할까요? (앱 설정도 지워집니다)' 'Remove and reinstall? App settings will be erased.')){
      $u = AdbWait 60 (UiText '기존 앱 삭제' 'Remove existing app') @('-s',$serial,'uninstall',$app.pkg)
      if($null -eq $u){ Stuck (UiText "$($app.name) 기존 앱 삭제" "Remove existing $($app.name)") $pmHint }
      if($u -notmatch 'Success'){ Die (UiText "$($app.name) 기존 앱 삭제 실패:`n$($u.Trim())" "Could not remove existing $($app.name):`n$($u.Trim())") 1 }
      $o = AdbWait 120 (UiText '② 설치 (내비)' '② Install (car)') @('-s',$serial,'shell','pm','install','-r',$remote)
      if($null -eq $o){ Stuck (UiText "$($app.name) ② 설치" "$($app.name) ② Install") $pmHint }
    }
  }
  AdbWait 15 (UiText '정리' 'Cleanup') @('-s',$serial,'shell','rm','-f',$remote) | Out-Null
  if($o -match 'Success'){ Note (UiText "$($app.name) 설치 완료" "$($app.name) installed") Green }
  else { Die (UiText "$($app.name) 설치 실패:`n$($o.Trim())" "$($app.name) installation failed:`n$($o.Trim())") 1 }
}
Note (UiText "지금 차에 깔린 버전: $(Versions)" "Now installed: $(Versions)") Green

# --- '내 앱' 실행 -----------------------------------------------------------
Head (UiText "5) '내 앱' 실행" "5) Launch My Apps")
Adb '-s' $serial 'shell' 'am' 'start' '-n' 'io.reikop.revia.carplayhub/.HubActivity' | Out-Null
Write-Host ''
Note (UiText "완료! 차 화면 '내 앱'에서 실행 바로가기를 켜면(docs/QUICK_ENTRY_ko.md)" "Done! Enable Quick entry in My Apps on the car screen (docs/QUICK_ENTRY.md).") Green
Note (UiText "노트북 없이 HOME 가장자리 버튼으로 다시 열 수 있습니다." "Use the HOME edge button to reopen without a computer.") Green
UsbOffNote
Done
