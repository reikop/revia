// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.vehicle.Telemetry;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.GZIPInputStream;

/** Offline comparison only. Prints aggregates, no raw frames, labels, paths or receipt IDs. */
public final class VehicleReplay {
    private final Telemetry data=new Telemetry();
    private final AdaptiveSignals trial;
    private final String product;
    private final HscanFrameDecoder parser;
    private final int[] channels={7,0,1,2,9,10,11,12,13,18,19,20,21,Telemetry.BAT_SOC,26,27,29};
    private final Map<Integer,DoubleSummaryStatistics> stats=new LinkedHashMap<>();
    private final Map<String,Integer> shapes=new HashMap<>();
    private final Set<ByteBuffer> unique=new HashSet<>();
    private int dominant,freshReferences;
    private int total,valid,matched,paired,disagree;
    private long last=-1;
    private final DoubleSummaryStatistics speedDifference=new DoubleSummaryStatistics();
    private int engineSpeedKmh=-1;

    // PD EMS11 VS is an independent reference within the same validated batch.
    // Compare it with the cluster reading but never recalibrate the dashboard.
    private void frame(byte[] bytes,long now){
        valid++;
        // Count ordered shapes separately from duplicate payloads. Never print identifiers or bytes.
        StringBuilder shape=new StringBuilder();
        for(int i=0,p=11;i<(bytes[9]&255);i++){
            int size=bytes[p+1]&255;
            shape.append((char)(((bytes[p]&255)<<4)|size));
            p+=2+size;
        }
        dominant=Math.max(dominant,shapes.merge(shape.toString(),1,Integer::sum));
        trial.valid(bytes,now);
        if(!"pd_kr".equals(product)||now>=trial.readyUntil())return;
        for(int i=0,p=11;i<(bytes[9]&255);i++){
            int fn=bytes[p++]&255,size=bytes[p++]&255;
            if(fn==8&&size==8)engineSpeedKmh=bytes[p+6]&255;
            p+=size;
        }
    }

