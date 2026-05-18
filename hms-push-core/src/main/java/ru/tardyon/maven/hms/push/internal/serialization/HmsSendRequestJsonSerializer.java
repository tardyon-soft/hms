package ru.tardyon.maven.hms.push.internal.serialization;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.tardyon.maven.hms.push.jackson.JacksonHmsJsonCodec;
import ru.tardyon.maven.hms.push.json.HmsJsonException;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidConfig;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidNotification;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class HmsSendRequestJsonSerializer {
    private final ObjectMapper objectMapper;

    public HmsSendRequestJsonSerializer() {
        this(new JacksonHmsJsonCodec().objectMapper());
    }

    public HmsSendRequestJsonSerializer(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    }

    public String serialize(HmsSendRequest request) {
        Objects.requireNonNull(request, "request");
        try {
            return objectMapper.writeValueAsString(toWireRequest(request));
        } catch (JsonProcessingException e) {
            throw new HmsJsonException("Failed to serialize HMS send request", e);
        }
    }

    private Map<String, Object> toWireRequest(HmsSendRequest request) throws JsonProcessingException {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("validate_only", request.validateOnly());
        root.put("message", toWireMessage(request.message()));
        return root;
    }

    private Map<String, Object> toWireMessage(HmsMessage message) throws JsonProcessingException {
        Map<String, Object> wire = new LinkedHashMap<>();
        putIfNotNull(wire, "notification", toWireNotification(message.notification()));
        if (!message.data().isEmpty()) {
            wire.put("data", objectMapper.writeValueAsString(message.data()));
        } else {
            putIfNotNull(wire, "data", message.rawData());
        }
        putIfNotNull(wire, "android", toWireAndroid(message.android()));
        if (!message.tokens().isEmpty()) {
            wire.put("token", message.tokens());
        }
        putIfNotNull(wire, "topic", message.topic());
        putIfNotNull(wire, "condition", message.condition());
        return wire;
    }

    private Map<String, Object> toWireNotification(HmsNotification notification) {
        if (notification == null) {
            return null;
        }
        Map<String, Object> wire = new LinkedHashMap<>();
        putIfNotNull(wire, "title", notification.title());
        putIfNotNull(wire, "body", notification.body());
        putIfNotNull(wire, "image", notification.image());
        return wire;
    }

    private Map<String, Object> toWireAndroid(HmsAndroidConfig android) {
        if (android == null) {
            return null;
        }
        Map<String, Object> wire = new LinkedHashMap<>();
        putIfNotNull(wire, "ttl", formatTtl(android.ttl()));
        putIfNotNull(wire, "urgency", android.urgency() == null ? null : android.urgency().name());
        putIfNotNull(wire, "notification", toWireAndroidNotification(android.notification()));
        // TODO: confirm HMS Push Android config data wire-format before serializing android.data().
        return wire;
    }

    private Map<String, Object> toWireAndroidNotification(HmsAndroidNotification notification) {
        if (notification == null) {
            return null;
        }
        Map<String, Object> wire = new LinkedHashMap<>();
        putIfNotNull(wire, "title", notification.title());
        putIfNotNull(wire, "body", notification.body());
        putIfNotNull(wire, "icon", notification.icon());
        putIfNotNull(wire, "color", notification.color());
        putIfNotNull(wire, "sound", notification.sound());
        putIfNotNull(wire, "tag", notification.tag());
        putIfNotNull(wire, "click_action", notification.clickAction());
        putIfNotNull(wire, "channel_id", notification.channelId());
        putIfNotNull(wire, "notify_id", notification.notifyId());
        putIfNotNull(wire, "image", notification.image());
        putIfNotNull(wire, "visibility", notification.visibility() == null ? null : notification.visibility().name());
        putIfNotNull(wire, "importance", notification.importance() == null ? null : notification.importance().name());
        putIfNotNull(wire, "foreground_show", notification.foregroundShow());
        return wire;
    }

    private static String formatTtl(Duration ttl) {
        return ttl == null ? null : ttl.toSeconds() + "s";
    }

    private static void putIfNotNull(Map<String, Object> target, String key, Object value) {
        if (value != null) {
            target.put(key, value);
        }
    }
}
