# REVIA © 2027 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Run AutoPan against a simulated phone and clock, including the manual refresh path."""
from pathlib import Path
import subprocess
import tempfile
import unittest

from test_quick_entry_runtime import STUBS, java_tools

ROOT = Path(__file__).resolve().parents[1]
ANDROID = {
    'android/app/Notification.java': STUBS['android/app/Notification.java'],
    'android/app/PendingIntent.java': STUBS['android/app/PendingIntent.java'],
    'android/os/IBinder.java': STUBS['android/os/IBinder.java'],
    'android/R.java': 'package android; public class R {public static class drawable {public static int stat_sys_data_bluetooth;}}',
    'android/app/Service.java': '''package android.app;
public class Service extends android.content.Context {
 public static final int START_STICKY=1, START_NOT_STICKY=2;
 public void startForeground(int id,Notification n){} public void stopForeground(boolean b){}
 public void stopSelf(){throw new AssertionError("unexpected stop");} public void onDestroy(){}
}''',
    'android/content/Context.java': '''package android.content;
public class Context {public Context getPackageManager(){return this;} public Object resolveService(Intent i,int flags){return this;}}''',
    'android/content/Intent.java': '''package android.content;
public class Intent {public Intent(Context c,Class<?> t){} public Intent(String s){} public Intent setPackage(String p){return this;}
 public boolean getBooleanExtra(String k,boolean d){return d;}}''',
    'android/os/Build.java': 'package android.os; public class Build {public static String PRODUCT="test";}',
    'android/os/SystemClock.java': '''package android.os;
public class SystemClock {public static long now; public static long elapsedRealtime(){return now;} public static long uptimeMillis(){return now;}}''',
    'android/os/Handler.java': '''package android.os;
public class Handler {public void post(Runnable r){} public void postDelayed(Runnable r,long d){}
 public void removeCallbacks(Runnable r){} public void removeCallbacksAndMessages(Object token){}}''',
    'android/os/Bundle.java': '''package android.os;
public class Bundle {public String stage; public void putString(String k,String v){if("stage".equals(k))stage=v;}
 public void putLongArray(String k,long[] v){} public void putBoolean(String k,boolean v){}}''',
    'android/util/Log.java': 'package android.util; public class Log {public static int i(String tag,String msg){return 0;}}',
    'android/bluetooth/BluetoothDevice.java': '''package android.bluetooth;
public class BluetoothDevice {public static final int BOND_BONDED=12; public int getBondState(){return BOND_BONDED;}
 public String getAddress(){return "phone";}}''',
    'android/bluetooth/BluetoothAdapter.java': '''package android.bluetooth;
public class BluetoothAdapter {
 public static BluetoothProfile profile;
 public static BluetoothAdapter getDefaultAdapter(){return new BluetoothAdapter();}
 public static boolean checkBluetoothAddress(String id){return true;} public boolean isEnabled(){return true;}
 public BluetoothDevice getRemoteDevice(String id){return profile.phone;}
 public boolean getProfileProxy(android.content.Context c,BluetoothProfile.ServiceListener l,int id){
  l.onServiceConnected(id,profile);return true;
 }
 public void closeProfileProxy(int id,BluetoothProfile p){}
}''',
    'android/bluetooth/BluetoothProfile.java': '''package android.bluetooth;
import java.util.*;
public class BluetoothProfile {
 public interface ServiceListener {void onServiceConnected(int id,BluetoothProfile p);void onServiceDisconnected(int id);}
 public static final int STATE_DISCONNECTED=0,STATE_CONNECTED=2;
 final BluetoothDevice phone=new BluetoothDevice();
 public boolean linked; public int connects,disconnects;
 public int getConnectionState(BluetoothDevice d){return linked?STATE_CONNECTED:STATE_DISCONNECTED;}
 public List<BluetoothDevice> getConnectedDevices(){return linked?Collections.singletonList(phone):Collections.<BluetoothDevice>emptyList();}
 public boolean connect(BluetoothDevice d){assert d==phone;connects++;linked=true;return true;}
 public boolean disconnect(BluetoothDevice d){assert d==phone;disconnects++;linked=false;return true;}
}''',
    'io/reikop/revia/i18n/UiText.java': 'package io.reikop.revia.i18n; public class UiText {public static String t(String s){return s;}}',
    'io/reikop/revia/i18n/LanguageSettings.java': 'package io.reikop.revia.i18n; public class LanguageSettings {public static void init(Object o){}}',
}

