// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import static io.reikop.revia.i18n.UiText.t;
import io.reikop.revia.i18n.UiText;

import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import io.reikop.revia.navipatch.BluetoothPatchService;
import io.reikop.revia.navipatch.BluetoothPatchStatus;

/** Local opt-in only. Neither a broadcast nor a web request can nominate a phone. */
public final class PanPanel extends Activity implements Runnable {
    private final Handler ui=new Handler();
    private PhoneFace face;
    private LinearLayout actions;
    private String last="",buttons="";
    private final List<BluetoothDevice> devices=new ArrayList<BluetoothDevice>();
    /** What a tap on each face row does. */
    private final Runnable[] taps=new Runnable[4];
    /** Our own next screen takes over: the floating window stays down meanwhile. */
    private boolean handoff;
    public static String phoneName(Context c){return Wake.name(c);}
    public static Bundle summary(Context c,boolean details){
        Bundle b=AutoPan.summary(c,details);
        b.putBoolean("updateReady",Ota.enabled());
        long[] counts=b.getLongArray("traffic");
        if(counts!=null){
            b.putString("total",InternetUsage.format(counts[0]+counts[1]));
            b.putString("received",InternetUsage.format(counts[0]));
            b.putString("sent",InternetUsage.format(counts[1]));
        }
        return b;
    }
    public static void setAutomatic(Context c,boolean on){
        if(!Wake.setAutomatic(c,on))Toast.makeText(c,t("자동 연결 설정을 저장하지 못했습니다."),Toast.LENGTH_SHORT).show();
    }
    public static void refresh(Context c){WebSession.ensure(c);AutoPan.refresh(c);}

