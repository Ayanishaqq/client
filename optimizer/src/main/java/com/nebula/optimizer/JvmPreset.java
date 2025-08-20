
Java

package com.nebula.optimizer;

import java.util.Map;

public class JvmPreset {
    public final String id;
    public final String name;
    public final String description;
    public final int minMemMb;
    public final int maxMemMb;
    public final Map<String,String> systemProps;

    public JvmPreset(String id, String name, String description, int minMemMb, int maxMemMb, Map<String, String> systemProps) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.minMemMb = minMemMb;
        this.maxMemMb = maxMemMb;
        this.systemProps = systemProps;
    }
}
