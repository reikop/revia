# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
import hashlib
from pathlib import Path
import tempfile
import unittest

from scripts import micom_matches


class MicomMatchesTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.base = Path(temp.name)
        self.first, self.copy = self.base / "first.bin", self.base / "copy.bin"
        for path in (self.first, self.copy):
            path.write_bytes(b"abcd")
        self.digest = hashlib.sha256(b"abcd").hexdigest()
        self.doc = self.base / "evidence/test/README.md"
        self.doc.parent.mkdir(parents=True)
        self.doc.write_text(self.digest)
        self.manifest = self.base / "micom-hashes.csv"
        self.header = "scope,bytes,sha256,evidence,variant\n"
        self.manifest.write_text(self.header + f"standalone,4,{self.digest},test,STD\n")

    def test_full_file_identity(self):
        def actions(scope):
            return [r[0] for r in micom_matches.compare([self.first, self.copy], scope, self.base)]
        self.assertEqual(actions("standalone"), ["REUSE", "REUSE"])
        self.assertEqual(actions("partition"), ["NEW", "DUPLICATE"])
        self.manifest.write_text(self.header + f"partition,4,{self.digest},test,MICO\n")
        self.assertEqual(actions("partition"), ["PARTITION", "PARTITION"])
        self.manifest.write_text(self.header + f"partition,,{self.digest},test,MICO\n")
        self.assertEqual(actions("partition"), ["PARTITION", "PARTITION"])
        self.assertEqual(actions("standalone"), ["NEW", "DUPLICATE"])
        self.manifest.write_text(self.header + f"standalone,5,{self.digest},test,STD\n")
        self.assertEqual(actions("standalone"), ["NEW", "DUPLICATE"])
        self.copy.write_bytes(b"abce")
        self.assertEqual(actions("standalone"), ["NEW", "NEW"])

    def test_mico_blocks_are_compared_separately(self):
        block = bytes(2 * 1024 * 1024)
        digest = hashlib.sha256(block).hexdigest()
        self.doc.write_text(digest)
        self.manifest.write_text(self.header + f"mico-block,{len(block)},{digest},test,JA\n")
        self.first.write_bytes(block)
        def action(scope):
            return next(micom_matches.compare([self.first], scope, self.base))[0]
        self.assertEqual(action("mico-block"), "REUSE")
        self.assertEqual(action("partition"), "NEW")
        self.assertEqual(action("standalone"), "NEW")
        for data in (block[:len(block) // 2], bytes(48) + block):
            self.first.write_bytes(data)
            with self.assertRaises(ValueError):
                action("mico-block")

    def test_no_reuse_without_matching_evidence(self):
        self.doc.write_text("no hash")
        with self.assertRaises(ValueError):
            list(micom_matches.compare([self.first], base=self.base))

    def test_exclude_containers_and_empty_files(self):
        for filename in ("upgrade.lgk", "car.ver", "06_MICO_micom.bin", "empty.bin"):
            path = self.base / filename
            path.write_bytes(b"" if filename == "empty.bin" else b"abcd")
            with self.subTest(path=path), self.assertRaises(ValueError):
                list(micom_matches.compare([path], base=self.base))

    def test_registry_scope(self):
        known = micom_matches.registry()
        self.assertIn(("standalone", 1048452, "b13f1bb0181ae8a2c844ffbed19a7bcc9ac9ccb456d0683807f76c478da5f886"), known)
        self.assertIn(("partition", 4194400, "1a8a07e2023a2996184953bc16ad8614ca21038d2c021167b3f22f4003070c50"), known)
        self.assertIn(("partition", None, "1460dc868fee6d5a71dc575c7b552a42d156c1383182332571bbcca5c17f12d9"), known)
        for (_, _, digest), (evidence, variant) in known.items():
            self.assertIn(digest, evidence.read_text(encoding="utf-8"), variant)
        # K7 partial 1 MiB measurements have neither the scope nor the size of a full image.
        slices = {"2163e784351708c282ed7f6783ab2a8baa6c0d44a179954eb82535a5a29a1d26",
                  "73223d202c684a439ddaa32da2050a4186cda737fe2c655c13b92040718de842"}
        self.assertTrue(slices.isdisjoint(digest for _, _, digest in known))
