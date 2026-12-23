# REVIA © 2026 reikop — https://github.com/reikop/revia
# GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
"""Verify REVIA notices against the same inputs used by the two APKs."""
import hashlib
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'scripts'))
try:
    from scripts.build import legal_files
finally:
    sys.path.pop(0)


class LicenseTests(unittest.TestCase):
    def test_attribution_and_prior_grants(self):
        credit = 'REVIA © 2026 reikop — https://github.com/reikop/revia'
        for name in ('README.md', 'README_en.md', 'NOTICE.md', 'ATTRIBUTION.md'):
            self.assertIn(credit, (ROOT / name).read_text(), name)
        for app in ('dashboard', 'hub'):
            files = legal_files(app)
            self.assertEqual(files['assets/licenses/ATTRIBUTION.md'], ROOT / 'ATTRIBUTION.md')
            self.assertEqual(files['assets/licenses/NOTICE.md'], ROOT / 'NOTICE.md')
            gpl = files['assets/licenses/GPL-3.0.txt'].read_bytes()
            self.assertEqual(hashlib.sha256(gpl).hexdigest(),
                             '3972dc9744f6499f0f9b2dbf76696f2ae7ad8af9b23dde66d6af86c9dfb36986')
            mit = files['assets/licenses/MIT-Veloster-N-and-i30-PD.txt'].read_text()
            for name in ('Veloster N Dashboard contributors', 'sung9155', 'Permission is hereby granted'):
                self.assertIn(name, mit)
        files = legal_files('dashboard')
        self.assertIn('Jihoon Seo', files['assets/licenses/MIT-de22ev-ves.txt'].read_text())
        self.assertIn('Ben Gruver', files['assets/licenses/dexlib2.txt'].read_text())

    def test_release_links_to_the_built_revision(self):
        release = (ROOT / '.github/workflows/release.yml').read_text()
        self.assertIn('$BASE/archive/$GITHUB_SHA.zip', release)
        for path in ('LICENSE', 'ATTRIBUTION.md', 'NOTICE.md', 'docs/BUILD.md'):
            self.assertIn('$BASE/blob/$GITHUB_SHA/' + path, release)
