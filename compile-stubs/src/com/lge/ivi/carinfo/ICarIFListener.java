// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package com.lge.ivi.carinfo;

/** Compile-time signatures only. No Binder transactions are implemented or packaged here. */
public interface ICarIFListener extends android.os.IInterface {
    void onACCInfo(int value);
    void onETCStatusChangeInfo(int mode,int value);
    void onPeriodicAVNStatusInfo(int speed,int illPwm);
    abstract class Stub extends android.os.Binder implements ICarIFListener {
        public android.os.IBinder asBinder(){return this;}
    }
}
