// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;
import io.reikop.revia.vehicle.LgReadings;
import io.reikop.revia.vehicle.Telemetry;
import io.reikop.revia.vehicle.VehicleDash;
import java.util.regex.Pattern;

/** One read-only subscription per LG service. All state changes are on the main thread. */
final class LgCarInfo {
    private static final int ACC=1, ILL=3, PARKING=4, REAR_GEAR=5, DAY=9, P_POSITION=11,
        LOW_FUEL=14, DOOR=15, IGN=16, LIGHT_SENSOR=17, PERIODIC=23;
    private static final String TAG="ReviaLG";
    // Keys 2..17 are the binary flags. Some services append four other statuses.
    // The final two can be unset. Ignore the suffix only when all four positions are clear.
    private static final Pattern SNAPSHOT=Pattern.compile("[01]{16}(?:[0-9][0-7](?:[0-9]|null){2})?");
    private static Handler worker;
    final Handler main=new Handler();
    private final VehicleDataClient client;
    private final Context context;
    final LgReadings readings=new LgReadings(VehicleDash.webTelemetry());
    private volatile boolean closed;
    private volatile Link link;
    private volatile Extra extra;
    private boolean reported,extraReported;
    boolean responding,metric;
    volatile boolean additional;
    volatile int ignition=-1;
    private volatile long ignitionAt=-1;
    int illumination=-1,reverse=-1,accessory=-1;
    private int speed=-1;
    private final int[] flags=new int[18];
    private long speedAt,periodicAt=-1,lastFlags=-1;
    private static final int[] KEYS={ILL,PARKING,REAR_GEAR,DAY,P_POSITION,LOW_FUEL,DOOR,IGN,LIGHT_SENSOR};

