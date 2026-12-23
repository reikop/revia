// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.navipatch.DiagReport;
import java.io.*;
import java.util.Arrays;

/** Only complete one-second samples of the validated passive C7 stream. No JSN signal assignments. */
final class AnalysisLog implements HscanFrameDecoder.Frames {
    static final int TARGET=60;
    // At most 60 * 56 * (528 hex digits + two relative timestamps) fits the direct report even uncompressed.
    private static final int MAX=56, SIZE=264;
    static boolean validModel(String name){
        return name.matches("[가-힣a-zA-Z0-9 ._()+/-]{0,32}") &&
            !name.matches(".*[0-9]{7,}.*") && !name.matches(".*[a-zA-Z0-9]{17,}.*");
    }
    static boolean validYear(String year){return year.isEmpty()||year.matches("(19|20)[0-9]{2}");}
    private final File dir;
    private final byte[][] samples=new byte[MAX][SIZE];
    private final int[] ms=new int[MAX];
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
    private void addSecond(){
        for(int i=0;i<count;i++)total.add(samples[i]);
        slots=total.slots;changes=total.changes;
        seconds++;
    }
    public void valid(byte[] frame,long now){
        if(ready()||failed)return;
        received=true;
        if(start<0||now<last||now-last>500){start=now;count=0;}
        last=now;
        if(now-start>=1000){
            // Require four spread-out reads. Empty time, a single burst and a frozen feed do not count.
            if(count>=4 && ms[count-1]>=600 && varied()){
                try{save();}catch(IOException e){failed=true;return;}
            }
            start=now;count=0;
        }
        if(!ready()&&count<MAX&&(count==0||now-start-ms[count-1]>=18)){
            System.arraycopy(frame,0,samples[count],0,SIZE);
            ms[count++]=(int)(now-start);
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
            out.writeInt(count);
            for(int i=0;i<count;i++){out.writeShort(ms[i]);out.write(samples[i]);}
        }finally{out.close();}
        if(!tmp.renameTo(part(seconds)))throw new IOException();
        addSecond();
    }
    void clear()throws IOException{
        for(int n=TARGET-1;n>=-1;n--){
            File f=n<0?new File(dir,"next"):part(n);
            if(f.exists()&&!f.delete())throw new IOException();
        }
    }
    private void read(int index)throws IOException{
        DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(part(index))));
        try{
            count=in.readInt();
            if(count<4||count>MAX)throw new IOException();
            final int[] checked={0};
            HscanFrameDecoder check=HscanFrameDecoder.analysis(new HscanFrameDecoder.Frames(){
                public void valid(byte[] b,long time){checked[0]++;}
            });
            for(int i=0;i<count;i++){
                ms[i]=in.readUnsignedShort();
                if(ms[i]>=1000||(i==0?ms[i]!=0:ms[i]<=ms[i-1]))throw new IOException();
                in.readFully(samples[i]);
                check.reset();check.accept(samples[i],0,SIZE,ms[i]);
            }
            if(in.read()!=-1||checked[0]!=count||ms[count-1]<600||!varied())throw new IOException();
        }finally{in.close();}
    }
    void restore()throws IOException{
        while(seconds<TARGET&&part(seconds).exists()){
            read(seconds);
            addSecond();
        }
        count=0;start=-1;
    }
    byte[] report(String product,String name,String year,String id)throws IOException{
        if(failed||!ready()||!validModel(name)||!validYear(year)||!id.matches("[a-hj-km-np-z2-9]{8}"))throw new IOException();
        StringBuilder b=new StringBuilder(1850000);
        b.append("VNDIAG1 HSCAN1\nid ").append(id).append("\nproduct ")
            .append(product!=null&&product.matches("[a-zA-Z0-9_.-]{1,48}")?product:"unknown")
            .append("\nmodel ").append(name).append("\nyear ").append(year).append('\n');
        String hex="0123456789abcdef";
        for(int k=0;k<TARGET;k++){
            read(k);
            for(int i=0;i<count;i++){
                b.append(k).append(' ').append(ms[i]).append(' ');
                for(byte v:samples[i])b.append(hex.charAt((v&255)>>4)).append(hex.charAt(v&15));
                b.append('\n');
            }
        }
        byte[] body=DiagReport.deflate(b.toString());
        if(body.length>DiagReport.DIRECT)throw new IOException();
        return body;
    }
}
