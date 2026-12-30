// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.app.Activity;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import io.reikop.revia.vehicle.VehicleDash;
import io.reikop.revia.i18n.LanguageSettings;

/** Own package, own task and own data subscriptions. Never starts the OEM NMode app. */
public final class DashboardActivity extends Activity {
    static final String FROM_FLOAT="io.reikop.revia.dashboard.FROM_FLOAT";
    private VehicleDataClient client;
    /** The navigation's OSDs (speed cameras, guidance) on the dashboard while it is on screen. */
    private NaviOsd naviOsd;
    /** The navigation's next turn in the corner while route guidance runs. */
    private NaviTurnCard naviTurn;
    private LogCleanup logs;
    /** On screen: the floating window (FloatService) stays down while true. */
    static volatile boolean resumed;
    private static String choice(){return "dashboard."+android.os.Build.PRODUCT;}
    static boolean enabled(android.content.Context context){
        return context.getSharedPreferences(AnalysisService.PREFS,0)
            .getBoolean(choice(),VehicleProduct.dashboardDefault(android.os.Build.PRODUCT));
    }
    static void enabled(android.content.Context context,boolean on){
        context.getSharedPreferences(AnalysisService.PREFS,0).edit().putBoolean(choice(),on).apply();
        if(!on)FloatService.stop(context);
        VehicleDataClient.dashboardChanged();
    }
    protected void onCreate(Bundle saved){
        super.onCreate(saved);
        AnalysisService.ensure(this);
        WebSession.ensure(this);
        Ota.verifyRestart(this);
        if(!enabled(this)){
            startActivity(new android.content.Intent(this,AnalysisScreen.class)
                .addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP));
            finish();
            return;
        }
        DriveSync.attach(this);
        LanguageSettings.init(this);
        LapSync.attach(this);   // laps timed from here on are kept for the circuit rankings
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(new FrameLayout(this));
        VehicleDash.attachStandalone(this);
        shortcut(getIntent());
        naviTurn=NaviTurnCard.attach(this);
        naviOsd=NaviOsd.attach(this,naviTurn);
        logs=new LogCleanup(this);
        naviTurn.follow(naviOsd);   // Neon Drive: the turn right under the alert
        // One car data client for the app: the floating window keeps it running while the dashboard is away.
        client=VehicleDataClient.shared(this);
    }
    private void shortcut(android.content.Intent intent){
        if(intent!=null&&intent.getBooleanExtra(FROM_FLOAT,false))VehicleDash.returnFromShortcut(this);
    }
    @Override protected void onNewIntent(android.content.Intent intent){
        super.onNewIntent(intent);shortcut(intent);
    }
    // My Apps can leave a compact shortcut for the long press without laying a wide label across the gauges.
    private void dashboardVisible(boolean visible){
        try{sendBroadcast(new android.content.Intent("io.reikop.revia.carplayhub.DASHBOARD_VISIBLE")
            .setPackage(FloatService.HUB).putExtra("visible",visible));}
        catch(RuntimeException ignored){/* the shortcut is optional */}
    }
    protected void onResume(){super.onResume();if(client==null||!enabled(this)){finish();return;}resumed=true;Usage.record(this,Usage.ACTIVE);dashboardVisible(true);FloatService.stop(this);LanguageSettings.init(this);VehicleDash.resumeStandalone(this);client.start();naviOsd.start();naviTurn.start();logs.resume();}
    protected void onPause(){if(client==null||!resumed){super.onPause();return;}resumed=false;dashboardVisible(false);logs.pause();naviOsd.stop();naviTurn.stop();VehicleDash.pauseStandalone(this);FloatService.startIfOn(this);if(!FloatService.wanted)client.stop();super.onPause();}
    @Override protected void onStop(){if(client!=null)VehicleDash.stopStandalone(this);super.onStop();}
    /** The back key closes the settings first; otherwise the activity goes back as before. */
    @Override public void onBackPressed(){if(!VehicleDash.back(this))super.onBackPressed();}
    protected void onDestroy(){if(client!=null&&!FloatService.wanted&&!resumed)client.stop();super.onDestroy();}
}
