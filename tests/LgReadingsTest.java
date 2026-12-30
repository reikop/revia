// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

import static io.reikop.revia.vehicle.LgReadings.Field.*;

public final class LgReadingsTest {
    static void close(float actual,float value){
        assert Math.abs(actual-value)<0.01f:actual+" vs "+value;
    }
    public static void main(String[] args){
        Telemetry data=new Telemetry();
        LgReadings s=new LgReadings(data);
        assert Float.isNaN(s.value(PARK,0));
        s.analog(2560,2048,2304,100);
        s.raw(POWER_RAW,0,8,100);
        close(s.value(POWER_RAW,1599),0);
        assert Float.isNaN(s.value(POWER_RAW,1600));
        s.raw(POWER_RAW,254,8,1600);close(s.value(POWER_RAW,1600),254);
        s.raw(POWER_RAW,255,8,1601);assert Float.isNaN(s.value(POWER_RAW,1601));
        close(s.value(VOLTAGE,100),12.425f);
        close(data.sample(Telemetry.BAT_VOLTAGE,100).value,12.425f);
        close(s.value(SENSOR1,100),(float)(Math.sqrt(2196200+(1.8639-1.65)*1000000/3.88)-1481.96));
        assert s.value(SENSOR2,100)<s.value(SENSOR1,100);
        assert !data.sample(1,100).valid&&!data.sample(2,100).valid;
        assert !data.displaySample(Telemetry.BAT_VOLTAGE,1600).valid;
        s.analog(0,4095,65535,1700);
        assert !data.sample(Telemetry.BAT_VOLTAGE,1700).valid;
        assert Float.isNaN(s.value(SENSOR1,1700))&&Float.isNaN(s.value(SENSOR2,1700));
        s.ambient(80,1900);
        close(data.sample(Telemetry.AMBIENT,1900).value,-1);
        assert !data.displaySample(Telemetry.AMBIENT,31900).valid;
        for(int code:new int[]{-1,0,1,254,255}){
            s.ambient(code,33000);
            assert !data.sample(Telemetry.AMBIENT,33000).valid;
        }
        s.climate(14,17,0,255,34000);
        close(s.value(DRIVER_SET,34000),21);
        close(s.value(PASSENGER_SET,34000),22.5f);
        assert Float.isNaN(s.value(REAR_L,34000))&&Float.isNaN(s.value(REAR_R,34000));
        s.switches(1,0,1,1,1,0,1,35000);
        close(s.value(LIGHT_SENSOR,35000),1);
        close(s.value(AUTO_LIGHT,35000),0);
        assert Float.isNaN(s.value(LIGHT_SENSOR,46000));
        assert data.sample(Telemetry.GEAR_SELECTOR,35000).value==0;
        assert data.sample(Telemetry.PARK_BRAKE,35000).value==1;
        assert data.warningLamps(35000)==Telemetry.LOW_FUEL;
        assert !data.sample(Telemetry.FUEL_LEVEL,35000).valid;
        assert !data.sample(Telemetry.DOOR_DRIVER,35000).valid;
        assert data.displayWarningLamps(46000)==0;
        s.switches(1,1,0,0,0,1,0,47000);
        close(s.value(LIGHT_SENSOR,47000),0);
        assert Float.isNaN(s.value(AUTO_LIGHT,47000));
        assert !data.sample(Telemetry.GEAR_SELECTOR,47000).valid;
        s.switches(0,1,0,0,0,1,0,48000);
        assert data.sample(Telemetry.GEAR_SELECTOR,48000).value==1&&!data.rearCamera();
        s.switches(0,0,0,0,0,1,0,49000);
        assert !data.sample(Telemetry.GEAR_SELECTOR,49000).valid;
        int[] modes={0,7,6,5,8};
        for(int i=0;i<modes.length;i++){
            s.chassis(modes[i],2,2,2,50000+i);
            assert data.sample(Telemetry.GEAR_SELECTOR,50000+i).value==i;
            assert Telemetry.gearText(Float.NaN,i,VehicleProfile.DEFAULT).equals(Telemetry.selectorLabel(i));
            assert !data.sample(8,50000+i).valid;
        }
        s.chassis(4,2,3,2,50500);
        close(s.value(SELECTOR,50500),8);
        close(data.sample(Telemetry.GEAR_SELECTOR,50500).value,3);
        s.chassis(2,2,3,2,50600);
        close(s.value(SELECTOR,50600),6);
        assert !data.sample(8,50600).valid&&!data.sample(Telemetry.GEAR_SELECTOR,50600).valid;
        s.chassis(15,3,7,7,51000);
        assert !data.sample(Telemetry.GEAR_SELECTOR,51000).valid;
        for(int i=0;i<64;i++){
            int error=i&3,state=(i>>2)&3,invalid=i>>4;
            long at=51000+i;
            s.batteryStatus(80,error,state,invalid,at);
            assert (i==0?s.value(SOC_RAW,at)==80:Float.isNaN(s.value(SOC_RAW,at)));
            assert (error==3?Float.isNaN(s.value(BAT_ERROR,at)):s.value(BAT_ERROR,at)==error);
            assert (state==3?Float.isNaN(s.value(BAT_STATE,at)):s.value(BAT_STATE,at)==state);
            assert (invalid==3?Float.isNaN(s.value(BAT_INVALID,at)):s.value(BAT_INVALID,at)==invalid);
        }
        s.batteryStatus(255,0,0,0,51100);
        assert Float.isNaN(s.value(SOC_RAW,51100));
        s.batteryStatus(0,0,0,0,51200);close(s.value(SOC_RAW,51200),0);
        assert Float.isNaN(s.value(SOC_RAW,54200))&&Float.isNaN(s.value(BAT_ERROR,54200));
        s.wheels(0,0,1,0,100,200,4095,300,52000);
        close(s.value(SELECTOR,52000),2);
        assert !data.sample(3,52000).valid&&!data.sample(Telemetry.TPMS_FL,52000).valid;
        assert Float.isNaN(s.value(WHEEL_RL,52000));
        int[] sharedModes={DriveModes.NORMAL,DriveModes.SPORT,DriveModes.ECO};
        for(int code=1;code<=3;code++){
            s.cluster(1,0,1,code,52600+code);
            close(s.value(MODE,52600+code),code);
            Telemetry.Sample mode=data.sample(Telemetry.DRIVE_MODE,52600+code);
            assert mode.valid;close(mode.value,sharedModes[code-1]);
        }
        for(int code:new int[]{0,4,5,6,7}){
            s.cluster(1,0,1,1,52700+code);
            s.cluster(1,0,1,code,52700+code);
            assert !data.displaySample(Telemetry.DRIVE_MODE,52700+code).valid;
            if(code<=5)close(s.value(MODE,52700+code),code);
            else assert Float.isNaN(s.value(MODE,52700+code));
        }
        s.cluster(1,0,0,1,52900);
        assert Float.isNaN(s.value(MODE,52900))&&!data.sample(Telemetry.DRIVE_MODE,52900).valid;
        s.cluster(1,0,1,2,53000);s.body(1,2,53000);
        assert data.sample(Telemetry.DOOR_DRIVER,53000).value==1;
        assert data.sample(Telemetry.TAIL_LAMP,53000).value==1;
        assert !data.displaySample(Telemetry.TAIL_LAMP,56000).valid;
        assert data.displaySample(Telemetry.DRIVE_MODE,55999).valid;
        assert !data.displaySample(Telemetry.DRIVE_MODE,56000).valid;
        s.trip(1,123456,4095,1023,1,57000);
        assert Float.isNaN(s.value(DTE_RAW,57000))&&Float.isNaN(s.value(AFC_RAW,57000));
        assert !data.sample(Telemetry.ODOMETER,57000).valid;
        data.lgSpeed(67,58000);data.disableLgSpeed();
        assert !data.sample(7,58001).valid&&data.sample(Telemetry.PARK_BRAKE,58001).valid;
        s.indicator(VENT_LEFT,0,58100);
        assert Float.isNaN(s.value(VENT_LEFT,58100));
        s.indicator(VENT_LEFT,1,58101);close(s.value(VENT_LEFT,58101),0);
        s.indicator(HEAT_RIGHT,4,58102);close(s.value(HEAT_RIGHT,58102),3);
        s.indicator(SYNC,1,58103);close(s.value(SYNC,58103),1);
        s.indicator(SYNC,2,58104);close(s.value(SYNC,58104),0);
        s.indicator(SYNC,0,58105);assert Float.isNaN(s.value(SYNC,58105));
        s.indicator(FAN,0,58106);close(s.value(FAN,58106),0);
        s.indicator(FAN,1,58107);close(s.value(FAN,58107),1);
        s.indicator(FAN,15,58108);assert Float.isNaN(s.value(FAN,58108));
        s.indicator(FLOW_REAR_RIGHT,4,58109);assert Float.isNaN(s.value(FLOW_REAR_RIGHT,58109));
        s.indicator(AC,2,58110);assert Float.isNaN(s.value(AC,58110));
        assert Float.isNaN(s.value(HEAT_RIGHT,88102));
        data.clear();s.clear();
        assert Float.isNaN(s.value(ODO_RAW,58001))&&!data.sample(Telemetry.PARK_BRAKE,58001).valid;
        System.out.println("PASS LG economy signals, ADC conversions, invalid states, expiry and selector separation");
    }
}
