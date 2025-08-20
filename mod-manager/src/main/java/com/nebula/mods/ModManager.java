
Java

package com.nebula.mods;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

public class ModManager {
    private final OkHttpClient http = new OkHttpClient();

    public List<ModEntry> compatible(List<ModEntry> all, String mcVersion) {
        return all.stream().filter(m -> m.mcVersions == null || m.mcVersions.contains(mcVersion) || m.mcVersions.contains("any"))
                .collect(Collectors.toList());
    }

    public Path install(Path instanceDir, ModEntry entry) throws Exception {
        Path mods = instanceDir.resolve("mods");
        Files.createDirectories(mods);
        Path dest = mods.resolve(entry.id + "-" + entry.version + ".jar");

        if (entry.downloadUrl == null || entry.downloadUrl.isBlank()) {
            throw new IllegalStateException("No download URL for " + entry.name + ". Enable external APIs or add bundle.");
        }

        Request req = new Request.Builder().url(entry.downloadUrl).build();
        try (Response res = http.newCall(req).execute()) {
            if (!res.isSuccessful()) throw new IOException("Failed to download: " + entry.name);
            try (InputStream in = res.body().byteStream()) {
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
        }

        if (entry.sha256 != null && !entry.sha256.isBlank()) {
            String sum = sha256(dest);
            if (!sum.equalsIgnoreCase(entry.sha256)) {
                Files.deleteIfExists(dest);
                throw new SecurityException("Checksum mismatch for " + entry.name);
            }
        }

        return dest;
    }

    public void setEnabled(Path instanceDir, String modFileName, boolean enabled) throws IOException {
        Path f = instanceDir.resolve("mods").resolve(modFileName);
        if (!Files.exists(f)) return;
        if (enabled) {
            if (f.toString().endsWith(".disabled")) {
                Files.move(f, f.resolveSibling(f.getFileName().toString().replace(".disabled","")), StandardCopyOption.REPLACE_EXISTING);
            }
        } else {
            if (!f.toString().endsWith(".disabled")) {
                Files.move(f, f.resolveSibling(f.getFileName().toString() + ".disabled"), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private static String sha256(Path file) throws Exception {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            in.transferTo(new DigestOutputStream(OutputStream.nullOutputStream(), md));
            return HexFormat.of().formatHex(md.digest());
        }
    }

    private static class DigestOutputStream extends FilterOutputStream {
        private final MessageDigest md;

        public DigestOutputStream(OutputStream out, MessageDigest md) {
            super(out);
            this.md = md;
        }

        @Override public void write(int b) { md.update((byte)b); }
        @Override public void write(byte[] b, int off, int len) { md.update(b, off, len); }
    }
}
