// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import com.lge.ivi.IVIMessage;
import com.lge.ivi.IVIMessageManager;
import com.lge.ivi.OnIVIMessageListener;
import com.lge.ivi.eIVIMessage;
import com.lge.ivi.message.*;
import io.reikop.revia.vehicle.LgReadings;
import static io.reikop.revia.vehicle.LgReadings.Field.*;
import io.reikop.revia.vehicle.Telemetry;

/** Optional typed notifications decoded by the installed LG library. No bus access,
 * requests for a frame, or cached default messages. */
final class LgIvi extends OnIVIMessageListener implements LgCarInfo.Extra {
    private final LgCarInfo car;
    private final IVIMessageManager manager;
    // Resolve public integer fields once. The factory libraries can expose different
    // fields on a class with the same binary name, even for the same product.
    private final java.util.Map<Class<?>,java.util.List<Raw>> rawFields=
        new java.util.HashMap<Class<?>,java.util.List<Raw>>();
    private static java.lang.reflect.Field integer(Class<?> type,String... names){
        for(String name:names)try{
            java.lang.reflect.Field f=type.getField(name);
            if(f.getType()==Integer.TYPE&&!java.lang.reflect.Modifier.isStatic(f.getModifiers()))return f;
        }catch(NoSuchFieldException missing){/* try the alternative spelling */}
        catch(SecurityException unavailable){return null;}
        return null;
    }
    private static int read(Object message,java.lang.reflect.Field field){
        if(field!=null)try{return field.getInt(message);}
        catch(IllegalAccessException unavailable){/* skip this field */}
        return -1;
    }
    private static final class Raw {
        final java.lang.reflect.Field source;
        final LgReadings.Field target;
        final int width;
        Raw(java.lang.reflect.Field f,LgReadings.Field t,int bits){source=f;target=t;width=bits;}
    }
    private void bind(Class<?> type,String name,LgReadings.Field target,int width){
        java.lang.reflect.Field source=integer(type,name);
        if(source==null)return;
        java.util.List<Raw> list=rawFields.get(type);
        if(list==null){list=new java.util.ArrayList<Raw>();rawFields.put(type,list);}
        list.add(new Raw(source,target,width));
    }
    private final java.lang.reflect.Field powerState=integer(PeriodicAvnStatus.class,"powerState"),
        door=integer(CanCluPe01.class,"cDriverDoorSwitch","cDRVDRSW"),
        fuel=integer(CanCluPe01.class,"cfCluLowFuelWarning","cfCluLowfuelWarning"),
        modeOn=integer(CanCluPe01.class,"cDrivingModeOn"),eco=integer(CanCluPe01.class,"cCluActiveEcoSw"),
        level=integer(CanCluPe01.class,"cluRheostatLevel","cluRheostatLvl"),
        power=integer(CanCluPe01.class,"cluPowerInfo");
    private void cluster(CanCluPe01 message,long at){
        LgReadings data=car.readings;
        int mode=message.cDrivingModeState;
        // The layout with cDRVDRSW defines 1..4 directly and reserves zero.
        boolean direct=modeOn==null&&door!=null&&"cDRVDRSW".equals(door.getName());
        int enabled=direct?(mode>=1&&mode<=4?1:0):read(message,modeOn);
        data.cluster(read(message,door),read(message,fuel),enabled,mode,at);
        data.indicator(ECO_SWITCH,read(message,eco),at);
        data.indicator(DIMMER,read(message,level),at);
        data.indicator(CLUSTER_POWER,read(message,power),at);
    }
    private boolean reported;
    LgIvi(Context context,LgCarInfo car){
        this.car=car;
        manager=IVIMessageManager.getInstance(context);
        if(manager==null)throw new IllegalStateException("No LG IVI manager");
    }
    private int optional(int[] ids,int count,String message,String type){
        try{
            int id=eIVIMessage.valueOf(message).getID();
            Class<?> cls=Class.forName("com.lge.ivi.message."+type,false,IVIMessage.class.getClassLoader());
            if(!IVIMessage.class.isAssignableFrom(cls))return count;
            if("TmuEventCCanDataEMS1".equals(type)){
                bind(cls,"CrEmsEngSpdRpm",EMS_RPM,16);
                bind(cls,"CrEmsVehSpdKmh",EMS_SPEED,8);
            }else if("TmuEventCCanDataEMS3".equals(type)){
                bind(cls,"CrEmsEngColTempC",EMS_COOLANT,8);
            }else if("TmuEventCCanDataEMS6".equals(type)){
                bind(cls,"CrEmsEngoilTempC",EMS_OIL,8);
            }else if("TmuEventCCanDataEMS2".equals(type)){
                bind(cls,"CrEmsAccPedDepPc",EMS_PEDAL,8);
                bind(cls,"CrEmsIdlTgtSpdRpm",EMS_IDLE,8);
                bind(cls,"CrEmsFueCon_uL",EMS_FUEL,16);
            }else if("TmuEventCCanDataWHL_SPD11".equals(type)){
                bind(cls,"WhlSpdFL",WHL_FL,14);
                bind(cls,"WhlSpdFR",WHL_FR,14);
                bind(cls,"WhlSpdRL",WHL_RL,14);
                bind(cls,"WhlSpdRR",WHL_RR,14);
            }else if("TmuEventCCanDataTPMS11".equals(type)){
                bind(cls,"TpmsWLamp",TYRE_LAMP,2);
            }else if("GwCluP".equals(type)){
                bind(cls,"COdometer",GW_ODO,24);
                bind(cls,"CfCluDisplaySpeed",GW_SPEED,9);
                bind(cls,"CfCluSpeedUnit",GW_UNIT,2);
            }
            if(rawFields.containsKey(cls))ids[count++]=id;
        }catch(IllegalArgumentException missing){/* no enum entry */}
        catch(ClassNotFoundException missing){/* no matching class */}
        catch(LinkageError missing){/* incomplete optional dependency */}
        catch(SecurityException unavailable){/* inaccessible optional class */}
        return count;
    }
    public void open(){
        // Availability of a message family varies between head units.
        String[] names={"PERIODIC_AVN_STATUS","CAN_GW_CHASSIS_PE_1","CAN_GW_IPM_PE_1",
            "CAN_CLU_PE_01","CAN_CLU_P_05","DATC_P_B_01","DATC_P_2","GW_DATC_P_5",
            "DATC_PE_02","DATC_PE_03","DATC_PE_04","DATC_PE_05"};
        int[] ids=new int[names.length+7];
        int count=0;
        for(String name:names){
            try{int id=eIVIMessage.valueOf(name).getID();ids[count++]=id;}
            catch(IllegalArgumentException unavailable){/* optional family */}
        }
        bind(CanCluPe01.class,"cluOutTempC",CLU_OUT,8);
        count=optional(ids,count,"TMU_EVENT_C_CAN_DATA_EMS1","TmuEventCCanDataEMS1");
        count=optional(ids,count,"TMU_EVENT_C_CAN_DATA_EMS3","TmuEventCCanDataEMS3");
        count=optional(ids,count,"TMU_EVENT_C_CAN_DATA_EMS6","TmuEventCCanDataEMS6");
        count=optional(ids,count,"TMU_EVENT_C_CAN_DATA_EMS2","TmuEventCCanDataEMS2");
        count=optional(ids,count,"TMU_EVENT_C_CAN_DATA_WHL_SPD11","TmuEventCCanDataWHL_SPD11");
        count=optional(ids,count,"TMU_EVENT_C_CAN_DATA_TPMS11","TmuEventCCanDataTPMS11");
        count=optional(ids,count,"GW_CLU_P","GwCluP");
        if(count==0)throw new IllegalStateException("No supported LG notifications");
        manager.registerIVIMessageListener(java.util.Arrays.copyOf(ids,count),this);
        car.additional=!rawFields.isEmpty();
    }
    public void close(){manager.unregisterIVIMessageListener(this);}

