// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.vehicle.Telemetry;
import java.util.ArrayList;
import java.util.List;

public final class Gen5StreamTest {
    private static byte[] payload(int address, int n) {
        switch (address) {
            case 0x316: return new byte[]{0,0,0x70,0x17,0,0,62,0};
            case 0x112: return new byte[]{0,0,59,0,0,0,0,0};
            case 0x4f1: return new byte[]{0,121,0,0};
            case 0x5b0: return new byte[]{0x40,(byte)0xe2,1,0};
            case 0x541: return new byte[]{2,0,0,0,0,0,0,0};
            case 0x386: return new byte[]{32,0,64,0,96,0,(byte)128,0};
            case 0x2b0: return new byte[]{(byte)-60,-1,12,0,0};
            case 0x220: return new byte[]{99,(byte)0xe4,102,(byte)144,1,0,0,0};
            case 0x329: return new byte[]{0,0,0,0,0,(byte)160,64,0};
            case 0x549: return new byte[]{0,0,74,32,(byte)0xdc,0,0,0};
            case 0x52a: return new byte[]{0,16,0,0,0,0,0,0};
            case 0x044: return new byte[]{0,0,0,(byte)130,0,0,0,0};
            case 0x130: return new byte[]{(byte)0xe8,(byte)0x83,0,0,0,0,0,0};
            default: return new byte[n];
        }
    }

    // A full cycle with a prefix and an optional auxiliary record after the table.
    private static List<byte[]> cycle(Gen5Profile p) {
        List<byte[]> frames = new ArrayList<byte[]>();
        byte[] b = null;
        int pos = 0, last = p.lengths.length()-1;
        for (int i = -1; i <= last+1; i++) {
            int n = i == -1 ? last-1 : i == last+1 ? p.auxiliary : i;
            byte[] data = payload(p.address(n), p.size(n));
            assert data.length == p.size(n);
            if (b == null || pos + 2 + data.length > 263) {
                b = HscanFrameDecoderTest.frame(0, new byte[0]);
                b[9] = 0;
                pos = 11;
                frames.add(b);
            }
            b[9]++;
            b[pos++] = (byte)n;
            b[pos++] = (byte)data.length;
            System.arraycopy(data,0,b,pos,data.length);
            pos += data.length;
        }
        for (byte[] frame : frames) HscanFrameDecoderTest.checksum(frame);
        return frames;
    }

    private static void read(HscanFrameDecoder parser, byte[] frame, long t) {
        for (int i=0;i<264;i+=19) parser.accept(frame,i,Math.min(264-i,19),t);
    }

    private static void empty(Telemetry data, long now) {
        assert !data.gen5Receiving(now);
        for (int i=0;i<Telemetry.LABELS.length;i++) assert !data.sample(i,now).seen;
        assert data.gen5Switch(now)==-1 && data.gen5Odometer(now)==-1;
    }

    private static void expect(Telemetry data, int signal, float value, long now) {
        Telemetry.Sample sample = data.sample(signal,now);
        assert sample.valid && Math.abs(sample.value-value)<0.001 : signal+" / "+sample.value;
        assert !data.sample(signal,now+1500).valid;
    }

