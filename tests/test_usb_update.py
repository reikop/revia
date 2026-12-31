"""USB 업데이트 end to end on the host: scripts/usb_update.py makes a bundle from two jarsigner-signed stand-in APKs and
a throwaway update key, and My Apps' own checks (UsbBundle) accept it and refuse a tampered copy. No Android."""
import importlib.util
import shutil
import subprocess
import tempfile
import unittest
import zipfile
from pathlib import Path
from test_quick_entry_runtime import java_tools

ROOT = Path(__file__).resolve().parents[1]
HARNESS = r'''import io.reikop.revia.carplayhub.usb.UsbBundle;
import java.io.File;
public class UsbHarness {
 public static void main(String[] a) throws Exception {
  File dir = new File(a[0]);
  UsbBundle b = UsbBundle.verify(UsbBundle.read(new File(dir, "manifest.txt"), 2048), UsbBundle.read(new File(dir, "manifest.sig"), 256), UsbBundle.key(a[1]));
  b.checkDevice("jsn_kr", 17);
  byte[] extra=UsbBundle.read(new File(dir,UsbBundle.TARGETS),UsbBundle.MAX_TARGETS);
  for(String name:new String[]{"pd_kr","js_kr","adpe_kr","tlfl_kr","qx_kr"})b.checkTarget(name,17,extra);
  for(String bad:new String[]{"pd","pd_kr2","PD_KR","",null}){
   try{b.checkTarget(bad,17,extra);throw new AssertionError("unexpected target");}catch(java.io.IOException expected){}
  }
  try{b.checkTarget("pd_kr",18,extra);throw new AssertionError("other SDK");}catch(java.io.IOException expected){}
  try{b.checkTarget("pd_kr",17,null);throw new AssertionError("missing targets");}catch(java.io.IOException expected){}
  String[] libs={"shared","automotive"};
  boolean ok=UsbBundle.compatible("new-car",17,"daudioplus","",libs);
  b.checkTarget("new-car",17,extra,ok);
  if(!UsbBundle.compatible("new_kr",17,"","daudioplus_new_kr",libs))throw new AssertionError();
  if(UsbBundle.compatible("new_kr",17,"other","generic",libs)
     ||UsbBundle.compatible("new_kr",17,"daudioplus","",null)
     ||UsbBundle.compatible("new_kr",17,"daudioplus","",new String[]{"automotive2"})
     ||UsbBundle.compatible("new_kr",18,"daudioplus","",libs))throw new AssertionError();
  String[] lg={"com.lge.ivi"};
  if(!UsbBundle.compatible("koecn",17,"TCC893X_EVM","koecn",lg)
     ||UsbBundle.compatible("koecn",17,"daudioplus","daudioplus_x",libs)
     ||UsbBundle.compatible("koecn",17,"","other",lg)
     ||UsbBundle.compatible("other",17,"","koecn",lg)
     ||UsbBundle.compatible("koecn",17,"","koecn",libs)
     ||UsbBundle.compatible("koecn",18,"","koecn",lg))throw new AssertionError("LG compatibility");
  b.checkTarget("koecn",17,extra,true);
  try{b.checkTarget("koecn",17,extra,false);throw new AssertionError("LG missing prerequisites");}catch(java.io.IOException expected){}
  if(a.length==3){
   byte[] legacy=UsbBundle.read(new File(dir,"legacy.bin"),UsbBundle.MAX_TARGETS);
   b.checkTarget("new-car",17,legacy,true);
   try{b.checkTarget("koecn",17,legacy,true);throw new AssertionError("Mobis-only scope on LG");}catch(java.io.IOException expected){}
  }
  for(String bad:new String[]{"","unknown",null,"revia_daudioplus_api17","revia_koecn_api17"}){
   try{b.checkTarget(bad,17,extra,true);throw new AssertionError("bad platform");}catch(java.io.IOException expected){}
  }
  try{b.checkTarget("new-car",18,extra,true);throw new AssertionError("wrong API");}catch(java.io.IOException expected){}
  try{b.checkTarget("new-car",17,null,true);throw new AssertionError("no extension");}catch(java.io.IOException expected){}
  extra[0]^=1;
  try{b.checkTarget("new-car",17,extra,true);throw new AssertionError("tampered scope");}catch(java.io.IOException expected){}
  try{b.checkTarget("pd_kr",17,extra);throw new AssertionError("tampered");}catch(java.io.IOException expected){}

  for (UsbBundle.App app : b.apps) b.checkApk(new File(dir, app.file), app);
  System.out.println("OK " + b.release + " " + b.apps.get(0).packageName + " " + b.apps.get(1).packageName);
 }
}'''


