package ru.tardyon.maven.hms.push.auth;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsAccessTokenTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-05-15T10:00:00Z"), ZoneOffset.UTC);

    @Test
    void validatesRequiredFieldsAndRedactsValue() {
        assertThatThrownBy(() -> HmsAccessToken.builder()
                .value(" ")
                .expiresAt(Instant.parse("2026-05-15T10:00:01Z"))
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("value must not be blank");
        assertThatThrownBy(() -> HmsAccessToken.builder()
                .value("access-token")
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("expiresAt");

        HmsAccessToken token = HmsAccessToken.builder()
                .value("access-token")
                .expiresAt(Instant.parse("2026-05-15T10:00:01Z"))
                .build();

        assertThat(token.toString()).doesNotContain("access-token");
    }

    @Test
    void detectsExpiredAndSoonExpiringTokens() {
        HmsAccessToken expired = HmsAccessToken.builder()
                .value("access-token")
                .expiresAt(Instant.parse("2026-05-15T10:00:00Z"))
                .build();
        HmsAccessToken fresh = HmsAccessToken.builder()
                .value("access-token")
                .expiresAt(Instant.parse("2026-05-15T10:02:00Z"))
                .build();

        assertThat(expired.isExpired(clock)).isTrue();
        assertThat(fresh.isExpired(clock)).isFalse();
        assertThat(fresh.expiresSoon(clock, Duration.ofMinutes(3))).isTrue();
        assertThat(fresh.expiresSoon(clock, Duration.ofSeconds(30))).isFalse();
    }
}
