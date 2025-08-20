
Java

package com.nebula.version;

import com.nebula.version.model.VersionInfo;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class VersionManager {
    private final MojangManifestService mojang = new MojangManifestService();

    public List<VersionInfo> getAllVersions() throws IOException {
        return mojang.listVersions();
    }

    public List<VersionInfo> getSorted() throws IOException {
        return getAllVersions().stream().sorted(Comparator.comparing(v -> v.id)).collect(Collectors.toList());
    }

    public VersionInfo findById(String id) throws IOException {
        return getAllVersions().stream().filter(v -> v.id.equals(id)).findFirst().orElse(null);
    }
}
