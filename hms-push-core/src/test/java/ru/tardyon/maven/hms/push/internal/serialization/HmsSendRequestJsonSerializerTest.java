package ru.tardyon.maven.hms.push.internal.serialization;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidConfig;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidNotification;
import ru.tardyon.maven.hms.push.message.android.HmsNotificationImportance;
import ru.tardyon.maven.hms.push.message.android.HmsNotificationVisibility;
import ru.tardyon.maven.hms.push.message.android.HmsUrgency;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class HmsSendRequestJsonSerializerTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HmsSendRequestJsonSerializer serializer = new HmsSendRequestJsonSerializer();

    @Test
    void serializesNotificationByToken() throws Exception {
        HmsMessage message = HmsMessage.builder()
                .token("device-token")
                .notification(HmsNotification.builder()
                        .title("Title")
                        .body("Body")
                        .image("https://example.com/image.png")
                        .build())
                .android(HmsAndroidConfig.builder()
                        .urgency(HmsUrgency.HIGH)
                        .notification(HmsAndroidNotification.builder()
                                .title("Android title")
                                .body("Android body")
                                .icon("ic_push")
                                .color("#ffffff")
                                .sound("default")
                                .tag("tag")
                                .clickAction("OPEN_APP")
                                .channelId("push")
                                .notifyId(1)
                                .image("https://example.com/android.png")
                                .visibility(HmsNotificationVisibility.PUBLIC)
                                .importance(HmsNotificationImportance.NORMAL)
                                .foregroundShow(true)
                                .build())
                        .build())
                .build();

        JsonNode root = serialize(HmsSendRequest.of(message));

        assertThat(root.path("validate_only").asBoolean()).isFalse();
        JsonNode wireMessage = root.path("message");
        assertThat(wireMessage.path("token")).hasSize(1);
        assertThat(wireMessage.path("token").get(0).asText()).isEqualTo("device-token");
        assertThat(wireMessage.path("notification").path("title").asText()).isEqualTo("Title");
        assertThat(wireMessage.path("notification").path("body").asText()).isEqualTo("Body");
        assertThat(wireMessage.path("notification").path("image").asText()).isEqualTo("https://example.com/image.png");

        JsonNode androidNotification = wireMessage.path("android").path("notification");
        assertThat(wireMessage.path("android").path("urgency").asText()).isEqualTo("HIGH");
        assertThat(androidNotification.path("title").asText()).isEqualTo("Android title");
        assertThat(androidNotification.path("body").asText()).isEqualTo("Android body");
        assertThat(androidNotification.path("icon").asText()).isEqualTo("ic_push");
        assertThat(androidNotification.path("color").asText()).isEqualTo("#ffffff");
        assertThat(androidNotification.path("sound").asText()).isEqualTo("default");
        assertThat(androidNotification.path("tag").asText()).isEqualTo("tag");
        assertThat(androidNotification.path("click_action").asText()).isEqualTo("OPEN_APP");
        assertThat(androidNotification.path("channel_id").asText()).isEqualTo("push");
        assertThat(androidNotification.path("notify_id").asInt()).isEqualTo(1);
        assertThat(androidNotification.path("image").asText()).isEqualTo("https://example.com/android.png");
        assertThat(androidNotification.path("visibility").asText()).isEqualTo("PUBLIC");
        assertThat(androidNotification.path("importance").asText()).isEqualTo("NORMAL");
        assertThat(androidNotification.path("foreground_show").asBoolean()).isTrue();
    }

    @Test
    void serializesDataByTokenAsJsonString() throws Exception {
        HmsMessage message = HmsMessage.builder()
                .token("device-token")
                .data(Map.of("orderId", "123"))
                .build();

        JsonNode root = serialize(HmsSendRequest.of(message));

        JsonNode dataString = root.path("message").path("data");
        assertThat(dataString.isTextual()).isTrue();
        assertThat(objectMapper.readTree(dataString.asText()).path("orderId").asText()).isEqualTo("123");
    }

    @Test
    void serializesTopicMessage() throws Exception {
        HmsMessage message = HmsMessage.builder()
                .topic("news")
                .rawData("{\"kind\":\"topic\"}")
                .build();

        JsonNode root = serialize(HmsSendRequest.of(message));

        assertThat(root.path("message").path("topic").asText()).isEqualTo("news");
        assertThat(root.path("message").path("data").asText()).isEqualTo("{\"kind\":\"topic\"}");
    }

    @Test
    void serializesConditionMessage() throws Exception {
        HmsMessage message = HmsMessage.builder()
                .condition("'sports' in topics")
                .rawData("{\"kind\":\"condition\"}")
                .build();

        JsonNode root = serialize(HmsSendRequest.of(message));

        assertThat(root.path("message").path("condition").asText()).isEqualTo("'sports' in topics");
        assertThat(root.path("message").path("data").asText()).isEqualTo("{\"kind\":\"condition\"}");
    }

    @Test
    void serializesValidateOnlyTrue() throws Exception {
        HmsMessage message = HmsMessage.builder()
                .token("device-token")
                .notification(HmsNotification.builder().title("Title").build())
                .build();

        JsonNode root = serialize(HmsSendRequest.validateOnly(message));

        assertThat(root.path("validate_only").asBoolean()).isTrue();
    }

    @Test
    void serializesTtlDurationAsSeconds() throws Exception {
        HmsMessage message = HmsMessage.builder()
                .token("device-token")
                .notification(HmsNotification.builder().title("Title").build())
                .android(HmsAndroidConfig.builder()
                        .ttl(Duration.ofHours(1))
                        .urgency(HmsUrgency.NORMAL)
                        .build())
                .build();

        JsonNode root = serialize(HmsSendRequest.of(message));

        assertThat(root.path("message").path("android").path("ttl").asText()).isEqualTo("3600s");
        assertThat(root.path("message").path("android").path("urgency").asText()).isEqualTo("NORMAL");
    }

    private JsonNode serialize(HmsSendRequest request) throws Exception {
        return objectMapper.readTree(serializer.serialize(request));
    }
}
