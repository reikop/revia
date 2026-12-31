# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Exercise the LG PAN opt-in against an in-memory API 17 package manager."""
from pathlib import Path
import subprocess
import tempfile
import unittest
from test_quick_entry_runtime import java_tools

ROOT = Path(__file__).resolve().parents[1]
STUBS = {
    "android/os/Build": 'public class Build {public static String PRODUCT="koecn";}',
    "android/content/ComponentName": '''public class ComponentName {
 public final String pkg,cls;
 public ComponentName(String p,String c){pkg=p;cls=c;}
 public String getClassName(){return cls;}
}''',
    "android/content/Intent": '''public class Intent {
 public String action,pkg;
 public Intent(String a){action=a;}
 public Intent setPackage(String p){pkg=p;return this;}
}''',
    "android/content/SharedPreferences": '''public class SharedPreferences {
 public boolean owned,writable=true;
 public boolean getBoolean(String key,boolean fallback){return owned;}
 public Editor edit(){return new Editor();}
 public class Editor {
  boolean value;
  public Editor putBoolean(String key,boolean v){value=v;return this;}
  public Editor remove(String key){value=false;return this;}
  public boolean commit(){if(writable)owned=value;return writable;}
 }
}''',
    "android/content/Context": '''import android.content.pm.PackageManager;
public class Context {
 public PackageManager pm=new PackageManager();
 public SharedPreferences prefs=new SharedPreferences();
 public PackageManager getPackageManager(){return pm;}
 public String getPackageName(){return "io.reikop.revia.dashboard";}
 public SharedPreferences getSharedPreferences(String name,int mode){return prefs;}
}''',
    "android/content/pm/ApplicationInfo": '''public class ApplicationInfo {
 public static final int FLAG_SYSTEM=1;
 public boolean enabled=true;
 public int flags=FLAG_SYSTEM;
}''',
    "android/content/pm/ServiceInfo": '''public class ServiceInfo {
 public boolean exported=true,enabled;
 public String permission,name="com.android.bluetooth.pan.PanService",packageName="com.android.bluetooth";
 public ApplicationInfo applicationInfo=new ApplicationInfo();
}''',
    "android/content/pm/ResolveInfo": "public class ResolveInfo {public ServiceInfo serviceInfo;}",
    "android/content/pm/PackageManager": '''import android.content.*;
public class PackageManager {
 public static final int GET_DISABLED_COMPONENTS=512,COMPONENT_ENABLED_STATE_DEFAULT=0,
  COMPONENT_ENABLED_STATE_ENABLED=1,DONT_KILL_APP=1,PERMISSION_GRANTED=0;
 public static class NameNotFoundException extends Exception {}
 public ServiceInfo info=new ServiceInfo();
 public boolean permission=true,resolvable=true,missing,refuse,restoreDenied;
 public int state,writes;
 public ServiceInfo getServiceInfo(ComponentName n,int flags)throws NameNotFoundException{
  assert flags==GET_DISABLED_COMPONENTS;
  if(missing)throw new NameNotFoundException();
  return info;
 }
 public int checkPermission(String permissionName,String owner){
  return permission&&permissionName.equals("android.permission.CHANGE_COMPONENT_ENABLED_STATE")?0:-1;
 }
 public int getComponentEnabledSetting(ComponentName n){return state;}
 public ResolveInfo resolveService(Intent intent,int flags){
  assert intent.pkg.equals(info.packageName)&&intent.action.equals("android.bluetooth.IBluetoothPan");
  if(!resolvable||!(state==1||(state==0&&info.enabled)))return null;
  ResolveInfo r=new ResolveInfo();r.serviceInfo=info;return r;
 }
 public void setComponentEnabledSetting(ComponentName n,int next,int flags){
  assert n.pkg.equals("com.android.bluetooth")&&n.cls.equals("com.android.bluetooth.pan.PanService");
  assert (next==0||next==1)&&flags==DONT_KILL_APP;
  if(!permission||refuse||(restoreDenied&&next==0))throw new SecurityException();
  writes++;state=next;
 }
}''',
    "io/reikop/revia/carplayhub/usb/UsbInstaller": '''public class UsbInstaller {
 public static boolean ok=true;
 public static boolean compatible(android.content.Context c){return ok;}
}''',
}

