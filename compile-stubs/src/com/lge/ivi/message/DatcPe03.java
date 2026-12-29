// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package com.lge.ivi.message;

/** Compile-only subset of the typed LG notification. */
public final class DatcPe03 extends com.lge.ivi.IVIMessage {
    public int datcAcDisp,datcHeatDisp,datcAutoDisp,datcDualDisp,datcIntakeDisp,datcDriverOnlyDisp;
    public int datcMainBlowerDisp,datcSubBlowerDisp,datcFrDefLed,datcAdsDisp,datcCo2Warning;
    public int datcAqsDisp,datcIonClean,datcSmartVentDisp,datcModeDisp,datcPsModeDisp,datcTempUnit;
}
