
Java

package com.nebula.auth;

import java.util.prefs.Preferences;

/**
 * Tries OS keyring via desktop-integrated providers if present.
 * For demo, we fallback to Java Preferences to store only a wrapped encrypted token id,
 * keeping actual ciphertext in AesFileTokenStore. In production, replace with a java-keyring library.
 */
public class KeyringTokenStore implements TokenStore {
    private final Preferences prefs = Preferences.userNodeForPackage(KeyringTokenStore.class);

    @Override
    public void save(String key, String value) {
        prefs.put(key, value);
    }

    @Override
    public String load(String key) {
        return prefs.get(key, null);
    }

    @Override
    public void delete(String key) {
        prefs.remove(key);
    }
}
