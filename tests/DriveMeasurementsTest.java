// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

/** No Activity, renderer, Android clock or visible panel is needed to start a drive. */
public final class DriveMeasurementsTest {
    private static void near(double got,double expected){assert Math.abs(got-expected)<1e-5:got+" vs "+expected;}
    private static final int[] ORDER={DashboardPage.TAXI,DashboardPage.RECORDS,DashboardPage.ECO,
            DashboardPage.GRAPHS,DashboardPage.RETRO,DashboardPage.WARP};
    private static void feed(Telemetry data,DriveMeasurements drive,long now,int speed){
        data.speed(speed,now);
        byte[] fuel={100,0,0,0,0,0};
        for(int n=0;n<20;n++)data.hscanJsn(0xc7,0x76,fuel,now);
        data.hscanJsn(0xc7,0x10,new byte[]{0,(byte)(speed*2),0,0},now);
        drive.tick(now,12);
    }
    private static void economyFloating(){
        Telemetry data=new Telemetry(false);
        DriveMeasurements drive=new DriveMeasurements(data);
        drive.configure(DashboardPage.pinnedMask());
        drive.startTaxi("서울",TaxiMeter.KOREA,-1,12,1000);
        drive.tick(1000,12);
        drive.tick(1200,12);
        assert drive.taxi.elapsedMs()==0;
        // LG has no JSN unit packet or calibrated wheel speed. Start on the first valid speed.
        for(long t=1300;t<=11300;t+=100){
            data.lgSpeed(36,t);
            drive.tick(t,12);
        }
        near(drive.taxi.distanceKm(),.1);
        near(drive.distance.warpKm,.1);
        assert drive.taxi.elapsedMs()==10000;
        data.disableLgSpeed();
        drive.tick(11400,12);
        drive.tick(21400,12);
        data.lgSpeed(36,21500);
        drive.tick(21500,12);
        near(drive.taxi.distanceKm(),.1);
        assert drive.taxi.elapsedMs()==10000;
    }
    public static void main(String[] args){
        DashboardPage.configureSaved(ORDER,0,ORDER.length,DashboardPage.KNOWN);
        economyFloating();
        Telemetry data=new Telemetry(false);
        DriveMeasurements drive=new DriveMeasurements(data);
        drive.configure(DashboardPage.pinnedMask());
        drive.startTaxi("대전",TaxiMeter.JAPAN,-1,12,1000);
        TaxiMeter taxi=drive.taxi;
        DriveStats stats=drive.stats;
        assert taxi.state()==TaxiMeter.HIRED&&taxi.region()==TaxiMeter.JAPAN&&taxi.area().equals("대전");
        drive.tick(1000,12);
        drive.tick(1200,12);
        assert taxi.elapsedMs()==0:"no synthetic standstill before the first speed";
        data.units(new byte[3],1300);
        for(int i=0;i<=100;i++){
            long t=1300+i*100;
            if(i==20)data.rearView(1);
            if(i==50)data.rearView(0);
            feed(data,drive,t,i<=10?0:36);
        }
        assert taxi.slowMs()==1000&&taxi.elapsedMs()==10000;
        near(taxi.distanceKm(),.09);
        near(drive.distance.warpKm,.09);near(drive.distance.vfdKm,.09);
        assert stats.maxSpeed==36;
        assert data.history(7,11300,30000).size()>30;
        EcoReadings.Frame eco=new EcoReadings.Frame();
        data.ecoFrame(eco,11300);near(eco.km,.0895);near(eco.litres,.0128);

        // Returning to the full screen or recreating it keeps the start time and sample endpoints.
        drive.configure(DashboardPage.pinnedMask()|(1<<DashboardPage.OVERVIEW));
        drive.startTaxi("서울",TaxiMeter.KOREA,-1,15,11300);
        drive.tick(11300,12);
        assert taxi==drive.taxi&&taxi.startWall()==1000&&taxi.elapsedMs()==10000;
        assert stats==drive.stats&&stats.maxSpeed==36;
        drive.configure(DashboardPage.pinnedMask());
        feed(data,drive,11400,36);
        assert taxi.elapsedMs()==10100;
        near(drive.distance.warpKm,.091);
        data.ecoFrame(eco,11400);near(eco.km,.0905);

        data.restartSamples();drive.breakInterval();
        data.units(new byte[3],11500);
        feed(data,drive,11500,36);
        near(taxi.distanceKm(),.091);near(drive.distance.vfdKm,.091);
        feed(data,drive,15500,36);
        near(taxi.distanceKm(),.091);near(drive.distance.vfdKm,.091);
        data.ecoFrame(eco,15500);near(eco.km,.0905);
        data.speed(-1,15600);drive.tick(15600,12);
        feed(data,drive,15700,36);
        near(taxi.distanceKm(),.091);near(drive.distance.warpKm,.091);

        data.clear();drive.newDrive(13,20000);
        assert taxi.elapsedMs()==0&&taxi.startWall()==20000&&taxi.region()==TaxiMeter.JAPAN;
        assert drive.stats!=stats&&Float.isNaN(drive.stats.maxSpeed);
        near(drive.distance.vfdKm,0);near(drive.distance.warpKm,0);
        data.ecoFrame(eco,20000);assert !eco.started;
        // HSCAN wheel speeds work even before the cluster reports its units.
        byte[] wheels={0,0,0,0,0,4,0,5}; // rear 32 and 40 km/h
        for(int n=0;n<=10;n++){
            data.hscanJsn(0xc7,0x6e,wheels,20000+100*n);
            drive.tick(20000+100*n,13);
        }
        near(taxi.distanceKm(),.01);near(drive.stats.maxSpeed,36);
        near(drive.distance.vfdKm,.01);near(drive.distance.warpKm,.01);
        drive.tick(22500,13);near(taxi.distanceKm(),.01);
        taxi.stop(23000);
        drive.configure(DashboardPage.pinnedMask());
        drive.startTaxi("서울",TaxiMeter.KOREA,-1,13,23000);
        assert taxi==drive.taxi&&taxi.state()==TaxiMeter.PAID;
        taxi.reset();taxi.cycleAvailability();taxi.cycleAvailability();
        drive.newDrive(14,24000);
        assert taxi.state()==TaxiMeter.OFF_DUTY;
        DashboardPage.configure(ORDER,1<<DashboardPage.TAXI,1);
        drive.configure(DashboardPage.pinnedMask());
        drive.startTaxi("서울",TaxiMeter.KOREA,-1,15,25000);
        assert drive.taxi==null&&drive.stats==null&&!drive.distance.enabled();
        assert data.history(7,25000,30000).size()==0;
        System.out.println("PASS: floating-only drive, idle, camera, handoff, reconnect, ignition and favourites");
    }
}