def run(*cmd, **kw):
    return subprocess.run([str(c) for c in cmd], capture_output=True, text=True, **kw)


class UsbUpdateTests(unittest.TestCase):
    def test_bundle_round_trip(self):
        java, javac = java_tools()
        bin_dir = Path(javac).parent
        if not shutil.which("openssl"):
            self.skipTest("openssl unavailable")
        spec = importlib.util.spec_from_file_location("usb_update", ROOT / "scripts/usb_update.py")
        usb = importlib.util.module_from_spec(spec); spec.loader.exec_module(usb)
        with tempfile.TemporaryDirectory(prefix="revia-usb-test-") as tmp:
            t = Path(tmp)
            # a throwaway update key and APK signer
            self.assertEqual(run("openssl", "genrsa", "-out", t / "update.pem", "2048").returncode, 0)
            der = run("openssl", "rsa", "-in", t / "update.pem", "-pubout", "-outform", "DER", "-out", t / "pub.der")
            self.assertEqual(der.returncode, 0, der.stderr)
            pub_hex = (t / "pub.der").read_bytes().hex()
            ks = t / "signer.p12"
            r = run(bin_dir / "keytool", "-genkeypair", "-keystore", ks, "-storetype", "PKCS12", "-storepass", "pass123", "-keypass", "pass123",
                    "-alias", "k", "-keyalg", "RSA", "-keysize", "2048", "-dname", "CN=test", "-validity", "2")
            self.assertEqual(r.returncode, 0, r.stderr)
            r = run(bin_dir / "keytool", "-exportcert", "-rfc", "-keystore", ks, "-storepass", "pass123", "-alias", "k", "-file", t / "cert.pem")
            self.assertEqual(r.returncode, 0, r.stderr)
            apks = []
            for name in ("dash", "hub"):
                apk = t / (name + ".apk")
                with zipfile.ZipFile(apk, "w") as z:
                    z.writestr("AndroidManifest.xml", b"\x03\x00\x08\x00" + name.encode())
                    z.writestr("classes.dex", b"dex\n035\x00" + bytes(64))
                    z.writestr("res/raw/x.bin", bytes(1000))
                r = run(bin_dir / "jarsigner", "-keystore", ks, "-storepass", "pass123", "-digestalg", "SHA-256", "-sigalg", "SHA256withRSA", apk, "k")
                self.assertEqual(r.returncode, 0, r.stderr)
                apks.append(apk)
            out = t / "revia-usb-update.zip"
            release, text = usb.build(apks[0], apks[1], t / "update.pem", t / "cert.pem", out)
            with zipfile.ZipFile(out) as z:
                self.assertEqual(sorted(z.namelist()), ["revia-update/dashboard.apk", "revia-update/hub.apk", "revia-update/manifest.sig", "revia-update/manifest.txt", "revia-update/targets.bin"])
                z.extractall(t / "stick")
            self.assertIn(b"product=jsn_kr\nsdk=17\n", text)
            # My Apps' checks, compiled from the app source
            classes = t / "classes"
            (t / "UsbHarness.java").write_text(HARNESS)
            r = run(javac, "-encoding", "UTF-8", "-d", classes, ROOT / "apps/hub/src/io/reikop/revia/carplayhub/usb/UsbBundle.java", t / "UsbHarness.java")
            self.assertEqual(r.returncode, 0, r.stderr)
            stick = t / "stick/revia-update"
            ok = run(java, "-cp", classes, "UsbHarness", stick, pub_hex)
            self.assertEqual(ok.returncode, 0, ok.stdout + ok.stderr)
            self.assertIn("OK " + release + " io.reikop.revia.dashboard io.reikop.revia.carplayhub", ok.stdout)
            # Compile the production OTA range reader with only the ephemeral test key.
            key_java = t / "UsbUpdateKey.java"
            key_java.write_text("package io.reikop.revia.carplayhub.usb; public class UsbUpdateKey {"
                                f'public static final String DER="{pub_hex}";}}')
            pan = ROOT / "pan/src"
            r = run(javac, "-encoding", "UTF-8", "-cp", classes, "-d", classes, key_java,
                    pan / "ReleaseFile.java", pan / "ApkDelta.java", pan / "ReleaseNotes.java",
                    ROOT / "pan/tests/BundleCheck.java")
            self.assertEqual(r.returncode, 0, r.stderr)
            check = [java, "-cp", classes, "io.reikop.revia.dashboard.BundleCheck", out, release, *apks]
            good = run(*check)
            self.assertEqual(good.returncode, 0, good.stdout + good.stderr)
            with zipfile.ZipFile(out) as z:
                payload = z.read("revia-update/targets.bin")
            legacy = payload[256:].replace(b",revia_koecn_api17", b"")
            self.assertNotEqual(payload[256:], legacy)
            # Sign a genuine older scope for the very same manifest. LG must still refuse it.
            self.assertLessEqual(len(payload), 448)
            (stick / "legacy.bin").write_bytes(usb.sign(t / "update.pem", legacy) + legacy)
            scoped = run(java, "-cp", classes, "UsbHarness", stick, pub_hex, "legacy")
            self.assertEqual(scoped.returncode, 0, scoped.stderr)
            modified = out.read_bytes().replace(payload, bytes([payload[0] ^ 1]) + payload[1:])
            out.write_bytes(modified)
            self.assertNotEqual(run(*check).returncode, 0)
            # No v1.0.0 manifest alone may authorize a trial product.
            usb.build(apks[0], apks[1], t / "update.pem", t / "cert.pem", out, include_targets=False)
            self.assertNotEqual(run(*check).returncode, 0)
            # A valid signature bound to another manifest must also be refused.
            extra = stick / "targets.bin"
            import hashlib
            wrong = payload[256:].replace(hashlib.sha256(text).hexdigest().encode(), b"0" * 64)
            extra.write_bytes(usb.sign(t / "update.pem", wrong) + wrong)
            self.assertNotEqual(run(java, "-cp", classes, "UsbHarness", stick, pub_hex).returncode, 0)
            extra.write_bytes(payload)
            # a different APK under the same name is refused (size / SHA-256)
            data = bytearray((stick / "hub.apk").read_bytes()); data[-30] ^= 1; (stick / "hub.apk").write_bytes(bytes(data))
            bad = run(java, "-cp", classes, "UsbHarness", stick, pub_hex)
            self.assertNotEqual(bad.returncode, 0)
            self.assertIn("APK changed", bad.stdout + bad.stderr)
            # a manifest edited after signing is refused
            (stick / "hub.apk").write_bytes(bytes(data[:-30]) + bytes([data[-30] ^ 1]) + bytes(data[-29:]))
            (stick / "manifest.txt").write_bytes((stick / "manifest.txt").read_bytes().replace(b"sdk=17", b"sdk=18"))
            bad = run(java, "-cp", classes, "UsbHarness", stick, pub_hex)
            self.assertIn("signature", bad.stdout + bad.stderr)

    def test_key_in_the_app_is_the_update_key(self):
        source = (ROOT / "apps/hub/src/io/reikop/revia/carplayhub/usb/UsbUpdateKey.java").read_text()
        import hashlib, re
        der = bytes.fromhex(re.search(r'DER = "([0-9a-f]+)"', source).group(1))
        self.assertEqual(hashlib.sha256(der).hexdigest(), "e15ac2acc3bc2b1621c447e717653402031e0954dc94fd810dd9ae6860e4cebf")


if __name__ == "__main__":
    unittest.main()
