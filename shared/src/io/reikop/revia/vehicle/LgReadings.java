// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

import java.util.Arrays;

/** Validated LG observations, owned by the main thread. Only signals with matching
 * semantics are copied to the shared dashboard. Raw diagnostic values stay local. */
public final class LgReadings {
    public enum Field {
        SELECTOR, PARK, DOOR, LOW_FUEL, DRIVER_DOOR, AUTO_HOLD, MODE, TAIL, AUTO_LIGHT,
        VOLTAGE, SENSOR1, SENSOR2, PWM, AMBIENT, DRIVER_SET, PASSENGER_SET, REAR_L, REAR_R,
        BAT_ADC, TEMP_ADC1, TEMP_ADC2, SOC_RAW, ODO_RAW, DTE_RAW, AFC_RAW, IFC_RAW,
        WHEEL_FL, WHEEL_FR, WHEEL_RL, WHEEL_RR, TRIP_UNIT, ENGINE_RAW,
        DTE_WARN, ECO_SWITCH, DIMMER, CLUSTER_POWER, TEMP_UNIT, AC, HEAT, AUTO, DUAL,
        RECIRC, DRIVER_ONLY, SYNC, REAR_AUTO, FAN, SUB_FAN, REAR_FAN, PASSENGER_AUTO,
        FRONT_DEF, REAR_DEF, DEFOG, SMART_VENT, HEAT_LEFT, HEAT_RIGHT, VENT_LEFT, VENT_RIGHT,
        FLOW_LEFT, FLOW_RIGHT, FLOW_REAR_LEFT, FLOW_REAR_RIGHT, CO2_WARN, CO2_ON, AQS, AQS_LEVEL, ION,
        EMS_RPM, EMS_COOLANT, EMS_OIL, EMS_PEDAL, EMS_SPEED, EMS_IDLE, EMS_FUEL, CLU_OUT,
        WHL_FL, WHL_FR, WHL_RL, WHL_RR, TYRE_LAMP, GW_ODO, GW_SPEED, GW_UNIT,
        POWER_RAW, LIGHT_SENSOR, BAT_ERROR, BAT_STATE, BAT_INVALID
    }
    private final float[] readings=new float[Field.values().length];
    private final long[] received=new long[readings.length];
    private final Telemetry data;
    private long selectorAt=-1,brakeAt=-1;
    private int p=-1,r=-1;
    public LgReadings(Telemetry data){this.data=data;clear();}
    public void clear(){
        Arrays.fill(readings,Float.NaN);
        selectorAt=brakeAt=-1;
        p=r=-1;
    }
    private void put(Field f,float v,long at){
        readings[f.ordinal()]=v;
        received[f.ordinal()]=at;
    }
    public float value(Field f,long now){
        long age=now-received[f.ordinal()];
        long limit;
        switch(f){
            case POWER_RAW:case VOLTAGE:case SENSOR1:case SENSOR2:case PWM:case BAT_ADC:case TEMP_ADC1:case TEMP_ADC2:
                limit=Telemetry.LG_SPEED_MS;break;
            case AMBIENT:case DRIVER_SET:case PASSENGER_SET:case REAR_L:case REAR_R:
            case ODO_RAW:case DTE_RAW:case AFC_RAW:case IFC_RAW:case TRIP_UNIT:case DTE_WARN:
            case TEMP_UNIT:case AC:case HEAT:case AUTO:case DUAL:case RECIRC:case DRIVER_ONLY:
            case SYNC:case REAR_AUTO:case FAN:case SUB_FAN:case REAR_FAN:case PASSENGER_AUTO:
            case FRONT_DEF:case REAR_DEF:case DEFOG:case SMART_VENT:case HEAT_LEFT:case HEAT_RIGHT:
            case VENT_LEFT:case VENT_RIGHT:case FLOW_LEFT:case FLOW_RIGHT:case FLOW_REAR_LEFT:
            case FLOW_REAR_RIGHT:case CO2_WARN:case CO2_ON:case AQS:case AQS_LEVEL:case ION:
                limit=30000;break;
            case SELECTOR:case PARK:case LOW_FUEL:case DOOR:case AUTO_LIGHT:case LIGHT_SENSOR:limit=11000;break;
            default:limit=3000;
        }
        return age>=0&&age<limit?readings[f.ordinal()]:Float.NaN;
    }
    private static float bounded(int v,int upper){return v>=0&&v<upper?v:Float.NaN;}
    private static float adc(int v){return v>0&&v<4095?v:Float.NaN;}
    // The economy MICOM converts a 12-bit ADC with a 3.3 V reference. Its two
    // temperature channels have no confirmed physical location in the car.
    public static float battery(int raw){return (float)(adc(raw)*(3.3/4096)*6+0.05);}
    public static float sensor(int raw){
        double volts=adc(raw)*(3.3/4096);
        double c=Math.sqrt(2196200+(1.8639-volts)*1000000/3.88)-1481.96;
        return c>=-55&&c<=150?(float)c:Float.NaN;
    }
    public void analog(int batt,int t1,int t2,long at){
        put(Field.BAT_ADC,adc(batt),at);put(Field.TEMP_ADC1,adc(t1),at);put(Field.TEMP_ADC2,adc(t2),at);
        float volts=battery(batt);
        put(Field.VOLTAGE,volts,at);
        put(Field.SENSOR1,sensor(t1),at);put(Field.SENSOR2,sensor(t2),at);
        data.lgValue(Telemetry.BAT_VOLTAGE,volts,at);
    }
    public void pwm(int level,long at){put(Field.PWM,bounded(level,256),at);}
    public void ambient(int raw,long at){
        // DATC_P_2 and GW_DATC_P_5 use the same scale. 0/1, 254 and 255 are not temperatures.
        float c=raw>=2&&raw<=253?raw*0.5f-41f:Float.NaN;
        put(Field.AMBIENT,c,at);data.lgValue(Telemetry.AMBIENT,c,at);
    }
    private static float setting(int raw){return raw>=2&&raw<=52?14f+raw*0.5f:Float.NaN;}
    public void climate(int driver,int passenger,int rearL,int rearR,long at){
        put(Field.DRIVER_SET,setting(driver),at);put(Field.PASSENGER_SET,setting(passenger),at);
        put(Field.REAR_L,setting(rearL),at);put(Field.REAR_R,setting(rearR),at);
    }
    /** Display codes from the LG cluster and climate enums. Keep "off", level zero,
     * initial and reserved codes distinct. No control requests are sent. */
    public void indicator(Field field,int raw,long at){
        float v;
        switch(field){
            case ECO_SWITCH:v=raw==1||raw==2?raw-1:Float.NaN;break;
            case DIMMER:v=raw>0&&raw<21?raw:Float.NaN;break;
            case HEAT_LEFT:case HEAT_RIGHT:case VENT_LEFT:case VENT_RIGHT:
                v=raw>=1&&raw<=4?raw-1:Float.NaN;break;
            case SYNC:v=raw==1?1:raw==2?0:Float.NaN;break;
            case FAN:case SUB_FAN:case REAR_FAN:v=bounded(raw,10);break;
            case FLOW_LEFT:case FLOW_RIGHT:v=bounded(raw,11);break;
            case FLOW_REAR_LEFT:case FLOW_REAR_RIGHT:v=bounded(raw,4);break;
            case SMART_VENT:case ION:v=bounded(raw,3);break;
            case AQS_LEVEL:v=bounded(raw,6);break;
            case AC:case HEAT:case AUTO:case DUAL:case RECIRC:case DRIVER_ONLY:case REAR_AUTO:
            case PASSENGER_AUTO:case FRONT_DEF:case REAR_DEF:case DEFOG:case CO2_ON:case CO2_WARN:
            case TEMP_UNIT:case AQS:case DTE_WARN:case CLUSTER_POWER:v=bounded(raw,2);break;
            default:throw new IllegalArgumentException(field.name());
        }
        put(field,v,at);
    }
    /** Unscaled, local diagnostics only. Exclude all-ones codes until validated in a car. */
    public void raw(Field field,int value,int bits,long at){
        if(bits<1||bits>24)throw new IllegalArgumentException("raw field width");
        put(field,bounded(value,(1<<bits)-1),at);
    }
    public void fuel(int warning,long at){
        if(warning!=0&&warning!=1)return;
        put(Field.LOW_FUEL,warning,at);data.lgFuel(warning==1,at);
    }
    public void brake(int held,long at){
        if(held!=0&&held!=1)return;
        brakeAt=at;
        parking(held,at);
    }
    private void parking(int held,long at){
        float v=bounded(held,2);
        put(Field.PARK,v,at);data.lgValue(Telemetry.PARK_BRAKE,v,at);
    }
    private void selector(int position,long at){
        put(Field.SELECTOR,bounded(position,10),at);
        // Keep the extra LG selector labels local. DS is a drive selection.
        data.lgValue(Telemetry.GEAR_SELECTOR,position==8?3:bounded(position,5),at);
    }
    public void switches(int park,int reverse,int parking,int door,int fuel,int day,int sensorPresent,long at){
        boolean changed=p!=park||r!=reverse;
        p=park;r=reverse;
        if(changed||selectorAt<0||at-selectorAt>=3000){
            selectorAt=-1;
            selector(park==1&&reverse==0?0:reverse==1&&park==0?1:-1,at);
        }
        if(brakeAt<0||at-brakeAt>=3000)parking(parking,at);
        put(Field.DOOR,bounded(door,2),at);
        put(Field.LIGHT_SENSOR,bounded(sensorPresent,2),at);
        put(Field.AUTO_LIGHT,sensorPresent==1?bounded(day,2):Float.NaN,at);
        fuel(fuel,at);
    }
    /** The three two-bit flags and SOC all come from one chassis notification.
     * A bad or missing flag must suppress SOC even if the last frame was valid. */
    public void batteryStatus(int soc,int error,int state,int invalid,long at){
        raw(Field.BAT_ERROR,error,2,at);
        raw(Field.BAT_STATE,state,2,at);
        raw(Field.BAT_INVALID,invalid,2,at);
        put(Field.SOC_RAW,error==0&&state==0&&invalid==0?bounded(soc,255):Float.NaN,at);
    }
    public void chassis(int inhibit,int parking,int hold,int engine,long at){
        // LG selector codes, unrelated to the N-mode EMS gear number.
        int sel;
        switch(inhibit){
            case 0:sel=0;break; // P
            case 7:sel=1;break; // R
            case 6:sel=2;break; // N
            case 5:sel=3;break; // D
            case 8:sel=4;break; // manual
            case 1:case 2:case 3:sel=inhibit+4;break; // L, 2, 3
            case 4:sel=8;break; // DS
            case 12:sel=9;break; // paddle
            default:sel=-1;
        }
        selectorAt=at;
        selector(sel,at);
        if(parking==1||parking==2)brake(parking-1,at);
        put(Field.AUTO_HOLD,bounded(hold,4),at);
        put(Field.ENGINE_RAW,bounded(engine,7),at);
    }
    public void cluster(int door,int low,int modeOn,int mode,long at){
        float v=bounded(door,2);
        put(Field.DRIVER_DOOR,v,at);data.lgValue(Telemetry.DOOR_DRIVER,v,at);
        fuel(low,at);
        put(Field.MODE,modeOn==1?bounded(mode,6):Float.NaN,at);
        data.lgDriveMode(modeOn==1?mode:-1,at);
    }
    public void body(int parking,int tail,long at){
        brake(parking,at);
        float v=tail==1||tail==2?tail-1:Float.NaN;
        put(Field.TAIL,v,at);data.lgValue(Telemetry.TAIL_LAMP,v,at);
    }
    public void trip(int units,int odo,int dte,int average,int instant,long at){
        put(Field.TRIP_UNIT,bounded(units,2),at);
        put(Field.ODO_RAW,bounded(odo,0xffffff),at);put(Field.DTE_RAW,bounded(dte,4095),at);
        put(Field.AFC_RAW,bounded(average,1023),at);put(Field.IFC_RAW,bounded(instant,1023),at);
    }
    public void wheels(int park,int reverse,int neutral,int drive,int fl,int fr,int rl,int rr,long at){
        if(park+reverse+neutral+drive==1&&(park|reverse|neutral|drive)==1){
            selectorAt=at;
            selector(park==1?0:reverse==1?1:neutral==1?2:3,at);
        }
        put(Field.WHEEL_FL,bounded(fl,4095),at);put(Field.WHEEL_FR,bounded(fr,4095),at);
        put(Field.WHEEL_RL,bounded(rl,4095),at);put(Field.WHEEL_RR,bounded(rr,4095),at);
    }
}
