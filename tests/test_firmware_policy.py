"""Firmware identifiers are diagnostic information, never feature prerequisites."""
from pathlib import Path
import re
import unittest


ROOT = Path(__file__).resolve().parents[1]
CAR_SOURCES = ("apps", "shared/src", "pan/src", "webapp/src")
FIRMWARE = re.compile(
    r"\b(?:Build\s*\.\s*(?:DISPLAY|FINGERPRINT|ID|TIME)|VERSION\s*\.\s*INCREMENTAL)\b"
    r"|\bro\.build\.(?:display\.id|fingerprint|id|date(?:\.utc)?|version\.incremental)\b|eng\.vmadmin\."
)
DIAGNOSTICS = "apps/dashboard/src/io/reikop/revia/navipatch/BluetoothDiag.java"


class FirmwarePolicyTest(unittest.TestCase):
    def test_car_features_do_not_depend_on_firmware_identity(self):
        violations = []
        for source in CAR_SOURCES:
            for path in sorted((ROOT / source).rglob("*.java")):
                relative = path.relative_to(ROOT).as_posix()
                code = path.read_text(encoding="utf-8")
                if relative == DIAGNOSTICS:
                    # The Bluetooth report prints the build in its header.
                    code = code.replace('.append(Build.DISPLAY)', '').replace(
                        '.append(Build.VERSION.INCREMENTAL)', '')
                for match in FIRMWARE.finditer(code):
                    line = code.count("\n", 0, match.start()) + 1
                    violations.append(f"{relative}:{line} {match.group()}")
        self.assertEqual(violations, [], "Check the required service, file or response instead.")

    def test_installers_keep_firmware_properties_in_diagnostics(self):
        # The fake ADB suites also check which properties each mode actually reads.
        diagnostics = {
            "installer/설치.command": r'^if \[ -n "\$DIAG" \]; then\n.*?^fi$',
            "installer/install.ps1": r'^if\(\$Diag\)\{\s*\$keys \+= @\(.*?\)\s*^\}$',
            "installer/android/src/io/reikop/revia/installer/Flow.java":
                r'static final String\[\] PROPS = \{[^}]+\};',
        }
        for name, block in diagnostics.items():
            with self.subTest(installer=name):
                code = (ROOT / name).read_text(encoding="utf-8-sig")
                match = re.search(block, code, re.MULTILINE | re.DOTALL)
                self.assertIsNotNone(match)
                self.assertEqual(FIRMWARE.findall(match.group()), [
                    "ro.build.version.incremental", "ro.build.fingerprint"])
                self.assertNotRegex(code[:match.start()] + code[match.end():], FIRMWARE)

    def test_desktop_ui_and_optional_tools_ignore_firmware(self):
        for name in ("installer/mac/gui.js", "installer/gui.ps1",
                     "scripts/install.py", "scripts/menu_entry.py"):
            with self.subTest(source=name):
                code = (ROOT / name).read_text(encoding="utf-8-sig")
                self.assertNotRegex(code, FIRMWARE)
                self.assertNotRegex(code, r"""['"]incremental['"]""")
