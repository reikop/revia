// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.os.*;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import io.reikop.revia.i18n.LanguageSettings;
import io.reikop.revia.common.DeviceIdentity;
import io.reikop.revia.common.UnitIdentity;
import io.reikop.revia.i18n.UiText;
import io.reikop.revia.vehicle.LgReadings;
import static io.reikop.revia.vehicle.LgReadings.Field.*;

/** In-app collection for other head units. Never start the JSN client or make an ECU request. */
public final class AnalysisScreen extends Activity {
    private static final int WHITE=0xffeef6ff,MUTED=0xffb0c3d5,ICE=0xff61dbff;
    private final Handler ui=new Handler();
    private SharedPreferences prefs;
    private TextView status,counts,percent;
    private EditText model,year;
    private ProgressBar bar;
    private Button start,send,clear,phone;
    private boolean visible;
    private final boolean lg=VehicleProduct.lg(Build.PRODUCT);
    private LgCarInfo car;
    private Gen5Dialog trial;
    private final TextView[] labels=new TextView[16],values=new TextView[16];
    private final Button[] tabs=new Button[6];
    private int page;
    private Button scale;
    private TextView guidance;
    private static String t(String key){return UiText.t(key);}
    private LinearLayout row(LinearLayout parent,int height){
        LinearLayout view=new LinearLayout(this);
        view.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(view,new LinearLayout.LayoutParams(-1,height));
        return view;
    }
    private android.graphics.Typeface dashboardFont;
    private <T extends TextView> T cell(LinearLayout row,T view,String text,int size,int color,float weight){
        if(dashboardFont!=null)view.setTypeface(dashboardFont);
        view.setText(text);view.setTextColor(color);view.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);
        view.setGravity(Gravity.CENTER_VERTICAL|Gravity.CENTER_HORIZONTAL);
        view.setSingleLine(true);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,weight);
        p.setMargins(4,4,4,4);
        row.addView(view,p);
        return view;
    }
    private Button action(LinearLayout row,String label,float weight,final Runnable tap){
        Button b=cell(row,new Button(this),t(label),19,WHITE,weight);
        b.setAllCaps(false);b.setPadding(4,0,4,0);
        b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){tap.run();}});
        return b;
    }
    private EditText input(LinearLayout row,String hint,String value,int limit,float weight){
        EditText e=cell(row,new EditText(this),value,21,WHITE,weight);
        e.setHint(t(hint));e.setHintTextColor(MUTED);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(limit)});
        return e;
    }
    public void onCreate(Bundle state){
        super.onCreate(state);
        LanguageSettings.init(this);
        prefs=getSharedPreferences(AnalysisService.PREFS,0);
        if(!VehicleProduct.analysis(Build.PRODUCT)){finish();return;}
        dashboardFont=io.reikop.revia.vehicle.DashboardFonts.load(this);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(0xff091321);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);root.setPadding(22,12,22,12);
        root.setFocusableInTouchMode(true);
        scroll.addView(root);
        LinearLayout header=row(root,57);
        cell(header,new TextView(this),t(lg?"LG 차량 신호":"차량 데이터 수집"),26,WHITE,2).setGravity(Gravity.CENTER_VERTICAL);
        cell(header,new TextView(this),Build.PRODUCT,19,ICE,1.4f);
        phone=action(header,"휴대폰 연결",1,new Runnable(){public void run(){
            saveLabels();startActivity(new Intent(AnalysisScreen.this,PanPanel.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
        }});
        UnitIdentity identity=DeviceIdentity.read(this);
        cell(row(root,34),new TextView(this),("ko".equals(UiText.language())?"자동 판별   ":"Detected   ")+
            identity.summary(),18,ICE,1);
        LinearLayout display=row(root,52);
        final android.content.SharedPreferences ui=getSharedPreferences("pit_vehicle_ui",0);
        final boolean automatic=ui.getBoolean("automatic_overview",true);
        action(display,automatic?"기본 배치로 전환":"자동 게이지로 전환",1.45f,new Runnable(){public void run(){
            saveLabels();
            ui.edit().putBoolean("automatic_overview",!automatic).apply();
            recreate();
        }});
        if(!lg)action(display,"신호 시험",1,new Runnable(){public void run(){
            if(trial==null)trial=new Gen5Dialog(AnalysisScreen.this);
            trial.show();
        }});
        boolean enabled=DashboardActivity.enabled(this);
        action(display,enabled?"계기판 끄기":"계기판 켜기",1,new Runnable(){public void run(){
            boolean next=!DashboardActivity.enabled(AnalysisScreen.this);
            DashboardActivity.enabled(AnalysisScreen.this,next);
            if(next){
                startActivity(new Intent(AnalysisScreen.this,DashboardActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));
                finish();
            }else recreate();
        }});
        action(display,"GPS 계기판",1,new Runnable(){public void run(){
            saveLabels();
            startActivity(new Intent(AnalysisScreen.this,io.reikop.revia.common.CommonActivity.class));
        }});
        if(lg){
            LinearLayout service=row(root,47);
            status=cell(service,new TextView(this),"",18,ICE,2);
            scale=action(service,"속도 사용 중",1,new Runnable(){public void run(){
                if(car!=null){VehicleDataClient.shared(AnalysisScreen.this).lgMetric(!car.metric);drawLg();}
            }});
            for(int i=0;i<4;i++){
                LinearLayout line=row(root,61);
                for(int j=0;j<4;j++){
                    int slot=4*i+j;
                    LinearLayout panel=new LinearLayout(this);
                    panel.setBackgroundColor(0xff142638);panel.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams bounds=new LinearLayout.LayoutParams(0,-1,1);
                    bounds.setMargins(3,2,3,2);line.addView(panel,bounds);
                    labels[slot]=lgText(panel,15,MUTED,24);
                    values[slot]=lgText(panel,22,WHITE,31);
                }
            }
            LinearLayout controls=row(root,52);
            String[] names={"주요 신호","공조·센서","냉난방","좌석·송풍","원시값","추가 원시값"};
            for(int i=0;i<tabs.length;i++){
                final int index=i;
                tabs[i]=action(controls,names[i],1,new Runnable(){public void run(){
                    page=index;if(car!=null)drawLg();
                }});
            }
            setContentView(scroll);
            root.requestFocus();
            return;
        }
        LinearLayout fields=row(root,55);
        model=input(fields,"차종 (선택)",prefs.getString("model",VehicleProduct.suggested(Build.PRODUCT)),32,2);
        year=input(fields,"연식 (선택)",prefs.getString("year",""),4,1);
        year.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout gauge=row(root,58);
        percent=cell(gauge,new TextView(this),"0%",38,ICE,1);
        counts=cell(gauge,new TextView(this),"",17,WHITE,4);
        counts.setSingleLine(false);
        bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(AnalysisLog.TARGET);
        root.addView(bar,new LinearLayout.LayoutParams(-1,18));
        status=cell(row(root,40),new TextView(this),"",20,ICE,1);
        guidance=cell(row(root,76),new TextView(this),"",17,MUTED,1);
        guidance.setSingleLine(false);
        LinearLayout controls=row(root,62);
        clear=action(controls,"기록 삭제",1,new Runnable(){public void run(){confirm(false);}});
        start=action(controls,"수집 시작",1.4f,new Runnable(){public void run(){
            saveLabels();
            AnalysisService.request(AnalysisScreen.this,AnalysisService.recording?AnalysisService.PAUSE:AnalysisService.RESUME);
        }});
        send=action(controls,"분석 자료 전송",1.5f,new Runnable(){public void run(){
            if(Ota.address==null)phone.performClick();
            else confirm(true);
        }});
        cell(row(root,30),new TextView(this),t("화면을 닫아도 자동 수집합니다. 전송 전까지 내비에만 저장합니다."),15,MUTED,1);
        setContentView(scroll);
        root.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

    }
    private TextView lgText(LinearLayout panel,int size,int color,int height){
        TextView v=new TextView(this);
        v.setGravity(Gravity.CENTER);v.setSingleLine(true);v.setTextColor(color);
        v.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);
        panel.addView(v,new LinearLayout.LayoutParams(-1,height));return v;
    }
    private static final String NONE="—";
    private long frameTime;
    private float reading(LgReadings.Field field){return car.readings.value(field,frameTime);}
    private String flag(int v){return v<0?NONE:v==1?"ON":"OFF";}
    private String number(LgReadings.Field field,String unit){
        float v=reading(field);
        if(Float.isNaN(v))return NONE;
        if(unit.isEmpty())return String.valueOf((int)v);
        return String.format(java.util.Locale.US,"%.1f",v)+unit;
    }
    private String choice(LgReadings.Field field,String... options){
        float v=reading(field);
        return Float.isNaN(v)||v<0||v>=options.length?NONE:t(options[(int)v]);
    }
    private String state(LgReadings.Field field){return choice(field,"OFF","ON");}
    private String blower(LgReadings.Field field){return choice(field,"OFF","0","1","2","3","4","5","6","7","8");}
    private String seat(LgReadings.Field field){return choice(field,"OFF","1","2","3");}
    private String flow(LgReadings.Field field){
        return choice(field,"OFF","상체","상체·발","발","유리·발","최대 제습","자동 제습","유리·상체","유리·발","전체","유리");
    }
    private void show(int slot,String label,String text){
        String caption=t(label);
        if(!caption.equals(labels[slot].getText().toString()))labels[slot].setText(caption);
        if(!text.equals(values[slot].getText().toString())){
            values[slot].setText(text);
            values[slot].setTextColor(NONE.equals(text)?MUTED:ICE);
        }
    }
    private void drawLg(){
        frameTime=SystemClock.elapsedRealtime();
        int speed=car.rawSpeed();
        boolean live=car.periodicFresh();
        status.setText((live?"LG IVI":"LG CarInfo")+"   ·   "+t(!live&&!car.responding?"서비스 응답 대기 중":
            car.ignition<0?"차량 신호 수신 대기 중":car.ignition==0?"시동 꺼짐":speed<0?"순정 속도 신호 대기 중":"신호 수신 중"));
        scale.setText(t(car.metric?"속도 사용 중 · 끄기":"속도 사용 안 함 · 켜기"));
        button(scale,true,car.metric);
        if(!car.additional&&page==5)page=0;
        tabs[5].setVisibility(car.additional?View.VISIBLE:View.GONE);
        for(int i=0;i<tabs.length;i++)button(tabs[i],true,i==page);
        if(page==0){
            show(0,"차량 속도",!car.metric||speed<0?NONE:speed+" km/h");
            show(1,"변속 레버",choice(SELECTOR,"P","R","N","D","M","L","2","3","DS","PADDLE"));
            show(2,"배터리 전압",number(VOLTAGE," V"));
            show(3,"외기 온도",number(AMBIENT," °C"));
            show(4,"시동",flag(car.ignition));show(5,"ACC",flag(car.accessory));
            show(6,"주차 브레이크",state(PARK));show(7,"후진 기어",flag(car.reverse));
            show(8,"도어",choice(DOOR,"닫힘","열림"));show(9,"운전석 문",choice(DRIVER_DOOR,"닫힘","열림"));
            show(10,"연료 부족",state(LOW_FUEL));show(11,"조명",flag(car.illumination));
            show(12,"오토 홀드",choice(AUTO_HOLD,"OFF","오류","작동 중","대기"));
            show(13,"주행 모드",choice(MODE,"기본","NORMAL","SPORT","ECO","SNOW","COMFORT"));
            show(14,"미등",state(TAIL));show(15,"조도 센서",choice(AUTO_LIGHT,"야간","주간"));
        }else if(page==1){
            show(0,"운전석 설정",number(DRIVER_SET," °C"));show(1,"동승석 설정",number(PASSENGER_SET," °C"));
            show(2,"뒷좌석 좌측 설정",number(REAR_L," °C"));show(3,"뒷좌석 우측 설정",number(REAR_R," °C"));
            show(4,"조도 센서 장착",choice(LIGHT_SENSOR,"미장착","장착"));show(5,"온도 센서 1",number(SENSOR1," °C"));
            show(6,"온도 센서 2",number(SENSOR2," °C"));show(7,"전원 상태 코드",number(POWER_RAW,""));
            show(8,"공조 표시 단위",choice(TEMP_UNIT,"°C","°F"));show(9,"계기판 밝기",number(DIMMER,""));
            show(10,"계기판 전원",state(CLUSTER_POWER));show(11,"액티브 ECO",state(ECO_SWITCH));
            show(12,"주행 가능 거리 경고",state(DTE_WARN));show(13,"배터리 센서 오류 코드",number(BAT_ERROR,""));
            show(14,"배터리 센서 상태 코드",number(BAT_STATE,""));show(15,"배터리 센서 무효 코드",number(BAT_INVALID,""));
        }else if(page==2){
            show(0,"에어컨",state(AC));show(1,"난방",state(HEAT));
            show(2,"자동 공조",state(AUTO));show(3,"좌우 독립",state(DUAL));
            show(4,"내기 순환",state(RECIRC));show(5,"운전석 전용",state(DRIVER_ONLY));
            show(6,"동기화",state(SYNC));show(7,"뒷좌석 자동",state(REAR_AUTO));
            show(8,"주 송풍",blower(FAN));show(9,"보조 송풍",blower(SUB_FAN));
            show(10,"뒷좌석 송풍",blower(REAR_FAN));show(11,"동승석 자동",state(PASSENGER_AUTO));
            show(12,"앞유리 성에 제거",state(FRONT_DEF));show(13,"뒷유리 열선",state(REAR_DEF));
            show(14,"자동 김서림 제거",state(DEFOG));show(15,"스마트 환기",choice(SMART_VENT,"OFF","ON","CO₂"));
        }else if(page==3){
            show(0,"운전석 열선",seat(HEAT_LEFT));show(1,"동승석 열선",seat(HEAT_RIGHT));
            show(2,"운전석 통풍",seat(VENT_LEFT));show(3,"동승석 통풍",seat(VENT_RIGHT));
            show(4,"운전석 풍향",flow(FLOW_LEFT));show(5,"동승석 풍향",flow(FLOW_RIGHT));
            show(6,"후석 좌측 풍향",flow(FLOW_REAR_LEFT));show(7,"후석 우측 풍향",flow(FLOW_REAR_RIGHT));
            show(8,"공기질 센서",state(AQS));show(9,"공기질 단계",choice(AQS_LEVEL,"OFF","1","2","3","4","5"));
            show(10,"CO₂ 감지",state(CO2_ON));show(11,"CO₂ 경고",state(CO2_WARN));
            show(12,"이온 클린",choice(ION,"OFF","CLEAN","ION"));show(13,"내기 순환",state(RECIRC));
            show(14,"주 송풍",blower(FAN));show(15,"보조 송풍",blower(SUB_FAN));
        }else if(page==5){
            show(0,"회전수 코드",number(EMS_RPM,""));
            show(1,"냉각수 코드",number(EMS_COOLANT,""));
            show(2,"오일 온도 코드",number(EMS_OIL,""));
            show(3,"페달 코드",number(EMS_PEDAL,""));
            show(4,"EMS 속도 코드",number(EMS_SPEED,""));
            show(5,"공회전 코드",number(EMS_IDLE,""));
            show(6,"연료 소비 코드",number(EMS_FUEL,""));
            show(7,"계기판 외기 코드",number(CLU_OUT,""));
            show(8,"휠 속도 FL",number(WHL_FL,""));
            show(9,"휠 속도 FR",number(WHL_FR,""));
            show(10,"휠 속도 RL",number(WHL_RL,""));
            show(11,"휠 속도 RR",number(WHL_RR,""));
            show(12,"TPMS 경고 코드",number(TYRE_LAMP,""));
            show(13,"GW 누적 거리",number(GW_ODO,""));
            show(14,"계기판 속도 코드",number(GW_SPEED,""));
            show(15,"속도 단위 코드",number(GW_UNIT,""));
        }else{
            show(0,"속도 원시값",speed<0?NONE:String.valueOf(speed));
            show(1,"엔진 상태 코드",number(ENGINE_RAW,""));show(2,"SOC 원시값",number(SOC_RAW,""));
            show(3,"트립 단위",choice(TRIP_UNIT,"km","mi"));
            show(4,"ODO",number(ODO_RAW,""));show(5,"DTE",number(DTE_RAW,""));
            show(6,"AFC",number(AFC_RAW,""));show(7,"IFC",number(IFC_RAW,""));
            show(8,"휠 FL",number(WHEEL_FL,""));show(9,"휠 FR",number(WHEEL_FR,""));
            show(10,"휠 RL",number(WHEEL_RL,""));show(11,"휠 RR",number(WHEEL_RR,""));
            show(12,"조명 PWM",number(PWM,""));show(13,"온도 1 ADC",number(TEMP_ADC1,""));
            show(14,"온도 2 ADC",number(TEMP_ADC2,""));show(15,"전압 ADC",number(BAT_ADC,""));
        }
    }
    private String value(EditText e){return e.getText().toString().trim();}
    private void saveLabels(){
        if(model==null)return;
        String name=value(model),date=value(year);
        if(AnalysisLog.validModel(name)&&AnalysisLog.validYear(date))
            prefs.edit().putString("model",name).putString("year",date).apply();
    }
    public void onResume(){
        super.onResume();
        if(isFinishing())return;
        FloatService.stop(this);visible=true;Wake.ensure(this);
        if(lg)car=VehicleDataClient.shared(this).lgScreen(true);
        else AnalysisService.ensure(this);
        tick.run();
    }
    public void onPause(){
        visible=false;ui.removeCallbacks(tick);
        if(trial!=null)trial.close();
        if(car!=null){VehicleDataClient.shared(this).lgScreen(false);car=null;}
        saveLabels();super.onPause();
    }
    private final Runnable tick=new Runnable(){public void run(){
        if(visible){draw();ui.postDelayed(this,500);}
    }};
    private void button(Button b,boolean enabled,boolean primary){
        b.setEnabled(enabled);b.setTextColor(!enabled?0xff718396:primary?0xff051722:WHITE);
        b.setBackgroundColor(!enabled?0xff172332:primary?ICE:b.isPressed()?0xff385471:0xff243951);
    }
    private void draw(){
        if(lg){if(car!=null)drawLg();return;}
        if(trial!=null)trial.draw();
        AnalysisLog data=AnalysisService.data;
        boolean busy=AnalysisService.busy, recording=AnalysisService.recording;
        boolean ready=AnalysisService.canSend(),broken=data!=null&&data.failed;
        int seconds=data==null?0:data.seconds;
        String receipt=prefs.getString("receipt","");
        boolean sent=!receipt.isEmpty();
        int progress=ready||sent?100:Math.min(99,seconds);
        bar.setProgress(progress);percent.setText(progress+"%");
        StringBuilder needs=new StringBuilder(t("남은 구간(초)"));
        String[] names={"정차","저속","주행","가속","감속"};
        if(data!=null)for(int i=0;i<names.length;i++){
            int left=data.remaining(i);
            if(left>0)needs.append("  ").append(t(names[i])).append(" ").append(left);
        }
        counts.setText((data==null?"":seconds+" / "+AnalysisLog.TARGET+" s     "+t("수신 항목")+" "+data.slots
            +"     "+t("값 변화")+" "+data.changes)
            +(seconds<AnalysisLog.TARGET&&!sent&&data!=null?"\n"+needs.toString():""));
        String state=t(AnalysisService.message);
        if(broken)state=t("기록 오류 · 삭제 후 다시 수집해 주세요");
        else if(sent)state=t("전송 완료")+" · "+receipt;
        else if(recording&&!busy){
            if(data==null||!data.received)state=t("차량 신호 수신 대기 중");
            else if(data.reference(SystemClock.elapsedRealtime())<0)state=t("순정 속도 신호 대기 중");
            else state=t("빈 구간을 자동 수집합니다 · 평소처럼 운전하세요");
        }else if(state.isEmpty()){
            if(ready)state=t(Ota.address==null?"수집 완료 · 휴대폰 연결 후 전송하세요":"수집 완료 · 전송할 수 있습니다");
            else state=t("수집 일시 정지 · 이어서 수집할 수 있습니다");
        }
        String help=receipt.isEmpty()?
            t("새 차종을 등록하려면 차량 신호를 수집해야 합니다.\n보내주신 데이터를 분석해 이 차량에서 계기판이 정상 작동하도록\n최대한 빠르게 지원하겠습니다."):
            t("데이터를 보내주셔서 감사합니다.\n차량 신호를 분석해 계기판이 정상 작동하도록 최대한 빠르게 지원하겠습니다.");
        if(!help.equals(guidance.getText()))guidance.setText(help);
        status.setText(state);
        button(phone,!busy,false);button(clear,!busy&&(seconds>0||broken||sent||AnalysisService.legacy),false);
        button(send,ready&&!sent,ready&&!sent);
        button(start,!busy&&!broken&&!ready&&!sent,!ready&&!sent&&!recording);
        start.setText(t(recording?"일시 정지":(ready||sent)?"수집 완료":seconds>0?"이어서 수집":"수집 시작"));
        model.setEnabled(!busy&&receipt.isEmpty());year.setEnabled(!busy&&receipt.isEmpty());
    }
    private void confirm(final boolean upload){
        if(upload){
            if(!AnalysisLog.validModel(value(model))){model.setError(t("차종명만 입력하세요"));return;}
            if(!AnalysisLog.validYear(value(year))){year.setError(t("연식은 네 자리로 입력하세요"));return;}
        }
        String description=upload?Build.PRODUCT+"  "+value(model)+"  "+value(year)+"\n\n"+
            t("내비 제품명, 입력한 차종·연식, 구간별 순정 속도와 차량 원본 신호 100초를 reikop.io로 한 번에 보냅니다. 미해석 신호에 차량 식별 정보가 포함될 수 있습니다. 휴대폰 데이터를 사용합니다."):
            t("자동 수집을 멈추고 내비에 저장된 수집 기록을 지울까요?");
        new AlertDialog.Builder(this).setTitle(t(upload?"분석 자료 전송":"기록 삭제")).setMessage(description)
            .setNegativeButton(t("취소"),null)
            .setPositiveButton(t(upload?"전송":"삭제"),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface dialog,int which){
                    if(visible&&!AnalysisService.busy){
                        saveLabels();
                        AnalysisService.request(AnalysisScreen.this,upload?AnalysisService.SEND:AnalysisService.DELETE);
                    }
                }
            }).show();
    }
}
