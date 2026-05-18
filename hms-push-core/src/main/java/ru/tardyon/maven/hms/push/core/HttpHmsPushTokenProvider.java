package ru.tardyon.maven.hms.push.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;

public final class HttpHmsPushTokenProvider implements HmsPushTokenProvider {
    private static final String GRANT_TYPE_CLIENT_CREDENTIALS = "client_credentials";

    private final HmsPushCredentials credentials;
    private final HmsPushClientOptions options;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private volatile AccessToken cachedToken;

    public HttpHmsPushTokenProvider(HmsPushCredentials credentials) {
        this(credentials, HmsPushClientOptions.builder().build(), HttpClient.newHttpClient(), HmsPushJson.defaultObjectMapper());
    }

    public HttpHmsPushTokenProvider(
            HmsPushCredentials credentials,
            HmsPushClientOptions options,
            HttpClient httpClient,
            ObjectMapper objectMapper) {
        this.credentials = Objects.requireNonNull(credentials, "credentials");
        this.options = Objects.requireNonNull(options, "options");
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    }

    @Override
    public AccessToken getToken() throws HmsPushException {
        AccessToken token = cachedToken;
        if (token != null && token.expiresAt().isAfter(Instant.now().plusSeconds(60))) {
            return token;
        }
        synchronized (this) {
            token = cachedToken;
            if (token != null && token.expiresAt().isAfter(Instant.now().plusSeconds(60))) {
                return token;
            }
            cachedToken = requestToken();
            return cachedToken;
        }
    }

    private AccessToken requestToken() throws HmsPushException {
        String form = "grant_type=" + encode(GRANT_TYPE_CLIENT_CREDENTIALS)
                + "&client_id=" + encode(credentials.clientId())
                + "&client_secret=" + encode(credentials.clientSecret());
        HttpRequest request = HttpRequest.newBuilder(options.tokenEndpoint())
                .timeout(options.requestTimeout())
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new HmsPushTransportException("Failed to request HMS access token", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HmsPushTransportException("Interrupted while requesting HMS access token", e);
        }
        try {
            JsonNode body = objectMapper.readTree(response.body());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new HmsPushAuthenticationException(response.statusCode(), text(body, "error"), "HMS token request failed");
            }
            String tokenValue = text(body, "access_token");
            long expiresIn = body.path("expires_in").asLong(0);
            if (tokenValue == null || expiresIn <= 0) {
                throw new HmsPushAuthenticationException(response.statusCode(), null, "HMS token response is missing required fields");
            }
            return new AccessToken(tokenValue, Instant.now().plusSeconds(expiresIn));
        } catch (IOException e) {
            throw new HmsPushAuthenticationException(response.statusCode(), null, "Unable to parse HMS token response");
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String text(JsonNode body, String fieldName) {
        JsonNode value = body.path(fieldName);
        return value.isTextual() ? value.asText() : null;
    }
}
