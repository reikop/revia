// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.dashboard.VehicleProduct.Layout;
import io.reikop.revia.vehicle.DriveFeed;
import io.reikop.revia.vehicle.Telemetry;

/** One passive subscription. A detected shape never changes the product or authorizes a query. */
final class AdaptiveSignals implements HscanFrameDecoder.ContinuousFrames {
    private final Telemetry data;
    private final CommonSignals detector;
    private final TmSignals tm;
    private TrialSignals trial;
    private CommonSignals.Kind selected;
    private long until=-1;
    AdaptiveSignals(Layout layout,Telemetry data){
        if(layout==Layout.JSN)throw new IllegalArgumentException("dedicated JSN decoder");
        this.data=data;
        tm=layout==Layout.TM?new TmSignals():null;
        detector=layout==Layout.NONE||tm!=null?new CommonSignals():null;
        if(detector==null)trial=new TrialSignals(layout,data);
    }
    long readyUntil(){return until;}
    public void gap(){if(tm!=null)reset();}
    void reset(){
        if(tm!=null)tm.reset();
        if(detector!=null)detector.reset();
        discard();
    }
    private void discard(){
        if(until>=0){
            data.resetTrial();
            DriveFeed.signals().clear();
        }
        if(detector==null)trial.reset();else trial=null;
        selected=null;until=-1;
    }
    public void valid(byte[] frame,long now){
        if(until>=0&&now>=until)discard();
        long expires=Long.MAX_VALUE;
        if(detector!=null){
            if(tm!=null&&!tm.observe(frame,now)){reset();return;}
            CommonSignals.Reading r=detector.validated(frame,now);
            if(r==null){
                if(tm==null||now>=tm.readyUntil()){discard();return;}
                if(selected!=null)discard();
                synchronized(data){
                    until=tm.readyUntil();
                    tm.publish(data,now,false);
                    data.trialWindow(until);
                }
                return;
            }
            if(r.kind!=selected){
                discard();
                selected=r.kind;
                switch(selected){
                    case PD:trial=new TrialSignals(Layout.PD,data);break;
                    case JS:trial=new TrialSignals(Layout.JS,data);break;
                    case JFPE:trial=new TrialSignals(Layout.JFPE,data);break;
                    case ENGINE:break;
                }
            }
            if(selected==CommonSignals.Kind.ENGINE){
                until=r.until;
                data.estimatedEngine(r.rpm,r.coolant,r.volts,now,until);
                return;
            }
            expires=r.until;
        }
        synchronized(data){
            trial.valid(frame,now);
            until=Math.min(expires,trial.readyUntil());
            if(tm!=null&&selected==CommonSignals.Kind.JFPE&&now<until)tm.publish(data,now,true);
            data.trialWindow(until);
        }
    }
}
