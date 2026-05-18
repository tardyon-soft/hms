package ru.tardyon.maven.hms.push.message;

import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidConfig;
import ru.tardyon.maven.hms.push.message.android.HmsUrgency;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsMessageTest {
    @Test
    void buildsValidTokenMessage() {
        HmsAndroidConfig android = HmsAndroidConfig.builder()
                .urgency(HmsUrgency.HIGH)
                .build();

        HmsMessage message = HmsMessage.builder()
                .token("device-token")
                .notification(notification())
                .android(android)
                .build();

        assertThat(message.tokens()).containsExactly("device-token");
        assertThat(message.topic()).isNull();
        assertThat(message.condition()).isNull();
        assertThat(message.notification().title()).isEqualTo("Title");
        assertThat(message.android()).isSameAs(android);
        assertThat(message.toString()).doesNotContain("device-token");
    }

    @Test
    void buildsValidTopicMessage() {
        HmsMessage message = HmsMessage.builder()
                .topic("news")
                .data(Map.of("type", "breaking"))
                .build();

        assertThat(message.topic()).isEqualTo("news");
        assertThat(message.data()).containsEntry("type", "breaking");
    }

    @Test
    void buildsValidConditionMessage() {
        HmsMessage message = HmsMessage.builder()
                .condition("'sports' in topics")
                .rawData("{\"score\":\"1-0\"}")
                .build();

        assertThat(message.condition()).isEqualTo("'sports' in topics");
        assertThat(message.rawData()).isEqualTo("{\"score\":\"1-0\"}");
    }

    @Test
    void failsIfNoTarget() {
        assertThatThrownBy(() -> HmsMessage.builder()
                .notification(notification())
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("message must have exactly one target");
    }

    @Test
    void failsIfSeveralTargets() {
        assertThatThrownBy(() -> HmsMessage.builder()
                .token("device-token")
                .topic("news")
                .notification(notification())
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("message must not have several targets");
    }

    @Test
    void failsIfBothDataAndRawData() {
        assertThatThrownBy(() -> HmsMessage.builder()
                .token("device-token")
                .data(Map.of("key", "value"))
                .rawData("{\"key\":\"value\"}")
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("data and rawData cannot both be set");
    }

    @Test
    void failsIfPayloadAbsent() {
        assertThatThrownBy(() -> HmsMessage.builder()
                .token("device-token")
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("notification, data, rawData, and android cannot all be absent");
    }

    @Test
    void acceptsAndroidOnlyPayload() {
        HmsMessage message = HmsMessage.builder()
                .token("device-token")
                .android(HmsAndroidConfig.builder()
                        .urgency(HmsUrgency.HIGH)
                        .build())
                .build();

        assertThat(message.android()).isNotNull();
    }

    @Test
    void rejectsBlankTokens() {
        assertThatThrownBy(() -> HmsMessage.builder()
                .tokens(List.of("device-token", " "))
                .notification(notification())
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("tokens must not contain blank strings");
    }

    @Test
    void makesDefensiveCopies() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("key", "value");
        List<String> tokens = new ArrayList<>();
        tokens.add("device-token");

        HmsMessage message = HmsMessage.builder()
                .tokens(tokens)
                .data(data)
                .build();

        data.put("key", "changed");
        tokens.add("other-token");

        assertThat(message.data()).containsEntry("key", "value");
        assertThat(message.tokens()).containsExactly("device-token");
        assertThatThrownBy(() -> message.data().put("other", "value"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> message.tokens().add("other-token"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private static HmsNotification notification() {
        return HmsNotification.builder()
                .title("Title")
                .body("Body")
                .image("https://example.com/image.png")
                .build();
    }
}
