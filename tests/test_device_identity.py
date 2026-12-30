# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Exercise the actual Android adapter with a restricted fake package manager and properties."""
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
REVIA = ROOT / "shared/src/io/reikop/revia"

STUBS = {
    "android/content/Context.java": """package android.content;
import android.content.pm.PackageManager;
public class Context {
 public PackageManager pm=new PackageManager();
 public PackageManager getPackageManager(){return pm;}
}""",
    "android/content/pm/ApplicationInfo.java": """package android.content.pm;
public class ApplicationInfo {public static final int FLAG_SYSTEM=1;public int flags;}""",
    "android/content/pm/PackageManager.java": """package android.content.pm;
public class PackageManager {
 public static class NameNotFoundException extends Exception{}
 public boolean restricted,installed,system,library;
 public String[] getSystemSharedLibraryNames(){
  if(restricted)throw new SecurityException();
  return library?new String[]{"com.lge.ivi"}:new String[]{"automotive"};
 }
 public ApplicationInfo getApplicationInfo(String name,int flags)throws NameNotFoundException{
  if(restricted)throw new SecurityException();
  if(!name.equals("com.lge.ivi.allmenus")&&!name.equals("com.lge.ivi.mymenu"))throw new AssertionError();
  if(!installed||!name.equals("com.lge.ivi.mymenu"))throw new NameNotFoundException();
  ApplicationInfo app=new ApplicationInfo();if(system)app.flags=1;return app;
 }
}""",
    "android/os/Build.java": """package android.os;
public class Build {public static String PRODUCT,MODEL,DEVICE,BRAND,MANUFACTURER;}""",
    "android/os/SystemProperties.java": """package android.os;
public class SystemProperties {
 public static boolean missing;
 public static String lgCarType;
 public static String get(String key,String fallback){
  if(missing)throw new SecurityException();
  if(lgCarType!=null)return key.equals("misc.configuration.carType")?lgCarType:fallback;
  if(key.equals("ro.product.vehicleinfo1"))return "JSNAS";
  if(key.equals("ro.product.vehicleinfo2"))return "S5AM";
  if(key.equals("ro.mobis.onebindir")||key.equals("ro.product.name2"))return "jsn_kr";
  throw new AssertionError("unexpected property");
 }
}""",
    "TestReader.java": """package io.reikop.revia.common;
import android.content.Context;
import android.os.Build;
import android.os.SystemProperties;
import io.reikop.revia.common.UnitIdentity.Maker;
public class TestReader {
 public static void main(String[] args){
  Context ctx=new Context();
  Build.MANUFACTURER="mobis";Build.MODEL="daudioplus";Build.BRAND="hyundai";
  Build.PRODUCT="jsn_kr";Build.DEVICE="daudioplus_jsn_kr";
  UnitIdentity v=DeviceIdentity.read(ctx);
  assert v.maker==Maker.MOBIS&&v.code.equals("JSN")&&v.model().equals("JSNAS.S5AMC.KR");
  Build.PRODUCT=Build.MODEL=Build.DEVICE=Build.MANUFACTURER=Build.BRAND=null;
  assert DeviceIdentity.read(ctx).known();
  SystemProperties.missing=true;
  ctx.pm.installed=true;
  assert DeviceIdentity.read(ctx).maker==Maker.UNKNOWN;
  ctx.pm.system=true;
  assert DeviceIdentity.read(ctx).maker==Maker.LG&&!DeviceIdentity.read(ctx).known();
  ctx.pm.installed=false;ctx.pm.library=true;
  assert DeviceIdentity.read(ctx).maker==Maker.LG;
  ctx.pm.restricted=true;
  assert DeviceIdentity.read(ctx).maker==Maker.UNKNOWN;
  Build.PRODUCT="pd_kr";Build.DEVICE="daudioplus_pd_kr";
  v=DeviceIdentity.read(ctx);
  assert v.maker==Maker.MOBIS&&v.code.equals("PD")&&v.candidates.length==2;
  Build.PRODUCT=Build.DEVICE="koecn";
  SystemProperties.missing=false;
  SystemProperties.lgCarType="NONE";
  assert !DeviceIdentity.read(ctx).known();
  SystemProperties.lgCarType="TQ_PE2";
  v=DeviceIdentity.read(ctx);
  assert v.maker==Maker.LG&&v.code.equals("TQ_PE2")&&v.model().equals("TQBS.S5ALN.KR")&&!v.exactModel;
 }
}""",
}


