# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Check the update-only release against the same filenames the installed clients use."""
import io
from pathlib import Path
import unittest
from unittest.mock import patch
import zipfile

from scripts import reproduce

ROOT = Path(__file__).resolve().parents[1]


def archive(files):
    data = io.BytesIO()
    with zipfile.ZipFile(data, "w") as z:
        for name, value in files.items():
            z.writestr(name, value)
    return data.getvalue()


class OtaReleaseTest(unittest.TestCase):
    def read_release(self, files, include_common=False):
        with patch.object(reproduce, "fetch", side_effect=lambda url: files[url.rsplit("/", 1)[1]]):
            return reproduce.release_bundle("v1.1.0" if include_common else "v1.0.0", include_common)

    def test_verify_ota_without_any_installer(self):
        apks = {"revia-update/" + app + ".apk": app.encode() for app, _ in reproduce.APPS}
        data = archive(apks)
        files = {"revia-usb-update.zip": data,
                 "SHA256SUMS.txt": (reproduce.sha256(data) + "  revia-usb-update.zip\n").encode()}
        self.assertEqual(self.read_release(files),
                         {name: reproduce.sha256(app.encode()) for app, name in reproduce.APPS})
        files["revia-usb-update.zip"] += b"changed"
        with self.assertRaisesRegex(SystemExit, "SHA256SUMS"):
            self.read_release(files)

    def test_separate_gps_download_is_required_only_when_requested(self):
        ota = archive({"revia-update/" + app + ".apk": app.encode() for app, _ in reproduce.APPS})
        gps = "REVIA-GPS-API17.apk"
        files = {"revia-usb-update.zip": ota,
                 "SHA256SUMS.txt": (reproduce.sha256(ota) + "  revia-usb-update.zip\n").encode()}
        self.assertNotIn(gps, self.read_release(files))
        with self.assertRaisesRegex(SystemExit, "no standalone GPS"):
            self.read_release(files, True)
        files[gps] = b"trial"
        digest = reproduce.sha256(files[gps])
        files["SHA256SUMS.txt"] += (digest + "  " + gps + "\n").encode()
        self.assertEqual(self.read_release(files, True)[gps], digest)
        files[gps] += b"changed"
        with self.assertRaisesRegex(SystemExit, "SHA256SUMS"):
            self.read_release(files, True)

    def test_missing_hub_stops_verification(self):
        data = archive({"revia-update/dashboard.apk": b"dashboard"})
        with self.assertRaisesRegex(SystemExit, "hub.apk"):
            self.read_release({"revia-usb-update.zip": data,
                               "SHA256SUMS.txt": (reproduce.sha256(data) + "  revia-usb-update.zip\n").encode()})

    def test_older_installer_only_release(self):
        payload = {name: app.encode() for app, name in reproduce.APPS}
        hashes = {name: reproduce.sha256(data) for name, data in payload.items()}
        payload["bundle.txt"] = "".join(f"{name}\tpkg\t1\t1.16.0\t{digest}\n" for name, digest in hashes.items())
        data = archive(payload)
        self.assertEqual(self.read_release({"revia-installer-linux.zip": data,
                                           "SHA256SUMS.txt": (reproduce.sha256(data) + "  revia-installer-linux.zip\n").encode()}),
                         hashes)

    def test_github_actions_builds_the_complete_release(self):
        workflows = ROOT / ".github/workflows"
        for path in workflows.glob("*.yml"):
            for line in path.read_text().splitlines():
                if line.strip().startswith("runs-on:"):
                    # Linux builds and tests stay on Ubuntu; the native Mac installer
                    # and universal USB tool use GitHub-hosted macOS runners.
                    self.assertIn(line.strip(), ("runs-on: ubuntu-latest", "runs-on: macos-latest"), path)
        release = (workflows / "release.yml").read_text()
        build = (ROOT / "scripts/build_release.sh").read_text()
        self.assertIn("runs-on: macos-latest", release)
        self.assertIn("bash scripts/build_full_release.sh", release)
        for secret in ("secrets.REVIA_OTA_KEY", "secrets.REVIA_ANDROID_KEYSTORE", "secrets.REVIA_ANDROID_KEYSTORE_PASSWORD"):
            self.assertIn(secret, release)
        for asset in ("revia-usb-update.zip", "revia-release-notes.bin", "SHA256SUMS.txt", "REVIA-GPS-API17.apk",
                      "revia-installer-android.apk", "revia-installer-linux.zip", "revia-installer-windows.zip", "revia-installer-mac.zip"):
            self.assertIn(asset, release)
        for forbidden in ["INSTALLER_KEYSTORE", "build_usb_tool.sh"]:
            self.assertNotIn(forbidden, release + build)
        self.assertIn("io.reikop.revia.dashboard.BundleCheck", build)
