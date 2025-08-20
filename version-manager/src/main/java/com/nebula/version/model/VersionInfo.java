
Java

package com.nebula.version.model;

import java.util.List;

public class VersionInfo {
    public final String id;
    public final String type; // release, snapshot, old_beta, old_alpha
    public final String url;  // URL to version manifest json

    public VersionInfo(String id, String type, String url) {
        this.id = id;
        this.type = type;
        this.url = url;
    }

    public String toString() { return id + " (" + type + ")"; }
}
