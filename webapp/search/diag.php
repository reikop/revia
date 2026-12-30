<?php
declare(strict_types=1);
// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
// Vehicle data (AnalysisLog.java) and Bluetooth diagnostics (DiagReport.java). With the phone's internet the navi posts the whole deflated report
// itself (X-N-Diag: v1 <id>, no Origin). Without it the navi shows QR pages whose fragment holds
// "<id>.<page>.<pages>.<base64url deflate>": GET is the page the phone's camera opens; it keeps the
// pages in this browser and posts them once all were scanned, from this origin only. The fragment
// never reaches the server. Reports are kept gzip'd 60 days, at most 500, with no client address.
ini_set('display_errors', '0');
header('X-Content-Type-Options: nosniff');
header('Referrer-Policy: no-referrer');
header('Cache-Control: private, no-store, max-age=0');

const ORIGIN = 'https://reikop.io';
const MAX_BODY = 16384;      // four pages of version 30-L
const MAX_NAVI = 2097152;    // the navi's own upload (DiagReport.DIRECT)
const MAX_TEXT = 33554432;   // inflated
const KEEP_DAYS = 60;
const MAX_FILES = 500;

function reply(int $status, array $payload): never {
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($payload);
    exit;
}

function budget(string $dir): bool {
    $handle = @fopen($dir . '/diag-counts.json', 'c+');
    if (!$handle || !flock($handle, LOCK_EX)) return false;
    try {
        $minute = intdiv(time(), 60);
        $state = json_decode(stream_get_contents($handle, 64) ?: '[]', true) ?: [];
        $count = ($state[0] ?? null) === $minute ? (int)$state[1] : 0;
        if ($count >= 20) return false;
        $next = json_encode([$minute, $count + 1]);
        return rewind($handle) && ftruncate($handle, 0) && fwrite($handle, $next) === strlen($next);
    } finally {
        flock($handle, LOCK_UN);
        fclose($handle);
    }
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $navi = $_SERVER['HTTP_X_N_DIAG'] ?? null;
    if ($navi !== null) {
        // the head unit: no browser sends this header without a preflight, which is refused
        if (isset($_SERVER['HTTP_ORIGIN'])) reply(403, ['error' => 'origin']);
        if (!preg_match('~^v1 ([a-hj-km-np-z2-9]{8})$~D', $navi, $m)) reply(400, ['error' => 'id']);
        if (($_SERVER['CONTENT_TYPE'] ?? '') !== 'application/octet-stream') reply(415, ['error' => 'type']);
        $raw = (string)file_get_contents('php://input', false, null, 0, MAX_NAVI + 1);
        if (strlen($raw) > MAX_NAVI) reply(413, ['error' => 'size']);
        $id = $m[1];
    } else {
        if (($_SERVER['HTTP_ORIGIN'] ?? '') !== ORIGIN) reply(403, ['error' => 'origin']);
        $body = (string)file_get_contents('php://input', false, null, 0, MAX_BODY + 1);
        if (strlen($body) > MAX_BODY || !preg_match('~^v1 ([a-hj-km-np-z2-9]{8})\n([A-Za-z0-9_-]{4,})$~D', $body, $m))
            reply(400, ['error' => 'body']);
        $raw = base64_decode(strtr($m[2], '-_', '+/'), true);
        $id = $m[1];
    }
    $text = $raw === false || $raw === '' ? false : @gzinflate($raw, MAX_TEXT);
    if ($text === false || !str_starts_with($text, 'VNDIAG1 ') || !preg_match('//u', $text))
        reply(400, ['error' => 'report']);
    if (!str_starts_with($text, "VNDIAG1 bluetooth\n") &&
        !str_starts_with($text, "VNDIAG1 HSCAN2\nid $id\nproduct ")) reply(400, ['error' => 'report']);
    $base = realpath(getenv('REVIA_SEARCH_DIR') ?: '__REVIA_SEARCH_DIRECTORY__');
    $root = realpath($_SERVER['DOCUMENT_ROOT'] ?? '');
    if (!$base || !$root || str_starts_with($base . '/', $root . '/')) reply(503, ['error' => 'setup']);
    // A separate namespace even if the hosting provider only supplies one private volume.
    umask(0077);
    $dir = $base . '/revia';
    $store = $dir . '/diag';
    foreach ([$dir, $store] as $folder) {
        if (is_link($folder) || (!is_dir($folder) && !@mkdir($folder, 0700) && !is_dir($folder))
            || realpath($folder) !== $folder) reply(503, ['error' => 'setup']);
    }
    $lock = @fopen($dir . '/diag.lock', 'c');
    if (!$lock || !flock($lock, LOCK_EX)) reply(503, ['error' => 'store']);
    $files = glob($store . '/*.txt.gz');
    if ($files === false) reply(503, ['error' => 'store']);
    $kept = [];
    foreach ($files as $file) {
        if (filemtime($file) < time() - KEEP_DAYS * 86400) {
            if (!@unlink($file)) reply(503, ['error' => 'store']);
        } else {
            $kept[] = $file;
        }
    }
    foreach ($kept as $file) {
        if (!str_ends_with($file, '-' . $id . '.txt.gz')) continue;
        if (@gzdecode((string)file_get_contents($file), MAX_TEXT) !== $text) reply(409, ['error' => 'conflict']);
        reply(200, ['ok' => true, 'id' => $id, 'again' => true]);
    }
    if (!budget($dir)) reply(429, ['error' => 'busy']);
    $path = $store . '/' . gmdate('Ymd-His') . '-' . $id . '.txt.gz';
    $compressed = gzencode($text, 6);
    $temp = $store . '/.incoming';
    if (!$compressed || @file_put_contents($temp, $compressed, LOCK_EX) !== strlen($compressed)
        || @file_get_contents($temp) !== $compressed || !@rename($temp, $path)) {
        @unlink($temp);
        reply(503, ['error' => 'store']);
    }
    foreach (array_slice($kept, 0, max(0, count($kept) - MAX_FILES + 1)) as $file) @unlink($file);
    reply(200, ['ok' => true, 'id' => $id]);
}
if ($_SERVER['REQUEST_METHOD'] !== 'GET' && $_SERVER['REQUEST_METHOD'] !== 'HEAD') reply(405, ['error' => 'method']);

