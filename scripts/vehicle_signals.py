#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Build the offline signal comparison and Markdown tables from per-vehicle CSVs."""
import argparse
import csv
import json
from pathlib import Path
import re

BASE = Path(__file__).resolve().parents[1] / "docs/compatibility/signals"
FIELDS = "key group label kind address length position field unit formula valid use odex micom detail".split()
ORDER = "주행 전원 엔진 차체 바퀴 트립 센서 공조 좌석·공기".split()
LEAD = "speed ignition selector gear battery_v soc ambient rpm oil coolant low_fuel parking_brake".split()
HEADER = "<!-- scripts/vehicle_signals.py 로 생성. 원본 CSV와 vehicles.json을 수정하세요. -->\n"


def check_position(position, size):
    """Validate one field and return its pieces, most significant first."""
    bits = set()
    parts = []
    for item in position.split("+"):
        m = re.fullmatch(r"B(\d+)(?:\[([0-7])(?::([0-7]))?\])?", item)
        if not m:
            raise ValueError(item)
        index, upper, lower = m.groups()
        high = int(upper or 7)
        low = int(lower or upper or 0)
        if int(index) >= int(size) or high < low:
            raise ValueError(item)
        for bit in range(low, high + 1):
            key = int(index), bit
            if key in bits:
                raise ValueError("겹치는 위치 " + item)
            bits.add(key)
        parts.append((int(index), low, high - low + 1))
    return tuple(parts)


def read_data(base=BASE):
    cars = json.loads((base / "vehicles.json").read_text(encoding="utf-8"))
    catalog, seen = {}, set()
    for car in cars:
        uid = car["id"]
        if not re.fullmatch("[a-z0-9-]+", uid) or uid in seen:
            raise ValueError(uid)
        seen.add(uid)
        car["rows"] = []
        if not car.get("source"):
            continue
        if car["source"] != uid + ".csv" or not (base / car["evidence"]).is_file():
            raise ValueError("목록 파일 또는 근거 확인 " + uid)
        unique = set()
        with (base / car["source"]).open(encoding="utf-8-sig", newline="") as stream:
            reader = csv.DictReader(stream)
            if reader.fieldnames != FIELDS:
                raise ValueError(car["source"])
            for line, row in enumerate(reader, 2):
                where = f"{uid}.csv L{line}"
                if None in row or any(v is None for v in row.values()) or any(
                    not row[f].strip() for f in FIELDS if f not in ("length", "odex", "micom", "detail")
                ):
                    raise ValueError("빈 항목 " + where)
                key = row["key"]
                signal = row["group"], row["label"]
                if not re.fullmatch("[a-z0-9_]+", key) or catalog.setdefault(key, signal) != signal:
                    raise ValueError("항목 키 또는 이름 불일치 " + where)
                address = tuple(row[f] for f in ("key", "kind", "address", "length", "position", "field"))
                if address in unique:
                    raise ValueError("중복 경로 " + where)
                unique.add(address)
                for f in ("odex", "micom"):
                    if row[f] and not re.fullmatch("0x[0-9A-F]+", row[f]):
                        raise ValueError("파일 위치 " + where)
                if row["kind"] == "LG IVI":
                    if not re.fullmatch("0x[0-9A-F]{4}", row["address"]):
                        raise ValueError(where)
                    check_position(row["position"], row["length"])
                elif row["kind"] == "CAN 후보":
                    if (not re.fullmatch("0x[0-7][0-9A-F]{2}", row["address"])
                            or not re.fullmatch("[1-8]", row["length"])
                            or row["use"] != "미연동" or row["odex"] or row["micom"]):
                        raise ValueError("CAN 후보의 ID, 길이 또는 연동 구분 " + where)
                    check_position(row["position"], row["length"])
                elif row["kind"].startswith("마이컴 "):
                    if (not re.fullmatch("0x[0-9A-F]{4}", row["address"])
                            or not re.fullmatch("[1-9][0-9]*", row["length"])
                            or row["use"] != "미연동" or row["odex"] or not row["micom"]):
                        raise ValueError("마이컴 메시지의 ID, 길이, 파일 위치 또는 연동 구분 " + where)
                    check_position(row["position"], row["length"])
                car["rows"].append(row)
            if not unique:
                raise ValueError("자료 없음 " + uid)

    def rank(key):
        group, label = catalog[key]
        return (LEAD.index(key) if key in LEAD else len(LEAD),
                ORDER.index(group) if group in ORDER else len(ORDER), label)

    keys = sorted(catalog, key=rank)
    return cars, [dict(key=k, group=catalog[k][0], label=catalog[k][1]) for k in keys]


