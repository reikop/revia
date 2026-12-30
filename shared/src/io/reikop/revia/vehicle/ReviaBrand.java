// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** The same 551 x 112 artwork as the web wordmark, drawn at native resolution on API 17.
 *  Construct the paths once. Calls are confined to the UI thread. */
public final class ReviaBrand {
    private ReviaBrand(){}
    private static final Paint INK=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path LEFT=new Path(),RIGHT=new Path(),ROAD=new Path(),
            LETTERS=new Path(),ACCENT=new Path();
    static {
        LEFT.moveTo(56,4);LEFT.lineTo(0,104);LEFT.lineTo(38,86);LEFT.lineTo(56,41);LEFT.close();
        RIGHT.moveTo(56,4);RIGHT.lineTo(112,104);RIGHT.lineTo(74,86);RIGHT.lineTo(56,41);RIGHT.close();
        ROAD.moveTo(56,53);ROAD.lineTo(54,67);ROAD.lineTo(58,67);ROAD.close();
        ROAD.moveTo(55,75);ROAD.lineTo(57,75);ROAD.lineTo(60,94);ROAD.lineTo(52,94);ROAD.close();
        ROAD.moveTo(55,10);ROAD.lineTo(37,46);ROAD.lineTo(47,29);ROAD.close();
        LETTERS.moveTo(139,90);LETTERS.lineTo(151,20);LETTERS.lineTo(208,20);LETTERS.quadTo(232,20,228,42);
        LETTERS.quadTo(225,58,207,63);LETTERS.lineTo(221,90);LETTERS.lineTo(197,90);LETTERS.lineTo(182,64);
        LETTERS.lineTo(169,64);LETTERS.lineTo(179,50);LETTERS.lineTo(200,50);LETTERS.quadTo(208,50,209,42);
        LETTERS.quadTo(210,35,202,35);LETTERS.lineTo(168,35);LETTERS.lineTo(159,90);LETTERS.close();
        LETTERS.moveTo(240,46);LETTERS.lineTo(302,46);LETTERS.lineTo(293,61);LETTERS.lineTo(258,61);
        LETTERS.lineTo(256,75);LETTERS.lineTo(305,75);LETTERS.lineTo(295,90);LETTERS.lineTo(233,90);LETTERS.close();
        LETTERS.moveTo(328,20);LETTERS.lineTo(351,20);LETTERS.lineTo(365,69);LETTERS.lineTo(398,20);
        LETTERS.lineTo(420,20);LETTERS.lineTo(370,90);LETTERS.lineTo(350,90);LETTERS.close();
        LETTERS.moveTo(434,20);LETTERS.lineTo(454,20);LETTERS.lineTo(442,90);LETTERS.lineTo(422,90);LETTERS.close();
        LETTERS.moveTo(454,90);LETTERS.lineTo(504,20);LETTERS.lineTo(525,20);LETTERS.lineTo(549,90);
        LETTERS.lineTo(526,90);LETTERS.lineTo(510,40);LETTERS.lineTo(493,65);LETTERS.lineTo(510,65);
        LETTERS.lineTo(515,79);LETTERS.lineTo(484,79);LETTERS.lineTo(476,90);LETTERS.close();
        ACCENT.moveTo(245,20);ACCENT.lineTo(317,20);ACCENT.lineTo(307,35);ACCENT.lineTo(242,35);ACCENT.close();
    }
    private static void fill(Canvas canvas,Path path,int rgb,int alpha){
        INK.setColor((alpha<<24)|rgb);
        canvas.drawPath(path,INK);
    }
    private static void symbol(Canvas canvas,int alpha){
        fill(canvas,LEFT,0x03beff,alpha);
        fill(canvas,RIGHT,0x185aff,alpha);
        fill(canvas,ROAD,0xffffff,alpha);
    }
    public static void icon(Canvas canvas,float cx,float cy,float size,int alpha){
        canvas.save();
        canvas.translate(cx-size*.5f,cy-size*.48f);
        canvas.scale(size/112f,size/112f);
        symbol(canvas,alpha);
        canvas.restore();
    }
    /** Left edge, vertical centre, and total width of the horizontal signature. */
    public static void draw(Canvas canvas,float left,float centerY,float width,int alpha){
        float scale=width/551f;
        canvas.save();
        canvas.translate(left,centerY-56*scale);
        canvas.scale(scale,scale);
        symbol(canvas,alpha);
        fill(canvas,LETTERS,0xf3f9ff,alpha);
        fill(canvas,ACCENT,0x26c4ff,alpha);
        canvas.restore();
    }
}
