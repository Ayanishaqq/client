
Java

package com.nebula.auth;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES-GCM file token storage. Requires a master password (prompted by UI)
 * stored nowhere. User enters it at startup to unlock tokens.
 */
public class AesFileTokenStore implements TokenStore {
    private static final String ALGO = "AES";
    private static final String CIPHER = "AES/GCM/NoPadding";
    private static final int GCM_TAG = 128;
    private static final int IV_LEN = 12;
    private static final int SALT_LEN = 16;

    private final Path storeDir;
    private final char[] masterPassword;

    public AesFileTokenStore(Path storeDir, char[] masterPassword) throws IOException {
        this.storeDir = storeDir;
        this.masterPassword = masterPassword;
        if (!Files.exists(storeDir)) Files.createDirectories(storeDir);
    }

    @Override
    public void save(String key, String value) throws Exception {
        byte[] salt = random(SALT_LEN);
        SecretKeySpec keySpec = deriveKey(masterPassword, salt);
        byte[] iv = random(IV_LEN);

        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG, iv));
        byte[] ct = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));

        ByteBuffer bb = ByteBuffer.allocate(4 + salt.length + 4 + iv.length + ct.length);
        bb.putInt(salt.length).put(salt);
        bb.putInt(iv.length).put(iv);
        bb.put(ct);

        Path f = storeDir.resolve(safe(key) + ".bin");
        Files.write(f, bb.array(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Override
    public String load(String key) throws Exception {
        Path f = storeDir.resolve(safe(key) + ".bin");
        if (!Files.exists(f)) return null;
        byte[] bytes = Files.readAllBytes(f);
        ByteBuffer bb = ByteBuffer.wrap(bytes);
        int saltLen = bb.getInt();
        byte[] salt = new byte[saltLen]; bb.get(salt);
        int ivLen = bb.getInt();
        byte[] iv = new byte[ivLen]; bb.get(iv);
        byte[] ct = new byte[bb.remaining()]; bb.get(ct);

        SecretKeySpec keySpec = deriveKey(masterPassword, salt);

        Cipher cipher = Cipher.getInstance(CIPHER);
        cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG, iv));
        byte[] pt = cipher.doFinal(ct);
        return new String(pt, StandardCharsets.UTF_8);
    }

    @Override
    public void delete(String key) throws Exception {
        Path f = storeDir.resolve(safe(key) + ".bin");
        Files.deleteIfExists(f);
    }

    private static byte[] random(int len) {
        byte[] b = new byte[len];
        new SecureRandom().nextBytes(b);
        return b;
    }

    private static SecretKeySpec deriveKey(char[] pass, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(pass, salt, 120_000, 256);
        return new SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).getEncoded(), ALGO);
    }

    private static String safe(String key) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(key.getBytes(StandardCharsets.UTF_8));
    }
}
