# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import csv
import unittest

from scripts import vehicle_signals as registry
from scripts.decode_signals import Decoder


KONA = registry.BASE / "evidence/kona-os"


def table(name, folder=KONA):
    with (folder / (name + ".csv")).open(encoding="utf-8-sig", newline="") as stream:
        return list(csv.DictReader(stream))


def values(message):
    return {item["key"]: item["candidate"] for item in message["fields"]}


class KonaSignalsTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cars = {c["id"]: c for c in registry.read_data()[0] if c["id"].startswith("kona-")}
        cls.decoders = {uid: Decoder(c) for uid, c in cls.cars.items()}

    def test_distribution_and_reuse(self):
        files = table("files")
        units = table("gen5-kr", registry.BASE)
        self.assertEqual({(f["model"], f["version"]) for f in files},
                         {(u["unit"], u["version"]) for u in units if u["record"] == "evidence/kona-os/README.md"})
        hashes = {r["variant"]: r["sha256"] for r in table("micom-hashes", registry.BASE)
                  if r["evidence"] == "kona-os" and r["scope"] == "standalone"}
        self.assertEqual((len(files), len(hashes), len(set(hashes.values()))), (11, 10, 10))
        self.assertEqual([(f["file"], f["reference"]) for f in files if f["file"] != f["reference"]],
                         [("osse-h-da", "os19-h-std")])
        for f in files:
            self.assertEqual((f["bytes"], f["sha256"]), ("1048452", hashes[f["reference"]]))
        self.assertEqual(self.cars["kona-osse"]["hscan"], self.cars["kona-os19-bluelink"]["hscan"])

    def test_buffers_readers_and_body_messages(self):
        buffers = [row for path in KONA.glob("*-buffers.csv") for row in table(path.stem)]
        slots = {(r["파일"], r["슬롯"]): r for r in buffers}
        self.assertEqual((len(buffers), len(slots), sum(bool(r["8BC7_번호"]) for r in buffers)), (784, 784, 340))
        for name in ("os-h-std", "os-h-da", "os19-h-std", "os19-h-da"):
            self.assertEqual({(r["최소길이(B)"], r["8BC7_번호"]) for r in buffers
                              if r["파일"] == name and r["CAN_ID"] == "0x111"}, {("1", ""), ("8", "0x1C")})
        starts = {r["파일"]: int(r["시작"], 16) for r in table("summary")}
        readers = {}
        for r in table("readers"):
            file = r["파일"]
            readers[file, r["내부번호"]] = r
            slot = slots[file, r["슬롯"]]
            self.assertEqual(int(r["함수표"], 16), starts[file] + 8 * int(r["내부번호"], 16))
            for key in ("CAN_ID", "최소길이(B)"):
                self.assertEqual(r[key], slot[key])
            if r["반환크기(B)"] != "8":
                registry.check_position(r["추출위치"], r["최소길이(B)"])
        self.assertEqual(len(readers), 4356)
        for r in table("body"):
            if r["내부번호"]:
                source = readers[r["파일"], r["내부번호"]]
                self.assertEqual((r["CAN_ID"], r["슬롯"], r["CAN_위치"]),
                                 (source["CAN_ID"], source["슬롯"], source["추출위치"]))
        for r in table("focus"):
            source = slots[r["기준"], r["슬롯"]]
            self.assertEqual((r["CAN_ID"], r["수신RAM"], r["원문번호"], r["복사표"]),
                             (source["CAN_ID"], source["수신RAM"], source["8BC7_번호"], source["8BC7_표"]))
            if r["내부번호"]:
                direct = readers[r["기준"], r["내부번호"]]
                self.assertEqual((r["첫읽기"], r["필드"]), (direct["첫읽기"], direct["공통DBC_위치폭일치"]))
            else:
                self.assertTrue(r["원문번호"] and not r["첫읽기"])
        for file in ("osev-h-std", "osev-h-da"):
            self.assertEqual([(r["CAN_ID"], r["추출위치"]) for r in readers.values()
                              if r["파일"] == file and r["CAN_ID"] in ("0x4F1", "0x5B0")],
                             [("0x5B0", "B3[7]"), ("0x4F1", "B3[7]")])

    def test_record_numbers_are_profile_specific(self):
        self.assertEqual(len(self.cars), 7)
        payload = bytes.fromhex("00 00 a0 0f 00 00 3c 00")
        for uid, decoder in self.decoders.items():
            with self.subTest(uid=uid):
                rows = self.cars[uid]["rows"]
                self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in rows))
                if uid.startswith("kona-osev-"):
                    result = decoder.record(0x0B, payload)
                    self.assertEqual((result["address"], result["fields"]), ("0x5F6", []))
                    self.assertFalse(any(r["key"] == "rpm" for r in rows))
                    continue
                self.assertFalse(any(r["key"] == "odo" for r in rows))
                direct = values(decoder.message(0x316, payload))
                self.assertEqual((direct["rpm"], direct["speed"]), (1000, 60))
                if uid.endswith("-standard"):
                    self.assertFalse(decoder.route)
                    with self.assertRaises(ValueError):
                        decoder.record(0x0B, payload)
                else:
                    self.assertEqual(len(decoder.route), 35)
                    self.assertEqual(values(decoder.record(0x0B, payload)), direct)
                    with self.assertRaises(ValueError):
                        decoder.record(0x1C, b"\0")

    def test_ev_copy_table_and_cluster_units(self):
        std, da = self.decoders["kona-osev-std"], self.decoders["kona-osev-da"]
        self.assertEqual((len(std.route), len(da.route)), (118, 82))
        self.assertEqual(da.route, {i: std.route[i] for i in range(82)})
        with self.assertRaises(ValueError):
            da.record(82, bytes(std.route[82][1]))
        for decoder in (std, da):
            for bit, unit in ((0, "km/h"), (2, "mph")):
                msg = decoder.record(0x2B, bytes([0, 121, bit, 0]))
                speed = next(f for f in msg["fields"] if f["key"] == "speed")
                self.assertEqual((speed["candidate"], speed["unit"]), (60.5, unit))
            self.assertEqual(values(decoder.record(0x2C, (123456).to_bytes(4, "little")))["odo"], 12345.6)
            self.assertIsNone(values(decoder.record(0x2C, bytes.fromhex("ff ff ff 00")))["odo"])
            with self.assertRaises(ValueError):
                decoder.record(0x2C, bytes(3))


class K7CatalogTest(unittest.TestCase):
    def test_only_the_two_standard_packages_share_the_listing(self):
        rows = table("catalogs", registry.BASE / "evidence/k7-yg")
        self.assertEqual(len(rows), 9)
        self.assertTrue(all(r["independent_mico"] == "0" for r in rows))
        old, new = [next(r for r in rows if r["package"] == p) for p in ("K7_2018", "K7_2019")]
        self.assertNotEqual(old["manifest_sha256"], new["manifest_sha256"])
        self.assertEqual({r["package"] for r in rows if r["rows_sha256"] == old["rows_sha256"]},
                         {"K7_2018", "K7_2019"})
        for r in (old, new):
            self.assertEqual((r["rows"], r["upgrade_id"], r["upgrade_bytes"], r["upgrade_crc32"]),
                             ("355", "345949", "1206704697", "98926A70"))
