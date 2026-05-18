package ru.tardyon.maven.hms.push.retry;

import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.exception.HmsAuthenticationException;
import ru.tardyon.maven.hms.push.exception.HmsAuthorizationException;
import ru.tardyon.maven.hms.push.exception.HmsRateLimitException;
import ru.tardyon.maven.hms.push.exception.HmsTemporaryException;
import ru.tardyon.maven.hms.push.exception.HmsTransportException;
import ru.tardyon.maven.hms.push.exception.HmsValidationException;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExponentialBackoffHmsRetryPolicyTest {
    private static final Instant STARTED_AT = Instant.parse("2026-05-15T10:00:00Z");

    @Test
    void backoffGrows() {
        ExponentialBackoffHmsRetryPolicy policy = ExponentialBackoffHmsRetryPolicy.builder()
                .initialDelay(Duration.ofMillis(100))
                .maxDelay(Duration.ofSeconds(1))
                .jitter(false)
                .build();

        assertThat(policy.nextDelay(context(1, new HmsTemporaryException("temporary"))))
                .isEqualTo(Duration.ofMillis(100));
        assertThat(policy.nextDelay(context(2, new HmsTemporaryException("temporary"))))
                .isEqualTo(Duration.ofMillis(200));
        assertThat(policy.nextDelay(context(3, new HmsTemporaryException("temporary"))))
                .isEqualTo(Duration.ofMillis(400));
    }

    @Test
    void maxDelayCapsBackoff() {
        ExponentialBackoffHmsRetryPolicy policy = ExponentialBackoffHmsRetryPolicy.builder()
                .initialDelay(Duration.ofMillis(500))
                .maxDelay(Duration.ofMillis(750))
                .jitter(false)
                .build();

        assertThat(policy.nextDelay(context(3, new HmsTemporaryException("temporary"))))
                .isEqualTo(Duration.ofMillis(750));
    }

    @Test
    void maxAttemptsRespected() {
        ExponentialBackoffHmsRetryPolicy policy = ExponentialBackoffHmsRetryPolicy.builder()
                .maxAttempts(3)
                .jitter(false)
                .build();

        assertThat(policy.shouldRetry(context(1, new HmsTemporaryException("temporary")))).isTrue();
        assertThat(policy.shouldRetry(context(2, new HmsTemporaryException("temporary")))).isTrue();
        assertThat(policy.shouldRetry(context(3, new HmsTemporaryException("temporary")))).isFalse();
    }

    @Test
    void validationNotRetried() {
        ExponentialBackoffHmsRetryPolicy policy = ExponentialBackoffHmsRetryPolicy.builder().build();

        assertThat(policy.shouldRetry(context(1, new HmsValidationException("invalid")))).isFalse();
    }

    @Test
    void temporaryRetried() {
        ExponentialBackoffHmsRetryPolicy policy = ExponentialBackoffHmsRetryPolicy.builder().build();

        assertThat(policy.shouldRetry(context(1, new HmsTemporaryException("temporary")))).isTrue();
    }

    @Test
    void rateLimitAndTransportRetried() {
        ExponentialBackoffHmsRetryPolicy policy = ExponentialBackoffHmsRetryPolicy.builder().build();

        assertThat(policy.shouldRetry(context(1, new HmsRateLimitException("rate limited")))).isTrue();
        assertThat(policy.shouldRetry(context(1, new HmsTransportException("transport")))).isTrue();
    }

    @Test
    void authenticationAndAuthorizationNotRetried() {
        ExponentialBackoffHmsRetryPolicy policy = ExponentialBackoffHmsRetryPolicy.builder().build();

        assertThat(policy.shouldRetry(context(1, new HmsAuthenticationException("auth")))).isFalse();
        assertThat(policy.shouldRetry(context(1, new HmsAuthorizationException("forbidden")))).isFalse();
    }

    @Test
    void validatesBuilderValues() {
        assertThatThrownBy(() -> ExponentialBackoffHmsRetryPolicy.builder().maxAttempts(0).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("maxAttempts must be positive");
        assertThatThrownBy(() -> ExponentialBackoffHmsRetryPolicy.builder().initialDelay(Duration.ZERO).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("initialDelay must be positive");
        assertThatThrownBy(() -> ExponentialBackoffHmsRetryPolicy.builder()
                .initialDelay(Duration.ofSeconds(2))
                .maxDelay(Duration.ofSeconds(1))
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("maxDelay must be greater than or equal to initialDelay");
    }

    @Test
    void retryContextRequiresPositiveAttemptAndStartedAt() {
        assertThatThrownBy(() -> HmsRetryContext.builder().attempt(0).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("attempt must be positive");
        assertThatThrownBy(() -> HmsRetryContext.builder().startedAt(null).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("startedAt");
    }

    private static HmsRetryContext context(int attempt, Throwable error) {
        return HmsRetryContext.builder()
                .attempt(attempt)
                .lastError(error)
                .startedAt(STARTED_AT)
                .build();
    }
}
