// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import android.app.Service;
import android.content.*;
import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import android.os.*;
import com.hkmc.micom.VehicleInfoListener;
import com.hkmc.micom.VehicleInfoManager;
import io.reikop.revia.navipatch.DiagReport;
import java.io.*;
import java.net.SocketTimeoutException;
import java.security.SecureRandom;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/** A single writer owns the passive stream, local records and upload. Only the private
 * SEND command, issued after confirmation, may contact the phone. */
public final class AnalysisService extends Service {
    static final int AUTO=0, PAUSE=1, RESUME=2, DELETE=3, SEND=4;
    static final String PREFS="vehicle_analysis";
    private static final Executor IO=Executors.newSingleThreadExecutor();
    static volatile AnalysisLog data;
    static volatile boolean recording,busy,checked,legacy,sending;
    static volatile String message="";
    private final Handler main=new Handler();
    private SharedPreferences prefs;
    private File folder;
    private int latest;
    private volatile int generation;
    private boolean running;
    private VehicleInfoManager vehicle;
    private volatile VehicleInfoListener listener;
    private volatile boolean ignition=true;

    static void ensure(Context c){
        if(!VehicleProduct.collect(Build.PRODUCT)||busy||recording||checked)return;
        if(data!=null){
            SharedPreferences prefs=c.getSharedPreferences(PREFS,0);
            if(data.failed||prefs.getBoolean("paused",false)||!prefs.getString("receipt","").isEmpty())return;
        }
        request(c,AUTO);
    }
    static void request(Context c,int command){
        if(!VehicleProduct.collect(Build.PRODUCT))return;
        try{
            if(c.startService(new Intent(c,AnalysisService.class).putExtra("command",command))!=null)return;
        }catch(RuntimeException unavailable){}
        message="수집 서비스를 시작할 수 없습니다";
    }
    public IBinder onBind(Intent intent){return null;}
    public void onCreate(){
        super.onCreate();
        prefs=getSharedPreferences(PREFS,0);
        folder=new File(getFilesDir(),"analysis-v2");
    }
    public int onStartCommand(Intent intent,int flags,int id){
        latest=id;
        if(!VehicleProduct.collect(Build.PRODUCT)){stopSelf(id);return START_NOT_STICKY;}
        final int job=intent==null?AUTO:intent.getIntExtra("command",AUTO);
        if(running&&(job==AUTO||busy))return START_STICKY;
        if(job==SEND&&(!canSend()||Ota.address==null)){
            if(!running)stopSelf(id);
            return START_NOT_STICKY;
        }
        final int token=++generation;
        running=busy=true;
        recording=checked=false;
        sending=job==SEND;
        message=sending?"전송 중":"준비 중";
        release();
        IO.execute(new Runnable(){public void run(){process(job,token);}});
        return START_STICKY;
    }
    static boolean canSend(){
        return checked&&!busy&&!sending&&data!=null&&data.ready()&&!data.failed;
    }
    private void process(int job,final int token){
        final AnalysisLog log=new AnalysisLog(folder);
        try{
            if(token!=generation)return;
            if(job==PAUSE||job==RESUME||job==DELETE){
                if(!prefs.edit().putBoolean("paused",job!=RESUME).commit())throw new IOException();
            }
            File old=new File(getFilesDir(),"analysis-v1");
            if(job==DELETE){
                log.clear();
                new AnalysisLog(old).clear();
                if(!prefs.edit().remove("receipt").remove("request").remove("labels").commit())throw new IOException();
            }
            legacy=new File(old,"0.bin").exists();
            log.restore();
            if(token!=generation)return;
            data=log;
            message="";
            if(!prefs.getString("receipt","").isEmpty())return;
            if(job==SEND){
                if(!log.ready())throw new IOException();
                try{upload(log,prefs.getString("model",""),prefs.getString("year",""));}
                catch(Exception failed){message="전송 실패 · 기록을 보관했습니다";checked=true;}
                return;
            }
            if(!log.ready()&&!prefs.getBoolean("paused",false)){
                main.post(new Runnable(){public void run(){
                    if(token!=generation)return;
                    recording=true;
                    subscribe();
                    busy=false;
                }});
                capture(log,token);
            }
            if(token==generation&&log.ready()){
                busy=true;recording=false;message="전송 자료 확인 중";
                // Re-read every file and check that one complete upload fits the server limit.
                log.report(Build.PRODUCT,"","","abcd2345");
                checked=true;message="";
            }
        }catch(IOException|RuntimeException|LinkageError invalid){
            log.failed=true;checked=false;data=log;message="";
        }finally{
            main.post(new Runnable(){public void run(){
                if(token!=generation)return;
                release();
                running=recording=sending=busy=false;
                stopSelf(latest);
            }});
        }
    }
    // Use the independent factory speed callback, never JSN offsets on an unknown vehicle.
    private final Runnable retry=new Runnable(){public void run(){if(recording)subscribe();}};
    private void subscribe(){
        try{
            com.hkmc.bcm.BCMManager power=(com.hkmc.bcm.BCMManager)com.hkmc.VehicleInfoManager
                .getInstance(this).getService(com.hkmc.VehicleInfoManager.BCM_SERVICE);
            if(power!=null)ignition=power.getIGNStatus();
        }catch(RuntimeException|LinkageError unavailable){/* Fresh speed and C7 are still required. */}
        if(vehicle==null)try{
            vehicle=new VehicleInfoManager(this);
            listener=new VehicleInfoListener(){public void onVehicleSpeedChanged(int value){
                AnalysisLog log=data;
                if(ignition&&recording&&log!=null&&listener==this)log.speed(value,SystemClock.elapsedRealtime());
            }};
            vehicle.addListener(listener);
        }catch(RuntimeException|LinkageError unavailable){release();}
        main.postDelayed(retry,3000);
    }
    private void release(){
        main.removeCallbacks(retry);
        try{if(vehicle!=null&&listener!=null)vehicle.removeListener(listener);}
        catch(RuntimeException|LinkageError ignored){}
        listener=null;vehicle=null;
    }
    private void capture(AnalysisLog log,int token){
        int delay=1000;
        while(generation==token&&!log.failed&&!log.ready()){
            LocalSocket socket=new LocalSocket();
            try{
                if(ignition){
                    socket.connect(new LocalSocketAddress("hscan_mux",LocalSocketAddress.Namespace.ABSTRACT));
                    socket.setSoTimeout(500);
                    InputStream input=socket.getInputStream();
                    byte[] buffer=new byte[4096];
                    long last=SystemClock.elapsedRealtime();
                    while(generation==token&&ignition&&!log.failed&&!log.ready()){
                        int n;
                        try{n=input.read(buffer);}catch(SocketTimeoutException idle){n=0;}
                        long now=SystemClock.elapsedRealtime();
                        if(n<0||now-last>15000)break;
                        if(n>0&&generation==token&&ignition){
                            log.decoder.accept(buffer,0,n,now);
                            if(log.received){last=now;delay=1000;}
                        }
                    }
                }
            }catch(IOException|SecurityException unavailable){/* reconnect after boot or wake */}
            finally{try{socket.close();}catch(IOException ignored){}log.disconnect();}
            for(int i=0;i<delay&&generation==token&&!log.ready()&&!log.failed;i+=250)SystemClock.sleep(250);
            delay=Math.min(delay*2,15000);
        }
    }
    public void onDestroy(){
        generation++;
        release();
        recording=busy=sending=false;
        super.onDestroy();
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
