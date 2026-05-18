package ru.tardyon.maven.hms.push.topic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public final class HmsTopicSubscriptionRequest {
    private final String topic;
    private final List<String> tokens;

    private HmsTopicSubscriptionRequest(Builder builder) {
        this.topic = requireText(builder.topic, "topic");
        this.tokens = immutableTokens(builder.tokens);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String topic() {
        return topic;
    }

    public List<String> tokens() {
        return tokens;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    private static List<String> immutableTokens(Collection<String> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            throw new IllegalArgumentException("tokens must not be empty");
        }
        List<String> copy = new ArrayList<>(tokens);
        for (String token : copy) {
            requireText(token, "tokens");
        }
        return Collections.unmodifiableList(copy);
    }

    public static final class Builder {
        private String topic;
        private final List<String> tokens = new ArrayList<>();

        private Builder() {
        }

        public Builder topic(String topic) {
            this.topic = topic;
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

        public HmsTopicSubscriptionRequest build() {
            return new HmsTopicSubscriptionRequest(this);
        }
    }
}
