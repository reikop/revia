// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

/** Round trip an actual AnalysisLog through plain text and server-style gzip storage. */
public final class VehicleReplayTest {
    static String run(String product,Path path)throws Exception{
        PrintStream console=System.out;
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try{
            System.setOut(new PrintStream(bytes,true,StandardCharsets.UTF_8));
            VehicleReplay.main(new String[]{product,path.toString()});
        }finally{System.setOut(console);}
        return bytes.toString(StandardCharsets.UTF_8);
    }
    static void reject(String product,Path path)throws Exception{
        try{run(product,path);throw new AssertionError("Unexpected acceptance");}
        catch(IOException expected){}
    }
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("revia-replay"),text=dir.resolve("test.txt"),gz=dir.resolve("test.txt.gz");
        AnalysisLog log=new AnalysisLog(dir.toFile());
        try{
            byte[] frame=TrialSignalsTest.batch(VehicleProduct.Layout.PD);
            int[] counts={20,20,40,10,10},initial={0,4,30,20,40},step={0,0,0,1,-1};
            for(int g=0;g<5;g++){
                log.disconnect();
                for(int n=0;n<=counts[g]*4;n++){
                    int ms=n*250,ref=initial[g]+step[g]*(n%4);
                    log.speed(ref,ms);
                    // Two changing slots, with an intentional 40 vs 0 mismatch at rest.
                    frame[16]=(byte)n;
                    frame[19]=(byte)n;
                    frame[25]=39;
                    HscanFrameDecoderTest.checksum(frame);
                    log.decoder.accept(frame,0,frame.length,ms);
                }
            }
            assert log.ready()&&log.frames==400;
            byte[] compressed=log.report("pd_kr","private","2019","abcd2345");
            Inflater inflater=new Inflater(true);
            byte[] input;
            try(InputStream stream=new InflaterInputStream(new ByteArrayInputStream(compressed),inflater)){
                input=stream.readAllBytes();
            }finally{inflater.end();}
            Files.write(text,input);
            try(OutputStream out=new GZIPOutputStream(Files.newOutputStream(gz))){out.write(input);}
            String result=run("pd_kr",text);
            assert result.equals(run("pd_kr",gz));
            assert result.contains("valid=400 matched=400 speedPairs=400 stopDisagreements=80"):result;
            // Each group starts at sequence zero. The longest contains 160 distinct packets.
            assert result.contains("batchShapes=1 dominantFrames=400 duplicateFrames=240 freshSpeedRefs=400"):result;
            assert result.contains("n=400 min=1.125 mean=1.125 max=1.125"):result;
            assert !result.contains("abcd2345")&&!result.contains("private")&&!result.contains("ff0b8e");
            reject("js_kr",gz);
            Files.write(text,java.util.Arrays.copyOf(input,input.length-550));
            reject("pd_kr",text);
        }finally{
            log.clear();Files.deleteIfExists(text);Files.deleteIfExists(gz);Files.delete(dir);
        }
        System.out.println("PASS: local HSCAN2 replay, reference speed comparison, privacy and invalid reports");
    }
}
