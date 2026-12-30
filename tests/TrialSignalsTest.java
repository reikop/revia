// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.vehicle.Telemetry;
import io.reikop.revia.dashboard.VehicleProduct.Layout;

public final class TrialSignalsTest {
    static byte[] batch(Layout layout){
        boolean newer=layout==Layout.JFPE;
        byte[] frame=HscanFrameDecoderTest.frame(0,new byte[1]);
        int[] slots=newer?new int[]{0x10,0x20,0x73,0x1d,0x23,0x53,0x30,0x66,0x6e}:
            new int[]{2,8,9,7,11,25,19,32};
        byte[][] values={{64,80,0,0},{0,0,96,9,0,0,0,0},{0,(byte)172,0,0,1,0,(byte)128,0},
            new byte[layout==Layout.JS?4:3],{0,0,96,0,0,0,0,0},{(byte)156,-1,5,0,0},
            {-1,(byte)227,127,40,0,0,0,0},{0,1,33,34,35,36},{32,0,64,0,96,0,-1,63}};
        frame[9]=(byte)slots.length;
        int p=11;
        for(int i=0;i<slots.length;i++){
            frame[p++]=(byte)slots[i];frame[p++]=(byte)values[i].length;
            for(byte b:values[i])frame[p++]=b;
        }
        HscanFrameDecoderTest.checksum(frame);
        return frame;
    }
    private static void test(String product,Layout layout){
        assert VehicleProduct.layout(product)==layout && VehicleProduct.trial(product);
        assert VehicleProduct.analysis(product)&&VehicleProduct.listed(product);
        assert VehicleProduct.dashboardDefault(product);
        assert AnalysisLog.validModel(VehicleProduct.suggested(product))&&!VehicleProduct.suggested(product).isEmpty();
        assert VehicleProduct.tyreQuery(product)==(layout==Layout.PD);
        Telemetry t=new Telemetry();
        TrialSignals input=new TrialSignals(layout,t);
        HscanFrameDecoder parser=HscanFrameDecoder.analysis(input);
        byte[] b=batch(layout);
        b[263]^=1;parser.accept(b,0,264,0);
        assert !t.sample(7,0).seen;
        b[263]^=1;
        for(Layout other:new Layout[]{Layout.PD,Layout.JS,Layout.JFPE}){
            if(other==layout)continue;
            parser.accept(batch(other),0,264,1);
            assert !input.ready(1)&&!t.sample(0,1).seen;
        }
        parser.accept(b,0,160,2);parser.accept(b,160,104,3);
        assert input.ready(3);
        assert t.sample(0,3).value==600&&t.sample(0,3).valid;
        assert t.sample(2,3).value==81&&t.sample(2,3).valid;
        assert t.sample(7,3).value==40.125f&&t.sample(7,3).valid;
        assert t.sample(9,3).value==50&&t.sample(9,3).valid;
        assert t.sample(10,3).value==1&&t.sample(10,3).valid;
        assert t.sample(13,3).value==-10&&t.sample(27,3).value==20;
        assert t.sample(18,3).value==33&&t.sample(21,3).value==36;
        assert t.sample(29,3).value==24&&t.sample(29,3).valid;
        assert t.sample(3,3).valid==(layout==Layout.JFPE)&&!t.sample(6,3).valid;
        assert !t.sample(1,3).seen&&!t.sample(15,3).seen&&!t.sample(16,3).seen;
        byte[] pressure=HscanFrameDecoderTest.frame(layout==Layout.JFPE?0x66:0x20,new byte[]{0,1,-1,0,32,30});
        parser.accept(pressure,0,264,4);
        assert !t.sample(18,4).valid&&!t.sample(19,4).valid&&t.sample(20,4).valid;
        parser.accept(b,0,264,5);
        assert !input.ready(2005);
        parser.accept(pressure,0,264,2005);
        assert t.sample(18,2005).ageMs==2000;
        input.reset();
        parser.accept(pressure,0,264,2006);
        assert !input.ready(2006)&&t.sample(18,2006).ageMs==2001;
        parser.accept(b,0,264,2007);
        parser.accept(HscanFrameDecoderTest.frame(layout==Layout.JFPE?0x1d:7,new byte[5]),0,264,2008);
        assert !input.ready(2008)&&!t.sample(7,2008).seen&&!t.sample(18,2008).seen;
        parser.accept(b,0,264,2009);
        assert input.ready(2009)&&t.sample(7,2009).valid;
    }

    public static void main(String[] args){
        test("pd_kr",Layout.PD);test("js_kr",Layout.JS);
        for(String name:new String[]{"adpe_kr","tlfl_kr","qx_kr"})test(name,Layout.JFPE);
        for(String name:new String[]{null,"","pd","PD_KR","jsn_kr2","js_kr2","other_kr"}){
            assert !VehicleProduct.trial(name)&&!VehicleProduct.listed(name)&&!VehicleProduct.tyreQuery(name);
        }
        assert !VehicleProduct.trial("jsn_kr")&&VehicleProduct.tyreQuery("jsn_kr");
        Telemetry t=new Telemetry();
        t.enableTyreTemperature(true);
        long session=t.tyreSession();
        t.trialCan(0x593,new byte[]{0,1,33,33,33,33},0);
        TyrePoll poll=new TyrePoll(t,session,0,true);
        assert poll.due(5000);
        byte[] reply=TyrePollTest.reply();
        poll.receive(0x30,reply,5001);
        TyrePollTest.readings(t,5001,31,32,34,33);
        reply[20]=0;
        assert t.pdTyreReply(session,reply,5002);
        TyrePollTest.readings(t,5002,31,32,999,33);
        byte[] captured=java.util.HexFormat.of().parseHex("62c00bffff0000ae460100ad460100ad420100ad420100");
        assert t.pdTyreReply(session,captured,5003);
        TyrePollTest.readings(t,5003,20,20,16,16);
        reply[9]=0;
        assert !t.pdTyreReply(session,reply,5003);
        t.enableTyreTemperature(false);
        assert !t.pdTyreReply(session,TyrePollTest.reply(),5004);
        System.out.println("PASS: five trial products, C7 layouts, mismatch, gaps, PD temperature");
    }
}
