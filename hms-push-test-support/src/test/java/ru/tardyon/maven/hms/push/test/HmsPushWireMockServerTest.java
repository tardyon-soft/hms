package ru.tardyon.maven.hms.push.test;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class HmsPushWireMockServerTest {
    @Test
    void stubsTokenSuccess() throws Exception {
        HmsPushWireMockServer server = HmsPushWireMockServer.start();
        try {
            server.stubTokenSuccess("access-token", 3600);

            HttpResponse<String> response = post(
                    server.baseUrl() + "/oauth2/v3/token",
                    "application/x-www-form-urlencoded",
                    "grant_type=client_credentials");

            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).contains("\"access_token\":\"access-token\"");
            server.verifyTokenRequested();
        } finally {
            server.stop();
        }
    }

    @Test
    void stubsSendSuccessV2() throws Exception {
        HmsPushWireMockServer server = HmsPushWireMockServer.start();
        try {
            server.stubSendSuccessV2("project-id");

            HttpResponse<String> response = post(
                    server.baseUrl() + "/v2/project-id/messages:send",
                    "application/json",
                    "{}");

            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).contains("\"code\":\"80000000\"");
            server.verifySendRequested();
        } finally {
            server.stop();
        }
    }

    @Test
    void stubsSendFailureV2() throws Exception {
        HmsPushWireMockServer server = HmsPushWireMockServer.start();
        try {
            server.stubSendFailureV2("project-id", 429, "429001", "rate limited");

            HttpResponse<String> response = post(
                    server.baseUrl() + "/v2/project-id/messages:send",
                    "application/json",
                    "{}");

            assertThat(response.statusCode()).isEqualTo(429);
            assertThat(response.body()).contains("\"code\":\"429001\"");
            server.wireMockServer().verify(postRequestedFor(urlEqualTo("/v2/project-id/messages:send"))
                    .withRequestBody(containing("{}")));
        } finally {
            server.stop();
        }
    }

    private static HttpResponse<String> post(String uri, String contentType, String body)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(uri))
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
