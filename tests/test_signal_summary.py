# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""The public repository carries a summary. Detailed firmware analysis stays private."""
import json
from pathlib import Path
import re
import unittest

from scripts import gen5_list

ROOT = Path(__file__).resolve().parents[1]
DETAIL = re.compile(r'0x[0-9A-Fa-f]{2,}|_[0-9a-f]{4}_b')


class SignalSummaryTest(unittest.TestCase):
    def test_page_uses_the_reviewed_summary(self):
        groups = gen5_list.catalogue(json.loads((ROOT / 'docs/gen5.json').read_text('utf-8')))
        page = (ROOT / 'docs/index.html').read_text('utf-8')
        data = page.split('<script type="application/json" id="signal-data">')[1].split('</script>')[0]
        self.assertEqual(json.loads(data), gen5_list.comparison(groups))
        self.assertNotRegex(data.lower(), '마이컴|micom')
        self.assertNotRegex(data, DETAIL)

    def test_signal_coverage_is_specific_to_the_head_unit(self):
        table = (ROOT / 'docs/GEN5_MODELS.md').read_text('utf-8')
        models = {row.split('|')[2].strip(): row.split('|')[4].strip()
                  for row in table.splitlines() if row.startswith('| ') and 'KR |' in row}
        self.assertEqual(len(models), 110)
        self.assertEqual(models['YGBS.S5ALN.KR'], '앱 연동 / Linked')
        self.assertEqual(models['JAAS.S5ALN.KR'], '미연동 / Not linked')
        self.assertEqual(models['AEAE.S5AMC.KR'], '시험 전용 / Test only')
        self.assertEqual(models['IGAH.S5AMN.KR'], '미연동 / Not linked')
        for model in ('IGAH.S5AMC.KR', 'IGBH.S5AMC.KR'):
            self.assertEqual(models[model], '앱 연동 / Linked')
        for model in ('UMAS.S5ALN.KR', 'UMAS.S5ALC.KR', 'UMBS.S5ALC.KR', 'UMCS.S5ALC.KR'):
            self.assertEqual(models[model], '앱 연동 / Linked')
        for model in ('YGAS.S5ALN.KR', 'ADAS.S5ALN.KR', 'FEAF.P5BLC.KR', 'YPAS.S5ALN.KR'):
            self.assertEqual(models[model], '자료 없음 / No record')

    def test_korean_sorento_uses_lg_readings_only(self):
        models = json.loads((ROOT / 'docs/signals.json').read_text('utf-8'))['models']
        for model in ('UMAS.S5ALN.KR', 'UMAS.S5ALC.KR', 'UMBS.S5ALC.KR', 'UMCS.S5ALC.KR'):
            values = models[model]['values']
            self.assertEqual(values['speed'], 'app')
            self.assertEqual(values['ignition'], 'app')
            self.assertEqual(values['rpm'], 'raw')
            self.assertEqual(values['odo'], 'raw')
            self.assertNotIn('engine_speed', values)
        for model in ('BDAS.S5ALC.KR', 'YPCS.S5ALC.KR'):
            self.assertNotIn(model, models)

    def test_trials_match_the_summary(self):
        table = (ROOT / 'docs/SIGNALS.md').read_text('utf-8')
        java = (ROOT / 'apps/dashboard/src/io/reikop/revia/dashboard/Gen5Profiles.java').read_text('utf-8')
        names = re.findall(r'new Gen5Profile\("[a-z0-9-]+", "([^"]+)", "([^"]+)"', java)
        self.assertEqual(re.findall(r'^\| (?!차종)([^|]+) \| ([^|]+) \| [○—]', table, re.M), names)
        self.assertNotRegex(table, DETAIL)

    def test_detailed_analysis_is_not_published(self):
        self.assertFalse((ROOT / 'docs/compatibility/signals').exists())
        for name in ('vehicle_signals.py', 'gen5_profiles.py', 'gen5_compare.py', 'decode_signals.py', 'micom_matches.py'):
            self.assertFalse((ROOT / 'scripts' / name).exists(), name)


if __name__ == '__main__':
    unittest.main()
