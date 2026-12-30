// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.vehicle.DriveSignals;

/** Exact captured250902 stream framing; never interprets arbitrary bytes as CAN IDs. */
final class HscanFrameDecoder {
    /** The exact-length payload is borrowed for this call only. Copy it if it must outlive record(). */
    interface Sink { void record(int function, byte[] data, long receivedAt); }
    private static final int[] HEADER = {255, 11, 142, 1, 139, 199, 1, 0};
    private final byte[] frame = new byte[264];
    private final byte[][] payloads = new byte[9][];
    // Borrowed only during the callback. Analysis needs unknown slots too, after full validation.
    interface Frames { void valid(byte[] frame,long time); }
    interface ContinuousFrames extends Frames { void gap(); }
    private final Frames frames;
    private final Sink sink;
    private int used;
    private boolean driveActive;
    HscanFrameDecoder(Sink sink) { this.sink = sink; frames = null; }
    private HscanFrameDecoder(Frames frames) { this.frames = frames; sink = null; }
    static HscanFrameDecoder analysis(Frames frames) { return new HscanFrameDecoder(frames); }
    void setDriveActive(boolean active) { driveActive = active; }
    void reset() { used = 0; gap(); }
    private void gap() {
        if (frames instanceof ContinuousFrames) ((ContinuousFrames) frames).gap();
    }

    void accept(byte[] data, int offset, int length, long receivedAt) {
        if (offset < 0 || length < 0 || offset > data.length - length) throw new IndexOutOfBoundsException();
        for (int i = offset; i < offset + length; i++) {
            frame[used++] = data[i];
            // Past the header the prefix cannot change until bytes are dropped, and that path checks it below.
            if (used <= HEADER.length) while (used > 0 && !prefix()) discardFirst();
            if (used != frame.length) continue;
            int checksum = 0;
            for (byte b : frame) checksum ^= b & 255;
            if (checksum == 0) {
                if (!batch(receivedAt)) gap();
                used = 0;
            } else {
                discardFirst();
                while (used > 0 && !prefix()) discardFirst();
            }
        }
    }

    private boolean prefix() {
        for (int i = 0; i < Math.min(used, HEADER.length); i++)
            if ((frame[i] & 255) != HEADER[i]) return false;
        return true;
    }
    private void discardFirst() { gap(); used--; System.arraycopy(frame, 1, frame, 0, used); }

    private boolean batch(long receivedAt) {
        if ((frame[8] & 255) != 0xc7) return false;
        int count = (frame[9] & 255) | ((frame[10] & 255) << 8);
        if (count == 0 || count > 84) return false;
        int offset = 11;
        // Validate the complete batch before publishing any values.
        for (int i = 0; i < count; i++) {
            if (offset + 2 > 263) return false;
            int size = frame[offset + 1] & 255;
            if (size < 1 || size > 8 || offset + 2 + size > 263) return false;
            offset += 2 + size;
        }
        for (int i = offset; i < 263; i++) if (frame[i] != 0) return false;
        if (frames != null) {
            frames.valid(frame, receivedAt);
            return true;
        }
        offset = 11;
        for (int i = 0; i < count; i++) {
            int function = frame[offset++] & 255, size = frame[offset++] & 255;
            if (((function == 7 || function == 0x22 || function == 0x23 || function == 0x5a || function == 0x6e) && size == 8)
                || (function == 0x53 && size == 5)
                || ((function == 0x10 || function == 0x5d) && size == 4) || (function == 0x76 && size == 6)
                || (size == 8 && (function == 0x12 || function == 0x20 || function == 0x24
                    || function == 0x2b || function == 0x2c || function == 0x2d || function == 0x73))
                || (driveActive && DriveSignals.accepts(function, size))) {
                byte[] value = payloads[size];
                if (value == null) payloads[size] = value = new byte[size];
                System.arraycopy(frame, offset, value, 0, size);
                sink.record(function, value, receivedAt);
            }
            offset += size;
        }
        return true;
    }
}
