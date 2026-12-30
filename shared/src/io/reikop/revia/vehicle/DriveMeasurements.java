// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

/** One drive shared by the floating service and the dashboard, independent of either window.
 * Main thread only. The input is also used by the receiver threads under Telemetry's lock. */
final class DriveMeasurements {
    private static final int BOOST_PAGES=(1<<DashboardPage.RECORDS)|(1<<DashboardPage.RACE)|(1<<DashboardPage.F1)
            |(1<<DashboardPage.RETRO)|(1<<DashboardPage.WARP);
    private final Telemetry data;
    private int pages;
    private boolean learnGears,trackBoost;
    private long taxiAt=-1;
    DriveStats stats;
    TaxiMeter taxi;
    final Distance distance=new Distance();

    DriveMeasurements(Telemetry data){this.data=data;}

    boolean uses(int id){return (pages&(1<<id))!=0;}
    void configure(int next){
        pages=next;
        data.recording(uses(DashboardPage.GRAPHS),uses(DashboardPage.GCIRCLE),uses(DashboardPage.ECO));
        learnGears=uses(DashboardPage.LAMBDA)||uses(DashboardPage.TACHO);
        trackBoost=(pages&BOOST_PAGES)!=0;
        if(!learnGears&&!trackBoost)stats=null;
        else{
            if(stats==null)stats=new DriveStats();
            stats.collect(uses(DashboardPage.RECORDS),uses(DashboardPage.RACE),uses(DashboardPage.F1));
        }
        if(!uses(DashboardPage.TAXI)){taxi=null;taxiAt=-1;}
        distance.configure(uses(DashboardPage.RETRO),uses(DashboardPage.WARP));
    }

    /** Restore the saved table before the first fare. Reattaching must never undo payment or reset. */
    void startTaxi(String area,int region,int zone,int hour,long wall){
        if(!uses(DashboardPage.TAXI)||taxi!=null)return;
        taxi=new TaxiMeter();
        taxi.setArea(area);
        taxi.setRegion(region);
        taxi.place(zone,zone<0?null:TaxiZones.tariff(zone));
        taxi.startOnLaunch(hour,wall);
    }

    void breakInterval(){
        taxiAt=-1;
        distance.at=-1;
    }
    /** Only a confirmed new ignition starts another drive. A reconnect just breaks the sample interval. */
    void newDrive(int hour,long wall){
        stats=null;
        distance.clear();
        taxiAt=-1;
        if(taxi!=null&&taxi.state()==TaxiMeter.HIRED)taxi.start(hour,wall);
        configure(pages);
    }

    // Rear wheels report even at rest. The cluster only sends changes, and Telemetry
    // validates the unit and lifetime before allowing it as a fallback.
    float taxiSpeed(long now){
        Telemetry.Sample left=data.sample(5,now),right=data.sample(6,now);
        if(fresh(left)&&fresh(right))return (left.value+right.value)/2;
        Telemetry.Sample speed=data.sample(7,now);
        return speed.valid?speed.value:Float.NaN;
    }
    /** True when the previous receipt should close on a new departure. */
    boolean tick(long now,int hour){
        boolean motion=stats!=null&&(learnGears||stats.needsAcceleration());
        float boost=trackBoost?value(data.sample(Telemetry.BOOST,now)):Float.NaN;
        if(stats!=null&&!motion)stats.peaks(now,Float.NaN,boost);
        if(taxi==null&&!distance.enabled()&&!motion)return false;

        Telemetry.Sample left=data.sample(5,now),right=data.sample(6,now),cluster=data.sample(7,now);
        boolean wheels=fresh(left)&&fresh(right);
        float speed=wheels?(left.value+right.value)/2:cluster.valid?cluster.value:Float.NaN;
        boolean started=false;
        if(taxi!=null){
            started=taxi.autoStart(speed,hour);
            if(!started&&taxiAt>=0)taxi.update(speed,now-taxiAt,hour);
            taxiAt=Float.isNaN(speed)?-1:now;
        }
        // Keep the cluster scale for the gauges. Wheel speed can arrive before the first unit packet.
        if(distance.enabled())distance.advance(cluster.valid?cluster.value:speed,now);
        if(motion){
            long at=now-(wheels?Math.max(left.ageMs,right.ageMs):cluster.ageMs);
            feedStats(now,wheels||fresh(cluster)?speed:Float.NaN,at,boost);
        }
        return started;
    }

    private static boolean fresh(Telemetry.Sample s){return s.valid&&s.ageMs<=1000;}
    private static float value(Telemetry.Sample s){return fresh(s)?s.value:Float.NaN;}
    private void feedStats(long now,float speed,long at,float boost){
        float rpm=learnGears||stats.needsRpm()?value(data.sample(0,now)):Float.NaN;
        if(stats.needsAcceleration()){
            Telemetry.Sample lat=data.sample(11,now),lon=data.sample(12,now);
            float coolant=stats.needsCooling()?value(data.sample(2,now)):Float.NaN;
            float pedal=stats.needsPedal()?value(data.sample(9,now)):Float.NaN;
            stats.update(now,speed,at,rpm,boost,value(lat),value(lon),now-lon.ageMs,coolant,pedal);
        }else stats.peaks(now,speed,boost);
        if(learnGears){Telemetry.Sample g=data.sample(8,now);stats.gear(now,g.valid?g.value:Float.NaN,rpm,speed);}
    }

    /** VFD and Warp have slightly different two-second gap rules. */
    static final class Distance {
        private boolean retro,warp;
        private long at=-1;
        float vfdKm,warpKm;
        boolean enabled(){return retro||warp;}
        void clear(){at=-1;vfdKm=warpKm=0;}
        void configure(boolean vfd,boolean space){
            if(retro!=vfd||warp!=space)at=-1;
            retro=vfd;warp=space;
            if(!retro)vfdKm=0;
            if(!warp)warpKm=0;
        }
        void advance(float speed,long now){
            if(Float.isNaN(speed)||Float.isInfinite(speed)||speed<0){at=-1;return;}
            long dt=now-at;
            if(at>=0&&dt>0){
                if(retro&&dt<2000)vfdKm+=speed*dt/3600000f;
                if(warp&&dt<=2000)warpKm+=speed*(dt/1000f)/3600;
            }
            at=now;
        }
    }
}