class IdentityReaderTest(unittest.TestCase):
    def test_optional_android_data(self):
        with tempfile.TemporaryDirectory() as name:
            root = Path(name)
            for rel, content in STUBS.items():
                file = root / rel
                file.parent.mkdir(parents=True, exist_ok=True)
                file.write_text(content, encoding="utf8")
            files = [REVIA / "common" / (part + ".java") for part in ("Models", "UnitIdentity", "DeviceIdentity")]
            files += [REVIA / "i18n/UiText.java", *root.rglob("*.java")]
            subprocess.run(["javac", "-encoding", "UTF-8", "-d", root, *files], check=True)
            subprocess.run(["java", "-ea", "-cp", root, "io.reikop.revia.common.TestReader"], check=True)


class IdentityToolTest(unittest.TestCase):
    def test_lg_car_type_is_display_only(self):
        with tempfile.TemporaryDirectory() as name:
            path = Path(name) / "device.txt"
            path.write_text("ro.product.name=koecn\n[misc.configuration.carType]: [CK_20MY]\n"
                            "ro.lge.sw_version=do-not-use\n", encoding="utf8")
            result = subprocess.run([sys.executable, ROOT / "scripts/identify_vehicle.py",
                                     "--properties", path, "--lang", "en"], capture_output=True,
                                    encoding="utf8", check=True)
            self.assertIn("Kia Stinger (CK_20MY)", result.stdout)
            self.assertIn("CKCS.S5ALC.KR (likely)", result.stdout)
            self.assertNotIn("do-not-use", result.stdout)

    def test_properties_filter_and_candidates(self):
        with tempfile.TemporaryDirectory() as name:
            path = Path(name) / "device.txt"
            path.write_text("[ro.product.name]: [pd_kr]\nro.product.manufacturer=mobis\n"
                            "[ro.serialno]: [do-not-print]\n[unrelated]: [JSNAS.S5AMC.KR]\n", encoding="utf8")
            result = subprocess.run([sys.executable, ROOT / "scripts/identify_vehicle.py",
                                     "--properties", path, "--lang", "en"], capture_output=True,
                                    encoding="utf8", check=True)
            self.assertIn("Hyundai i30 (PD)  ·  Mobis", result.stdout)
            self.assertIn("2 possible units", result.stdout)
            self.assertNotIn("do-not-print", result.stdout + result.stderr)
            self.assertNotIn("JSNAS", result.stdout)

    def test_only_targeted_reads(self):
        from unittest.mock import patch
        import importlib.util
        spec = importlib.util.spec_from_file_location("identify_vehicle", ROOT / "scripts/identify_vehicle.py")
        tool = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(tool)

        def fake(cmd, **options):
            self.assertEqual(cmd[:3], ["adb", "-s", "selected-device"])
            rest = cmd[3:]
            if rest == ["get-state"]:
                value = "device"
            elif rest[:2] == ["shell", "getprop"]:
                self.assertEqual(len(rest), 3)
                self.assertIn(rest[2], tool.KEYS)
                self.assertNotIn("serial", rest[2])
                value = {"ro.product.device": "koecn", "misc.configuration.carType": "YD"}.get(rest[2], "")
            elif rest == ["shell", "pm", "list", "libraries"]:
                value = ""
            else:
                self.assertEqual(rest, ["shell", "pm", "list", "packages", "-s", "com.lge.ivi."])
                value = "package:com.lge.ivi.allmenus"
            return subprocess.CompletedProcess(cmd, 0, value, "")

        with patch.object(tool.subprocess, "run", side_effect=fake):
            fields = tool.read_unit("selected-device")
            self.assertEqual(fields["lgApp"], "yes")
            self.assertEqual(fields["misc.configuration.carType"], "YD")
