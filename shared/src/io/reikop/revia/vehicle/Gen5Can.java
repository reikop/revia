// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

/**
 * Stateless field layouts for identified CAN payloads. A caller must establish the
 * route and units for its car first. A C7 record number or LG IVI message is not a CAN ID.
 * No cached values, vehicle selection, freshness policy or Android dependencies here.
 */
public final class Gen5Can {
    private Gen5Can() {}

    private static int le16(byte[] b, int offset) {
        return (b[offset] & 255) | ((b[offset + 1] & 255) << 8);
    }

    /** Unpopulated slots would otherwise show a large offset as a sensor reading. */
    private static boolean empty(byte[] b) {
        for (byte value : b) if (value != 0) return false;
        return true;
    }

    /** CLU11 (0x4F1). The unit bit is independent of the nine speed bits. */
    public static boolean miles(byte[] b) {
        return b != null && b.length == 4 && (b[2] & 2) != 0;
    }

    public static float speedKmh(byte[] b) {
        if (b == null || b.length != 4) return Float.NaN;
        int raw = le16(b, 1) & 511;
        if (raw == 511) return Float.NaN;
        return raw * 0.5f * (miles(b) ? 1.609344f : 1f);
    }

    /** EMS11 (0x316). */
    public static float rpm(byte[] b) {
        if (b == null || b.length != 8) return Float.NaN;
        int raw = le16(b, 2);
        return raw == 65535 ? Float.NaN : raw * 0.25f;
    }

    /** EMS11.VS and TCU12.VS_TCU are separate, explicitly selected km/h sources. */
    public static float controllerKmh(int address, byte[] b) {
        if (b == null || b.length != 8 || (address != 0x316 && address != 0x112)) return Float.NaN;
        int raw = b[address == 0x316 ? 6 : 2] & 255;
        return raw == 255 ? Float.NaN : raw;
    }

    /** EMS12. Accelerator demand and the throttle plate are different measurements. */
    public static float pedalPercent(byte[] b) {
        if (b == null || b.length != 8 || b[6] == -1) return Float.NaN;
        return (b[6] & 255) * 0.3906f;
    }

    public static float throttlePercent(byte[] b) {
        if (b == null || b.length != 8) return Float.NaN;
        int raw = b[5] & 255;
        // The rounded table constants give 100.0000078 for the last full-scale step.
        if (raw < 32 || raw > 245) return Float.NaN;
        return raw == 32 ? 0 : raw == 245 ? 100 : (float)(raw * 0.4694836 - 15.0234742);
    }

    /** BAT11. A flagged sensor invalidates both readings. */
    private static boolean batteryValid(byte[] b) {
        return b != null && b.length == 8 && ((b[6] | b[7]) & 0x80) == 0 && !empty(b);
    }

    public static float batterySoc(byte[] b) {
        return batteryValid(b) && (b[2] & 255) <= 100 ? b[2] & 255 : Float.NaN;
    }

    public static float batteryVolts(byte[] b) {
        if (!batteryValid(b)) return Float.NaN;
        int raw = le16(b, 3) & 0x3fff;
        return raw > 12000 ? Float.NaN : raw * 0.001f + 6;
    }

    /** CLU15 position, not an engaged gear. Map only the four documented one-hot codes. */
    public static float selector(byte[] b) {
        if (b == null || b.length != 8) return Float.NaN;
        switch ((b[1] >>> 1) & 15) {
            case 1: return 0; // P
            case 2: return 1; // R
            case 4: return 2; // N
            case 8: return 3; // D
            default: return Float.NaN;
        }
    }

    /** DATC11.CR_Datc_OutTempC. */
    public static float ambientC(byte[] b) {
        if (b == null || b.length != 8 || b[3] == -1 || empty(b)) return Float.NaN;
        return (b[3] & 255) * 0.5f - 41;
    }

    /** Only YRS11 is documented in degrees/s. The ESP12 yaw code has no confirmed unit. */
    public static float yawDegreesPerSecond(byte[] b) {
        if (b == null || b.length != 8 || empty(b)) return Float.NaN;
        int raw = le16(b, 0);
        return raw == 65535 ? Float.NaN : (raw - 32768) * 0.005f;
    }

    /** CLU12 (0x5B0). Preserve tenths without rounding a large odometer to float. */
    public static int odometerTenths(byte[] b) {
        if (b == null || b.length != 4) return -1;
        int raw = le16(b, 0) | ((b[2] & 255) << 16);
        return raw == 0xffffff ? -1 : raw;
    }

    /** CGW1 (0x541). Raw switch position only. Engine running is a separate observation. */
    public static int ignitionSwitch(byte[] b) {
        return b == null || b.length != 8 || (b[0] & 255) == 255 ? -1 : b[0] & 7;
    }

    /** WHL_SPD11 (0x386), FL, FR, RL, RR. Mask out checksum and counter bits. */
    public static float wheelKmh(byte[] b, int wheel) {
        if (b == null || b.length != 8 || wheel < 0 || wheel > 3) return Float.NaN;
        int raw = le16(b, wheel * 2) & 0x3fff;
        return raw >= 16352 ? Float.NaN : raw * 0.03125f;
    }

    /** SAS11 (0x2B0), signed, positive to the left. */
    public static float steeringDegrees(byte[] b) {
        if (b == null || b.length != 5) return Float.NaN;
        int raw = (short) le16(b, 0);
        return raw == 0x7fff ? Float.NaN : raw * 0.1f;
    }

    public static float steeringSpeed(byte[] b) {
        if (b == null || b.length != 5 || b[2] == -1) return Float.NaN;
        return (b[2] & 255) * 4;
    }

    /** ESP12 (0x220). */
    public static float brakeBar(byte[] b) {
        if (b == null || b.length != 8) return Float.NaN;
        int raw = (le16(b, 3) >>> 2) & 0xfff;
        return raw == 0xfff ? Float.NaN : raw * 0.1f;
    }

    /** ESP12. Convert hundredths of m/s² to the dashboard's G, retaining the source sign. */
    public static float accelerationG(byte[] b, boolean longitudinal) {
        if (b == null || b.length != 8 || empty(b)) return Float.NaN;
        int raw = longitudinal ? le16(b, 1) >>> 5 : le16(b, 0) & 0x7ff;
        return raw == 0x7ff ? Float.NaN : (raw - 1023) * 0.01f / 9.80665f;
    }
}
