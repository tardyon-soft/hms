package ru.tardyon.maven.hms.push.http.jdk;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.http.HmsHttpMethod;
import ru.tardyon.maven.hms.push.http.HmsHttpRequest;
import ru.tardyon.maven.hms.push.http.HmsHttpResponse;

import java.net.URI;
import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class JdkHmsHttpTransportTest {
    private WireMockServer server;
    private JdkHmsHttpTransport transport;

    @BeforeEach
    void setUp() {
        server = new WireMockServer(0);
        server.start();
        transport = new JdkHmsHttpTransport();
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    @Test
    void postRequestSendsHeadersAndBody() {
        server.stubFor(post(urlEqualTo("/messages:send"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"code\":\"80000000\"}")));

        transport.execute(HmsHttpRequest.builder()
                .method(HmsHttpMethod.POST)
                .uri(uri("/messages:send"))
                .header("Authorization", "Bearer access-token")
                .header("Content-Type", "application/json")
                .body("{\"message\":\"hello\"}")
                .timeout(Duration.ofSeconds(5))
                .build());

        server.verify(postRequestedFor(urlEqualTo("/messages:send"))
                .withHeader("Authorization", equalTo("Bearer access-token"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson("{\"message\":\"hello\"}")));
    }

    @Test
    void returnsResponseStatusHeadersAndBody() {
        server.stubFor(post(urlEqualTo("/messages:send"))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("X-Request-Id", "request-id")
                        .withBody("{\"ok\":true}")));

        HmsHttpResponse response = transport.execute(HmsHttpRequest.builder()
                .method(HmsHttpMethod.POST)
                .uri(uri("/messages:send"))
                .body("{}")
                .build());

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.body()).isEqualTo("{\"ok\":true}");
        assertThat(response.headers()).containsKey("x-request-id");
        assertThat(response.headers().get("x-request-id")).contains("request-id");
    }

    @Test
    void returnsNon200StatusAsResponse() {
        server.stubFor(post(urlEqualTo("/messages:send"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("{\"error\":\"failed\"}")));

        HmsHttpResponse response = transport.execute(HmsHttpRequest.builder()
                .method(HmsHttpMethod.POST)
                .uri(uri("/messages:send"))
                .body("{}")
                .build());

        assertThat(response.statusCode()).isEqualTo(500);
        assertThat(response.body()).isEqualTo("{\"error\":\"failed\"}");
    }

    private URI uri(String path) {
        return URI.create(server.baseUrl() + path);
    }
}
