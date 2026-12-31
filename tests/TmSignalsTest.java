// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.dashboard.Gen5Profiles.TM;
import io.reikop.revia.dashboard.VehicleProduct.Layout;
import io.reikop.revia.vehicle.Telemetry;
import java.util.Arrays;

/** Construct synthetic batches from the app's generated shape, without a vehicle dump. */
public final class TmSignalsTest {
    static byte[] batch(int[] order){
        byte[] frame=HscanFrameDecoderTest.frame(0,new byte[1]);
        frame[9]=(byte)order.length;
        int p=11;
        for(int n:order){
            int size=TM.LENGTHS.charAt(n)-'0';
            frame[p++]=(byte)n;
            frame[p++]=(byte)size;
            if(n==TM.BATTERY){frame[p+2]=65;frame[p+3]=64;frame[p+4]=31;}
            if(n==TM.CLUSTER)frame[p+1]=81;
            if(n==TM.RPM){frame[p+2]=112;frame[p+3]=23;frame[p+6]=39;}
            if(n==TM.OIL)frame[p+4]=(byte)160;
            if(n==TM.COOLANT_PEDAL){frame[p+1]=(byte)164;frame[p+6]=64;}
            p+=size;
        }
        assert p<=263;
        HscanFrameDecoderTest.checksum(frame);
        return frame;
    }
    static int pos(byte[] frame,int key){
        for(int i=0,p=11;i<(frame[9]&255);i++){
            if((frame[p]&255)==key)return p+2;
            p+=2+(frame[p+1]&255);
        }
        throw new AssertionError(key);
    }
    private static void expect(Telemetry t,int id,float value,long now){
        Telemetry.Sample s=t.sample(id,now);
        assert s.valid&&Math.abs(s.value-value)<.01f:id+" "+s.value;
    }
    private static int live(Telemetry t,long now){
        return Telemetry.liveIds(t.snapshot(now),new int[Telemetry.LABELS.length]);
    }
    public static void main(String[] args){
        assert VehicleProduct.layout("tm_kr")==Layout.TM && VehicleProduct.trial("tm_kr");
        assert !VehicleProduct.listed("tm_kr")&&!VehicleProduct.tyreQuery("tm_kr");
        assert VehicleProduct.layout("tm_kr2")==Layout.NONE;
        Telemetry t=new Telemetry();
        AdaptiveSignals tm=new AdaptiveSignals(Layout.TM,t);
        byte[] base=batch(TM.BASE), drive=batch(TM.DRIVE), engine=batch(TM.ENGINE);
        tm.valid(drive,0);tm.valid(engine,1);
        assert live(t,1)==0;
        tm.valid(base,10);tm.valid(base,10);
        assert live(t,10)==0;
        tm.valid(base,100);
        expect(t,Telemetry.BAT_VOLTAGE,14,100);expect(t,Telemetry.BAT_SOC,65,100);
        assert live(t,100)==2;
        tm.valid(drive,101);tm.valid(engine,102);
        expect(t,7,40.5f,102);expect(t,0,1500,102);expect(t,1,80,102);
        expect(t,2,75,102);expect(t,9,25,102);
        assert live(t,102)==7;
        assert !t.sample(Telemetry.STEERING,102).seen&&!t.sample(10,102).seen;
        assert live(t,600)==0;
        tm.valid(drive,601);
        assert live(t,601)==0;
        tm.valid(base,700);tm.valid(drive,750);
        expect(t,7,40.5f,750);
        for(int i=800;i<=2800;i+=100)tm.valid(base,i);
        assert !t.sample(7,2800).valid&&!t.sample(1,2800).valid&&live(t,2800)==2;
        byte[] invalid=base.clone();
        invalid[pos(invalid,TM.BATTERY)+6]=(byte)128;
        tm.valid(invalid,2810);
        assert live(t,2810)==0;
        invalid=drive.clone();
        invalid[pos(invalid,TM.OIL)+4]=0;
        invalid[pos(invalid,TM.RPM)+6]=110;
        tm.valid(invalid,2820);
        assert !t.sample(1,2820).valid&&!t.sample(7,2820).valid;
        expect(t,0,1500,2820);
        int when=2820;
        for(int key:new int[]{TM.RPM,TM.OIL,TM.CLUSTER}){
            byte[] bad=drive.clone();
            bad[pos(bad,key)-2]=(byte)TM.BATTERY;
            tm.valid(bad,++when);
            assert live(t,when)==0;
            tm.valid(base,++when);tm.valid(drive,++when);
            assert live(t,when)==3;
        }
        assert live(t,2850)>0;
        tm.valid(HscanFrameDecoderTest.frame(TM.BATTERY,new byte[3]),2860);
        assert live(t,2860)==0;
        tm.valid(base,3000);tm.valid(drive,2999);
        assert live(t,3001)==0;
        tm.valid(base,3100);tm.valid(drive,3150);tm.reset();
        tm.valid(engine,3200);
        assert live(t,3200)==0;
        for(byte[] frame:new byte[][]{base,drive,engine}){
            byte[] blank=frame.clone();
            for(int i=0,p=11;i<(blank[9]&255);i++){
                int size=blank[p+1]&255;
                Arrays.fill(blank,p+2,p+2+size,(byte)0);p+=2+size;
            }
            tm.valid(blank,3300);
        }
        assert live(t,3300)==0;
        tm.reset();
        // Real parser: fragmented input, failed checksum, new lock and a sensor dropout.
        HscanFrameDecoder stream=HscanFrameDecoder.analysis(tm);
        stream.accept(base,0,140,4000);
        stream.accept(base,140,124,4001);
        stream.accept(drive,0,264,4010);
        expect(t,0,1500,4010);
        byte[] corrupt=drive.clone();
        corrupt[263]^=1;
        stream.accept(corrupt,0,264,4020);
        assert live(t,4020)==0;
        stream.accept(drive,0,264,4030);
        assert live(t,4030)==0;
        stream.accept(base,0,264,4040);
        stream.accept(drive,0,264,4050);
        stream.accept(engine,0,264,4060);
        expect(t,1,80,4060);
        expect(t,2,75,4060);
        byte[] missing=engine.clone();
        missing[pos(missing,TM.COOLANT_PEDAL)+1]=-1;
        missing[pos(missing,TM.COOLANT_PEDAL)+6]=-1;
        HscanFrameDecoderTest.checksum(missing);
        stream.accept(missing,0,264,4070);
        assert !t.sample(2,4070).valid&&!t.sample(9,4070).valid;
        // Neither valid speed nor oil is allowed to survive an explicit invalid marker.
        missing=drive.clone();
        missing[pos(missing,TM.OIL)+4]=-1;
        missing[pos(missing,TM.CLUSTER)+1]=-1;
        missing[pos(missing,TM.CLUSTER)+2]=1;
        HscanFrameDecoderTest.checksum(missing);
        stream.accept(missing,0,264,4080);
        assert !t.sample(7,4080).valid&&!t.sample(1,4080).valid;
        stream.reset();
        assert live(t,4080)==0;

        // A complete independent match keeps the existing automatic source.
        byte[] full=CommonSignalsTest.jf(3,5);
        for(int n=0;n<4;n++)tm.valid(full,5000+100*n);
        expect(t,0,1000,5300);
        expect(t,Telemetry.BAT_VOLTAGE,14.1f,5300);
        tm.valid(base,5310);tm.valid(base,5390);
        expect(t,Telemetry.BAT_SOC,65,5390);
        expect(t,Telemetry.BAT_VOLTAGE,14.1f,5390);
        tm.reset();
        AdaptiveSignals other=new AdaptiveSignals(Layout.NONE,t);
        for(int i=0;i<8;i++){
            other.valid(base,100*i);other.valid(drive,100*i);other.valid(engine,100*i);
        }
        assert live(t,800)==0;
        System.out.println("PASS: Santa Fe product isolation, batches, live gauges, gaps, conflicts and expiry");
    }
}