    private static void verify(Gen5Profile p) {
        List<byte[]> frames = cycle(p);
        assert frames.size()>1;
        Telemetry data = new Telemetry();
        HscanFrameDecoder parser = HscanFrameDecoder.analysis(new Gen5Stream(p,data,p.speedAddress("")));
        long time=100;
        for (byte[] frame : frames) {
            empty(data,time);
            read(parser,frame,time++);
        }
        for (int n=0;n<p.lengths.length();n++) {
            switch (p.address(n)) {
                case 0x316: expect(data,0,1500,time);break;
                case 0x4f1: expect(data,7,60.5f,time);break;
                case 0x5b0: assert data.gen5Odometer(time)==123456;break;
                case 0x541: assert data.gen5Switch(time)==2;break;
                case 0x386: for(int i=0;i<4;i++)expect(data,3+i,i+1,time);break;
                case 0x2b0: expect(data,Telemetry.STEERING,-6,time);expect(data,Telemetry.STEERING_SPEED,48,time);break;
                case 0x220:
                    expect(data,10,10,time);expect(data,11,1/9.80665f,time);expect(data,12,-2/9.80665f,time);break;
                case 0x329: expect(data,9,24.9984f,time);expect(data,Telemetry.THROTTLE_POS,60.0939f,time);break;
                case 0x549: expect(data,Telemetry.BAT_SOC,74,time);expect(data,Telemetry.BAT_VOLTAGE,13.2f,time);break;
                case 0x52a: expect(data,Telemetry.GEAR_SELECTOR,3,time);break;
                case 0x044: expect(data,Telemetry.AMBIENT,24,time);break;
                case 0x130: expect(data,Telemetry.YAW,5,time);break;
            }
        }
        assert data.gen5Switch(time+1500)==-1 && data.gen5Odometer(time+1500)==-1;
        assert data.gen5Receiving(time) && !data.gen5Receiving(time+1500);
        if(p.id.startsWith("kona-osev-")||p.id.equals("ioniq-ae-ev")) assert !data.sample(0,time).seen;
        if(p.id.startsWith("i40-")||p.id.startsWith("maxcruz-"))assert !data.sample(7,time).seen;
        assert !data.sample(8,time).seen && !data.sample(Telemetry.DRIVE_MODE,time).seen;
        for (String source : new String[]{"ems","tcu","off","km/h","mph","unknown"}) {
            Telemetry alternate = new Telemetry();
            int address = p.speedAddress(source);
            HscanFrameDecoder reader = HscanFrameDecoder.analysis(new Gen5Stream(p,alternate,address));
            for (byte[] frame : frames) read(reader,frame,10);
            if (source.equals("ems") && p.slot(0x316)>=0) expect(alternate,7,62,11);
            else if (source.equals("tcu") && p.slot(0x112)>=0) expect(alternate,7,59,11);
            else assert !alternate.sample(7,11).seen;
            if (p.slot(0x316)>=0) expect(alternate,0,1500,11);
        }
        data.clear();
        for (int fault=0;fault<5;fault++) {
            parser.reset();
            read(parser,frames.get(0),100);
            if(fault==0) parser.reset();
            if(fault==1) read(parser,new byte[264],101);
            if(fault==2) {
                byte[] bad=frames.get(1).clone();bad[263]^=1;
                read(parser,bad,102);
            }
            for (int j=1;j<frames.size();j++) {
                byte[] b=frames.get(j).clone();
                if(fault==3&&j==1) {b[11]++;HscanFrameDecoderTest.checksum(b);}
                read(parser,b,fault==4?1101:103);
            }
            empty(data,1110);
        }
    }

    public static void main(String[] args) {
        assert Gen5Profiles.find("veloster-js-n-std")==null && Gen5Profiles.find("")==null;
        for (Gen5Profile profile : Gen5Profiles.ALL) verify(profile);
        Telemetry data = new Telemetry();
        Gen5Profile pd = Gen5Profiles.find("i30-pd");
        HscanFrameDecoder d=HscanFrameDecoder.analysis(new Gen5Stream(pd,data,pd.speedAddress("mph")));
        for (byte[] b:cycle(Gen5Profiles.find("grandeur-ig-bluelink"))) read(d,b,10);
        empty(data,10); // Same number of slots, different lengths.
        data.gen5Speed(50,true,11);
        for (byte[] b:cycle(pd)) read(d,b,110);
        expect(data,7,80.4672f,111);
        assert data.sample(7,111).ageMs==100; // Cluster speed cannot refresh a manually chosen source.
        expect(data,0,1500,111);
        data.gen5Speed(511,false,112);
        assert !data.sample(7,112).valid;
        data.gen5Speed(50,false,113);
        expect(data,7,50,113);
        data.gen5Can(0x316,new byte[]{0,0,-1,-1,0,0,0,0},114,0);
        assert !data.sample(0,114).valid;
        data.gen5Can(0x2b0,new byte[]{-1,-1,-1,-1,-1},114,0);
        assert !data.sample(Telemetry.STEERING,114).valid;
        data.gen5Can(0x549,payload(0x549,8),115,0);
        expect(data,Telemetry.BAT_SOC,74,115);
        byte[] fault=payload(0x549,8);fault[7]=(byte)0x80;
        data.gen5Can(0x549,fault,116,0);
        assert !data.sample(Telemetry.BAT_SOC,116).valid && !data.sample(Telemetry.BAT_VOLTAGE,116).valid;
        data.clear();empty(data,115);
        System.out.println("PASS: "+Gen5Profiles.ALL.length+" opt-in C7 profiles, gaps, expiry, independent OEM speed");
    }
}
