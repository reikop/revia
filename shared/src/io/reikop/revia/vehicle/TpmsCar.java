// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

import android.graphics.Canvas;
import android.graphics.Paint;

/** Position reference only. No illustration or dimensions of a particular vehicle. */
final class TpmsCar {
    private static final Paint INK=new Paint(Paint.ANTI_ALIAS_FLAG);
    private TpmsCar(){}
    static void draw(Canvas c,float cx,float top,float height){
        if(height<=0)return;
        c.save();c.translate(cx,top);c.scale(height*.01f,height*.01f);
        INK.setColor(0xff7d97ac);INK.setStrokeWidth(4);
        c.drawLine(0,16,0,84,INK);
        for(int y=16;y<=84;y+=68){
            c.drawLine(-18,y,18,y,INK);
            INK.setColor(0xffd3e2ec);
            c.drawRect(-24,y-14,-13,y+14,INK);c.drawRect(13,y-14,24,y+14,INK);
            INK.setColor(0xff7d97ac);
        }
        INK.setColor(0xff36f6cd);c.drawLine(-7,9,0,2,INK);c.drawLine(0,2,7,9,INK);
        c.restore();
    }
}
