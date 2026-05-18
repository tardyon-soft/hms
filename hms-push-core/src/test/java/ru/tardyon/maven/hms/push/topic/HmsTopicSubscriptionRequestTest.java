package ru.tardyon.maven.hms.push.topic;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsTopicSubscriptionRequestTest {
    @Test
    void buildsValidRequest() {
        HmsTopicSubscriptionRequest request = HmsTopicSubscriptionRequest.builder()
                .topic("weather")
                .token("token-1")
                .token("token-2")
                .build();

        assertThat(request.topic()).isEqualTo("weather");
        assertThat(request.tokens()).containsExactly("token-1", "token-2");
    }

    @Test
    void rejectsBlankTopic() {
        assertThatThrownBy(() -> HmsTopicSubscriptionRequest.builder()
                .topic(" ")
                .token("token")
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("topic must not be blank");
    }

    @Test
    void rejectsEmptyTokens() {
        assertThatThrownBy(() -> HmsTopicSubscriptionRequest.builder()
                .topic("weather")
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("tokens must not be empty");
    }

    @Test
    void rejectsBlankToken() {
        assertThatThrownBy(() -> HmsTopicSubscriptionRequest.builder()
                .topic("weather")
                .tokens(List.of("token", " "))
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("tokens must not be blank");
    }

    @Test
    void makesDefensiveTokenCopy() {
        List<String> tokens = new ArrayList<>();
        tokens.add("token-1");

        HmsTopicSubscriptionRequest request = HmsTopicSubscriptionRequest.builder()
                .topic("weather")
                .tokens(tokens)
                .build();
        tokens.add("token-2");

        assertThat(request.tokens()).containsExactly("token-1");
        assertThatThrownBy(() -> request.tokens().add("token-3"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
