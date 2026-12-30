// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.common;

import android.net.LocalSocket;
import android.net.LocalSocketAddress;
import android.os.SystemClock;
import io.reikop.revia.dashboard.CommonSignals;
import java.io.IOException;
import java.io.InputStream;

/** One foreground subscription to an already running fanout. No handshake, writes or reconnect loop. */
final class SignalReader implements Runnable {
    private final LocalSocket socket=new LocalSocket();
    private final CommonSignals parser=new CommonSignals();
    private volatile boolean stopped;
    void start(){new Thread(this,"revia-preview").start();}
    void stop(){
        stopped=true;
        // Some Android LocalSocket implementations raise IOException for ordinary read timeouts.
        // Interrupt the blocking read explicitly, so a temporary gap only expires the displayed data.
        try{if(socket.isConnected())socket.shutdownInput();}catch(IOException ignored){}
        try{socket.close();}catch(IOException ignored){}
    }
    boolean unavailable(){return stopped;}
    CommonSignals.Reading snapshot(long now){return stopped?null:parser.snapshot(now);}
    public void run(){
        try{
            if(stopped)return;
            socket.connect(new LocalSocketAddress("hscan_mux",LocalSocketAddress.Namespace.ABSTRACT));
            InputStream input=socket.getInputStream();
            byte[] buffer=new byte[4096];
            while(!stopped){
                int n=input.read(buffer);
                if(n<0)break;
                if(n>0&&!stopped)parser.accept(buffer,n,SystemClock.elapsedRealtime());
            }
        }catch(IOException unavailable){/* This device may have no fanout. */}
        catch(RuntimeException denied){/* GPS remains independent. */}
        finally{stop();}
    }
}
