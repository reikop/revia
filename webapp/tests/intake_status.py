"""Loopback checks of the private, read-only cloud notification metadata endpoint."""
from hashlib import sha256
from http.client import HTTPConnection
import gzip
import json
import os
from pathlib import Path
import shutil
import socket
import subprocess
from tempfile import TemporaryDirectory
import time

SOURCE = Path(__file__).resolve().parents[1] / 'search/intake-status.php'
TOKEN = '12' * 32  # A local test credential, never a deployed token.


def run():
    with TemporaryDirectory() as temporary:
        web, private = Path(temporary) / 'www', Path(temporary) / 'private'
        web.mkdir()
        store = private / 'revia/diag'
        store.mkdir(parents=True)
        source = SOURCE.read_text().replace('__REVIA_INTAKE_TOKEN_SHA256__', sha256(TOKEN.encode()).hexdigest())
        (web / 'intake-status.php').write_text(source)
        with socket.socket() as sock:
            sock.bind(('127.0.0.1', 0))
            port = sock.getsockname()[1]
        php = subprocess.Popen(
            [os.getenv('PHP', 'php'), '-S', f'127.0.0.1:{port}', '-t', str(web)],
            env=dict(os.environ, REVIA_SEARCH_DIR=str(private)), stderr=subprocess.DEVNULL,
        )

        def call(expected=200, token=TOKEN, method='GET', bearer=True, query=None):
            connection = HTTPConnection('127.0.0.1', port, timeout=5)
            path = '/intake-status.php'
            headers = {}
            if bearer and token is not None:
                headers['Authorization'] = 'Bearer ' + token
            elif query is not None:
                path += '?' + query
            elif token is not None:
                path += '?access=' + token
            connection.request(method, path, headers=headers)
            response = connection.getresponse()
            raw = response.read()
            assert response.status == expected, (response.status, expected, raw)
            assert 'no-store' in response.getheader('Cache-Control')
            assert 'noindex' in response.getheader('X-Robots-Tag')
            assert response.getheader('Access-Control-Allow-Origin') is None
            connection.close()
            return json.loads(raw)

        def report(name, text):
            (store / name).write_bytes(gzip.compress(text.encode()))

        try:
            for _ in range(50):
                try:
                    socket.create_connection(('127.0.0.1', port), .1).close()
                    break
                except OSError:
                    time.sleep(.05)
            for token in (None, '', '34' * 32, TOKEN + 'a'):
                assert call(404, token) == {'error': 'not_found'}
            call(404, bearer=False, query='access[]=value')
            call(404, bearer=False, query='access=' + TOKEN)
            call(405, method='POST')
            assert call()['reports'] == []
            assert not list(store.iterdir())

            report('20261223-064329-testmeay.txt.gz',
                   'VNDIAG1 HSCAN2\nid testmeay\nproduct revia_synthetic\nmodel mock\n')
            report('20261224-010001-qrst2345.txt.gz',
                   'VNDIAG1 HSCAN2\nid qrst2345\nproduct pd_kr\nmodel SIMULATED_TEST_ONLY\n')
            assert call()['total'] == 0
            report('20261224-010000-abcd2345.txt.gz',
                   'VNDIAG1 HSCAN2\nid abcd2345\nproduct pd_kr\nmodel owner-entered\nyear 2019\nRAW_PRIVATE_FRAME\n')
            report('20261224-010002-navupd23.txt.gz',
                   'VNDIAG1 bluetooth\nid navupd23\n=== adapter\nPRIVATE_DEVICE_ADDRESS\n')
            before = {p.name: p.read_bytes() for p in store.iterdir()}
            result = call()
            assert result['schema'] == 1 and result['total'] == 2 and result['excluded_test_count'] == 2
            assert [r['kind'] for r in result['reports']] == ['analysis', 'diagnostic']
            assert result['reports'][0]['received_at'] == '2026-12-24T01:00:00Z'
            encoded = json.dumps(result)
            for private_text in ('abcd2345', 'navupd23', 'pd_kr', 'owner-entered', 'RAW_PRIVATE_FRAME', 'PRIVATE_DEVICE_ADDRESS', TOKEN):
                assert private_text not in encoded
            assert call(bearer=True)['reports'] == result['reports']
            assert before == {p.name: p.read_bytes() for p in store.iterdir()}

            bad = store / '20261224-010003-zzzz2345.txt.gz'
            bad.write_bytes(b'not a gzip report')
            assert call(503)['error'] == 'report'
            bad.unlink()
            outside = private / 'outside.txt.gz'
            outside.write_bytes(gzip.compress(b'VNDIAG1 bluetooth\n'))
            bad.symlink_to(outside)
            assert call(503)['error'] == 'store'
            bad.unlink()
            shutil.rmtree(store)
            assert call(503)['error'] == 'store'
            assert not store.exists()
        finally:
            php.terminate()
            php.wait(5)
    print('PASS: authenticated read-only intake metadata, privacy, synthetic filtering, stable cursors and storage errors')


if __name__ == '__main__':
    run()
