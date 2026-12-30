// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.vehicle.Telemetry;
import io.reikop.revia.vehicle.DriveFeed;
import io.reikop.revia.vehicle.DriveSignals;
import io.reikop.revia.dashboard.VehicleProduct.Layout;

/**
 * Passive trial input, downstream of HscanFrameDecoder's complete C7 validation.
 * PD evidence: sung9155/i30-pd-dashboard, aa371f30, i30pd_port/HSCAN_DECODE.md.
 * JS and JFPE are provisional OEM tables. Never guess a model from traffic.
 */
final class TrialSignals implements HscanFrameDecoder.Frames {
    private static final long WINDOW=2000;
    private final Telemetry telemetry;
    private final int[] ids=new int[128], lengths=new int[128];
    private final byte[][] payload=new byte[9][];
    private long cluster,rpm,engine,variant;
    private boolean published;

    TrialSignals(Layout layout,Telemetry telemetry){
        this.telemetry=telemetry;
        if(layout==Layout.PD||layout==Layout.JS){
            map(0x01,8,0x541);
            map(0x02,4,0x4f1);
            map(0x04,8,0x50c);
            map(0x07,layout==Layout.PD?3:4,0x501);
            map(0x08,8,0x316);
            map(0x09,8,0x329);
            map(0x0a,8,0x545);
            map(0x0b,8,0x547);
            map(0x13,8,0x220);
            map(0x19,5,0x2b0);
            map(0x20,6,0x593);
            map(layout==Layout.PD?0x21:0x22,6,0x200);
        }else if(layout==Layout.JFPE){
            map(0x09,8,0x541);
            map(0x10,4,0x4f1);
            map(0x12,8,0x50c);
            map(0x1d,3,0x501);
            map(0x20,8,0x316);
            map(0x22,8,0x545);
            map(0x23,8,0x547);
            map(0x30,8,0x220);
            map(0x53,5,0x2b0);
            map(0x66,6,0x593);
            map(0x6e,8,0x386);
            map(0x73,8,0x329);
            map(0x76,6,0x200);
        }else throw new IllegalArgumentException("trial layout");
        reset();
    }

    private void map(int function,int length,int id){
        ids[function]=id;
        lengths[function]=length;
        if(payload[length]==null)payload[length]=new byte[length];
    }
    void reset(){cluster=rpm=engine=variant=-1;}
    long readyUntil(){
        long oldest=Math.min(Math.min(cluster,rpm),Math.min(engine,variant));
        return oldest<0?-1:oldest+WINDOW;
    }
    boolean ready(long now){
        return now<readyUntil() && now>=Math.max(Math.max(cluster,rpm),Math.max(engine,variant));
    }
    public void valid(byte[] frame,long now){
        int count=frame[9]&255; // The validated count is at most 84.
        // Reject contradictory lengths before publishing any record in this batch.
        // ECS11 separates PD from JS, and the JFPE candidates from JSN.
        for(int i=0,p=11;i<count;i++){
            int slot=frame[p++]&255, size=frame[p++]&255;
            if(slot<128 && ids[slot]!=0){
                if(size!=lengths[slot]){
                    reset();
                    // The renderer holds the last display value. Do not keep a trial
                    // reading after a frame contradicts the selected layout.
                    if(published){
                        telemetry.resetTrial();
                        DriveFeed.signals().clear();
                        published=false;
                    }
                    return;
                }
                switch(ids[slot]){
                    case 0x4f1: cluster=now;break;
                    case 0x316: rpm=now;break;
                    case 0x329: engine=now;break;
                    case 0x501: variant=now;break;
                }
            }
            p+=size;
        }
        if(!ready(now))return;
        published=true;
        for(int i=0,p=11;i<count;i++){
            int slot=frame[p++]&255, size=frame[p++]&255;
            if(slot<128 && ids[slot]!=0 && ids[slot]!=0x501){
                byte[] b=payload[size];
                System.arraycopy(frame,p,b,0,size);
                int id=ids[slot];
                if(telemetry.trialCan(id,b,now)&&DriveFeed.active()){
                    // Only shared CAN message layouts. Never forward the raw product slot.
                    switch(id){
                        case 0x541: DriveFeed.record(DriveSignals.CGW1,b,now);break;
                        case 0x4f1: DriveFeed.record(DriveSignals.CLU11,b,now);break;
                        case 0x329: DriveFeed.record(DriveSignals.EMS12,b,now);break;
                        case 0x220: DriveFeed.record(DriveSignals.ESP12,b,now);break;
                        case 0x2b0: DriveFeed.record(DriveSignals.SAS11,b,now);break;
                    }
                }
            }
            p+=size;
        }
    }
}
