// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.content.Context;
import android.os.Handler;
import com.hkmc.bcm.BCMManager;
import com.hkmc.bcm.BCMPowerListener;
import com.hkmc.micom.NModeListener;
import com.hkmc.micom.NModeManager;
import com.hkmc.micom.VehicleInfoListener;
import com.hkmc.micom.VehicleInfoManager;
import com.hkmc.pgs.PgsManager;
import com.hkmc.pgs.PgsStatusListener;
import com.hkmc.setup.VideoSetupListener;
import com.hkmc.setup.VideoSetupManager;
import io.reikop.revia.vehicle.VehicleDash;

/** Framework subscriptions, plus N CUSTOM values sent the way the factory N mode app sends them. No stream commands or OEM app IPC. */
final class VehicleDataClient implements Runnable {
    private final Context context;
    private final Handler handler=new Handler();
    private volatile boolean active,ignition;
    private boolean webViewer,updateScreen,lgScreen,trialScreen,lgPhone;
    private LgCarInfo lg;
    static String profileKey(){return "gen5.profile."+android.os.Build.PRODUCT;}
    static String speedKey(){return "gen5.speed."+android.os.Build.PRODUCT;}
    private Gen5Profile profile;
    private String speedSource="";
    private void loadTrial(){
        if(!VehicleProduct.collect(android.os.Build.PRODUCT))return;
        profile=Gen5Profiles.find(context.getSharedPreferences(AnalysisService.PREFS,0).getString(profileKey(),""));
        speedSource=context.getSharedPreferences(AnalysisService.PREFS,0).getString(speedKey(),"");
    }
    private boolean factorySpeed(){return "km/h".equals(speedSource)||"mph".equals(speedSource);}
    /** Refresh a live preview without cycling the BCM, opening an N service or simulating ignition. */
    synchronized void trialScreen(boolean visible){
        if(!VehicleProduct.collect(android.os.Build.PRODUCT))return;
        Gen5Profile old=profile;
        String source=speedSource;
        loadTrial();
        trialScreen=visible&&(profile!=null||factorySpeed());
        if(active&&(old!=profile||!source.equals(speedSource))){
            if(hscan!=null){hscan.stop();hscan=null;}
            VehicleDash.resetSamples();
            run();
        }
        if(trialScreen)start();else stop();
    }
    static final String LG_METRIC="koecn.speedIsKmh";
    synchronized LgCarInfo lgScreen(boolean visible){
        lgScreen=visible;
        if(visible)start();else stop();
        return lg;
    }
    synchronized LgCarInfo phonePower(boolean needed,boolean local){
        if(!VehicleProduct.lg(android.os.Build.PRODUCT))return null;
        lgPhone=needed;
        if(needed)start();else if(!local)stop();
        return lg;
    }
    synchronized void lgDisconnected(){
        if(ignition)VehicleDash.resetSamples();
        ignition=false;
    }
    synchronized void lgIgnition(boolean on,boolean initial){
        if(initial)ignition=on;
        else changeIgnition(on);
    }
    synchronized void lgSpeed(int raw,long at){
        if(ignition)VehicleDash.lgSpeed(raw,at);
    }
    synchronized void lgMetric(boolean metric){
        if(lg==null)return;
        context.getSharedPreferences(AnalysisService.PREFS,0).edit().putBoolean(LG_METRIC,metric).apply();
        lg.metric=metric;
        if(!metric)VehicleDash.webTelemetry().disableLgSpeed();
    }
    synchronized void updateScreen(boolean visible,boolean local){
        updateScreen=visible;
        if(visible)start();else if(!local)stop();
    }
    private volatile com.hkmc.micom.DriveMode feedback;
    com.hkmc.micom.DriveMode feedback(){return active&&ignition?feedback:null;}
    synchronized void webViewer(boolean visible,boolean local){
        webViewer=visible;
        if(visible)start();else if(!local)stop();
    }
    private volatile int generation;
    private int retryMs=2000;
    private volatile HscanDataClient hscan;
    private NModeManager nmode;
    private VehicleInfoManager vehicle;
    private BCMManager power;
    private PgsManager rear;
    private volatile NModeListener nlistener;
    private volatile VehicleInfoListener vlistener;
    private volatile BCMPowerListener plistener;
    private volatile PgsStatusListener rlistener;
    private VideoSetupManager video;
    private volatile VideoSetupListener dlistener;
    VehicleDataClient(Context context){this.context=context;}
    private static VehicleDataClient shared;
    /** One client for the app: the dashboard and the floating window (FloatService) share it, so the car is not asked
     *  twice and values survive the hand-over. Main thread only. */
    static VehicleDataClient shared(Context c){if(shared==null)shared=new VehicleDataClient(c.getApplicationContext());return shared;}
    synchronized void start(){if(active)return;loadTrial();active=true;generation++;retryMs=2000;ignition=false;VehicleDash.resetSamples();run();}
    static void dashboardChanged(){
        VehicleDataClient client=shared;
        if(client!=null&&client.active){
            client.run();
            VehicleDash.resetSamples();
        }
    }
    private boolean accepts(int token){return active&&token==generation&&ignition;}
    // A cold or quick boot may register while the BCM still reports OFF. If its ON callback
    // is missed, re-read the same service without duplicating listeners or assuming power.
    private final Runnable checkPower=new Runnable(){public void run(){
        synchronized(VehicleDataClient.this){
            if(!active||power==null||ignition)return;
            boolean on=false;
            try{on=power.getIGNStatus();}
            catch(RuntimeException unavailable){/* wait for the listener or next read */}
            catch(LinkageError unavailable){/* same */}
            if(on)changeIgnition(true);
            else handler.postDelayed(this,5000);
        }
    }};
    private void changeIgnition(boolean on){
        if(ignition==on)return;
        handler.removeCallbacks(checkPower);
        feedback=null;ignition=on;
        if(hscan!=null)hscan.stop();
        VehicleDash.ignition(on);
        if(on){if(hscan!=null)hscan.start();}
        else if(power!=null)handler.postDelayed(checkPower,2000);
    }
    public synchronized void run(){
        if(!active)return;
        handler.removeCallbacks(this);
        if(VehicleProduct.lg(android.os.Build.PRODUCT)){
            if(lg==null){
                lg=new LgCarInfo(this,context,context.getSharedPreferences(AnalysisService.PREFS,0).getBoolean(LG_METRIC,true));
                lg.start();
            }
            return;
        }
        final int token=generation;
        if(power==null)try{
            power=(BCMManager)com.hkmc.VehicleInfoManager.getInstance(context).getService(com.hkmc.VehicleInfoManager.BCM_SERVICE);
            if(power==null)throw new IllegalStateException("BCM service unavailable");
            ignition=power.getIGNStatus();
            plistener=new BCMPowerListener(){public void onIgnitionChanged(boolean on){
                synchronized(VehicleDataClient.this){
                    if(!active||token!=generation||plistener!=this)return;
                    changeIgnition(on);
                }
            }};
            power.addPowerListener(plistener);
            if(!ignition){handler.removeCallbacks(checkPower);handler.postDelayed(checkPower,2000);}
        }catch(RuntimeException e){releasePower();ignition=false;log("power",e);}catch(LinkageError e){releasePower();ignition=false;log("power",e);}
        String product=android.os.Build.PRODUCT;
        final boolean jsn=VehicleProduct.layout(product)==VehicleProduct.Layout.JSN;
        boolean live=jsn||profile!=null||(speedSource.isEmpty()&&DashboardActivity.enabled(context));
        if(!live&&hscan!=null){hscan.stop();hscan=null;}
        if(jsn&&nmode==null)try{
            nmode=new NModeManager(context);
            nlistener=new NModeListener(){
                public void onPowerTorqueTurboBoostReceived(byte[] b){if(nlistener==this&&accepts(token)){VehicleDash.rpm(b);VehicleDash.calculateObserved();}}
                public void onGForceDataReceived(byte[] b){if(nlistener==this&&accepts(token)){VehicleDash.gforce(b);VehicleDash.calculateObserved();}}
                public void onOilCoolantTemperature(byte[] b){if(nlistener==this&&accepts(token))VehicleDash.temperatures(b);}
                public void onSpeedTempUnitTempReceived(byte[] b){if(nlistener==this&&accepts(token))VehicleDash.units(b);}
                public void onNAddInfoReceived(byte[] b){if(nlistener==this&&accepts(token))VehicleDash.additional(b);}
                // Some OEM app subclasses declare this; captured250902 base/proxy lacks dispatch.
                public void onNModeZeroSpeedChanged(byte[] b){if(nlistener==this&&accepts(token))VehicleDash.wheels(b);}
                // Drive mode (read only): the service's notice when the mode changes; the stock N-mode app reads the same field.
                public void onIndividualDriveModeChanged(com.hkmc.micom.DriveMode m){if(nlistener==this&&accepts(token)){feedback=m;if(m!=null)VehicleDash.driveMode(m.mIsValid,m.mCurrentDrviceMode);}}
            };
            nmode.registerNModeListener(nlistener);
            try{com.hkmc.micom.DriveMode m=nmode.getIndividualDriveMode();if(m!=null&&accepts(token)){feedback=m;VehicleDash.driveMode(m.mIsValid,m.mCurrentDrviceMode);}}   // the mode now, once
            catch(RuntimeException e){log("drive mode",e);}catch(LinkageError e){log("drive mode",e);}
        }catch(RuntimeException e){releaseNmode();log("NMode",e);}catch(LinkageError e){releaseNmode();log("NMode",e);}
        if(vehicle==null)try{
            vehicle=new VehicleInfoManager(context);
            vlistener=new VehicleInfoListener(){public void onVehicleSpeedChanged(int speed){
                synchronized(VehicleDataClient.this){
                    if(vlistener!=this||!accepts(token))return;
                    if(jsn)VehicleDash.speed(speed);
                    else if(factorySpeed())VehicleDash.webTelemetry().gen5Speed(speed,"mph".equals(speedSource),
                        android.os.SystemClock.elapsedRealtime());
                }
            }};
            vehicle.addListener(vlistener);
        }catch(RuntimeException e){releaseVehicle();log("speed",e);}catch(LinkageError e){releaseVehicle();log("speed",e);}
        if(rear==null)try{
            rear=new PgsManager(context);
            rlistener=new PgsStatusListener(){public void onRVMViewStatusChanged(int view){if(rlistener==this&&accepts(token))VehicleDash.rearView(view);}};
            rear.registerPgsStatusListener(rlistener);
        }catch(RuntimeException e){releaseRear();log("rear view",e);}catch(LinkageError e){releaseRear();log("rear view",e);}
        if(video==null)try{   // read-only: the stock screen mode and illumination, for the floating window's day / night look
            video=new VideoSetupManager(context);
            dlistener=new VideoSetupListener(){
                public void onDimChanged(int dim){if(dlistener==this&&active&&token==generation)io.reikop.revia.vehicle.DayNight.oemDim=dim;}
                public void onIlluminateStatusChanged(boolean on){if(dlistener==this&&active&&token==generation)io.reikop.revia.vehicle.DayNight.oemIllum=on?1:0;}
            };
            video.addListener(dlistener);
            io.reikop.revia.vehicle.DayNight.oemDim=video.getDim();io.reikop.revia.vehicle.DayNight.oemIllum=video.getIlluminateStatus()?1:0;
        }catch(RuntimeException e){releaseVideo();log("video setup",e);}catch(LinkageError e){releaseVideo();log("video setup",e);}
        if(live&&hscan==null)try{
            hscan=new HscanDataClient(new HscanDataClient.Gate(){public boolean accepts(){return VehicleDataClient.this.accepts(token);}},
                profile,profile==null?0:profile.speedAddress(speedSource));
        }catch(RuntimeException e){hscan=null;log("HSCAN",e);}catch(LinkageError e){hscan=null;log("HSCAN",e);}
        if(hscan!=null&&ignition)hscan.start();
        // Retry every missing subscriber, including PGS and HSCAN construction.
        // Existing registrations stay in place; unavailable services back off.
        if(power==null||vehicle==null||rear==null||(jsn&&nmode==null)||(live&&hscan==null)){
            handler.postDelayed(this,retryMs);retryMs=Math.min(30000,retryMs*2);
        }else retryMs=2000;
    }
    private final Object sending=new Object();
    /** One N CUSTOM item, then wait for the car's feedback like the factory app (5 s, no retry). */
    String setIndividual(int item,int choice,boolean confirmed){
        synchronized(sending){
            com.hkmc.micom.DriveMode m=feedback();
            if(m==null||m.mIsValid==0||m.mIndividualModeFeedback==null)return "OFF";
            String why=NCustom.refuse(item,choice,confirmed,m.mIndividualModeFeedback,m.mFaultStatus);
            if(why!=null)return why;
            if(NCustom.applied(item,choice,m.mIndividualModeFeedback))return "SET";
            NModeManager manager;
            synchronized(this){manager=nmode;}
            if(manager==null)return "OFF";
            try{manager.setIndividualDriveMode(NCustom.TYPE[item],NCustom.raw(item,choice));}
            catch(RuntimeException e){log("N CUSTOM",e);return "REFUSED";}catch(LinkageError e){log("N CUSTOM",e);return "REFUSED";}
            long end=android.os.SystemClock.elapsedRealtime()+5000;
            while(android.os.SystemClock.elapsedRealtime()<end){
                android.os.SystemClock.sleep(100);
                com.hkmc.micom.DriveMode f=feedback();
                if(f!=null&&f.mIsValid!=0&&NCustom.applied(item,choice,f.mIndividualModeFeedback))return "SET";
            }
            return "TIMEOUT";
        }
    }
    synchronized void stop(){
        if(!active||webViewer||updateScreen||lgScreen||trialScreen||lgPhone)return;active=false;feedback=null;generation++;handler.removeCallbacks(this);
        if(lg!=null){lg.stop();lg=null;lgDisconnected();return;}
        if(hscan!=null){hscan.stop();hscan=null;}
        releaseNmode();releaseVehicle();releasePower();releaseRear();releaseVideo();retryMs=2000;
    }
    private void releaseNmode(){
        NModeManager manager=nmode;NModeListener listener=nlistener;nmode=null;nlistener=null;
        try{if(manager!=null&&listener!=null)manager.unregisterNModeListener(listener);}
        catch(RuntimeException e){log("NMode stop",e);}catch(LinkageError e){log("NMode stop",e);}
    }
    private void releaseVehicle(){
        VehicleInfoManager manager=vehicle;VehicleInfoListener listener=vlistener;vehicle=null;vlistener=null;
        try{if(manager!=null&&listener!=null)manager.removeListener(listener);}
        catch(RuntimeException e){log("speed stop",e);}catch(LinkageError e){log("speed stop",e);}
    }
    private void releasePower(){
        handler.removeCallbacks(checkPower);
        BCMManager manager=power;BCMPowerListener listener=plistener;power=null;plistener=null;
        try{if(manager!=null&&listener!=null)manager.removePowerListener(listener);}
        catch(RuntimeException e){log("power stop",e);}catch(LinkageError e){log("power stop",e);}
    }
    private void releaseRear(){
        PgsManager manager=rear;PgsStatusListener listener=rlistener;rear=null;rlistener=null;
        try{if(manager!=null&&listener!=null)manager.unregisterPgsStatusListener(listener);}
        catch(RuntimeException e){log("rear view stop",e);}catch(LinkageError e){log("rear view stop",e);}
    }
    private void releaseVideo(){
        VideoSetupManager manager=video;VideoSetupListener listener=dlistener;video=null;dlistener=null;
        try{if(manager!=null&&listener!=null)manager.removeListener(listener);}
        catch(RuntimeException e){log("video setup stop",e);}catch(LinkageError e){log("video setup stop",e);}
    }
    private static void log(String source,Throwable error){io.reikop.revia.diagnostics.ErrorLog.record(source,error);android.util.Log.e("NDashboard","Subscription unavailable: "+source,error);}
}
