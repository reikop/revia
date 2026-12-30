#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Compile reviewed, opt-in C7 layouts. A new offline record never enables itself."""
import argparse
import json
from pathlib import Path

if __package__:
    from .decode_signals import Decoder, read_data
else:
    from decode_signals import Decoder, read_data

ROOT = Path(__file__).resolve().parents[1]
TARGET = ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/Gen5Profiles.java"

# Model names are display text. Keys are explicit user choices, independent of Android builds.
# Group entries only when the full length sequence and every published field agree.
GROUPS = [
    ("그랜저", "IGAS.S5AMC.KR", "grandeur-ig-bluelink"),
    ("그랜저", "IGBS.S5AMC.KR", "grandeur-ig19-bluelink"),
    ("쏘나타", "HEV · LFAH.S5AMN / S5AMC.KR", "sonata-lf-hybrid-hev sonata-lf-hybrid-hev-bluelink"),
    ("쏘나타", "PHEV · LFAP.S5AMC.KR", "sonata-lf-hybrid-phev"),
    ("아반떼", "ADAS.S5AMN / S5AMC.KR", "avante-ad-2017 avante-ad-2017-bluelink"),
    ("아반떼", "ADBS.S5AMC.KR", "avante-adpe-2019"),
    ("코나", "OSAS / OSBS / OSCS.S5AMC.KR", "kona-os-bluelink kona-os19-bluelink kona-osse"),
    ("코나", "EV · OSAE.S5AMC.KR · STDGEN5", "kona-osev-std"),
    ("코나", "EV · OSAE.S5AMC.KR · DAUDIOPLUS", "kona-osev-da"),
    ("투싼", "TLAS.S5AMC.KR", "tucson-tl-2018"),
    ("베뉴", "QXAS.S5AMC.KR", "venue-qx-bluelink"),
    ("아이오닉", "EV · AEAE.S5AMC.KR", "ioniq-ae-ev"),
    ("아이오닉", "HEV · AEAH.S5AMC.KR", "ioniq-ae-hev"),
    ("아이오닉", "PHEV · AEAP.S5AMC.KR", "ioniq-ae-phev"),
    ("벨로스터", "JSAS.S5AMC.KR", "veloster-js-2018"),
    ("i30", "PDAS.S5AMN / S5AMC.KR", "i30-pd"),
    ("맥스크루즈", "NCAS.S5AMC.KR", "maxcruz-nc-2018-bluelink"),
    ("i40", "VFAS.S5AMN / S5AMC · VFBS.S5AMC.KR",
     "i40-vf-2017 i40-vf-2017-saloon i40-vf-2018 i40-vf-2018-saloon"),
    ("Sedona", "YP PE · US / CA", "carnival-yp-pe-na"),
    ("Sorento", "UM 2019 · US / CA", "sorento-um-2019-na"),
    ("Sorento", "UM 2020 · US / CA", "sorento-um-2020-na"),
    ("Forte", "BD 4D 2019–2021 · US", "k3-bd-2019-us"),
    ("Forte", "BD 4D / 5D 2018–2020 · ME", "k3-bd-4d-me k3-bd-5d-me"),
    ("Optima", "JF 2018 · US", "k5-jf-2018-us"),
    ("Optima", "JF 2019–2020 · US", "k5-jf-2019-us"),
    ("Optima", "JF HEV 2018 · US / ME", "k5-jf-2018-hev-us k5-jf-2018-hev-me"),
    ("Optima", "JF HEV 2019 · US", "k5-jf-2019-hev-us"),
    ("Sportage", "QL 2018 · US", "sportage-ql-2018-us"),
    ("Sportage", "QL 2019–2022 · US", "sportage-ql-2019-us sportage-ql-2021-us"),
]

