
Java

package com.nebula.auth.model;

import java.time.Instant;

public class Account {
    public enum Type { MICROSOFT, OFFLINE }

    private final Type type;
    private final String username;
    private final String uuid; // offline has a generated consistent UUID
    private final String accessToken; // Minecraft access token (not MS)
    private final String refreshToken; // MS refresh token
    private final Instant expiresAt;

    public Account(Type type, String username, String uuid, String accessToken, String refreshToken, Instant expiresAt) {
        this.type = type;
        this.username = username;
        this.uuid = uuid;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresAt = expiresAt;
    }

    public Type getType() { return type; }
    public String getUsername() { return username; }
    public String getUuid() { return uuid; }
    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public Instant getExpiresAt() { return expiresAt; }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt.minusSeconds(60));
    }
}
