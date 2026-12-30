# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""The public repository carries a summary. Detailed firmware analysis stays private."""
import json
from pathlib import Path
import re
import unittest

from scripts import gen5_list

ROOT = Path(__file__).resolve().parents[1]
DETAIL = re.compile(r'0x[0-9A-Fa-f]{2,}|_[0-9a-f]{4}_b')


class SignalSummaryTest(unittest.TestCase):
    def test_page_uses_the_reviewed_summary(self):
        records = list(gen5_list.entries(json.loads((ROOT / 'docs/gen5.json').read_text('utf-8'))))
        page = (ROOT / 'docs/index.html').read_text('utf-8')
        data = page.split('<script type="application/json" id="signal-data">')[1].split('</script>')[0]
        self.assertEqual(json.loads(data), gen5_list.comparison(records))
        self.assertNotRegex(data.lower(), '마이컴|micom')
        self.assertNotRegex(data, DETAIL)

    def test_trials_match_the_summary(self):
        table = (ROOT / 'docs/SIGNALS.md').read_text('utf-8')
        java = (ROOT / 'apps/dashboard/src/io/reikop/revia/dashboard/Gen5Profiles.java').read_text('utf-8')
        names = re.findall(r'new Gen5Profile\("[a-z0-9-]+", "([^"]+)", "([^"]+)"', java)
        self.assertEqual(re.findall(r'^\| (?!차종)([^|]+) \| ([^|]+) \| [○—]', table, re.M), names)
        self.assertNotRegex(table, DETAIL)

    def test_detailed_analysis_is_not_published(self):
        self.assertFalse((ROOT / 'docs/compatibility/signals').exists())
        for name in ('vehicle_signals.py', 'gen5_profiles.py', 'gen5_compare.py', 'decode_signals.py', 'micom_matches.py'):
            self.assertFalse((ROOT / 'scripts' / name).exists(), name)


if __name__ == '__main__':
    unittest.main()
