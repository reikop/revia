// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package io.reikop.revia.dashboard;

import java.io.*;
import java.nio.file.Files;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

public final class AnalysisLogTest {
    private static byte[] packet(int sequence){
        byte[] frame=HscanFrameDecoderTest.frame(0xa1,new byte[]{(byte)sequence});
        frame[9]=3;
        frame[14]=(byte)0xa2;frame[15]=1;frame[16]=(byte)(sequence*3);
        frame[17]=(byte)0xa3;frame[18]=1;frame[19]=7;
        HscanFrameDecoderTest.checksum(frame);
        return frame;
    }
    private static void feed(AnalysisLog log,byte[] data,long ms){
        log.decoder.accept(data,0,23,ms);
        log.decoder.accept(data,23,data.length-23,ms);
    }
    public static void main(String[] args)throws Exception{
        assert !VehicleProduct.analysis("jsn_kr");
        assert VehicleProduct.analysis("pd_kr")&&VehicleProduct.analysis(null);
        assert VehicleProduct.suggested("pd_kr").equals("i30 PD")&&VehicleProduct.suggested("unknown").isEmpty();
        assert AnalysisLog.validYear("")&&AnalysisLog.validYear("2019")&&!AnalysisLog.validYear("19");
        assert AnalysisLog.validModel("쏘나타 2.0")&&!AnalysisLog.validModel("01012345678");
        assert !AnalysisLog.validModel("x\nid fake")&&!AnalysisLog.validModel("KMH123456789ABCDE");
        File dir=Files.createTempDirectory("analysis").toFile();
        AnalysisLog a=new AnalysisLog(dir);
        try{
            byte[] bad=packet(0);bad[30]=2;
            for(int i=0;i<40;i++)feed(a,bad,i*100);
            assert !a.received;
            HscanFrameDecoderTest.checksum(bad);
            feed(a,bad,4000);
            assert !a.received;
            for(int i=0;i<40;i++)feed(a,packet(1),5000+i*100);
            for(int i=0;i<40;i++)feed(a,packet(i),10000+i*1000);
            assert a.seconds==0;
            for(int i=0;i<=200;i++)feed(a,packet(i),60000+i*100);
            assert a.seconds==20&&a.slots==3&&a.changes==2&&!a.ready();
            try{a.report("pd_kr","","","abcd2345");throw new AssertionError();}catch(IOException expected){}
            a=new AnalysisLog(dir);a.restore();
            assert a.seconds==20&&a.changes==2;
            for(int i=0;i<=2500;i++)feed(a,packet(i),i*18);
            assert a.seconds==60&&a.ready();
            byte[] z=a.report("pd_kr","i30 PD","2019","abcd2345");
            assert z.length<2*1024*1024;
            Inflater inflater=new Inflater(true);
            String text=new String(new InflaterInputStream(new ByteArrayInputStream(z),inflater).readAllBytes(),"UTF-8");
            inflater.end();
            assert text.startsWith("VNDIAG1 HSCAN1\nid abcd2345\nproduct pd_kr\nmodel i30 PD\nyear 2019\n0 0 ff0b");
            assert text.contains("59 990 ")&&!text.contains("60 0 ");
            try(RandomAccessFile file=new RandomAccessFile(new File(dir,"7.bin"),"rw")){file.setLength(21);}
            try{a.report("pd_kr","","","abcd2345");throw new AssertionError();}catch(IOException expected){}
            try{new AnalysisLog(dir).restore();throw new AssertionError();}catch(IOException expected){}
            a.clear();a=new AnalysisLog(dir);a.restore();
            assert a.seconds==0&&dir.list().length==0;
        }finally{a.clear();dir.delete();}
        System.out.println("Analysis: validated samples, pause, restore, receipt payload, corruption and deletion passed");
    }
}
