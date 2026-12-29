// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package com.lge.ivi.message;

/** Compile-only subset of the typed LG notification. */
public final class DatcPe05 extends com.lge.ivi.IVIMessage {
    public int datcParkingBrake,datcLowFuelWarn;
    public int datcDrSeatWarmerDisp,datcPsSeatWarmerDisp,datcDrVentSeatDisp,datcPsVentSeatDisp;
    public int datcRearAutoDisp,datcRearBlowerDisp,datcRrDefLed,datcSyncDisp;
}
