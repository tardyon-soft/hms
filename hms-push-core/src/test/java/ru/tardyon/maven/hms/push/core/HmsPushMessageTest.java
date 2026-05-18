package ru.tardyon.maven.hms.push.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HmsPushMessageTest {
    @Test
    void serializesConfirmedSendFields() throws Exception {
        HmsPushSendRequest request = HmsPushSendRequest.builder()
                .validateOnly(true)
                .message(HmsPushMessage.builder()
                        .token("device-token")
                        .notification(HmsPushMessage.Notification.builder()
                                .title("Title")
                                .body("Body")
                                .build())
                        .data("{\"key\":\"value\"}")
                        .build())
                .build();

        String json = HmsPushJson.defaultObjectMapper().writeValueAsString(request);

        assertThat(json).contains("\"validate_only\":true");
        assertThat(json).contains("\"token\":\"device-token\"");
        assertThat(json).contains("\"title\":\"Title\"");
        assertThat(json).contains("\"body\":\"Body\"");
        assertThat(json).contains("\"data\":\"{\\\"key\\\":\\\"value\\\"}\"");
    }

    @Test
    void redactsSecretsInToString() {
        HmsPushCredentials credentials = HmsPushCredentials.builder()
                .clientId("client-id")
                .clientSecret("client-secret")
                .build();
        HmsPushMessage message = HmsPushMessage.builder().token("device-token").build();

        assertThat(credentials).hasToString("HmsPushCredentials{clientId='client-id', clientSecret='[REDACTED]'}");
        assertThat(message.toString()).doesNotContain("device-token");
    }
}