# Match the exact layouts supported by Gen5Can, including unit evidence.
SIGNALS = {
    0x316: (8, [("rpm", "B3+B2", "x × 0.25", "rpm"), ("speed", "B6", "x", "km/h")]),
    0x4F1: (4, [("speed", "B2[0]+B1", "x × 0.5", "km/h 또는 mph"),
                ("speed_unit", "B2[1]", "0 km/h · 1 mph", "단위")]),
    0x5B0: (4, [("odo", "B2+B1+B0", "x × 0.1", "km")]),
    0x541: (8, [("ign_sw", "B0[2:0]", "x", "코드")]),
    0x386: (8, [("wheel_" + wheel, f"B{2*i+1}[5:0]+B{2*i}", "x × 0.03125", "km/h")
                for i, wheel in enumerate(("fl", "fr", "rl", "rr"))]),
    0x2B0: (5, [("steer", "B1+B0", "int16(x) × 0.1", "°"),
                ("steer_rate", "B2", "x × 4", "°/s")]),
    0x220: (8, [("brake_pressure", "B4[5:0]+B3[7:2]", "x × 0.1", "bar"),
                ("lat_g", "B1[2:0]+B0", "x × 0.01 − 10.23", "m/s²"),
                ("long_g", "B2+B1[7:5]", "x × 0.01 − 10.23", "m/s²")]),
    0x112: (8, [("speed", "B2", "x", "km/h")]),
    0x329: (8, [("pedal", "B6", "x × 0.3906", "%"),
                ("throttle", "B5", "x × 0.4694836 − 15.0234742", "%")]),
    0x549: (8, [("soc", "B2", "x", "%"), ("battery_v", "B4[5:0]+B3", "x × 0.001 + 6", "V"),
                ("battery_invalid", "B6[7]", "x", "코드"), ("battery_error", "B7[7]", "x", "코드")]),
    0x52A: (8, [("selector", "B1[4:1]", "1 P · 2 R · 4 N · 8 D", "위치")]),
    0x044: (8, [("ambient", "B3", "x × 0.5 − 41", "°C")]),
    0x130: (8, [("yaw_rate", "B1+B0", "x × 0.005 − 163.84", "°/s")]),
}


def layout(car):
    route = Decoder(car).route
    if not route or set(route) != set(range(len(route))):
        raise ValueError(car["id"])
    lengths = "".join(str(route[n][1]) for n in range(len(route)))
    fields = {}
    for address, (size, expected) in SIGNALS.items():
        matches = [n for n, path in route.items() if path == (address, size)]
        rows = {(r["key"], r["position"], r["formula"], r["unit"]) for r in car["rows"]
                if r["kind"] == "CAN 후보" and int(r["address"], 16) == address and int(r["length"]) == size}
        if len(matches) == 1 and rows.issuperset(expected):
            fields[matches[0]] = address
    if not fields:
        raise ValueError(car["id"])
    return lengths, fields


def auxiliary(car):
    # Conditional copy following the table. NC and VF append 0x5A2
    # even though their tables also contain a different 0x5A0 slot.
    address = 0x5A2 if car["id"].startswith(("maxcruz-nc-", "i40-vf-")) else 0x5A0
    slot, = (i for i, (a, _) in Decoder(car).route.items() if a == address)
    return slot


def generated():
    cars = {c["id"]: c for c in read_data()[0]}
    lines = []
    for name, detail, keys in GROUPS:
        ids = keys.split()
        lengths, fields = layout(cars[ids[0]])
        tail = auxiliary(cars[ids[0]])
        if any(layout(cars[k]) != (lengths, fields) or auxiliary(cars[k]) != tail for k in ids[1:]):
            raise ValueError("separate the profiles for " + keys)
        args = ", ".join(json.dumps(s, ensure_ascii=False) for s in (ids[0], name, detail))
        pairs = ", ".join(f"0x{n:02X}, 0x{address:03X}" for n, address in sorted(fields.items()))
        lines.append(f'        new Gen5Profile({args}, 0x{tail:02X},\n            "{lengths}",\n            {pairs}),')
    return """// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
// Generated by scripts/gen5_profiles.py from the reviewed vehicle signal tables.
package io.reikop.revia.dashboard;

final class Gen5Profiles {
    private Gen5Profiles() {}
    static final Gen5Profile[] ALL = {
""" + "\n".join(lines) + """
    };
    static Gen5Profile find(String id) {
        for (Gen5Profile profile : ALL) if (profile.id.equals(id)) return profile;
        return null;
    }
}
"""


