# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import importlib.util
import json
import re
import unittest
from collections import Counter
from pathlib import Path

from scripts import vehicle_list

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("gen5_list", ROOT / "scripts/gen5_list.py")
catalog = importlib.util.module_from_spec(spec)
spec.loader.exec_module(catalog)


class ModelTest(unittest.TestCase):
    def test_catalog(self):
        rows = json.loads((ROOT / "docs/gen5.json").read_text("utf8"))
        for brand, families, counts in (("hyundai", 15, [44, 4, 2]), ("kia", 15, [39, 18, 3])):
            group = [row for row in rows if row["brand"] == brand]
            self.assertEqual(len(set(row["ko"] for row in group)), families)
            models = catalog.catalogue(group)
            self.assertEqual([len(models[k]) for k in ("standard", "economy", "premium")], counts)
            self.assertEqual(list(catalog.entries(group)), models["standard"])
        models = catalog.catalogue(rows)
        units = {model: (name, codes, kind) for kind, records in models.items()
                 for name, _, model, codes in records}
        self.assertEqual(len(units), 110)
        self.assertEqual(units["RPAS.S5ALN.KR"], ("기아 카렌스", "RP", "economy"))
        self.assertEqual(units["PSAS.S5ALN.KR"], ("기아 쏘울", "PS", "economy"))
        self.assertEqual(units["FECF.P5BLC.KR"], ("현대 넥쏘", "FE", "premium"))
        self.assertEqual(units["RJCS.P5BLC.KR"], ("기아 K9", "RJ", "premium"))
        self.assertEqual(units["YGCS.S5ALN.KR"][2], "standard")
        self.assertEqual(units["YGBS.S5ALN.KR"][2], "economy")
        stale = []
        catalog.generate(True, stale)
        self.assertFalse(stale)

    def test_invalid_label_or_mixing_models(self):
        row = {"brand": "kia", "ko": "K5", "en": "K5", "models": {"JFDS.S5ALC.KR": ["JF_PE"]}}
        for rows in ([row, row], [dict(row, brand="hyundai")], [dict(row, ko="K5\n")], [dict(row, models={})],
                     [dict(row, premium={"JFAS.S5ALN.KR": ["JF"]})],
                     [dict(row, economy={"JFAS.S5BLN.KR": ["JF"]})],
                     [dict(row, models={"JFAS.S5ALN.KR": ["JF"]}, economy={"JFAS.S5ALN.KR": ["JF"]})]):
            with self.assertRaises(ValueError):
                list(catalog.entries(rows))

    def test_lg_product_requires_unique_lg_model_ids(self):
        lg, mobis = "ADAS.S5ALN.KR", "ADBS.S5AMC.KR"
        records = [("현대 아반떼", "Hyundai Avante", unit, "AD", kind)
                   for unit, kind in ((lg, "economy"), (mobis, "standard"))]
        car = {"product": "koecn", "ko": "아반떼", "en": "Avante", "models": [lg]}
        units, lines = catalog.lg_table(records, [car])
        self.assertEqual(units, {lg})
        self.assertIn(lg, lines[-1])
        self.assertNotIn(mobis, lines[-1])
        for models in ([], [lg, lg], [mobis], ["AD"], ["UNKNOWN.S5ALN.KR"]):
            with self.subTest(models=models), self.assertRaises(ValueError):
                catalog.lg_table(records, [dict(car, models=models)])
        with self.assertRaises(ValueError):
            catalog.lg_table(records, [car, dict(car)])

    def test_model_specific_installation_labels(self):
        page = (ROOT / 'docs/index.html').read_text('utf8')
        models = page.split('<!-- gen5:start -->')[1].split('<!-- gen5:end -->')[0]
        rows = {model: (maker, row) for row in models.splitlines()
                for model, maker in re.findall(r'<code>([^<]+)</code>.*?data-maker="([^"]+)"', row)}
        self.assertEqual(Counter(maker for maker, _ in rows.values()), {'mobis': 44, 'lg': 61, 'unknown': 5})
        for mobis, lg in [('ADAS.S5AMN.KR', 'ADAS.S5ALN.KR'), ('TQAS.S5AMN.D5KR', 'TQAS.S5ALN.KR'),
                          ('AEAH.S5AMC.KR', 'AEAH.S5ALN.KR')]:
            self.assertEqual(rows[mobis][0], 'mobis')
            self.assertEqual(rows[lg][0], 'lg')
        for model, (maker, row) in rows.items():
            if maker == 'unknown':
                self.assertIn('.P5BLC.', model)
                self.assertIn('설치 미지원', row)
                self.assertIn('Unsupported', row)
            elif maker == 'lg':
                self.assertIn('data-product="koecn"', row)
                self.assertIn('SD카드(시험)', row)
                self.assertIn('SD card (test)', row)
            else:
                self.assertIn('.S5AM', model)
                self.assertIn('PC·휴대폰 설치기', row)
                self.assertIn('PC or phone installer', row)

    def test_unknown_routes_and_product_table(self):
        self.assertEqual(catalog.model_installation('ADAS.S5AMN.US', set()), catalog.UNCONFIRMED)
        self.assertEqual(catalog.model_installation('AD', set()), catalog.UNCONFIRMED)
        unassigned = catalog.model_installation('ADAS.S5ALN.KR', set())
        self.assertEqual(unassigned.maker, catalog.LG.maker)
        self.assertEqual(unassigned.method, catalog.UNCONFIRMED.method)
        self.assertEqual(vehicle_list.product_installation('new_product'), catalog.UNCONFIRMED)
        cars = json.loads((ROOT / 'docs/vehicles.json').read_text('utf8'))
        table = list(vehicle_list.rows(cars))
        self.assertEqual(Counter(row[2][1] for row in table[1:]), {'Mobis': 7, 'LG': 45})
        tm, = (row for row in table[1:] if row[1][0] == 'tm_kr')
        self.assertEqual((tm[2][1], tm[4][1]), ('Mobis', 'In development'))
        for _, product, maker, method, _ in table[1:]:
            expected = catalog.LG if product[0] == 'koecn' else catalog.MOBIS
            self.assertEqual((maker, method), expected)
        for path, target in [('docs/index.html', 'html'), ('README.md', 0), ('README_en.md', 1)]:
            self.assertIn(vehicle_list.render(table, target), (ROOT / path).read_text('utf8'))

    def test_menu_evidence_is_scoped_to_exact_units(self):
        page = (ROOT / "docs/index.html").read_text("utf8")
        items = re.findall(r'<li data-region="(\w+)" data-menu="(\w+)"><span [^<]+</span> <code>([^<]+)</code>', page)
        self.assertEqual(len(items), 110)
        self.assertEqual(len({item[2] for item in items}), 110)
        self.assertEqual({unit for _, menu, unit in items if menu == "stdgen5"},
                         {"JSNAS.S5AMC.KR", "ADBS.S5AMC.KR", "OSBS.S5AMC.KR"})
        self.assertEqual({unit for _, menu, unit in items if menu == "sorento"},
                         {"UMAS.S5ALN.KR", "UMAS.S5ALC.KR", "UMBS.S5ALC.KR", "UMCS.S5ALC.KR"})
        self.assertEqual({unit for _, menu, unit in items if menu == "stinger"}, {"CKCS.S5ALC.KR"})
        shared = {unit for _, menu, unit in items if menu == "lg"}
        self.assertEqual(len(shared), 25)
        self.assertIn("BDAS.S5ALC.KR", shared)
        self.assertIn("YPCS.S5ALC.KR", shared)
        self.assertNotIn("YGCS.S5ALN.KR", shared)
        self.assertNotIn("CKAS.S5ALC.KR", shared)
        guide = (ROOT / "docs/ENGINEERING.md").read_text("utf8")
        for menu in {item[1] for item in items}:
            self.assertIn("### " + menu, guide.lower())
        self.assertTrue(all(menu == "unconfirmed" for kind, menu, _ in items if kind == "economy"))
        self.assertTrue(all((menu == "premium") == (kind == "premium") for kind, menu, _ in items))

    def test_read_only(self):
        common = ROOT / "shared/src/io/reikop/revia/common"
        for f in common.glob("*.java"):
            self.assertNotRegex(f.read_text("utf8"),
                r"getOutputStream\(|getLatitude\(|getLongitude\(|VehicleProduct\.|Telemetry\.|TyreReader\.|UsbInstaller\.")
