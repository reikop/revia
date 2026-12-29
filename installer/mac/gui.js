// REVIA 창 설치기 — macOS. scripts/build_mac_app.py가 이 파일을 osacompile(JavaScript, stay-open)로
// "REVIA 설치.app"으로 만들고, 설치.command · 두 APK · bundle.txt를 Contents/Resources/kit/에 넣는다.
// 창 하나(터미널·Enter 없음)에서 [설치] / [삭제] / [진단 기록]을 누르면 kit를 ~/Library/Application Support/revia-installer/kit에
// 복사해(앱 번들은 읽기 전용일 수 있다: Gatekeeper 격리 실행) 그곳의 설치.command를 --gui로 돌리고 출력을 줄 단위로 보여 준다.
// 설치 규칙은 모두 설치.command에 있고 이 파일은 화면만 맡는다.
// 설치.command --gui 상태 줄: @@STEP <제목>  @@WAIT <초> <안내>  @@ASK <질문>(NSAlert → y/n을 표준 입력으로)  @@FILE <경로>  @@DONE ok|fail <내용>
// 업데이트: 창이 뜨면 설치.command --check-update를 뒤에서 돌려 '@@UPDATE <버전>'이 오면 [업데이트] 단추를 보인다. 누르면 --gui --update가
// 새 설치기를 받아 확인하고 '@@OPEN <새 .app>'을 알리며, 이 앱은 그것을 열고 끝난다.
// 시험용 환경 변수: VN_GUI_SMOKE=<파일>  창을 띄운 뒤 그 파일에 창 제목·버전 줄을 쓰고 끝낸다.
//                  VN_GUI_AUTORUN=install|uninstall|diag  창이 뜨면 바로 그 단추를 누른다(대답은 VN_GUI_ANSWER=y|n, 없으면 n).
//                  VN_GUI_ADB=<adb 경로>  설치.command --adb 로 넘긴다(가짜 adb).  끝나면 VN_GUI_SMOKE 파일에 기록 칸 전체를 쓰고 끝낸다.
ObjC.import('Cocoa');

var preferred = $.NSProcessInfo.processInfo.environment.objectForKey('REVIA_LANG');
var korean = /^ko/i.test(ObjC.unwrap(preferred.isNil() ? $.NSLocale.preferredLanguages.firstObject : preferred));
function ui(ko, en) { return korean ? ko : en; }
var USB_OFF = ui("USB 디버깅 끄기: 시동을 껐다 켜면 저절로 꺼집니다. 바로 끄려면 Factory Test에서 0A 01 → 65 00 → 0A 02 (또는 '내 앱' → USB 디버깅 → OFF)", "USB debugging turns off on restart. Disable now in Factory Test 0A 01 \u2192 65 00 \u2192 0A 02 or My Apps \u2192 USB debugging \u2192 OFF");
var env = $.NSProcessInfo.processInfo.environment;
function getenv(k) { var v = env.objectForKey(k); return v.isNil() ? '' : ObjC.unwrap(v); }
var fm = $.NSFileManager.defaultManager;
var KIT_SRC = ObjC.unwrap($.NSBundle.mainBundle.resourcePath) + '/kit';
var WORK = getenv('VN_GUI_WORK') || (ObjC.unwrap($.NSHomeDirectory()) + '/Library/Application Support/revia-installer/kit');   // VN_GUI_WORK: 시험용

var win, logView, statusLabel, bannerLabel, versionLabel, buttons = {}, fileBtn, copyBtn, updateBtn, target, timer;
var checkTask = null, checkOut = '', newVersion = '', openPath = '';
var task = null, stdinPipe = null, outPath = '', outPos = 0, pending = '', done = false, mode = '', resultFile = '';
var waitMsg = null, waitBase = 0, waitAt = 0, logText = '';

