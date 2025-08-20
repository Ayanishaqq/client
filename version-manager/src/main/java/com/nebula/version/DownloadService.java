
Java

package com.nebula.version;

import okhttp3.*;
import java.io.*;
import java.nio.file.*;

public class DownloadService {
    private final OkHttpClient http = new OkHttpClient();

    public void downloadTo(String url, Path dest) throws IOException {
        Request req = new Request.Builder().url(url).build();
        try (Response res = http.newCall(req).execute()) {
            if (!res.isSuccessful()) throw new IOException("Download failed: " + res);
            try (InputStream in = res.body().byteStream()) {
                Files.createDirectories(dest.getParent());
                Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
}
