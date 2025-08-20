
Java

package com.nebula.version;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Minimal vanilla launcher: downloads a version JSON and client.jar, libraries,
 * natives extraction, and launches Minecraft with provided args.
 * This is simplified and may not cover 100% of historical versions.
 */
public class LauncherService {
    private final ObjectMapper mapper = new ObjectMapper();

    public record LaunchConfig(
            String versionId,
            Path gameDir,
            Path javaBin,
            int maxMemMb,
            String username,
            String uuid,
            String accessToken, // "0" for offline
            Map<String,String> extraJvm
    ) {}

    public Process launch(LaunchConfig cfg, String versionManifestUrl) throws Exception {
        // Directories
        Path libsDir = cfg.gameDir.resolve("libraries");
        Path versionsDir = cfg.gameDir.resolve("versions");
        Path assetsDir = cfg.gameDir.resolve("assets");
        Files.createDirectories(libsDir);
        Files.createDirectories(versionsDir);
        Files.createDirectories(assetsDir);

        // Fetch version json
        String verId = cfg.versionId;
        Path verJsonPath = versionsDir.resolve(verId).resolve(verId + ".json");
        Files.createDirectories(verJsonPath.getParent());
        if (!Files.exists(verJsonPath))
            new DownloadService().downloadTo(versionManifestUrl, verJsonPath);
        JsonNode vj = mapper.readTree(Files.readString(verJsonPath));

        // Determine main class and arguments
        String mainClass = vj.get("mainClass").asText();
        List<String> classpath = new ArrayList<>();

        // Download libraries
        for (JsonNode lib : vj.get("libraries")) {
            JsonNode downloads = lib.get("downloads");
            if (downloads == null) continue;
            if (downloads.has("artifact")) {
                JsonNode a = downloads.get("artifact");
                String url = a.get("url").asText();
                Path path = cfg.gameDir.resolve(a.get("path").asText());
                new DownloadService().downloadTo(url, path);
                classpath.add(path.toString());
            }
            // (optional) natives - omitted for brevity
        }

        // Download client.jar
        JsonNode clientDownload = vj.get("downloads").get("client");
        String clientUrl = clientDownload.get("url").asText();
        Path clientJar = versionsDir.resolve(verId).resolve(verId + ".jar");
        new DownloadService().downloadTo(clientUrl, clientJar);
        classpath.add(clientJar.toString());

        // Build args
        List<String> jvmArgs = new ArrayList<>();
        jvmArgs.add(cfg.javaBin.toString());
        jvmArgs.add("-Xmx" + cfg.maxMemMb + "M");
        jvmArgs.add("-Djava.library.path=" + versionsDir.resolve(verId).resolve("natives").toAbsolutePath());
        if (cfg.extraJvm != null) {
            cfg.extraJvm.forEach((k,v)-> jvmArgs.add("-D" + k + "=" + v));
        }
        jvmArgs.add("-cp");
        jvmArgs.add(classpath.stream().collect(Collectors.joining(File.pathSeparator)));
        jvmArgs.add(mainClass);

        // Handle args styles
        List<String> gameArgs = new ArrayList<>();
        if (vj.has("arguments")) {
            // modern
            JsonNode arguments = vj.get("arguments").get("game");
            for (JsonNode a : arguments) {
                if (a.isTextual()) gameArgs.add(a.asText());
                else if (a.has("rules")) {
                    // Simplified: ignore conditional rules
                    JsonNode v = a.get("value");
                    if (v.isTextual()) gameArgs.add(v.asText());
                    else if (v.isArray()) v.forEach(x-> gameArgs.add(x.asText()));
                }
            }
        } else if (vj.has("minecraftArguments")) {
            // legacy
            gameArgs.addAll(Arrays.asList(vj.get("minecraftArguments").asText().split(" ")));
        }

        Map<String, String> subst = Map.of(
            "auth_player_name", cfg.username,
            "version_name", verId,
            "game_directory", cfg.gameDir.toAbsolutePath().toString(),
            "assets_root", cfg.gameDir.resolve("assets").toAbsolutePath().toString(),
            "assets_index_name", vj.get("assets").asText(),
            "auth_uuid", cfg.uuid,
            "auth_access_token", cfg.accessToken,
            "user_type", "msa",
            "version_type", vj.get("type").asText()
        );

        List<String> full = new ArrayList<>(jvmArgs);
        for (String a : gameArgs) {
            String replaced = a;
            for (Map.Entry<String,String> e : subst.entrySet()) {
                replaced = replaced.replace("${" + e.getKey() + "}", e.getValue());
            }
            full.add(replaced);
        }

        ProcessBuilder pb = new ProcessBuilder(full);
        pb.directory(cfg.gameDir.toFile());
        pb.redirectErrorStream(true);
        return pb.start();
    }
}
