# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Offline checks for the archive writer. EnginePackCheck exercises the public asset."""
import hashlib
import os
import tempfile
import unittest
import zipfile
from pathlib import Path
from unittest.mock import patch

from scripts import prepare_nemesis_audio as audio


class EngineArchiveTest(unittest.TestCase):
    def test_archive_pin_matches_dashboard(self):
        service = (audio.ROOT / 'pan/src/EnginePackService.java').read_text(encoding='utf-8')
        self.assertIn('SHA256="' + audio.PACK_SHA256 + '"', service)

    def test_archive_is_pinned_reproducible_and_never_overwrites(self):
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp) / 'pack'
            folder.mkdir()
            b = folder / 'b.pcm'
            a = folder / 'a.pcm'
            b.write_bytes(b'B')
            a.write_bytes(b'A')
            dest = folder.parent / 'test.zip'
            with self.assertRaisesRegex(ValueError, 'differs'):
                audio.archive_pack(folder, dest)
            self.assertFalse(dest.exists())
            expected = folder.parent / 'reference.zip'
            with zipfile.ZipFile(expected, 'w') as z:
                for name in ('a.pcm', 'b.pcm'):
                    info = zipfile.ZipInfo(name, (2026, 12, 19, 0, 0, 0))
                    info.create_system = 3
                    info.external_attr = 0o644 << 16
                    z.writestr(info, (folder / name).read_bytes(), compress_type=zipfile.ZIP_DEFLATED)
            digest = hashlib.sha256(expected.read_bytes()).hexdigest()
            with patch.object(audio, 'PACK_SHA256', digest):
                os.utime(a, (1, 1))
                audio.archive_pack(folder, dest)
                self.assertEqual(dest.read_bytes(), expected.read_bytes())
                with self.assertRaises(FileExistsError):
                    audio.archive_pack(folder, dest)
