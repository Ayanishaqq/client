
Java

package com.nebula.version;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nebula.version.model.VersionInfo;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MojangManifestService {
    private static final String MANIFEST = "https://launchermeta.mojang.com/mc/game/version_manifest_v2.json";
    private final OkHttpClient http = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<VersionInfo> listVersions() throws IOException {
        Request req = new Request.Builder().url(MANIFEST).build();
        try (Response res = http.newCall(req).execute()) {
            if (!res.isSuccessful()) throw new IOException("Manifest fetch failed: " + res);
            JsonNode root = mapper.readTree(res.body().string());
            List<VersionInfo> out = new ArrayList<>();
            for (JsonNode v : root.get("versions")) {
                out.add(new VersionInfo(v.get("id").asText(), v.get("type").asText(), v.get("url").asText()));
            }
            return out;
        }
    }
}
