"""Owner installer packaging: every release ZIP carries both app APKs with bundle.txt; no ADB or vehicle access."""
import hashlib
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import time
import unittest
import zipfile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))
import apk_info  # noqa: E402
import package_installer  # noqa: E402

# Binary XML from aapt2. These fixtures contain no DEX files or signatures.
FIXTURES = ROOT / "tests/fixtures/manifest"
DASH = FIXTURES / "dashboard.axml"
HUB = FIXTURES / "carplayhub.axml"
ON_MAC = sys.platform == "darwin" and shutil.which("osacompile") and shutil.which("codesign")


def kit(directory, dash=DASH, hub=HUB):
    for name, manifest in [("REVIA-API17.apk", dash), ("REVIA-My-Apps-API17.apk", hub)]:
        with zipfile.ZipFile(directory / name, "w") as apk:
            apk.writestr("AndroidManifest.xml", manifest.read_bytes())
    return directory


class ApkInfoTest(unittest.TestCase):
    def test_manifest_package_and_versions(self):
        with tempfile.TemporaryDirectory() as t:
            apks = kit(Path(t))
            for name, package in apk_info.BUNDLE:
                info = apk_info.manifest(apks / name)
                self.assertEqual(info["package"], package)
                self.assertEqual(info["versionCode"], "1")
                self.assertEqual(info["versionName"], "1.0.0")

    def test_bundle_lines(self):
        with tempfile.TemporaryDirectory() as t:
            text = apk_info.bundle(kit(Path(t)))
            digest = apk_info.sha256(Path(t) / "REVIA-My-Apps-API17.apk")
        rows = [l.split("\t") for l in text.splitlines() if not l.startswith("#")]
        self.assertEqual([r[0] for r in rows], ["REVIA-API17.apk", "REVIA-My-Apps-API17.apk"])
        self.assertEqual(rows[0][1:4], ["io.reikop.revia.dashboard", "1", "1.0.0"])
        self.assertEqual(rows[1][4], digest)


class PackagingRefusesTest(unittest.TestCase):
    def test_refuses_without_apks(self):
        with tempfile.TemporaryDirectory() as t:
            empty, out = Path(t) / "apks", Path(t) / "out"
            empty.mkdir()
            with self.assertRaisesRegex(ValueError, "missing bundled APK"):
                package_installer.package(empty, out)
            self.assertFalse(out.exists() and any(out.iterdir()), "nothing may be written")

    def test_refuses_without_apks_argument(self):
        r = subprocess.run([sys.executable, str(ROOT / "scripts/package_installer.py"), "--out", "x"], capture_output=True, text=True)
        self.assertNotEqual(r.returncode, 0)
        self.assertIn("--apks", r.stderr)

    def test_refuses_wrong_package(self):
        with tempfile.TemporaryDirectory() as t:
            apks = kit(Path(t), dash=HUB)   # '내 앱' under the dashboard's name
            with self.assertRaisesRegex(ValueError, "expected io.reikop.revia.dashboard"):
                package_installer.package(apks, Path(t) / "out")

    def test_refuses_non_apk(self):
        with tempfile.TemporaryDirectory() as t:
            apks = kit(Path(t))
            (apks / "REVIA-My-Apps-API17.apk").write_bytes(b"<html>404</html>")
            with self.assertRaisesRegex(ValueError, "not an APK"):
                package_installer.package(apks, Path(t) / "out")


