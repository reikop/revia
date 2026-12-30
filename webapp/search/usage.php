<?php
declare(strict_types=1);
// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
// Optional usage counts only. Never join these records to diagnostics, PAN or rankings.
ini_set('display_errors', '0');
date_default_timezone_set('Asia/Seoul');
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: private, no-store, max-age=0');
header('X-Content-Type-Options: nosniff');
header('X-Robots-Tag: noindex, nofollow, noarchive');
header('Referrer-Policy: no-referrer');
header("Content-Security-Policy: default-src 'none'; frame-ancestors 'none'");

const OWNER_HASH = '__REVIA_USAGE_OWNER_HASH__';
const MODELS = ['jsn','pd','js','adpe','tlfl','qx','other'];
const METRICS = ['installs','first_runs','active','app_connections','phone_connections','ota_success','ota_failure'];

function finish(int $code, array $data): never {
    http_response_code($code);
    echo json_encode($data, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
    exit;
}
function errorCode(int $code): never { finish($code, ['ok'=>false]); }

function incoming(string $today): array {
    if (isset($_SERVER['HTTP_ORIGIN']) || ($_SERVER['CONTENT_TYPE'] ?? '') !== 'application/json'
        || ($_SERVER['HTTP_X_REVIA_USAGE'] ?? '') !== '1') errorCode(403);
    if ((int)($_SERVER['CONTENT_LENGTH'] ?? 0) > 256) errorCode(413);
    $body = file_get_contents('php://input', false, null, 0, 257);
    if (!$body || strlen($body)>256) errorCode(400);
    $a = json_decode($body, false, 3);
    if (!is_array($a) || count($a)!==11) errorCode(400);
    [$day,$tag,$version,$model]=$a;
    if (!is_string($day) || !preg_match('/^\d{4}-\d\d-\d\d$/D',$day)
        || $day < date('Y-m-d', strtotime('-7 days')) || $day > $today
        || date('Y-m-d',strtotime($day) ?: 0)!==$day
        || !is_string($tag) || !preg_match('/^[0-9a-f]{32}$/D',$tag)
        || !is_string($version) || !preg_match('/^\d{1,3}\.\d{1,3}\.\d{1,3}$/D',$version)
        || !in_array($model, MODELS, true)) errorCode(400);
    $counts=array_slice($a,4);
    foreach ($counts as $i=>$n) {
        if (!is_int($n) || $n<0 || $n>[1,1,1,2000,2000,100,100][$i]) errorCode(400);
    }
    if (!array_sum($counts) || $counts[1]>$counts[2] || ($counts[3] && !$counts[2])) errorCode(400);
    // No stable installation key. The client also replaces its random tag each calendar month.
    $a[1]=hash_hmac('sha256',substr($day,0,7).'/'.$tag,OWNER_HASH);
    return $a;
}

function storeCounts(PDO $db, array $a, string $today): void {
    // One global write budget; no client addresses or request logs.
    $minute=intdiv(time(),60);
    $row=$db->query('SELECT minute,n FROM budget WHERE id=1')->fetch(PDO::FETCH_NUM);
    $n=$row && (int)$row[0]===$minute ? (int)$row[1] : 0;
    if ($n>=240) errorCode(429);
    $db->prepare('INSERT OR REPLACE INTO budget VALUES(1,?,?)')->execute([$minute,$n+1]);
    $have=$db->prepare('SELECT model FROM usage WHERE day=? AND tag=? AND version=?');
    $have->execute(array_slice($a,0,3));
    $old=$have->fetchColumn();
    if ($old!==false && $old!==$a[3]) errorCode(409);
    if ($old===false) {
        $cap=$db->prepare('SELECT COUNT(*) FROM usage WHERE day=?');
        $cap->execute([$a[0]]);
        if ((int)$cap->fetchColumn()>=20000) errorCode(429);
    }
    // Absolute daily snapshots tolerate a lost acknowledgement and out-of-order retries.
    $parts=[];
    foreach (METRICS as $key) $parts[]="$key=MAX($key,excluded.$key)";
    $db->prepare('INSERT INTO usage VALUES(?,?,?,?,?,?,?,?,?,?,?) ON CONFLICT(day,tag,version) DO UPDATE SET '.
        implode(',',$parts))->execute($a);
}

function summary(PDO $db,string $begin,string $end): array {
    $totals=array_fill_keys(METRICS,0);
    $q=$db->prepare('SELECT * FROM usage WHERE day BETWEEN ? AND ? ORDER BY day');
    $q->execute([$begin,$end]);
    $active=[];
    while ($row=$q->fetch(PDO::FETCH_ASSOC)) {
        foreach (METRICS as $key) if ($key!=='active') $totals[$key]+=(int)$row[$key];
        if (!$row['active']) continue;
        $tag=$row['tag'];
        // Each active installation contributes to one breakdown bucket, including on update days.
        if (!isset($active[$tag]) || $active[$tag][0]!==$row['day']
            || version_compare($row['version'],$active[$tag][1],'>')) {
            $active[$tag]=[$row['day'],$row['version'],$row['model']];
        }
    }
    $totals['active']=count($active);
    $versions=$models=[];
    foreach ($active as [, $version,$model]) {
        $versions[$version]=($versions[$version]??0)+1;
        $models[$model]=($models[$model]??0)+1;
    }
    arsort($versions); arsort($models);
    return ['from'=>$begin,'to'=>$end]+$totals+['versions'=>(object)$versions,'models'=>(object)$models];
}

$method=$_SERVER['REQUEST_METHOD']??'';
if (!preg_match('/^[0-9a-f]{64}$/D',OWNER_HASH)) errorCode(503);
$today=date('Y-m-d');
if ($method==='GET') {
    if (!preg_match('/^Bearer ([0-9a-f]{64})$/D',$_SERVER['HTTP_AUTHORIZATION']??'', $m)
        || !hash_equals(OWNER_HASH,hash('sha256',$m[1]))) errorCode(404);
} elseif ($method==='POST') {
    $a=incoming($today);
} else errorCode(405);

try {
    $base=realpath(getenv('REVIA_SEARCH_DIR') ?: '__REVIA_SEARCH_DIRECTORY__');
    $root=realpath($_SERVER['DOCUMENT_ROOT']??'');
    $dir=$base.'/revia';
    $file=$dir.'/usage-v1.sqlite';
    if (!$root || !$base || str_starts_with($dir.'/', $root.'/')
        || realpath($dir)!==$dir || !is_dir($dir) || is_link($file)) errorCode(503);
    umask(0077);
    $db=new PDO('sqlite:'.$file,null,null,[PDO::ATTR_ERRMODE=>PDO::ERRMODE_EXCEPTION]);
    $db->exec('PRAGMA busy_timeout=4000');
    $db->exec('BEGIN IMMEDIATE');
    $db->exec('CREATE TABLE IF NOT EXISTS budget(id INTEGER PRIMARY KEY, minute INTEGER,n INTEGER)');
    $db->exec('CREATE TABLE IF NOT EXISTS usage(day TEXT, tag TEXT, version TEXT, model TEXT, '.
        implode(' INTEGER, ',METRICS).' INTEGER, PRIMARY KEY(day,tag,version)) WITHOUT ROWID');
    $db->prepare('DELETE FROM usage WHERE day<?')->execute([date('Y-m-d',strtotime('-39 days'))]);
    if ($method==='POST') {
        storeCounts($db,$a,$today);
        $result=['ok'=>true];
    } else {
        $yesterday=date('Y-m-d',strtotime('-1 day'));
        $result=['schema'=>1,'status'=>'ok','source_checked_at'=>gmdate('Y-m-d\TH:i:s\Z'),
            'today'=>summary($db,$today,$today),'yesterday'=>summary($db,$yesterday,$yesterday),
            'month'=>summary($db,date('Y-m-01'),$today)];
    }
    $db->exec('COMMIT');
    finish(200,$result);
} catch (Throwable $e) { errorCode(503); }
