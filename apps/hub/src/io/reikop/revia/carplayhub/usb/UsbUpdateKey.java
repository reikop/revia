// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.carplayhub.usb;

/**
 * Public half of the USB update key (RSA 2048, X.509 SubjectPublicKeyInfo DER, SHA-256
 * e15ac2acc3bc2b1621c447e717653402031e0954dc94fd810dd9ae6860e4cebf). The private half signs manifest.txt
 * (scripts/usb_update.py); it is not in this repository. Distinct from the APK signing key on purpose (UsbBundle).
 */
public final class UsbUpdateKey {
    private UsbUpdateKey() {}
    public static final String DER = "30820122300d06092a864886f70d01010105000382010f003082010a0282010100b29c4b2f1095c4759f61c7a6b135d0d4d70c698c861e83147fe85f3cb1f0e8edac9002febe667aa60ecc0bb0f0dc151798961e91d7d122002d20070ea9cec84523203bac23bb658b7d7a88f8f6aad63213fd9a1d1249f0e67dbae719f849bc0338456dfe8f9cb09e149ae873513276a1ce8472cbb244dd92c64b6cb60326a60a594c020ad53b0053ce2195e72094b9d9d626187f520d45b306653dd999bf2b721238a958640e28ab35c79dba3d20e83417cf4c7b18f971f37574e49af4f2c15090687857c23cf8567a1d7877d791a02d183e412485b04fce293ce38b6665bf79ddd0f2376446c8e478fa5caf1031f209a99a06d15e0b37271d97c81d946f8f5b0203010001";
}
