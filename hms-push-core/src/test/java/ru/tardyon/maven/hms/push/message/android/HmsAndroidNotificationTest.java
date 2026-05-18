package ru.tardyon.maven.hms.push.message.android;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsAndroidNotificationTest {
    @Test
    void buildsNotification() {
        HmsAndroidNotification notification = HmsAndroidNotification.builder()
                .title("Title")
                .body("Body")
                .icon("ic_notification")
                .color("#ffffff")
                .sound("default")
                .tag("tag")
                .clickAction("OPEN_APP")
                .channelId("messages")
                .notifyId(42)
                .image("https://example.com/image.png")
                .visibility(HmsNotificationVisibility.PRIVATE)
                .importance(HmsNotificationImportance.LOW)
                .foregroundShow(false)
                .build();

        assertThat(notification.title()).isEqualTo("Title");
        assertThat(notification.body()).isEqualTo("Body");
        assertThat(notification.icon()).isEqualTo("ic_notification");
        assertThat(notification.color()).isEqualTo("#ffffff");
        assertThat(notification.sound()).isEqualTo("default");
        assertThat(notification.tag()).isEqualTo("tag");
        assertThat(notification.clickAction()).isEqualTo("OPEN_APP");
        assertThat(notification.channelId()).isEqualTo("messages");
        assertThat(notification.notifyId()).isEqualTo(42);
        assertThat(notification.image()).isEqualTo("https://example.com/image.png");
        assertThat(notification.visibility()).isEqualTo(HmsNotificationVisibility.PRIVATE);
        assertThat(notification.importance()).isEqualTo(HmsNotificationImportance.LOW);
        assertThat(notification.foregroundShow()).isFalse();
    }

    @Test
    void rejectsBlankStringFields() {
        assertBlankRejected("title", () -> HmsAndroidNotification.builder().title(" ").build());
        assertBlankRejected("body", () -> HmsAndroidNotification.builder().body(" ").build());
        assertBlankRejected("icon", () -> HmsAndroidNotification.builder().icon(" ").build());
        assertBlankRejected("color", () -> HmsAndroidNotification.builder().color(" ").build());
        assertBlankRejected("sound", () -> HmsAndroidNotification.builder().sound(" ").build());
        assertBlankRejected("tag", () -> HmsAndroidNotification.builder().tag(" ").build());
        assertBlankRejected("clickAction", () -> HmsAndroidNotification.builder().clickAction(" ").build());
        assertBlankRejected("channelId", () -> HmsAndroidNotification.builder().channelId(" ").build());
        assertBlankRejected("image", () -> HmsAndroidNotification.builder().image(" ").build());
    }

    @Test
    void rejectsNonPositiveNotifyId() {
        assertThatThrownBy(() -> HmsAndroidNotification.builder().notifyId(0).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("notifyId must be positive");
        assertThatThrownBy(() -> HmsAndroidNotification.builder().notifyId(-1).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("notifyId must be positive");
    }

    private static void assertBlankRejected(String fieldName, ThrowingRunnable action) {
        assertThatThrownBy(action::run)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(fieldName + " must not be blank");
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run();
    }
}
