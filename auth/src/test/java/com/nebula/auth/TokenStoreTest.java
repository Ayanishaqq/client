
Java

package com.nebula.auth;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class TokenStoreTest {
    @Test
    void testEncryptDecrypt() throws Exception {
        Path tmp = Files.createTempDirectory("nebula-test");
        AesFileTokenStore store = new AesFileTokenStore(tmp, "pass1234".toCharArray());
        store.save("k", "v123");
        assertEquals("v123", store.load("k"));
        store.delete("k");
        assertNull(store.load("k"));
    }
}
Module: version-manager
