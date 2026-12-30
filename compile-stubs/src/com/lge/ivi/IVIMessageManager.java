// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package com.lge.ivi;

/** Public listener signatures only. The head unit supplies the implementation. */
public class IVIMessageManager {
    public static IVIMessageManager getInstance(android.content.Context context){throw new UnsupportedOperationException();}
    public void registerIVIMessageListener(int[] ids,OnIVIMessageListener listener){throw new UnsupportedOperationException();}
    public void unregisterIVIMessageListener(OnIVIMessageListener listener){throw new UnsupportedOperationException();}
}
