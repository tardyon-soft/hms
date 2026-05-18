package ru.tardyon.maven.hms.push.core;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class HmsPushMessage {
    private final String token;
    private final Notification notification;
    private final String data;

    private HmsPushMessage(Builder builder) {
        this.token = HmsPushCredentials.requireText(builder.token, "token");
        this.notification = builder.notification;
        this.data = builder.data;
    }

    public static Builder builder() {
        return new Builder();
    }

    @JsonProperty("token")
    public String token() {
        return token;
    }

    @JsonProperty("notification")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public Notification notification() {
        return notification;
    }

    @JsonProperty("data")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public String data() {
        return data;
    }

    @Override
    public String toString() {
        return "HmsPushMessage{token='[REDACTED]', notification=" + notification + ", data=" + data + "}";
    }

    public static final class Builder {
        private String token;
        private Notification notification;
        private String data;

        private Builder() {
        }

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder notification(Notification notification) {
            this.notification = notification;
            return this;
        }

        public Builder data(String data) {
            this.data = data;
            return this;
        }

        public HmsPushMessage build() {
            return new HmsPushMessage(this);
        }
    }

    public static final class Notification {
        private final String title;
        private final String body;

        private Notification(NotificationBuilder builder) {
            this.title = HmsPushCredentials.requireText(builder.title, "title");
            this.body = HmsPushCredentials.requireText(builder.body, "body");
        }

        public static NotificationBuilder builder() {
            return new NotificationBuilder();
        }

        @JsonProperty("title")
        public String title() {
            return title;
        }

        @JsonProperty("body")
        public String body() {
            return body;
        }
    }

    public static final class NotificationBuilder {
        private String title;
        private String body;

        private NotificationBuilder() {
        }

        public NotificationBuilder title(String title) {
            this.title = title;
            return this;
        }

        public NotificationBuilder body(String body) {
            this.body = body;
            return this;
        }

        public Notification build() {
            return new Notification(this);
        }
    }
}
