// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.dashboard.Gen5Profiles.TM;
import io.reikop.revia.vehicle.Telemetry;

/** Passive tm_kr preview. Only complete, reviewed batches can publish their own fields.
 * The three observed batches are a subset of the stream, not a full manual profile. */
final class TmSignals {
    private static final long WINDOW=500;
    private long base=-1,last=-1;
    private boolean confirmed;
    private int[] batch;
    private final byte[] battery=new byte[8],cluster=new byte[4],rpm=new byte[8],
                         oil=new byte[8],engine=new byte[8];

    void reset(){base=last=-1;confirmed=false;batch=null;}
    long readyUntil(){return confirmed?base+WINDOW:-1;}

    // Called only after HscanFrameDecoder has checked bounds, checksum and padding.
    boolean observe(byte[] frame,long now){
        if(now<last||base<0||now-base>=WINDOW)reset();
        last=now;
        int first=frame[11]&255, count=frame[9]&255;
        batch=first==TM.BASE[0]?TM.BASE:first==TM.DRIVE[0]?TM.DRIVE:first==TM.ENGINE[0]?TM.ENGINE:null;
        if(batch!=null&&count!=batch.length){reset();return false;}
        for(int i=0,p=11;i<count;i++){
            int slot=frame[p++]&255,size=frame[p++]&255;
            int expected=slot<TM.LENGTHS.length()?TM.LENGTHS.charAt(slot)-'0':0;
            if((expected!=0&&expected!=size)||(batch!=null&&slot!=batch[i])){
                reset();
                return false;
            }
            if(batch!=null){
                byte[] dest=slot==TM.BATTERY?battery:slot==TM.CLUSTER?cluster:
                    slot==TM.RPM?rpm:slot==TM.OIL?oil:slot==TM.COOLANT_PEDAL?engine:null;
                if(dest!=null)System.arraycopy(frame,p,dest,0,size);
            }
            p+=size;
        }
        if(batch==TM.BASE){
            if(base>=0&&now>base)confirmed=true;
            base=now;
        }else if(batch!=null&&base>=0)confirmed=true;
        return true;
    }

    // A fully matched existing reader keeps its own speed and engine sources.
    void publish(Telemetry data,long now,boolean supplement){
        if(now>=readyUntil())return;
        if(batch==TM.BASE)data.tmBattery(battery,now,supplement);
        else if(batch==TM.DRIVE)data.tmDrive(cluster,rpm,oil,now,supplement);
        else if(batch==TM.ENGINE&&!supplement)data.tmEngine(engine,now);
    }
}
