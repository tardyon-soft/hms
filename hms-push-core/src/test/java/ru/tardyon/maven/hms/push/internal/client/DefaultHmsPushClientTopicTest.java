package ru.tardyon.maven.hms.push.internal.client;

import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.HmsPushClientFactory;
import ru.tardyon.maven.hms.push.HmsPushOptions;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionRequest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultHmsPushClientTopicTest {
    @Test
    void subscribeIsUnsupportedUntilOfficialEndpointIsConfirmed() {
        HmsPushClient client = HmsPushClientFactory.create(options());

        assertThatThrownBy(() -> client.subscribe(request()))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("topic subscription")
                .hasMessageContaining("TODO");
    }

    @Test
    void unsubscribeIsUnsupportedUntilOfficialEndpointIsConfirmed() {
        HmsPushClient client = HmsPushClientFactory.create(options());

        assertThatThrownBy(() -> client.unsubscribe(request()))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("topic unsubscription")
                .hasMessageContaining("TODO");
    }

    @Test
    void topicMethodsRequireRequest() {
        HmsPushClient client = HmsPushClientFactory.create(options());

        assertThatThrownBy(() -> client.subscribe(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("request");
        assertThatThrownBy(() -> client.unsubscribe(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("request");
    }

    private static HmsTopicSubscriptionRequest request() {
        return HmsTopicSubscriptionRequest.builder()
                .topic("weather")
                .token("device-token")
                .build();
    }

    private static HmsPushOptions options() {
        return HmsPushOptions.builder()
                .clientId("client-id")
                .clientSecret("client-secret")
                .projectId("project-id")
                .build();
    }
}
