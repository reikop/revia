"""Check the public gallery and the branding used in the two apps."""
from pathlib import Path
import re
import unittest


ROOT = Path(__file__).resolve().parents[1]


class ReviaBrandTest(unittest.TestCase):
    def test_launcher_and_wordmark(self):
        icon = "res/drawable-nodpi/ic_launcher.png"
        self.assertEqual((ROOT / "apps/dashboard" / icon).read_bytes(),
                         (ROOT / "apps/hub" / icon).read_bytes())
        web = (ROOT / "webapp/assets/n-drive.svg").read_text(encoding="utf-8")
        dark = (ROOT / "docs/images/revia-dark.svg").read_text(encoding="utf-8")
        self.assertEqual(web.replace(' class="ignitionTitle"', ''), dark)

    def test_public_screens(self):
        pages = (ROOT / "docs/site.js").read_text(encoding="utf-8")
        names = re.findall(r'^  \["(\d\d-[\w-]+)"', pages, re.MULTILINE)
        self.assertEqual(len(set(names)), 21)
        for lang, filename in [('ko', 'README.md'), ('en', 'README_en.md')]:
            text = (ROOT / filename).read_text(encoding="utf-8")
            for name in names:
                path = f"docs/images/screens/{lang}/{name}.png"
                self.assertTrue((ROOT / path).is_file(), path)
                self.assertIn(path, text)
            for style in ("dark", "light"):
                path = f"docs/images/revia-{style}.svg"
                self.assertIn(path, text)
                self.assertTrue((ROOT / path).is_file(), path)
