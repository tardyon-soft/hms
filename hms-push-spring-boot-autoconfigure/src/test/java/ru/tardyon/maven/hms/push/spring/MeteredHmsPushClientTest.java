package ru.tardyon.maven.hms.push.spring;

import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.exception.HmsTemporaryException;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionRequest;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionResponse;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MeteredHmsPushClientTest {
    private final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

    @Test
    void successfulSendIncrementsMetrics() {
        HmsPushClient client = new MeteredHmsPushClient(
                "default",
                new StubHmsPushClient(HmsSendResponse.success("request-id")),
                meterRegistry);

        client.send(request());

        assertThat(meterRegistry.get("hms.push.requests")
                .tags("app", "default",
                        "operation", "send",
                        "result", "success",
                        "errorType", "none",
                        "huaweiCode", "80000000")
                .counter()
                .count()).isEqualTo(1.0d);
        assertThat(meterRegistry.get("hms.push.requests.duration")
                .tags("app", "default",
                        "operation", "send",
                        "result", "success",
                        "errorType", "none",
                        "huaweiCode", "80000000")
                .timer()
                .count()).isEqualTo(1L);
    }

    @Test
    void failedSendIncrementsErrorMetrics() {
        HmsTemporaryException exception = new HmsTemporaryException(
                500,
                "500001",
                "temporary access_token=very-secret-access-token",
                "request-id");
        HmsPushClient client = new MeteredHmsPushClient(
                "default",
                new StubHmsPushClient(exception),
                meterRegistry);

        assertThatThrownBy(() -> client.send(request())).isSameAs(exception);

        assertThat(meterRegistry.get("hms.push.requests")
                .tags("app", "default",
                        "operation", "send",
                        "result", "failure",
                        "errorType", "TEMPORARY",
                        "huaweiCode", "500001")
                .counter()
                .count()).isEqualTo(1.0d);
    }

    @Test
    void metricsDoNotContainSensitiveTags() {
        HmsPushClient client = new MeteredHmsPushClient(
                "default",
                new StubHmsPushClient(HmsSendResponse.success("request-id")),
                meterRegistry);

        client.send(HmsSendRequest.of(HmsMessage.builder()
                .notification(HmsNotification.builder().title("title").body("body").build())
                .data(Map.of("clientSecret", "very-secret-client-secret"))
                .token("full-device-token-value")
                .build()));

        Set<String> allowedTagKeys = Set.of("app", "operation", "result", "errorType", "huaweiCode");
        for (Meter meter : meterRegistry.getMeters()) {
            assertThat(meter.getId().getTags())
                    .allSatisfy(tag -> {
                        assertThat(tag.getKey()).isIn(allowedTagKeys);
                        assertThat(tag.getValue())
                                .doesNotContain("very-secret-client-secret")
                                .doesNotContain("very-secret-access-token")
                                .doesNotContain("full-device-token-value");
                    });
        }
    }

    private static HmsSendRequest request() {
        return HmsSendRequest.of(HmsMessage.builder()
                .notification(HmsNotification.builder().title("title").body("body").build())
                .token("device-token")
                .build());
    }

    private static final class StubHmsPushClient implements HmsPushClient {
        private final HmsSendResponse response;
        private final RuntimeException exception;

        private StubHmsPushClient(HmsSendResponse response) {
            this.response = response;
            this.exception = null;
        }

        private StubHmsPushClient(RuntimeException exception) {
            this.response = null;
            this.exception = exception;
        }

        @Override
        public HmsSendResponse send(HmsSendRequest request) {
            if (exception != null) {
                throw exception;
            }
            return response;
        }

        @Override
        public HmsSendResponse send(HmsMessage message) {
            return send(HmsSendRequest.of(message));
        }

        @Override
        public HmsSendResponse validate(HmsMessage message) {
            return send(HmsSendRequest.validateOnly(message));
        }

        @Override
        public HmsTopicSubscriptionResponse subscribe(HmsTopicSubscriptionRequest request) {
            throw new UnsupportedOperationException("topic subscription is not supported by this test stub");
        }

        @Override
        public HmsTopicSubscriptionResponse unsubscribe(HmsTopicSubscriptionRequest request) {
            throw new UnsupportedOperationException("topic subscription is not supported by this test stub");
        }
    }
}