    @Override public void onIVIMessage(final IVIMessage message){
        if(message==null)return;
        final long at=SystemClock.elapsedRealtime();
        car.main.post(new Runnable(){public void run(){
            if(!car.current(LgIvi.this)||SystemClock.elapsedRealtime()-at>=Telemetry.LG_SPEED_MS)return;
            try{accept(message,at);}
            catch(LinkageError e){if(!reported){reported=true;Log.w("ReviaLG","LG notification type unavailable",e);}}
        }});
    }
    private void accept(IVIMessage message,long at){
        LgReadings data=car.readings;
        if(message instanceof PeriodicAvnStatus){
            PeriodicAvnStatus m=(PeriodicAvnStatus)message;
            if(!car.periodic(m.carIf1,m.carIf2,m.speed,m.illPwm,at))return;
            data.analog(m.battVoltagAd,m.tempSensorAd11,m.tempSensorAd12,at);
            // B0 is a separate raw status code, never an alternate IGN or ACC.
            data.raw(POWER_RAW,read(m,powerState),8,at);
        }else if(car.ignition==1){
            java.util.List<Raw> codes=rawFields.get(message.getClass());
            if(codes!=null)for(Raw code:codes)data.raw(code.target,read(message,code.source),code.width,at);
            if(message instanceof CanGwChassisPe1){
                CanGwChassisPe1 m=(CanGwChassisPe1)message;
                data.chassis(m.cInhibitState,m.cPBrakeStatus,m.avhLamp,m.engStat,at);
                data.batteryStatus(m.batSoc,m.batSnsrError,m.batSnsrState,m.batSnsrInvalid,at);
            }else if(message instanceof CanCluPe01){
                cluster((CanCluPe01)message,at);
            }else if(message instanceof CanGwIpmPe1){
                CanGwIpmPe1 m=(CanGwIpmPe1)message;
                data.body(m.cParkingBrakeSw,m.cTailLampActivity,at);
            }else if(message instanceof DatcPe05){
                DatcPe05 m=(DatcPe05)message;
                data.brake(m.datcParkingBrake,at);
                data.fuel(m.datcLowFuelWarn,at);
                data.indicator(HEAT_LEFT,m.datcDrSeatWarmerDisp,at);
                data.indicator(HEAT_RIGHT,m.datcPsSeatWarmerDisp,at);
                data.indicator(VENT_LEFT,m.datcDrVentSeatDisp,at);
                data.indicator(VENT_RIGHT,m.datcPsVentSeatDisp,at);
                data.indicator(REAR_AUTO,m.datcRearAutoDisp,at);
                data.indicator(REAR_FAN,m.datcRearBlowerDisp,at);
                data.indicator(REAR_DEF,m.datcRrDefLed,at);
                data.indicator(SYNC,m.datcSyncDisp,at);
            }else if(message instanceof CanCluP05){
                CanCluP05 m=(CanCluP05)message;
                data.trip(m.cluTripUnit,m.cluOdometer,m.cluDte,m.cluAfc,m.cluIfc,at);
                data.indicator(DTE_WARN,m.cluDteWarn,at);
            }else if(message instanceof DatcPB01){
                DatcPB01 m=(DatcPB01)message;
                data.wheels(m.cInhibitP,m.cInhibitR,m.cInhibitN,m.cInhibitD,
                    m.cWheelFl,m.cWheelFr,m.cWheelRl,m.cWheelRr,at);
            }else if(message instanceof DatcP2){
                data.ambient(((DatcP2)message).datcAmbientTempC,at);
            }else if(message instanceof GwDatcP5){
                data.ambient(((GwDatcP5)message).datcAmbientTempC,at);
            }else if(message instanceof DatcPe03){
                DatcPe03 m=(DatcPe03)message;
                data.indicator(AC,m.datcAcDisp,at);
                data.indicator(HEAT,m.datcHeatDisp,at);
                data.indicator(AUTO,m.datcAutoDisp,at);
                data.indicator(DUAL,m.datcDualDisp,at);
                data.indicator(RECIRC,m.datcIntakeDisp,at);
                data.indicator(DRIVER_ONLY,m.datcDriverOnlyDisp,at);
                data.indicator(FAN,m.datcMainBlowerDisp,at);
                data.indicator(SUB_FAN,m.datcSubBlowerDisp,at);
                data.indicator(FRONT_DEF,m.datcFrDefLed,at);
                data.indicator(DEFOG,m.datcAdsDisp,at);
                data.indicator(CO2_WARN,m.datcCo2Warning,at);
                data.indicator(AQS,m.datcAqsDisp,at);
                data.indicator(ION,m.datcIonClean,at);
                data.indicator(SMART_VENT,m.datcSmartVentDisp,at);
                data.indicator(FLOW_LEFT,m.datcModeDisp,at);
                data.indicator(FLOW_RIGHT,m.datcPsModeDisp,at);
                data.indicator(TEMP_UNIT,m.datcTempUnit,at);
            }else if(message instanceof DatcPe04){
                DatcPe04 m=(DatcPe04)message;
                data.indicator(AQS_LEVEL,m.datcAqsLevelOut,at);
                data.indicator(PASSENGER_AUTO,m.datcAutoDispPs,at);
                data.indicator(CO2_ON,m.datcCo2OnOffStatus,at);
                data.indicator(FLOW_REAR_LEFT,m.datcRearModeDisp,at);
                data.indicator(FLOW_REAR_RIGHT,m.datcRearPsModeDisp,at);
            }else if(message instanceof DatcPe02){
                DatcPe02 m=(DatcPe02)message;
                data.climate(m.datcDrTempDispC,m.datcPsTempDispC,m.datcRearDrTempDispC,m.datcRearPsTempDispC,at);
            }
        }
    }
}
