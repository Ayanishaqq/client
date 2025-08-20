
Java

package com.nebula.version;

import com.nebula.version.model.VersionInfo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ManifestParseTest {
    @Test
    void listVersions() throws Exception {
        List<VersionInfo> v = new MojangManifestService().listVersions();
        assertTrue(v.size() > 0);
    }
}
Module: mod-manager
