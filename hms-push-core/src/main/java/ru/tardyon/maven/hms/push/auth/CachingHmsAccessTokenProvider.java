package ru.tardyon.maven.hms.push.auth;

import java.time.Clock;
import java.time.Duration;
import java.util.Objects;

public final class CachingHmsAccessTokenProvider implements HmsAccessTokenProvider {
    private final HmsAuthClient authClient;
    private final Clock clock;
    private final Duration refreshBeforeExpiration;
    private final Object lock = new Object();

    private volatile HmsAccessToken cachedToken;

    public CachingHmsAccessTokenProvider(
            HmsAuthClient authClient,
            Clock clock,
            Duration refreshBeforeExpiration) {
        this.authClient = Objects.requireNonNull(authClient, "authClient");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.refreshBeforeExpiration = Objects.requireNonNull(refreshBeforeExpiration, "refreshBeforeExpiration");
        if (refreshBeforeExpiration.isNegative()) {
            throw new IllegalArgumentException("refreshBeforeExpiration must not be negative");
        }
    }

    @Override
    public HmsAccessToken getToken() {
        HmsAccessToken token = cachedToken;
        if (isUsable(token)) {
            return token;
        }
        return refreshToken();
    }

    @Override
    public HmsAccessToken refreshToken() {
        synchronized (lock) {
            HmsAccessToken token = cachedToken;
            if (isUsable(token)) {
                return token;
            }
            HmsAccessToken refreshedToken = authClient.requestToken();
            cachedToken = refreshedToken;
            return refreshedToken;
        }
    }

    private boolean isUsable(HmsAccessToken token) {
        return token != null
                && !token.isExpired(clock)
                && !token.expiresSoon(clock, refreshBeforeExpiration);
    }
}