    LgCarInfo(VehicleDataClient client,Context context,boolean metric){
        this.client=client;this.context=context;this.metric=metric;
        java.util.Arrays.fill(flags,-1);
    }
    void start(){
        // The OEM singletons can bind their own Handler to the calling Looper.
        if(worker==null){
            HandlerThread thread=new HandlerThread("REVIA-CarIF");
            thread.start();
            worker=new Handler(thread.getLooper());
        }
        worker.post(check);
    }
    void stop(){
        closed=true;
        worker.removeCallbacks(check);
        worker.post(new Runnable(){public void run(){disconnect();closeExtra();}});
    }
    int rawSpeed(){
        return SystemClock.elapsedRealtime()-speedAt<Telemetry.LG_SPEED_MS?speed:-1;
    }
    // CarIF snapshots are polled every five seconds. An ACC or lighting event
    // must never extend a previous ignition reading across a lost connection.
    int currentIgnition(long now){
        long at=ignitionAt;
        return !closed&&at>=0&&now>=at&&now-at<11000?ignition:-1;
    }
    boolean periodicFresh(){
        return periodicAt>=0&&SystemClock.elapsedRealtime()-periodicAt<Telemetry.LG_SPEED_MS;
    }
    boolean current(Extra source){return !closed&&source==extra;}
    private void release(Extra old){
        if(old!=null)try{old.close();}
        catch(RuntimeException e){Log.w(TAG,"LG listener release",e);}
        catch(LinkageError e){Log.w(TAG,"LG listener release",e);}
    }
    private void disconnect(){Link old=link;link=null;release(old);}
    private void closeExtra(){Extra old=extra;extra=null;release(old);}
    private void unavailable(Throwable error){
        disconnect();
        if(!reported){Log.w(TAG,"LG CarIF unavailable",error);reported=true;}
        main.post(new Runnable(){public void run(){
            if(closed)return;
            responding=false;accessory=-1;
            if(!periodicFresh())clear();
        }});
    }
    private void clear(){
        ignitionAt=-1;
        speed=illumination=reverse=ignition=-1;
        lastFlags=periodicAt=-1;
        java.util.Arrays.fill(flags,-1);
        readings.clear();
        client.lgDisconnected();
    }
    private void optional(Throwable e){
        closeExtra();
        if(!extraReported){Log.w(TAG,"LG typed notifications unavailable",e);extraReported=true;}
    }
    private final Runnable check=new Runnable(){public void run(){
        if(closed)return;
        if(extra==null)try{
            extra=new LgIvi(context,LgCarInfo.this);
            extra.open();extraReported=false;
        }catch(RuntimeException e){optional(e);}
        catch(LinkageError e){optional(e);}
        try{
            if(link==null){
                link=new OemLink();
                link.open();
            }
            final Link source=link;
            final long at=SystemClock.elapsedRealtime();
            final String state=source.snapshot();
            if(state==null)throw new IllegalStateException("No LG CarIF reply");
            final boolean valid=SNAPSHOT.matcher(state).matches();
            reported=false;
            main.post(new Runnable(){public void run(){
                if(closed||source!=link)return;
                if(!responding)Log.i(TAG,"LG CarIF reply, valid flags="+valid);
                responding=true;
                // A slow snapshot must not undo a newer ignition edge or a live IVI frame.
                if(at<lastFlags||periodicFresh())return;
                if(!valid){
                    if(lastFlags>=0&&at-lastFlags>=11000)clear();
                    return;
                }
                for(int key:KEYS)flags[key]=state.charAt(key-2)-'0';
                update(at);
                ignitionAt=at;
            }});
        }catch(RuntimeException e){unavailable(e);}
        catch(LinkageError e){unavailable(e);}
        if(!closed)worker.postDelayed(this,reported?10000:5000);
    }};
    private void update(long at){
        lastFlags=at;
        illumination=flags[ILL];reverse=flags[REAR_GEAR];
        int next=flags[IGN];
        if(ignition!=next){
            speed=-1;readings.clear();
            client.lgIgnition(next==1,ignition<0);
            ignition=next;
        }
        if(ignition==1)readings.switches(flags[P_POSITION],reverse,flags[PARKING],flags[DOOR],
            flags[LOW_FUEL],flags[DAY],flags[LIGHT_SENSOR],at);
    }
    // PERIODIC_AVN_STATUS has the same two Car IF octets as the initial snapshot.
    boolean periodic(int first,int second,int value,int pwm,long at){
        if(first<0||first>255||second<0||second>255||at<lastFlags)return false;
        boolean handover=!periodicFresh()&&speed>=0&&value==speed&&at-speedAt<100;
        periodicAt=at;
        int bits=(first<<8)|second;
        for(int key:KEYS)flags[key]=(bits>>(17-key))&1;
        update(at);
        ignitionAt=at;
        if(ignition!=1)return false;
        readings.pwm(pwm,at);
        if(!handover)sample(value,at);
        return true;
    }
    private void sample(int value,long at){
        if(ignition!=1||at<speedAt||SystemClock.elapsedRealtime()-at>=Telemetry.LG_SPEED_MS)return;
        speed=value>=0&&value<255?value:-1;
        speedAt=at;
        if(metric)client.lgSpeed(speed,at);
    }
    private void event(final Link source,final int key,final int value,final int pwm){
        final long at=SystemClock.elapsedRealtime();
        main.post(new Runnable(){public void run(){
            if(closed||source!=link)return;
            if(key==PERIODIC){
                // The same sample can arrive through two services. Prefer the typed frame.
                if(!periodicFresh()&&ignition==1&&at>=lastFlags){
                    readings.pwm(pwm,at);sample(value,at);
                }
            }else if(value==0||value==1){
                if(key==ACC)accessory=value;
                else if(at>=lastFlags){
                    flags[key]=value;update(at);
                    if(key==IGN)ignitionAt=at;
                }
            }
        }});
    }
    interface Extra {void open();void close();}
    private interface Link extends Extra {String snapshot();}
    private final class OemLink extends com.lge.ivi.carinfo.ICarIFListener.Stub implements Link {
        private final com.lge.ivi.carinfo.CarInfoManager manager=com.lge.ivi.carinfo.CarInfoManager.getInstance();
        public void open(){manager.registerCarIFListener(this);}
        public String snapshot(){return manager.getCarIF();}
        public void close(){manager.unRegisterCarIFListener(this);}
        public void onACCInfo(int value){event(this,ACC,value,-1);}
        public void onETCStatusChangeInfo(int key,int value){
            for(int observed:KEYS)if(key==observed){event(this,key,value,-1);return;}
        }
        public void onPeriodicAVNStatusInfo(int raw,int illPwm){event(this,PERIODIC,raw,illPwm);}
    }
}
