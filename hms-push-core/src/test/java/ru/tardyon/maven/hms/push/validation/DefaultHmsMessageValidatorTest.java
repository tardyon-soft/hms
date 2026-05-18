package ru.tardyon.maven.hms.push.validation;

import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.exception.HmsValidationException;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidConfig;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidNotification;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultHmsMessageValidatorTest {
    private final DefaultHmsMessageValidator validator = new DefaultHmsMessageValidator();

    @Test
    void acceptsValidTokenMessage() {
        HmsSendRequest request = HmsSendRequest.of(validMessage().build());

        assertThatNoException().isThrownBy(() -> validator.validate(request));
    }

    @Test
    void acceptsValidateOnlyMessage() {
        HmsSendRequest request = HmsSendRequest.validateOnly(validMessage().build());

        assertThatNoException().isThrownBy(() -> validator.validate(request));
    }

    @Test
    void failsIfRequestIsNull() {
        assertThatThrownBy(() -> validator.validate(null))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("request");
    }

    @Test
    void failsIfMessageIsNull() {
        HmsSendRequest request = mock(HmsSendRequest.class);
        when(request.message()).thenReturn(null);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("message");
    }

    @Test
    void failsIfNoTarget() {
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of());
        when(message.data()).thenReturn(Map.of("k", "v"));
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("exactly one target");
    }

    @Test
    void failsIfSeveralTargets() {
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of("token"));
        when(message.topic()).thenReturn("topic");
        when(message.data()).thenReturn(Map.of("k", "v"));
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("several targets");
    }

    @Test
    void failsIfTokenTargetIsEmpty() {
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of());
        when(message.data()).thenReturn(Map.of("k", "v"));
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("exactly one target");
    }

    @Test
    void failsIfTokenIsBlank() {
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of(" "));
        when(message.data()).thenReturn(Map.of("k", "v"));
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("token");
    }

    @Test
    void failsIfTopicIsBlank() {
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of());
        when(message.topic()).thenReturn(" ");
        when(message.data()).thenReturn(Map.of("k", "v"));
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("topic");
    }

    @Test
    void failsIfConditionIsBlank() {
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of());
        when(message.condition()).thenReturn(" ");
        when(message.data()).thenReturn(Map.of("k", "v"));
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("condition");
    }

    @Test
    void failsIfPayloadIsAbsent() {
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of("token"));
        when(message.data()).thenReturn(Map.of());
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("notification, data, rawData, or android");
    }

    @Test
    void failsIfDataAndRawDataAreBothSet() {
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of("token"));
        when(message.data()).thenReturn(Map.of("k", "v"));
        when(message.rawData()).thenReturn("{\"k\":\"v\"}");
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("data and rawData");
    }

    @Test
    void failsIfAndroidTtlIsNotPositive() {
        HmsAndroidConfig android = mock(HmsAndroidConfig.class);
        when(android.ttl()).thenReturn(Duration.ZERO);
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of("token"));
        when(message.data()).thenReturn(Map.of());
        when(message.android()).thenReturn(android);
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("ttl");
    }

    @Test
    void failsIfAndroidNotificationNotifyIdIsNotPositive() {
        HmsAndroidNotification notification = mock(HmsAndroidNotification.class);
        when(notification.notifyId()).thenReturn(0);
        HmsAndroidConfig android = mock(HmsAndroidConfig.class);
        when(android.ttl()).thenReturn(null);
        when(android.notification()).thenReturn(notification);
        HmsMessage message = mock(HmsMessage.class);
        when(message.tokens()).thenReturn(List.of("token"));
        when(message.data()).thenReturn(Map.of());
        when(message.android()).thenReturn(android);
        HmsSendRequest request = mockRequest(message);

        assertThatThrownBy(() -> validator.validate(request))
                .isInstanceOf(HmsValidationException.class)
                .hasMessageContaining("notifyId");
    }

    @Test
    void acceptsAndroidOnlyPayload() {
        HmsSendRequest request = HmsSendRequest.of(HmsMessage.builder()
                .token("token")
                .android(HmsAndroidConfig.builder()
                        .ttl(Duration.ofSeconds(1))
                        .notification(HmsAndroidNotification.builder().notifyId(1).build())
                        .build())
                .build());

        assertThatNoException().isThrownBy(() -> validator.validate(request));
    }

    private static HmsMessage.Builder validMessage() {
        return HmsMessage.builder()
                .token("token")
                .notification(HmsNotification.builder().title("title").body("body").build());
    }

    private static HmsSendRequest mockRequest(HmsMessage message) {
        HmsSendRequest request = mock(HmsSendRequest.class);
        when(request.message()).thenReturn(message);
        return request;
    }
}
