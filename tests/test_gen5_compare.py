# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""The website reports evidence, it does not assign vehicle decoders."""
import json
import unittest
from pathlib import Path

from scripts import gen5_compare as compare
from scripts.gen5_list import entries


class ComparisonTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        root = Path(__file__).resolve().parents[1]
        cls.catalog = list(entries(json.loads((root/'docs/gen5.json').read_text('utf-8'))))
        cls.payload = compare.payload(cls.catalog)
        cls.models = cls.payload['models']
        cls.docs = root / 'docs'

    def test_page_and_sources(self):
        page = (self.docs/'index.html').read_text('utf-8')
        data = page.split('<script type="application/json" id="signal-data">')[1].split('</script>')[0]
        self.assertEqual(json.loads(data), self.payload)
        self.assertNotRegex(data.lower(), '마이컴|micom')
        ids = {ref for item in self.models.values() for ref in item['refs']}
        self.assertEqual(ids, {c['id'] for c in compare.profiles.read_data()[0] if c['rows']})
        for ref in ids:
            self.assertTrue((compare.BASE/(ref+'.md')).is_file(), ref)

    def test_regions_and_labels(self):
        standard = {model for _, _, model, _ in self.catalog}
        self.assertEqual(len(standard), 83)
        self.assertEqual(standard.intersection(self.models), set(compare.DOMESTIC))
        self.assertEqual(len(compare.DOMESTIC), 44)
        self.assertEqual(len(compare.ECONOMY), 2)
        self.assertEqual(len(compare.EXPORTS), 21)
        for model in ['YPCS.S5ALC.KR', 'UMBS.S5ALC.KR', 'JFDS.S5ALC.KR', 'BDAS.S5ALC.KR',
                      'QLCS.S5ALC.KR', 'IGAH.S5AMC.KR', 'YGDS.S5ALC.KR']:
            self.assertIn(model, standard)
            self.assertNotIn(model, self.models)
        for key in compare.EXPORTS:
            self.assertEqual(self.models[key]['region'], 'export')
        self.assertEqual(self.models['YGBS.S5ALN.KR']['region'], 'economy')
        keys = [key for _, _, group in self.payload['groups'] for key in group]
        self.assertCountEqual(keys, self.payload['labels'])
        self.assertTrue(all(ko and en for ko, en in self.payload['labels'].values()))

    def test_use_is_distinct_from_presence(self):
        def signals(model):
            return self.models[model]['values']
        self.assertEqual(signals('IGBS.S5AMC.KR')['ignition'], 'test')
        self.assertEqual(signals('IGBS.S5AMC.KR')['odo'], 'test')
        self.assertEqual(signals('IGAS.S5AMC.KR')['odo'], 'no')
        self.assertEqual(signals('IGBS.S5AMC.KR')['rpm'], 'app')
        self.assertNotIn('rpm', signals('IGBS.S5AMN.KR'))
        self.assertEqual(signals('JACS.S5ALC.KR')['rpm'], 'off')
        self.assertEqual(signals('JACS.S5ALC.KR')['odo'], 'off')
        self.assertEqual(signals('IGBS.S5AMC.KR')['speed_unit'], 'check')
        self.assertEqual(signals('IGBS.S5AMC.KR')['bat_invalid'], 'check')
        self.assertEqual(signals('YGBS.S5ALN.KR')['mode_on'], 'check')
        self.assertEqual(signals('JACS.S5ALC.KR')['speed'], 'off')
        self.assertEqual(signals('AEAE.S5AMC.KR')['speed'], 'no')
        self.assertEqual(signals('JSNAS.S5AMC.KR')['rpm'], 'app')
        self.assertNotIn('odo', signals('JSNAS.S5AMC.KR'))
        self.assertEqual(signals('YGCS.S5ALN.KR')['rpm'], 'raw')
        self.assertEqual(signals('YGCS.S5ALN.KR')['active_eco'], 'no')
        self.assertEqual(signals('YGBS.S5ALN.KR')['active_eco'], 'app')
        self.assertNotIn('rpm', signals('YGBS.S5ALN.KR'))
        for key in ('YGCS.S5ALN.KR', 'YGBS.S5ALN.KR'):
            self.assertEqual(signals(key)['odo'], 'raw')
            self.assertEqual(signals(key)['speed'], 'app')

    def test_every_trial_uses_reviewed_release_inputs(self):
        cars = {c['id']: c for c in compare.profiles.read_data()[0]}
        for model in self.models.values():
            for key in set(model['refs']) & compare.TRIALS:
                addresses = compare.profiles.layout(cars[key])[1].values()
                values = model['values']
                for address, field in compare.SPEED.items():
                    self.assertEqual(values[field], 'app' if address in addresses else 'no', key)
                self.assertEqual(values['speed'], 'no' if key == 'ioniq-ae-ev' else 'app', key)
