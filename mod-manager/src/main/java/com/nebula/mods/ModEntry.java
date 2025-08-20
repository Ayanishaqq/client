
Java

package com.nebula.mods;

import java.util.List;

public class ModEntry {
    public String id;
    public String name;
    public String author;
    public String description;
    public List<String> mcVersions;
    public String loader; // fabric|forge|quilt|any
    public String version;
    public String sha256;
    public String downloadUrl; // optional
}
