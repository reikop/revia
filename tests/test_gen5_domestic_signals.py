# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
from collections import Counter
import csv
import unittest

from scripts import vehicle_signals as registry
from scripts.decode_signals import Decoder


MODELS = ("venue-qx", "ioniq-ae", "accent-rb", "veloster-js", "i30-pd", "maxcruz-nc", "i40-vf")
CATALOG_ONLY = ("ray-tam", "niro-de", "stonic-yb", "k9-rj", "mohave-hm",
                "stinger-ck", "soul-ps", "carens-rp", "nexo-fe")
UNKNOWN = {"aeev-h": 0x20, "aehev-h": 0x23, "jsn-h": 0x3B}
RPM = bytes.fromhex("00 00 a0 0f 00 00 00 00")


def table(model, name):
    path = registry.BASE / "evidence" / model / (name + ".csv")
    with path.open(encoding="utf-8-sig", newline="") as stream:
        return list(csv.DictReader(stream))


def values(message):
    return {field["key"]: field["candidate"] for field in message["fields"]}


class DomesticSignalTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cars = registry.read_data()[0]
        cls.profiles = {m: [c for c in cars if c.get("evidence") == f"evidence/{m}/README.md"]
                        for m in MODELS + CATALOG_ONLY + ("sonata-lf-hybrid",)}

    def test_sonata_hybrid(self):
        model = "sonata-lf-hybrid"
        hashes = {r["file"]: r["sha256"] for r in table(model, "files")}
        self.assertEqual((len(hashes), len(set(hashes.values()))), (6, 5))
        self.assertEqual(hashes["lfflhev-m-std"], hashes["lfflhev-h-std"])
        self.assertNotEqual(hashes["lfflhev-m-da"], hashes["lfflhev-h-da"])
        cars = self.profiles[model]
        self.assertEqual({c["id"] for c in cars}, {model + "-" + suffix
                         for suffix in ("hev", "hev-bluelink", "phev")})
        for decoder in map(Decoder, cars):
            self.assertEqual(set(decoder.route), set(range(40)))
            self.assertEqual(decoder.route[7], (0x316, 8))
            self.assertEqual(decoder.route[4], (0x541, 8))
            self.assertEqual(values(decoder.record(7, RPM))["rpm"], 1000)
            self.assertFalse({0x4F1, 0x5B0}.intersection(a for a, _ in decoder.route.values()))

    def test_distribution_scope(self):
        catalogs = [r for model in CATALOG_ONLY for r in table(model, "catalogs")]
        self.assertEqual(len(catalogs), 25)
        self.assertTrue(all(r.get("independent_mico", r.get("micom_model")) == "0" for r in catalogs))
        self.assertFalse(any(self.profiles[m] for m in CATALOG_ONLY))
        hashes, aliases = [], Counter()
        for model in MODELS:
            files = table(model, "files")
            originals = {r["file"]: r["sha256"] for r in files if r["file"] == r["reference"]}
            self.assertEqual(set(originals), {r["파일"] for r in table(model, "meta")})
            hashes.extend(originals.values())
            for r in files:
                self.assertEqual((r["bytes"], r["sha256"]), ("1048452", originals[r["reference"]]))
                if r["file"] != r["reference"]:
                    aliases[model] += 1
                    self.assertEqual(r["reference"], r["file"].replace("-m-", "-h-"))
            for c in table(model, "catalogs"):
                ids = {r["id"] for r in files if r["manifest_sha256"] == c["manifest_sha256"]}
                self.assertEqual(ids, set(c["micom_model_ids"].split()))
        self.assertEqual(aliases, {"i30-pd": 2, "i40-vf": 4})
        self.assertEqual((len(hashes), len(set(hashes))), (32, 32))

    def test_reader_and_handler_sources(self):
        totals = Counter()
        for model in MODELS:
            slots = {(r["파일"], r["슬롯"]): r for r in table(model, "can-buffers") if r["CAN_ID"] != "미확인"}
            starts = {r["파일"]: int(r["시작"], 16) for r in table(model, "summary")}
            reads = {}
            for r in table(model, "readers"):
                name, number = r["파일"], r["내부번호"]
                reads[name, number] = r
                slot = slots[name, r["슬롯"]]
                for key in ("CAN_ID", "최소길이(B)"):
                    self.assertEqual(r[key], slot[key])
                self.assertEqual(int(r["함수표"], 16), starts[name] + 8 * int(number, 16))
                if "순차 복사" not in r["추출위치"]:
                    registry.check_position(r["추출위치"], r["최소길이(B)"])
            for source, position in (("handler", "추출위치"), ("body", "CAN_위치")):
                rows = table(model, source)
                totals[source] += len(rows)
                for r in rows:
                    if r["내부번호"]:
                        reader = reads[r["파일"], r["내부번호"]]
                        self.assertEqual((r["CAN_ID"], r["슬롯"], r[position]),
                                         (reader["CAN_ID"], reader["슬롯"], reader["추출위치"]))
            totals.update(slots=len(slots), readers=len(reads))
        self.assertEqual(totals, dict(slots=2306, readers=9238, handler=983, body=544))

    def test_copy_routes_and_unknown_records(self):
        copies = 0
        for model in MODELS:
            buffers = table(model, "can-buffers")
            routes = {}
            for m in table(model, "meta"):
                name = m["파일"]
                profile = name.rsplit("-", 1)[0]
                route = {int(r["8BC7_번호"], 16): (int(r["CAN_ID"], 16), int(r["최소길이(B)"]))
                         for r in buffers if r["파일"] == name and r["8BC7_번호"] and r["CAN_ID"] != "미확인"}
                if profile in UNKNOWN:
                    self.assertNotIn(UNKNOWN[profile], route)
                    route[UNKNOWN[profile]] = (None, 8)
                self.assertEqual(set(route), set(range(int(m["복사수"]))))
                # JSN keeps distinct STDGEN5 and DAUDIOPLUS profiles.
                key = name if profile == "jsn-h" else profile
                self.assertEqual(routes.setdefault(key, route), route)
                copies += bool(route)
            expected = Counter(tuple(sorted(route.items())) for route in routes.values())
            actual = Counter()
            for car in self.profiles[model]:
                decoder = Decoder(car)
                actual[tuple(sorted(decoder.route.items()))] += 1
                self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in car["rows"]))
                for n, (address, size) in decoder.route.items():
                    if address is None:
                        self.assertEqual(decoder.record(n, RPM), dict(number=f"0x{n:02X}", address=None, fields=[]))
                        with self.assertRaises(ValueError):
                            decoder.record(n, RPM[:size - 1])
            self.assertEqual(actual, expected, model)
        self.assertEqual(copies, 22)

    def test_ioniq_drivetrains(self):
        variants = {len(d.route): d for d in map(Decoder, self.profiles["ioniq-ae"])}
        ev, hev, phev = variants[40], variants[38], variants[39]
        self.assertEqual(ev.route[0x20], (None, 8))
        self.assertEqual(hev.route[0x23], (None, 8))
        self.assertEqual((phev.route[0x20], phev.route[0x23]), ((0x507, 4), (0x100, 8)))
        self.assertNotIn("rpm", values(ev.record(9, RPM)))
        with self.assertRaises(ValueError):
            ev.message(0x316, RPM)
        for decoder in (hev, phev):
            self.assertEqual(values(decoder.record(9, RPM))["rpm"], 1000)
        with self.assertRaises(ValueError):
            phev.record(0x20, RPM)

    def test_combustion_candidates(self):
        pd, = map(Decoder, self.profiles["i30-pd"])
        self.assertEqual(values(pd.record(8, RPM))["rpm"], 1000)
        self.assertEqual(values(pd.record(2, bytes([0, 121, 0, 0])))["speed"], 60.5)
        self.assertEqual(values(pd.record(3, (123456).to_bytes(4, "little")))["odo"], 12345.6)
        for car in self.profiles["accent-rb"]:
            wheels = Decoder(car).message(0x386, bytes.fromhex("00 00 00 00 00 00 90 c7"))
            self.assertEqual(values(wheels), {"wheel_rr": 60.5})
        for decoder in map(Decoder, self.profiles["maxcruz-nc"]):
            self.assertEqual(values(decoder.message(0x316, RPM))["rpm"], 1000)
