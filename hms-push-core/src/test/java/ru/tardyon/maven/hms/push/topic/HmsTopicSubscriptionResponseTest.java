package ru.tardyon.maven.hms.push.topic;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HmsTopicSubscriptionResponseTest {
    @Test
    void successResponseIsSuccessful() {
        HmsTopicSubscriptionResponse response = HmsTopicSubscriptionResponse.success("request-id");

        assertThat(response.code()).isEqualTo("80000000");
        assertThat(response.message()).isEqualTo("Success");
        assertThat(response.requestId()).isEqualTo("request-id");
        assertThat(response.successful()).isTrue();
    }

    @Test
    void failedResponseIsNotSuccessful() {
        HmsTopicSubscriptionResponse response =
                HmsTopicSubscriptionResponse.failed("80300007", "invalid topic", "request-id");

        assertThat(response.successful()).isFalse();
    }
}
