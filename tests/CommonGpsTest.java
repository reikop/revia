// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

public final class CommonGpsTest {
    public static final class Direct {public static float getCarSpeed(){return 59.5f;}}
    public static final class Managed {
        static int calls;
        public static Managed getInstance(Object context){return context==null?null:new Managed();}
        public int getCarSpeed(){calls++;return 35;}
    }
    public static final class Invalid {public static int getCarSpeed(){return 65535;}}
    public static final class Unsupported {public static String getCarSpeed(){throw new AssertionError();}}
    public static void main(String[] args)throws Exception{
        GpsTrip t=new GpsTrip();
        assert Double.isNaN(t.average())&&Float.isNaN(t.kmh(0));
        assert !t.add(5000,1500,20,3,90)&&!t.add(5000,5001,1,3,90);
        assert t.add(5000,5000,10,3,90)&&t.kmh(5000)==36&&t.bearing(5000)==90;
        assert !t.add(5000,5000,100,3,0);
        assert t.add(6000,6000,20,3,45);
        assert t.elapsed()==1000&&Math.abs(t.km()-.015)<1e-7&&Math.abs(t.average()-54)<1e-7;
        assert !t.add(6500,6500,20,36,0)&&!t.fresh(6500);
        assert !t.add(6600,6350,10,2,0);
        assert !t.add(6750,6750,Float.NaN,2,0);
        assert !t.add(6800,6800,111,2,0);
        assert t.add(7000,7000,0,2,45)&&Float.isNaN(t.bearing(7000));
        assert t.elapsed()==1000&&t.fresh(10499)&&!t.fresh(10500);
        assert t.add(10500,10500,1,4,90)&&t.elapsed()==1000;
        t.pause();
        assert t.add(11000,11000,2,4,360)&&Float.isNaN(t.bearing(11000))&&t.elapsed()==1000;
        t.reset();
        assert t.km()==0&&t.elapsed()==0&&!t.fresh(11000);
        assert SpeedProbe.sample(Direct.class,Object.class,null)==59.5;
        assert SpeedProbe.sample(Managed.class,Object.class,null)==null;
        assert SpeedProbe.sample(Managed.class,Object.class,new Object())==35&&Managed.calls==1;
        assert SpeedProbe.sample(Invalid.class,Object.class,null)==null;
        assert SpeedProbe.sample(Unsupported.class,Object.class,null)==null;
        assert SpeedProbe.read(Object.class,new Object())==null;
        assert Models.find(null)<0&&Models.find("koecn")<0;
        assert Models.ROWS[Models.find("jfds.s5alc.kr")][0].equals("기아 K5");
        for(int i=0;i<Models.ROWS.length;i++)assert Models.find(Models.ROWS[i][2])==i;
    }
}
