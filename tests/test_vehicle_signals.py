# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import csv
import json
from pathlib import Path
import re
import tempfile
import unittest

from scripts import vehicle_signals as registry


class SignalComparisonTest(unittest.TestCase):
    def setUp(self):
        cars, self.signals = registry.read_data()
        self.cars = {car["id"]: car["rows"] for car in cars}

    def test_generated_files_and_template(self):
        with (registry.BASE / "template.csv").open(encoding="utf-8-sig") as f:
            self.assertEqual(next(csv.reader(f)), registry.FIELDS)
        for name, expected in registry.outputs():
            self.assertEqual((registry.BASE / name).read_text(encoding="utf-8"), expected)
        html = (registry.BASE / "index.html").read_text(encoding="utf-8")
        payload = json.loads(html.split("const {cars,signals}=", 1)[1].split(";\nconst $", 1)[0])
        self.assertEqual(payload["signals"], self.signals)

    def test_documents_survive_work_directory_removal(self):
        for p in registry.BASE.rglob("*.md"):
            for target in re.findall(r"\]\(([^)#]+)", p.read_text(encoding="utf-8")):
                if target.startswith(("https://", "http://")):
                    continue
                resolved = (p.parent / target).resolve()
                self.assertNotIn("build", resolved.parts)
                self.assertTrue(resolved.is_file(), f"{p.name} -> {target}")

    def test_korean_gen5_priority(self):
        cars = registry.domestic_priority()
        self.assertEqual(len(cars), len({(c["brand"], c["model"]) for c in cars}))
        self.assertEqual(len(cars), 30)
        self.assertEqual([c["total"] for c in cars], sorted((sum(c["sales"]) for c in cars), reverse=True))
        self.assertEqual([(c["model"], c["total"]) for c in cars[:3]],
                         [("그랜저", 216450), ("싼타페", 193400), ("쏘나타", 165849)])
        units = [u for c in cars for u in c["units"]]
        self.assertEqual(len({u["package"] for u in units}), 78)
        self.assertEqual(len({(u["package"], u["version"]) for u in units}), 108)
        self.assertEqual(len(units), 117)
        self.assertTrue(all(u["record"] and u["state"] != "대기" for u in units))
        self.assertTrue(all("5세대" in u["name"] and "5W세대" not in u["name"] for u in units))
        self.assertEqual(len(cars[0]["units"]), 7)
        self.assertEqual({u["unit"] for u in cars[0]["units"] if "CAN 후보" in u["state"]},
                         {"IGAS.S5AMN.KR", "IGAS.S5AMC.KR", "IGBS.S5AMN.KR", "IGBS.S5AMC.KR"})
        self.assertEqual([u["unit"] for u in cars[1]["units"]
                          if u["record"] == "evidence/santafe-tm-2018/README.md"],
                         ["TMAS.S5AMC.KR"])
        self.assertEqual({u["unit"]: u["record"] for u in cars[2]["units"] if u["record"]}, {
            "LFAS.S5AMN.KR": "evidence/sonata-lf-new-rise/README.md",
            "LFAS.S5AMC.KR": "evidence/sonata-lf-new-rise-bluelink/README.md",
            "LFAH.S5AMN.KR": "evidence/sonata-lf-hybrid/README.md",
            "LFAH.S5AMC.KR": "evidence/sonata-lf-hybrid/README.md",
            "LFAP.S5AMC.KR": "evidence/sonata-lf-hybrid/README.md",
        })
        # A shared version and head-unit label alone do not establish coverage.
        yg = {u["package"]: u for u in units if u["unit"] == "YGCS.S5ALN.KR"}
        self.assertEqual(yg["K7_2018"]["version"], yg["K7_2019"]["version"])
        self.assertNotEqual(yg["K7_2018"]["record"], yg["K7_2019"]["record"])

    def test_grandeur_ig_public_candidates(self):
        rows = [r for r in self.cars["grandeur-ig-standard"] if r["kind"] == "CAN 후보"]
        self.assertEqual((len(rows), len({r["key"] for r in rows}), len({r["address"] for r in rows})),
                         (92, 91, 21))
        self.assertTrue(all((r["kind"], r["use"], r["odex"], r["micom"]) ==
                            ("CAN 후보", "미연동", "", "") for r in rows))
        self.assertFalse(any(r["address"] == "0x366" or r["key"] in ("rpm", "gear", "coolant")
                             for r in rows))
        by_key = {r["key"]: (r["address"], r["position"], r["formula"]) for r in rows}
        self.assertEqual(by_key["speed"], ("0x4F1", "B2[0]+B1", "x × 0.5"))
        self.assertEqual(by_key["speed_unit"], ("0x4F1", "B2[1]", "0 km/h · 1 mph"))
        self.assertEqual(by_key["odo"], ("0x5B0", "B2+B1+B0", "x × 0.1"))
        self.assertEqual(by_key["steer"], ("0x2B0", "B1+B0", "int16(x) × 0.1"))
        self.assertEqual(by_key["selector"], ("0x52A", "B1[4:1]", "1 P · 2 R · 4 N · 8 D"))
        self.assertEqual(by_key["ign_sw"], ("0x541", "B0[2:0]", "x"))
        self.assertEqual(by_key["ign1"], ("0x541", "B7[2]", "x"))
        self.assertEqual(by_key["ign2"], ("0x541", "B7[3]", "x"))
        for i, wheel in enumerate(("fl", "fr", "rl", "rr")):
            self.assertEqual(by_key["wheel_" + wheel],
                             ("0x386", f"B{2*i+1}[5:0]+B{2*i}", "x × 0.03125"))

    def check_micom_payloads(self, model, alternate, expected):
        rows = self.cars[model]
        self.assertEqual({r["kind"] for r in rows}, {"CAN 후보", "마이컴 STDGEN5", "마이컴 " + alternate})
        for i, name in enumerate(("STDGEN5", alternate)):
            data = [r for r in rows if r["kind"] == "마이컴 " + name]
            self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in data))
            self.assertCountEqual([(r["key"], r["address"], r["length"], r["position"], r["micom"])
                                   for r in data], [(*x[:4], x[4+i]) for x in expected])
            self.assertEqual({r["address"]: r["formula"] for r in data if r["key"] == "acc"},
                             {"0x8133": "1 꺼짐 · 2 켜짐", "0x813D": "0 꺼짐 · 1 켜짐"})

    def test_grandeur_ig_micom_payloads(self):
        self.check_micom_payloads("grandeur-ig-standard", "DAUDIOPLUS_M", [
            ("acc", "0x8133", "1", "B0", "0x05632E", "0x05628E"),
            ("acc", "0x813D", "25", "B0", "0x058D68", "0x058C40"),
            ("pulse_ch3", "0x8131", "2", "B0+B1", "0x05782E", "0x057750"),
            ("pulse_ch3", "0x813D", "25", "B6+B7", "0x058D82", "0x058C5A"),
            ("rheo_duty", "0x813D", "25", "B3+B4", "0x058D7A", "0x058C52"),
            ("door_input", "0xC40C", "17", "B3", "0x04849C", "0x04849C"),
            ("door_input", "0x813D", "25", "B15", "0x058DBA", "0x058C92"),
            ("unlock_event", "0x813D", "25", "B14", "0x058DB6", "0x058C8E"),
        ])

    def test_santafe_tm_micom_payloads(self):
        self.check_micom_payloads("santafe-tm-2018", "DAUDIOPLUS", [
            ("acc", "0x8133", "1", "B0", "0x054F9E", "0x054EFA"),
            ("acc", "0x813D", "25", "B0", "0x057BE2", "0x057A20"),
            ("pulse_ch3", "0x8131", "2", "B0+B1", "0x0566A8", "0x056530"),
            ("pulse_ch3", "0x813D", "25", "B6+B7", "0x057BFC", "0x057A3A"),
            ("rheo_duty", "0x813D", "25", "B3+B4", "0x057BF4", "0x057A32"),
            ("door_input", "0xC40C", "18", "B3", "0x047F90", "0x047F90"),
            ("door_input", "0x813D", "25", "B15", "0x057C34", "0x057A72"),
            ("unlock_event", "0x813D", "25", "B14", "0x057C30", "0x057A6E"),
        ])
        rows = self.cars["santafe-tm-2018"]
        self.assertTrue(all("0x17F B0[1:0]" in r["detail"] for r in rows if r["address"] == "0xC40C"))
        can = [r for r in rows if r["kind"] == "CAN 후보"]
        self.assertEqual((len(can), len({r["address"] for r in can})), (78, 19))
        self.assertFalse(any(r["address"] == "0x366" for r in can))
        rpm = next(r for r in can if r["key"] == "rpm")
        self.assertEqual((rpm["address"], rpm["position"], rpm["formula"]),
                         ("0x316", "B3+B2", "x × 0.25"))
        self.assertIn("1/9", rpm["detail"])

    def test_can_buffers_across_variants(self):
        variants = {
            "grandeur-ig-standard": (14, 11, {"STDGEN5": (0xCD7E0, 0xCD858, "0x400113B2"),
                                             "DAUDIOPLUS_M": (0xCBA24, 0xCBA9C, "0x40011246")}),
            "santafe-tm-2018": (27, 19, {"STDGEN5": (0xC9218, 0xC92D4, "0x40011CB0"),
                                         "DAUDIOPLUS": (0xC7278, 0xC7334, "0x40011B48")}),
        }
        for model, (count, overlap, files) in variants.items():
            with (registry.BASE / "evidence" / model / "can-buffers.csv").open(encoding="utf-8-sig") as f:
                table = list(csv.DictReader(f))
            self.assertEqual(len(table), 2 * count)
            candidates = [r for r in self.cars[model] if r["kind"] == "CAN 후보"]
            for name, (length_base, pointer_base, rpm_ram) in files.items():
                entries = [r for r in table if r["파일"] == name]
                self.assertEqual(len(entries), count)
                self.assertEqual(len({r["슬롯"] for r in entries}), count)
                if model == "santafe-tm-2018":
                    self.assertEqual({r["슬롯"] for r in entries if r["CAN ID"] == "0x080"}, {"20", "147"})
                    self.assertFalse(any(r["address"] in {"0x080", "0x162", "0x18F", "0x556"}
                                         for r in candidates))
                by_id = {r["CAN ID"]: r for r in entries if r["CAN ID"] != "0x080"}
                self.assertNotIn("0x366", by_id)
                self.assertEqual(by_id["0x316"]["수신 RAM"], rpm_ram)
                self.assertEqual("0x5B0" in by_id, model == "santafe-tm-2018")
                for r in entries:
                    slot = int(r["슬롯"])
                    self.assertEqual(int(r["길이 표 위치"], 16), length_base + slot)
                    self.assertEqual(int(r["포인터 표 위치"], 16), pointer_base + 4 * slot)
                matched = [r for r in candidates if r["address"] in by_id]
                self.assertEqual(len({r["address"] for r in matched}), overlap)
                for row in matched:
                    buffer = by_id[row["address"]]
                    self.assertEqual(buffer["최소 길이(B)"], row["length"])
                    self.assertIn(name + " " + buffer["수신 RAM"], row["detail"])

    def test_sonata_lf_models_and_micom(self):
        standard = "sonata-lf-new-rise"
        bluelink = standard + "-bluelink"
        for model, kind in ((standard, "DAUDIOPLUS_M"), (bluelink, "DAUDIOPLUS")):
            self.check_micom_payloads(model, kind, [
                ("acc", "0x8133", "1", "B0", "0x05618A", "0x0560E8"),
                ("acc", "0x813D", "25", "B0", "0x058BCA", "0x058AA0"),
                ("pulse_ch3", "0x8131", "2", "B0+B1", "0x057690", "0x0575B0"),
                ("pulse_ch3", "0x813D", "25", "B6+B7", "0x058BE4", "0x058ABA"),
                ("rheo_duty", "0x813D", "25", "B3+B4", "0x058BDC", "0x058AB2"),
                ("unlock_input", "0xC40C", "17", "B2", "0x0489C2", "0x0489C2"),
                ("door_input", "0x813D", "25", "B15", "0x058C1C", "0x058AF2"),
                ("unlock_event", "0x813D", "25", "B14", "0x058C18", "0x058AEE"),
            ])
        def candidates(model):
            return [r for r in self.cars[model] if r["kind"] == "CAN 후보"]
        rows = candidates(standard)
        self.assertEqual(rows, candidates(bluelink))
        self.assertEqual((len(rows), len({r["address"] for r in rows})), (75, 16))
        self.assertFalse({"0x366", "0x522", "0x52A"} & {r["address"] for r in rows})
        self.assertEqual(sum(" · 내부 " in r["detail"] for r in rows), 56)
        for key in ("ign1", "ign2"):
            self.assertIn("읽기 함수 미확인", next(r for r in rows if r["key"] == key)["detail"])

    def test_sonata_lf_reader_table(self):
        root = registry.BASE / "evidence" / "sonata-lf-new-rise"
        with (root / "can-buffers.csv").open(encoding="utf-8-sig") as f:
            buffers = list(csv.DictReader(f))
        with (root / "readers.csv").open(encoding="utf-8-sig") as f:
            readers = list(csv.DictReader(f))
        self.assertEqual(len(buffers), 134)
        self.assertEqual(len(readers), 469)
        self.assertEqual(sum(bool(r["공개 DBC 위치·폭 일치"]) for r in readers), 257)
        self.assertEqual(sum(r["분기 번호"] == "0" for r in readers), 361)
        for label, prefix, table, branch, pointer in (
            ("STDGEN5", "STD", 0xC60AC, 0xBBD60, 0xC813C),
            ("DAUDIOPLUS 계열", "DA", 0xC40C8, 0xB9DF0, 0xC6158),
        ):
            slots = {int(r["슬롯"]): r for r in buffers if r["파일"] == label}
            self.assertEqual(set(slots), set(range(67)))
            for i, r in enumerate(readers):
                slot = int(r["슬롯"])
                buf = slots[slot]
                for key in ("CAN ID", "최소 길이(B)"):
                    self.assertEqual(r[key], buf[key])
                self.assertEqual(int(r["내부번호"], 16), i)
                self.assertEqual(int(buf["포인터 표 위치"], 16), pointer + slot * 4)
                self.assertEqual(int(r[prefix + " 함수표"], 16), table + i * 8)
                self.assertEqual(int(r[prefix + " 분기표"], 16), branch + i)
                self.assertEqual(int(r[prefix + " 다음 함수"], 16) == 0, r["분기 번호"] == "0")
                if r["반환 크기(B)"] != "8":
                    registry.check_position(r["추출 위치"], int(buf["최소 길이(B)"]))
        for key, idx, slot, addr, pos in [
            ("rpm", 0x163, 54, "0x316", "B3+B2"), ("odo", 0x0A5, 31, "0x5B0", "B2+B1+B0"),
            ("ign_sw", 0x0D6, 38, "0x541", "B0[2:0]"), ("starter_relay", 0x0F2, 38, "0x541", "B5[4]"),
            ("engine_run", 0x19D, 59, "0x18F", "B7[5]"), ("engine_state", 0x174, 56, "0x260", "B3[6:4]"),
            ("tcu_gear", 0x1B2, 61, "0x112", "B1[3:0]"),
        ]:
            r = readers[idx]
            self.assertEqual((int(r["슬롯"]), r["CAN ID"], r["추출 위치"], r["분기 번호"]),
                             (slot, addr, pos, "0"))
            signal = next(v for v in self.cars["sonata-lf-new-rise"] if v["key"] == key)
            self.assertEqual((signal["address"], signal["position"]), (addr, pos))
            for col in ("내부번호", "STD 첫 읽기", "DA 첫 읽기"):
                self.assertIn(r[col], signal["detail"])

    def test_carnival_market_boundaries(self):
        kr = next(c for c in registry.domestic_priority() if c["model"] == "카니발")
        self.assertEqual({u["unit"] for u in kr["units"]}, {
            "YPAS.S5ALN.KR", "YPBS.S5ALN.KR", "YPCS.S5ALC.KR", "YPDS.S5ALC.KR",
        })
        self.assertTrue(all(u["record"] == "evidence/carnival-yp-2017/README.md"
                            and "마이컴 미확인" in u["state"] for u in kr["units"]))
        self.assertEqual(self.cars["carnival-yp-2017"], [])
        for market, files, candidates in (("na", ["미국", "캐나다"], 81), ("mes", ["중동"], 11)):
            rows = self.cars["carnival-yp-pe-" + market]
            self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in rows))
            self.assertEqual(sum(r["kind"] == "CAN 후보" for r in rows), candidates)
            for label in files:
                fields = [r for r in rows if r["kind"] == "마이컴 " + label]
                self.assertEqual(len(fields), 9 if market == "na" else 8)
                self.assertEqual({r["address"]: r["formula"] for r in fields if r["key"] == "acc"},
                                 {"0x8133": "1 꺼짐 · 2 켜짐", "0x813D": "0 꺼짐 · 1 켜짐"})
                self.assertIn("0x120 B2[5]", next(r["detail"] for r in fields if r["key"] == "unlock_input"))
        self.assertFalse(any(r["key"] in ("rpm", "odo", "ign_sw", "hscan_count")
                             for r in self.cars["carnival-yp-pe-mes"]))

    def test_carnival_raw_copy_and_field_reads(self):
        root = registry.BASE / "evidence" / "carnival-yp-pe-na"

        def table(name):
            with (root / name).open(encoding="utf-8-sig") as stream:
                return list(csv.DictReader(stream))

        buffers, readers, body = map(table, ("can-buffers.csv", "readers.csv", "body.csv"))
        self.assertEqual((len(buffers), len(readers), len(body)), (180, 193, 17))
        for region in ("USA", "CAN", "MES"):
            slots = {int(b["슬롯"]): b for b in buffers if b["파일"] == region}
            self.assertEqual(set(slots), set(range(60)))
            raw = {int(b["8BC7_번호"], 16): b for b in slots.values() if b["8BC7_번호"]}
            prefix, base = ("중동", 0xBE964) if region == "MES" else ("북미", 0xBF5C4)
            for i, r in enumerate(readers):
                buf = slots[int(r["슬롯"])]
                self.assertEqual(int(r["내부번호"], 16), i)
                self.assertEqual(int(r[prefix + "_함수표"], 16), base + i * 8)
                for key in ("CAN_ID", "최소길이(B)"):
                    self.assertEqual(r[key], buf[key])
                if r["반환크기(B)"] != "8":
                    registry.check_position(r["추출위치"], r["최소길이(B)"])
            if region == "MES":
                self.assertFalse(raw)
                continue
            self.assertEqual(set(raw), set(range(35)))
            for idx, buf in raw.items():
                self.assertEqual(int(buf["8BC7_표"], 16), 0xB57D0 + idx * 8)
            for key, idx, addr, pos, reader, bit in (
                ("rpm", 8, "0x316", "B3+B2", 0xB4, "B7[7]"),
                ("odo", 3, "0x5B0", "B2+B1+B0", 0x99, "B3[7]"),
                ("speed", 2, "0x4F1", "B2[0]+B1", 0xAA, "B3[7]"),
                ("ign_sw", 1, "0x541", "B0[2:0]", 0xA4, "B7[7]"),
            ):
                self.assertEqual(raw[idx]["CAN_ID"], addr)
                self.assertEqual(readers[reader]["슬롯"], raw[idx]["슬롯"])
                self.assertEqual(readers[reader]["추출위치"], bit)
                row = next(r for r in self.cars["carnival-yp-pe-na"] if r["key"] == key and r["address"] == addr)
                self.assertEqual(row["position"], pos)
                for col in ("수신RAM", "8BC7_번호", "8BC7_표"):
                    self.assertIn(raw[idx][col], row["detail"])
        for i, item in enumerate(body):
            self.assertEqual(item["C40C_위치"], f"B{i}")
            if 12 <= i <= 14:
                self.assertEqual(item["CAN_위치"], "상수 0")
            else:
                r = readers[int(item["내부번호"], 16)]
                self.assertEqual((item["CAN_ID"], item["슬롯"], item["CAN_위치"]),
                                 (r["CAN_ID"], r["슬롯"], r["추출위치"]))

    def test_avante_domestic_units(self):
        ad, pe = "avante-ad-2017", "avante-adpe-2019"
        bl = ad + "-bluelink"
        units = next(c["units"] for c in registry.domestic_priority() if c["model"] == "아반떼")
        self.assertEqual({u["unit"]: u["record"] for u in units}, {
            "ADAS.S5ALN.KR": f"evidence/{ad}/README.md",
            "ADAS.S5AMN.KR": f"evidence/{ad}/README.md",
            "ADAS.S5AMC.KR": f"evidence/{bl}/README.md",
            "ADBS.S5AMC.KR": f"evidence/{pe}/README.md",
        })
        self.assertEqual([u["unit"] for u in units if "마이컴 미확인" in u["state"]], ["ADAS.S5ALN.KR"])
        # The AD variants share the same two files under different distribution paths.
        self.assertEqual([{**r, "kind": r["kind"].removesuffix("_M")} for r in self.cars[ad]], self.cars[bl])
        for model, alternate in ((ad, "DAUDIOPLUS_M"), (bl, "DAUDIOPLUS"), (pe, "DAUDIOPLUS")):
            rows = self.cars[model]
            self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in rows))
            candidates = [r for r in rows if r["kind"] == "CAN 후보"]
            self.assertEqual(len(candidates), 111 if model == pe else 97)
            self.assertEqual([r["address"] for r in candidates if r["key"] == "selector"],
                             ["0x52A"] if model == pe else [])
            for name in ("STDGEN5", alternate):
                fields = [r for r in rows if r["kind"] == "마이컴 " + name]
                self.assertEqual(len(fields), 9)
                self.assertEqual({r["address"]: r["formula"] for r in fields if r["key"] == "acc"},
                                 {"0x8133": "1 꺼짐 · 2 켜짐", "0x813D": "0 꺼짐 · 1 켜짐"})
                count = next(r for r in fields if r["address"] == "0x8BC7")
                self.assertEqual((count["length"], count["position"], count["micom"]),
                                 ("255", "B2+B1", "0x067964" if model == pe else "0x047E14"))

    def test_avante_copy_tables_and_readers(self):
        def table(model, name):
            with (registry.BASE / "evidence" / model / name).open(encoding="utf-8-sig") as stream:
                return list(csv.DictReader(stream))

        pairs = table("avante-ad-2017", "hscan-compare.csv")
        comparison = {(r["CAN_ID"], r["길이(B)"]): r for r in pairs}
        self.assertEqual((len(pairs), len(comparison)), (120, 120))
        shared = [r for r in pairs if r["AD_하위번호"]]
        self.assertEqual(len(shared), 35)
        self.assertTrue(all(r["AD_하위번호"] != r["ADPE_하위번호"] for r in shared))
        for addr, size, ad, pe in (("0x316", "8", "0x08", "0x20"), ("0x593", "6", "0x20", "0x66"),
                                   ("0x4F1", "4", "0x02", "0x10"), ("0x18F", "8", "0x10", "0x2B"),
                                   ("0x5B0", "4", "0x03", "0x11"), ("0x541", "8", "0x01", "0x09"),
                                   ("0x386", "8", "", "0x6E"), ("0x52A", "8", "", "0x14")):
            pair = comparison[addr, size]
            self.assertEqual((pair["AD_하위번호"], pair["ADPE_하위번호"]), (ad, pe))

        for model, prefix, nslots, nread, ncopy, bases in (
            ("avante-ad-2017", "AD", 64, 465, 35,
             {"STD": (0xC4664, 0xC2920, 0xB86DC), "DA": (0xC2758, 0xC0A14, 0xB6838)}),
            ("avante-adpe-2019", "ADPE", 150, 291, 120,
             {"STD": (0xE75A0, 0xE5198, 0xDA6B0), "DA": (0xE560C, 0xE3204, 0xD8790)}),
        ):
            buffers, readers, body = [table(model, f) for f in ("can-buffers.csv", "readers.csv", "body.csv")]
            self.assertEqual((len(buffers), len(readers), len(body)), (2 * nslots, nread, 17))
            fields = {(r["슬롯"], r["추출위치"]): r for r in readers}
            for name, (ptr, getter, copy) in bases.items():
                slots = {r["슬롯"]: r for r in buffers if r["파일"] == name}
                self.assertEqual(len(slots), nslots)
                numbers = []
                for slot, buf in slots.items():
                    self.assertEqual(int(buf["포인터표"], 16), ptr + 4 * int(slot))
                    if not buf["8BC7_번호"]:
                        continue
                    idx = int(buf["8BC7_번호"], 16)
                    numbers.append(idx)
                    self.assertEqual(int(buf["8BC7_표"], 16), copy + 8 * idx)
                    pair = comparison[buf["CAN_ID"], buf["최소길이(B)"]]
                    for column, key in (("하위번호", "8BC7_번호"), ("슬롯", "슬롯"),
                                        (name + "_복사표", "8BC7_표"), (name + "_RAM", "수신RAM")):
                        self.assertEqual(pair[prefix + "_" + column], buf[key])
                self.assertEqual(sorted(numbers), list(range(ncopy)))
                for i, r in enumerate(readers):
                    self.assertEqual(int(r["내부번호"], 16), i)
                    self.assertEqual(int(r[name + "_함수표"], 16), getter + 8 * i)
                    for key in ("CAN_ID", "최소길이(B)"):
                        self.assertEqual(r[key], slots[r["슬롯"]][key])
                    if int(r["반환크기(B)"]) <= 4:
                        registry.check_position(r["추출위치"], r["최소길이(B)"])
                matches = 0
                for row in self.cars[model]:
                    if row["kind"] != "CAN 후보":
                        continue
                    buf, = [b for b in slots.values() if b["CAN_ID"] == row["address"]
                            and b["최소길이(B)"] == row["length"]]
                    self.assertIn(buf["수신RAM"], row["detail"])
                    if buf["8BC7_번호"]:
                        self.assertIn("하위 " + buf["8BC7_번호"], row["detail"])
                        self.assertIn(buf["8BC7_표"], row["detail"])
                    reader = fields.get((buf["슬롯"], row["position"]))
                    if reader:
                        self.assertIn(reader[name + "_첫읽기"], row["detail"])
                        matches += 1
                    else:
                        self.assertTrue(buf["8BC7_번호"])
                        self.assertIn("필드 단독 추출 미확인", row["detail"])
                self.assertEqual(matches, 73 if prefix == "AD" else 15)
            for i, item in enumerate(body):
                self.assertEqual(item["C40C_위치"], f"B{i}")
                if i == 14 or (i == 12 and prefix == "AD"):
                    self.assertEqual(item["CAN_위치"], "상수 0")
                else:
                    r = readers[int(item["내부번호"], 16)]
                    self.assertEqual((item["CAN_ID"], item["슬롯"], item["CAN_위치"]),
                                     (r["CAN_ID"], r["슬롯"], r["추출위치"]))

    def test_can_candidate_limits(self):
        row = next(r for r in self.cars["grandeur-ig-standard"]
                   if r["key"] == "speed" and r["kind"] == "CAN 후보")
        with tempfile.TemporaryDirectory() as folder:
            base = Path(folder)
            (base / "vehicles.json").write_text(json.dumps([
                {"id": "test", "source": "test.csv", "evidence": "record.md"}]))
            (base / "record.md").touch()
            for key, value in (("address", "0x800"), ("length", "9"), ("position", "B4"),
                               ("odex", "0x12"), ("micom", "0x34"), ("use", "공용")):
                with (base / "test.csv").open("w", encoding="utf-8", newline="") as f:
                    writer = csv.DictWriter(f, fieldnames=registry.FIELDS)
                    writer.writeheader()
                    writer.writerow({**row, key: value})
                with self.subTest(key=key), self.assertRaises(ValueError):
                    registry.read_data(base)

    def test_morning_catalog_matches_do_not_imply_micom_matches(self):
        morning = next(c for c in registry.domestic_priority() if c["model"] == "모닝")
        evidence = "evidence/morning-ja"
        self.assertEqual({k for k in self.cars if k.startswith("morning-ja")}, {
            "morning-ja-2017-economy", "morning-ja-2019-standard", "morning-ja-2019-uvo"})
        self.assertEqual({u["unit"] for u in morning["units"]},
                         {"JAAS.S5ALN.KR", "JABS.S5ALN.KR", "JACS.S5ALC.KR"})
        with (registry.BASE / evidence / "catalogs.csv").open(encoding="utf-8") as f:
            catalogs = {r["requested_version"]: r for r in csv.DictReader(f)}
        self.assertEqual(len(catalogs), 11)
        peers = {"JAAS.S5ALN.KR": {"YP", "YP_18MY"}, "JABS.S5ALN.KR": {"UM_PE"},
                 "JACS.S5ALC.KR": {"UM_PE", "UM_19MY", "YP_PE"}}
        for unit in morning["units"]:
            self.assertEqual(unit["record"], evidence + "/README.md")
            self.assertIn("마이컴 대조", unit["state"])
            self.assertIn("내비 미검증", unit["state"])
            row = catalogs[unit["version"]]
            self.assertEqual(row["manifest"], unit["package"] + ".ver")
            self.assertRegex(row["rows_sha256"], r"^[a-f0-9]{64}$")
            same = {v.split(".")[0] for v, r in catalogs.items()
                    if v != unit["version"] and r["rows_sha256"] == row["rows_sha256"]}
            self.assertEqual(same, peers[unit["unit"]])

    def test_morning_mico_offsets_and_ignition(self):
        with (registry.BASE / "evidence/morning-ja/offsets.csv").open(encoding="utf-8-sig") as f:
            locations = list(csv.DictReader(f))
        self.assertEqual(len(locations), 59)
        for version, unit, base, speed, ignition, change in (
                ("2017-economy", "JAAS.S5ALN.KR", 0x2000330, "0x05CFE6", "0x05B772", "0x05E5CC"),
                ("2019-standard", "JABS.S5ALN.KR", 0xC00150, "0x05FF7A", "0x05E6E0", "0x061586"),
                ("2019-uvo", "JACS.S5ALC.KR", 0x4000630, "0x06383A", "0x061C12", "0x066106")):
            rows = self.cars["morning-ja-" + version]
            self.assertTrue(all(r["use"] == "미연동" and not r["odex"] for r in rows))
            if version != "2019-uvo":
                self.assertEqual(len(rows), 16)
                self.assertFalse(any(r["key"] in {"odo", "rpm"} for r in rows))
            frame = {r["key"]: r for r in rows if r["address"] == "0x8610"}
            self.assertEqual(len(frame), 15)
            self.assertEqual((frame["speed"]["position"], frame["speed"]["micom"]), ("B3", speed))
            self.assertEqual((frame["ignition"]["position"], frame["ignition"]["micom"]), ("B2[1]", ignition))
            self.assertEqual([(r["key"], r["position"], r["micom"]) for r in rows if r["address"] == "0x8376"],
                             [("ignition", "B0[1]", change)])
            observed = {(r["address"], r["key"], r["position"], r["micom"]) for r in rows if r["micom"]}
            refs = [r for r in locations if r["model"] == unit]
            self.assertEqual(observed, {(r["message"], r["key"], r["position"], r["block_offset"]) for r in refs})
            for r in refs:
                offset = int(r["block_offset"], 16)
                self.assertEqual(int(r["mico_offset"], 16), base + offset)
                self.assertEqual(int(r["second_offset"], 16), 0x100000 + offset)

    def test_morning_uvo_can_to_message(self):
        def evidence(name):
            with (registry.BASE / "evidence/morning-ja" / name).open(encoding="utf-8-sig") as f:
                return list(csv.DictReader(f))

        buffers = evidence("uvo-buffers.csv")
        frames = evidence("uvo-frames.csv")
        readers = evidence("uvo-readers.csv")
        self.assertEqual((len(buffers), len(frames), len(readers)), (40, 89, 12))
        self.assertEqual(len({r["frame_id"] for r in frames}), 37)
        channel = {r["CAN_ID"]: r for r in buffers if r["채널"] == "2"}
        self.assertEqual(len(channel), 34)
        routes = {(r["prefix_id"], r["frame_id"], r["ram"]) for r in frames}
        for addr, entry in channel.items():
            self.assertIn((addr, entry["내비메시지"], entry["전송RAM"]), routes)
            self.assertEqual(int(entry["포인터표"], 16), 0x1724 + int(entry["슬롯"]) * 4)
        rows = self.cars["morning-ja-2019-uvo"]
        can = {(r["address"], r["field"]): r for r in rows if r["kind"] == "CAN 후보"}
        self.assertEqual(len(can), 99)
        self.assertEqual(can["0x316", "EMS11.N"]["formula"], "x × 0.25")
        self.assertEqual(can["0x5B0", "CLU12.CF_Clu_Odometer"]["formula"], "x × 0.1")
        assembled = [r for r in rows if r["micom"] and r["length"] == "10"]
        self.assertEqual(len(assembled), 11)
        for r in readers:
            if not r["dbc_match"]:
                self.assertEqual((r["CAN_ID"], r["bits"]), ("0x52A", "9"))
                continue
            field = can[r["CAN_ID"], r["dbc_match"]]
            self.assertEqual(field["position"], r["position"])
            framed = re.sub(r"B(\d+)", lambda m: "B" + str(int(m[1]) + 2), r["position"])
            self.assertEqual(framed, r["message_position"])
            [row] = [s for s in assembled if s["address"] == r["message"]]
            self.assertEqual((row["position"], row["key"], row["unit"]), (framed, field["key"], "코드"))
            self.assertIn(row["micom"], {t["copy_call"] for t in frames if t["frame_id"] == r["message"]})

    def test_k7_field_coverage(self):
        for car, size in (("k7-economy-2017", 105), ("k7-standard-2019", 118)):
            data = self.cars[car]
            self.assertEqual(len(data), size)
            query = {r["key"]: r for r in data if r["address"] == "getCarIF"}
            events = {r["key"]: r for r in data if r["address"] == "onETCStatusChangeInfo"}
            self.assertEqual(len(query), 9)
            self.assertEqual(set(query), set(events))
            for key, field in query.items():
                self.assertEqual(field["formula"], events[key]["formula"])
            self.assertEqual({r["use"] for r in data if r["key"] == "power_code"}, {"원시값"})
            self.assertTrue(all(r["use"] == "원시값" for r in data if r["key"] in ("rpm", "odo")))
        rows = [r for r in self.cars["k7-economy-2017"] if r["kind"] == "LG IVI"]
        self.assertEqual(len({r["address"] for r in rows}), 12)
        self.assertEqual(len({r["field"] for r in rows}), 77)
        stubs = Path(__file__).resolve().parents[1] / "compile-stubs/src/com/lge/ivi/message"
        for row in rows:
            name, field = row["field"].split(".")
            stub = (stubs / (name + ".java")).read_text(encoding="utf-8")
            self.assertRegex(stub, r"\b" + re.escape(field) + r"\b")
            self.assertTrue(row["odex"])
        speed = next(r for r in rows if r["key"] == "speed")
        self.assertEqual((speed["address"], speed["position"], speed["unit"]), ("0x8610", "B3", "km/h"))
        self.assertEqual(int(speed["micom"], 16), 0x200060 + 0x5DE16)
        self.assertEqual(speed["odex"], "0x17437C")
        ignition = next(r for r in rows if r["key"] == "ignition")
        self.assertEqual(ignition["position"], "B2[1]")

    def test_k7_standard_sources(self):
        rows = self.cars["k7-standard-2019"]
        self.assertEqual((len(rows), len({r["key"] for r in rows})), (118, 84))
        ivi = [r for r in rows if r["kind"] == "LG IVI"]
        self.assertEqual(len({r["address"] for r in ivi}), 19)
        self.assertEqual(len({r["field"] for r in ivi}), 90)
        self.assertTrue(all(r["odex"] for r in ivi))
        speed = next(r for r in ivi if r["field"] == "PeriodicAvnStatus.speed")
        self.assertEqual((speed["address"], speed["position"], speed["unit"]), ("0x8610", "B3", "km/h"))
        self.assertEqual(speed["odex"], "0x1ADD64")
        self.assertEqual(int(speed["micom"], 16), 0x30 + 0x5D420)
        cluster = {r["field"] for r in ivi if r["address"] == "0x84D5"}
        self.assertEqual(cluster, {"CanCluPe01." + name for name in (
            "cluOutTempC", "cDRVDRSW", "cDrivingModeState", "cfCluLowfuelWarning", "cluRheostatLvl")})
        extra = [r for r in ivi if "추가 원시값" in r["detail"]]
        self.assertEqual(len(extra), 16)
        self.assertTrue(all((r["unit"], r["use"], r["formula"]) == ("코드", "원시값", "x") for r in extra))
        rpm = next(r for r in extra if r["key"] == "rpm")
        self.assertEqual((rpm["address"], rpm["position"], rpm["odex"]), ("0x8812", "B5+B4", "0x1C7366"))

    def test_different_units_and_keys(self):
        lg = self.cars["k7-economy-2017"]
        jsn = self.cars["veloster-n-jsn"]
        self.assertEqual({r["unit"] for r in lg if r["key"] == "wheel_fl"}, {"코드"})
        self.assertEqual({r["unit"] for r in jsn if r["key"] == "wheel_fl"}, {"km/h"})
        self.assertTrue(any(r["key"] == "selector" for r in lg))
        self.assertFalse(any(r["key"] == "gear" for r in lg))

    def test_bit_positions(self):
        registry.check_position("B1[5:0]+B0", 2)
        for value in ("B2", "B0[8]", "B0[1:4]", "B0+B0[0]"):
            with self.subTest(value=value), self.assertRaises(ValueError):
                registry.check_position(value, 2)
