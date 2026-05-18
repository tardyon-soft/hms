package ru.tardyon.maven.hms.push.internal.client;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.HmsPushApiVersion;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.HmsPushClientFactory;
import ru.tardyon.maven.hms.push.HmsPushOptions;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;
import ru.tardyon.maven.hms.push.test.HmsPushWireMockServer;

import java.net.URI;

import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

class DefaultHmsPushClientIntegrationTest {
    private HmsPushWireMockServer server;

    @BeforeEach
    void setUp() {
        server = HmsPushWireMockServer.start();
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    @Test
    void requestsTokenThenSendsMessage() {
        server.stubTokenSuccess("access-token", 3600);
        server.stubSendSuccessV2("project-id");

        HmsSendResponse response = client(HmsPushApiVersion.V2).send(message());

        assertThat(response.successful()).isTrue();
        assertThat(response.requestId()).isEqualTo("request-id");
        server.wireMockServer().verify(postRequestedFor(urlEqualTo("/oauth2/v3/token"))
                .withRequestBody(containing("grant_type=client_credentials"))
                .withRequestBody(containing("client_id=client-id"))
                .withRequestBody(containing("client_secret=client-secret")));
        server.wireMockServer().verify(postRequestedFor(urlEqualTo("/v2/project-id/messages:send"))
                .withRequestBody(matchingJsonPath("$.message.notification.title", equalTo("title"))));
    }

    @Test
    void sendsToCorrectV2Endpoint() {
        server.stubTokenSuccess("access-token", 3600);
        server.stubSendSuccessV2("project-id");

        client(HmsPushApiVersion.V2).send(message());

        server.verifySendRequested();
        server.wireMockServer().verify(postRequestedFor(urlEqualTo("/v2/project-id/messages:send")));
    }

    @Test
    void sendsToCorrectV1Endpoint() {
        server.stubTokenSuccess("access-token", 3600);
        server.stubSendSuccessV1("app-id");

        client(HmsPushApiVersion.V1).send(message());

        server.verifySendRequested();
        server.wireMockServer().verify(postRequestedFor(urlEqualTo("/v1/app-id/messages:send")));
    }

    @Test
    void validateSendsValidateOnlyTrue() {
        server.stubTokenSuccess("access-token", 3600);
        server.stubSendSuccessV2("project-id");

        client(HmsPushApiVersion.V2).validate(message());

        server.wireMockServer().verify(postRequestedFor(urlEqualTo("/v2/project-id/messages:send"))
                .withRequestBody(matchingJsonPath("$.validate_only", equalTo("true"))));
    }

    @Test
    void authorizationHeaderUsesBearerToken() {
        server.stubTokenSuccess("access-token", 3600);
        server.stubSendSuccessV2("project-id");

        client(HmsPushApiVersion.V2).send(message());

        server.wireMockServer().verify(postRequestedFor(urlEqualTo("/v2/project-id/messages:send"))
                .withHeader("Authorization", equalTo("Bearer access-token")));
    }

    @Test
    void sendRequestBodyUsesHuaweiWireFormat() {
        server.stubTokenSuccess("access-token", 3600);
        server.stubSendSuccessV2("project-id");

        client(HmsPushApiVersion.V2).send(message());

        server.wireMockServer().verify(postRequestedFor(urlEqualTo("/v2/project-id/messages:send"))
                .withHeader("Content-Type", containing("application/json;charset="))
                .withRequestBody(equalToJson("""
                        {
                          "validate_only": false,
                          "message": {
                            "notification": {
                              "title": "title",
                              "body": "body"
                            },
                            "token": ["device-token"]
                          }
                        }
                        """)));
    }

    private HmsPushClient client(HmsPushApiVersion version) {
        return HmsPushClientFactory.create(HmsPushOptions.builder()
                .clientId("client-id")
                .clientSecret("client-secret")
                .appId("app-id")
                .projectId("project-id")
                .apiVersion(version)
                .tokenUrl(URI.create(server.baseUrl() + "/oauth2/v3/token"))
                .pushBaseUrl(URI.create(server.baseUrl()))
                .build());
    }

    private static HmsMessage message() {
        return HmsMessage.builder()
                .token("device-token")
                .notification(HmsNotification.builder()
                        .title("title")
                        .body("body")
                        .build())
                .build();
    }
}
