// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.vehicle.Telemetry;
import io.reikop.revia.dashboard.VehicleProduct.Layout;

public final class AdaptiveSignalsTest {
    private static final int[] ids=new int[Telemetry.LABELS.length];
    private static int count(Telemetry model,long now){return Telemetry.liveIds(model.snapshot(now),ids);}
    private static void automatic(byte[] frame,boolean wide){
        Telemetry model=new Telemetry();
        AdaptiveSignals feed=new AdaptiveSignals(Layout.NONE,model);
        HscanFrameDecoder stream=HscanFrameDecoder.analysis(feed);
        byte[] bad=frame.clone();bad[263]^=1;
        stream.accept(bad,0,264,1);
        stream.accept(frame,0,264,2);
        stream.accept(frame,0,264,2);
        stream.accept(frame,0,264,3);
        assert count(model,3)==0;
        stream.accept(frame,0,99,4);stream.accept(frame,99,165,4);
        assert model.sample(0,4).valid&&model.sample(0,4).value==1000;
        assert model.sample(2,4).valid&&model.sample(Telemetry.BAT_VOLTAGE,4).valid;
        assert model.sample(7,4).valid==wide;
        if(wide)assert count(model,4)>3&&ids[0]==7; // parked zero is a reading
        else assert count(model,4)==3&&ids[0]==0;
        assert !model.sample(1,4).seen&&!model.sample(15,4).seen;
        assert count(model,2004)==0;
        stream.accept(frame,0,264,2004);
        assert count(model,2004)==0;
        stream.accept(frame,0,264,2104);
        stream.accept(frame,0,264,2204);
        assert count(model,2204)>0;
        feed.reset();
        assert count(model,2205)==0;
        stream.accept(frame,0,264,2210);
        stream.accept(frame,0,264,2220);
        assert count(model,2220)==0;
    }
    public static void main(String[] args){
        byte[] pd=CommonSignalsTest.data(8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x13,8, 0x19,5, 0x20,6, 0x21,6);
        automatic(pd,true);
        automatic(CommonSignalsTest.data(8,9,10,11, 1,8, 2,4, 4,8, 7,4, 0x13,8, 0x19,5, 0x20,6, 0x22,6),true);
        automatic(CommonSignalsTest.jf(3,5),true);
        automatic(CommonSignalsTest.jf(3,6),false);
        automatic(CommonSignalsTest.data(8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x11,8, 0x17,5, 0x1e,6, 0x1f,6),false);
        Telemetry model=new Telemetry();
        AdaptiveSignals feed=new AdaptiveSignals(Layout.NONE,model);
        for(int i=0;i<3;i++)feed.valid(pd,i);
        assert count(model,2)>0;
        feed.valid(HscanFrameDecoderTest.frame(7,new byte[4]),3);
        assert count(model,3)==0;
        for(int i=0;i<6;i++)feed.valid(TrialSignalsTest.batch(Layout.PD),i+4);
        assert count(model,10)==0; // four slots alone cannot authorize an unknown product
        feed=new AdaptiveSignals(Layout.PD,model);
        feed.valid(TrialSignalsTest.batch(Layout.PD),11);
        assert count(model,11)>0&&count(model,2011)==0;
        assert !VehicleProduct.tyreQuery("other_kr");
        System.out.println("PASS: passive gauges, independent matches, conflict, silence, layout changes and parked zero");
    }
}
