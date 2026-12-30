<?php
declare(strict_types=1);
// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
// Read-only metadata for the owner's cloud notification task. Never returns reports or receipt IDs.
ini_set('display_errors', '0');
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: private, no-store, max-age=0');
header('X-Content-Type-Options: nosniff');
header('X-Robots-Tag: noindex, nofollow, noarchive');
header('Referrer-Policy: no-referrer');
header("Content-Security-Policy: default-src 'none'; frame-ancestors 'none'");

const TOKEN_SHA256 = '__REVIA_INTAKE_TOKEN_SHA256__';

function respond(int $status, array $payload): never {
    http_response_code($status);
    echo json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
    exit;
}

$authorization = $_SERVER['HTTP_AUTHORIZATION'] ?? '';
$token = str_starts_with($authorization, 'Bearer ') ? substr($authorization, 7) : '';
if (!is_string($token) || !preg_match('/^[a-f0-9]{64}$/D', $token)
        || !preg_match('/^[a-f0-9]{64}$/D', TOKEN_SHA256)
        || !hash_equals(TOKEN_SHA256, hash('sha256', $token))) {
    respond(404, ['error' => 'not_found']);
}
if ($_SERVER['REQUEST_METHOD'] !== 'GET') respond(405, ['error' => 'method']);

$base = realpath(getenv('REVIA_SEARCH_DIR') ?: '__REVIA_SEARCH_DIRECTORY__');
$root = realpath($_SERVER['DOCUMENT_ROOT'] ?? '');
if (!$base || !$root || str_starts_with($base . '/', $root . '/')) {
    respond(503, ['error' => 'setup']);
}
$store = $base . '/revia/diag';
if (!is_dir($store) || realpath($store) !== $store) respond(503, ['error' => 'store']);
$files = glob($store . '/*.txt.gz');
if ($files === false || count($files) > 1000) respond(503, ['error' => 'store']);
$reports = [];
$excluded = 0;
foreach ($files as $file) {
    $name = basename($file);
    if (!preg_match('/^([0-9]{8}-[0-9]{6})-[a-hj-km-np-z2-9]{8}\.txt\.gz$/D', $name, $match)) continue;
    if (is_link($file) || !is_file($file)) respond(503, ['error' => 'store']);
    $received = DateTimeImmutable::createFromFormat('!Ymd-His', $match[1], new DateTimeZone('UTC'));
    if (!$received || $received->format('Ymd-His') !== $match[1]) respond(503, ['error' => 'report']);
    $stream = @gzopen($file, 'rb');
    if (!$stream) respond(503, ['error' => 'report']);
    // Read only the short header, never inflate or return the raw vehicle frames.
    $first = @gzgets($stream, 512);
    $kind = match ($first) {
        "VNDIAG1 HSCAN2\n" => 'analysis',
        "VNDIAG1 bluetooth\n" => 'diagnostic',
        default => null,
    };
    $synthetic = false;
    for ($line = 0; $line < 15; $line++) {
        $text = @gzgets($stream, 512);
        if ($text === false) break;
        if ($text === "product revia_synthetic\n" || $text === "model SIMULATED_TEST_ONLY\n") $synthetic = true;
    }
    gzclose($stream);
    if ($kind === null) respond(503, ['error' => 'report']);
    if ($synthetic) {
        $excluded++;
        continue;
    }
    $reports[] = [
        // Stable owner-only cursor; it cannot disclose the uploader's receipt ID.
        'handle' => hash_hmac('sha256', $name, TOKEN_SHA256),
        'kind' => $kind,
        'received_at' => $received->format('Y-m-d\TH:i:s\Z'),
    ];
}
respond(200, [
    'schema' => 1,
    'checked_at' => gmdate('Y-m-d\TH:i:s\Z'),
    'total' => count($reports),
    'excluded_test_count' => $excluded,
    'reports' => $reports,
]);
