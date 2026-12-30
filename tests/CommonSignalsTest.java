// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

public final class CommonSignalsTest {
    static byte[] data(int rpm,int coolant,int volt,int extra,int... markers){
        byte[] f=HscanFrameDecoderTest.frame(rpm,new byte[8]);
        f[9]=(byte)(4+markers.length/2);
        int p=11;
        for(int slot:new int[]{rpm,coolant,volt,extra}){
            f[p++]=(byte)slot;f[p++]=8;
            if(slot==rpm){f[p+2]=(byte)160;f[p+3]=15;}
            if(slot==coolant)f[p+1]=(byte)184;
            if(slot==volt)f[p+3]=(byte)141;
            p+=8;
        }
        for(int i=0;i<markers.length;i+=2){
            f[p++]=(byte)markers[i];f[p++]=(byte)markers[i+1];p+=markers[i+1];
        }
        HscanFrameDecoderTest.checksum(f);return f;
    }
    static CommonSignals repeat(byte[] f,boolean valid){
        CommonSignals s=new CommonSignals();
        for(int t:new int[]{10,10,110,210}){
            s.accept(f,f.length,t);
            assert (s.snapshot(t)!=null)==(valid&&t==210);
        }
        return s;
    }
    static byte[] jf(int ecs,int sas){
        return data(0x20,0x73,0x22,0x23, 9,8, 0x10,4, 0x12,8, 0x1d,ecs, 0x30,8, 0x53,sas, 0x66,6, 0x6e,8, 0x76,6);
    }
    public static void main(String[] args){
        byte[] pd=data(8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x13,8, 0x19,5, 0x20,6, 0x21,6);
        CommonSignals stream=repeat(pd,true);
        CommonSignals.Reading r=stream.snapshot(2209);
        assert r!=null&&r.rpm==1000&&r.coolant==90&&Math.abs(r.volts-14.1)<.01;
        assert stream.snapshot(2210)==null;
        stream.accept(pd,pd.length,2210);assert stream.snapshot(2210)==null;
        stream=repeat(jf(3,5),true);
        byte[] conflict=HscanFrameDecoderTest.frame(0x53,new byte[6]);
        stream.accept(conflict,conflict.length,250);assert stream.snapshot(250)==null;
        repeat(jf(3,6),true);
        repeat(data(8,9,10,11, 1,8, 2,4, 4,8, 7,4, 0x13,8, 0x19,5, 0x20,6, 0x22,6),true);
        repeat(data(9,10,11,12, 1,8, 2,4, 4,8, 7,3, 0x13,7, 0x19,5, 0x20,2, 0x24,3),true);
        repeat(data(8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x11,8, 0x17,5, 0x1e,6, 0x1f,6),true);
        repeat(data(8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x11,7, 0x16,5, 0x1d,2, 0x1e,3),true);
        repeat(data(11,12,13,14, 1,6, 3,6, 4,2, 7,8, 0x13,8, 0x16,5, 0x1d,6, 0x1e,6, 0x22,8),true);
        repeat(data(11,12,13,14, 1,8, 3,3, 4,2, 7,8, 0x16,7, 0x19,5, 0x20,6, 0x21,3, 0x25,8),true);
        repeat(data(11,12,13,14, 1,6, 3,3, 4,2, 7,8, 0x13,7, 0x16,5, 0x1d,2, 0x20,3, 0x22,8),true);
        repeat(jf(4,5),false); // JSN
        repeat(data(8,9,10,11),false);
        repeat(data(8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x13,8, 0x19,5, 0x20,6, 0x21,3),true);
        repeat(data(11,12,13,14, 1,6, 3,6, 4,2, 7,8, 0x15,8, 0x18,5, 0x1f,6, 0x21,6, 0x25,8),true);
        repeat(data(8,9,10,11, 1,8, 2,4, 4,8, 7,3, 0x13,8, 0x19,5, 0x20,6, 0x21,6,
                    0x11,8, 0x17,5, 0x1e,6, 0x1f,6),false); // ambiguous
        pd[263]^=1;repeat(pd,false);
        pd[24]=(byte)255;HscanFrameDecoderTest.checksum(pd);repeat(pd,false);
        pd[24]=(byte)184;pd[36]=0;HscanFrameDecoderTest.checksum(pd);repeat(pd,false);
    }
}
