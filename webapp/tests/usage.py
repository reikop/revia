"""Exercise the statistics endpoint locally without sending any samples to production."""
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
from datetime import datetime, timedelta, timezone
from hashlib import sha256
from http.client import HTTPConnection
import json
import os
from pathlib import Path
import socket
import sqlite3
import subprocess
from tempfile import TemporaryDirectory
import time

TOKEN = '12' * 32
SOURCE = Path(__file__).resolve().parents[1] / 'search/usage.php'


def run():
    with TemporaryDirectory() as tmp:
        web, vault = Path(tmp)/'www', Path(tmp)/'private'
        web.mkdir()
        (vault/'revia').mkdir(parents=True)
        (web/'usage.php').write_text(SOURCE.read_text().replace(
            '__REVIA_USAGE_OWNER_HASH__', sha256(TOKEN.encode()).hexdigest()))
        with socket.socket() as sock:
            sock.bind(('127.0.0.1', 0))
            port = sock.getsockname()[1]
        php = subprocess.Popen([os.getenv('PHP','php'), '-S', f'127.0.0.1:{port}', '-t', str(web)],
                               env=dict(os.environ, REVIA_SEARCH_DIR=str(vault)), stderr=subprocess.DEVNULL)

        def call(data=None, status=200, bearer=TOKEN, origin=False):
            headers = {}
            if bearer and data is None:
                headers['Authorization']='Bearer '+bearer
            if data is not None:
                headers.update({'Content-Type':'application/json', 'X-REVIA-Usage':'1'})
            if origin:
                headers['Origin']='https://example.org'
            con = HTTPConnection('127.0.0.1',port,timeout=5)
            con.request('GET' if data is None else 'POST','/usage.php',
                        body=None if data is None else json.dumps(data),headers=headers)
            resp=con.getresponse()
            raw=resp.read()
            con.close()
            assert resp.status==status and 'no-store' in resp.getheader('Cache-Control'), (resp.status,status,raw)
            assert not resp.getheader('Access-Control-Allow-Origin')
            return json.loads(raw)

        try:
            for _ in range(100):
                try:
                    call(bearer='',status=404)
                    break
                except ConnectionRefusedError:
                    time.sleep(.03)
            call(bearer='ca'*32,status=404)
            assert call()['today']['active']==0
            today=datetime.now(timezone(timedelta(hours=9))).date()
            sample=[str(today),'34'*16,'1.2.0','pd',1,1,1,2,3,0,1]
            call(sample,403,origin=True)
            call(sample+['secret'],400)
            for i,v in [(0,str(today-timedelta(days=8))),(0,str(today+timedelta(days=1))),
                        (1,'123'),(2,'1.2.0-device'),(3,'custom VIN'),(4,2),(5,True),
                        (6,0),(7,-1),(8,2001),(9,'1'),(10,101)]:
                changed=sample.copy()
                changed[i]=v
                call(changed,400)
            for connections in (2,4,4,2):
                assert call(sample[:7]+[connections]+sample[8:])=={'ok':True}
            call(sample[:3]+['other']+sample[4:],409)
            call(sample[:2]+['1.3.0','pd',1,0,1,1,0,1,0])
            call([str(today),'56'*16,'1.2.0','other',0,0,1,0,1,0,0])
            call([str(today-timedelta(days=1))]+sample[1:4]+[0,0,1,0,0,0,0])
            stats=call()
            day=stats['today']
            assert day['active']==2 and day['installs']==2 and day['first_runs']==1
            assert day['app_connections']==5 and day['phone_connections']==4
            assert day['ota_success']==day['ota_failure']==1
            assert day['versions']=={'1.3.0':1,'1.2.0':1} and day['models']=={'pd':1,'other':1}
            assert stats['yesterday']['active']==1 and stats['month']['active']==2
            assert all(v not in json.dumps(stats) for v in [TOKEN,sample[1],'56'*16])
            path=vault/'revia/usage-v1.sqlite'
            assert sample[1].encode() not in path.read_bytes()
            with sqlite3.connect(path) as db:
                db.execute("UPDATE usage SET day='2000-01-01' WHERE day=?", (str(today-timedelta(days=1)),))
            assert call()['yesterday']['active']==0
            with sqlite3.connect(path) as db:
                assert not db.execute("SELECT 1 FROM usage WHERE day='2000-01-01'").fetchall()
            print('PASS: private summaries, validation, privacy, retries, upgrades, daily/monthly unique counts and expiry')
        finally:
            php.terminate()
            php.wait()


if __name__=='__main__':
    run()
