
Java

package com.nebula.cleaner;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicLong;

public class CleanerService {
    public long clearCaches(Path gameDir) throws IOException {
        AtomicLong bytes = new AtomicLong();
        Path assets = gameDir.resolve("assets");
        if (Files.exists(assets)) {
            Files.walk(assets).filter(Files::isRegularFile).forEach(p-> {
                try { bytes.addAndGet(Files.size(p)); Files.delete(p);} catch(Exception ignored){}
            });
        }
        return bytes.get();
    }

    public long trimLogs(Path gameDir, int keepLast) throws IOException {
        Path logs = gameDir.resolve("logs");
        if (!Files.exists(logs)) return 0;
        var files = Files.list(logs).filter(Files::isRegularFile).sorted().toList();
        long deleted = 0;
        for (int i=0; i<files.size()-keepLast; i++) {
            try { Files.deleteIfExists(files.get(i)); deleted++; } catch(Exception ignored){}
        }
        return deleted;
    }
}
Module: docs (placeholder Gradle module)
