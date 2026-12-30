#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Identify a unit from saved properties or one explicitly named, authorized ADB device. No installation."""
import argparse
from pathlib import Path
import re
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
SHARED = ROOT / "shared/src/io/reikop/revia"
LG_CAR_TYPE = "misc.configuration.carType"
KEYS = ("ro.product.name", "ro.product.device", "ro.product.model", "ro.product.brand",
        "ro.product.manufacturer", "ro.product.name2", "ro.mobis.onebindir",
        "ro.product.vehicleinfo1", "ro.product.vehicleinfo2", LG_CAR_TYPE)


def properties(lines):
    fields = {}
    for line in lines:
        match = re.fullmatch(r"\[([^]]+)\]:\s*\[([^]]*)\]", line.strip())
        if match:
            key, value = match.groups()
        else:
            key, _, value = line.strip().partition("=")
        if key in KEYS:
            fields[key] = value
    return fields


def read_unit(serial):
    def adb(*args):
        # Do not capture full getprop, device lists, logs, VIN or identifiers.
        result = subprocess.run(["adb", "-s", serial, *args], timeout=10, capture_output=True,
                                encoding="utf-8", errors="replace")
        return result.stdout.strip() if result.returncode == 0 else ""

    if adb("get-state") != "device":
        raise SystemExit("ADB device unavailable or unauthorized.")
    fields = {key: adb("shell", "getprop", key) for key in KEYS if key != LG_CAR_TYPE}
    if any(fields[key].lower() == "koecn" for key in ("ro.product.name", "ro.product.device")):
        fields[LG_CAR_TYPE] = adb("shell", "getprop", LG_CAR_TYPE)
    if "library:com.lge.ivi" in adb("shell", "pm", "list", "libraries").splitlines():
        fields["lgLibrary"] = "yes"
    else:
        packages = adb("shell", "pm", "list", "packages", "-s", "com.lge.ivi.").splitlines()
        if any("package:com.lge.ivi." + name in packages for name in ("allmenus", "mymenu")):
            fields["lgApp"] = "yes"
    return fields


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    source = parser.add_mutually_exclusive_group(required=True)
    source.add_argument("--properties", type=Path, help="local getprop or build.prop text")
    source.add_argument("--serial", help="authorized ADB serial to query using read-only shell commands")
    parser.add_argument("--lang", choices=("ko", "en"), default="ko")
    args = parser.parse_args()
    if args.properties:
        with args.properties.open(encoding="utf-8", errors="replace") as file:
            fields = properties(file)
    else:
        fields = read_unit(args.serial)
    data = "".join(f"{k}={v}\n" for k, v in fields.items() if re.fullmatch(r"[A-Za-z0-9 ._-]{1,80}", v))
    with tempfile.TemporaryDirectory(prefix="revia-identity-") as tmp:
        sources = [SHARED / "common/Models.java", SHARED / "common/UnitIdentity.java",
                   SHARED / "i18n/UiText.java", ROOT / "scripts/IdentifyVehicle.java"]
        subprocess.run(["javac", "-encoding", "UTF-8", "-d", tmp, *sources], check=True)
        subprocess.run(["java", "-Dfile.encoding=UTF-8", "-cp", tmp, "io.reikop.revia.common.IdentifyVehicle",
                        args.lang], input=data, encoding="utf-8", check=True)


if __name__ == "__main__":
    try:
        main()
    except (OSError, subprocess.TimeoutExpired, subprocess.CalledProcessError) as error:
        raise SystemExit("Unable to read the input or run adb / JDK 17 (" + type(error).__name__ + ").")
