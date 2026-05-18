package ru.tardyon.maven.hms.push.internal.auth;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.HmsPushOptions;
import ru.tardyon.maven.hms.push.auth.HmsAccessToken;
import ru.tardyon.maven.hms.push.auth.HmsAuthenticationException;
import ru.tardyon.maven.hms.push.http.jdk.JdkHmsHttpTransport;
import ru.tardyon.maven.hms.push.jackson.JacksonHmsJsonCodec;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultHmsAuthClientTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-05-15T10:00:00Z"), ZoneOffset.UTC);

    private WireMockServer server;

    @BeforeEach
    void setUp() {
        server = new WireMockServer(0);
        server.start();
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    @Test
    void requestsTokenSuccessfully() {
        server.stubFor(post(urlEqualTo("/oauth2/v3/token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"access_token\":\"access-token\",\"expires_in\":3600,\"token_type\":\"Bearer\"}")));

        HmsAccessToken token = authClient().requestToken();

        assertThat(token.value()).isEqualTo("access-token");
        assertThat(token.expiresAt()).isEqualTo(Instant.parse("2026-05-15T11:00:00Z"));
    }

    @Test
    void requestBodyContainsExpectedParams() {
        server.stubFor(post(urlEqualTo("/oauth2/v3/token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"access_token\":\"access-token\",\"expires_in\":3600,\"token_type\":\"Bearer\"}")));

        authClient().requestToken();

        server.verify(postRequestedFor(urlEqualTo("/oauth2/v3/token"))
                .withHeader("Content-Type", containing("application/x-www-form-urlencoded;charset="))
                .withRequestBody(containing("grant_type=client_credentials"))
                .withRequestBody(containing("client_id=client-id"))
                .withRequestBody(containing("client_secret=client-secret")));
    }

    @Test
    void non200ResponseThrowsAuthenticationException() {
        server.stubFor(post(urlEqualTo("/oauth2/v3/token"))
                .willReturn(aResponse()
                        .withStatus(401)
                        .withBody("{\"error\":\"invalid_client\"}")));

        assertThatThrownBy(() -> authClient().requestToken())
                .isInstanceOf(HmsAuthenticationException.class)
                .hasMessage("HMS token request failed with HTTP status 401")
                .extracting("statusCode")
                .isEqualTo(401);
    }

    @Test
    void malformedResponseThrowsAuthenticationException() {
        server.stubFor(post(urlEqualTo("/oauth2/v3/token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"expires_in\":3600,\"token_type\":\"Bearer\"}")));

        assertThatThrownBy(() -> authClient().requestToken())
                .isInstanceOf(HmsAuthenticationException.class)
                .hasMessage("HMS token response is missing access_token");
    }

    @Test
    void invalidJsonThrowsAuthenticationException() {
        server.stubFor(post(urlEqualTo("/oauth2/v3/token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{not-json")));

        assertThatThrownBy(() -> authClient().requestToken())
                .isInstanceOf(HmsAuthenticationException.class)
                .hasMessage("Failed to parse HMS token response");
    }

    private DefaultHmsAuthClient authClient() {
        return new DefaultHmsAuthClient(options(), new JdkHmsHttpTransport(), new JacksonHmsJsonCodec(), CLOCK);
    }

    private HmsPushOptions options() {
        return HmsPushOptions.builder()
                .clientId("client-id")
                .clientSecret("client-secret")
                .projectId("project-id")
                .tokenUrl(URI.create(server.baseUrl() + "/oauth2/v3/token"))
                .build();
    }
}
