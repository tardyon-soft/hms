package ru.tardyon.maven.hms.push.auth;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CachingHmsAccessTokenProviderTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-05-15T10:00:00Z"), ZoneOffset.UTC);
    private static final Duration REFRESH_BEFORE_EXPIRATION = Duration.ofSeconds(60);

    @Test
    void firstGetTokenRequestsToken() {
        HmsAuthClient authClient = mock(HmsAuthClient.class);
        HmsAccessToken token = token("access-token", "2026-05-15T11:00:00Z");
        when(authClient.requestToken()).thenReturn(token);
        CachingHmsAccessTokenProvider provider = provider(authClient);

        assertThat(provider.getToken()).isSameAs(token);

        verify(authClient).requestToken();
    }

    @Test
    void secondGetTokenReturnsCachedToken() {
        HmsAuthClient authClient = mock(HmsAuthClient.class);
        HmsAccessToken token = token("access-token", "2026-05-15T11:00:00Z");
        when(authClient.requestToken()).thenReturn(token);
        CachingHmsAccessTokenProvider provider = provider(authClient);

        assertThat(provider.getToken()).isSameAs(token);
        assertThat(provider.getToken()).isSameAs(token);

        verify(authClient, times(1)).requestToken();
    }

    @Test
    void expiresSoonCausesRefresh() {
        HmsAuthClient authClient = mock(HmsAuthClient.class);
        HmsAccessToken soonExpiring = token("soon-expiring-token", "2026-05-15T10:00:30Z");
        HmsAccessToken fresh = token("fresh-token", "2026-05-15T11:00:00Z");
        when(authClient.requestToken()).thenReturn(soonExpiring, fresh);
        CachingHmsAccessTokenProvider provider = provider(authClient);

        assertThat(provider.refreshToken()).isSameAs(soonExpiring);
        assertThat(provider.getToken()).isSameAs(fresh);

        verify(authClient, times(2)).requestToken();
    }

    @Test
    void concurrentGetTokenCallsPerformOnlyOneRequest() throws Exception {
        int threadCount = 8;
        CountDownLatch requestStarted = new CountDownLatch(1);
        CountDownLatch releaseRequest = new CountDownLatch(1);
        AtomicInteger requestCount = new AtomicInteger();
        HmsAccessToken token = token("access-token", "2026-05-15T11:00:00Z");
        HmsAuthClient authClient = () -> {
            requestCount.incrementAndGet();
            requestStarted.countDown();
            try {
                releaseRequest.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError(e);
            }
            return token;
        };
        CachingHmsAccessTokenProvider provider = provider(authClient);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Callable<HmsAccessToken>> tasks = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                tasks.add(provider::getToken);
            }
            List<Future<HmsAccessToken>> futures = tasks.stream()
                    .map(executor::submit)
                    .toList();
            assertThat(requestStarted.await(5, TimeUnit.SECONDS)).isTrue();
            releaseRequest.countDown();

            for (Future<HmsAccessToken> future : futures) {
                assertThat(future.get(5, TimeUnit.SECONDS)).isSameAs(token);
            }
            assertThat(requestCount).hasValue(1);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void rejectsNegativeRefreshThreshold() {
        assertThatThrownBy(() -> new CachingHmsAccessTokenProvider(
                mock(HmsAuthClient.class),
                CLOCK,
                Duration.ofSeconds(-1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("refreshBeforeExpiration must not be negative");
    }

    private static CachingHmsAccessTokenProvider provider(HmsAuthClient authClient) {
        return new CachingHmsAccessTokenProvider(authClient, CLOCK, REFRESH_BEFORE_EXPIRATION);
    }

    private static HmsAccessToken token(String value, String expiresAt) {
        return HmsAccessToken.builder()
                .value(value)
                .expiresAt(Instant.parse(expiresAt))
                .build();
    }
}
