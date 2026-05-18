package ru.tardyon.maven.hms.push.internal.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import ru.tardyon.maven.hms.push.HmsPushOptions;
import ru.tardyon.maven.hms.push.auth.HmsAccessToken;
import ru.tardyon.maven.hms.push.auth.HmsAuthClient;
import ru.tardyon.maven.hms.push.auth.HmsAuthenticationException;
import ru.tardyon.maven.hms.push.http.HmsHttpMethod;
import ru.tardyon.maven.hms.push.http.HmsHttpRequest;
import ru.tardyon.maven.hms.push.http.HmsHttpResponse;
import ru.tardyon.maven.hms.push.http.HmsHttpTransport;
import ru.tardyon.maven.hms.push.json.HmsJsonCodec;
import ru.tardyon.maven.hms.push.json.HmsJsonException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

public final class DefaultHmsAuthClient implements HmsAuthClient {
    private static final String GRANT_TYPE_CLIENT_CREDENTIALS = "client_credentials";

    private final HmsPushOptions options;
    private final HmsHttpTransport transport;
    private final HmsJsonCodec jsonCodec;
    private final Clock clock;

    public DefaultHmsAuthClient(
            HmsPushOptions options,
            HmsHttpTransport transport,
            HmsJsonCodec jsonCodec,
            Clock clock) {
        this.options = Objects.requireNonNull(options, "options");
        this.transport = Objects.requireNonNull(transport, "transport");
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public HmsAccessToken requestToken() {
        HmsHttpResponse response = transport.execute(HmsHttpRequest.builder()
                .method(HmsHttpMethod.POST)
                .uri(options.tokenUrl())
                .header("Content-Type", "application/x-www-form-urlencoded;charset=utf-8")
                .body(formBody())
                .timeout(options.requestTimeout())
                .build());
        if (response.statusCode() != 200) {
            throw new HmsAuthenticationException(response.statusCode(), "HMS token request failed with HTTP status " + response.statusCode());
        }
        TokenResponse tokenResponse = decode(response.body());
        if (tokenResponse.accessToken() == null || tokenResponse.accessToken().isBlank()) {
            throw new HmsAuthenticationException(response.statusCode(), "HMS token response is missing access_token");
        }
        if (tokenResponse.expiresIn() == null || tokenResponse.expiresIn() <= 0) {
            throw new HmsAuthenticationException(response.statusCode(), "HMS token response is missing valid expires_in");
        }
        Instant expiresAt = Instant.now(clock).plusSeconds(tokenResponse.expiresIn());
        return HmsAccessToken.builder()
                .value(tokenResponse.accessToken())
                .expiresAt(expiresAt)
                .build();
    }

    private TokenResponse decode(String body) {
        try {
            return jsonCodec.decode(body, TokenResponse.class);
        } catch (HmsJsonException e) {
            throw new HmsAuthenticationException("Failed to parse HMS token response", e);
        }
    }

    private String formBody() {
        return "grant_type=" + encode(GRANT_TYPE_CLIENT_CREDENTIALS)
                + "&client_id=" + encode(options.clientId())
                + "&client_secret=" + encode(options.clientSecret());
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private record TokenResponse(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("expires_in") Long expiresIn,
            @JsonProperty("token_type") String tokenType) {
    }
}
