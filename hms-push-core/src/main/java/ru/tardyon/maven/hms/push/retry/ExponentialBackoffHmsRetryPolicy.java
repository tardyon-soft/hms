package ru.tardyon.maven.hms.push.retry;

import ru.tardyon.maven.hms.push.exception.HmsRateLimitException;
import ru.tardyon.maven.hms.push.exception.HmsTemporaryException;
import ru.tardyon.maven.hms.push.exception.HmsTransportException;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

public final class ExponentialBackoffHmsRetryPolicy implements HmsRetryPolicy {
    public static final int DEFAULT_MAX_ATTEMPTS = 3;
    public static final Duration DEFAULT_INITIAL_DELAY = Duration.ofMillis(200);
    public static final Duration DEFAULT_MAX_DELAY = Duration.ofSeconds(2);
    public static final boolean DEFAULT_JITTER = true;

    private final int maxAttempts;
    private final Duration initialDelay;
    private final Duration maxDelay;
    private final boolean jitter;

    private ExponentialBackoffHmsRetryPolicy(Builder builder) {
        this.maxAttempts = requirePositive(builder.maxAttempts, "maxAttempts");
        this.initialDelay = requirePositive(builder.initialDelay, "initialDelay");
        this.maxDelay = requirePositive(builder.maxDelay, "maxDelay");
        if (maxDelay.compareTo(initialDelay) < 0) {
            throw new IllegalArgumentException("maxDelay must be greater than or equal to initialDelay");
        }
        this.jitter = builder.jitter;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int maxAttempts() {
        return maxAttempts;
    }

    public Duration initialDelay() {
        return initialDelay;
    }

    public Duration maxDelay() {
        return maxDelay;
    }

    public boolean jitter() {
        return jitter;
    }

    @Override
    public boolean shouldRetry(HmsRetryContext context) {
        Objects.requireNonNull(context, "context");
        return context.attempt() < maxAttempts && isRetryable(context.lastError());
    }

    @Override
    public Duration nextDelay(HmsRetryContext context) {
        Objects.requireNonNull(context, "context");
        Duration cappedDelay = cap(multiply(initialDelay, multiplier(context.attempt())));
        if (!jitter || cappedDelay.isZero()) {
            return cappedDelay;
        }
        long millis = cappedDelay.toMillis();
        if (millis <= 1) {
            return cappedDelay;
        }
        return Duration.ofMillis(ThreadLocalRandom.current().nextLong(1, millis + 1));
    }

    private static boolean isRetryable(Throwable error) {
        return error instanceof HmsTemporaryException
                || error instanceof HmsRateLimitException
                || error instanceof HmsTransportException;
    }

    private Duration cap(Duration delay) {
        return delay.compareTo(maxDelay) > 0 ? maxDelay : delay;
    }

    private static Duration multiply(Duration duration, long multiplier) {
        long millis = duration.toMillis();
        if (millis > Long.MAX_VALUE / multiplier) {
            return Duration.ofMillis(Long.MAX_VALUE);
        }
        return Duration.ofMillis(millis * multiplier);
    }

    private static long multiplier(int attempt) {
        if (attempt <= 1) {
            return 1;
        }
        int shift = Math.min(attempt - 1, 62);
        return 1L << shift;
    }

    private static int requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return value;
    }

    private static Duration requirePositive(Duration value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return value;
    }

    public static final class Builder {
        private int maxAttempts = DEFAULT_MAX_ATTEMPTS;
        private Duration initialDelay = DEFAULT_INITIAL_DELAY;
        private Duration maxDelay = DEFAULT_MAX_DELAY;
        private boolean jitter = DEFAULT_JITTER;

        private Builder() {
        }

        public Builder maxAttempts(int maxAttempts) {
            this.maxAttempts = maxAttempts;
            return this;
        }

        public Builder initialDelay(Duration initialDelay) {
            this.initialDelay = initialDelay;
            return this;
        }

        public Builder maxDelay(Duration maxDelay) {
            this.maxDelay = maxDelay;
            return this;
        }

        public Builder jitter(boolean jitter) {
            this.jitter = jitter;
            return this;
        }

        public ExponentialBackoffHmsRetryPolicy build() {
            return new ExponentialBackoffHmsRetryPolicy(this);
        }
    }
}
