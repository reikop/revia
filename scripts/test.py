#!/usr/bin/env python3
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Run synthetic host tests without Android, private logs, network or ADB."""
import argparse
import os
import re
from pathlib import Path
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--java", default="java")
    args = parser.parse_args()
    found = shutil.which(args.java)
    if not found:
        raise SystemExit("JDK 17 java is required")
    java = Path(found).resolve()
    javac = java.with_name("javac.exe" if os.name == "nt" else "javac")
    hub = ROOT / "apps/hub/src/io/reikop/revia/carplayhub"
    sources = [ROOT / "shared/src/io/reikop/revia/vehicle/Telemetry.java", ROOT / "shared/src/io/reikop/revia/vehicle/Fmt.java",
               ROOT / "shared/src/io/reikop/revia/i18n/UiText.java",
               ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/HscanFrameDecoder.java",
               ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/TrialSignals.java",
               ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/AdaptiveSignals.java",
               ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/TmSignals.java",
               ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/AnalysisLog.java",
               ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/VehicleProduct.java",
               ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/TyrePoll.java",
               ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/NaviOsdRequest.java", ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/OsdSlots.java",
               ROOT / "shared/src/io/reikop/revia/vehicle/OsdSkin.java", ROOT / "shared/src/io/reikop/revia/vehicle/NaviTurn.java",
               ROOT / "shared/src/io/reikop/revia/vehicle/NaviLanes.java", ROOT / "shared/src/io/reikop/revia/vehicle/NaviSafety.java",
               ROOT / "shared/src/io/reikop/revia/vehicle/RoadAhead.java"]
    sources += [ROOT / "apps/dashboard/src/io/reikop/revia/dashboard" / (name + ".java")
                for name in ("Gen5Profile", "Gen5Profiles", "Gen5Stream")]
    sources += [hub / (name + ".java") for name in ("RadioTrial", "BluetoothSession", "RebootRequest", "QuickEntryPolicy", "BrightnessProfiles")]
    sources.append(ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/CommonSignals.java")
    sources += [ROOT / "shared/src/io/reikop/revia/common" / name for name in
                ("Models.java", "UnitIdentity.java", "SpeedProbe.java", "GpsTrip.java")]
    tests = sorted((ROOT / "tests").glob("*Test.java"))
    sources += [ROOT / "shared/src/io/reikop/revia/diagnostics/ErrorLog.java", ROOT / "shared/src/io/reikop/revia/vehicle/DashboardPage.java", ROOT / "shared/src/io/reikop/revia/vehicle/HeaderClock.java",
                ROOT / "shared/src/io/reikop/revia/vehicle/TaxiMeter.java"]
    # Pure-Java parts ported from the i30 PD build (sung9155/i30-pd-dashboard, MIT) and their tests.
    sources += [ROOT / "shared/src/io/reikop/revia/vehicle" / (name + ".java") for name in
                ("Gen5Can","LgReadings","DriveSignals","DriveFeed","NaviTrip", "RacerGauges", "EcoReadings", "DashMotion", "DragTrace", "DragBoard", "DeckMotion", "AmpSpectrum", "VehicleEq", "EqCurve", "AmpEq", "AmpQueue", "TapePalette", "GuideLayout", "MediaState", "FloatBounds", "OverviewLayout", "VehicleProfile", "ShiftGuide", "Theme", "Records", "SettingsBackup", "DriveStats", "DriveMeasurements", "GearRatios", "ShiftCoach", "RevMatch", "DayNight", "DayPhase", "Tiles", "TaxiTariff", "TaxiZones", "TaxiZoneData", "DriveModes", "SpeedChime")]
    # 설정 → 글꼴: the font reader and the system font change (FontManager runs it on the head unit).
    sources += [ROOT / "shared/src/io/reikop/revia/vehicle" / (name + ".java") for name in ("FontFile", "SystemFonts", "BundledFonts", "RecordedEngine", "EngineSamplePack", "EnginePackZip", "SoundYield")]
    # Circuit screen: the circuits (OpenStreetMap, ODbL), lap detection and the lap clock (i30 PD build v1.17.7).
    sources += [ROOT / "shared/src/io/reikop/revia/vehicle" / (name + ".java") for name in ("Circuits", "DriveRoad", "DriveBoard", "RankingRefresh", "DriveData", "CircuitData", "CircuitLap", "GpsFix", "CircuitSession", "CornerPeaks", "LapTimer", "TrackPath", "LapBoard", "LapLog", "CourseRecorder", "NmeaGps")]
    # USB 업데이트: the signed bundle manifest and the APK checks My Apps runs before installing.
    sources += [ROOT / "apps/hub/src/io/reikop/revia/carplayhub/usb/UsbBundle.java"]
    # 휴대폰 OTA: rebuilding the new APK from the installed one with only the changed ranges fetched.
    sources += [ROOT / "pan/src/ApkDelta.java", ROOT / "pan/src/ReleaseFile.java", ROOT / "apps/hub/src/io/reikop/revia/carplayhub/usb/UsbUpdateKey.java"]
    # 내비 패치: the patch maker and the V1 signer, with dexlib2 (third_party/dexlib2)
    sources += [ROOT / "apps/dashboard/src/io/reikop/revia/navipatch" / (name + ".java") for name in ("NaviPatcher", "ApkV1Signer", "ManifestVersion", "BluetoothPatcher", "ArscBools", "QrCode", "DiagReport")]
    sources += [ROOT / "webapp/src/LocalQr.java"]   # DiagReportTest compares the two QR encoders
    sources += [ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/NaviRecord.java"]
    libs = os.pathsep.join(str(ROOT / "third_party/dexlib2" / n) for n in ("dexlib2-2.5.2.jar", "guava-27.1-android.jar", "failureaccess-1.0.1.jar"))
    sources += [ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/WebVault.java"]
    sources += [ROOT / "scripts/VehicleReplay.java"]
    sources += tests
    with tempfile.TemporaryDirectory(prefix="vn-public-tests-") as temporary:
        subprocess.run([str(javac), "-encoding", "UTF-8", "-nowarn", "-cp", libs, "-d", temporary,
                        *map(str, sources)], check=True)
        for test in tests:
            # License headers may appear before the package declaration.
            package = re.search(r"^\s*package\s+([\w.]+)\s*;", test.read_text(encoding="utf-8"), re.MULTILINE)
            cls = (package.group(1) + "." if package else "") + test.stem
            subprocess.run([str(java), "-ea", "-Dvn.root=" + str(ROOT), "-cp", temporary + os.pathsep + libs, cls], check=True)
    print("PASS: " + str(len(tests)) + " synthetic host test programs. Vehicle operation is outside this scope.")


if __name__ == "__main__":
    main()
