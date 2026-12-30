// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.SystemClock;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.TreeSet;
import java.util.UUID;
import static io.reikop.revia.i18n.UiText.t;

/** One private preference file, excluded from settings exports. No radio/device identifiers. */
public final class Usage {
    private Usage(){}
    static final int ACTIVE=2, APP=3, PHONE=4, SUCCESS=5, FAILURE=6;
    private static final int[] LIMIT={1,1,1,2000,2000,100,100};
    private static final long DAY=86400000L;
    private static volatile long generation;
    private static long lastWebEnd=-1;
    private static boolean web;
    private static SharedPreferences prefs(Context c){
        return c.getSharedPreferences("revia_usage_v1",Context.MODE_PRIVATE);
    }
    static boolean enabled(Context c){
        try{return prefs(c).getBoolean("consent",false);}
        catch(RuntimeException unavailable){return false;}
    }
    private static String random(){return UUID.randomUUID().toString().replace("-","");}
    static String model(String product){
        for(String name:new String[]{"jsn","pd","js","adpe","tlfl","qx"})
            if((name+"_kr").equals(product))return name;
        return "other";
    }
    static String date(long ms){
        SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("Asia/Seoul"));
        return format.format(new Date(ms));
    }
    public static void settings(final Activity activity){
        final boolean enabled=enabled(activity);
        String message=t("선택 사항입니다. 월마다 바뀌는 무작위 값과 날짜, 앱 버전, 차종 분류, 설치 확인·첫 사용·활성 여부, 휴대폰·웹앱 연결 수와 OTA 설치 결과를 휴대폰 인터넷으로 reikop.io에 보냅니다.")
            +"\n\n"+t("차대번호, 위치, 전화번호는 보내지 않습니다. 서버는 통신 IP를 볼 수 있습니다. 전송 대기는 최대 8일, 서버 기록은 40일입니다. 설정에서 끄면 대기 자료가 삭제됩니다.");
        new AlertDialog.Builder(activity)
            .setTitle(enabled?t("익명 통계 · 켜짐"):t("익명 통계 · 꺼짐"))
            .setMessage(message).setNegativeButton(t("취소"),null)
            .setPositiveButton(enabled?t("참여 중단"):t("동의하고 참여"),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface dialog,int which){
                    boolean saved=choose(activity,!enabled);
                    Toast.makeText(activity,saved?(enabled?t("익명 통계 · 꺼짐"):t("익명 통계 · 켜짐")):
                        t("설정을 저장하지 못했습니다"),Toast.LENGTH_SHORT).show();
                }
            }).show();
    }
    static synchronized boolean choose(Context c,boolean enabled){
        SharedPreferences p=prefs(c);
        if(enabled==p.getBoolean("consent",false))return true;
        generation++;
        web=false;lastWebEnd=-1;
        // Keep only local completion markers so opting in again cannot create another first run.
        SharedPreferences.Editor edit=p.edit().clear().putBoolean("consent",enabled)
            .putBoolean("started",p.getBoolean("started",false))
            .putInt("installed",p.getInt("installed",-1));
        boolean saved=edit.commit();
        if(!saved){p.edit().clear().commit();return false;}
        if(enabled)record(c,ACTIVE);
        return true;
    }
    static synchronized void viewer(Context c,boolean open){
        if(!enabled(c)||open==web)return;
        long now=SystemClock.elapsedRealtime();
        web=open;
        if(!open){lastWebEnd=now;return;}
        // Brief reconnects when the browser changes transport count as the same session.
        record(c,lastWebEnd<0||now-lastWebEnd>=30000?APP:ACTIVE);
    }
    static synchronized String attempt(Context c){
        if(!enabled(c))return "";
        String id=random();
        prefs(c).edit().putString("pending_attempt",id).apply();
        return id;
    }
    static synchronized void result(Context c,String attempt,boolean success){
        if(attempt!=null&&!attempt.isEmpty())write(c,success?SUCCESS:FAILURE,attempt);
    }
    static synchronized void record(Context c,int event){write(c,event,"");}

    // Keys are day/version. Keep acknowledged totals so a later event never resets a server counter.
    private static void prune(SharedPreferences p,SharedPreferences.Editor edit,String today,String cutoff){
        for(String k:p.getAll().keySet()){
            if((k.startsWith("r:")||k.startsWith("q:"))&&k.length()>=12){
                String d=k.substring(2,12);
                if(d.compareTo(cutoff)<0||d.compareTo(today)>0)edit.remove(k);
            }else if(k.startsWith("m:")&&(k.substring(2).compareTo(cutoff.substring(0,7))<0||
                    k.substring(2).compareTo(today.substring(0,7))>0))edit.remove(k);
        }
    }
    private static void write(Context c,int event,String attempt){
        try{
            SharedPreferences p=prefs(c);
            if(!p.getBoolean("consent",false))return;
            if(!attempt.isEmpty()&&!attempt.equals(p.getString("pending_attempt","")))return;
            PackageInfo info=c.getPackageManager().getPackageInfo(c.getPackageName(),0);
            if(info.versionName==null||!info.versionName.matches("[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}"))return;
            long now=System.currentTimeMillis();
            String today=date(now), month="m:"+today.substring(0,7), key=today+":"+info.versionName;
            SharedPreferences.Editor edit=p.edit();
            prune(p,edit,today,date(now-7*DAY));
            String old=p.getString("r:"+key,"0,0,0,0,0,0,0");
            String[] parts=old.split(",");
            int[] n=new int[LIMIT.length];
            for(int i=0;i<n.length;i++)n[i]=Integer.parseInt(parts[i]);
            // Count only a package Android actually installed. One confirmation per observed version.
            if(p.getInt("installed",-1)!=info.versionCode){
                n[0]=1;edit.putInt("installed",info.versionCode);
            }
            if(event==ACTIVE||event==APP){
                n[ACTIVE]=1;
                if(!p.getBoolean("started",false)){
                    n[1]=1;edit.putBoolean("started",true);
                }
            }
            n[event]=Math.min(LIMIT[event],n[event]+1);
            String counts=n[0]+","+n[1]+","+n[2]+","+n[3]+","+n[4]+","+n[5]+","+n[6];
            if(!p.contains(month))edit.putString(month,random());
            if(!old.equals(counts))edit.putString("r:"+key,counts).putBoolean("q:"+key,true);
            // Android may stop this process immediately after an OTA replacement.
            if(!attempt.isEmpty())edit.remove("pending_attempt").commit();
            else edit.apply();
        }catch(Exception ignored){/* Optional reporting cannot interrupt the dashboard or installation. */}
    }

    interface Sender {boolean send(String body)throws Exception;}
    private static final class Snapshot {
        final String key,counts,body;
        Snapshot(String key,String counts,String tag){
            this.key=key;this.counts=counts;
            body="[\""+key.substring(0,10)+"\",\""+tag+"\",\""+key.substring(11)+"\",\""+
                model(Build.PRODUCT)+"\","+counts+"]";
        }
    }
    private static synchronized Snapshot next(Context c,long epoch){
        SharedPreferences p=prefs(c);
        if(epoch!=generation||!p.getBoolean("consent",false))return null;
        long now=System.currentTimeMillis();
        SharedPreferences.Editor edit=p.edit();
        prune(p,edit,date(now),date(now-7*DAY));edit.apply();
        for(String k:new TreeSet<String>(p.getAll().keySet())){
            if(!k.startsWith("q:"))continue;
            String key=k.substring(2), tag=p.getString("m:"+key.substring(0,7),"");
            String counts=p.getString("r:"+key,"");
            if(key.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}:[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}")
                &&tag.matches("[0-9a-f]{32}")&&counts.matches("[01],[01],[01],\\d{1,4},\\d{1,4},\\d{1,3},\\d{1,3}"))
                return new Snapshot(key,counts,tag);
        }
        return null;
    }
    static void flush(Context c,Sender sender){
        final long epoch=generation;
        try{
            // Never hold the settings lock during I/O. A newer count must survive an older acknowledgement.
            for(int i=0;i<2;i++){
                Snapshot s=next(c,epoch);
                if(s==null||generation!=epoch||!sender.send(s.body))return;
                synchronized(Usage.class){
                    SharedPreferences p=prefs(c);
                    if(generation!=epoch||!s.counts.equals(p.getString("r:"+s.key,"")))return;
                    p.edit().remove("q:"+s.key).apply();
                }
            }
        }catch(Exception ignored){/* Retry unchanged totals on the next phone connection. */}
    }
}
