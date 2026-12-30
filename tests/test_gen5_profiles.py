# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import copy
import json
import unittest
from collections import Counter
from scripts import gen5_profiles as profiles


class Gen5ProfilesTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cars = {c["id"]: c for c in profiles.read_data()[0]}

    def test_generated_profile_and_guide(self):
        self.assertEqual(profiles.generated(), profiles.TARGET.read_text(encoding="utf-8"))
        self.assertEqual(profiles.guide(), profiles.GUIDE.read_text(encoding="utf-8"))
        english = json.loads((profiles.ROOT / "translations/en.json").read_text(encoding="utf-8"))
        for model, _, _ in profiles.GROUPS:
            if not model.isascii():
                self.assertIn(model, english)

    def test_opt_in_scope(self):
        groups = profiles.GROUPS
        ids = [key for _, _, keys in groups for key in keys.split()]
        self.assertEqual((len(groups), len(ids), len(set(ids))), (29, 39, 39))
        self.assertEqual({key for key, c in self.cars.items() if c.get("hscan")} - set(ids),
                         {"veloster-js-n-std", "veloster-js-n-da"})
        domestic = [key for _, label, keys in groups if ".KR" in label for key in keys.split()]
        self.assertEqual(len(domestic), 25)
        self.assertFalse(any(k.endswith(("-us", "-na", "-me")) for k in domestic))
        self.assertEqual(Counter(a for k in domestic for a in profiles.layout(self.cars[k])[1].values()),
                         {0x316:22, 0x541:20, 0x4f1:10, 0x5b0:10, 0x386:6, 0x220:19, 0x2b0:19,
                          0x112:12, 0x329:22, 0x549:16, 0x52a:5, 0x044:4, 0x130:4})
        speed = {k for k in ids if {0x316, 0x4f1, 0x112}.intersection(profiles.layout(self.cars[k])[1].values())}
        self.assertEqual(set(ids) - speed, {"ioniq-ae-ev"})

    def test_missing_status_bits_and_units_do_not_enable_readings(self):
        for key, address in (("battery_error", 0x549), ("battery_invalid", 0x549), ("pedal", 0x329),
                             ("speed", 0x112), ("ambient", 0x044), ("selector", 0x52a), ("yaw_rate", 0x130)):
            with self.subTest(key=key):
                car = copy.deepcopy(self.cars["tucson-tl-2018"])
                self.assertIn(address, profiles.layout(car)[1].values())
                for row in car["rows"]:
                    if row["key"] == key and row["address"] == f"0x{address:03X}":
                        row["unit"] = "unknown"
                self.assertNotIn(address, profiles.layout(car)[1].values())

    def test_unconfirmed_fields_are_omitted(self):
        def fields(key):
            return profiles.layout(self.cars[key])[1]
        self.assertNotIn(0x37, fields("k3-bd-2019-us"))
        self.assertNotIn(0x2b0, fields("k3-bd-2019-us").values())
        self.assertNotIn(0x4f1, fields("i40-vf-2017").values())
        self.assertNotIn(0x4f1, fields("carnival-yp-pe-na").values())
        self.assertNotIn(0x316, fields("ioniq-ae-ev").values())
        self.assertEqual(fields("ioniq-ae-hev")[9], 0x316)
        self.assertEqual(fields("i30-pd")[2], 0x4f1)
        car = copy.deepcopy(self.cars["i30-pd"])
        for row in car["rows"]:
            if row["key"] == "speed_unit":
                row["formula"] = "x"
        self.assertNotIn(0x4f1, profiles.layout(car)[1].values())

    def test_conditional_copy_slots(self):
        for key, slot in (("i30-pd", 0x22), ("kona-osev-std", 0x4a), ("kona-osev-da", 0x4a),
                          ("i40-vf-2018", 0x22), ("maxcruz-nc-2018-bluelink", 0x1e),
                          ("venue-qx-bluelink", 0x77), ("ioniq-ae-ev", 0x27)):
            self.assertEqual(profiles.auxiliary(self.cars[key]), slot)
