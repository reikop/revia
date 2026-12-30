// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

public final class Gen5CanTest {
    public static void main(String[] args) {
        for (int n = 0; n < 65536; n++) {
            byte lo = (byte)n, hi = (byte)(n >>> 8);
            byte[] cluster = {0, lo, hi, 0};
            float speed = Gen5Can.speedKmh(cluster);
            assert Gen5Can.miles(cluster) == ((n & 512) != 0);
            if (n % 512 == 511) assert Float.isNaN(speed);
            else assert speed == n % 512 * 0.5f * ((n & 512) != 0 ? 1.609344f : 1f);
            byte[] data = {0,0,lo,hi,0,0,0,0};
            float rpm = Gen5Can.rpm(data);
            assert n == 65535 ? Float.isNaN(rpm) : rpm == n / 4f;
            float wheel = Gen5Can.wheelKmh(data, 1);
            assert n % 16384 >= 16352 ? Float.isNaN(wheel) : wheel == n % 16384 / 32f;
            float pressure = Gen5Can.brakeBar(new byte[]{0,0,0,lo,hi,0,0,0});
            int bar = (n / 4) % 4096;
            assert bar == 4095 ? Float.isNaN(pressure) : pressure == bar * 0.1f;
            float angle = Gen5Can.steeringDegrees(new byte[]{lo,hi,0,0,0});
            assert n == 32767 ? Float.isNaN(angle) : angle == (short)n * 0.1f;
        }
        assert Gen5Can.odometerTenths(new byte[]{0x40,(byte)0xe2,1,-1}) == 123456;
        assert Gen5Can.odometerTenths(new byte[]{-1,-1,-1,0}) == -1;
        assert Gen5Can.ignitionSwitch(new byte[]{(byte)0xa2,0,0,0,0,0,0,0}) == 2;
        assert Gen5Can.ignitionSwitch(new byte[]{-1,-1,-1,-1,-1,-1,-1,-1}) == -1;
        assert Gen5Can.ignitionSwitch(new byte[11]) == -1;
        assert Float.isNaN(Gen5Can.speedKmh(new byte[8]));
        assert Float.isNaN(Gen5Can.wheelKmh(new byte[8],4));
        assert Float.isNaN(Gen5Can.wheelKmh(null,0));
        assert Float.isNaN(Gen5Can.rpm(new byte[6]));
        assert Float.isNaN(Gen5Can.brakeBar(new byte[7]));
        assert Float.isNaN(Gen5Can.steeringDegrees(new byte[4]));
        for (int i=0;i<2048;i++) {
            int other=2047-i;
            byte[] esp={(byte)i,(byte)((i>>8)|0x18|(other<<5)),(byte)(other>>3),0,0,0,0,0};
            float lateral=Gen5Can.accelerationG(esp,false), longitudinal=Gen5Can.accelerationG(esp,true);
            assert i==2047 ? Float.isNaN(lateral) : Math.abs(lateral-(i-1023)*0.01/9.80665)<0.00001;
            assert other==2047 ? Float.isNaN(longitudinal) : Math.abs(longitudinal-(other-1023)*0.01/9.80665)<0.00001;
        }
        for (int i=0;i<16;i++) {
            byte[] selector={0,(byte)(0xe1|(i<<1)),0,0,0,0,0,0};
            float pos=Gen5Can.selector(selector);
            assert Integer.bitCount(i)==1 ? pos==Integer.numberOfTrailingZeros(i) : Float.isNaN(pos);
        }
        byte[] battery={0,0,100,0,(byte)0xc0,0,1,1};
        assert Gen5Can.batterySoc(battery)==100 && Gen5Can.batteryVolts(battery)==6;
        battery[2]=101;
        assert Float.isNaN(Gen5Can.batterySoc(battery)) && Gen5Can.batteryVolts(battery)==6;
        battery[6]=(byte)0x80;
        assert Float.isNaN(Gen5Can.batteryVolts(battery));
        for (byte[] invalid : new byte[][]{null,new byte[7],new byte[9],{-1,-1,-1,-1,-1,-1,-1,-1}}) {
            assert Float.isNaN(Gen5Can.controllerKmh(0x316,invalid));
            assert Float.isNaN(Gen5Can.controllerKmh(0x112,invalid));
            assert Float.isNaN(Gen5Can.accelerationG(invalid,false));
            assert Float.isNaN(Gen5Can.selector(invalid));
            assert Float.isNaN(Gen5Can.ambientC(invalid));
            assert Float.isNaN(Gen5Can.yawDegreesPerSecond(invalid));
            assert Float.isNaN(Gen5Can.batterySoc(invalid));
            assert Float.isNaN(Gen5Can.batteryVolts(invalid));
            assert Float.isNaN(Gen5Can.pedalPercent(invalid));
            assert Float.isNaN(Gen5Can.throttlePercent(invalid));
            assert Float.isNaN(Gen5Can.steeringSpeed(invalid));
        }
        assert Float.isNaN(Gen5Can.controllerKmh(0x4f1,new byte[8]));
        assert Float.isNaN(Gen5Can.steeringSpeed(new byte[]{0,0,-1,0,0}));
        byte[] blank = new byte[8];
        assert Float.isNaN(Gen5Can.accelerationG(blank,true)) && Float.isNaN(Gen5Can.yawDegreesPerSecond(blank));
        assert Float.isNaN(Gen5Can.batteryVolts(blank)) && Float.isNaN(Gen5Can.ambientC(blank));
        assert Gen5Can.controllerKmh(0x316,blank)==0 && Gen5Can.pedalPercent(blank)==0;
        blank[5]=32;assert Gen5Can.throttlePercent(blank)==0;
        blank[5]=(byte)245;assert Gen5Can.throttlePercent(blank)==100;
        blank[5]=(byte)246;assert Float.isNaN(Gen5Can.throttlePercent(blank));
        System.out.println("PASS: Gen5 CAN bit fields, units, invalid values and lengths");
    }
}
