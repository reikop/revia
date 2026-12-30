# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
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
        for name in ('README.md', 'README_en.md', 'NOTICE.md'):
            self.assertIn(credit, (ROOT / name).read_text(), name)
        for app in ('dashboard', 'hub'):
            files = legal_files(app)
            self.assertEqual(files['assets/licenses/NOTICE.md'], ROOT / 'NOTICE.md')
            text = files['assets/licenses/LICENSE.txt'].read_text()
            for part in ('Copyright (c) 2026 reikop', 'GNU GPL version 3', 'Additional permission for private changes'):
                self.assertIn(part, text)
            # The PolyForm Strict 1.0.0 text must stay verbatim.
            polyform = text[text.index('# PolyForm Strict License 1.0.0'):]
            self.assertEqual(hashlib.sha256(polyform.encode()).hexdigest(), '9eb48619fbc193ab7bb327b090cfcc703000265b83e670f81f231d0b1c43c56e')
            mit = files['assets/licenses/MIT-Veloster-N-and-i30-PD.txt'].read_text()
            for name in ('Veloster N Dashboard contributors', 'sung9155', 'Permission is hereby granted'):
                self.assertIn(name, mit)
        files = legal_files('dashboard')
        self.assertIn('Jihoon Seo', files['assets/licenses/MIT-de22ev-ves.txt'].read_text())
        self.assertIn('Ben Gruver', files['assets/licenses/dexlib2.txt'].read_text())

    def test_release_links_to_the_built_revision(self):
        release = (ROOT / '.github/workflows/release.yml').read_text()
        self.assertIn('$BASE/archive/$GITHUB_SHA.zip', release)
        for path in ('LICENSE', 'NOTICE.md', 'docs/BUILD.md'):
            self.assertIn('$BASE/blob/$GITHUB_SHA/' + path, release)
