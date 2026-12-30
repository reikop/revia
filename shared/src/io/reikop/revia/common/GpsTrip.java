// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

/** Foreground speed samples only. No coordinates. Never bridge an outage or a pause. */
final class GpsTrip {
    static final long FRESH=3500;
    private long at=-1,latest=-1;
    private double metres;
    private long covered;
    private float speed=Float.NaN, direction=Float.NaN;
    boolean fresh(long now){return at>=0&&now>=at&&now-at<FRESH;}
    float kmh(long now){return fresh(now)?speed*3.6f:Float.NaN;}
    float bearing(long now){return fresh(now)?direction:Float.NaN;}
    double km(){return metres/1000.;}
    long elapsed(){return covered;}
    double average(){return covered==0?Double.NaN:metres*3600./covered;}
    void pause(){at=-1;speed=direction=Float.NaN;}
    void reset(){pause();metres=0;covered=0;}

    boolean add(long now,long timestamp,float mps,float accuracy,float bearing){
        if(timestamp<0||timestamp>now||now-timestamp>=FRESH||timestamp<=latest)return false;
        latest=timestamp;
        if(!(accuracy>0&&accuracy<=35&&mps>=0&&mps<=110)){pause();return false;}
        if(fresh(timestamp)){
            long dt=timestamp-at;
            metres+=(speed+mps)*.0005*dt;
            covered+=dt;
        }
        speed=mps;
        at=timestamp;
        direction=mps>=1.5f&&bearing>=0&&bearing<360?bearing:Float.NaN;
        return true;
    }
}