$nonce = base64_encode(random_bytes(16));
header('Content-Type: text/html; charset=utf-8');
header("Content-Security-Policy: default-src 'none'; script-src 'nonce-$nonce'; style-src 'nonce-$nonce'; "
    . "connect-src 'self'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'");
?><!doctype html>
<html lang="ko"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>REVIA 차량 데이터·블루투스 진단</title>
<style nonce="<?= $nonce ?>">
body{margin:0;font:16px/1.5 -apple-system,system-ui,sans-serif;background:#080f18;color:#f2f7ff}
main{max-width:30rem;margin:0 auto;padding:1.6rem 1.2rem}
h1{font-size:1.3rem;margin:0 0 1rem}
#state{font-size:1.15rem;font-weight:700;color:#9adaff}
#id{font:700 1.8rem ui-monospace,monospace;color:#84ebc2;letter-spacing:.08em}
.dots{display:flex;flex-wrap:wrap;gap:.35rem;margin:1rem 0}
.dots span{width:2rem;height:2rem;border-radius:.4rem;background:#1b2a38;display:grid;place-items:center;font-size:.85rem}
.dots span.ok{background:#84ebc2;color:#080f18}
p{color:#b7c7d8}
button{font:inherit;padding:.6rem 1rem;border-radius:.5rem;border:0;background:#9adaff;color:#080f18;font-weight:700}
</style></head>
<body><main>
<h1>REVIA 차량 데이터·블루투스 진단</h1>
<div id="state">QR을 확인하는 중…</div>
<div class="dots" id="dots"></div>
<p id="note"></p>
<div id="done" hidden><p>진단 번호</p><div id="id"></div><p>이 번호를 개발자에게 알려 주세요.</p></div>
<button id="retry" hidden>다시 보내기</button>
</main>
<script nonce="<?= $nonce ?>">
(()=>{
 const $=id=>document.getElementById(id),PREFIX='revia-diag-';
 const english=typeof navigator!=='undefined'&&!/^ko(?:-|$)/i.test(navigator.language||'ko');
 const tr=(ko,en)=>english?en:ko;
 if(english){
  document.documentElement.lang='en';
  document.title=document.querySelector('h1').textContent='REVIA vehicle data and Bluetooth diagnostics';
  $('state').textContent='Checking QR code…';
  $('done').firstElementChild.textContent='Report ID';
  $('done').lastElementChild.textContent='Share this ID with the developer.';
  $('retry').textContent='Retry';
 }
 const say=(state,note)=>{$('state').textContent=state;$('note').textContent=note||''};
 const m=/^#([a-hj-km-np-z2-9]{8})\.([1-9][0-9]?)\.([1-9][0-9]?)\.([A-Za-z0-9_-]+)$/.exec(location.hash);
 let id=null;
 if(m){
  history.replaceState(null,'',location.pathname);   // the report stays out of the history
  id=m[1];const page=+m[2],pages=+m[3];
  if(page<=pages){
   let saved={};try{saved=JSON.parse(localStorage.getItem(PREFIX+id)||'{}')}catch(e){}
   if(saved.pages!==pages)saved={pages,parts:{}};
   saved.parts[page]=m[4];saved.at=Date.now();
   try{localStorage.setItem(PREFIX+id,JSON.stringify(saved))}catch(e){}
   sessionStorage.setItem('revia-diag-last',id);
  }
 }else id=sessionStorage.getItem('revia-diag-last');
 // older reports this browser never finished
 for(let i=localStorage.length-1;i>=0;i--){
  const k=localStorage.key(i);
  if(!k||!k.startsWith(PREFIX))continue;
  try{if(Date.now()-JSON.parse(localStorage.getItem(k)).at>86400000)localStorage.removeItem(k)}catch(e){localStorage.removeItem(k)}
 }
 let saved=null;try{saved=id&&JSON.parse(localStorage.getItem(PREFIX+id))}catch(e){}
 if(!saved){say(tr('내비의 진단 QR을 휴대폰 카메라로 찍어 주세요.','Scan the diagnostic QR code in the car.'),tr('내비: 휴대폰 아이콘 → 연결 설정 → 진단 보내기','Phone icon → Connection → Send report'));return}
 const dots=$('dots'),missing=[];
 for(let i=1;i<=saved.pages;i++){
  const d=document.createElement('span');d.textContent=i;
  if(saved.parts[i])d.className='ok';else missing.push(i);
  dots.append(d);
 }
 if(missing.length){
  say(tr(`${saved.pages-missing.length} / ${saved.pages}장 받음`,'Received '+(saved.pages-missing.length)+' / '+saved.pages),tr(`내비에서 '다음'을 눌러 ${missing.join(', ')}번 QR도 찍어 주세요. 찍을 때마다 이 화면이 다시 열립니다.`,`Tap Next in the car and scan codes ${missing.join(', ')}. This page reopens after each scan.`));
  return;
 }
 const send=async()=>{
  $('retry').hidden=true;say(tr('보내는 중…','Sending…'));
  let data='';for(let i=1;i<=saved.pages;i++)data+=saved.parts[i];
  try{
   const r=await fetch('diag.php',{method:'POST',headers:{'Content-Type':'text/plain'},body:`v1 ${id}\n${data}`,credentials:'omit',cache:'no-store'});
   const j=await r.json().catch(()=>({}));
   if(!r.ok||!j.ok)throw new Error(j.error||r.status);
   localStorage.removeItem(PREFIX+id);
   say(tr('보냈습니다. 고맙습니다.','Sent. Thank you.'));$('id').textContent=id;$('done').hidden=false;
  }catch(e){
   say(tr('보내지 못했습니다','Send failed'),tr(`휴대폰 인터넷을 확인한 뒤 다시 보내 주세요. (${e.message})`,'Check your internet connection and retry. ('+e.message+')'));$('retry').hidden=false;
  }
 };
 $('retry').onclick=send;send();
})();
</script></body></html>
