# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Verify REVIA notices against the inputs used by all three APKs."""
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
    def test_official_license_and_separate_permission(self):
        # Complete download from https://polyformproject.org/licenses/strict/1.0.0.txt
        self.assertEqual(hashlib.sha256((ROOT / 'LICENSE').read_bytes()).hexdigest(),
                         'e2361f52ad5be22b937a6e983c824a534c5cffa454b6c34af2f8ce0c2cdf7c1a')
        notice = (ROOT / 'ADDITIONAL_PERMISSION.md').read_text(encoding='utf-8')
        self.assertNotRegex(notice, '[가-힣]')
        text = ' '.join(notice.split())
        for part in ('Copyright (c) 2026 reikop', '[PolyForm Strict License 1.0.0](LICENSE)',
                     'your own noncommercial use on your own vehicle and your own devices',
                     'building the changed version and installing it on them',
                     'does not include distributing a changed version or any part of it',
                     'GNU GPL version 3', 'MIT-licensed project'):
            self.assertIn(part, text)

    def test_attribution_and_prior_grants(self):
        credit = 'REVIA © 2026 reikop — https://github.com/reikop/revia'
        for name in ('README.md', 'README_en.md', 'NOTICE.md'):
            text = (ROOT / name).read_text(encoding='utf-8')
            self.assertIn(credit, text, name)
            self.assertIn('](LICENSE)', text, name)
            self.assertIn('](ADDITIONAL_PERMISSION.md)', text, name)
        for app in ('dashboard', 'hub', 'common'):
            files = legal_files(app)
            self.assertEqual(files['assets/licenses/LICENSE.txt'], ROOT / 'LICENSE')
            self.assertEqual(files['assets/licenses/ADDITIONAL_PERMISSION.md'], ROOT / 'ADDITIONAL_PERMISSION.md')
            self.assertEqual(files['assets/licenses/NOTICE.md'], ROOT / 'NOTICE.md')
            mit = files['assets/licenses/MIT-Veloster-N-and-i30-PD.txt'].read_text()
            for name in ('Veloster N Dashboard contributors', 'sung9155', 'Permission is hereby granted'):
                self.assertIn(name, mit)
        files = legal_files('dashboard')
        self.assertIn('Jihoon Seo', files['assets/licenses/MIT-de22ev-ves.txt'].read_text())
        self.assertIn('Ben Gruver', files['assets/licenses/dexlib2.txt'].read_text())

    def test_release_links_to_the_built_revision(self):
        release = (ROOT / '.github/workflows/release.yml').read_text()
        self.assertIn('$BASE/archive/$GITHUB_SHA.zip', release)
        for path in ('LICENSE', 'ADDITIONAL_PERMISSION.md', 'NOTICE.md', 'docs/BUILD.md'):
            self.assertIn('$BASE/blob/$GITHUB_SHA/' + path, release)
