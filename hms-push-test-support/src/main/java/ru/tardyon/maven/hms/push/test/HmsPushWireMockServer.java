package ru.tardyon.maven.hms.push.test;

import com.github.tomakehurst.wiremock.WireMockServer;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;

public final class HmsPushWireMockServer {
    private static final String TOKEN_PATH = "/oauth2/v3/token";
    private static final String SEND_PATH_PATTERN = "/v[12]/[^/]+/messages:send";

    private final WireMockServer server;

    private HmsPushWireMockServer(WireMockServer server) {
        this.server = server;
    }

    public static HmsPushWireMockServer start() {
        WireMockServer server = new WireMockServer(0);
        server.start();
        return new HmsPushWireMockServer(server);
    }

    public void stop() {
        server.stop();
    }

    public String baseUrl() {
        return server.baseUrl();
    }

    public HmsPushWireMockServer stubTokenSuccess(String token, long expiresIn) {
        server.stubFor(post(urlEqualTo(TOKEN_PATH))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(HmsPushJsonFixtures.tokenSuccessResponse(token, expiresIn))));
        return this;
    }

    public HmsPushWireMockServer stubSendSuccessV2(String projectId) {
        return stubSendSuccess("/v2/" + projectId + "/messages:send");
    }

    public HmsPushWireMockServer stubSendSuccessV1(String appId) {
        return stubSendSuccess("/v1/" + appId + "/messages:send");
    }

    public HmsPushWireMockServer stubSendFailureV2(String projectId, int httpStatus, String code, String message) {
        server.stubFor(post(urlEqualTo("/v2/" + projectId + "/messages:send"))
                .willReturn(aResponse()
                        .withStatus(httpStatus)
                        .withHeader("Content-Type", "application/json")
                        .withBody(HmsPushJsonFixtures.errorResponse(code, message))));
        return this;
    }

    public void verifyTokenRequested() {
        server.verify(postRequestedFor(urlEqualTo(TOKEN_PATH)));
    }

    public void verifySendRequested() {
        server.verify(postRequestedFor(urlMatching(SEND_PATH_PATTERN)));
    }

    public WireMockServer wireMockServer() {
        return server;
    }

    private HmsPushWireMockServer stubSendSuccess(String path) {
        server.stubFor(post(urlEqualTo(path))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(HmsPushJsonFixtures.sendSuccessResponse())));
        return this;
    }
}
