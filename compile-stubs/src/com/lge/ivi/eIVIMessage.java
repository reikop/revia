// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package com.lge.ivi;

/** Names only. IDs are resolved by the installed library. */
public enum eIVIMessage {
    PERIODIC_AVN_STATUS,
    CAN_GW_CHASSIS_PE_1,
    CAN_CLU_PE_01,
    CAN_GW_IPM_PE_1,
    CAN_CLU_P_05,
    DATC_PE_05,
    DATC_P_B_01,
    DATC_P_2,
    GW_DATC_P_5,
    DATC_PE_02,
    DATC_PE_03,
    DATC_PE_04;
    public int getID(){throw new UnsupportedOperationException();}
}
