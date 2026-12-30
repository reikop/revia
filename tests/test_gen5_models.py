# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import importlib.util
import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location("gen5_list", ROOT / "scripts/gen5_list.py")
catalog = importlib.util.module_from_spec(spec)
spec.loader.exec_module(catalog)


class ModelTest(unittest.TestCase):
    def test_catalog(self):
        rows = json.loads((ROOT / "docs/gen5.json").read_text("utf8"))
        for brand, families, models in (("hyundai", 14, 44), ("kia", 12, 39)):
            group = [row for row in rows if row["brand"] == brand]
            self.assertEqual(len(set(row["ko"] for row in group)), families)
            self.assertEqual(len(list(catalog.entries(group))), models)
        stale = []
        catalog.generate(True, stale)
        self.assertFalse(stale)

    def test_invalid_label_or_mixing_models(self):
        row = {"brand": "kia", "ko": "K5", "en": "K5", "models": {"JFDS.S5ALC.KR": ["JF_PE"]}}
        for rows in ([row, row], [dict(row, brand="hyundai")], [dict(row, ko="K5\n")], [dict(row, models={})]):
            with self.assertRaises(ValueError):
                list(catalog.entries(rows))

    def test_read_only(self):
        common = ROOT / "shared/src/io/reikop/revia/common"
        for f in common.glob("*.java"):
            self.assertNotRegex(f.read_text("utf8"),
                r"getOutputStream\(|getLatitude\(|getLongitude\(|VehicleProduct\.|Telemetry\.|TyreReader\.|UsbInstaller\.")
