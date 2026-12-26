// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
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
    private TextView guidance;
    private static String t(String key){return UiText.t(key);}
    private LinearLayout row(LinearLayout parent,int height){
        LinearLayout view=new LinearLayout(this);
        view.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(view,new LinearLayout.LayoutParams(-1,height));
        return view;
    }
    private <T extends TextView> T cell(LinearLayout row,T view,String text,int size,int color,float weight){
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
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(0xff091321);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);root.setPadding(22,12,22,12);
        root.setFocusableInTouchMode(true);
        scroll.addView(root);
        LinearLayout header=row(root,57);
        cell(header,new TextView(this),t("차량 데이터 수집"),26,WHITE,2).setGravity(Gravity.CENTER_VERTICAL);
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
    private String value(EditText e){return e.getText().toString().trim();}
    private void saveLabels(){
        String name=value(model),date=value(year);
        if(AnalysisLog.validModel(name)&&AnalysisLog.validYear(date))
            prefs.edit().putString("model",name).putString("year",date).apply();
    }
    public void onResume(){
        super.onResume();
        if(isFinishing())return;
        FloatService.stop(this);visible=true;Wake.ensure(this);AnalysisService.ensure(this);tick.run();
    }
    public void onPause(){
        visible=false;ui.removeCallbacks(tick);if(model!=null)saveLabels();super.onPause();
    }
    private final Runnable tick=new Runnable(){public void run(){
        if(visible){draw();ui.postDelayed(this,500);}
    }};
    private void button(Button b,boolean enabled,boolean primary){
        b.setEnabled(enabled);b.setTextColor(!enabled?0xff718396:primary?0xff051722:WHITE);
        b.setBackgroundColor(!enabled?0xff172332:primary?ICE:b.isPressed()?0xff385471:0xff243951);
    }
    private void draw(){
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
