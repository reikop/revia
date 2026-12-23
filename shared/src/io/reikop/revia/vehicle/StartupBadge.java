// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package io.reikop.revia.vehicle;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** REVIA's navigation symbol in a 100-unit square. No bitmap allocation during startup. */
public final class StartupBadge {
    static final float REVEAL=.81f;
    private static final Path LEFT=new Path(),RIGHT=new Path(),ROAD=new Path();
    private static final Paint INK=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint veil=new Paint(Paint.ANTI_ALIAS_FLAG);
    static {
        LEFT.moveTo(50,4);LEFT.lineTo(0,93);LEFT.lineTo(34,77);LEFT.lineTo(50,37);LEFT.close();
        RIGHT.moveTo(50,4);RIGHT.lineTo(100,93);RIGHT.lineTo(66,77);RIGHT.lineTo(50,37);RIGHT.close();
        ROAD.moveTo(50,47);ROAD.lineTo(48,60);ROAD.lineTo(52,60);ROAD.close();
        ROAD.moveTo(49,67);ROAD.lineTo(51,67);ROAD.lineTo(54,84);ROAD.lineTo(46,84);ROAD.close();
        ROAD.moveTo(49,9);ROAD.lineTo(33,40);ROAD.lineTo(42,25);ROAD.close();
    }
    private static void symbol(Canvas c,float cx,float cy,float size,int alpha){
        c.save();c.translate(cx-size*.5f,cy-size*.48f);c.scale(size*.01f,size*.01f);
        INK.setColor(0xff03beff);INK.setAlpha(alpha);c.drawPath(LEFT,INK);
        INK.setColor(0xff185aff);INK.setAlpha(alpha);c.drawPath(RIGHT,INK);
        INK.setColor(0xffffffff);INK.setAlpha(alpha);c.drawPath(ROAD,INK);c.restore();
    }
    public static void mark(Canvas c,float x,float y,float w){
        symbol(c,x+w*.5f,y+w*.21f,w*.50f,255);
    }
    void emblem(Canvas c){symbol(c,400,194,158,255);}
    private static float smooth(float t){
        t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);
    }
    void draw(Canvas c,int width,int height,float t){
        if(t>=1||width<=0||height<=0)return;
        float fade=1-smooth((t-REVEAL)/(1-REVEAL)),in=smooth(t/.36f);
        veil.setColor(0xff020310);veil.setAlpha(Math.round(255*fade));
        c.drawRect(0,0,width,height,veil);
        float s=Math.min(width/800f,height/480f);
        int alpha=Math.round(255*in*fade);
        symbol(c,width*.5f,height*.5f-31*s,s*(105+17*in),alpha);
        veil.setColor(0xfff5faff);veil.setAlpha(alpha);
        veil.setTextSize(34*s);veil.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        c.drawText("REVIA",(width-veil.measureText("REVIA"))*.5f,height*.5f+84*s,veil);
    }
}
