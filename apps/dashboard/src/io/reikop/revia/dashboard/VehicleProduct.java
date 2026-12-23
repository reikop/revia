// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.
package io.reikop.revia.dashboard;

/** A head unit family can suggest a vehicle model, never an individual car or model year. */
public final class VehicleProduct {
    private VehicleProduct(){}
    public static boolean analysis(String product){return !"jsn_kr".equals(product);}
    static String suggested(String product){return "pd_kr".equals(product)?"i30 PD":"";}
}
