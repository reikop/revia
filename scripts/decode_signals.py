#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""선택한 사양의 CAN 원문, 마이컴 메시지, C7 프레임과 LG IVI 데이터를 오프라인으로 대조한다."""
import argparse
import csv
import json
from pathlib import Path
import re
import zlib

if __package__:
    from .vehicle_signals import BASE, check_position, read_data
else:
    from vehicle_signals import BASE, check_position, read_data

HEADER = bytes.fromhex("ff 0b 8e 01 8b c7 01 00 c7")
LINEAR = re.compile(r"(?:x|int(\d+)\(x\))(?: × (\d+(?:\.\d+)?))?(?: ([+−]) (\d+(?:\.\d+)?))?")
LIMIT = 2 * 1024 * 1024
INVALID = {"EMS11.N": 65535, "CLU12.CF_Clu_Odometer": 0xffffff, "CLU11.CF_Clu_Vanz": 511,
           "SAS11.SAS_Angle": 0x7fff, "ESP12.CYL_PRES": 4095}


def routes(path):
    """A verified copy can have a known size but no matching CAN receive slot."""
    result = {}
    with path.open(encoding="utf-8-sig", newline="") as stream:
        for row in csv.DictReader(stream):
            if not row["8BC7_번호"]:
                continue
            number = int(row["8BC7_번호"], 16)
            address = None if row["CAN_ID"] == "미확인" else int(row["CAN_ID"], 16)
            size = int(row["최소길이(B)"])
            if (not 0 <= number <= 255 or (address is not None and not 0 <= address <= 0x7ff)
                    or not 1 <= size <= 8
                    or result.setdefault(number, (address, size)) != (address, size)):
                raise ValueError(f"하위 번호표 오류 {path.name} {number:#x}")
    if not result:
        raise ValueError(f"빈 하위 번호표 {path.name}")
    return result


def records(frame):
    """Match HscanFrameDecoder.analysis. Validate the whole frame before returning any records."""
    if len(frame) != 264 or not frame.startswith(HEADER):
        raise ValueError("C7 헤더 또는 길이 오류")
    xor = 0
    for value in frame:
        xor ^= value
    if xor:
        raise ValueError("C7 검사 바이트 오류")
    count = int.from_bytes(frame[9:11], "little")
    if not 1 <= count <= 84:
        raise ValueError("C7 레코드 수 오류")
    pos, batch = 11, []
    for _ in range(count):
        if pos + 2 > 263:
            raise ValueError("C7 레코드 누락")
        number, size = frame[pos:pos+2]
        pos += 2
        if not 1 <= size <= 8 or pos + size > 263:
            raise ValueError("C7 레코드 길이 오류")
        batch.append((number, frame[pos:pos+size]))
        pos += size
    if any(frame[pos:263]):
        raise ValueError("C7 패딩 오류")
    return batch


def extract(payload, parts):
    raw = 0
    for index, low, width in parts:
        raw = (raw << width) | ((payload[index] >> low) & ((1 << width) - 1))
    return raw


def convert(row, raw, data):
    """Only the explicit CAN formula vocabulary is accepted. Keep unavailable raw values for review."""
    field, rule, unit = row["field"], row["formula"], row["unit"]
    if unit == "km/h 또는 mph":
        unit = "mph" if data[2] & 2 else "km/h"
    if (raw == INVALID.get(field) or (row["key"].startswith("wheel_") and raw >= 16352)
            or (row["key"] == "ign_sw" and data[0] == 255)
            or all(b == 255 for b in data)):
        return None, unit
    if rule == "0 km/h · 1 mph":
        return ("km/h", "mph")[raw], unit
    if rule == "1 P · 2 R · 4 N · 8 D":
        return {1: "P", 2: "R", 4: "N", 8: "D"}.get(raw), unit
    match = LINEAR.fullmatch(rule)
    if not match:
        raise ValueError("등록되지 않은 CAN 변환식 " + rule)
    signed, scale, sign, offset = match.groups()
    if signed and raw & (1 << (int(signed) - 1)):
        raw -= 1 << int(signed)
    if scale:
        raw *= float(scale)
    if offset:
        raw += float(offset) * (-1 if sign == "−" else 1)
    return round(raw, 9), unit


