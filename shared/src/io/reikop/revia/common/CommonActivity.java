// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import io.reikop.revia.LegalNotices;
import io.reikop.revia.i18n.LanguageSettings;
import io.reikop.revia.i18n.UiText;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/** Identical screen in REVIA and the independent GPS APK. No Mobis classes or car services required. */
public final class CommonActivity extends Activity implements LocationListener {
    private static final String LOCATION="android.permission.ACCESS_FINE_LOCATION";
    private static final AtomicBoolean probing=new AtomicBoolean();
    private final GpsTrip trip=new GpsTrip();
    private final Handler handler=new Handler();
    private LocationManager gps;
    private GpsPanel panel;
    private Button preview;
    private SignalReader reader;
    private static final int AUTO=-2,UNSPECIFIED=-1;
    private UnitIdentity identity;
    private int model=AUTO;
    private boolean active,subscribed;
    private int generation;
    private long started;

    static String text(String ko,String en){return "ko".equals(UiText.language())?ko:en;}
    private static String name(int index){return Models.ROWS[index]["ko".equals(UiText.language())?0:1];}
    private String vehicle(){
        if(model==AUTO)return text("자동 · ","Auto · ")+identity.vehicle();
        return model==UNSPECIFIED?text("공통 계기판","Universal GPS"):
            text("수동 · ","Manual · ")+UnitIdentity.label(model);
    }
    private String modelCode(){
        String value=model==AUTO?identity.modelHint():model<0?"":Models.ROWS[model][2];
        return identity.supplier()+(value.isEmpty()?"":"  ·  "+value);
    }

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        LanguageSettings.init(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        identity=DeviceIdentity.read(this);
        String saved=getSharedPreferences("gps_display",0).getString("model",null);
        if(saved!=null){
            int index=Models.find(saved);
            if(saved.isEmpty()||index>=0)model=index;
        }
        content();
    }
    private void content(){
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(GpsPanel.BG);
        panel=new GpsPanel(this,trip,vehicle(),modelCode());
        panel.reader=reader;
        root.addView(panel,new LinearLayout.LayoutParams(-1,0,7));
        LinearLayout bar=new LinearLayout(this);
        root.addView(bar,new LinearLayout.LayoutParams(-1,0,1));
        button(bar,text("차종 선택","Vehicle"),new Runnable(){public void run(){choose();}});
        button(bar,text("신호 확인","Signals"),new Runnable(){public void run(){signals();}});
        preview=button(bar,previewTitle(),new Runnable(){public void run(){togglePreview();}});
        button(bar,text("구간 초기화","Reset trip"),new Runnable(){public void run(){
            new AlertDialog.Builder(CommonActivity.this)
                .setMessage(text("이번 구간 거리와 평균 속도를 지울까요?","Clear trip distance and average speed?"))
                .setPositiveButton(text("초기화","Reset"),new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface d,int which){trip.reset();panel.invalidate();}
                }).setNegativeButton(text("취소","Cancel"),null).show();
        }});
        button(bar,"한 / EN",new Runnable(){public void run(){
            LanguageSettings.show(CommonActivity.this,new Runnable(){public void run(){
                content();
                if(subscribed)providerStatus();else if(active)startGps(false);
            }});
        }});
        button(bar,text("닫기","Close"),new Runnable(){public void run(){finish();}});
        setContentView(root);
    }
    private Button button(LinearLayout bar,String title,final Runnable action){
        final Button b=new Button(this);
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setText(title);
        b.setTextColor(0xffdeedff);
        b.setTextSize(TypedValue.COMPLEX_UNIT_PX,Math.min(getResources().getDisplayMetrics().widthPixels/45f,
            getResources().getDisplayMetrics().heightPixels/25f));
        b.setPadding(0,0,0,0);
        android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed},new android.graphics.drawable.ColorDrawable(0xff185eff));
        bg.addState(new int[0],new android.graphics.drawable.ColorDrawable(0xff112336));
        b.setBackgroundDrawable(bg);
        b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){action.run();}});
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,-1,1);
        params.setMargins(2,2,2,3);
        bar.addView(b,params);
        return b;
    }
    private void select(int index){
        model=index;
        android.content.SharedPreferences.Editor prefs=getSharedPreferences("gps_display",0).edit();
        if(index==AUTO)prefs.remove("model");
        else prefs.putString("model",index==UNSPECIFIED?"":Models.ROWS[index][2]);
        prefs.apply();
        refreshHeader();
    }
    private void refreshHeader(){
        panel.label=vehicle();panel.code=modelCode();panel.invalidate();
    }
    private void choose(){
        identity=DeviceIdentity.read(this);
        refreshHeader();
        final ArrayList<String> choices=new ArrayList<String>();
        choices.add(text("자동 판별 · ","Auto-detect · ")+identity.summary());
        choices.add(text("현대","Hyundai"));
        choices.add(text("기아","Kia"));
        choices.add(text("미지정 · 공통 계기판","Unspecified · Universal GPS"));
        if(identity.candidates.length>1)
            choices.add(text("내비 모델 후보 보기 · ","Choose detected variant · ")+identity.candidates.length);
        new AlertDialog.Builder(this).setTitle(text("차종 선택 · 표시용","Vehicle label"))
            .setItems(choices.toArray(new String[choices.size()]),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int i){
                    if(i==0)select(AUTO);
                    else if(i==3)select(UNSPECIFIED);
                    else if(i==4)variants(null);
                    else family(i==1?"현대 ":"기아 ");
                }
            }).show();
    }
    private void family(String prefix){
        final ArrayList<String> labels=new ArrayList<String>();
        final ArrayList<String> families=new ArrayList<String>();
        for(int i=0;i<Models.ROWS.length;i++){
            String ko=Models.ROWS[i][0];
            if(ko.startsWith(prefix)&&!families.contains(ko)){families.add(ko);labels.add(name(i));}
        }
        new AlertDialog.Builder(this).setTitle(text("차종 선택","Choose vehicle"))
            .setItems(labels.toArray(new String[labels.size()]),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int i){variants(families.get(i));}
            }).show();
    }
    private void variants(String family){
        final ArrayList<String> labels=new ArrayList<String>();
        final ArrayList<Integer> indexes=new ArrayList<Integer>();
        if(family==null){
            for(int i:identity.candidates)indexes.add(i);
        }else{
            for(int i=0;i<Models.ROWS.length;i++)if(Models.ROWS[i][0].equals(family))indexes.add(i);
        }
        for(int index:indexes){
            String[] row=Models.ROWS[index];
            String type="economy".equals(row[4])?text("경제형","Economy"):
                        "premium".equals(row[4])?text("고급형","Premium"):text("표준형","Standard");
            labels.add(row[2]+"   ·   "+type+"   ·   "+row[3]);
        }
        new AlertDialog.Builder(this).setTitle(text("내비 모델명 · 화면 표시용","Head unit model · Label only"))
            .setItems(labels.toArray(new String[labels.size()]),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int i){select(indexes.get(i));}
            }).show();
    }

    private String previewTitle(){
        return reader==null?text("엔진 시험","Engine test"):text("구간 보기","Show trip");
    }
    private void stopPreview(){
        if(reader==null)return;
        reader.stop();reader=null;panel.reader=null;
        preview.setText(previewTitle());panel.invalidate();
    }
    private void togglePreview(){
        if(reader!=null){stopPreview();return;}
        new AlertDialog.Builder(this).setTitle(text("엔진 신호 시험","Engine signal test"))
            .setMessage(text("정차 중에만 시험하세요. 순정 신호를 수신해 형식이 맞을 때만 추정값을 표시합니다. 차종별 정확도는 미확인입니다. 구간 보기 또는 화면 종료 시 수신을 멈춥니다.",
                "Test only while parked. Estimates require a matching factory data stream. Accuracy is unverified. Show trip or leave the screen to stop."))
            .setPositiveButton(text("수신 시작","Listen"),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int i){
                    if(!active||reader!=null)return;
                    reader=new SignalReader();panel.reader=reader;
                    preview.setText(previewTitle());panel.invalidate();reader.start();
                }
            }).setNegativeButton(text("취소","Cancel"),null).show();
    }
    private void signals(){
        String hint=identity.modelHint();
        String message=text("자동 판별   ","Detected   ")+identity.summary()+"\n"+
            (hint.isEmpty()?"":hint+"\n")+"Android API "+Build.VERSION.SDK_INT+"   ·   "+Build.PRODUCT+"\n"+
            (trip.fresh(SystemClock.elapsedRealtime())?text("GPS 속도 수신 중","Receiving GPS speed"):panel.status)+
            "\n\n"+text("차종 선택은 표시용입니다. LG 신호 시험은 공개 차속 읽기를 한 번 시도합니다. 결과는 저장하지 않습니다.",
            "Selection changes the label only. The LG test tries one public speed read. Its result stays on screen only.");
        new AlertDialog.Builder(this).setMessage(message)
            .setNeutralButton(text("라이선스","Licenses"),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int i){LegalNotices.show(CommonActivity.this);}
            }).setNegativeButton(text("닫기","Close"),null)
            .setPositiveButton(text("LG 신호 시험","Test LG signal"),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int i){probe();}
            }).show();
    }
    private void probe(){
        if(!probing.compareAndSet(false,true)){result(text("이전 요청 대기 중","Previous request pending"));return;}
        final int token=++generation;
        final Context app=getApplicationContext();
        handler.postDelayed(new Runnable(){public void run(){
            if(active&&token==generation){generation++;result(text("응답 시간 초과","Response timed out"));}
        }},3000);
        new Thread(new Runnable(){public void run(){
            try{
                final Double raw=SpeedProbe.read(Context.class,app);
                handler.post(new Runnable(){public void run(){
                    if(!active||token!=generation)return;
                    generation++;
                    result(raw==null?text("차속 서비스를 확인할 수 없습니다.","Speed service unavailable or unrecognized."):
                        text("시험 원시값 · 단위 미확인   ","Raw reading · Unit unconfirmed   ")+raw);
                }});
            }finally{probing.set(false);}
        }},"revia-speed-check").start();
    }
    private void result(String value){
        new AlertDialog.Builder(this).setTitle(text("LG 신호 시험","LG signal test"))
            .setMessage(value).setPositiveButton(text("확인","OK"),null).show();
    }

    private final Runnable tick=new Runnable(){public void run(){
        if(active){panel.invalidate();handler.postDelayed(this,500);}
    }};
    @Override protected void onResume(){
        super.onResume();
        active=true;tick.run();startGps(true);
    }
    @Override protected void onPause(){
        active=false;stopPreview();generation++;handler.removeCallbacksAndMessages(null);
        if(gps!=null&&subscribed)try{gps.removeUpdates(this);}catch(RuntimeException unavailable){}
        subscribed=false;trip.pause();super.onPause();
    }
    private void startGps(boolean ask){
        if(subscribed||!active)return;
        if(checkCallingOrSelfPermission(LOCATION)!=PackageManager.PERMISSION_GRANTED){
            panel.status=text("위치 권한 필요","Location permission needed");
            if(ask&&Build.VERSION.SDK_INT>=23&&!getSharedPreferences("gps_display",0).getBoolean("asked",false)){
                try{
                    Activity.class.getMethod("requestPermissions",String[].class,Integer.TYPE)
                        .invoke(this,new String[]{LOCATION},17);
                    getSharedPreferences("gps_display",0).edit().putBoolean("asked",true).apply();
                }catch(Exception unavailable){/* Permission can also be granted in system settings. */}
            }
            return;
        }
        try{
            gps=(LocationManager)getSystemService(LOCATION_SERVICE);
            if(gps==null||!gps.getAllProviders().contains(LocationManager.GPS_PROVIDER)){
                panel.status=text("GPS 공급자 없음","GPS not available");return;
            }
            started=SystemClock.elapsedRealtime();
            gps.requestLocationUpdates(LocationManager.GPS_PROVIDER,1000,0,this);
            subscribed=true;providerStatus();
        }catch(RuntimeException unavailable){panel.status=text("GPS 사용 불가","GPS unavailable");}
    }
    public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
        if(request==17)startGps(false);
    }
    private void providerStatus(){
        try{panel.status=gps.isProviderEnabled(LocationManager.GPS_PROVIDER)?
            text("GPS 신호 대기","Waiting for GPS"):text("GPS 꺼짐","GPS disabled");}
        catch(RuntimeException unavailable){panel.status=text("GPS 사용 불가","GPS unavailable");}
    }
    public void onProviderDisabled(String provider){trip.pause();providerStatus();}
    public void onProviderEnabled(String provider){providerStatus();}
    public void onStatusChanged(String provider,int status,Bundle extras){}
    public void onLocationChanged(Location l){
        if(!active||!subscribed||!LocationManager.GPS_PROVIDER.equals(l.getProvider()))return;
        long at;
        try{
            // The pinned compilation stubs predate the API 17 monotonic fix clock.
            at=((Long)Location.class.getMethod("getElapsedRealtimeNanos").invoke(l)).longValue()/1000000L;
        }catch(Exception unavailable){trip.pause();panel.status=text("GPS 시각 확인 불가","GPS time unavailable");return;}
        long now=SystemClock.elapsedRealtime();
        if(at<started)return;
        boolean accepted=trip.add(now,at,l.hasSpeed()?l.getSpeed():Float.NaN,
            l.hasAccuracy()?l.getAccuracy():Float.NaN,l.hasBearing()?l.getBearing():Float.NaN);
        panel.status=accepted?text("GPS 신호 대기","Waiting for GPS"):
            text("GPS 속도 확인 중","Waiting for valid speed");
        panel.invalidate();
    }
}
