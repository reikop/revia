"""Run the production API 17 counter and queue against an isolated preference store."""
# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
from pathlib import Path
import json
import subprocess
import tempfile
import unittest

from test_quick_entry_runtime import java_tools

ROOT=Path(__file__).resolve().parents[1]
DASH=ROOT/'apps/dashboard/src/io/reikop/revia/dashboard'
STUBS={
'android/content/SharedPreferences.java':'''package android.content;
import java.util.*;
public class SharedPreferences {
 public final Map<String,Object> data=new HashMap<String,Object>();
 public boolean contains(String k){return data.containsKey(k);}
 public String getString(String k,String d){return contains(k)?(String)data.get(k):d;}
 public int getInt(String k,int d){return contains(k)?(Integer)data.get(k):d;}
 public boolean getBoolean(String k,boolean d){return contains(k)?(Boolean)data.get(k):d;}
 public Map<String,Object> getAll(){return new HashMap<String,Object>(data);}
 public Editor edit(){return new Editor();}
 public class Editor {
  Map<String,Object> next=new HashMap<String,Object>(data);
  public Editor clear(){next.clear();return this;}
  public Editor remove(String k){next.remove(k);return this;}
  public Editor putBoolean(String k,boolean b){next.put(k,b);return this;}
  public Editor putInt(String k,int n){next.put(k,n);return this;}
  public Editor putString(String k,String s){next.put(k,s);return this;}
  public boolean commit(){apply();return true;}
  public void apply(){data.clear();data.putAll(next);}
 }
}''',
'android/content/Context.java':'''package android.content;
import android.content.pm.*;
public class Context {
 public static final int MODE_PRIVATE=0;
 public SharedPreferences prefs=new SharedPreferences();
 public PackageInfo info=new PackageInfo();
 public SharedPreferences getSharedPreferences(String k,int mode){
  if(!k.equals("revia_usage_v1")||mode!=0)throw new AssertionError();
  return prefs;
 }
 public String getPackageName(){return "dashboard";}
 public Context getPackageManager(){return this;}
 public PackageInfo getPackageInfo(String who,int flags){return info;}
}''',
'android/content/pm/PackageInfo.java':'''package android.content.pm;
public class PackageInfo { public String versionName="1.2.3"; public int versionCode=4; }''',
'android/app/Activity.java':'package android.app; public class Activity extends android.content.Context {}',
'android/os/Build.java':'package android.os; public class Build { public static String PRODUCT="secret-car"; }',
'android/os/SystemClock.java':'''package android.os;
public class SystemClock { public static long now; public static long elapsedRealtime(){return now;} }''',
'android/content/DialogInterface.java':'''package android.content;
public interface DialogInterface { interface OnClickListener{void onClick(DialogInterface d,int w);} }''',
'android/app/AlertDialog.java':'''package android.app;
import android.content.DialogInterface.OnClickListener;
public class AlertDialog { public static class Builder{
 public Builder(Activity a){}
 public Builder setTitle(String s){return this;}
 public Builder setMessage(String s){return this;}
 public Builder setNegativeButton(String s,OnClickListener l){return this;}
 public Builder setPositiveButton(String s,OnClickListener l){return this;}
 public void show(){}
}}''',
'android/widget/Toast.java':'''package android.widget;
public class Toast { public static final int LENGTH_SHORT=0;
 public static Toast makeText(android.content.Context c,String s,int n){return new Toast();}
 public void show(){} }''',
'io/reikop/revia/dashboard/CheckUsage.java':'''package io.reikop.revia.dashboard;
import android.content.Context;
import android.os.SystemClock;
public class CheckUsage {
 static final Context c=new Context();
 static boolean ack=false;
 static Usage.Sender send=new Usage.Sender(){public boolean send(String body){
  System.out.println(body);return ack;
 }};
 public static void main(String[] args){
  assert Usage.date(0).equals("1970-01-01")&&Usage.date(15*3600000).equals("1970-01-02");
  assert Usage.model("jsn_kr").equals("jsn")&&Usage.model("pd_kr").equals("pd");
  assert Usage.model("test-pd_kr").equals("other");
  Usage.record(c,Usage.ACTIVE);Usage.viewer(c,true);Usage.record(c,Usage.PHONE);
  assert Usage.attempt(c).isEmpty()&&c.prefs.data.isEmpty();
  Usage.flush(c,send);
  assert Usage.choose(c,true);
  Usage.record(c,Usage.ACTIVE);Usage.record(c,Usage.PHONE);
  Usage.viewer(c,true);Usage.viewer(c,true);Usage.viewer(c,false);
  SystemClock.now=100;Usage.viewer(c,true);Usage.viewer(c,false);
  SystemClock.now=40100;Usage.viewer(c,true);
  String attempt=Usage.attempt(c);
  Usage.result(c,attempt,true);Usage.result(c,attempt,true);
  Usage.result(c,Usage.attempt(c),false);
  Usage.flush(c,send);
  ack=true;Usage.flush(c,send);Usage.flush(c,send);
  Usage.record(c,Usage.PHONE);
  Usage.flush(c,new Usage.Sender(){public boolean send(String body){
   Usage.record(c,Usage.PHONE);return true;
  }});
  Usage.flush(c,send);
  c.info.versionName="1.3.0";c.info.versionCode++;
  Usage.record(c,Usage.ACTIVE);Usage.flush(c,send);
  String abandoned=Usage.attempt(c);
  Usage.record(c,Usage.PHONE);
  assert Usage.choose(c,false);
  assert !Usage.enabled(c)&&c.prefs.data.size()==3;
  Usage.result(c,abandoned,true);Usage.flush(c,send);
  assert Usage.choose(c,true);
  Usage.result(c,abandoned,true);
  c.prefs.edit().putBoolean("q:2001-02-03:1.0.0",true).putString("m:2001-02","old").apply();
  Usage.flush(c,send);
  assert !c.prefs.contains("q:2001-02-03:1.0.0")&&!c.prefs.contains("m:2001-02");
  assert Usage.choose(c,false);
 }
}'''
}


