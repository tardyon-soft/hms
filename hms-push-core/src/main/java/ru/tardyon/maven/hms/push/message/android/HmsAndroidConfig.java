package ru.tardyon.maven.hms.push.message.android;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class HmsAndroidConfig {
    private final Duration ttl;
    private final HmsUrgency urgency;
    private final HmsAndroidNotification notification;
    private final Map<String, Object> data;

    private HmsAndroidConfig(Builder builder) {
        this.ttl = validateTtl(builder.ttl);
        this.urgency = builder.urgency;
        this.notification = builder.notification;
        this.data = immutableMap(builder.data);
    }

    public static Builder builder() {
        return new Builder();
    }

    public Duration ttl() {
        return ttl;
    }

    public HmsUrgency urgency() {
        return urgency;
    }

    public HmsAndroidNotification notification() {
        return notification;
    }

    public Map<String, Object> data() {
        return data;
    }

    private static Duration validateTtl(Duration ttl) {
        if (ttl != null && (ttl.isZero() || ttl.isNegative())) {
            throw new IllegalArgumentException("ttl must be positive");
        }
        return ttl;
    }

    private static Map<String, Object> immutableMap(Map<String, Object> value) {
        if (value == null || value.isEmpty()) {
            return Map.of();
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(value));
    }

    public static final class Builder {
        private Duration ttl;
        private HmsUrgency urgency;
        private HmsAndroidNotification notification;
        private Map<String, Object> data;

        private Builder() {
        }

        public Builder ttl(Duration ttl) {
            this.ttl = ttl;
            return this;
        }

        public Builder urgency(HmsUrgency urgency) {
            this.urgency = urgency;
            return this;
        }

        public Builder notification(HmsAndroidNotification notification) {
            this.notification = notification;
            return this;
        }

        public Builder data(Map<String, Object> data) {
            this.data = data;
            return this;
        }

        public HmsAndroidConfig build() {
            return new HmsAndroidConfig(this);
        }
    }
}
