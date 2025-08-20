
Java

package com.nebula.wardrobe;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.*;
import java.util.List;

public class WardrobeService {
    private final ObjectMapper mapper = new ObjectMapper();

    public List<Cosmetic> loadDefault() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/wardrobe/cosmetics.json")) {
            return mapper.readValue(in, new TypeReference<List<Cosmetic>>() {});
        }
    }

    public void saveInstanceSelection(Path instanceDir, List<Cosmetic> cosmetics) throws IOException {
        Path f = instanceDir.resolve("nebula-wardrobe.json");
        Files.writeString(f, mapper.writerWithDefaultPrettyPrinter().writeValueAsString(cosmetics));
    }
}
