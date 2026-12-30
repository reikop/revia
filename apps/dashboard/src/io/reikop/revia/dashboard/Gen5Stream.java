// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.vehicle.Telemetry;

/**
 * Trial reader for a user-selected layout. A complete sequential copy table spans
 * multiple C7 frames. Never infer a vehicle or a signal from a single slot.
 */
final class Gen5Stream implements HscanFrameDecoder.ContinuousFrames {
    private final Gen5Profile profile;
    private final int speedAddress;
    private final Telemetry target;
    private final byte[][] values;
    private final long[] times;
    private int next;
    private long first;

    Gen5Stream(Gen5Profile profile, Telemetry target, int speedAddress) {
        this.profile = profile;
        this.speedAddress = speedAddress;
        this.target = target;
        values = new byte[profile.lengths.length()][];
        times = new long[values.length];
        for (int n = 0; n < values.length; n++) {
            int address = profile.address(n);
            // EMS11 also supplies RPM, regardless of the selected speed source.
            if (address != 0 && (address == speedAddress || (address != 0x4f1 && address != 0x112)))
                values[n] = new byte[profile.size(n)];
        }
    }

    public void gap() { next = 0; }

    // HscanFrameDecoder has already checked bounds, XOR, padding, and every record size.
    public void valid(byte[] frame, long at) {
        if (next != 0 && (at < first || at - first > 1000)) gap();
        int count = frame[9] & 255;
        int pos = 11;
        for (int i = 0; i < count; i++) {
            int n = frame[pos++] & 255, size = frame[pos++] & 255;
            if (n >= values.length || size != profile.size(n)) { gap(); return; }
            if (n == 0) { next = 0; first = at; }
            if (next == n) {
                if (values[n] != null) {
                    System.arraycopy(frame, pos, values[n], 0, size);
                    times[n] = at;
                }
                next++;
            } else if (next != 0 && !(next == values.length && i == count - 1 && n == profile.auxiliary)) {
                // A conditional copy may follow the table. Its slot is not always the last one.
                gap();
                return;
            }
            pos += size;
        }
        if (next != values.length) return;
        gap();
        synchronized (target) {
            for (int n = 0; n < values.length; n++)
                if (values[n] != null) target.gen5Can(profile.address(n), values[n], times[n], speedAddress);
        }
    }
}