class Decoder:
    def __init__(self, vehicle):
        self.vehicle = vehicle["id"]
        self.route = routes(BASE / vehicle["hscan"]) if vehicle.get("hscan") else {}
        self.fields = {}
        micom = {}
        for row in vehicle["rows"]:
            kind = row["kind"]
            if kind.startswith("마이컴 ") and row["address"] != "0x8BC7":
                # One message can be documented in two distribution files.
                key = row["address"], row["key"]
                shape = row["length"], row["position"], row["formula"]
                if key in micom:
                    if micom[key] != shape:
                        raise ValueError("마이컴 메시지 구성 불일치 " + self.vehicle)
                    continue
                micom[key] = shape
                kind = "마이컴"
            elif kind not in ("CAN 후보", "LG IVI"):
                continue
            address, size = int(row["address"], 16), int(row["length"])
            parts = check_position(row["position"], size)
            self.fields.setdefault((kind, address, size), []).append((row, parts))

    def message(self, address, payload, kind="CAN 후보"):
        fields = self.fields.get((kind, address, len(payload)))
        if not fields:
            raise ValueError(f"{self.vehicle}에서 확인되지 않은 {kind} 주소 또는 길이 {address:#x}, {len(payload)} B")
        result = []
        for row, parts in fields:
            raw = extract(payload, parts)
            item = dict(key=row["key"], field=row["field"], raw=raw)
            if kind == "CAN 후보":
                item["candidate"], item["unit"] = convert(row, raw, payload)
            elif kind == "마이컴" and row["key"] == "acc":
                item["acc_on"] = {0x8133: {1: False, 2: True}, 0x813D: {0: False, 1: True}}[address].get(raw)
            result.append(item)
        return dict(kind=kind, address=f"0x{address:03X}", fields=result)

    def record(self, number, payload):
        if number not in self.route:
            raise ValueError(f"{self.vehicle}에서 미확인인 하위 번호 {number:#x}")
        address, size = self.route[number]
        if len(payload) != size:
            raise ValueError(f"{self.vehicle} 하위 {number:#x}의 원문 길이는 {size} B")
        if address is None:
            return dict(number=f"0x{number:02X}", address=None, fields=[])
        # A confirmed copy route does not establish the meaning of any field.
        if ("CAN 후보", address, size) not in self.fields:
            return dict(number=f"0x{number:02X}", address=f"0x{address:03X}", fields=[])
        return dict(number=f"0x{number:02X}", **self.message(address, payload))

    def frame(self, frame):
        return [self.record(n, payload) for n, payload in records(frame)]


def report_frames(path):
    """Read local AnalysisLog text or its raw DEFLATE body, omitting identifying metadata."""
    with path.open("rb") as f:
        data = f.read(LIMIT + 1)
    if len(data) > LIMIT:
        raise ValueError("분석 파일 크기 초과")
    if not data.startswith(b"VNDIAG1 "):
        stream = zlib.decompressobj(-15)
        data = stream.decompress(data, LIMIT + 1)
        if len(data) > LIMIT or not stream.eof or stream.unused_data:
            raise ValueError("분석 파일 압축 형식 오류")
    lines = data.decode("utf-8").splitlines()
    if (len(lines) < 9 or lines[0] != "VNDIAG1 HSCAN2"
            or lines[6] != "columns interval group ms oem_speed_raw speed_age_ms c7_hex"
            or not lines[7].startswith("coverage ")):
        raise ValueError("HSCAN2 형식 오류")
    for line in lines[8:]:
        interval, group, ms, speed, age, frame = line.split()
        yield int(interval), int(ms), bytes.fromhex(frame)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    cars = {c["id"]: c for c in read_data()[0]
            if any(r["kind"] in ("CAN 후보", "LG IVI") or r["kind"].startswith("마이컴 ") for r in c["rows"])}
    parser.add_argument("vehicle", choices=cars)
    group = parser.add_mutually_exclusive_group(required=True)
    for name in ("can", "record", "lg", "micom"):
        group.add_argument("--" + name, nargs=2, metavar=("ID", "HEX"))
    group.add_argument("--frame", metavar="HEX")
    group.add_argument("--report", type=Path, metavar="HSCAN2")
    args = parser.parse_args()
    try:
        decoder = Decoder(cars[args.vehicle])
        if args.report:
            for interval, ms, frame in report_frames(args.report):
                print(json.dumps(dict(vehicle=args.vehicle, interval=interval, ms=ms,
                                      records=decoder.frame(frame)), ensure_ascii=False))
            return
        if args.frame is not None:
            result = decoder.frame(bytes.fromhex(args.frame))
        else:
            address, payload = args.can or args.record or args.lg or args.micom
            number, data = int(address, 0), bytes.fromhex(payload)
            if args.record:
                result = decoder.record(number, data)
            else:
                kind = "LG IVI" if args.lg else "마이컴" if args.micom else "CAN 후보"
                result = decoder.message(number, data, kind)
        print(json.dumps(dict(vehicle=args.vehicle, result=result), ensure_ascii=False, indent=2))
    except (ValueError, OSError, zlib.error) as exc:
        parser.error(str(exc))


if __name__ == "__main__":
    main()
