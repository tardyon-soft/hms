package ru.tardyon.maven.hms.push.message.android;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsAndroidConfigTest {
    @Test
    void buildsAndroidConfig() {
        HmsAndroidNotification notification = HmsAndroidNotification.builder()
                .title("Title")
                .body("Body")
                .icon("ic_notification")
                .color("#ffffff")
                .sound("default")
                .tag("tag")
                .clickAction("OPEN_APP")
                .channelId("messages")
                .notifyId(1)
                .image("https://example.com/image.png")
                .visibility(HmsNotificationVisibility.PUBLIC)
                .importance(HmsNotificationImportance.NORMAL)
                .foregroundShow(true)
                .build();

        HmsAndroidConfig config = HmsAndroidConfig.builder()
                .ttl(Duration.ofMinutes(5))
                .urgency(HmsUrgency.HIGH)
                .notification(notification)
                .data(Map.of("route", "inbox"))
                .build();

        assertThat(config.ttl()).isEqualTo(Duration.ofMinutes(5));
        assertThat(config.urgency()).isEqualTo(HmsUrgency.HIGH);
        assertThat(config.notification()).isSameAs(notification);
        assertThat(config.data()).containsEntry("route", "inbox");
    }

    @Test
    void rejectsNonPositiveTtl() {
        assertThatThrownBy(() -> HmsAndroidConfig.builder().ttl(Duration.ZERO).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ttl must be positive");
        assertThatThrownBy(() -> HmsAndroidConfig.builder().ttl(Duration.ofSeconds(-1)).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ttl must be positive");
    }

    @Test
    void defensivelyCopiesData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("key", "value");

        HmsAndroidConfig config = HmsAndroidConfig.builder()
                .data(data)
                .build();

        data.put("key", "changed");

        assertThat(config.data()).containsEntry("key", "value");
        assertThatThrownBy(() -> config.data().put("other", "value"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
