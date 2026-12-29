// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package com.lge.ivi.carinfo;

/** Compile-time signatures only. The optional com.lge.ivi library supplies the implementation. */
public class CarInfoManager {
    public static CarInfoManager getInstance(){throw new UnsupportedOperationException();}
    public String getCarIF(){throw new UnsupportedOperationException();}
    public void registerCarIFListener(ICarIFListener listener){throw new UnsupportedOperationException();}
    public void unRegisterCarIFListener(ICarIFListener listener){throw new UnsupportedOperationException();}
}
