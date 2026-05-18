package ru.tardyon.maven.hms.push.auth;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class HmsAccessToken {
    private final String value;
    private final Instant expiresAt;

    private HmsAccessToken(Builder builder) {
        this.value = requireText(builder.value, "value");
        this.expiresAt = Objects.requireNonNull(builder.expiresAt, "expiresAt");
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

    public boolean isExpired(Clock clock) {
        return !expiresAt.isAfter(Instant.now(Objects.requireNonNull(clock, "clock")));
    }

    public boolean expiresSoon(Clock clock, Duration threshold) {
        Objects.requireNonNull(threshold, "threshold");
        return !expiresAt.isAfter(Instant.now(Objects.requireNonNull(clock, "clock")).plus(threshold));
    }

    @Override
    public String toString() {
        return "HmsAccessToken{value='[REDACTED]', expiresAt=" + expiresAt + '}';
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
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

        public HmsAccessToken build() {
            return new HmsAccessToken(this);
        }
    }
}
