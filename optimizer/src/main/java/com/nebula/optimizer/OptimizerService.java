
Java

package com.nebula.optimizer;

import java.util.List;
import java.util.Map;

public class OptimizerService {
    public List<JvmPreset> presets() {
        return List.of(
                new JvmPreset("low", "Low-end", "2GB mem, conservative GC", 512, 2048,
                        Map.of("ikvm", "false")),
                new JvmPreset("mid", "Balanced", "4GB mem, G1 GC", 1024, 4096,
                        Map.of("XX:+UseG1GC","true")),
                new JvmPreset("high", "High-end", "6-8GB mem, G1 + tuned", 4096, 8192,
                        Map.of("XX:+UseG1GC","true","XX:+UnlockExperimentalVMOptions","true"))
        );
    }
}
Module: cleaner