    VehicleReplay(String product){
        if(!VehicleProduct.trial(product)&&!"auto".equals(product))throw new IllegalArgumentException("Unknown trial product");
        this.product=product;
        trial=new AdaptiveSignals(VehicleProduct.layout(product),data);
        parser=HscanFrameDecoder.analysis(this::frame);
        for(int id:channels)stats.put(id,new DoubleSummaryStatistics());
    }
    private void accept(String hex,long now,int reference)throws IOException{
        if(hex.length()!=528||now<=last)throw new IOException("Invalid row size or time");
        last=now;
        byte[] bytes;
        try{bytes=HexFormat.of().parseHex(hex);}
        catch(IllegalArgumentException invalid){throw new IOException("Invalid frame encoding");}
        total++;
        engineSpeedKmh=-1;
        parser.reset();
        int before=valid;
        parser.accept(bytes,0,264,now);
        if(valid==before){trial.reset();return;}
        unique.add(ByteBuffer.wrap(bytes));
        if(reference>=0)freshReferences++;
        if(now>=trial.readyUntil())return;
        matched++;
        for(int id:channels){
            Telemetry.Sample sample=data.sample(id,now);
            if(sample.valid&&sample.ageMs==0){
                stats.get(id).accept(sample.value);
                if(id==7&&engineSpeedKmh>=0&&engineSpeedKmh<255&&data.sample(0,now).valid
                        &&data.sample(0,now).ageMs==0) speedDifference.accept(sample.value-engineSpeedKmh);
                if(id==7&&reference>=0){
                    paired++;
                    if((reference==0&&sample.value>=2)||(reference>=2&&sample.value==0))disagree++;
                }
            }
        }
    }
    private void report(BufferedReader in)throws IOException{
        String line=in.readLine();
        if(line==null||!line.startsWith("id "))throw new IOException("Missing report header");
        String product=in.readLine();
        if(product==null||!product.matches("product [a-z0-9_]+"))throw new IOException("Invalid product");
        if(!"auto".equals(this.product)&&!this.product.equals(product.substring(8)))throw new IOException("Model mismatch");
        for(String field:new String[]{"model ","year "})
            if((line=in.readLine())==null||!line.startsWith(field))throw new IOException("Missing metadata");
        if(!"groups stop low cruise rise fall".equals(in.readLine())||
            !"columns interval group ms oem_speed_raw speed_age_ms c7_hex".equals(in.readLine()))
            throw new IOException("Unsupported columns");
        line=in.readLine();
        if(line==null||!line.matches("coverage 100 [0-9]{3,4} [0-9]{1,3} [0-9]{1,3}"))
            throw new IOException("Missing coverage");
        int expected=Integer.parseInt(line.split(" ")[2]);
        int previous=-1;
        while((line=in.readLine())!=null){
            String[] row=line.split(" ");
            if(row.length!=6||!row[1].matches("[0-4]"))throw new IOException("Bad row");
            int k,ms,speed,age;
            try{
                k=Integer.parseInt(row[0]);ms=Integer.parseInt(row[2]);
                speed=Integer.parseInt(row[3]);age=Integer.parseInt(row[4]);
            }catch(NumberFormatException invalid){throw new IOException("Invalid reference");}
            if(k<0||k>=100||ms<0||ms>=1000||age<0||age>5000||speed<0||speed>=511)throw new IOException("Invalid reference");
            if(previous!=k){
                if(k!=previous+1||ms!=0)throw new IOException("Invalid interval");
                trial.reset();previous=k;
            }
            accept(row[5],3000L*k+ms,age<=500?speed:-1);
        }
        if(previous!=99||total!=expected||total<400||total>3200)throw new IOException("Incomplete report");
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("product report.txt[.gz] | pd_kr|auto drive.log");
        VehicleReplay replay=new VehicleReplay(args[0]);
        try(InputStream file=new FileInputStream(args[1]);InputStream source=args[1].endsWith(".gz")?new GZIPInputStream(file):file){
            byte[] raw=source.readNBytes(16*1024*1024);
            if(raw.length==16*1024*1024)throw new IOException("Report too large");
            BufferedReader in=new BufferedReader(new StringReader(new String(raw,StandardCharsets.UTF_8)));
            String line=in.readLine();
            if("VNDIAG1 HSCAN2".equals(line))replay.report(in);
            else if("pd_kr".equals(args[0])||"auto".equals(args[0])){
                // A public RAW dump has no per-frame timestamp. Synthetic spacing, no rate claims.
                for(;line!=null;line=in.readLine())if(line.startsWith("RAW "))
                    replay.accept(line.substring(4).replace(" ",""),80L*replay.total,-1);
            }else throw new IOException("Expected an HSCAN2 report");
        }
        System.out.printf("frames=%d valid=%d matched=%d speedPairs=%d stopDisagreements=%d%n",
            replay.total,replay.valid,replay.matched,replay.paired,replay.disagree);
        System.out.printf("batchShapes=%d dominantFrames=%d duplicateFrames=%d freshSpeedRefs=%d%n",
            replay.shapes.size(),replay.dominant,replay.valid-replay.unique.size(),replay.freshReferences);
        DoubleSummaryStatistics diff=replay.speedDifference;
        if(diff.getCount()>0)System.out.printf(Locale.ROOT,
            "PD CLU11 - EMS11 VS (km/h) n=%d min=%.3f mean=%.3f max=%.3f%n",
            diff.getCount(),diff.getMin(),diff.getAverage(),diff.getMax());
        replay.stats.forEach((id,s)->{
            if(s.getCount()>0)System.out.printf(Locale.ROOT,"%s n=%d min=%.3f max=%.3f%n",
                id==9?"가속 페달":Telemetry.LABELS[id],s.getCount(),s.getMin(),s.getMax());
        });
        if(replay.total==0||replay.valid!=replay.total||replay.matched==0||(!"auto".equals(args[0])&&replay.stats.get(7).getCount()==0)||
            replay.stats.get(0).getCount()==0)throw new IOException("Insufficient valid trial signals");
    }
}
