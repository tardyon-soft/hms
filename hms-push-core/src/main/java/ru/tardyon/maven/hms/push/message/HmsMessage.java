package ru.tardyon.maven.hms.push.message;

import ru.tardyon.maven.hms.push.message.android.HmsAndroidConfig;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HmsMessage {
    private final HmsNotification notification;
    private final Map<String, Object> data;
    private final String rawData;
    private final HmsAndroidConfig android;
    private final List<String> tokens;
    private final String topic;
    private final String condition;

    private HmsMessage(Builder builder) {
        this.notification = builder.notification;
        this.data = immutableMap(builder.data);
        this.rawData = normalize(builder.rawData);
        this.android = builder.android;
        this.tokens = immutableList(builder.tokens);
        this.topic = normalize(builder.topic);
        this.condition = normalize(builder.condition);
        validate();
    }

    public static Builder builder() {
        return new Builder();
    }

    public HmsNotification notification() {
        return notification;
    }

    public Map<String, Object> data() {
        return data;
    }

    public String rawData() {
        return rawData;
    }

    public HmsAndroidConfig android() {
        return android;
    }

    public List<String> tokens() {
        return tokens;
    }

    public String topic() {
        return topic;
    }

    public String condition() {
        return condition;
    }

    @Override
    public String toString() {
        return "HmsMessage{"
                + "notification=" + notification
                + ", data=" + data
                + ", rawData=" + rawData
                + ", android=" + android
                + ", tokens=[REDACTED,count=" + tokens.size() + ']'
                + ", topic='" + topic + '\''
                + ", condition='" + condition + '\''
                + '}';
    }

    private void validate() {
        int targetCount = 0;
        if (!tokens.isEmpty()) {
            targetCount++;
        }
        if (topic != null) {
            targetCount++;
        }
        if (condition != null) {
            targetCount++;
        }
        if (targetCount == 0) {
            throw new IllegalArgumentException("message must have exactly one target");
        }
        if (targetCount > 1) {
            throw new IllegalArgumentException("message must not have several targets");
        }
        for (String token : tokens) {
            if (token == null || token.isBlank()) {
                throw new IllegalArgumentException("tokens must not contain blank strings");
            }
        }
        if (!data.isEmpty() && rawData != null) {
            throw new IllegalArgumentException("data and rawData cannot both be set");
        }
        if (notification == null && data.isEmpty() && rawData == null && android == null) {
            throw new IllegalArgumentException("notification, data, rawData, and android cannot all be absent");
        }
    }

    private static Map<String, Object> immutableMap(Map<String, Object> value) {
        if (value == null || value.isEmpty()) {
            return Map.of();
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(value));
    }

    private static List<String> immutableList(Collection<String> value) {
        if (value == null || value.isEmpty()) {
            return List.of();
        }
        return Collections.unmodifiableList(new ArrayList<>(value));
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    public static final class Builder {
        private HmsNotification notification;
        private Map<String, Object> data;
        private String rawData;
        private HmsAndroidConfig android;
        private final List<String> tokens = new ArrayList<>();
        private String topic;
        private String condition;

        private Builder() {
        }

        public Builder notification(HmsNotification notification) {
            this.notification = notification;
            return this;
        }

        public Builder data(Map<String, Object> data) {
            this.data = data;
            return this;
        }

        public Builder rawData(String rawData) {
            this.rawData = rawData;
            return this;
        }

        public Builder android(HmsAndroidConfig android) {
            this.android = android;
            return this;
        }

        public Builder token(String token) {
            this.tokens.add(token);
            return this;
        }

        public Builder tokens(Collection<String> tokens) {
            if (tokens != null) {
                this.tokens.addAll(tokens);
            }
            return this;
        }

        public Builder topic(String topic) {
            this.topic = topic;
            return this;
        }

        public Builder condition(String condition) {
            this.condition = condition;
            return this;
        }

        public HmsMessage build() {
            return new HmsMessage(this);
        }
    }
}
