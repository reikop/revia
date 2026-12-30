# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import csv
from functools import reduce
from operator import xor
from pathlib import Path
import tempfile
import unittest
import zlib

from scripts import decode_signals as signals
from scripts import vehicle_signals


def frame(*records):
    raw = bytearray(signals.HEADER + len(records).to_bytes(2, 'little'))
    for number, data in records:
        raw.extend([number, len(data)])
        raw.extend(data)
    raw.extend(bytes(263 - len(raw)))
    raw.append(reduce(xor, raw))
    return raw


def values(message):
    return {k["key"]: k.get("candidate") for k in message["fields"]}


class SignalDecodingTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cars = vehicle_signals.read_data()[0]
        cls.by_id = {c["id"]: signals.Decoder(c) for c in cars}

    def test_cross_model_mapping(self):
        for ig, um, count in (("grandeur-ig-bluelink", "sorento-um-2019-na", 35),
                              ("grandeur-ig19-bluelink", "sorento-um-2020-na", 125)):
            self.assertEqual(self.by_id[ig].route, self.by_id[um].route)
            self.assertEqual(len(self.by_id[um].route), count)
        data = bytes.fromhex("00 00 a0 0f 00 00 00 00")
        for model, number in (("grandeur-ig-bluelink", 11), ("sorento-um-2019-na", 11),
                              ("avante-ad-2017", 8), ("carnival-yp-pe-na", 8),
                              ("avante-adpe-2019", 32), ("grandeur-ig19-bluelink", 32),
                              ("sorento-um-2020-na", 32)):
            self.assertEqual(values(self.by_id[model].record(number, data))["rpm"], 1000)
        for name in ("grandeur-ig-standard", "grandeur-ig19-standard", "sorento-um",
                     "k7-standard-2019", "sorento-um-2017-mes", "sorento-um-2018-mes"):
            with self.assertRaises(ValueError):
                self.by_id[name].record(32, data)
        ad = self.by_id["avante-ad-2017"]
        self.assertEqual(ad.route[32], (0x593, 6))
        with self.assertRaises(ValueError):
            ad.record(32, data)
        # Same number AND length. Deciding by either alone would corrupt RPM.
        old = self.by_id["grandeur-ig-bluelink"].record(32, data)
        self.assertEqual(old["address"], "0x569")
        self.assertNotIn("rpm", values(old))

    def test_acc_change_and_periodic_codes(self):
        for name in ("grandeur-ig-standard", "sorento-um-2019-na", "sorento-um-2020-na"):
            d = self.by_id[name]
            for addr, size, off, on in ((0x8133, 1, 1, 2), (0x813d, 25, 0, 1)):
                for raw, value in ((off, False), (on, True), (255, None)):
                    message = d.message(addr, bytes([raw]) + bytes(size-1), "마이컴")
                    acc = [f["acc_on"] for f in message["fields"] if f["key"] == "acc"]
                    self.assertEqual(acc, [value])

    def test_length_units_and_missing_values(self):
        d = self.by_id["sorento-um-2020-na"]
        self.assertEqual(values(d.record(17, bytes.fromhex("40e20100")))["odo"], 12345.6)
        self.assertIsNone(values(d.record(17, bytes.fromhex("ffffff00")))["odo"])
        self.assertIsNone(values(d.record(32, bytes.fromhex("0000ffff00000000")))["rpm"])
        self.assertEqual(values(d.record(9, bytes.fromhex("0200000000100000")))["starter_relay"], 1)
        self.assertEqual(values(d.record(20, bytes.fromhex("0010000000000000")))["selector"], "D")
        steering = d.message(0x2b0, bytes.fromhex("9cff000000"))
        self.assertEqual(values(steering)["steer"], -10)
        for bit, unit in ((0, "km/h"), (2, "mph")):
            speed = d.record(16, bytes([0, 120, bit, 0]))
            self.assertEqual(values(speed)["speed"], 60)
            self.assertEqual(next(f["unit"] for f in speed["fields"] if f["key"] == "speed"), unit)
        with self.assertRaises(ValueError):
            d.message(0x112, bytes(4))
        with self.assertRaises(ValueError):
            d.record(256, bytes(8))

    def test_all_defined_fields_and_slots(self):
        for d in self.by_id.values():
            for (kind, can_id, size), fields in d.fields.items():
                item = d.message(can_id, bytes(size), kind)
                self.assertEqual(len(item["fields"]), len(fields))
                for row, parts in fields:
                    for index, low, width in parts:
                        data = bytearray(size)
                        data[index] = 1 << low
                        self.assertNotEqual(signals.extract(data, parts), 0, row["field"])
            for number, (can_id, length) in d.route.items():
                record = d.record(number, bytes(length))
                if can_id is None:
                    self.assertIsNone(record["address"])
                    self.assertEqual(record["fields"], [])
                else:
                    self.assertEqual(int(record["address"], 16), can_id)

    def test_known_copy_without_can_id_preserves_the_rest_of_the_frame(self):
        bd = self.by_id["k3-bd-2019-us"]
        trip = (0x11, bytes.fromhex("40 e2 01 00"))
        data = frame((0x37, bytes(8)), trip)
        unknown, odo = bd.frame(data)
        self.assertEqual(unknown, dict(number="0x37", address=None, fields=[]))
        self.assertEqual(values(odo)["odo"], 12345.6)
        self.assertEqual(self.by_id["tucson-tl-2018"].frame(data)[0]["address"], "0x5D2")
        for invalid in [(0x37, bytes(7)), (0xff, bytes(8))]:
            with self.assertRaises(ValueError):
                bd.frame(frame(trip, invalid))

    def test_lg_raw_is_not_can(self):
        lg = self.by_id["k7-standard-2019"]
        data = bytes.fromhex("00000000a00f00000000")
        row = next(r for r in lg.message(0x8812, data, "LG IVI")["fields"] if r["key"] == "rpm")
        self.assertEqual(row["raw"], 4000)
        self.assertNotIn("candidate", row)
        with self.assertRaises(ValueError):
            lg.message(0x316, data[:8])
        with self.assertRaises(ValueError):
            self.by_id["k7-economy-2017"].message(0x8812, data, "LG IVI")

    def test_complete_frame_and_report(self):
        d = self.by_id["sorento-um-2020-na"]
        data = frame((17, bytes(4)), (17, bytes([5, 0, 0, 0])))
        self.assertEqual([values(item)["odo"] for item in d.frame(data)], [0, 0.5])
        for index in (0, 8, 9, 10, 18, 262, 263):
            bad = data.copy()
            bad[index] ^= 1
            if index != 263:
                bad[263] ^= 1
            with self.assertRaises(ValueError, msg=str(index)):
                d.frame(bad)
        with self.assertRaises(ValueError):
            d.frame(frame((17, bytes(4)), (16, bytes(8))))
        report = ("VNDIAG1 HSCAN2\nid example\nproduct test\nmodel test\nyear 2020\ngroups stop low cruise rise fall\n"
                  "columns interval group ms oem_speed_raw speed_age_ms c7_hex\ncoverage 1 1 1 1\n"
                  "0 0 14 0 0 " + data.hex() + "\n").encode()
        compressor = zlib.compressobj(wbits=-15)
        packed = compressor.compress(report) + compressor.flush()
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "capture"
            for body in (report, packed):
                path.write_bytes(body)
                self.assertEqual(list(signals.report_frames(path)), [(0, 14, data)])
            for body in (packed[:-1], packed + b"junk", b"VNDIAG1 HSCAN2\n"):
                path.write_bytes(body)
                with self.assertRaises(ValueError):
                    list(signals.report_frames(path))

    def test_sorento_evidence(self):
        car = next(c for c in vehicle_signals.domestic_priority() if c["model"] == "쏘렌토")
        self.assertEqual(len(car["units"]), 4)
        self.assertTrue(all("마이컴 미확인" in u["state"] and u["record"] == "evidence/sorento-um/README.md"
                            for u in car["units"]))
        self.assertFalse(self.by_id["sorento-um"].fields)
        root = signals.BASE / "evidence" / "sorento-um"
        for name, count, reads, ptr, table, copy in (
                ("2019-na", 74, 248, 0xc649c, 0xc4680, 0xba1ac),
                ("2020-na", 160, 328, 0xc9994, 0xc7210, 0xbc218),
                ("2017-mes", 74, 248, 0xc5708, 0xc38ec, None),
                ("2018-mes", 74, 234, 0xc565c, 0xc388c, None)):
            def rows(category):
                with (root / f"{name}-{category}.csv").open(encoding="utf-8-sig") as f:
                    return list(csv.DictReader(f))
            buffers, readers, body = map(rows, ("buffers", "readers", "body"))
            slots = {r["슬롯"]: r for r in buffers}
            self.assertEqual((len(slots), len(readers), len(body)), (count, reads, 18))
            for slot, row in slots.items():
                self.assertEqual(int(row["포인터표"], 16), ptr + 4 * int(slot))
                if row["8BC7_번호"]:
                    self.assertIsNotNone(copy)
                    self.assertEqual(int(row["8BC7_표"], 16), copy + 8 * int(row["8BC7_번호"], 16))
            for i, row in enumerate(readers):
                self.assertEqual(row["CAN_ID"], slots[row["슬롯"]]["CAN_ID"])
                self.assertEqual(row["길이"], slots[row["슬롯"]]["최소길이(B)"])
                self.assertEqual(int(row["내부번호"], 16), i)
                self.assertEqual(int(row["함수표"], 16), table + 8 * i)
                vehicle_signals.check_position(row["추출위치"], row["길이"])
            for i, row in enumerate(body):
                self.assertEqual(row["위치"], f"B{i}")
                if i == 14:
                    self.assertEqual(row["추출위치"], "상수 0")
                else:
                    source = readers[int(row["내부번호"], 16)]
                    for key in ("CAN_ID", "슬롯", "추출위치"):
                        self.assertEqual(row[key], source[key])