def table_row(*values):
    return "| " + " | ".join(str(v).replace("|", "&#124;").replace("\n", " ") for v in values) + " |"


def detailed(car, signals):
    title = car["name"] + " · " + car["variant"]
    basis = ("CAN 후보의 주소는 공개 자료의 차량 CAN ID입니다. "
             if any(r["kind"] == "CAN 후보" for r in car["rows"]) else "주소는 시험한 입력 기준입니다. ")
    if any(r["kind"].startswith("마이컴 LG ") for r in car["rows"]):
        basis += ("LG 마이컴의 길이는 메시지 조립 함수에 넘긴 데이터 기준입니다. "
                  "MICO는 2 MiB 블록 시작부터 비트 설정, 저장 또는 복사 호출까지의 위치입니다. ")
    elif any(r["kind"].startswith("마이컴 ") for r in car["rows"]):
        basis += ("마이컴은 파일별 메시지 조립 위치입니다. 데이터 길이에서 헤더 8 B와 끝 1 B를 제외했습니다. "
                  "MICO는 첫 데이터 조각을 쓰는 명령의 파일 위치입니다. ")
    text = [HEADER, "# " + title, "",
            f"[차량 비교](README.md) · [전체 근거]({car['evidence']}) · [CSV]({car['source']})", "",
            car["summary"], "", basis + "B0이 첫 바이트이며 대괄호는 비트입니다. "
            "여러 조각은 왼쪽부터 상위 비트로 이어 붙입니다. x는 조합한 원시값입니다. "
            "파일 위치는 해당 근거 문서의 파일 시작을 기준으로 한 16진수 오프셋입니다.", ""]
    if car.get("hscan"):
        text.extend(["기록 당시의 미연동 항목 중 일부는 개발 빌드에서 직접 시험할 수 있습니다. "
                     "[C7 사양별 시험 범위](TRIAL.md)를 확인하세요.", ""])
    groups = list(dict.fromkeys(s["group"] for s in signals))
    for group in groups:
        rows = [r for r in car["rows"] if r["group"] == group]
        if not rows:
            continue
        text += ["## " + group, "",
                 "| 값 · 단위 | 경로 · 주소 | 위치 · 길이 | 필드 · 처리 함수 | 변환 · 유효 조건 | 연동 · 파일 위치 · 비고 |",
                 "|---|---|---|---|---|---|"]
        for r in sorted(rows, key=lambda item: (item["label"], item["kind"], item["position"])):
            length = ("<br>" + r["length"] + " B") if r["length"] else ""
            notes = [r["use"]] + [f"{k.upper()} `{r[k]}`" for k in ("odex", "micom") if r[k]]
            if r["detail"]:
                notes.append(r["detail"])
            text.append(table_row(f"**{r['label']}**<br>{r['unit']}", f"{r['kind']}<br>`{r['address']}`",
                                  f"`{r['position']}`" + length, "`" + r["field"] + "`",
                                  r["formula"] + "<br>" + r["valid"], "<br>".join(notes)))
        text.append("")
    return "\n".join(text)


