package ru.tardyon.maven.hms.push.message;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HmsSendRequestTest {
    @Test
    void createsSendAndValidateRequests() {
        HmsMessage message = HmsMessage.builder()
                .token("device-token")
                .notification(HmsNotification.builder().title("Title").build())
                .build();

        HmsSendRequest sendRequest = HmsSendRequest.of(message);
        HmsSendRequest validateRequest = HmsSendRequest.validateOnly(message);

        assertThat(sendRequest.message()).isSameAs(message);
        assertThat(sendRequest.validateOnly()).isFalse();
        assertThat(validateRequest.message()).isSameAs(message);
        assertThat(validateRequest.validateOnly()).isTrue();
    }
}
