// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package com.lge.ivi;

/** Public listener signatures only. The head unit supplies the implementation. */
public class IVIMessageManager {
    public static IVIMessageManager getInstance(android.content.Context context){throw new UnsupportedOperationException();}
    public void registerIVIMessageListener(int[] ids,OnIVIMessageListener listener){throw new UnsupportedOperationException();}
    public void unregisterIVIMessageListener(OnIVIMessageListener listener){throw new UnsupportedOperationException();}
}
