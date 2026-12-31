// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.navipatch.DiagReport;
import java.io.*;
import java.util.Arrays;

/** Only complete one-second samples of the validated passive C7 stream. No JSN signal assignments. */
final class AnalysisLog implements HscanFrameDecoder.Frames {
    // Raw OEM speed has no assumed km/h or mph conversion. Each interval belongs to one group only.
    static final int STOP=0,LOW=1,CRUISE=2,RISE=3,FALL=4;
    private static final int[] REQUIRED={20,20,40,10,10};
    static final int TARGET=100;
    private final int[] collected=new int[REQUIRED.length];
    private final int[] speed=new int[MAX],age=new int[MAX];
    private int raw=-1;
    private long speedAt=-1;
    private int phase;
    volatile int frames;
    synchronized void speed(int value,long at){
        raw=value>=0&&value<511?value:-1;speedAt=at;
    }
    synchronized int reference(long now){
        return speedAt>=0&&now>=speedAt&&now-speedAt<=5000?raw:-1;
    }
    void disconnect(){
        decoder.reset();count=0;start=-1;received=false;
        Arrays.fill(sampledAt,0);
        speed(-1,-1);
    }
    synchronized int remaining(int group){return REQUIRED[group]-collected[group];}
    private int classify(){
        int min=speed[0],max=min;
        for(int i=0;i<count;i++){
            if(speed[i]<0||speed[i]>=511||age[i]<0||age[i]>5000)return -1;
            min=Math.min(min,speed[i]);max=Math.max(max,speed[i]);
        }
        int change=speed[count-1]-speed[0];
        if(change>=2)return RISE;
        if(change<=-2)return FALL;
        if(max==0)return STOP;
        if(min>0&&max<15)return LOW;
        return min>=15?CRUISE:-1;
    }
    // At most 100 * 32 * (528 hex digits + speed and relative timestamps) fits the direct report even uncompressed.
    private static final int MAX=32, SIZE=264;
    static boolean validModel(String name){
        return name.matches("[가-힣a-zA-Z0-9 ._()+/-]{0,32}") &&
            !name.matches(".*[0-9]{7,}.*") && !name.matches(".*[a-zA-Z0-9]{17,}.*");
    }
    static boolean validYear(String year){return year.isEmpty()||year.matches("(19|20)[0-9]{2}");}
    private final File dir;
    private final byte[][] samples=new byte[MAX][SIZE];
    private final int[] ms=new int[MAX];
    // One socket read can contain several different batches with the same timestamp.
    // Keep one intact frame per time bucket, favouring the least recently sampled slots.
    private final long[] sampledAt=new long[256];
    private long bucketStart;
    private final Stats total=new Stats();
    private int count;
    private long start=-1,last;
    volatile int seconds,slots,changes;
    volatile boolean received,failed;
    final HscanFrameDecoder decoder=HscanFrameDecoder.analysis(this);
    AnalysisLog(File dir){this.dir=dir;}
    private File part(int n){return new File(dir,n+".bin");}
    boolean ready(){return seconds==TARGET;}
    private static final class Stats {
        private final byte[][] first=new byte[256][];
        private final boolean[] different=new boolean[256];
        int slots,changes;
        void add(byte[] frame){
            int offset=11;
            for(int i=0;i<(frame[9]&255);i++){
                int key=frame[offset++]&255,n=frame[offset++]&255;
                if(first[key]==null){
                    first[key]=Arrays.copyOfRange(frame,offset,offset+n);
                    slots++;
                }else if(!different[key]&&first[key].length==n){
                    for(int j=0;j<n;j++)if(first[key][j]!=frame[offset+j]){
                        different[key]=true;changes++;break;
                    }
                }
                offset+=n;
            }
        }
    }
    private synchronized void addSecond(){
        collected[phase]++;frames+=count;
        for(int i=0;i<count;i++)total.add(samples[i]);
        slots=total.slots;changes=total.changes;
        seconds++;
    }
    public void valid(byte[] frame,long now){
        if(ready()||failed)return;
        received=true;
        // The gap limit applies to the samples that will actually be saved, not a discarded neighbour.
        if(start<0||now<last||now-last>400||(count>0&&now-start-ms[count-1]>400)){start=now;count=0;}
        last=now;
        if(now-start>=1000){
            if(count>0)markSampled(samples[count-1],start+ms[count-1]);
            // Require four spread-out reads. Empty time, a single burst and a frozen feed do not count.
            if(count>=4 && ms[count-1]>=700 && (phase=classify())>=0 && remaining(phase)>0 && varied()){
                try{save();}catch(IOException e){failed=true;return;}
            }
            start=now;count=0;
        }
        if(ready())return;
        int elapsed=(int)(now-start);
        if(count==0||elapsed-ms[count-1]>=32){
            if(count==MAX)return;
            if(count>0)markSampled(samples[count-1],start+ms[count-1]);
            bucketStart=now;
            count++;
        }else{
            // Preserve the zero origin, real sample times and the existing 32..400 ms spacing.
            if(now-bucketStart>=32 || (count==1?elapsed!=0:elapsed-ms[count-2]>400))return;
            if(oldest(frame)>=oldest(samples[count-1]))return;
        }
        int i=count-1;
        System.arraycopy(frame,0,samples[i],0,SIZE);
        synchronized(this){
            speed[i]=reference(now);
            age[i]=speed[i]<0?-1:(int)(now-speedAt);
        }
        ms[i]=elapsed;
    }
    private long oldest(byte[] frame){
        long oldest=Long.MAX_VALUE;
        for(int i=0,p=11;i<(frame[9]&255);i++){
            oldest=Math.min(oldest,sampledAt[frame[p]&255]);
            p+=2+(frame[p+1]&255);
        }
        return oldest;
    }
    private void markSampled(byte[] frame,long time){
        for(int i=0,p=11;i<(frame[9]&255);i++){
            sampledAt[frame[p]&255]=time+1;
            p+=2+(frame[p+1]&255);
        }
    }
    private boolean varied(){
        // Slot counters can move even at idle. This checks capture quality, never infers driving.
        Stats window=new Stats();
        for(int k=0;k<count;k++){
            window.add(samples[k]);
            if(window.slots>=3&&window.changes>=2)return true;
        }
        return false;
    }
    private void save()throws IOException{
        if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException();
        File tmp=new File(dir,"next");
        DataOutputStream out=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)));
        try{
            out.writeInt(count);out.writeByte(phase);
            for(int i=0;i<count;i++){out.writeShort(ms[i]);out.writeShort(speed[i]);out.writeShort(age[i]);out.write(samples[i]);}
        }finally{out.close();}
        if(!tmp.renameTo(part(seconds)))throw new IOException();
        addSecond();
    }
    void clear()throws IOException{
        File pending=new File(dir,"send.tmp");
        if(pending.exists()&&!pending.delete())throw new IOException();
        for(int n=TARGET-1;n>=-1;n--){
            File f=n<0?new File(dir,"next"):part(n);
            if(f.exists()&&!f.delete())throw new IOException();
        }
    }
    private void read(int index)throws IOException{
        DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(part(index))));
        try{
            count=in.readInt();phase=in.readUnsignedByte();
            if(count<4||count>MAX)throw new IOException();
            final int[] checked={0};
            HscanFrameDecoder check=HscanFrameDecoder.analysis(new HscanFrameDecoder.Frames(){
                public void valid(byte[] b,long time){checked[0]++;}
            });
            for(int i=0;i<count;i++){
                ms[i]=in.readUnsignedShort();speed[i]=in.readUnsignedShort();age[i]=in.readUnsignedShort();
                if(ms[i]>=1000||(i==0?ms[i]!=0:ms[i]-ms[i-1]<32||ms[i]-ms[i-1]>400))throw new IOException();
                in.readFully(samples[i]);
                check.reset();check.accept(samples[i],0,SIZE,ms[i]);
            }
            if(in.read()!=-1||checked[0]!=count||ms[count-1]<700||classify()!=phase||!varied())throw new IOException();
        }finally{in.close();}
    }
    void restore()throws IOException{
        while(seconds<TARGET&&part(seconds).exists()){
            read(seconds);
            if(remaining(phase)<=0)throw new IOException();
            addSecond();
        }
        for(int i=seconds+1;i<TARGET;i++)if(part(i).exists())throw new IOException();
        count=0;start=-1;
    }
    byte[] report(String product,String name,String year,String id)throws IOException{
        if(failed||!ready()||!validModel(name)||!validYear(year)||!id.matches("[a-hj-km-np-z2-9]{8}"))throw new IOException();
        StringBuilder b=new StringBuilder(1850000);
        b.append("VNDIAG1 HSCAN2\nid ").append(id).append("\nproduct ")
            .append(product!=null&&product.matches("[a-zA-Z0-9_.-]{1,48}")?product:"unknown")
            .append("\nmodel ").append(name).append("\nyear ").append(year).append('\n');
        b.append("groups stop low cruise rise fall\ncolumns interval group ms oem_speed_raw speed_age_ms c7_hex\n");
        b.append("coverage ").append(seconds).append(' ').append(frames).append(' ').append(slots).append(' ').append(changes).append('\n');
        int[] seen=new int[REQUIRED.length];
        String hex="0123456789abcdef";
        for(int k=0;k<TARGET;k++){
            read(k);
            if(++seen[phase]>REQUIRED[phase])throw new IOException();
            for(int i=0;i<count;i++){
                b.append(k).append(' ').append(phase).append(' ').append(ms[i]).append(' ').append(speed[i]).append(' ').append(age[i]).append(' ');
                for(byte v:samples[i])b.append(hex.charAt((v&255)>>4)).append(hex.charAt(v&15));
                b.append('\n');
            }
        }
        byte[] body=DiagReport.deflate(b.toString());
        if(body.length>DiagReport.DIRECT)throw new IOException();
        return body;
    }
}