class UsageTest(unittest.TestCase):
    def test_opt_in_retry_disconnect_and_update(self):
        java,javac=java_tools()
        with tempfile.TemporaryDirectory() as tmp:
            files=[DASH/'Usage.java',ROOT/'shared/src/io/reikop/revia/i18n/UiText.java']
            for path,body in STUBS.items():
                target=Path(tmp)/path
                target.parent.mkdir(exist_ok=True,parents=True)
                target.write_text(body)
                files.append(target)
            subprocess.run([javac,'-encoding','UTF-8','-d',tmp,*map(str,files)],check=True)
            out=subprocess.check_output([java,'-ea','-cp',tmp,'io.reikop.revia.dashboard.CheckUsage'],text=True)
        self.assertNotIn('secret-car',out)
        first,retry,combined,updated,rejoined=map(json.loads,out.splitlines())
        self.assertRegex(first[1],r'^[a-f0-9]{32}$')
        self.assertEqual(first[2:],['1.2.3','other',1,1,1,2,1,1,1])
        self.assertEqual(first,retry)
        self.assertEqual(combined[8],3)
        self.assertEqual(updated[1],first[1])
        self.assertEqual(updated[2:],['1.3.0','other',1,0,1,0,0,0,0])
        self.assertNotEqual(rejoined[1],first[1])
        self.assertEqual(rejoined[4:],[0,0,1,0,0,0,0])

    def test_production_hooks(self):
        self.assertIn('Usage.record(this,Usage.ACTIVE)',(DASH/'FloatService.java').read_text())
        self.assertIn('Usage.record(this,Usage.ACTIVE)',(DASH/'DashboardActivity.java').read_text())
        self.assertIn('Usage.viewer(this,active)',(ROOT/'webapp/src/WebSession.java').read_text())
        self.assertIn('Usage.record(this,Usage.PHONE)',(ROOT/'pan/src/AutoPan.java').read_text())
        ota=(ROOT/'pan/src/Ota.java').read_text()
        self.assertIn('Usage.result(app,record.getString("usage_attempt",""),ok)',ota)
        self.assertIn('Usage.result(context,usageAttempt,code==null)',ota)
        self.assertIn('Usage.result(context,usageAttempt,false)',ota)
        src=(DASH/'Usage.java').read_text()
        for forbidden in ('WhereToken','Build.SERIAL','ANDROID_ID','WifiManager','getAddress(','getLatitude('):
            self.assertNotIn(forbidden,src)