HARNESS = """
package io.reikop.revia.dashboard;
import android.bluetooth.*;
import android.os.SystemClock;

class Wake {
 static String phone(Object c){return "phone";} static boolean automatic(Object c){return true;}
 static void connectNow(Object c){}
}
class PanPanel {}
class VehicleProduct {static boolean lg(String s){return false;}}
class VehicleDataClient {
 static VehicleDataClient shared(Object c){return new VehicleDataClient();}
 LgCarInfo phonePower(boolean a,boolean b){throw new AssertionError();}
}
class LgCarInfo {int currentIgnition(long n){return 1;}}
class DashboardActivity {static boolean resumed;}
class FloatService {static boolean wanted;}
class Ignition {Ignition(Runnable r){} int current(Object c,long now){return 1;} void close(){}}
class WebSession {static boolean inUse(){return false;}}
class Usage {static int PHONE; static void record(Object c,int kind){}}
class NetGuard {
 void retry(){} void release(){} void close(){} boolean active(){return false;} boolean ready(){return true;}
 void configure(String s,PanAddress p,int route,long now){} void configureMdns(PanAddress p,long now){}
}
class Ota {
 static InternetRecovery recovery=new InternetRecovery();
 static String netError="",message="";
 static boolean keepLink(){return false;} static void recheck(){} static void offline(){}
 static boolean verified(){return true;} static void connected(Object c,PanAddress p,InternetUsage u){} static void probe(PanAddress p){}
}
class PanAddress {
 static String iface,stage="DHCP"; static PanAddress lease;
 static PanAddress current(){return lease;} static String dhcpInterface(){return iface;}
 String name="bt-pan"; int routing(){return 1;} boolean same(PanAddress p){return this==p;}
}

public class AutoPanHarness {
 static AutoPan service;
 static BluetoothProfile phone;
 static void tick(long ms,String expected){
  SystemClock.now=ms;
  service.run();
  String stage=AutoPan.summary(service,false).stage;
  assert expected.equals(stage):ms+" ms: expected "+expected+", got "+stage+", disconnects="+phone.disconnects;
 }
 static void start(boolean refresh){
  SystemClock.now=0;
  PanAddress.lease=null;
  PanAddress.iface="bt-pan";
  BluetoothAdapter.profile=phone=new BluetoothProfile();
  service=new AutoPan();
  service.onStartCommand(null,0,1);
  tick(0,"PAN_BIND");
  if(refresh)AutoPan.refresh(service);
  tick(100,"PAN_CONNECT");
  assert phone.connects==1;
 }
 static void refreshBeforeAndDuringDhcp(){
  start(true);
  tick(1100,"PAN_DHCP");
  tick(5270,"PAN_DHCP"); // 4.17 seconds into DHCP, address still under duplicate detection.
  AutoPan.refresh(service);
  tick(5300,"PAN_DHCP");
  PanAddress.lease=new PanAddress();
  tick(6300,"PAN_IP");
  assert AutoPan.online && phone.disconnects==0 && phone.connects==1;
  service.onDestroy();
 }
 static void lateDeviceGetsFullDhcpWindow(){
  start(true);
  PanAddress.iface=null;
  tick(1100,"PAN_DEVICE");
  tick(7099,"PAN_DEVICE");
  PanAddress.iface="bt-pan";
  tick(7100,"PAN_DHCP");
  AutoPan.refresh(service);
  tick(25099,"PAN_DHCP");
  assert phone.disconnects==0;
  PanAddress.lease=new PanAddress();
  tick(25100,"PAN_IP");
  assert AutoPan.online && phone.disconnects==0;
  service.onDestroy();
 }
 static void refreshCannotExtendDhcp(){
  start(false);
  tick(1100,"PAN_DHCP");
  tick(5270,"PAN_DHCP");
  AutoPan.refresh(service);
  tick(5300,"PAN_DHCP");
  tick(19099,"PAN_DHCP");
  AutoPan.refresh(service);
  tick(19100,"RETRY");
  assert phone.disconnects==1;
  tick(21099,"RETRY");
  tick(21100,"PAN_CONNECT");
  assert phone.connects==2 && phone.disconnects==1;
  service.onDestroy();
 }
 static void missingDeviceTimesOutAndRefreshSkipsBackoff(){
  start(true);
  PanAddress.iface=null;
  tick(1100,"PAN_DEVICE");
  tick(7099,"PAN_DEVICE");
  tick(7100,"RETRY");
  assert phone.disconnects==1;
  tick(8900,"RETRY");
  AutoPan.refresh(service);
  tick(8901,"PAN_CONNECT");
  assert phone.connects==2;
  service.onDestroy();
 }
 public static void main(String[] args){
  refreshBeforeAndDuringDhcp();
  lateDeviceGetsFullDhcpWindow();
  refreshCannotExtendDhcp();
  missingDeviceTimesOutAndRefreshSkipsBackoff();
 }
}
"""


class AutoPanTests(unittest.TestCase):
    def test_refresh_respects_device_and_dhcp_deadlines(self):
        java, javac = java_tools()
        sources = [ROOT / 'pan/src' / (name + '.java') for name in
                   ('AutoPan', 'DriveLoop', 'InternetRecovery', 'InternetUsage')]
        sources.append(ROOT / 'webapp/src/PanPeer.java')
        with tempfile.TemporaryDirectory() as folder:
            for relative, text in {**ANDROID, 'AutoPanHarness.java': HARNESS}.items():
                path = Path(folder) / relative
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_text(text, encoding='utf-8')
                sources.append(path)
            subprocess.run([javac, '-encoding', 'UTF-8', '-d', folder, *sources], check=True)
            subprocess.run([java, '-ea', '-cp', folder, 'io.reikop.revia.dashboard.AutoPanHarness'], check=True)