HARNESS = '''package io.reikop.revia.dashboard;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import io.reikop.revia.carplayhub.usb.UsbInstaller;
import static io.reikop.revia.dashboard.LgPan.State.*;
public class LgPanCheck {
 public static void main(String[] args){
  Context c=new Context();
  PackageManager p=c.pm;
  Build.PRODUCT="jsn_kr";assert !LgPan.change(c,true);
  Build.PRODUCT="koecn";UsbInstaller.ok=false;assert !LgPan.change(c,true);
  UsbInstaller.ok=true;p.missing=true;assert LgPan.inspect(c)==UNAVAILABLE;
  p.missing=false;p.info.exported=false;assert !LgPan.change(c,true);
  p.info.exported=true;p.info.applicationInfo.flags=0;assert !LgPan.change(c,true);
  p.info.applicationInfo.flags=1;p.info.permission="other";assert !LgPan.change(c,true);
  p.info.permission=null;p.info.applicationInfo.enabled=false;assert !LgPan.change(c,true);
  p.info.applicationInfo.enabled=true;p.state=2;assert !LgPan.change(c,true);
  p.state=3;assert !LgPan.change(c,true);
  p.state=1;assert LgPan.inspect(c)==READY&&!LgPan.change(c,false);
  p.state=0;p.info.enabled=true;assert LgPan.inspect(c)==READY&&!LgPan.change(c,true);
  p.info.enabled=false;p.permission=false;assert LgPan.inspect(c)==NO_PERMISSION&&!LgPan.change(c,true);
  p.permission=true;p.refuse=true;assert !LgPan.change(c,true)&&!c.prefs.owned;
  p.refuse=false;c.prefs.writable=false;assert !LgPan.change(c,true)&&p.writes==0;
  c.prefs.writable=true;assert LgPan.inspect(c)==OFFER&&LgPan.change(c,true);
  assert LgPan.inspect(c)==OWNED&&p.state==1&&p.writes==1;
  assert !LgPan.change(c,true)&&LgPan.change(c,false)&&p.state==0&&!c.prefs.owned;
  p.resolvable=false;assert !LgPan.change(c,true)&&p.state==0&&!c.prefs.owned;
  p.restoreDenied=true;assert !LgPan.change(c,true)&&LgPan.inspect(c)==OWNED;
  p.restoreDenied=false;assert LgPan.change(c,false);
  p.resolvable=true;assert LgPan.change(c,true);
  p.state=2;assert !LgPan.change(c,false)&&p.state==2&&!c.prefs.owned;
  p.state=1;assert !LgPan.change(c,false);
 }
}'''


class LgPanTests(unittest.TestCase):
    def test_permission_and_reversible_component(self):
        java, javac = java_tools()
        with tempfile.TemporaryDirectory() as work:
            base = Path(work)
            for name, text in STUBS.items():
                path = base / (name + '.java')
                path.parent.mkdir(parents=True, exist_ok=True)
                package = name.rsplit('/', 1)[0].replace('/', '.')
                path.write_text(f"package {package};\n{text}", encoding="utf-8")
            (base / "LgPanCheck.java").write_text(HARNESS, encoding="utf-8")
            sources = [ROOT / "pan/src/LgPan.java",
                       ROOT / "apps/dashboard/src/io/reikop/revia/dashboard/VehicleProduct.java"]
            subprocess.run([javac, "-encoding", "UTF-8", "-d", work, *sources, *base.rglob("*.java")], check=True)
            subprocess.run([java, "-ea", "-cp", work, "io.reikop.revia.dashboard.LgPanCheck"], check=True)
