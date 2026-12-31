// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

import android.content.Context;
import android.graphics.Typeface;
import io.reikop.revia.i18n.UiText;
import java.util.ArrayList;

/** Dashboard-local fonts on LG. Only the names in the bundled catalog may be loaded. */
public final class DashboardFonts {
    private static final String SELECTED="dashboard_font";
    private static boolean loaded;
    private DashboardFonts(){}
    static boolean local(){return "koecn".equals(android.os.Build.PRODUCT);}

    private static String saved(Context c){
        return c.getSharedPreferences(FontManager.PREFS,0).getString(SELECTED,"");
    }
    static FontManager.Snapshot scan(Context c){
        ArrayList<FontManager.Entry> entries=new ArrayList<FontManager.Entry>();
        String key=saved(c);
        int current=0;
        entries.add(new FontManager.Entry(SystemFonts.stock(null),null,UiText.t("기본 글꼴"),
            UiText.t("계기판에만 적용"),Typeface.DEFAULT,Typeface.DEFAULT_BOLD,true));
        for(BundledFonts.Font b:BundledFonts.FONTS){
            if(b.regular.equals(key))current=entries.size();
            entries.add(new FontManager.Entry(null,b,UiText.t(b.name),FontManager.bundledDetail(b,false),null,null,true));
        }
        return new FontManager.Snapshot(entries,current,entries.get(current).name,false,false,-1);
    }
    public static synchronized Typeface load(Context c){
        if(!loaded&&local()){
            loaded=true;
            String key=saved(c);
            for(BundledFonts.Font b:BundledFonts.FONTS)if(b.regular.equals(key)){
                try{select(c,b,false);}
                catch(RuntimeException e){android.util.Log.w("VehicleDash","Dashboard font unavailable",e);}
                break;
            }
        }
        return ThemedPaint.normal;
    }
    static synchronized void select(Context c,BundledFonts.Font font,boolean persist){
        Typeface normal=null,bold=null;
        if(font!=null){
            normal=Typeface.createFromAsset(c.getAssets(),BundledFonts.DIR+"/"+font.regular);
            bold=font.bold==null?normal:Typeface.createFromAsset(c.getAssets(),BundledFonts.DIR+"/"+font.bold);
        }
        if(persist&&!c.getSharedPreferences(FontManager.PREFS,0).edit()
                .putString(SELECTED,font==null?"":font.regular).commit())throw new IllegalStateException("font preferences");
        ThemedPaint.normal=normal;ThemedPaint.bold=bold;
        loaded=true;
    }
}
