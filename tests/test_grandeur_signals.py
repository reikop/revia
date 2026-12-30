# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import csv
import unittest

from scripts import vehicle_signals as registry


def table(model, name):
    with (registry.BASE / "evidence" / model / (name + ".csv")).open(encoding="utf-8-sig") as f:
        return list(csv.DictReader(f))


class GrandeurSignalTest(unittest.TestCase):
    def test_source_coverage(self):
        cars = {c["id"]: c["rows"] for c in registry.read_data()[0]}
        for model, ncan, nraw, nread, count_location in [
            ("grandeur-ig-standard", 92, 0, 7, None),
            ("grandeur-ig-bluelink", 108, 82, 7, "0x048506"),
            ("grandeur-ig19-standard", 94, 0, 13, None),
            ("grandeur-ig19-bluelink", 111, 111, 13, "0x048550"),
        ]:
            with self.subTest(model=model):
                rows = cars[model]
                self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in rows))
                can = [r for r in rows if r["kind"] == "CAN 후보"]
                self.assertEqual(len(can), ncan)
                self.assertEqual(sum("0x8BC7 하위" in r["detail"] for r in can), nraw)
                self.assertEqual(sum("내부 0x" in r["detail"] for r in can), nread)
                self.assertEqual([r["position"] for r in can if r["key"] == "starter_relay"], ["B5[4]"])
                self.assertEqual([r["address"] for r in can if r["key"] == "rpm"], ["0x316"] if nraw else [])
                self.assertFalse(any(r["address"] == "0x366" for r in can))
                self.assertEqual([r["micom"] for r in rows if r["address"] == "0x8BC7"],
                                 [count_location] * 2 if nraw else [])
                for file in ("STDGEN5", "DAUDIOPLUS" if nraw else "DAUDIOPLUS_M"):
                    items = [r for r in rows if r["kind"] == "마이컴 " + file]
                    self.assertEqual(len(items), 9 if nraw else 8)
                    self.assertEqual({r["address"]: r["formula"] for r in items if r["key"] == "acc"},
                                     {"0x8133": "1 꺼짐 · 2 켜짐", "0x813D": "0 꺼짐 · 1 켜짐"})

    def test_micom_tables(self):
        mappings = {}
        for model, nslot, nreader, ncopy, bases in [
            ("grandeur-ig-standard", 82, 461, 0, ((0xCD858, 0xCAED0, 0), (0xCBA9C, 0xC9114, 0))),
            ("grandeur-ig-bluelink", 82, 461, 35, ((0xCE080, 0xCB6F8, 0xC0EE4), (0xCC2B0, 0xC9928, 0xBF188))),
            ("grandeur-ig19-standard", 169, 441, 0, ((0xD0584, 0xCD3C4, 0), (0xCE734, 0xCB574, 0))),
            ("grandeur-ig19-bluelink", 169, 441, 125, ((0xD10F0, 0xCDF30, 0xC2BF4), (0xCF26C, 0xCC0AC, 0xC0DE4))),
        ]:
            buffers, readers, body = [table(model, name) for name in ("all-buffers", "readers", "body")]
            self.assertEqual((len(buffers), len(readers), len(body)), (2 * nslot, nreader, 17))
            for name, (ptr, fn, raw) in zip(("STD", "DA"), bases):
                slots = {b["슬롯"]: b for b in buffers if b["파일"] == name}
                self.assertEqual(set(slots), {r["슬롯"] for r in readers})
                self.assertEqual(len(slots), nslot)
                copied = {}
                for slot, b in slots.items():
                    self.assertEqual(int(b["포인터표"], 16), ptr + 4 * int(slot))
                    if not b["8BC7_번호"]:
                        self.assertFalse(b["8BC7_표"])
                        continue
                    idx = int(b["8BC7_번호"], 16)
                    self.assertNotIn(idx, copied)
                    self.assertEqual(int(b["8BC7_표"], 16), raw + 8 * idx)
                    copied[idx] = (b["CAN_ID"], b["최소길이(B)"])
                self.assertEqual(sorted(copied), list(range(ncopy)))
                self.assertEqual(mappings.setdefault(ncopy, copied), copied)
                for i, row in enumerate(readers):
                    self.assertEqual(int(row["내부번호"], 16), i)
                    self.assertEqual(int(row[name + "_함수표"], 16), fn + 8 * i)
                    self.assertEqual(bool(row[name + "_처리함수"]), row["처리번호"] != "0")
                    for key in ("CAN_ID", "최소길이(B)"):
                        self.assertEqual(row[key], slots[row["슬롯"]][key])
                    if int(row["반환크기(B)"]) <= 4:
                        registry.check_position(row["추출위치"], row["최소길이(B)"])
            self.assertEqual(body[3]["CAN_위치"], "B0[2]")
            self.assertEqual(body[14]["CAN_위치"], "상수 0xFF" if nslot == 169 else "B6[3:2]")
            for idx, b in enumerate(body):
                self.assertEqual(b["C40C_위치"], f"B{idx}")
                if b["내부번호"]:
                    row = readers[int(b["내부번호"], 16)]
                    self.assertEqual((b["CAN_ID"], b["슬롯"], b["CAN_위치"]),
                                     (row["CAN_ID"], row["슬롯"], row["추출위치"]))
        old, new = mappings[35], mappings[125]
        self.assertEqual(len(set(old.values()) & set(new.values())), 33)
        self.assertTrue(all(old[i] != new[i] for i in old))
        self.assertEqual(old[0x20], ("0x569", "8"))
        self.assertEqual(old[0x0B], ("0x316", "8"))
        self.assertEqual(new[0x20], ("0x316", "8"))
        self.assertEqual(new[0x11], ("0x5B0", "4"))
