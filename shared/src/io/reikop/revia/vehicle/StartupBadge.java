// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

import android.graphics.Canvas;
import android.graphics.Paint;

/** A single horizontal logo on all displays, independent of the system typeface. */
public final class StartupBadge {
    static final float REVEAL=.81f;
    private final Paint veil=new Paint(Paint.ANTI_ALIAS_FLAG);
    public static void mark(Canvas c,float x,float y,float w){
        ReviaBrand.icon(c,x+w*.5f,y+w*.21f,w*.50f,255);
    }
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
        float logoWidth=s*(314+28*in);
        ReviaBrand.draw(c,(width-logoWidth)*.5f,height*.5f,logoWidth,alpha);
    }
}
