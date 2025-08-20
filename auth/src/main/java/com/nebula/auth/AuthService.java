
Java

package com.nebula.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nebula.auth.model.Account;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.UUID;

public class AuthService {
    private final OkHttpClient http = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final TokenStore keyringStore;
    private final TokenStore encryptedFileStore;
    private final String clientId;

    public AuthService(TokenStore keyringStore, TokenStore encryptedFileStore, String clientId) {
        this.keyringStore = keyringStore;
        this.encryptedFileStore = encryptedFileStore;
        this.clientId = clientId;
    }

    public Account loginWithMicrosoftInteractive() throws Exception {
        String scope = "XboxLive.signin offline_access openid profile email";
        MicrosoftOAuth ms = new MicrosoftOAuth(http, clientId, scope);
        MicrosoftOAuth.DeviceCode code = ms.startDeviceCode();

        // UI should show this to user; for now, print/log
        System.out.println("[Microsoft] " + code.message());

        MicrosoftOAuth.TokenResponse token = ms.pollForToken(code.deviceCode(), code.interval());
        // Persist refresh token securely
        encryptedFileStore.save("ms_refresh_token", token.refreshToken());

        XboxLiveAuth xbl = new XboxLiveAuth();
        XboxLiveAuth.MinecraftTokens mcTokens = xbl.exchangeForMinecraft(token.accessToken());

        // probe profile
        Profile p = getMinecraftProfile(mcTokens.mcAccessToken());
        return new Account(Account.Type.MICROSOFT, p.name, p.id, mcTokens.mcAccessToken(), token.refreshToken(), mcTokens.expiresAt());
    }

    public Account refreshIfNeeded(Account acct) throws Exception {
        if (acct == null || acct.getRefreshToken() == null) return acct;
        if (!acct.isExpired()) return acct;

        String refresh = encryptedFileStore.load("ms_refresh_token");
        if (refresh == null) return acct;

        MicrosoftOAuth ms = new MicrosoftOAuth(http, clientId, "XboxLive.signin offline_access openid profile email");
        MicrosoftOAuth.TokenResponse token = ms.refresh(refresh);
        encryptedFileStore.save("ms_refresh_token", token.refreshToken());

        XboxLiveAuth xbl = new XboxLiveAuth();
        XboxLiveAuth.MinecraftTokens mcTokens = xbl.exchangeForMinecraft(token.accessToken());

        Profile p = getMinecraftProfile(mcTokens.mcAccessToken());
        return new Account(Account.Type.MICROSOFT, p.name, p.id, mcTokens.mcAccessToken(), token.refreshToken(), mcTokens.expiresAt());
    }

    public Account offlineAccount(String username) {
        String uuid = uuidFromName(username);
        return new Account(Account.Type.OFFLINE, username, uuid, "0", null, Instant.now().plusSeconds(3600));
    }

    private Profile getMinecraftProfile(String mcAccessToken) throws IOException {
        Request req = new Request.Builder()
                .url("https://api.minecraftservices.com/minecraft/profile")
                .addHeader("Authorization", "Bearer " + mcAccessToken)
                .build();
        try (Response res = http.newCall(req).execute()) {
            if (!res.isSuccessful()) throw new IOException("Profile request failed: " + res);
            JsonNode j = mapper.readTree(res.body().string());
            return new Profile(j.get("name").asText(), j.get("id").asText());
        }
    }

    private record Profile(String name, String id) {}

    private static String uuidFromName(String name) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(name.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            long msb = 0;
            long lsb = 0;
            for (int i = 0; i < 8; i++) msb = (msb << 8) | (digest[i] & 0xff);
            for (int i = 8; i < 16; i++) lsb = (lsb << 8) | (digest[i] & 0xff);
            UUID uuid = new UUID(msb, lsb);
            return uuid.toString();
        } catch (Exception e) {
            return UUID.randomUUID().toString();
        }
    }

    public static AesFileTokenStore defaultEncryptedStore(Path baseDir, char[] masterPassword) throws IOException {
        return new AesFileTokenStore(baseDir.resolve("tokens"), masterPassword);
    }
}