def comparison(cars, signals):
    text = [HEADER, "# 차량별 신호와 주소 비교", "",
            "[검색 가능한 비교표](index.html) · [C7 사양별 시험 범위](TRIAL.md) · [공통 신호 해석](DECODING.md) · [국내 5세대 분석 순서](PRIORITY.md) · [새 차량 추가 및 작업 정리](WORKFLOW.md) · [문서 목록](../../README.md)", "",
            "검색 화면은 `index.html` 한 파일을 내려받아 브라우저에서 열면 됩니다. "
            "차량 이름을 누르면 전체 주소와 변환식을 볼 수 있습니다. 같은 값이 여러 경로로 전달되면 한 칸에 모았습니다.", "",
            "| 차량 | 연식·제품 | 항목 | 내비 경로 | 마이컴 기록 | CAN 후보 | 확인 수준 | 근거 |", "|---|---|---:|---:|---:|---:|---|---|"]
    for c in cars:
        link = "[" + c["name"] + "](" + c["id"] + ".md)" if c["rows"] else c["name"]
        evidence = "[기록](" + c["evidence"] + ") · [CSV](" + c["source"] + ")" if c["rows"] else c["summary"]
        if not c["rows"] and c.get("evidence"):
            evidence += " [기록](" + c["evidence"] + ")"
        candidates = sum(r["kind"] == "CAN 후보" for r in c["rows"])
        micom = sum(r["kind"].startswith("마이컴 ") for r in c["rows"])
        text.append(table_row(link, c["variant"], len({r["key"] for r in c["rows"]}),
                              len(c["rows"]) - candidates - micom, micom, candidates, c["state"], evidence))
    text += ["", "## 읽는 법", "",
             "- **미확인**은 해당 사양에서 근거가 없다는 뜻입니다. 기능 지원 여부나 신호값 0을 의미하지 않습니다.",
             "- LG IVI 번호는 내비 메시지 ID입니다. HSCAN은 CID와 하위 기능 번호입니다. 두 체계 모두 차량 CAN ID와 구별합니다.",
             "- **CAN 후보**의 연동 상태는 분석 당시의 기록입니다. 개발 빌드에서 선택 가능한 [C7 시험 항목](TRIAL.md)도 실차 수신과 단위는 검증 전입니다.",
             "- **마이컴 기록**은 내비 수신을 확인하기 전 단계에서 파일별로 확인한 메시지 조립 위치입니다. 같은 필드가 두 파일에 있으면 두 번 기록합니다.",
             "- B0은 수신 데이터의 첫 바이트, [0]은 최하위 비트입니다. B4[5:0]+B3은 B4의 하위 6비트를 상위로 두고 B3을 붙인 14비트 값입니다.",
             "- 단위가 **코드**인 값은 물리량으로 환산하지 않습니다. 실제 단수와 레버 위치, 저연료 경고와 연료 잔량도 별개입니다.",
             "- 시험 버전과 파일 위치는 대조 근거입니다. 내비 버전에 따른 제품 기능 제한에 쓰지 않습니다.", ""]
    columns = [c for c in cars if c["rows"]]
    names = [c["name"] for c in columns]
    labels = [c["name"] + ("<br>" + c["variant"] if names.count(c["name"]) > 1 else "") for c in columns]
    for group in dict.fromkeys(s["group"] for s in signals):
        text += ["## " + group, "", table_row("항목", *labels), table_row(*(["---"]*(len(columns)+1)))]
        for s in signals:
            if s["group"] != group:
                continue
            cells = []
            for car in columns:
                matches = [f"{r['kind']} `{r['address']}` · `{r['position']}`"
                           + (" (" + r["length"] + " B)" if r["length"] else "") + " · " + r["unit"]
                           for r in car["rows"] if r["key"] == s["key"]]
                cells.append("<br>".join(matches) or "미확인")
            text.append(table_row(s["label"], *cells))
        text.append("")
    return "\n".join(text)


def domestic_priority(base=BASE):
    """Rank nameplates once, keeping the sales data separate from head-unit variants."""
    def load(filename, columns):
        with (base / filename).open(encoding="utf-8-sig", newline="") as stream:
            reader = csv.DictReader(stream)
            if reader.fieldnames != columns.split():
                raise ValueError(filename)
            for row in reader:
                if None in row or any(not (v or "").strip() for k, v in row.items() if k != "record"):
                    raise ValueError(f"{filename} L{reader.line_num}")
                yield row

    cars, seen = {}, set()
    for row in load("sales-kr.csv", "brand model 2018 2019"):
        key = row["brand"], row["model"]
        if key in cars or key[0] not in ("현대", "기아"):
            raise ValueError(key)
        counts = [int(row[y]) for y in ("2018", "2019")]
        if min(counts) < 0:
            raise ValueError(key)
        cars[key] = dict(brand=key[0], model=key[1], sales=counts, total=sum(counts), units=[])
    for row in load("gen5-kr.csv", "brand model name package version unit state record"):
        key = row.pop("brand"), row.pop("model")
        entry = (key[0], row["package"], row["version"], row["unit"])
        if key not in cars or entry in seen or not re.search(r"\[(경제형|표준형|고급형) 5세대[\] ]", row["name"]):
            raise ValueError(entry)
        seen.add(entry)
        record = row["record"]
        if record and (not re.fullmatch(r"evidence/[a-z0-9-]+(?:/README)?\.md", record)
                       or not (base / record).is_file()):
            raise ValueError(record)
        cars[key]["units"].append(row)
    if not cars or not all(car["units"] for car in cars.values()):
        raise ValueError("배포 항목 누락")
    return sorted(cars.values(), key=lambda c: (-c["total"], c["model"]))


