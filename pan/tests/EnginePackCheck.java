// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.dashboard;

import io.reikop.revia.vehicle.EnginePackZip;
import io.reikop.revia.vehicle.EngineSamplePack;
import io.reikop.revia.vehicle.RecordedEngine;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

/** Opt-in online check. Use the dashboard's own downloader, pins and installer on a host. */
public final class EnginePackCheck {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("Expected curl and CA bundle paths");
        ReleaseHttp.Route host = new ReleaseHttp.Route() {
            public boolean valid() { return true; }
            public List<String> binding() { return Collections.emptyList(); }
        };
        ReleaseHttp client = new ReleaseHttp(new File(args[0]), new File(args[1]), host, new InternetUsage());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        client.fetch(EnginePackService.RELEASE, ReleaseHttp.PACK, EnginePackService.BYTES, out, () -> false);
        byte[] data = out.toByteArray();
        String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        if (data.length != EnginePackService.BYTES || !EnginePackService.SHA256.equals(hash))
            throw new AssertionError("Engine pack size or SHA-256 mismatch");
        Path temp = Files.createTempDirectory("revia-sound-check-");
        try {
            File folder = EngineSamplePack.folder(temp.toFile());
            int count = EnginePackZip.install(data, folder);
            for (int p = 0; p < RecordedEngine.IDS.length; p++) EngineSamplePack.open(folder, p);
            System.out.println("Verified " + data.length + " bytes, SHA-256 " + hash + ", " + count
                    + " files and " + RecordedEngine.IDS.length + " engine profiles");
        } finally {
            try (Stream<Path> paths = Files.walk(temp)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }
}
