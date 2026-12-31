# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""The public repository carries a summary. Detailed firmware analysis stays private."""
from collections import Counter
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
        self.assertEqual(models['JAAS.S5ALN.KR'], '앱 연동 / Linked')
        self.assertEqual(models['AEAE.S5AMC.KR'], '시험 전용 / Test only')
        self.assertEqual(models['IGAH.S5AMN.KR'], '미연동 / Not linked')
        for model in ('IGAH.S5AMC.KR', 'IGBH.S5AMC.KR'):
            self.assertEqual(models[model], '앱 연동 / Linked')
        for model in ('UMAS.S5ALN.KR', 'UMAS.S5ALC.KR', 'UMBS.S5ALC.KR', 'UMCS.S5ALC.KR'):
            self.assertEqual(models[model], '앱 연동 / Linked')
        for model in ('YGAS.S5ALN.KR', 'JFAS.S5ALN.KR', 'QLAS.S5ALN.KR', 'YGDS.S5ALC.KR', 'CKAS.S5ALN.KR'):
            self.assertEqual(models[model], '앱 연동 / Linked')
        self.assertEqual(models['TMAS.S5AMC.KR'], '앱 연동 / Linked')
        self.assertEqual(Counter(models.values())['앱 연동 / Linked'], 90)
        for model in ('RJAS.P5BLC.KR', 'RJBS.P5BLC.KR', 'FEAF.P5BLC.KR', 'RJCS.P5BLC.KR'):
            self.assertEqual(models[model], '자료 없음 / No record')

    def test_tm_replay_does_not_grant_unobserved_signals(self):
        record = json.loads((ROOT / 'docs/signals.json').read_text('utf8'))['models']['TMAS.S5AMC.KR']
        signals = record['values']
        self.assertEqual({k for k, v in signals.items() if v == 'app'},
                         {'speed', 'rpm', 'oil', 'coolant', 'pedal', 'soc', 'battery_v'})
        self.assertEqual(signals['engine_speed'], 'check')
        self.assertNotIn('steer', signals)
        self.assertNotIn('brake_pressure', signals)

    def test_korean_lg_models_use_the_reviewed_signal_scope(self):
        data = json.loads((ROOT / 'docs/signals.json').read_text('utf-8'))['models']
        cars = json.loads((ROOT / 'docs/vehicles.json').read_text('utf-8'))
        units = [model for car in cars if car['product'] == 'koecn' for model in car['models']]
        page = (ROOT / 'docs/index.html').read_text('utf-8')
        indexed = re.findall(r'<code>([^<]+)</code> <small [^>]+data-product="koecn"', page)
        self.assertEqual(len(units), 61)
        self.assertCountEqual(units, indexed)
        for unit in units:
            values = data[unit]['values']
            self.assertEqual(values['speed'], 'app', unit)
            self.assertEqual(values['ignition'], 'app', unit)
            self.assertEqual(values['odo'], 'raw', unit)
            self.assertNotIn('engine_speed', values, unit)
            if data[unit].get('region') == 'economy':
                self.assertNotIn('rpm', values, unit)
                self.assertEqual(values['mode_on'], 'check', unit)
        for unit in ('CKAS.S5ALC.KR', 'CKBS.S5ALC.KR', 'CKCS.S5ALC.KR', 'CKAS.S5ALN.KR', 'YGDS.S5ALC.KR'):
            values = data[unit]['values']
            self.assertEqual(values['rpm'], 'raw')
            self.assertNotIn('reverse', values)
            self.assertEqual(values['selector'], 'app')
        for other in ('FEAF.P5BLC.KR', 'FECF.P5BLC.KR', 'RJBS.P5BLC.KR'):
            self.assertNotIn(other, units)
            self.assertNotIn(other, data)

    def test_lg_equipment_and_signal_counts(self):
        data = json.loads((ROOT / 'docs/signals.json').read_text('utf-8'))['models']
        for model in ('JFAS.S5ALN.KR', 'QLAS.S5ALN.KR', 'YGAS.S5ALN.KR'):
            record = data[model]
            self.assertEqual(record['region'], 'economy')
            self.assertEqual(Counter(record['values'].values()), dict(app=62, raw=16, check=1))
            self.assertEqual(record['values']['reverse'], 'app')
            self.assertNotIn('uvo', record)
        for unit in ('JFAS.S5ALN.KR', 'QLAS.S5ALN.KR'):
            self.assertEqual(data[unit]['variant'], '2015')
        for unit, uvo in (('YGDS.S5ALC.KR', True), ('YGCS.S5ALN.KR', False),
                          ('CKAS.S5ALC.KR', True), ('CKAS.S5ALN.KR', False)):
            self.assertIs(data[unit]['uvo'], uvo)
            self.assertEqual(data[unit]['variant'], '2019' if unit.startswith('YG') else '')
            self.assertNotIn('reverse', data[unit]['values'])
            self.assertEqual(data[unit]['values']['selector'], 'app')
            counts = Counter(data[unit]['values'].values())
            self.assertEqual(counts, dict(app=59, raw=24, no=2))

    def test_k7_hybrid_models_and_reverse_coverage(self):
        data = json.loads((ROOT / 'docs/signals.json').read_text('utf-8'))['models']
        guide = (ROOT / 'docs/GEN5_MODELS.md').read_text('utf-8')
        for model, year, uvo in (('YGAH.S5ALN.KR', '', False), ('YGAH.S5ALC.KR', '', True),
                                 ('YGBH.S5ALN.KR', '2018', False), ('YGBH.S5ALC.KR', '2018', True)):
            with self.subTest(model=model):
                entry = data[model]
                self.assertEqual(entry['variant'], year)
                self.assertIs(entry['uvo'], uvo)
                self.assertIn('K7 하이브리드', next(line for line in guide.splitlines() if model in line))
                fields = entry['values']
                self.assertEqual(fields['selector'], 'app')
                self.assertEqual(fields['soc'], 'raw')
                self.assertEqual(fields['rpm'], 'raw')
                self.assertEqual(fields.get('reverse'), None if year else 'app')
                self.assertEqual(Counter(fields.values()), dict(app=59 if year else 60, raw=24, no=2))

    def test_korean_sorento_uses_lg_readings_only(self):
        models = json.loads((ROOT / 'docs/signals.json').read_text('utf-8'))['models']
        for model in ('UMAS.S5ALN.KR', 'UMAS.S5ALC.KR', 'UMBS.S5ALC.KR', 'UMCS.S5ALC.KR'):
            values = models[model]['values']
            self.assertEqual(values['speed'], 'app')
            self.assertEqual(values['ignition'], 'app')
            self.assertEqual(values['reverse'], 'app')
            self.assertEqual(values['rpm'], 'raw')
            self.assertEqual(values['odo'], 'raw')
            self.assertNotIn('engine_speed', values)
        for model in ('BDAS.S5ALC.KR', 'YPCS.S5ALC.KR'):
            self.assertEqual(models[model]['values']['speed'], 'app')
            self.assertIs(models[model]['uvo'], True)

    def test_shared_lg_units_keep_option_and_powertrain_boundaries(self):
        data = json.loads((ROOT / 'docs/signals.json').read_text('utf-8'))['models']
        for unit in ('JFDS.S5ALC.KR', 'JFCH.S5ALC.KR'):
            self.assertNotIn('reverse', data[unit]['values'])
            self.assertEqual(data[unit]['values']['selector'], 'app')
        for unit in ('DEAE.S5ALC.KR', 'DEBE.S5ALC.KR'):
            values = data[unit]['values']
            self.assertEqual(Counter(values.values()), dict(app=59, raw=15, no=2))
            self.assertNotIn('rpm', values)
            self.assertNotIn('low_fuel', values)
        for unit in ('DECH.S5ALN.KR', 'DECH.S5ALC.KR', 'DEAP.S5ALC.KR'):
            self.assertEqual(data[unit]['values']['rpm'], 'raw')
        for unit in ('JABS.S5ALN.KR', 'JACS.S5ALC.KR'):
            self.assertEqual(data[unit]['values']['speed'], 'app')
            self.assertEqual(data[unit]['values']['rpm'], 'raw')
        self.assertNotIn('engine_speed', data['JACS.S5ALC.KR']['values'])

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
