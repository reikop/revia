// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package com.lge.ivi.message;

/** Compile-only subset of the typed LG notification. */
public final class PeriodicAvnStatus extends com.lge.ivi.IVIMessage {
    public int powerState,carIf1,carIf2,speed,illPwm,tempSensorAd11,tempSensorAd12,battVoltagAd;
}
