# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import csv
import unittest

from scripts import vehicle_signals as registry
from scripts.decode_signals import Decoder


def table(name):
    path = registry.BASE / "evidence/starex-tq" / (name + ".csv")
    with path.open(encoding="utf-8-sig", newline="") as stream:
        return list(csv.DictReader(stream))


class StarexSignalTest(unittest.TestCase):
    def test_shared_files_and_compact_catalogs(self):
        files, catalogs = table("files"), table("catalogs")
        hashes = {r["file"]: r["sha256"] for r in files if r["file"] == r["reference"]}
        self.assertEqual((len(files), len(hashes), len(set(hashes.values()))), (10, 6, 6))
        for r in files:
            self.assertEqual(r["sha256"], hashes[r["reference"]])
        self.assertEqual(sorted(int(c["micom_tq"]) for c in catalogs), [0, 0, 2, 2, 8, 8, 8, 8])
        for c in catalogs:
            self.assertEqual(set(c["micom_tq_ids"].split()),
                             {r["id"] for r in files if r["manifest_sha256"] == c["manifest_sha256"]})

    def test_slots_and_field_reads(self):
        buffers, readers, body = table("can-buffers"), table("readers"), table("body")
        self.assertEqual((len(buffers), len(readers), len(body)), (300, 486, 102))
        self.assertFalse(any(r["8BC7_번호"] or r["8BC7_표"] for r in buffers))
        for name in {r["reference"] for r in table("files")}:
            with self.subTest(file=name):
                slots = {r["슬롯"]: (r["CAN_ID"], r["최소길이(B)"]) for r in buffers if r["파일"] == name}
                self.assertEqual({s: v for s, v in slots.items() if v[0] in ("0x111", "0x112")}, {
                    "6": ("0x112", "5"), "44": ("0x112", "8"), "7": ("0x111", "1"), "45": ("0x111", "8")})
                reads = {r["내부번호"]: r for r in readers if r["파일"] == name}
                self.assertEqual(len(reads), 81)
                for r in reads.values():
                    self.assertEqual(slots[r["슬롯"]], (r["CAN_ID"], r["최소길이(B)"]))
                addresses = {"0x316", "0x4F1", "0x5B0", "0x386"}
                self.assertEqual({(r["CAN_ID"], r["추출위치"]) for r in reads.values() if r["CAN_ID"] in addresses},
                                 {("0x316", "B7"), ("0x4F1", "B3[7]"), ("0x5B0", "B3[7]"), ("0x386", "B7[5:0]+B6")})
                b2, = [r for r in body if r["파일"] == name and r["C40C_위치"] == "B2"]
                source = reads[b2["내부번호"]]
                self.assertEqual((b2["CAN_ID"], b2["CAN_위치"]), ("0x168", "B2[2]"))
                self.assertEqual((source["CAN_ID"], source["추출위치"]), ("0x168", "B2[2]"))

    def test_offline_wheel_candidate_only(self):
        cars = [c for c in registry.read_data()[0] if c["id"].startswith("starex-tq-")]
        self.assertEqual(len(cars), 4)
        for car in cars:
            with self.subTest(profile=car["id"]):
                decoder = Decoder(car)
                self.assertFalse(decoder.route)
                self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in car["rows"]))
                self.assertFalse({"rpm", "speed", "odo"} & {r["key"] for r in car["rows"]})
                wheel, = [r for r in car["rows"] if r["key"] == "wheel_rr"]
                self.assertEqual((wheel["address"], wheel["position"], wheel["formula"]),
                                 ("0x386", "B7[5:0]+B6", "x × 0.03125"))
                payload = bytes.fromhex("00 00 00 00 00 00 90 c7")
                result, = decoder.message(0x386, payload)["fields"]
                self.assertEqual((result["key"], result["raw"], result["candidate"]), ("wheel_rr", 1936, 60.5))
                with self.assertRaises(ValueError):
                    decoder.message(0x386, payload[:-1])
