// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import java.lang.reflect.Method;

/** Read only the small set of product fields used for identification. No shell or persistent cache. */
public final class DeviceIdentity {
    private DeviceIdentity(){}
    private static String property(Method get,String key){
        try{return (String)get.invoke(null,key,"");}
        catch(Exception unavailable){return "";}
    }
    private static boolean factoryApp(PackageManager pm,String name){
        try{
            ApplicationInfo app=pm.getApplicationInfo(name,0);
            return (app.flags&ApplicationInfo.FLAG_SYSTEM)!=0;
        }catch(PackageManager.NameNotFoundException absent){return false;}
        catch(RuntimeException unavailable){return false;}
    }
    public static UnitIdentity read(Context context){
        UnitIdentity.Facts f=new UnitIdentity.Facts();
        f.maker=Build.MANUFACTURER;f.brand=Build.BRAND;
        f.product=Build.PRODUCT;f.device=Build.DEVICE;f.model=Build.MODEL;
        try{
            Method get=Class.forName("android.os.SystemProperties").getMethod("get",String.class,String.class);
            f.info1=property(get,"ro.product.vehicleinfo1");
            f.info2=property(get,"ro.product.vehicleinfo2");
            f.product2=property(get,"ro.product.name2");
            f.onebin=property(get,"ro.mobis.onebindir");
            if("koecn".equalsIgnoreCase(f.product)||"koecn".equalsIgnoreCase(f.device))
                f.lgCarType=property(get,"misc.configuration.carType");
        }catch(Exception unavailable){/* Optional on stock Android. */}
        catch(LinkageError unavailable){/* Product names are still usable. */}
        PackageManager pm=context.getPackageManager();
        try{
            String[] libs=pm.getSystemSharedLibraryNames();
            if(libs!=null)for(String lib:libs)if("com.lge.ivi".equals(lib))f.lgLibrary=true;
        }catch(RuntimeException unavailable){/* A limited package manager is sufficient. */}
        if(!f.lgLibrary)f.lgApp=factoryApp(pm,"com.lge.ivi.allmenus")||factoryApp(pm,"com.lge.ivi.mymenu");
        return new UnitIdentity(f);
    }
}
