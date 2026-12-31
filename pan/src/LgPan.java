// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.Build;
import io.reikop.revia.carplayhub.usb.UsbInstaller;

/** Local, reversible opt-in for the stock LG PAN service. No APK or Bluetooth data changes. */
final class LgPan {
    enum State { READY, OFFER, OWNED, NO_PERMISSION, UNAVAILABLE }
    private static final String BT="com.android.bluetooth";
    private static final ComponentName PAN=new ComponentName(BT,BT+".pan.PanService");
    private static final String PERMISSION="android.permission.CHANGE_COMPONENT_ENABLED_STATE";
    private static final String OWNED="pan_service_enabled";
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("lg_pan",0);}

    private static boolean resolves(PackageManager pm){
        ResolveInfo r=pm.resolveService(new Intent("android.bluetooth.IBluetoothPan").setPackage(BT),0);
        return r!=null&&r.serviceInfo!=null&&BT.equals(r.serviceInfo.packageName)
            &&PAN.getClassName().equals(r.serviceInfo.name);
    }

    static State inspect(Context c){
        if(!VehicleProduct.lg(Build.PRODUCT)||!UsbInstaller.compatible(c))return State.UNAVAILABLE;
        try{
            PackageManager pm=c.getPackageManager();
            ServiceInfo s=pm.getServiceInfo(PAN,PackageManager.GET_DISABLED_COMPONENTS);
            if(s==null||!s.exported||s.applicationInfo==null||!s.applicationInfo.enabled
                    ||(s.applicationInfo.flags&ApplicationInfo.FLAG_SYSTEM)==0
                    ||(s.permission!=null&&pm.checkPermission(s.permission,c.getPackageName())!=PackageManager.PERMISSION_GRANTED))
                return State.UNAVAILABLE;
            int state=pm.getComponentEnabledSetting(PAN);
            boolean granted=pm.checkPermission(PERMISSION,c.getPackageName())==PackageManager.PERMISSION_GRANTED;
            if(prefs(c).getBoolean(OWNED,false)){
                if(state==PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
                    return granted?State.OWNED:State.NO_PERMISSION;
                prefs(c).edit().remove(OWNED).commit();
            }
            if(resolves(pm))return State.READY;
            // Never turn an explicitly disabled component back on.
            if(state!=PackageManager.COMPONENT_ENABLED_STATE_DEFAULT||s.enabled)return State.UNAVAILABLE;
            return granted?State.OFFER:State.NO_PERMISSION;
        }catch(PackageManager.NameNotFoundException e){return State.UNAVAILABLE;}
        catch(RuntimeException e){return State.UNAVAILABLE;}
    }

    /** Recheck after confirmation. A successful readback means the component resolves,
     * not that the remote phone accepted tethering or the stack obtained an address. */
    static boolean change(Context c,boolean enable){
        if(inspect(c)!=(enable?State.OFFER:State.OWNED))return false;
        PackageManager pm=c.getPackageManager();
        SharedPreferences store=prefs(c);
        try{
            if(enable&&!store.edit().putBoolean(OWNED,true).commit())return false;
            int next=enable?PackageManager.COMPONENT_ENABLED_STATE_ENABLED:PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
            pm.setComponentEnabledSetting(PAN,next,PackageManager.DONT_KILL_APP);
            if(pm.getComponentEnabledSetting(PAN)!=next)return false;
            if(!enable)return true;
            try{if(resolves(pm))return true;}
            catch(RuntimeException ignored){/* rollback if resolution cannot be confirmed */}
            if(pm.getComponentEnabledSetting(PAN)==next)
                pm.setComponentEnabledSetting(PAN,PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,PackageManager.DONT_KILL_APP);
            return false;
        }catch(RuntimeException e){return false;}
        finally{
            // Keep the restore action available if the OS interrupted a rollback.
            try{
                if(pm.getComponentEnabledSetting(PAN)!=PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
                    store.edit().remove(OWNED).commit();
            }catch(RuntimeException unavailable){/* Recheck on the next local visit. */}
        }
    }
}
