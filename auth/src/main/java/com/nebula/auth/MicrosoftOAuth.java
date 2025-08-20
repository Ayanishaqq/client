
Java

package com.nebula.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class MicrosoftOAuth {
    private static final String TENANT = "consumers";
    private static final String BASE = "https://login.microsoftonline.com/" + TENANT + "/oauth2/v2.0";
    private static final MediaType FORM = MediaType.parse("application/x-www-form-urlencoded");

    private final OkHttpClient http;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String clientId; // You must configure your Azure AD app Client ID
    private final String scope;

    public MicrosoftOAuth(OkHttpClient http, String clientId, String scope) {
        this.http = http;
        this.clientId = clientId;
        this.scope = scope;
    }

    public DeviceCode startDeviceCode() throws IOException {
        HttpUrl url = HttpUrl.parse(BASE + "/devicecode").newBuilder().build();
        String body = "client_id=" + clientId + "&scope=" + HttpUrl.encode(scope);
        Request req = new Request.Builder().url(url).post(RequestBody.create(body, FORM)).build();
        try (Response res = http.newCall(req).execute()) {
            if (!res.isSuccessful()) throw new IOException("Device code request failed: " + res);
            JsonNode j = mapper.readTree(res.body().string());
            return new DeviceCode(
                    j.get("device_code").asText(),
                    j.get("user_code").asText(),
                    j.get("verification_uri").asText(),
                    j.get("expires_in").asInt(),
                    j.get("interval").asInt(),
                    j.get("message").asText()
            );
        }
    }

    public TokenResponse pollForToken(String deviceCode, int intervalSec) throws IOException, InterruptedException {
        HttpUrl url = HttpUrl.parse(BASE + "/token");
        while (true) {
            String body = "grant_type=urn:ietf:params:oauth:grant-type:device_code"
                    + "&client_id=" + clientId
                    + "&device_code=" + deviceCode;
            Request req = new Request.Builder().url(url).post(RequestBody.create(body, FORM)).build();
            try (Response res = http.newCall(req).execute()) {
                String s = res.body().string();
                if (res.isSuccessful()) {
                    JsonNode j = mapper.readTree(s);
                    return new TokenResponse(
                            j.get("access_token").asText(),
                            j.get("refresh_token").asText(),
                            j.get("token_type").asText(),
                            j.get("scope").asText(),
                            Instant.now().plusSeconds(j.get("expires_in").asLong())
                    );
                } else {
                    JsonNode j = mapper.readTree(s);
                    String err = j.has("error") ? j.get("error").asText() : "unknown_error";
                    if ("authorization_pending".equals(err)) {
                        Thread.sleep(intervalSec * 1000L);
                        continue;
                    } else {
                        throw new IOException("Token polling failed: " + s);
                    }
                }
            }
        }
    }

    public TokenResponse refresh(String refreshToken) throws IOException {
        HttpUrl url = HttpUrl.parse(BASE + "/token");
        String body = "grant_type=refresh_token"
                + "&client_id=" + clientId
                + "&refresh_token=" + refreshToken
                + "&scope=" + HttpUrl.encode(scope);
        Request req = new Request.Builder().url(url).post(RequestBody.create(body, FORM)).build();
        try (Response res = http.newCall(req).execute()) {
            if (!res.isSuccessful()) throw new IOException("Refresh failed: " + res);
            JsonNode j = mapper.readTree(res.body().string());
            return new TokenResponse(
                    j.get("access_token").asText(),
                    j.get("refresh_token").asText(),
                    j.get("token_type").asText(),
                    j.get("scope").asText(),
                    Instant.now().plusSeconds(j.get("expires_in").asLong())
            );
        }
    }

    public record DeviceCode(String deviceCode, String userCode, String verificationUri, int expiresIn, int interval, String message) {}
    public record TokenResponse(String accessToken, String refreshToken, String tokenType, String scope, Instant expiresAt) {}
}
