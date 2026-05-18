package ru.tardyon.maven.hms.push.core;

import java.time.Instant;

public final class AccessToken {
    private final String value;
    private final Instant expiresAt;

    public AccessToken(String value, Instant expiresAt) {
        this.value = HmsPushCredentials.requireText(value, "value");
        this.expiresAt = expiresAt == null ? Instant.EPOCH : expiresAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String value() {
        return value;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    @Override
    public String toString() {
        return "AccessToken{value='[REDACTED]', expiresAt=" + expiresAt + "}";
    }

    public static final class Builder {
        private String value;
        private Instant expiresAt;

        private Builder() {
        }

        public Builder value(String value) {
            this.value = value;
            return this;
        }

        public Builder expiresAt(Instant expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public AccessToken build() {
            return new AccessToken(value, expiresAt);
        }
    }
}