function readBundle(dir) {
  var s = $.NSString.stringWithContentsOfFileEncodingError(dir + '/bundle.txt', $.NSUTF8StringEncoding, null);
  if (s.isNil()) return ui('앱 목록(bundle.txt)이 없습니다. 설치기 ZIP을 다시 받아 주세요.', "Missing bundle.txt. Download the installer ZIP again.");
  var v = {};
  ObjC.unwrap(s).split('\n').forEach(function (l) { if (l && l[0] !== '#') { var f = l.split('\t'); if (f.length >= 5) v[f[0]] = f[3]; } });
  return "REVIA " + (v['REVIA-API17.apk'] || '?') + ui(" · '내 앱' ", " \u00b7 My Apps ") + (v['REVIA-My-Apps-API17.apk'] || '?');
}

function label(text, x, y, w, h, size, bold, color) {
  var l = $.NSTextField.wrappingLabelWithString(text);
  l.frame = $.NSMakeRect(x, y, w, h);
  l.font = bold ? $.NSFont.boldSystemFontOfSize(size) : $.NSFont.systemFontOfSize(size);
  if (color) l.textColor = color;
  win.contentView.addSubview(l);
  return l;
}
function button(title, sel, x, y, w) {
  var b = $.NSButton.buttonWithTitleTargetAction(title, target, sel);
  b.frame = $.NSMakeRect(x, y, w, 36);
  b.bezelStyle = $.NSBezelStyleRounded;
  win.contentView.addSubview(b);
  return b;
}
function say(m) {
  logText += m + '\n';
  logView.textStorage.mutableString.appendString(m + '\n');
  logView.scrollRangeToVisible($.NSMakeRange(logView.string.length, 0));
}
function idle(on) {
  ['install', 'uninstall', 'diag'].forEach(function (k) { buttons[k].enabled = on; });
  if (updateBtn) updateBtn.enabled = on;
  buttons.cancel.enabled = !on;
}
function finish(ok, msg) {
  if (done) return;
  done = true; waitMsg = null; statusLabel.stringValue = '';
  bannerLabel.textColor = ok ? $.NSColor.systemGreenColor : $.NSColor.systemRedColor;
  bannerLabel.stringValue = (ok ? ui('완료했습니다. ', "Done. ") + msg : ui('중단했습니다: ', "Stopped: ") + msg + ui('\n기록 칸 내용과 기록 파일을 함께 보내 주시면 원인을 볼 수 있습니다.', "\nSend the displayed log and log file when reporting a problem.")) + '\n' + USB_OFF;
  idle(true);
  // 업데이트를 받았으면 새 설치기를 열고 이 앱은 끝낸다.
  if (ok && mode === 'update' && openPath && !getenv('VN_GUI_AUTORUN')) {
    $.NSWorkspace.sharedWorkspace.openURL($.NSURL.fileURLWithPath(openPath));
    $.NSApp.terminate(null);
  }
  var smoke = getenv('VN_GUI_SMOKE');
  if (smoke && getenv('VN_GUI_AUTORUN')) {
    $(logText + '\nBANNER ' + (ok ? 'ok' : 'fail') + ' ' + msg + '\n').writeToFileAtomicallyEncodingError(smoke, true, $.NSUTF8StringEncoding, null);
    $.NSApp.terminate(null);
  }
}
function line(l) {
  l = l.replace(/\x1b\[[0-9;]*m/g, '').replace(/\r/g, '');
  var m;
  if ((m = /^@@STEP (.*)$/.exec(l))) { statusLabel.stringValue = m[1]; waitMsg = null; return; }
  if ((m = /^@@WAIT (\d+) (.*)$/.exec(l))) { waitBase = +m[1]; waitMsg = m[2]; waitAt = Date.now(); return; }
  if ((m = /^@@ASK (.*)$/.exec(l))) {
    var yes;
    if (getenv('VN_GUI_AUTORUN')) yes = getenv('VN_GUI_ANSWER') === 'y';
    else {
      var alert = $.NSAlert.alloc.init;
      alert.messageText = m[1];
      alert.addButtonWithTitle(ui('예', "Yes")); alert.addButtonWithTitle(ui('아니오', "No"));
      yes = alert.runModal === $.NSAlertFirstButtonReturn;
    }
    say(m[1] + ' → ' + (yes ? ui('예', "Yes") : ui('아니오', "No")));
    stdinPipe.fileHandleForWriting.writeData($(yes ? 'y\n' : 'n\n').dataUsingEncoding($.NSUTF8StringEncoding));
    return;
  }
  if ((m = /^@@FILE (.*)$/.exec(l))) { resultFile = m[1]; fileBtn.hidden = false; return; }
  if ((m = /^@@OPEN (.*)$/.exec(l))) { openPath = m[1]; say(ui('새 설치기: ', "New installer: ") + openPath); return; }
  if (/^@@DONE ok/.test(l)) {
    finish(true, mode === 'diag' ? ui('진단 기록 파일을 만들었습니다([파일 보기]).', "Diagnostic log ready. Select Show file.") : mode === 'uninstall' ? ui('두 앱을 지웠습니다.', "Removed both apps.") :
      mode === 'update' ? (openPath ? ui('새 설치기를 엽니다.', "Opening new installer.") : ui('이미 최신 설치기입니다.', "Installer up to date.")) : ui("차 화면에 '내 앱'이 열립니다.", "My Apps opens in the car."));
    return;
  }
  if ((m = /^@@DONE fail ?(.*)$/.exec(l))) { finish(false, m[1]); return; }
  waitMsg = null;
  say(l);
}

// 출력 파일에서 새로 생긴 완전한 줄만 읽는다(UTF-8 글자가 중간에 잘리지 않게 마지막 줄바꿈까지만).
function drain() {
  if (!outPath) return;
  var h = $.NSFileHandle.fileHandleForReadingAtPath(outPath);
  if (h.isNil()) return;
  h.seekToFileOffset(outPos);
  var data = h.readDataToEndOfFile;
  h.closeFile;
  if (Number(data.length) === 0) return;
  var nl = data.rangeOfDataOptionsRange($('\n').dataUsingEncoding($.NSUTF8StringEncoding), $.NSDataSearchBackwards, $.NSMakeRange(0, data.length));
  var end = Number(nl.location) + 1, len = Number(data.length);   // the bridge may hand NSRange fields over as strings
  if (!(end > 0 && end <= len)) return;   // NSNotFound: no full line yet
  var chunk = data.subdataWithRange($.NSMakeRange(0, end));
  outPos += end;
  var s = $.NSString.alloc.initWithDataEncoding(chunk, $.NSUTF8StringEncoding);
  if (s.isNil()) return;
  ObjC.unwrap(s).split('\n').slice(0, -1).forEach(line);
}

function copyKit() {
  fm.createDirectoryAtPathWithIntermediateDirectoriesAttributesError(WORK, true, $(), null);
  var names = ObjC.deepUnwrap(fm.contentsOfDirectoryAtPathError(KIT_SRC, null)) || [];
  names.forEach(function (n) {
    var dst = WORK + '/' + n;
    fm.removeItemAtPathError(dst, null);
    fm.copyItemAtPathToPathError(KIT_SRC + '/' + n, dst, null);
  });
  return names.length > 0;
}

function start(m) {
  if (task && task.running) return;
  mode = m; done = false; resultFile = ''; openPath = ''; fileBtn.hidden = true; bannerLabel.stringValue = ''; logText = '';
  logView.string = ''; idle(false); copyBtn.title = ui('복사', "Copy");
  if (!copyKit()) { say(ui('앱 안의 설치 파일(kit)을 찾지 못했습니다: ', "Cannot find installer files (kit): ") + KIT_SRC); finish(false, ui('설치 파일 없음', "Missing installer files")); return; }
  outPath = WORK + '/../gui_out.txt'; outPos = 0;
  fm.createFileAtPathContentsAttributes(outPath, $.NSData.data, $());
  var args = [WORK + '/설치.command', '--gui'];
  if (m === 'uninstall') args.push('--uninstall');
  if (m === 'diag') args.push('--diag');
  if (m === 'update') args.push('--update');
  if (getenv('VN_GUI_ADB')) args.push('--adb', getenv('VN_GUI_ADB'));
  var e = env.mutableCopy;
  e.setObjectForKey(korean ? 'ko' : 'en', 'REVIA_LANG');
  e.setObjectForKey('/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin:' + getenv('PATH'), 'PATH');   // Finder로 연 앱은 PATH가 짧다
  task = $.NSTask.alloc.init;
  task.launchPath = '/bin/bash';
  task.arguments = $(args);
  task.environment = e;
  task.currentDirectoryPath = WORK;
  var out = $.NSFileHandle.fileHandleForWritingAtPath(outPath);
  task.standardOutput = out; task.standardError = out;
  stdinPipe = $.NSPipe.pipe; task.standardInput = stdinPipe;
  task.launch;
}

function cancel() {
  if (task && task.running) {
    var k = $.NSTask.alloc.init; k.launchPath = '/usr/bin/pkill'; k.arguments = $(['-TERM', '-P', String(task.processIdentifier)]); k.launch; k.waitUntilExit;
    task.terminate;
  }
  say(ui('취소했습니다. 설치 중이었다면 차에서는 그 단계가 끝날 수 있습니다. 다시 실행하면 이어서 맞춥니다.', "Canceled. The current step may finish in the car. Run again to resume."));
  finish(false, ui('취소', "Cancel"));
}

// 창이 뜰 때 한 번: 설치.command --check-update를 뒤에서 돌린다(인터넷이 없으면 아무 일도 없다).
function startCheck() {
  try {
    fm.createDirectoryAtPathWithIntermediateDirectoriesAttributesError(WORK + '/..', true, $(), null);
    checkOut = WORK + '/../check_out.txt';
    fm.createFileAtPathContentsAttributes(checkOut, $.NSData.data, $());
    checkTask = $.NSTask.alloc.init;
    checkTask.launchPath = '/bin/bash';
    checkTask.arguments = $([KIT_SRC + '/설치.command', '--check-update']);
    var out = $.NSFileHandle.fileHandleForWritingAtPath(checkOut);
    checkTask.standardOutput = out; checkTask.standardError = $.NSFileHandle.fileHandleWithNullDevice;
    checkTask.launch;
  } catch (e) { checkTask = null; }
}
function checkDone() {
  if (!checkTask || checkTask.running) return;
  checkTask = null;
  var s = $.NSString.stringWithContentsOfFileEncodingError(checkOut, $.NSUTF8StringEncoding, null);
  var m = s.isNil() ? null : /@@UPDATE (\S+)/.exec(ObjC.unwrap(s));
  if (!m) return;
  newVersion = m[1];
  updateBtn.title = ui('업데이트 ', "Update ") + newVersion; updateBtn.hidden = false;
  say(ui('새 설치기 ', "Installer ") + newVersion + ui('이(가) 있습니다. [업데이트 ', "available. Select [Update ") + newVersion + ui(']를 누르면 받아서 확인한 뒤 새 설치기를 엽니다.', "] to download, verify and open it."));
}

function tick() {
  checkDone();
  drain();
  if (task && !task.running) {
    drain();
    if (!done) finish(false, ui('설치기가 끝났습니다(종료 코드 ', "Installer exited (code ") + task.terminationStatus + ').');
    task = null;
  }
  if (waitMsg) statusLabel.stringValue = '⏳ ' + waitMsg + '  ' + (waitBase + Math.floor((Date.now() - waitAt) / 1000)) + ui('초', "s");
}

ObjC.registerSubclass({
  name: 'VNInstallerTarget',
  superclass: 'NSObject',
  protocols: ['NSWindowDelegate'],
  methods: {
    'doInstall:': { types: ['void', ['id']], implementation: function () { start('install'); } },
    'doDiag:': { types: ['void', ['id']], implementation: function () { start('diag'); } },
    'doUninstall:': { types: ['void', ['id']], implementation: function () {
      var a = $.NSAlert.alloc.init;
      a.messageText = ui('두 앱을 지울까요?', "Remove both apps?");
      a.informativeText = ui("차에서 REVIA와 '내 앱', 그 설정을 지웁니다.\n\n'내 앱'에서 ☆ 버튼을 계기판으로 써 왔다면 지우기 전에 '내 앱'에서 ☆를 끄세요. ", "Removes REVIA, My Apps and their settings.\n\nIf \u2606 opens the dashboard, disable it in My Apps before removing. ") +
        ui('이미 지웠다면 ☆를 길게 눌러 나오는 순정 설정에서 원래 기능을 고르면 됩니다.', "After removal, hold \u2606 to restore the original action in factory settings.");
      a.addButtonWithTitle(ui('삭제', "Remove")); a.addButtonWithTitle(ui('취소', "Cancel"));
      if (getenv('VN_GUI_AUTORUN') || a.runModal === $.NSAlertFirstButtonReturn) start('uninstall');
    } },
    'doCancel:': { types: ['void', ['id']], implementation: function () { cancel(); } },
    'doUpdate:': { types: ['void', ['id']], implementation: function () {
      var a = $.NSAlert.alloc.init;
      a.messageText = ui('새 설치기 ', "Installer ") + newVersion + ui('을(를) 받을까요?', " \u2014 download?");
      a.informativeText = ui('릴리스 목록(SHA256SUMS.txt)으로 파일을 확인한 뒤 새 설치기를 열고 이 창은 닫습니다. 차에는 아무것도 하지 않습니다.', "Verifies against SHA256SUMS.txt, opens the new installer and closes this window. No changes to the car.");
      a.addButtonWithTitle(ui('받기', "Download")); a.addButtonWithTitle(ui('취소', "Cancel"));
      if (a.runModal === $.NSAlertFirstButtonReturn) start('update');
    } },
    'doCopy:': { types: ['void', ['id']], implementation: function () {
      var pb = $.NSPasteboard.generalPasteboard; pb.clearContents; pb.setStringForType('0A 01\n65 01\n0A 02', $.NSPasteboardTypeString);
      copyBtn.title = ui('복사됨', "Copied");
    } },
    'doFile:': { types: ['void', ['id']], implementation: function () {
      if (resultFile) $.NSWorkspace.sharedWorkspace.activateFileViewerSelectingURLs($([$.NSURL.fileURLWithPath(resultFile)]));
    } },
    'tick:': { types: ['void', ['id']], implementation: function () { tick(); } },
    'autorun:': { types: ['void', ['id']], implementation: function () {
      var a = getenv('VN_GUI_AUTORUN'), s = getenv('VN_GUI_SMOKE');
      if (a) { if (a === 'uninstall') start('uninstall'); else start(a); return; }   // update: VN_GUI_AUTORUN=update
      if (s) {
        $(ObjC.unwrap(win.title) + '\n' + ObjC.unwrap(versionLabel.stringValue) + '\n').writeToFileAtomicallyEncodingError(s, true, $.NSUTF8StringEncoding, null);
        $.NSApp.terminate(null);
      }
    } },
    'windowWillClose:': { types: ['void', ['id']], implementation: function () { if (task && task.running) cancel(); $.NSApp.terminate(null); } }
  }
});

function build() {
  target = $.VNInstallerTarget.alloc.init;
  win = $.NSWindow.alloc.initWithContentRectStyleMaskBackingDefer($.NSMakeRect(0, 0, 720, 780),
    $.NSWindowStyleMaskTitled | $.NSWindowStyleMaskClosable | $.NSWindowStyleMaskMiniaturizable, $.NSBackingStoreBuffered, false);
  win.title = ui('REVIA 설치', "REVIA Installer");
  win.releasedWhenClosed = false;
  win.delegate = target;
  var W = 720, x = 20, w = W - 40;
  label(ui('REVIA 설치', "REVIA Installer"), x, 735, w, 28, 20, true);
  versionLabel = label(ui('이 설치기에 든 버전: ', "Included versions: ") + readBundle(KIT_SRC), x, 710, w, 20, 13, true, $.NSColor.systemBlueColor);
  label(ui('현대자동차 공식 앱이 아닙니다. 보증/AS 불이익이 있을 수 있고 책임은 본인에게 있습니다. 정차 · 시동 켠 상태에서 하세요.', "Independent app. May affect warranty or service. Use at your own risk. Park with the ignition on."),
    x, 670, w, 36, 12, false, $.NSColor.systemOrangeColor);
  label(ui('차 화면에서 먼저 (1·2단계, 직접)', "On the car screen (steps 1\u20132)"), x, 642, w, 20, 14, true);
  label(ui('1. 설정 → SW 정보/업데이트 → 아래 업데이트 버튼 줄의 왼쪽 숨은 영역 5번 → 오른쪽 1번 (10초 안에)\n', "1. Settings \u2192 Software info/update \u2192 Update row. Tap the hidden left area 5 times and right once within 10 s.\n") +
    ui('    암호: 2026년 0567 (2027년 1278)\n', "    Password 0567 for 2026 (1278 for 2027)\n") +
    ui('2. Diagnosis → Factory Test 에서 오른쪽 세 줄을 한 줄씩 입력하고 매번 SEND\n', "2. Diagnosis \u2192 Factory Test. Enter the three lines on the right and SEND each one.\n") +
    ui('3. USB 케이블로 차와 이 맥을 연결한 뒤 아래 [설치]\n', "3. Connect the car to this Mac by USB and select Install.\n") +
    ui("    ('내 앱'이 이미 있으면 '내 앱' → USB 디버깅 → ON 으로 대신할 수 있습니다)", "    (Or, if installed, My Apps \u2192 USB debugging \u2192 ON)"), x, 545, 520, 95, 12, false);
  var codes = $.NSTextField.labelWithString('0A 01\n65 01\n0A 02');
  codes.frame = $.NSMakeRect(560, 570, 120, 70);
  codes.font = $.NSFont.monospacedSystemFontOfSizeWeight(17, 0.4);
  codes.selectable = true;
  win.contentView.addSubview(codes);
  copyBtn = button(ui('복사', "Copy"), 'doCopy:', 560, 535, 100);
  buttons.install = button(ui('설치', "Install"), 'doInstall:', x, 480, 120);
  buttons.install.keyEquivalent = '\r';
  buttons.uninstall = button(ui('삭제', "Remove"), 'doUninstall:', x + 130, 480, 120);
  buttons.diag = button(ui('진단 기록', "Diagnostics"), 'doDiag:', x + 260, 480, 120);
  buttons.cancel = button(ui('취소', "Cancel"), 'doCancel:', x + 390, 480, 120);
  fileBtn = button(ui('파일 보기', "Show file"), 'doFile:', x + 520, 480, 120);
  fileBtn.hidden = true;
  updateBtn = button(ui('업데이트', "Update"), 'doUpdate:', x + w - 170, 732, 170);
  updateBtn.hidden = true;
  statusLabel = label('', x, 452, w, 22, 13, true, $.NSColor.systemOrangeColor);
  bannerLabel = label('', x, 395, w, 55, 12, true);
  var sv = $.NSTextView.scrollableTextView;
  sv.frame = $.NSMakeRect(x, 20, w, 370);
  logView = sv.documentView;
  logView.editable = false;
  logView.font = $.NSFont.monospacedSystemFontOfSizeWeight(11, 0);
  win.contentView.addSubview(sv);
  say(ui('[설치]는 지원하는 순정 API 17 내비에 두 앱을 설치합니다.', "Install adds two apps to supported factory API 17 units."));
  say(ui('[진단 기록]은 차를 읽기만 해서 문제를 알릴 때 보낼 파일을 바탕화면에 만듭니다.', "Diagnostics reads the car and saves a report on your desktop."));
  idle(true);
  win.center;
  win.makeKeyAndOrderFront(null);
  $.NSApp.activateIgnoringOtherApps(true);
  timer = $.NSTimer.scheduledTimerWithTimeIntervalTargetSelectorUserInfoRepeats(0.2, target, 'tick:', null, true);
  if (!getenv('VN_GUI_AUTORUN')) startCheck();
  if (getenv('VN_GUI_SMOKE') || getenv('VN_GUI_AUTORUN'))
    $.NSTimer.scheduledTimerWithTimeIntervalTargetSelectorUserInfoRepeats(1.0, target, 'autorun:', null, false);
}

function run() { build(); }
function reopen() { if (win) win.makeKeyAndOrderFront(null); }
