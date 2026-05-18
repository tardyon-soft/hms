package ru.tardyon.maven.hms.push.spring;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.auth.HmsAccessToken;
import ru.tardyon.maven.hms.push.auth.HmsAccessTokenProvider;
import ru.tardyon.maven.hms.push.exception.HmsAuthenticationException;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MeteredHmsAccessTokenProviderTest {
    private final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();

    @Test
    void refreshTokenIncrementsSuccessMetric() {
        HmsAccessToken token = HmsAccessToken.builder()
                .value("access-token")
                .expiresAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();
        HmsAccessTokenProvider provider = new MeteredHmsAccessTokenProvider(
                "default",
                new StubHmsAccessTokenProvider(token),
                meterRegistry);

        assertThat(provider.refreshToken()).isSameAs(token);

        assertThat(meterRegistry.get("hms.push.token.refresh")
                .tags("app", "default",
                        "operation", "refreshToken",
                        "result", "success",
                        "errorType", "none",
                        "huaweiCode", "none")
                .counter()
                .count()).isEqualTo(1.0d);
    }

    @Test
    void refreshTokenIncrementsFailureMetric() {
        HmsAuthenticationException exception = new HmsAuthenticationException(
                401,
                "401001",
                "authentication failed client_secret=very-secret-client-secret",
                "request-id");
        HmsAccessTokenProvider provider = new MeteredHmsAccessTokenProvider(
                "default",
                new StubHmsAccessTokenProvider(exception),
                meterRegistry);

        assertThatThrownBy(provider::refreshToken).isSameAs(exception);

        assertThat(meterRegistry.get("hms.push.token.refresh")
                .tags("app", "default",
                        "operation", "refreshToken",
                        "result", "failure",
                        "errorType", "AUTHENTICATION",
                        "huaweiCode", "401001")
                .counter()
                .count()).isEqualTo(1.0d);
    }

    private static final class StubHmsAccessTokenProvider implements HmsAccessTokenProvider {
        private final HmsAccessToken token;
        private final RuntimeException exception;

        private StubHmsAccessTokenProvider(HmsAccessToken token) {
            this.token = token;
            this.exception = null;
        }

        private StubHmsAccessTokenProvider(RuntimeException exception) {
            this.token = null;
            this.exception = exception;
        }

        @Override
        public HmsAccessToken getToken() {
            return refreshToken();
        }

        @Override
        public HmsAccessToken refreshToken() {
            if (exception != null) {
                throw exception;
            }
            return token;
        }
    }
}