def priority_table(cars):
    units = [unit for car in cars for unit in car["units"]]
    linked = sum(bool(unit["record"]) for unit in units)
    lines = [HEADER, "# 현대·기아 국내 순정 5세대 분석 순서", "",
             "[차종·내비 모델 검색](priority.html) · [집계 기준과 출처](SALES_SOURCES.md) · "
             "[판매량 CSV](sales-kr.csv) · [내비 사양 CSV](gen5-kr.csv) · [신호 비교](README.md)", "",
             "2018~2019년 국내 **차명별 판매량** 합계가 큰 순서다. 동일 차명의 다른 세대와 내비 미장착 차량을 포함한다. "
             "5세대 내비의 실제 장착 대수와 사양별 판매량은 공개 자료에서 구분되지 않는다.", "",
             f"**{len(cars)}개 차명, {len(units)}개 세부 조합 중 {linked}개**에 확인 기록이 있다. "
             "배포 목록 대조만으로는 국내 마이컴의 신호나 내비 수신 여부를 알 수 없다. "
             "실차 지원 여부는 [REVIA 차종 목록](../../VEHICLE_DATA.md)에서 확인한다.", "",
             "| 순위 | 차명 | 2018년 | 2019년 | 합계 | 배포 항목 / 세부 조합 | 사양별 기록 |",
             "|---:|---|---:|---:|---:|---:|---|"]
    for i, car in enumerate(cars, 1):
        units = car["units"]
        groups = {}
        for r in units:
            if r["record"]:
                groups.setdefault((r["state"], r["record"]), []).append(r["unit"])
        records = []
        for (state, record), names in groups.items():
            label = f"`{names[0]}`" if len(names) == 1 else f"{len(names)}개 사양"
            records.append(f"[{label} {state}]({record})")
        lines.append(table_row(i, car["brand"] + " " + car["model"], *(f"{n:,}" for n in car["sales"]),
                               f"**{car['total']:,}**", f"{len({r['package'] for r in units})} / {len(units)}",
                               "<br>".join(records) or "대기"))
    return "\n".join(lines) + "\n"


def outputs():
    cars, signals = read_data()
    priority = domestic_priority()
    yield "PRIORITY.md", priority_table(priority)
    page = Path(__file__).with_name("vehicle_priority.html").read_text(encoding="utf-8")
    payload = json.dumps(priority, ensure_ascii=False, separators=(",", ":"))
    yield "priority.html", page.replace("/*DATA*/", payload.replace("<", r"\u003c"))
    yield "README.md", comparison(cars, signals)
    for car in cars:
        if car["rows"]:
            yield car["id"] + ".md", detailed(car, signals)
    data = json.dumps(dict(cars=cars, signals=signals), ensure_ascii=False, separators=(",", ":"))
    template = Path(__file__).with_suffix(".html").read_text(encoding="utf-8")
    yield "index.html", template.replace("/*DATA*/", data.replace("<", r"\u003c"))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    stale = []
    for name, content in outputs():
        path = BASE / name
        if args.check:
            if not path.is_file() or path.read_text(encoding="utf-8") != content:
                stale.append(name)
        else:
            path.write_text(content, encoding="utf-8")
    if stale:
        raise SystemExit("다시 생성할 문서 " + ", ".join(stale))
    print("차량 신호 자료와 비교표가 일치합니다.")


if __name__ == "__main__":
    main()
