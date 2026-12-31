// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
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
    private static void bursts(File dir,int offset)throws IOException{
        AnalysisLog log=new AnalysisLog(dir);
        for(int n=0;n<12;n++){
            long now=n*85L;
            log.speed(0,now);
            for(int group=0;group<5;group++){
                byte[] b=packet(n);
                for(int i=11;i<=17;i+=3)b[i]=(byte)(i+group*10);
                HscanFrameDecoderTest.checksum(b);
                feed(log,b,now+group*offset);
            }
        }
        feed(log,packet(13),1020);
        assert log.seconds==1&&log.frames==12;
        assert log.slots==15&&log.changes==10:log.slots+" "+log.changes;
        AnalysisLog restored=new AnalysisLog(dir);
        restored.restore();
        assert restored.frames==12&&restored.slots==15;
        restored.clear();
    }
    private static void collect(AnalysisLog a,int speed,int delta,int duration){
        a.disconnect();
        for(int i=0;i<=duration*100;i++){
            long now=i*10L;
            a.speed(speed+(i%100)*delta/90,now);
            feed(a,packet(i),now);
        }
    }
    public static void main(String[] args)throws Exception{
        assert VehicleProduct.dashboardDefault("jsn_kr");
        assert VehicleProduct.dashboardDefault("unknown")&&VehicleProduct.dashboardDefault(null);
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
            assert a.seconds==0; // No independent speed reference.
            a.speed(511,80000);assert a.reference(80000)<0;
            a.speed(0,80000);assert a.reference(86000)<0;
            collect(a,0,0,120);
            assert a.remaining(AnalysisLog.STOP)==0;
            assert a.seconds==20&&a.slots==3&&a.changes==2&&!a.ready();
            try{a.report("pd_kr","","","abcd2345");throw new AssertionError();}catch(IOException expected){}
            a=new AnalysisLog(dir);a.restore();
            assert a.seconds==20&&a.changes==2;
            collect(a,3,0,24);
            collect(a,30,0,60);
            assert a.seconds==80&&!a.ready();
            collect(a,15,5,10);
            collect(a,30,-4,9);
            assert a.remaining(AnalysisLog.FALL)==1&&a.seconds==99&&!a.ready();
            a=new AnalysisLog(dir);a.restore();
            assert a.remaining(AnalysisLog.FALL)==1;
            collect(a,10,-5,2);
            assert a.seconds==100&&a.ready();
            assert a.frames==2500;
            a=new AnalysisLog(dir);a.restore();
            assert a.ready()&&a.frames==2500;
            byte[] z=a.report("pd_kr","i30 PD","2019","abcd2345");
            assert z.length<2*1024*1024;
            Inflater inflater=new Inflater(true);
            String text=new String(new InflaterInputStream(new ByteArrayInputStream(z),inflater).readAllBytes(),"UTF-8");
            inflater.end();
            assert text.startsWith("VNDIAG1 HSCAN2\nid abcd2345\nproduct pd_kr\nmodel i30 PD\nyear 2019\n");
            assert text.contains("coverage 100 2500 3 2\n0 0 0 0 0 ff0b");
            assert text.contains("\n99 4 960 5 ")&&!text.contains("\n100 ");
            try(RandomAccessFile file=new RandomAccessFile(new File(dir,"7.bin"),"rw")){
                file.seek(4);file.writeByte(3);
            }
            try{new AnalysisLog(dir).restore();throw new AssertionError();}catch(IOException expected){}
            try(RandomAccessFile file=new RandomAccessFile(new File(dir,"7.bin"),"rw")){file.setLength(21);}
            try{a.report("pd_kr","","","abcd2345");throw new AssertionError();}catch(IOException expected){}
            try{new AnalysisLog(dir).restore();throw new AssertionError();}catch(IOException expected){}
            a.clear();a=new AnalysisLog(dir);a.restore();
            assert a.seconds==0&&dir.list().length==0;
            bursts(dir,0);
            bursts(dir,1);
        }finally{a.clear();dir.delete();}
        System.out.println("Analysis: validated samples, pause, restore, receipt payload, corruption and deletion passed");
    }
}
