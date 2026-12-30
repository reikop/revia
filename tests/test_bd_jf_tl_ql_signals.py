# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import csv
import unittest

from scripts import vehicle_signals as registry
from scripts.decode_signals import Decoder


PROFILES = {
    "k3-bd": {"2019-us": "bd4dr-us", "4d-me": "bd4dr-me", "5d-me": "bd5dr-me"},
    "k5-jf": {"2018-us": "jf-us", "2019-us": "jfpe-us", "2018-hev-us": "jfpehev-us",
              "2019-hev-us": "jfhev19-us", "2017-me": "jf-me", "2018-me": "jfpe-me",
              "2018-hev-me": "jfpehev-me"},
    "tucson-tl": {"2018": "tlfl-h-std"},
    "sportage-ql": {"2018-us": "ql-us", "2019-us": "qlpe-us", "2021-us": "ql21-us",
                    "2017-me": "ql-me", "2018-me": "qlpe-me"},
}


def table(model, name):
    path = registry.BASE / "evidence" / model / (name + ".csv")
    with path.open(encoding="utf-8-sig", newline="") as stream:
        return list(csv.DictReader(stream))


def values(message):
    return {item["key"]: item["candidate"] for item in message["fields"]}


class RegionalSignalsTest(unittest.TestCase):
    def test_distribution_scope_and_duplicate(self):
        for model, profiles in PROFILES.items():
            catalogs = table(model, "catalogs")
            if model == "tucson-tl":
                files = table(model, "files")
                self.assertEqual({r["id"] for r in files}, set(catalogs[0]["micom_tl_ids"].split()))
                self.assertTrue(all(r["manifest_sha256"] == catalogs[0]["manifest_sha256"] for r in files))
            else:
                files = table(model, "foreign")
                self.assertTrue(all(r["independent_mico"] == "0" for r in catalogs))
                self.assertEqual({r["region"] for r in files}, {"US", "ME"})
                self.assertTrue({r["manifest_sha256"] for r in files}.isdisjoint(
                    r["manifest_sha256"] for r in catalogs))
            hashes = {r["file"]: r["sha256"] for r in files if r["file"] == r["reference"]}
            self.assertEqual(set(hashes), set(profiles.values()) | ({"tlfl-h-da"} if model == "tucson-tl" else set()))
            self.assertEqual(len(hashes), len(set(hashes.values())))
            self.assertEqual([(r["file"], r["reference"]) for r in files if r["file"] != r["reference"]],
                             [("bdtmu4dr-us", "bd4dr-us")] if model == "k3-bd" else [])
            for r in files:
                self.assertEqual((r["bytes"], r["sha256"]), ("1048452", hashes[r["reference"]]))

    def test_slots_readers_and_body(self):
        totals = []
        for model in PROFILES:
            meta = {r["파일"]: r for r in table(model, "meta")}
            starts = {r["파일"]: int(r["시작"], 16) for r in table(model, "summary")}
            buffers = [r for r in table(model, "can-buffers") if r["CAN_ID"] != "미확인"]
            slots = {(r["파일"], r["슬롯"]): r for r in buffers}
            self.assertEqual(len(slots), len(buffers))
            for name, m in meta.items():
                rows = [r for r in buffers if r["파일"] == name]
                self.assertEqual(len(rows), int(m["수신"]))
                self.assertEqual(sorted(r["최소길이(B)"] for r in rows if r["CAN_ID"] == "0x111"), ["1", "8"])
                if model == "k3-bd":
                    same_id = [r for r in rows if r["CAN_ID"] == "0x080"]
                    self.assertEqual(len({r["수신RAM"] for r in same_id}), 2)
                    self.assertEqual(sorted(r["8BC7_번호"] for r in same_id), ["", "0x6C"])
                for r in rows:
                    index = int(r["슬롯"])
                    self.assertEqual(int(r["포인터표"], 16), int(m["포인터표"], 16) + 4 * index)
                    self.assertEqual(int(r["길이표"], 16), int(m["길이표"], 16) + index)
                    if r["8BC7_번호"]:
                        number = int(r["8BC7_번호"], 16)
                        self.assertEqual(int(r["8BC7_표"], 16), int(m["복사표"], 16) + 8 * number)
            readers = {}
            for r in table(model, "readers"):
                name, number = r["파일"], r["내부번호"]
                readers[name, number] = r
                slot = slots[name, r["슬롯"]]
                for key in ("CAN_ID", "최소길이(B)"):
                    self.assertEqual(r[key], slot[key])
                self.assertEqual(int(r["함수표"], 16), starts[name] + int(number, 16) * 8)
                if "순차 복사" not in r["추출위치"]:
                    registry.check_position(r["추출위치"], r["최소길이(B)"])
            for r in table(model, "body"):
                if r["내부번호"]:
                    source = readers[r["파일"], r["내부번호"]]
                    self.assertEqual((r["CAN_ID"], r["슬롯"], r["CAN_위치"]),
                                     (source["CAN_ID"], source["슬롯"], source["추출위치"]))
            totals.append((len(meta), len(slots), len(readers)))
        self.assertEqual(tuple(map(sum, zip(*totals))), (17, 1997, 5885))

    def test_profile_routes_and_offline_decode(self):
        cars = {c["id"]: c for c in registry.read_data()[0]}
        rpm = bytes.fromhex("00 00 a0 0f 00 00 00 00")
        for model, profiles in PROFILES.items():
            buffers = table(model, "can-buffers")
            for suffix, name in profiles.items():
                uid = model + "-" + suffix
                with self.subTest(profile=uid):
                    car = cars[uid]
                    self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in car["rows"]))
                    decoder = Decoder(car)
                    for file in ([name, "tlfl-h-da"] if model == "tucson-tl" else [name]):
                        routes = {int(r["8BC7_번호"], 16): (int(r["CAN_ID"], 16), int(r["최소길이(B)"]))
                                  for r in buffers if r["파일"] == file and r["8BC7_번호"] and r["CAN_ID"] != "미확인"}
                        if model == "k3-bd":
                            routes[0x37] = (None, 8)
                        self.assertEqual(decoder.route, routes)
                    with self.assertRaises(ValueError):
                        decoder.record(0xff, rpm)
                    if model == "k3-bd":
                        self.assertEqual(decoder.record(0x37, rpm), dict(number="0x37", address=None, fields=[]))
                        with self.assertRaises(ValueError):
                            decoder.record(0x37, rpm[:-1])
                    if "hev" in suffix:
                        self.assertEqual(len(decoder.route), 40)
                        self.assertEqual(decoder.route[0x07], (0x316, 8))
                        self.assertEqual(decoder.route[0x20][0], 0x380)
                    elif len(decoder.route) == 120:
                        self.assertEqual(values(decoder.record(0x20, rpm))["rpm"], 1000)
                        self.assertEqual(values(decoder.record(0x10, bytes([0, 121, 0, 0])))["speed"], 60.5)
                        self.assertEqual(values(decoder.record(0x11, (123456).to_bytes(4, "little")))["odo"], 12345.6)
                        with self.assertRaises(ValueError):
                            decoder.record(0x10, rpm)