    public void onCreate(Bundle state){
        super.onCreate(state);
        io.reikop.revia.i18n.LanguageSettings.init(this);
        FrameLayout root=new FrameLayout(this);root.setBackgroundColor(OtaFace.BG);
        face=new PhoneFace(this);
        face.tap=new PhoneFace.Tap(){public void row(int i){if(taps[i]!=null)taps[i].run();}};
        root.addView(face,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout top=new LinearLayout(this);
        FrameLayout.LayoutParams at=new FrameLayout.LayoutParams(320,46,Gravity.TOP|Gravity.RIGHT);
        at.setMargins(0,13,24,0);root.addView(top,at);
        if(Ota.supported(this))small(top,t("앱 업데이트"),1.4f,new Runnable(){public void run(){handoff=true;startActivity(new Intent(PanPanel.this,OtaScreen.class));}});
        else small(top,io.reikop.revia.i18n.UiText.t("차량 데이터 수집"),1.6f,new Runnable(){public void run(){
            handoff=true;
            startActivity(new Intent(PanPanel.this,AnalysisScreen.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
        }});
        small(top,t("닫기"),1,new Runnable(){public void run(){finish();}});
        actions=new LinearLayout(this);
        FrameLayout.LayoutParams bar=new FrameLayout.LayoutParams(-1,70,Gravity.BOTTOM);
        bar.setMargins(24,0,24,20);root.addView(actions,bar);
        setContentView(root);
    }
    /** 블루투스 패치 progress, from its own process. */
    private final BroadcastReceiver patch=new BroadcastReceiver(){public void onReceive(Context c,Intent i){
        try{if(!BluetoothPatchService.busy(PanPanel.this)&&BluetoothPatchStatus.pan(PanPanel.this))refresh(PanPanel.this);}
        catch(RuntimeException systemGone){/* the package manager restarting: the next broadcast or draw asks again */}
        draw();
    }};
    public void onResume(){
        super.onResume();Wake.ensure(this);
        handoff=false;FloatService.stop(this);   // the dashboard's own screen, as the dashboard itself
        registerReceiver(patch,new IntentFilter(BluetoothPatchService.ACTION_STATUS));
        last="";buttons="";run();
    }
    public void onPause(){
        ui.removeCallbacks(this);unregisterReceiver(patch);
        if(!handoff)FloatService.startIfOn(this);
        super.onPause();
    }
    public void run(){draw();ui.postDelayed(this,750);}

    private void openPatch(){
        if(VehicleProduct.lg(Build.PRODUCT)){draw();return;}
        handoff=true;startActivity(new Intent(this,BtPatchScreen.class));
    }
    private static boolean updating(){return Ota.busy()||Ota.state==Ota.State.FETCH;}
    private void confirmLgPan(final boolean enable){
        if(updating())return;
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle(t(enable?"LG PAN 켜기":"LG PAN 복원"))
            .setMessage(enable?t("정차 후 순정 블루투스의 PAN 서비스만 켭니다. 휴대폰 연결과 인터넷은 따로 확인합니다."):
                    t("PAN을 기본 설정으로 돌립니다. 휴대폰 인터넷 연결이 끊길 수 있습니다. 페어링은 유지됩니다."))
            .setNegativeButton(android.R.string.cancel,null)
            .setPositiveButton(android.R.string.ok,new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface dialog,int which){
                    if(updating()||isFinishing())return;
                    boolean ok=LgPan.change(PanPanel.this,enable);
                    if(ok&&enable)Wake.ensure(PanPanel.this);
                    if(ok&&!enable)stopService(new Intent(PanPanel.this,AutoPan.class));
                    Toast.makeText(PanPanel.this,!ok?t("PAN 설정을 확인할 수 없습니다."):
                            enable?t("PAN 서비스 켜짐 · 휴대폰 연결을 확인하세요."):t("PAN 기본 설정을 복원했습니다."),
                            Toast.LENGTH_LONG).show();
                    draw();
                }
            }).create();
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setFilterTouchesWhenObscured(true);
    }
    private void lgUnavailable(LgPan.State state){
        PhoneFace f=face;
        boolean offer=state==LgPan.State.OFFER,restore=state==LgPan.State.OWNED;
        f.headline=t("LG 블루투스 인터넷 공유");
        f.detail=offer?t("순정 PAN 서비스가 꺼져 있습니다."):
            state==LgPan.State.NO_PERMISSION?t("내비에서 PAN 설정 변경 권한을 허용하지 않았습니다."):
            t("순정 PAN 서비스를 사용할 수 없습니다.");
        f.caption=t("인터넷 공유");f.value="OFF";f.sub="PAN";f.level=0;f.busy=false;
        f.accent=f.detailColor=OtaFace.AMBER;f.warn=true;
        f.rows[0].set(t("블루투스 인터넷 공유"),t("꺼짐"),OtaFace.AMBER,0);f.count=1;
        f.note=t("LG 차량 신호와 GPS 계기판은 PAN 없이 사용할 수 있습니다.");
        List<String> labels=new ArrayList<String>();
        if(!last.isEmpty())labels.add("기기 선택 해제"+(updating()?"~":""));
        labels.add("목록 다시 확인");
        if(offer||restore)labels.add((offer?"*LG PAN 켜기":"LG PAN 복원")+(updating()?"~":""));
        showActions(labels.toArray(new String[labels.size()]));
    }
    private static boolean on(BluetoothAdapter a){try{return a!=null&&a.isEnabled();}catch(RuntimeException e){return false;}}
    /** The patch has this screen's attention while it runs and while internet sharing is off. */
    private boolean patchNeeded(BluetoothAdapter adapter){
        if(BluetoothPatchService.busy(this))return true;
        try{return on(adapter)&&!AutoPan.supported(this);}catch(RuntimeException e){return false;}
    }
    /** The 블루투스 패치 row: its value and colour, and whether it opens the patch screen. */
    private PhoneFace.Row patchRow(PhoneFace.Row r,BluetoothAdapter adapter){
        if(VehicleProduct.lg(Build.PRODUCT))
            return r.set(t("LG PAN 서비스"),on(adapter)?t("켜짐"):t("꺼짐"),OtaFace.WHITE,0);
        BluetoothPatchStatus s;
        try{s=BluetoothPatchStatus.read(this);}catch(RuntimeException systemGone){return r.set(t("블루투스 패치"),t("확인 중"),OtaFace.ICE,0);}
        if(BluetoothPatchService.busy(this)){
            int p=BluetoothPatchService.percent(this);
            return r.set(t("블루투스 패치"),t("진행 중")+(p>=0?" · "+p+"%":""),OtaFace.ICE,1);
        }
        if(!on(adapter))return r.set(t("내비 블루투스"),t("꺼짐"),OtaFace.AMBER,0);
        if(patchNeeded(adapter)){
            if(s.state==BluetoothPatchStatus.NO_BT||s.state==BluetoothPatchStatus.OTHER_UPDATE)return r.set(t("블루투스 패치"),t("사용할 수 없음"),OtaFace.AMBER,1);
            return r.set(t("블루투스 패치"),BluetoothPatchService.failed(this)?t("설치 실패 · 다시 시도"):t("설치 필요"),OtaFace.AMBER,1);
        }
        if(s.state==BluetoothPatchStatus.PATCHED)return r.set(t("블루투스 패치"),"v"+s.version+t(" 사용 중"),OtaFace.WHITE,1);
        if(s.state==BluetoothPatchStatus.OUTDATED||s.state==BluetoothPatchStatus.FACTORY_CHANGED)return r.set(t("블루투스 패치"),t("업데이트 있음"),OtaFace.AMBER,1);
        return r.set(t("블루투스 인터넷 공유"),t("사용 가능"),OtaFace.WHITE,0);
    }

    private void draw(){
        last=Wake.phone(this);
        BluetoothAdapter adapter=null;
        try{adapter=BluetoothAdapter.getDefaultAdapter();}catch(RuntimeException ignored){}
        Arrays.fill(taps,null);
        PhoneFace f=face;
        LgPan.State lg=VehicleProduct.lg(Build.PRODUCT)?LgPan.inspect(this):null;
        boolean need=patchNeeded(adapter),busy=BluetoothPatchService.busy(this);
        if(lg!=null&&need){lgUnavailable(lg);return;}
        Runnable patch=new Runnable(){public void run(){openPatch();}};
        String[] labels;
        if(!last.isEmpty()){
            Bundle b=summary(this,true);
            final boolean auto=b.getBoolean("automatic"),running=b.getBoolean("running");
            String stage=b.getString("stage","");
            boolean verified=running&&"인터넷 연결됨".equals(AutoPan.health);
            boolean trouble=need||"RETRY".equals(stage)||"BUSY".equals(stage)||"PAN_DISABLED".equals(stage)
                ||(running&&("NETWORK".equals(Ota.netError)||"휴대폰 인터넷 확인 필요".equals(AutoPan.health)));
            String name=Wake.name(this);
            f.headline=name.isEmpty()?t("선택한 휴대폰"):name;
            f.detail=need?t("블루투스 인터넷 공유가 꺼져 있습니다"):running?UiText.status(AutoPan.message):auto?t("연결 준비 중"):t("수동 연결 대기");
            f.warn=trouble;f.accent=verified?OtaFace.MINT:trouble?OtaFace.AMBER:OtaFace.ICE;
            f.detailColor=need||trouble?OtaFace.AMBER:verified?OtaFace.MINT:OtaFace.ICE;
            f.level=need?0:level(stage,verified);
            f.busy=!need&&running&&!verified&&!trouble&&f.level<.86f;
            if(verified){f.value="✓";f.sub=b.getString("total",t("연결됨"));}
            else{f.caption=need?t("인터넷 공유"):t("휴대폰 인터넷");f.value=need?"OFF":word(stage,running);f.sub="PAN";}
            String info=!running||AutoPan.health.isEmpty()?t("휴대폰 연결 후 확인"):"NETWORK".equals(Ota.netError)?AutoPan.recoveryHint():AutoPan.health;
            f.rows[0].set(t("인터넷"),UiText.status(info),verified?OtaFace.MINT:trouble&&running?OtaFace.AMBER:OtaFace.WHITE,0);
            f.rows[1].set(t("계기판 앱 사용량"),b.containsKey("total")?b.getString("total")+t("  ·  받음 ")+b.getString("received")+t(" · 보냄 ")+b.getString("sent"):"—",OtaFace.WHITE,0);
            f.rows[2].set(t("시동 시 자동 연결"),auto?t("켜짐"):t("꺼짐"),auto?OtaFace.MINT:SOFT,2);f.rows[2].on=auto;
            taps[2]=new Runnable(){public void run(){setAutomatic(PanPanel.this,!auto);draw();}};
            if(patchRow(f.rows[3],adapter).kind==1)taps[3]=patch;
            f.count=4;
            f.note=need?t("블루투스 패치를 설치하면 휴대폰 인터넷을 쓸 수 있습니다."):
                auto?t("휴대폰의 개인용 핫스팟 또는 블루투스 테더링을 켜 주세요. 사용량은 추정치입니다."):
                running?t("이번 연결은 유지됩니다. 다음 시동부터 직접 연결하세요."):t("선택한 휴대폰을 기억합니다. 필요할 때 직접 연결하세요.");
            boolean pause=Ota.busy()||Ota.state==Ota.State.FETCH;
            String retry=auto?"연결 다시 확인":!running?"지금 연결":AutoPan.online?"연결 끊기":"연결 취소";
            labels=new String[]{DIAG,"기기 선택 해제"+(pause?"~":""),need?"*블루투스 패치":"*"+retry+(pause?"~":"")};
        }else{
            f.caption=t("휴대폰");f.value=need?"OFF":t("선택");f.sub="PAN";f.level=0;f.busy=false;
            f.accent=OtaFace.ICE;f.detailColor=SOFT;f.warn=true;
            f.note=t(OtaFace.DATA_NOTICE)+t(" 다운로드와 설치는 내비에서 직접 선택하세요.");
            devices.clear();f.count=0;
            if(need){
                f.headline=t("블루투스 인터넷 공유가 꺼져 있습니다");
                f.detail=t("순정 블루투스는 이 기능이 꺼져 있습니다. 패치로 켤 수 있습니다.");
                patchRow(f.rows[0],adapter);taps[0]=patch;f.count=1;
            }else if(!on(adapter)){
                f.headline=t("내비의 블루투스를 켜 주세요");f.detail=t("블루투스가 켜지면 페어링된 휴대폰이 여기에 나옵니다.");
            }else{
                Set<BluetoothDevice> paired=null;
                try{paired=adapter.getBondedDevices();}catch(RuntimeException ignored){}
                if(paired!=null)devices.addAll(paired);
                if(devices.isEmpty()){
                    f.headline=t("페어링된 휴대폰이 없습니다");f.detail=t("순정 블루투스 설정에서 휴대폰을 먼저 페어링하세요.");
                }else{
                    f.headline=t("자동 연결할 휴대폰");
                    f.detail=t("선택하면 시동 때 블루투스로 인터넷에 연결하고 새 버전을 확인합니다.");
                    for(int i=0;i<devices.size()&&i<4;i++){
                        final BluetoothDevice d=devices.get(i);
                        String n=d.getName(),id=d.getAddress();
                        f.rows[i].set(n==null?"Bluetooth":n,"··· "+id.substring(id.length()-5)+t("   선택"),OtaFace.ICE,1);
                        taps[i]=new Runnable(){public void run(){
                            if(!Wake.phone(PanPanel.this).isEmpty()){draw();return;}
                            try{if(Wake.enable(PanPanel.this,d)){draw();return;}}catch(RuntimeException ignored){}
                            Toast.makeText(PanPanel.this,t("휴대폰 페어링 상태를 확인하세요."),Toast.LENGTH_SHORT).show();
                        }};
                    }
                    f.count=Math.min(4,devices.size());
                }
            }
            labels=need?new String[]{DIAG,"목록 다시 확인","*"+(busy?"진행 상황 보기":"블루투스 패치")}:new String[]{DIAG,"*목록 다시 확인"};
        }
        if(lg==LgPan.State.OWNED){
            labels=Arrays.copyOf(labels,labels.length+1);
            labels[labels.length-1]="LG PAN 복원"+(updating()?"~":"");
        }
        showActions(labels);
    }
    private void showActions(String[] labels){
        face.refresh();
        String key=Arrays.toString(labels);
        if(!key.equals(buttons)){buttons=key;actions(labels);}
    }
    private static final int SOFT=PhoneFace.SOFT;
    /** Always in the bar: a call, music or internet problem can be reported from here in every state. */
    private static final String DIAG="진단 보내기";
    private static float level(String stage,boolean verified){
        if(verified)return 1f;
        if("PAN_IP".equals(stage))return .86f;
        if("PAN_DHCP".equals(stage))return .72f;
        if("PAN_DEVICE".equals(stage))return .6f;
        if("PAN_CONNECT".equals(stage))return .45f;
        if("PAN_BIND".equals(stage))return .25f;
        if("RETRY".equals(stage)||"BUSY".equals(stage))return .3f;
        return .08f;
    }
    private static String word(String stage,boolean running){
        if(!running)return t("대기");
        if("PAN_IP".equals(stage))return t("확인");
        if("PAN_DHCP".equals(stage)||"PAN_DEVICE".equals(stage))return t("주소");
        if("PAN_CONNECT".equals(stage))return t("연결");
        if("PAN_BIND".equals(stage))return t("준비");
        if("RETRY".equals(stage))return t("재시도");
        if("BUSY".equals(stage))return t("사용 중");
        if("OFF".equals(stage))return t("꺼짐");
        if("PAN_DISABLED".equals(stage))return "OFF";
        return t("대기");
    }

    /** The bottom bar: "*" marks the main action, a trailing "~" one held while an update downloads or installs. */
    private void actions(String[] labels){
        actions.removeAllViews();
        for(String raw:labels){
            final boolean primary=raw.startsWith("*"),held=raw.endsWith("~");
            final String label=raw.replace("*","").replace("~","");
            TextView t=button(t(label),primary,22);
            t.setEnabled(!held);t.setAlpha(held?.5f:1f);
            t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){act(label);}});
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,primary?1.85f:1);
            if(actions.getChildCount()>0)p.leftMargin=14;
            actions.addView(t,p);
        }
    }
    private void act(String label){
        boolean pause=Ota.busy()||Ota.state==Ota.State.FETCH;
        if(label.equals(DIAG)){handoff=true;startActivity(new Intent(this,DiagScreen.class));}
        else if(label.equals("LG PAN 켜기"))confirmLgPan(true);
        else if(label.equals("LG PAN 복원"))confirmLgPan(false);
        else if(label.equals("블루투스 패치")||label.equals("진행 상황 보기"))openPatch();
        else if(label.equals("목록 다시 확인"))draw();
        else if(label.equals("기기 선택 해제")){if(!pause&&Wake.disable(this))draw();}
        else if(!pause){
            if(!Wake.automatic(this)&&AutoPan.running())stopService(new Intent(this,AutoPan.class));
            else refresh(this);
            draw();
        }
    }
    private TextView button(String label,boolean primary,int size){
        TextView t=new TextView(this);
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,size);t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setText(label);t.setGravity(Gravity.CENTER);t.setSingleLine(true);
        t.setTextColor(primary?OtaFace.BG:OtaFace.WHITE);
        StateListDrawable states=new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},OtaScreen.shape(primary?0xff659bba:0xff32485a));
        GradientDrawable idle=OtaScreen.shape(primary?OtaFace.ICE:0xff101d28);
        if(!primary)idle.setStroke(1,0xff365166);
        states.addState(new int[]{},idle);
        t.setBackgroundDrawable(states);t.setFilterTouchesWhenObscured(true);t.setFocusable(true);
        return t;
    }
    private void small(LinearLayout row,String label,float weight,final Runnable tap){
        TextView t=button(label,false,18);
        t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){tap.run();}});
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,weight);
        if(row.getChildCount()>0)p.leftMargin=10;
        row.addView(t,p);
    }
}
