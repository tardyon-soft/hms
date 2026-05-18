package ru.tardyon.maven.hms.push.retry;

import ru.tardyon.maven.hms.push.http.HmsHttpResponse;

import java.time.Instant;
import java.util.Objects;

public final class HmsRetryContext {
    private final int attempt;
    private final Throwable lastError;
    private final HmsHttpResponse lastResponse;
    private final Instant startedAt;

    private HmsRetryContext(Builder builder) {
        if (builder.attempt < 1) {
            throw new IllegalArgumentException("attempt must be positive");
        }
        this.attempt = builder.attempt;
        this.lastError = builder.lastError;
        this.lastResponse = builder.lastResponse;
        this.startedAt = Objects.requireNonNull(builder.startedAt, "startedAt");
    }

    public static Builder builder() {
        return new Builder();
    }

    public int attempt() {
        return attempt;
    }

    public Throwable lastError() {
        return lastError;
    }

    public HmsHttpResponse lastResponse() {
        return lastResponse;
    }

    public Instant startedAt() {
        return startedAt;
    }

    public static final class Builder {
        private int attempt = 1;
        private Throwable lastError;
        private HmsHttpResponse lastResponse;
        private Instant startedAt = Instant.now();

        private Builder() {
        }

        public Builder attempt(int attempt) {
            this.attempt = attempt;
            return this;
        }

        public Builder lastError(Throwable lastError) {
            this.lastError = lastError;
            return this;
        }

        public Builder lastResponse(HmsHttpResponse lastResponse) {
            this.lastResponse = lastResponse;
            return this;
        }

        public Builder startedAt(Instant startedAt) {
            this.startedAt = startedAt;
            return this;
        }

        public HmsRetryContext build() {
            return new HmsRetryContext(this);
        }
    }
}
