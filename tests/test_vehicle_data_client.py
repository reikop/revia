# REVIA © 2026 reikop — https://github.com/reikop/revia
# Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
"""Exercise the actual passive subscription client with deterministic OEM/Handler doubles."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest
from test_quick_entry_runtime import java_tools

ROOT = Path(__file__).resolve().parents[1]
STUBS = {
    'com/lge/ivi/IVIMessageManager.java': '''package com.lge.ivi;
public final class IVIMessageManager {
 public static final IVIMessageManager INSTANCE=new IVIMessageManager();
 public static boolean missing;
 public static IVIMessageManager getInstance(android.content.Context c){if(missing)throw new NoClassDefFoundError();return INSTANCE;}
 public OnIVIMessageListener listener;
 public void registerIVIMessageListener(int[] ids,OnIVIMessageListener l){if(ids.length!=12||listener!=null)throw new AssertionError();listener=l;}
 public void unregisterIVIMessageListener(OnIVIMessageListener l){if(listener==l)listener=null;}
}''',
    'android/os/HandlerThread.java': 'package android.os;public class HandlerThread {public HandlerThread(String name){}public void start(){}public Object getLooper(){return this;}}',
    'android/os/Binder.java': 'package android.os;public class Binder implements IBinder {}',
    'android/os/IBinder.java': 'package android.os;public interface IBinder {}',
    'android/os/IInterface.java': 'package android.os;public interface IInterface {IBinder asBinder();}',
    'io/reikop/revia/dashboard/AnalysisService.java': 'package io.reikop.revia.dashboard;class AnalysisService {static final String PREFS="vehicle_analysis";}',
    'io/reikop/revia/vehicle/Telemetry.java': 'package io.reikop.revia.vehicle;public class Telemetry {public static final long LG_SPEED_MS=1500; public static final int PARK_BRAKE=35,GEAR_SELECTOR=30,AMBIENT=14,BAT_VOLTAGE=26,DOOR_DRIVER=45,TAIL_LAMP=54;public int raw=-1;public boolean miles;public void gen5Speed(int n,boolean m,long at){raw=n;miles=m;} public int mode=-1;public void lgDriveMode(int code,long at){mode=code;} public void lgValue(int signal,float value,long at){}public void lgFuel(boolean b,long at){} public void disableLgSpeed(){}}',
    'com/lge/ivi/carinfo/CarInfoManager.java': '''package com.lge.ivi.carinfo;
public final class CarInfoManager {
 public static final CarInfoManager INSTANCE=new CarInfoManager();
 public static boolean missing;
 public static CarInfoManager getInstance(){if(missing)throw new NoClassDefFoundError();return INSTANCE;}
 public ICarIFListener listener;public String snapshot;public int adds,removes;
 public String getCarIF(){return snapshot;}
 public void registerCarIFListener(ICarIFListener l){adds++;listener=l;}
 public void unRegisterCarIFListener(ICarIFListener l){if(listener==l){removes++;listener=null;}}
}''',
    'android/os/Build.java': 'package android.os; public class Build {public static String PRODUCT="jsn_kr";}',

    "io/reikop/revia/diagnostics/ErrorLog.java": "package io.reikop.revia.diagnostics;public class ErrorLog {public static void record(String s,Throwable e){}}",
    'io/reikop/revia/dashboard/DashboardActivity.java': 'package io.reikop.revia.dashboard;class DashboardActivity { static boolean show; static boolean enabled(android.content.Context c){return show;} }',
    'android/content/Context.java': 'package android.content; public class Context {public Context getApplicationContext(){return this;} Boolean enabled;public String profile="",unit="";public String getString(String key,String def){if(!key.endsWith(".pd_kr"))return def;return key.startsWith("gen5.profile.")?profile:unit;}public Context getSharedPreferences(String k,int m){return this;}public Context edit(){return this;}public void apply(){}public boolean getBoolean(String key,boolean def){return enabled==null?def:enabled;}public Context putBoolean(String key,boolean b){enabled=b;return this;}}',
    'android/util/Log.java': 'package android.util; public class Log {public static int i(String t,String m){return 0;}public static int w(String t,String m,Throwable e){return 0;}public static int e(String t,String m,Throwable e){return 0;}}',
    'android/os/Handler.java': '''package android.os; import java.util.*;
public class Handler {
 public Handler(){}public Handler(Object looper){}
 public boolean post(Runnable r){r.run();return true;}
 public static List<Runnable> jobs=new ArrayList<Runnable>();public static long delay;
 public void removeCallbacks(Runnable r){while(jobs.remove(r)){} }
 public boolean postDelayed(Runnable r,long ms){jobs.add(r);delay=ms;return true;}
 public static void next(){if(jobs.size()!=1)throw new AssertionError("one scheduled retry required");jobs.remove(0).run();}
}''',
    'io/reikop/revia/vehicle/VehicleDash.java': '''package io.reikop.revia.vehicle;
public class VehicleDash {static final Telemetry data=new Telemetry();public static Telemetry webTelemetry(){return data;}public static int writes,clears,last;public static void lgSpeed(int raw,long at){writes++;last=raw;}
 public static int transitions;public static void resetSamples(){clears++;}public static void ignition(boolean b){transitions++;resetSamples();}public static void calculateObserved(){}
 public static void rpm(byte[] b){writes++;}public static void gforce(byte[] b){writes++;}
 public static void temperatures(byte[] b){writes++;}public static void units(byte[] b){writes++;}
 public static void additional(byte[] b){writes++;}public static void wheels(byte[] b){writes++;}
 public static void speed(int s){writes++;}public static void rearView(int s){writes++;}
 public static void driveMode(byte v,byte m){writes++;}
}''',
    'io/reikop/revia/dashboard/HscanDataClient.java': '''package io.reikop.revia.dashboard;
final class HscanDataClient {interface Gate {boolean accepts();}static int fail,creates,starts,stops;static Gate gate;
 static Gen5Profile selected;static int speedAddress;boolean live;HscanDataClient(Gate g,Gen5Profile p,int speed){selected=p;speedAddress=speed;creates++;if(fail-->0)throw new IllegalStateException("HSCAN unavailable");gate=g;}
 void start(){if(!live){live=true;starts++;}}void stop(){if(live){live=false;stops++;}}
}''',
    'com/hkmc/VehicleInfoManager.java': '''package com.hkmc;import android.content.Context;import com.hkmc.bcm.BCMManager;
public class VehicleInfoManager {public static final String BCM_SERVICE="bcm";public static VehicleInfoManager getInstance(Context c){return new VehicleInfoManager();}
 public Object getService(String name){return new BCMManager(null);}}
''',
    'com/hkmc/micom/NModeListener.java': '''package com.hkmc.micom;public class NModeListener {
 public void onPowerTorqueTurboBoostReceived(byte[] b){} public void onGForceDataReceived(byte[] b){}
 public void onOilCoolantTemperature(byte[] b){}public void onSpeedTempUnitTempReceived(byte[] b){}
 public void onNAddInfoReceived(byte[] b){}public void onNModeZeroSpeedChanged(byte[] b){}public void onIndividualDriveModeChanged(DriveMode m){}}
''',
    'com/hkmc/micom/VehicleInfoListener.java': 'package com.hkmc.micom;public class VehicleInfoListener {public void onVehicleSpeedChanged(int n){}}',
    'com/hkmc/bcm/BCMPowerListener.java': 'package com.hkmc.bcm;public class BCMPowerListener {public void onIgnitionChanged(boolean b){}}',
    'com/hkmc/micom/DriveMode.java': 'package com.hkmc.micom;public class DriveMode {public byte mIsValid,mCurrentDrviceMode;public byte[] mIndividualModeFeedback,mFaultStatus;}',
    'android/os/SystemClock.java': 'package android.os; public class SystemClock {public static long elapsedRealtime(){return System.nanoTime()/1000000;}public static void sleep(long ms){try{Thread.sleep(ms);}catch(InterruptedException e){}}}',
    'io/reikop/revia/vehicle/DayNight.java': 'package io.reikop.revia.vehicle;public class DayNight {public static volatile int oemDim=-1,oemIllum=-1;}',
    'com/hkmc/setup/VideoSetupListener.java': 'package com.hkmc.setup;public class VideoSetupListener {public void onDimChanged(int d){}public void onIlluminateStatusChanged(boolean on){}}',
    'com/hkmc/setup/VideoSetupManager.java': 'package com.hkmc.setup;public class VideoSetupManager {public VideoSetupManager(android.content.Context c){}public void addListener(VideoSetupListener l){}public void removeListener(VideoSetupListener l){}public boolean getIlluminateStatus(){return false;}public int getDim(){return 0;}}',
    'com/hkmc/pgs/PgsStatusListener.java': 'package com.hkmc.pgs;public class PgsStatusListener {public void onRVMViewStatusChanged(int n){}}',
}
for pkg, cls, listener, add, remove in (
    ('micom', 'NModeManager', 'NModeListener', 'registerNModeListener', 'unregisterNModeListener'),
    ('micom', 'VehicleInfoManager', 'VehicleInfoListener', 'addListener', 'removeListener'),
    ('bcm', 'BCMManager', 'BCMPowerListener', 'addPowerListener', 'removePowerListener'),
    ('pgs', 'PgsManager', 'PgsStatusListener', 'registerPgsStatusListener', 'unregisterPgsStatusListener'),
):
    STUBS[f'com/hkmc/{pkg}/{cls}.java'] = f'''package com.hkmc.{pkg};import android.content.Context;
public class {cls} {{
 public static int creates,adds,removes,failCreate,failAdd;public static boolean failRemove,ignition=true;
 public static {listener} current,previous;
 public {cls}(Context c){{creates++;if(failCreate-->0)throw new IllegalStateException("service not ready");}}
 public void {add}({listener} l){{adds++;previous=current;current=l;if(failAdd-->0)throw new IllegalStateException("partial registration");}}
 public void {remove}({listener} l){{removes++;if(failRemove)throw new IllegalStateException("unregister failed");}}
 public boolean getIGNStatus(){{return ignition;}}
 public com.hkmc.micom.DriveMode getIndividualDriveMode(){{return null;}}
 public void setIndividualDriveMode(int t,int v){{}}
 public static void reset(){{creates=adds=removes=failCreate=failAdd=0;failRemove=false;ignition=true;current=previous=null;}}
}}'''

HARNESS = '''package io.reikop.revia.dashboard;
import static io.reikop.revia.vehicle.LgReadings.Field.*;
import com.lge.ivi.message.*;
import android.content.Context;import android.os.Handler;import com.hkmc.micom.*;import com.hkmc.bcm.*;import com.hkmc.pgs.*;import io.reikop.revia.vehicle.VehicleDash;
public class VehicleDataClientHarness {
 static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 static VehicleDataClient fresh(){Handler.jobs.clear();NModeManager.reset();VehicleInfoManager.reset();BCMManager.reset();PgsManager.reset();HscanDataClient.fail=HscanDataClient.creates=HscanDataClient.starts=HscanDataClient.stops=0;VehicleDash.writes=VehicleDash.clears=VehicleDash.transitions=0;return new VehicleDataClient(new Context());}
 static void ready(){VehicleDataClient c=fresh();c.start();c.start();check(Handler.jobs.isEmpty(),"all ready stops retrying");check(NModeManager.adds==1&&PgsManager.adds==1&&HscanDataClient.starts==1,"start idempotent");c.stop();check(NModeManager.removes==1&&PgsManager.removes==1&&HscanDataClient.stops==1,"all subscriptions released");}
 static void delayedRear(){VehicleDataClient c=fresh();PgsManager.failCreate=2;c.start();check(Handler.jobs.size()==1&&Handler.delay==2000,"PGS-only startup failure retried");Handler.next();check(Handler.delay==4000,"retry backoff");Handler.next();check(Handler.jobs.isEmpty()&&PgsManager.adds==1,"late PGS connects");check(NModeManager.creates==1&&VehicleInfoManager.creates==1&&BCMManager.creates==1,"ready peers not duplicated");c.stop();}
 static void delayedHscan(){VehicleDataClient c=fresh();HscanDataClient.fail=1;c.start();check(Handler.jobs.size()==1,"HSCAN-only failure retried");Handler.next();check(HscanDataClient.starts==1&&Handler.jobs.isEmpty(),"HSCAN recovered");c.stop();}
 static void failedRegistration(){VehicleDataClient c=fresh();NModeManager.failAdd=1;c.start();NModeListener stale=NModeManager.current;check(NModeManager.removes==1,"partial registration cleaned up");stale.onPowerTorqueTurboBoostReceived(new byte[0]);check(VehicleDash.writes==0,"failed registration callback ignored");Handler.next();stale.onPowerTorqueTurboBoostReceived(new byte[0]);check(VehicleDash.writes==0,"same-session old registration ignored");NModeManager.current.onPowerTorqueTurboBoostReceived(new byte[0]);check(VehicleDash.writes==1,"replacement listener delivers");c.stop();}
 static void failedCleanup(){VehicleDataClient c=fresh();NModeManager.failAdd=1;NModeManager.failRemove=true;c.start();NModeListener stale=NModeManager.current;Handler.next();stale.onOilCoolantTemperature(new byte[0]);check(VehicleDash.writes==0,"failed unregister cannot revive old listener");NModeManager.failRemove=false;c.stop();}
 static void powerFailure(){VehicleDataClient c=fresh();BCMManager.failAdd=1;c.start();BCMPowerListener stale=BCMManager.current;check(!HscanDataClient.gate.accepts()&&HscanDataClient.starts==0,"failed BCM must not enable telemetry");stale.onIgnitionChanged(true);check(!HscanDataClient.gate.accepts(),"failed power callback ignored");Handler.next();check(HscanDataClient.starts==1&&HscanDataClient.gate.accepts(),"power registration recovered");c.stop();}
 static void stopInvalidates(){VehicleDataClient c=fresh();c.start();NModeListener n=NModeManager.current;VehicleInfoListener v=VehicleInfoManager.current;PgsStatusListener r=PgsManager.current;BCMPowerListener p=BCMManager.current;c.stop();c.start();n.onOilCoolantTemperature(new byte[0]);v.onVehicleSpeedChanged(42);r.onRVMViewStatusChanged(1);p.onIgnitionChanged(false);check(VehicleDash.writes==0&&HscanDataClient.gate.accepts(),"old generation cannot mutate resumed session");c.stop();}
 static void boundedRetry(){VehicleDataClient c=fresh();PgsManager.failCreate=100;c.start();for(int i=0;i<12;i++){c.run();check(Handler.jobs.size()==1&&Handler.delay<=30000,"bounded single retry");}check(Handler.delay==30000,"delay caps at 30 sec");c.stop();check(Handler.jobs.isEmpty(),"stop cancels retries");c.start();check(Handler.delay==2000,"fresh session resets backoff");c.stop();}
 static void ignitionGate(){VehicleDataClient c=fresh();BCMManager.ignition=false;c.start();check(VehicleDash.transitions==0,"start is not ignition off");NModeManager.current.onOilCoolantTemperature(new byte[0]);check(VehicleDash.writes==0&&HscanDataClient.starts==0,"off gates receive");BCMManager.current.onIgnitionChanged(true);check(HscanDataClient.starts==1,"ignition starts receive");NModeManager.current.onOilCoolantTemperature(new byte[0]);check(VehicleDash.writes==1,"on delivers");BCMManager.current.onIgnitionChanged(false);check(HscanDataClient.stops==1&&!HscanDataClient.gate.accepts(),"off stops receive");check(VehicleDash.transitions==2,"only two real ignition edges");c.stop();}
 static void missedIgnition(){
  VehicleDataClient c=fresh();BCMManager.ignition=false;c.start();
  check(!HscanDataClient.gate.accepts()&&Handler.jobs.size()==1,"boot waits for BCM");
  Handler.next();
  check(HscanDataClient.starts==0&&VehicleDash.transitions==0,"no assumed ignition");
  BCMManager.ignition=true;Handler.next();
  check(HscanDataClient.starts==1&&VehicleDash.transitions==1&&Handler.jobs.isEmpty(),"missed ON recovered");
  BCMManager.current.onIgnitionChanged(true);
  check(VehicleDash.transitions==1&&BCMManager.adds==1&&NModeManager.adds==1,"late callback preserves drive");
  BCMManager.current.onIgnitionChanged(false);
  check(!HscanDataClient.gate.accepts()&&Handler.jobs.size()==1,"warm boot waits for power");
  Handler.next();
  check(HscanDataClient.starts==2&&VehicleDash.transitions==3,"resumed without callback");
  BCMManager.current.onIgnitionChanged(false);c.stop();
  check(Handler.jobs.isEmpty(),"release cancels power check");
 }
 static void web(){
  VehicleDataClient c=fresh();c.start();c.webViewer(true,true);c.stop();
  check(NModeManager.adds==1&&NModeManager.removes==0,"viewer retains existing subscriptions");
  DriveMode m=new DriveMode();NModeManager.current.onIndividualDriveModeChanged(m);
  check(c.feedback()==m,"feedback observed");
  c.webViewer(false,false);check(c.feedback()==null&&NModeManager.removes==1,"last viewer leaves");
  c.webViewer(true,false);c.webViewer(false,true);check(NModeManager.adds==2&&NModeManager.removes==1,"handover to dashboard");
  c.stop();
  c.updateScreen(true,false);c.webViewer(true,false);c.webViewer(false,false);c.stop();
  check(NModeManager.adds==3&&NModeManager.removes==2,"OTA retains a speed feed even if the viewer leaves");
  c.updateScreen(false,false);check(NModeManager.removes==3,"last OTA screen releases subscriptions");
 }
 static void trial(){
  android.os.Build.PRODUCT="pd_kr";
  fresh();Context prefs=new Context();VehicleDataClient c=new VehicleDataClient(prefs);
  prefs.profile="veloster-js-n-da";
  c.start();
  VehicleInfoManager.current.onVehicleSpeedChanged(99);
  check(HscanDataClient.creates==0&&VehicleDash.webTelemetry().raw==-1,"unknown layout and unconfirmed unit");
  prefs.unit="mph";c.trialScreen(true);
  VehicleInfoManager.current.onVehicleSpeedChanged(50);
  check(VehicleDash.webTelemetry().raw==50&&VehicleDash.webTelemetry().miles&&HscanDataClient.creates==0,"independent OEM speed");
  prefs.profile="i30-pd";c.trialScreen(true);c.stop();
  check(HscanDataClient.starts==1&&HscanDataClient.speedAddress==0&&HscanDataClient.selected.id.equals("i30-pd"),"preview retained, OEM wins");
  prefs.unit="";c.trialScreen(true);
  VehicleInfoManager.current.onVehicleSpeedChanged(60);
  check(HscanDataClient.starts==2&&HscanDataClient.stops==1&&HscanDataClient.speedAddress==0x4f1&&VehicleDash.webTelemetry().raw==50,"C7 only");
  BCMManager.current.onIgnitionChanged(false);check(!HscanDataClient.gate.accepts(),"off suspends trial");
  BCMManager.current.onIgnitionChanged(true);check(HscanDataClient.starts==3,"resume trial after restart");
  c.trialScreen(false);check(HscanDataClient.stops==3,"closing preview releases trial");
  c.start();check(HscanDataClient.starts==4&&NModeManager.adds==0,"dashboard loads saved profile without NMode");
  c.stop();
  android.os.Build.PRODUCT="unrelated";c.start();check(HscanDataClient.creates==3,"profile is per product");c.stop();
  android.os.Build.PRODUCT="pd_kr";prefs.unit="ems";c.start();
  check(HscanDataClient.speedAddress==0x316,"saved EMS speed");
  prefs.unit="tcu";c.trialScreen(true);
  check(HscanDataClient.speedAddress==0x112,"switch to TCU");
  prefs.profile="sonata-lf-hybrid-hev";c.trialScreen(true);
  VehicleInfoManager.current.onVehicleSpeedChanged(70);
  check(HscanDataClient.speedAddress==0&&VehicleDash.webTelemetry().raw==50,"no implicit fallback on profile change");
  c.trialScreen(false);
  android.os.Build.PRODUCT="jsn_kr";
 }
 static void other(){
  android.os.Build.PRODUCT="pd_kr";
  VehicleDataClient c=fresh();c.start();
  check(NModeManager.adds==0&&HscanDataClient.creates==0,"do not decode other cars as JSN");
  check(VehicleInfoManager.creates==1&&PgsManager.adds==1&&Handler.jobs.isEmpty(),"regular subscriptions remain available");
  c.stop();DashboardActivity.show=true;
  for(String p:new String[]{"pd_kr","js_kr","adpe_kr","tlfl_kr","qx_kr","tm_kr","other_kr","pd_kr2"}){
   android.os.Build.PRODUCT=p;c=fresh();c.start();
   check(NModeManager.adds==0&&HscanDataClient.starts==1,"trial start "+p);
   VehicleInfoManager.current.onVehicleSpeedChanged(100);
   check(VehicleDash.writes==0,"no unitless speed overwrite");
   c.stop();
  }
  DashboardActivity.show=false;android.os.Build.PRODUCT="jsn_kr";
 }
 static void lg(){
  android.os.Build.PRODUCT="koecn";
  com.lge.ivi.carinfo.CarInfoManager m=com.lge.ivi.carinfo.CarInfoManager.INSTANCE;
  VehicleDataClient c=fresh();m.missing=true;com.lge.ivi.IVIMessageManager.missing=true;
  LgCarInfo info=c.lgScreen(true);
  check(!info.responding&&!VehicleProduct.collect("koecn")&&!VehicleProduct.dashboardDefault("koecn"),"LG waits for library");
  m.missing=false;com.lge.ivi.IVIMessageManager.missing=false;m.snapshot="nullnullnullnull";Handler.next();
  check(info.responding&&info.ignition==-1&&info.rawSpeed()==-1,"unknown snapshot");
  check(NModeManager.adds==0&&VehicleInfoManager.adds==0&&HscanDataClient.creates==0&&PgsManager.adds==0&&BCMManager.adds==0,"LG only");
  com.lge.ivi.carinfo.ICarIFListener old=m.listener;
  old.onACCInfo(1);old.onETCStatusChangeInfo(12,1);old.onPeriodicAVNStatusInfo(0,50);
  check(info.accessory==1&&info.ignition==-1&&info.rawSpeed()==-1,"ACC and IGN3 are not IGN");
  check(info.currentIgnition(android.os.SystemClock.elapsedRealtime())==-1,"no PAN power from ACC");
  for(String invalid:new String[]{"000000000000001","00000000000000200000","00000000000000100",
       "0000000000000010010","000000000000001000001","0000000000000010x300",
       "00000000000000100800","000000000000001000null","000000000000001000nullnullx"}){
   m.snapshot=invalid;Handler.next();
   check(info.ignition==-1&&info.reverse==-1,"ambiguous snapshot rejected");
  }
  for(String suffix:new String[]{"12nullnull","03null1","171null","0000"}){
   m.snapshot="0000000000000011"+suffix;Handler.next();
   check(info.ignition==1&&info.reverse==0&&info.illumination==0&&VehicleDash.transitions==0,
         "extended CarIF uses only the original flags");
   check(info.readings.value(LIGHT_SENSOR,android.os.SystemClock.elapsedRealtime())==1,
         "light sensor still at position 16");
  }
  m.snapshot="0101000000000010";Handler.next();
  check(info.ignition==1&&info.illumination==1&&info.reverse==1&&VehicleDash.transitions==0,"snapshot does not restart drive");
  long phoneAt=android.os.SystemClock.elapsedRealtime();
  check(info.currentIgnition(phoneAt)==1&&info.currentIgnition(phoneAt+11000)==-1,"PAN expires stale power");
  check(info.readings.value(LIGHT_SENSOR,android.os.SystemClock.elapsedRealtime())==0,"snapshot key 17 last character");
  old.onETCStatusChangeInfo(17,1);old.onETCStatusChangeInfo(9,1);
  check(info.readings.value(LIGHT_SENSOR,android.os.SystemClock.elapsedRealtime())==1&&
        info.readings.value(AUTO_LIGHT,android.os.SystemClock.elapsedRealtime())==1,"CarIF light and day events");
  old.onETCStatusChangeInfo(16,1);old.onPeriodicAVNStatusInfo(42,77);
  check(info.metric&&info.rawSpeed()==42&&VehicleDash.writes==1&&VehicleDash.last==42,"km/h is the default");
  c.lgMetric(false);VehicleDash.writes=0;
  c.lgMetric(true);check(VehicleDash.writes==0,"no old sample on opt-in");
  old.onPeriodicAVNStatusInfo(0,77);check(VehicleDash.last==0&&VehicleDash.writes==1,"real zero");
  old.onPeriodicAVNStatusInfo(55,80);check(VehicleDash.last==55,"first argument is speed");
  old.onPeriodicAVNStatusInfo(255,77);check(info.rawSpeed()==-1&&VehicleDash.last==-1,"invalid speed");
  old.onETCStatusChangeInfo(16,0);old.onETCStatusChangeInfo(16,2);old.onPeriodicAVNStatusInfo(42,0);
  check(info.ignition==0&&info.rawSpeed()==-1&&VehicleDash.transitions==1,"off");
  old.onETCStatusChangeInfo(16,1);old.onETCStatusChangeInfo(16,1);
  check(VehicleDash.transitions==2,"one new drive");
  m.snapshot=null;Handler.next();check(!info.responding&&m.listener==null&&info.ignition==-1,"disconnect");
  check(info.currentIgnition(android.os.SystemClock.elapsedRealtime())==-1,"PAN loses power information on disconnect");
  m.snapshot="0000000000000010";Handler.next();
  old.onPeriodicAVNStatusInfo(5,0);check(info.rawSpeed()==-1&&VehicleDash.transitions==2,"old generation rejected");
  c.stop();check(m.listener!=null,"status screen keeps subscription");
  c.lgScreen(false);check(m.removes==2&&Handler.jobs.isEmpty(),"unsubscribe");
  info=c.lgScreen(true);check(info.metric,"scale choice retained");c.lgMetric(false);
  m.listener.onPeriodicAVNStatusInfo(21,44);check(VehicleDash.last==-1,"scale disabled");
  c.lgScreen(false);info=c.lgScreen(true);check(!info.metric,"explicit opt-out retained");
  c.lgMetric(true);
  com.lge.ivi.OnIVIMessageListener iv=com.lge.ivi.IVIMessageManager.INSTANCE.listener;
  com.lge.ivi.message.PeriodicAvnStatus periodic=new com.lge.ivi.message.PeriodicAvnStatus();
  periodic.carIf1=64;periodic.carIf2=3;periodic.speed=60;periodic.battVoltagAd=2600;periodic.powerState=37;
  int count=VehicleDash.writes;
  iv.onIVIMessage(periodic);m.listener.onPeriodicAVNStatusInfo(60,70);
  check(VehicleDash.writes==count+1&&VehicleDash.last==60&&info.ignition==1&&info.illumination==1,"one measurement from two listeners");
  m.snapshot="000000000000000012nullnull";Handler.next();
  check(info.ignition==1&&info.rawSpeed()==60,"live periodic flags outrank extended CarIF");
  long at=android.os.SystemClock.elapsedRealtime();
  check(info.readings.value(POWER_RAW,at)==37&&info.accessory==-1,"power code remains independent of ACC");
  check(info.readings.value(LIGHT_SENSOR,at)==1&&info.readings.value(AUTO_LIGHT,at)==0,"typed light sensor, night");
  check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.VOLTAGE,at)>12,"battery");
  com.lge.ivi.message.DatcP2 temp=new com.lge.ivi.message.DatcP2();temp.datcAmbientTempC=126;iv.onIVIMessage(temp);
  check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.AMBIENT,android.os.SystemClock.elapsedRealtime())==22,"outside C");
  {
   com.lge.ivi.message.GwDatcP5 frame=new com.lge.ivi.message.GwDatcP5();
   frame.datcAmbientTempC=131;iv.onIVIMessage(frame);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.AMBIENT,android.os.SystemClock.elapsedRealtime())==24.5f,"GwDatcP5");
  }
  {
   com.lge.ivi.message.DatcPe02 frame=new com.lge.ivi.message.DatcPe02();
   frame.datcDrTempDispC=14;iv.onIVIMessage(frame);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.DRIVER_SET,android.os.SystemClock.elapsedRealtime())==21,"DatcPe02");
  }
  {
   com.lge.ivi.message.DatcPe03 frame=new com.lge.ivi.message.DatcPe03();
   frame.datcMainBlowerDisp=9;iv.onIVIMessage(frame);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.FAN,android.os.SystemClock.elapsedRealtime())==9,"DatcPe03");
  }
  {
   com.lge.ivi.message.DatcPe04 frame=new com.lge.ivi.message.DatcPe04();
   frame.datcAqsLevelOut=5;iv.onIVIMessage(frame);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.AQS_LEVEL,android.os.SystemClock.elapsedRealtime())==5,"DatcPe04");
  }
  {
   com.lge.ivi.message.DatcPe05 frame=new com.lge.ivi.message.DatcPe05();
   frame.datcDrVentSeatDisp=4;iv.onIVIMessage(frame);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.VENT_LEFT,android.os.SystemClock.elapsedRealtime())==3,"DatcPe05");
  }
  {
   com.lge.ivi.message.CanGwChassisPe1 frame=new com.lge.ivi.message.CanGwChassisPe1();
   frame.cInhibitState=6;frame.batSoc=72;frame.batSnsrError=1;frame.batSnsrState=2;iv.onIVIMessage(frame);
   long stamp=android.os.SystemClock.elapsedRealtime();
   check(info.readings.value(BAT_ERROR,stamp)==1&&info.readings.value(BAT_STATE,stamp)==2&&
         info.readings.value(BAT_INVALID,stamp)==0&&Float.isNaN(info.readings.value(SOC_RAW,stamp)),"battery status gates SOC");
   frame.batSnsrError=frame.batSnsrState=0;iv.onIVIMessage(frame);
   check(info.readings.value(SOC_RAW,android.os.SystemClock.elapsedRealtime())==72,"battery status recovered");
   iv.onIVIMessage(null);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.SELECTOR,android.os.SystemClock.elapsedRealtime())==2,"CanGwChassisPe1");
  }
  {
   com.lge.ivi.message.CanCluPe01 frame=new com.lge.ivi.message.CanCluPe01();
   // CLUSTER_TEST
  }
  {
   com.lge.ivi.message.CanCluP05 frame=new com.lge.ivi.message.CanCluP05();
   frame.cluDteWarn=1;iv.onIVIMessage(frame);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.DTE_WARN,android.os.SystemClock.elapsedRealtime())==1,"CanCluP05");
  }
  {
   com.lge.ivi.message.CanGwIpmPe1 frame=new com.lge.ivi.message.CanGwIpmPe1();
   frame.cTailLampActivity=2;iv.onIVIMessage(frame);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.TAIL,android.os.SystemClock.elapsedRealtime())==1,"CanGwIpmPe1");
  }
  {
   com.lge.ivi.message.DatcPB01 frame=new com.lge.ivi.message.DatcPB01();
   frame.cWheelRl=225;iv.onIVIMessage(frame);
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.WHEEL_RL,android.os.SystemClock.elapsedRealtime())==225,"DatcPB01");
  }
  periodic.carIf2=0;iv.onIVIMessage(periodic);
  check(info.rawSpeed()==-1&&info.ignition==0&&Float.isNaN(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.VOLTAGE,android.os.SystemClock.elapsedRealtime())),"off clears readings");
  for(io.reikop.revia.vehicle.LgReadings.Field field:new io.reikop.revia.vehicle.LgReadings.Field[]{
       POWER_RAW,LIGHT_SENSOR,BAT_ERROR,BAT_STATE,BAT_INVALID,SOC_RAW})
   check(Float.isNaN(info.readings.value(field,android.os.SystemClock.elapsedRealtime())),"off clears "+field);
  c.lgScreen(false);periodic.carIf2=2;iv.onIVIMessage(periodic);
  check(com.lge.ivi.IVIMessageManager.INSTANCE.listener==null&&info.ignition==0,"listener released, late event ignored");
  m.missing=true;
  info=c.lgScreen(true);
  int before=VehicleDash.writes;
  iv=com.lge.ivi.IVIMessageManager.INSTANCE.listener;
  iv.onIVIMessage(periodic);
  check(!info.responding&&info.ignition==1&&info.rawSpeed()==60&&VehicleDash.writes==before+1,"IVI alone feeds speed");
  Handler.next();
  check(info.ignition==1&&info.rawSpeed()==60,"absent CarInfo does not clear a live IVI subscription");
  check(c.phonePower(true,false)==info,"PAN borrows the current subscription");
  c.lgScreen(false);c.stop();
  check(info.currentIgnition(android.os.SystemClock.elapsedRealtime())==1&&
         com.lge.ivi.IVIMessageManager.INSTANCE.listener==iv,"PAN remains subscribed after screen closes");
  periodic.carIf2=0;iv.onIVIMessage(periodic);
  check(info.currentIgnition(android.os.SystemClock.elapsedRealtime())==0&&info.rawSpeed()==-1,"IVI alone sees ignition off");
  c.phonePower(false,false);m.missing=false;
  check(info.currentIgnition(android.os.SystemClock.elapsedRealtime())==-1&&
        com.lge.ivi.IVIMessageManager.INSTANCE.listener==null,"PAN releases the last listener");
  info=c.phonePower(true,false);
  check(info!=null&&c.lgScreen(true)==info,"PAN cold start shares the screen subscription");
  c.phonePower(false,false);
  check(m.listener!=null,"screen remains after PAN stops");
  c.lgScreen(false);
  android.os.Build.PRODUCT="jsn_kr";
  check(c.phonePower(true,false)==null,"Mobis does not use LG ignition");
 }
 public static void main(String[] a){lg();other();trial();web();ready();delayedRear();delayedHscan();failedRegistration();failedCleanup();powerFailure();stopInvalidates();boundedRetry();ignitionGate();missedIgnition();System.out.println("PASS 14 vehicle subscription lifecycle scenarios");}
}'''

ECONOMY_CLUSTER = '''   frame.cCluActiveEcoSw=2;frame.cDrivingModeState=2;frame.cDrivingModeOn=1;iv.onIVIMessage(frame);
   check(VehicleDash.webTelemetry().mode==2,"economy mode enabled");
   frame.cDrivingModeOn=0;iv.onIVIMessage(frame);
   check(VehicleDash.webTelemetry().mode==-1,"economy mode disabled");
   check(info.readings.value(io.reikop.revia.vehicle.LgReadings.Field.ECO_SWITCH,android.os.SystemClock.elapsedRealtime())==1,"CanCluPe01");
   check(!info.additional,"no new code tab without supporting messages");'''
STANDARD_CLUSTER = '''   frame.cDRVDRSW=1;frame.cfCluLowfuelWarning=1;frame.cDrivingModeState=4;
   frame.cluRheostatLvl=17;frame.cluOutTempC=123;iv.onIVIMessage(frame);
   long now=android.os.SystemClock.elapsedRealtime();
   check(info.additional&&info.readings.value(DRIVER_DOOR,now)==1&&info.readings.value(LOW_FUEL,now)==1,"standard door/fuel");
   check(info.readings.value(MODE,now)==4&&info.readings.value(DIMMER,now)==17,"standard mode/dimmer");
   check(Float.isNaN(info.readings.value(ECO_SWITCH,now))&&Float.isNaN(info.readings.value(CLUSTER_POWER,now)),"missing fields stay unknown");
   check(info.readings.value(CLU_OUT,now)==123,"cluster raw");
   frame.cDrivingModeState=1;iv.onIVIMessage(frame);
   check(VehicleDash.webTelemetry().mode==1,"standard direct mode");
   frame.cDrivingModeState=0;iv.onIVIMessage(frame);
   check(VehicleDash.webTelemetry().mode==-1,"clear shared mode on reserved code");
   check(Float.isNaN(info.readings.value(MODE,android.os.SystemClock.elapsedRealtime())),"standard mode zero reserved");
   frame.cDrivingModeState=5;iv.onIVIMessage(frame);
   check(Float.isNaN(info.readings.value(MODE,android.os.SystemClock.elapsedRealtime())),"no economy mode five");
   int measurements=VehicleDash.writes;
   TmuEventCCanDataEMS1 rpm=new TmuEventCCanDataEMS1();
   rpm.CrEmsEngSpdRpm=6000;rpm.CrEmsVehSpdKmh=43;iv.onIVIMessage(rpm);
   TmuEventCCanDataEMS2 pedal=new TmuEventCCanDataEMS2();
   pedal.CrEmsAccPedDepPc=48;pedal.CrEmsIdlTgtSpdRpm=70;pedal.CrEmsFueCon_uL=513;iv.onIVIMessage(pedal);
   TmuEventCCanDataEMS3 coolant=new TmuEventCCanDataEMS3();
   coolant.CrEmsEngColTempC=148;iv.onIVIMessage(coolant);
   TmuEventCCanDataEMS6 oil=new TmuEventCCanDataEMS6();
   oil.CrEmsEngoilTempC=147;iv.onIVIMessage(oil);
   TmuEventCCanDataWHL_SPD11 wheels=new TmuEventCCanDataWHL_SPD11();
   wheels.WhlSpdFL=1024;wheels.WhlSpdFR=16383;wheels.WhlSpdRL=42;wheels.WhlSpdRR=43;iv.onIVIMessage(wheels);
   TmuEventCCanDataTPMS11 lamp=new TmuEventCCanDataTPMS11();
   lamp.TpmsWLamp=1;iv.onIVIMessage(lamp);
   GwCluP gw=new GwCluP();gw.CfCluDisplaySpeed=333;gw.COdometer=10000000;gw.CfCluSpeedUnit=2;iv.onIVIMessage(gw);
   now=android.os.SystemClock.elapsedRealtime();
   check(info.readings.value(EMS_RPM,now)==6000&&info.readings.value(EMS_PEDAL,now)==48,"raw engine and pedal");
   check(info.readings.value(EMS_COOLANT,now)==148&&info.readings.value(EMS_OIL,now)==147,"raw temperature codes");
   check(info.readings.value(WHL_FL,now)==1024&&Float.isNaN(info.readings.value(WHL_FR,now)),"wheel code bounds");
   check(info.readings.value(WHL_RL,now)==42&&info.readings.value(WHL_RR,now)==43,"rear wheel order");
   check(info.readings.value(EMS_IDLE,now)==70&&info.readings.value(EMS_FUEL,now)==513,"idle and fuel raw codes");
   check(info.readings.value(EMS_SPEED,now)==43&&info.readings.value(GW_SPEED,now)==333,"independent speed codes");
   check(info.readings.value(TYRE_LAMP,now)==1&&info.readings.value(GW_ODO,now)==10000000&&info.readings.value(GW_UNIT,now)==2,"warning, odometer and unit");
   check(Float.isNaN(info.readings.value(EMS_RPM,now+3000)),"extra codes expire");
   check(VehicleDash.writes==measurements&&info.rawSpeed()==60,"raw codes do not change speed");'''
STANDARD_FIELDS = {
    'CanCluPe01': ('CAN_CLU_PE_01', 'cDRVDRSW,cfCluLowfuelWarning,cDrivingModeState,cluRheostatLvl,cluOutTempC'),
    'TmuEventCCanDataEMS1': ('TMU_EVENT_C_CAN_DATA_EMS1', 'CrEmsEngSpdRpm,CrEmsVehSpdKmh'),
    'TmuEventCCanDataEMS3': ('TMU_EVENT_C_CAN_DATA_EMS3', 'CrEmsEngColTempC'),
    'TmuEventCCanDataEMS6': ('TMU_EVENT_C_CAN_DATA_EMS6', 'CrEmsEngoilTempC'),
    'TmuEventCCanDataEMS2': ('TMU_EVENT_C_CAN_DATA_EMS2', 'CrEmsAccPedDepPc,CrEmsIdlTgtSpdRpm,CrEmsFueCon_uL'),
    'TmuEventCCanDataWHL_SPD11': ('TMU_EVENT_C_CAN_DATA_WHL_SPD11', 'WhlSpdFL,WhlSpdFR,WhlSpdRL,WhlSpdRR'),
    'TmuEventCCanDataTPMS11': ('TMU_EVENT_C_CAN_DATA_TPMS11', 'TpmsWLamp'),
    'GwCluP': ('GW_CLU_P', 'COdometer,CfCluDisplaySpeed,CfCluSpeedUnit'),
}


class VehicleDataClientTests(unittest.TestCase):
    def test_lifecycle(self):
        self.run_lifecycle(False)

    def test_standard_ivi(self):
        self.run_lifecycle(True)

    def run_lifecycle(self, standard):
        java, javac = java_tools()
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            sources = [ROOT / 'apps/dashboard/src/io/reikop/revia/dashboard/VehicleProduct.java']
            sources.extend(sources[0].with_name(name + '.java') for name in ('Gen5Profile', 'Gen5Profiles'))
            sources.extend([sources[0].with_name('LgCarInfo.java'), ROOT / 'compile-stubs/src/com/lge/ivi/carinfo/ICarIFListener.java'])
            sources.extend([sources[0].with_name('LgIvi.java'), ROOT / 'shared/src/io/reikop/revia/vehicle/LgReadings.java'])
            abi = ROOT / 'compile-stubs/src/com/lge/ivi'
            sources.extend((abi / 'message').glob('*.java'))
            sources.extend(abi / name for name in ['IVIMessage.java', 'OnIVIMessageListener.java'])
            # Compile-only enums have no runtime ID provider. Use distinct local IDs.
            stubs = dict(STUBS)
            stubs['com/lge/ivi/eIVIMessage.java'] = (abi / 'eIVIMessage.java').read_text().replace(
                'throw new UnsupportedOperationException();', 'return ordinal();')
            if standard:
                sources.remove(abi / 'message/CanCluPe01.java')
                optional = []
                for name, (enum, fields) in STANDARD_FIELDS.items():
                    stubs[f'com/lge/ivi/message/{name}.java'] = (
                        'package com.lge.ivi.message;'
                        f'public final class {name} extends com.lge.ivi.IVIMessage {{public int {fields};}}')
                    if name != 'CanCluPe01':
                        optional.append(enum)
                enum_file = 'com/lge/ivi/eIVIMessage.java'
                stubs[enum_file] = stubs[enum_file].replace('DATC_PE_04;', 'DATC_PE_04,' + ','.join(optional) + ';')
                manager = 'com/lge/ivi/IVIMessageManager.java'
                stubs[manager] = stubs[manager].replace('ids.length!=12', 'ids.length!=19')
            for name, text in stubs.items():
                p = root / name
                p.parent.mkdir(parents=True, exist_ok=True)
                p.write_text(text)
                sources.append(p)
            harness = root / 'io/reikop/revia/dashboard/VehicleDataClientHarness.java'
            harness.write_text(HARNESS.replace('// CLUSTER_TEST', STANDARD_CLUSTER if standard else ECONOMY_CLUSTER))
            source = Path(os.environ.get('VN_VEHICLE_CLIENT_SOURCE', ROOT / 'apps/dashboard/src/io/reikop/revia/dashboard/VehicleDataClient.java'))
            result = subprocess.run([javac, '-source', '7', '-target', '7', '-d', str(root), *map(str, sources), str(harness), str(source), str(ROOT / 'webapp/src/NCustom.java')], capture_output=True, text=True)
            self.assertEqual(result.returncode, 0, result.stderr)
            result = subprocess.run([java, '-cp', str(root), 'io.reikop.revia.dashboard.VehicleDataClientHarness'], capture_output=True, text=True, timeout=20)
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
            self.assertIn('PASS 14', result.stdout)

if __name__ == '__main__':
    unittest.main()
