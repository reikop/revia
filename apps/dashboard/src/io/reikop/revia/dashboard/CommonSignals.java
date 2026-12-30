// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import java.util.Arrays;

/** Optional instrument preview only. No product inference, vehicle commands or Telemetry side effects. */
public final class CommonSignals {
    // Each shape starts with EMS11, EMS12, EMS14 and EMS15 (all 8 bytes).
    // Remaining pairs are independent slot/length checks, never decoded as driving data.
    // These are reference tables, not evidence of a live feed on any LG head unit.
    private static final int[][] SHAPES={
        {8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x13,8, 0x19,5, 0x20,6, 0x21,6}, // PD
        {8,9,10,11, 1,8, 2,4, 4,8, 7,4, 0x13,8, 0x19,5, 0x20,6, 0x22,6}, // JS
        {8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x13,8, 0x19,5, 0x20,6, 0x21,3}, // YP PE
        {9,10,11,12,1,8, 2,4, 4,8, 7,3, 0x13,7, 0x19,5, 0x20,2, 0x24,3}, // YP
        {8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x11,8, 0x17,5, 0x1e,6, 0x1f,6}, // JF
        {8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x11,7, 0x16,5, 0x1d,2, 0x1e,3}, // 2B
        {0x20,0x73,0x22,0x23, 9,8, 0x10,4, 0x12,8, 0x1d,3, 0x30,8, 0x53,5, 0x66,6, 0x6e,8, 0x76,6}, // JF PE
        {0x20,0x73,0x22,0x23, 9,8, 0x10,4, 0x12,8, 0x1d,3, 0x30,8, 0x53,6, 0x66,6, 0x6e,8, 0x76,6}, // BD / 2A20
        {11,12,13,14, 1,6, 3,6, 4,2, 7,8, 0x13,8, 0x16,5, 0x1d,6, 0x1e,6, 0x22,8}, // YG
        {11,12,13,14, 1,6, 3,6, 4,2, 7,8, 0x15,8, 0x18,5, 0x1f,6, 0x21,6, 0x25,8}, // IG
        {11,12,13,14, 1,8, 3,3, 4,2, 7,8, 0x16,7, 0x19,5, 0x20,6, 0x21,3, 0x25,8}, // UM PE
        {11,12,13,14, 1,6, 3,3, 4,2, 7,8, 0x13,7, 0x16,5, 0x1d,2, 0x20,3, 0x22,8} // 2A
    };
    // Only these three complete layouts have a wider, passive decoder.
    enum Kind { PD, JS, JFPE, ENGINE }
    private static Kind kind(int[] match){
        if(match==SHAPES[0])return Kind.PD;
        if(match==SHAPES[1])return Kind.JS;
        if(match==SHAPES[6])return Kind.JFPE;
        return Kind.ENGINE;
    }
    private static final boolean[] USED=new boolean[128];
    static {
        for(int[] shape:SHAPES){
            for(int i=0;i<4;i++)USED[shape[i]]=true;
            for(int i=4;i<shape.length;i+=2)USED[shape[i]]=true;
        }
    }
    public static final class Reading {
        public final float rpm,coolant,volts;
        final Kind kind;
        final long until;
        private Reading(int rpm,int temp,int voltage,Kind kind,long until){
            this.kind=kind;
            this.until=until;
            this.rpm=rpm*.25f;
            coolant=temp*.75f-48;
            volts=voltage*.1f;
        }
    }
    private static final long WINDOW=2000;
    private final int[] widths=new int[128], words=new int[128], temperatures=new int[128], volts=new int[128];
    private final long[] seen=new long[128];
    private long confirmed=-1,latest=-1,expires=-1;
    private int[] candidate;
    private int repeats;
    private Reading reading;
    private final HscanFrameDecoder stream=HscanFrameDecoder.analysis(new HscanFrameDecoder.Frames(){
        public void valid(byte[] frame,long now){batch(frame,now);}
    });

    public synchronized void accept(byte[] bytes,int length,long now){
        if(now<0||now<latest)return;
        if(latest>=0&&now-latest>=WINDOW){clear();stream.reset();}
        latest=now;
        stream.accept(bytes,0,length,now);
    }
    // The integrated dashboard already validated this C7 frame. Never join sessions.
    Reading validated(byte[] frame,long now){
        if(now<0||now<latest)return null;
        if(latest>=0&&now-latest>=WINDOW)clear();
        latest=now;
        batch(frame,now);
        return snapshot(now);
    }
    void reset(){clear();latest=-1;stream.reset();}
    public synchronized Reading snapshot(long now){
        return now>=latest&&now<expires?reading:null;
    }
    private void clear(){
        Arrays.fill(widths,0);
        candidate=null;repeats=0;confirmed=expires=-1;reading=null;
    }
    private long oldest(int[] shape,long now){
        long min=now;
        for(int i=0;i<shape.length;){
            int slot=shape[i++],size=i<=4?8:shape[i++];
            if(widths[slot]!=size||now-seen[slot]>=WINDOW)return -1;
            min=Math.min(min,seen[slot]);
        }
        return min;
    }
    private void batch(byte[] frame,long now){
        for(int i=0,p=11;i<(frame[9]&255);i++){
            int slot=frame[p++]&255,n=frame[p++]&255;
            if(slot<USED.length&&USED[slot]){
                if(widths[slot]!=0&&widths[slot]!=n&&now-seen[slot]<WINDOW){clear();return;}
                widths[slot]=n;
                seen[slot]=now;
                if(n==8){
                    words[slot]=(frame[p+2]&255)|((frame[p+3]&255)<<8);
                    temperatures[slot]=frame[p+1]&255;
                    volts[slot]=frame[p+3]&255;
                }
            }
            p+=n;
        }
        int[] match=null;
        long first=-1;
        for(int[] shape:SHAPES){
            long time=oldest(shape,now);
            if(time<0)continue;
            if(match!=null){clear();return;}
            match=shape;first=time;
        }
        if(match==null||match!=candidate||now>=expires){
            candidate=match;reading=null;repeats=0;confirmed=-1;
        }
        if(match==null)return;
        int rpm=words[match[0]],temp=temperatures[match[1]],voltage=volts[match[2]];
        if(rpm==0||rpm>36000||temp<11||temp==255||voltage<60||voltage>200){clear();return;}
        expires=first+WINDOW;
        // Require three independent rounds, including all markers. A burst cannot count twice.
        if(first>confirmed){confirmed=now;if(repeats<3)repeats++;}
        if(repeats>=3)reading=new Reading(rpm,temp,voltage,kind(match),expires);
    }
}
