// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package com.lge.ivi.message;

/** Compile-only subset of the typed LG notification. */
public final class DatcPe03 extends com.lge.ivi.IVIMessage {
    public int datcAcDisp,datcHeatDisp,datcAutoDisp,datcDualDisp,datcIntakeDisp,datcDriverOnlyDisp;
    public int datcMainBlowerDisp,datcSubBlowerDisp,datcFrDefLed,datcAdsDisp,datcCo2Warning;
    public int datcAqsDisp,datcIonClean,datcSmartVentDisp,datcModeDisp,datcPsModeDisp,datcTempUnit;
}