@unittest.skipUnless(ON_MAC, "the mac .app needs osacompile and codesign")
class PackagingTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.tmp = tempfile.TemporaryDirectory()
        t = Path(cls.tmp.name)
        (t / "apks").mkdir()
        cls.apks = kit(t / "apks")
        cls.out = t / "out"
        cls.assets = package_installer.package(cls.apks, cls.out)

    @classmethod
    def tearDownClass(cls):
        cls.tmp.cleanup()

    def test_assets_and_sums(self):
        names = [a.name for a in self.assets]
        self.assertEqual(names, ["revia-installer-windows.zip", "revia-installer-mac.zip", "revia-installer-linux.zip", "SHA256SUMS.txt"])
        sums = (self.out / "SHA256SUMS.txt").read_text().splitlines()
        for line, asset in zip(sums, self.assets):
            self.assertEqual(line, hashlib.sha256(asset.read_bytes()).hexdigest() + "  " + asset.name)
        self.assertFalse(list(self.out.glob("*-API17.apk")), "raw APKs are not release assets")

    def test_every_zip_bundles_the_apks(self):
        bundle = apk_info.bundle(self.apks)
        for os_name in ("windows", "mac", "linux"):
            with zipfile.ZipFile(self.out / ("revia-installer-" + os_name + ".zip")) as z:
                self.assertEqual(z.read("bundle.txt").decode(), bundle, os_name)
                self.assertEqual(z.read("REVIA-API17.apk"), (self.apks / "REVIA-API17.apk").read_bytes(), os_name)
                self.assertEqual(z.read("REVIA-My-Apps-API17.apk"), (self.apks / "REVIA-My-Apps-API17.apk").read_bytes(), os_name)
        with zipfile.ZipFile(self.out / "revia-installer-windows.zip") as z:
            names = set(z.namelist())
            self.assertTrue({"REVIA설치.cmd", "gui.ps1", "install.ps1", "설치.cmd", "installer.ico"} <= names)
            self.assertEqual(z.read("installer.ico"), (ROOT / "installer/icon/installer.ico").read_bytes(), "the installers' one icon")
            self.assertTrue(z.read("gui.ps1").startswith(b"\xef\xbb\xbf") and b"\r\n" in z.read("gui.ps1"))
        with zipfile.ZipFile(self.out / "revia-installer-linux.zip") as z:
            self.assertEqual(z.getinfo("install.sh").external_attr >> 16 & 0o777, 0o755)

    def test_mac_zip_app(self):
        app = "REVIA 설치.app/Contents/"
        with zipfile.ZipFile(self.out / "revia-installer-mac.zip") as z:
            names = set(z.namelist())
            for n in ("Info.plist", "MacOS/applet", "Resources/Scripts/main.scpt", "_CodeSignature/CodeResources",
                      "Resources/kit/설치.command", "Resources/kit/bundle.txt", "Resources/kit/REVIA-API17.apk"):
                self.assertIn(app + n, names)
            self.assertEqual(z.getinfo(app + "MacOS/applet").external_attr >> 16 & 0o111, 0o111)
            self.assertIn("설치.command", names)
            self.assertEqual(z.read(app + "Resources/applet.icns"), (ROOT / "installer/icon/installer.icns").read_bytes(), "the installers' one icon")
            with tempfile.TemporaryDirectory() as t:
                z.extractall(t)
                for info in z.infolist():   # zipfile drops modes; put them back as unzip/Finder would
                    os.chmod(Path(t) / info.filename, info.external_attr >> 16 & 0o777 or 0o644)
                a = Path(t) / "REVIA 설치.app"
                subprocess.run(["codesign", "--verify", "--deep", "--strict", str(a)], check=True)
                plist = subprocess.run(["plutil", "-extract", "LSMinimumSystemVersion", "raw", str(a / "Contents/Info.plist")],
                                       capture_output=True, text=True, check=True).stdout.strip()
                self.assertEqual(plist, "11.0")
                if os.environ.get("VN_SKIP_GUI_SMOKE") != "1":
                    self.smoke(a, Path(t) / "smoke.txt")

    def smoke(self, app, marker):
        """Opens the window and closes it again (VN_GUI_SMOKE): the window exists and shows the bundled versions."""
        p = subprocess.Popen([str(app / "Contents/MacOS/applet")], env=dict(os.environ, VN_GUI_SMOKE=str(marker), REVIA_LANG="ko"),
                             stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        try:
            p.wait(timeout=40)
        except subprocess.TimeoutExpired:
            p.kill()
            self.fail("the window installer did not close in smoke mode")
        text = marker.read_text(encoding="utf-8")
        self.assertIn("REVIA 설치", text)
        self.assertIn("이 설치기에 든 버전: REVIA 1.0.0 · '내 앱' 1.0.0", text)


if __name__ == "__main__":
    unittest.main()