GUIDE = ROOT / "docs/compatibility/signals/TRIAL.md"


def guide():
    cars = {c["id"]: c for c in read_data()[0]}
    lines = [
        "<!-- scripts/gen5_profiles.py 로 생성 -->", "", "# 계기판에서 시험할 수 있는 차량 신호", "",
        "[사용 방법](../../VEHICLE_DATA.md) · [신호별 주소 비교](index.html) · [전체 조사 기록](PRIORITY.md)", "",
        "개발 빌드의 **차량 데이터 수집 → 신호 시험**에서 직접 선택할 수 있는 사양이다. "
        "이 표는 순정 마이컴의 복사표와 합성 입력으로 확인한 범위다. 실차 수신과 단위는 검증 전이다.", "",
        "속도 입력은 한 번에 하나만 사용한다. 기본 C7 속도는 계기판 속도와 단위가 모두 있는 CLU11이다. "
        "선택한 사양에 따라 EMS11 또는 TCU12의 km/h 값을 직접 고를 수 있다. "
        "순정 속도 서비스를 선택하면 C7 속도를 섞지 않는다. —는 해당 입력을 확인하지 못했다는 뜻이다.", "",
        "숫자는 C7 하위 번호다. 각 사양을 눌러 CAN ID·위치·단위와 근거를 확인할 수 있다. "
        "같은 차종에서 표의 길이와 표시 필드가 일치하는 사양은 한 선택 항목으로 묶었다. "
        "같은 칸의 신호들은 같은 원문에서 읽는다. 신호 상세에서 하위 번호와 CAN ID를 함께 확인할 수 있다. "
        "누적거리와 시동 스위치 코드는 시험 창에서만 확인할 수 있다.", "",
    ]
    for domestic, title in ((True, "국내"), (False, "해외")):
        lines.extend([f"## {title} 사양", ""])
        if not domestic:
            lines.extend(["US는 미국, CA는 캐나다, ME는 중동이다. 국내 모델에 해외 사양을 선택하지 않는다.", ""])
        columns = ["선택 항목", "내비 사양", "RPM·EMS 속도", "CLU 속도", "누적거리", "시동 코드", "휠",
                   "조향각·속도", "브레이크 압력·횡종가속", "TCU 속도", "페달·스로틀", "배터리 SOC·전압",
                   "변속 레버", "외기 온도", "요레이트", "주소표"]
        lines.extend(["| " + " | ".join(columns) + " |", "|---" * len(columns) + "|"])
        for name, detail, keys in GROUPS:
            if (".KR" in detail) != domestic:
                continue
            ids = keys.split()
            _, fields = layout(cars[ids[0]])
            slots = {address: f"`0x{slot:02X}`" for slot, address in fields.items()}
            paths = " · ".join(f"[{i}]({k}.md)" for i, k in enumerate(ids, 1))
            values = [slots.get(addr, "—") for addr in SIGNALS]
            lines.append("| " + " | ".join([name, detail, *values, paths]) + " |")
        lines.append("")
    return "\n".join(lines)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    check = parser.parse_args().check
    for path, content in ((TARGET, generated()), (GUIDE, guide())):
        if check:
            if not path.is_file() or path.read_text(encoding="utf-8") != content:
                raise SystemExit("Run python3 scripts/gen5_profiles.py")
        else:
            path.write_text(content, encoding="utf-8")
