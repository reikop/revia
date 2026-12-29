package io.reikop.revia.dashboard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import io.reikop.revia.vehicle.FloatPanel;

/** After boot or an update: the floating window (if switched on) comes back without opening the dashboard first. */
public final class BootReceiver extends BroadcastReceiver {
    /** Brings the floating window back (if it is switched on) without opening the dashboard: after an update over adb while driving,
     *  `adb shell am broadcast -a io.reikop.revia.dashboard.FLOAT_START`. Starts nothing that the setting has not already switched on. */
    static final String FLOAT_START="io.reikop.revia.dashboard.FLOAT_START";
    public void onReceive(Context context,Intent intent){
        if(intent==null)return;
        String action=intent.getAction();
        if("io.reikop.revia.dashboard.COLLECT".equals(action)){
            AnalysisService.ensure(context);
            return;
        }
        if(Intent.ACTION_BOOT_COMPLETED.equals(action)||Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)){
            AnalysisService.ensure(context);
            WebSession.ensure(context);
            Ota.verifyRestart(context);
            restoreFloat(context);
            return;
        }else if(FLOAT_START.equals(action)){
            if(intent.getBooleanExtra("reset_cells",false)){   // --ez reset_cells true: every cell back to 자동
                android.content.SharedPreferences.Editor e=context.getSharedPreferences("pit_vehicle_ui",0).edit();
                for(int k=0;k<FloatPanel.MAX_CELLS;k++)e.putInt("float_cell_"+k,-1);
                e.commit();
            }
        }else return;
        FloatService.startIfOn(context);
    }
    /** Full boot, quick boot and updates share the same opt-in check. */
    static void restoreFloat(Context context){
        // Avoid initializing VehicleDash and its themes when the overlay is off.
        try{
            int shape=context.getSharedPreferences("pit_vehicle_ui",0).getInt("float_shape",FloatPanel.OFF);
            if(shape<=FloatPanel.OFF||shape>FloatPanel.LAST_SHAPE)return;
        }catch(ClassCastException invalid){return;}
        FloatService.startIfOn(context);
    }
}
