
Java

package com.nebula.mods;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;

public class ModCatalog {
    private final ObjectMapper mapper = new ObjectMapper();

    public List<ModEntry> loadCurated() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/curated_mods.json")) {
            return mapper.readValue(in, new TypeReference<List<ModEntry>>() {});
        }
    }
}
