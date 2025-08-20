
Java

package com.nebula.injector.agent;

import java.nio.file.Path;
import java.util.prefs.Preferences;

/**
 * Stores per-instance overlay toggles. The launcher writes these settings
 * before launch; the agent can read them to enable components.
 */
public class AgentConfig {
    public static boolean isEnabled(String key) {
        return Preferences.userRoot().node("nebula/overlay").getBoolean(key, false);
    }
    public static Path overlayConfigPath(String instanceId) {
        return Path.of(System.getProperty("user.home"), ".nebula", "instances", instanceId, "overlay.json");
    }
}
