// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

/** One explicit choice. A slot with a known size need not have a usable CAN field. */
final class Gen5Profile {
    final String id, model, variant, lengths;
    final int auxiliary;
    private final int[] addresses;

    Gen5Profile(String id, String model, String variant, int auxiliary, String lengths, int... pairs) {
        this.id = id;
        this.model = model;
        this.variant = variant;
        this.auxiliary = auxiliary;
        this.lengths = lengths;
        addresses = new int[lengths.length()];
        for (int i = 0; i < pairs.length; i += 2) addresses[pairs[i]] = pairs[i + 1];
    }

    int address(int slot) { return addresses[slot]; }
    int size(int slot) { return lengths.charAt(slot) - '0'; }

    int slot(int address) {
        if (address != 0)
            for (int i = 0; i < addresses.length; i++) if (addresses[i] == address) return i;
        return -1;
    }

    /** No implicit substitution for a choice missing from the new vehicle's table. */
    int speedAddress(String source) {
        int id = "".equals(source) ? 0x4f1 : "ems".equals(source) ? 0x316 : "tcu".equals(source) ? 0x112 : 0;
        return slot(id) >= 0 ? id : 0;
    }
}
