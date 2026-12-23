// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package io.reikop.revia.dashboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import android.os.*;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import io.reikop.revia.i18n.LanguageSettings;
import io.reikop.revia.i18n.UiText;
import io.reikop.revia.navipatch.DiagReport;
import java.io.*;
import java.net.SocketTimeoutException;
import java.security.SecureRandom;
import java.util.concurrent.Executors;
import java.util.concurrent.Executor;

/** In-app collection for other head units. Never start the JSN client or make an ECU request. */
public final class AnalysisScreen extends Activity {
    private static final Executor WORK=Executors.newSingleThreadExecutor();
    private static final int WHITE=0xffeef6ff,MUTED=0xffb0c3d5,ICE=0xff61dbff;
    private final Handler ui=new Handler();
    private SharedPreferences prefs;
    private File folder;
    private TextView status,counts,percent;
    private EditText model,year;
    private ProgressBar bar;
    private Button start,send,clear,phone;
    private AnalysisLog data;
    static volatile boolean sending;
    private volatile boolean stop;
    private boolean busy,recording,visible;
    private String message="";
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
        prefs=getSharedPreferences("vehicle_analysis",0);
        folder=new File(getFilesDir(),"analysis-v1");
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(0xff091321);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);root.setPadding(22,12,22,12);
        root.setFocusableInTouchMode(true);
        scroll.addView(root);
        LinearLayout header=row(root,64);
        cell(header,new TextView(this),t("차량 데이터 수집"),28,WHITE,2).setGravity(Gravity.CENTER_VERTICAL);
        cell(header,new TextView(this),Build.PRODUCT,19,ICE,1.4f);
        phone=action(header,"휴대폰 연결",1,new Runnable(){public void run(){
            saveLabels();startActivity(new Intent(AnalysisScreen.this,PanPanel.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
        }});
        LinearLayout fields=row(root,65);
        model=input(fields,"차종 (선택)",prefs.getString("model",VehicleProduct.suggested(Build.PRODUCT)),32,2);
        year=input(fields,"연식 (선택)",prefs.getString("year",""),4,1);
        year.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout gauge=row(root,64);
        percent=cell(gauge,new TextView(this),"0%",38,ICE,1);
        counts=cell(gauge,new TextView(this),"",21,WHITE,4);
        bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(AnalysisLog.TARGET);
        root.addView(bar,new LinearLayout.LayoutParams(-1,18));
        status=cell(row(root,50),new TextView(this),"",20,ICE,1);
        guidance=cell(row(root,76),new TextView(this),"",17,MUTED,1);
        guidance.setSingleLine(false);
        LinearLayout controls=row(root,69);
        clear=action(controls,"기록 삭제",1,new Runnable(){public void run(){confirm(false);}});
        start=action(controls,"수집 시작",1.4f,new Runnable(){public void run(){
            if(recording){stop=true;return;}
            saveLabels();runJob(RECORD);
        }});
        send=action(controls,"분석 자료 전송",1.5f,new Runnable(){public void run(){confirm(true);}});
        cell(row(root,36),new TextView(this),t("이 화면에서만 수집하며, 전송 전까지 내비에만 저장합니다."),15,MUTED,1);
        setContentView(scroll);
        root.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        runJob(LOAD);
    }
    private String value(EditText e){return e.getText().toString().trim();}
    private void saveLabels(){
        String name=value(model),date=value(year);
        if(AnalysisLog.validModel(name)&&AnalysisLog.validYear(date))
            prefs.edit().putString("model",name).putString("year",date).apply();
    }
    public void onResume(){
        super.onResume();FloatService.stop(this);visible=true;Wake.ensure(this);tick.run();
    }
    public void onPause(){
        visible=false;stop=true;ui.removeCallbacks(tick);saveLabels();super.onPause();
    }
    private final Runnable tick=new Runnable(){public void run(){
        if(visible){draw();ui.postDelayed(this,500);}
    }};
    private void button(Button b,boolean enabled,boolean primary){
        b.setEnabled(enabled);b.setTextColor(!enabled?0xff718396:primary?0xff051722:WHITE);
        b.setBackgroundColor(!enabled?0xff172332:primary?ICE:b.isPressed()?0xff385471:0xff243951);
    }
    private void draw(){
        boolean ready=data!=null&&data.ready(),broken=data!=null&&data.failed;
        int seconds=data==null?0:data.seconds;
        String receipt=prefs.getString("receipt","");
        bar.setProgress(seconds);percent.setText(seconds*100/AnalysisLog.TARGET+"%");
        counts.setText(seconds+" / "+AnalysisLog.TARGET+" s     "+t("수신 항목")+" "+(data==null?0:data.slots)
            +"     "+t("값 변화")+" "+(data==null?0:data.changes));
        String state=message;
        if(recording)state=t(data.received?"신호 3종과 값 변화 2종이 확인된 구간만 저장합니다":"차량 신호 수신 대기 중");
        if(state.isEmpty()){
            if(broken)state=t("기록 오류 · 삭제 후 다시 수집해 주세요");
            else if(!receipt.isEmpty())state=t("전송 완료")+" · "+receipt;
            else if(ready)state=t(Ota.address==null?"수집 완료 · 휴대폰 연결 후 전송하세요":"수집 완료 · 전송할 수 있습니다");
            else state=t(seconds==0?"정차 중 수집을 시작하세요":"수집 일시 정지 · 이어서 수집할 수 있습니다");
        }
        String help=receipt.isEmpty()?
            t("새 차종을 등록하려면 차량 신호를 수집해야 합니다.\n보내주신 데이터를 분석해 이 차량에서 계기판이 정상 작동하도록\n최대한 빠르게 지원하겠습니다."):
            t("데이터를 보내주셔서 감사합니다.\n차량 신호를 분석해 계기판이 정상 작동하도록 최대한 빠르게 지원하겠습니다.");
        if(!help.equals(guidance.getText()))guidance.setText(help);
        status.setText(state);
        button(phone,!busy,false);button(clear,!busy&&(seconds>0||broken),false);
        button(send,!busy&&ready&&!broken&&receipt.isEmpty()&&Ota.address!=null,ready);
        button(start,recording||(!busy&&!broken&&!ready),!ready);
        start.setText(t(recording?"일시 정지":ready?"수집 완료":seconds>0?"이어서 수집":"수집 시작"));
        model.setEnabled(!busy&&receipt.isEmpty());year.setEnabled(!busy&&receipt.isEmpty());
    }
    private void confirm(final boolean upload){
        if(upload){
            if(!AnalysisLog.validModel(value(model))){model.setError(t("차종명만 입력하세요"));return;}
            if(!AnalysisLog.validYear(value(year))){year.setError(t("연식은 네 자리로 입력하세요"));return;}
        }
        String description=upload?Build.PRODUCT+"  "+value(model)+"  "+value(year)+"\n\n"+
            t("내비 제품명, 입력한 차종·연식과 차량 원본 신호 60초를 reikop.io로 보냅니다. 미해석 신호에 차량 식별 정보가 포함될 수 있습니다. 휴대폰 데이터를 사용합니다."):
            t("내비에 저장된 수집 기록을 지울까요?");
        new AlertDialog.Builder(this).setTitle(t(upload?"분석 자료 전송":"기록 삭제")).setMessage(description)
            .setNegativeButton(t("취소"),null)
            .setPositiveButton(t(upload?"전송":"삭제"),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface dialog,int which){
                    if(!busy&&visible){saveLabels();runJob(upload?SEND:CLEAR);}
                }
            }).show();
    }
    private static final int LOAD=0,RECORD=1,CLEAR=2,SEND=3;
    private void runJob(final int job){
        busy=true;recording=job==RECORD;stop=false;
        if(recording)getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        message=t(job==SEND?"전송 중":"준비 중");
        final String name=value(model),date=value(year);
        final AnalysisLog log=new AnalysisLog(folder);
        data=log;
        draw();
        WORK.execute(new Runnable(){public void run(){
            String result="";
            try{
                if(job==CLEAR){
                    log.clear();
                    if(!prefs.edit().remove("receipt").remove("request").remove("labels").commit())throw new IOException();
                }else{
                    log.restore();
                    if(job==RECORD)result=readStream(log);
                    if(job==SEND){
                        sending=true;
                        try{upload(log,name,date);}finally{sending=false;}
                    }
                }
            }catch(Exception e){
                if(job==SEND)result=t("전송 실패 · 기록을 보관했습니다");
                else log.failed=true;
            }
            final String done=result;
            ui.post(new Runnable(){public void run(){
                busy=recording=false;message=done;
                if(!isFinishing()){
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    if(visible)draw();
                }
            }});
        }});
    }
    private String readStream(AnalysisLog log){
        LocalSocket socket=new LocalSocket();
        try{
            socket.connect(new LocalSocketAddress("hscan_mux",LocalSocketAddress.Namespace.ABSTRACT));
            socket.setSoTimeout(500);
            InputStream input=socket.getInputStream();
            byte[] buffer=new byte[4096];
            long progress=SystemClock.elapsedRealtime();
            while(!stop&&!log.ready()&&!log.failed){
                int n;
                try{n=input.read(buffer);}catch(SocketTimeoutException idle){n=0;}
                if(n<0)return t("차량 신호 연결이 끊겼습니다");
                long now=SystemClock.elapsedRealtime();
                int before=log.seconds;
                if(n>0&&!stop)log.decoder.accept(buffer,0,n,now);
                if(log.seconds!=before)progress=now;
                if(now-progress>15000)return t("유효한 신호가 부족합니다 · 시동과 수신 상태를 확인하세요");
            }
            return "";
        }catch(IOException|SecurityException e){return t("차량 신호에 연결할 수 없습니다");}
        finally{try{socket.close();}catch(IOException ignored){}}
    }
    private void upload(AnalysisLog log,String name,String date)throws Exception{
        String labels=name+"\n"+date;
        String id=prefs.getString("request","");
        if(id.isEmpty()||!labels.equals(prefs.getString("labels",""))){
            id=DiagReport.newId(new SecureRandom());
            if(!prefs.edit().putString("request",id).putString("labels",labels).commit())throw new IOException();
        }
        File tmp=new File(folder,"send.tmp");
        try{
            byte[] report=log.report(Build.PRODUCT,name,date,id);
            FileOutputStream out=new FileOutputStream(tmp);
            try{out.write(report);}finally{out.close();}
            Ota.linkClient().diag(tmp,id,new ReleaseFile.Stop(){public boolean stopped(){return Ota.address==null;}});
            if(!prefs.edit().putString("receipt",id).commit())throw new IOException();
        }finally{tmp.delete();}
    }
}
