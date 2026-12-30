// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;
import io.reikop.revia.vehicle.ReviaBrand;
import io.reikop.revia.dashboard.CommonSignals;
import java.util.Locale;
import static io.reikop.revia.common.CommonActivity.text;

/** Read-only foreground instrument. Rendered in the head unit's 800x480 coordinate space. */
final class GpsPanel extends View {
    static final int BG=0xff06101c;
    private static final int INK=0xffeff8ff,SOFT=0xffa4bfd6,ICE=0xff4adaff,LINE=0xff213950;
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arc=new RectF(60,101,372,413);
    private final GpsTrip trip;
    String label,code,status="";
    SignalReader reader;
    GpsPanel(Context context,GpsTrip data,String vehicle,String model){
        super(context);
        trip=data;label=vehicle;code=model;
    }
    private void draw(Canvas c,String value,float x,float y,int size,int color,Paint.Align align,boolean bold,float max){
        pen.setStyle(Paint.Style.FILL);pen.setTextAlign(align);
        pen.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        pen.setColor(color);pen.setTextSize(size);
        float width=pen.measureText(value);
        if(width>max)pen.setTextSize(size*max/width);
        c.drawText(value,x,y,pen);
    }
    private void line(Canvas c,float x1,float y1,float x2,float y2,float width,int color){
        pen.setColor(color);pen.setStrokeWidth(width);c.drawLine(x1,y1,x2,y2,pen);
    }
    private void metric(Canvas c,int y,String title,String value,String unit){
        draw(c,title,456,y,18,SOFT,Paint.Align.LEFT,false,235);
        draw(c,value,689,y+45,40,INK,Paint.Align.RIGHT,true,216);
        draw(c,unit,700,y+43,18,ICE,Paint.Align.LEFT,false,70);
    }
    private static String duration(long ms){
        return String.format(Locale.US,"%02d:%02d:%02d",ms/3600000,ms/60000%60,ms/1000%60);
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        long now=SystemClock.elapsedRealtime();
        boolean live=trip.fresh(now);
        float kmh=trip.kmh(now),heading=trip.bearing(now);
        String speed=live?String.valueOf(Math.round(kmh)):"—";
        String info=live?text("GPS 수신 중","GPS live"):status;
        String distance=trip.elapsed()>0?String.format(Locale.US,"%.2f",trip.km()):"—";
        String average=trip.elapsed()>0?String.format(Locale.US,"%.1f",trip.average()):"—";
        String time=duration(trip.elapsed());
        CommonSignals.Reading engine=reader==null?null:reader.snapshot(now);
        String rpm=engine==null?"—":String.valueOf(Math.round(engine.rpm));
        String temp=engine==null?"—":String.format(Locale.US,"%.1f",engine.coolant);
        String volts=engine==null?"—":String.format(Locale.US,"%.1f",engine.volts);
        String state=reader==null?"":reader.unavailable()?text("수신 서비스 없음","Feed unavailable"):
            engine==null?text("신호 확인 중","Checking stream"):text("시험 추정값","Estimate");
        String description=label+"  "+info+"  "+speed+" km/h  "+(reader==null?
            distance+" km  "+average+" km/h  "+time:state+"  "+rpm+" rpm  "+temp+" °C  "+volts+" V");
        if(!description.equals(getContentDescription()))setContentDescription(description);
        c.drawColor(BG);
        float scale=Math.min(getWidth()/800f,getHeight()/420f);
        c.save();
        c.translate((getWidth()-800*scale)*.5f,(getHeight()-420*scale)*.5f);
        c.scale(scale,scale);
        ReviaBrand.draw(c,26,36,137,255);
        draw(c,label,189,43,22,INK,Paint.Align.LEFT,true,278);
        draw(c,code,774,43,18,SOFT,Paint.Align.RIGHT,false,292);
        line(c,26,70,774,70,1,LINE);
        pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(11);
        pen.setColor(LINE);c.drawArc(arc,145,250,false,pen);
        if(live){
            pen.setColor(ICE);c.drawArc(arc,145,250*Math.min(1,kmh/240),false,pen);
        }
        for(int i=0;i<=48;i++){
            double a=Math.toRadians(145+250*i/48.);
            float dx=(float)Math.cos(a),dy=(float)Math.sin(a);
            int r=i%8==0?132:139;
            line(c,216+dx*145,257+dy*145,216+dx*r,257+dy*r,i%8==0?2:1,
                live&&i*5<=kmh?ICE:0xff53728d);
            if(i%8==0)draw(c,Integer.toString(i*5),216+dx*112,263+dy*112,16,SOFT,Paint.Align.CENTER,false,40);
        }
        draw(c,speed,216,281,99,live?INK:SOFT,Paint.Align.CENTER,true,173);
        draw(c,"GPS   km/h",216,313,20,ICE,Paint.Align.CENTER,true,160);
        draw(c,info,216,365,20,live?ICE:0xffffc067,Paint.Align.CENTER,false,270);
        draw(c,Float.isNaN(heading)?"":text("진행 방향  ","Course  ")+Math.round(heading)%360+"°",
            216,397,18,SOFT,Paint.Align.CENTER,false,228);
        line(c,420,94,420,395,1,LINE);
        line(c,456,192,771,192,1,LINE);
        line(c,456,294,771,294,1,LINE);
        if(reader!=null){
            metric(c,125,text("엔진 회전수","Engine speed"),rpm,"rpm");
            draw(c,state,771,125,17,0xffffc067,Paint.Align.RIGHT,false,165);
            metric(c,227,text("냉각수 온도 · 시험","Coolant · Test"),temp,"°C");
            metric(c,330,text("전압 · 시험","Voltage · Test"),volts,"V");
        }else{
            metric(c,125,text("구간 거리","Trip distance"),distance,"km");
            metric(c,227,text("평균 속도","Average speed"),average,"km/h");
            draw(c,text("GPS 측정 시간","GPS sample time"),456,330,18,SOFT,Paint.Align.LEFT,false,232);
            draw(c,time,763,378,42,INK,Paint.Align.RIGHT,true,305);
        }
        c.restore();
    }
}
