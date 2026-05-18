package ru.tardyon.maven.hms.push;

import ru.tardyon.maven.hms.push.auth.CachingHmsAccessTokenProvider;
import ru.tardyon.maven.hms.push.auth.HmsAccessTokenProvider;
import ru.tardyon.maven.hms.push.auth.HmsAuthClient;
import ru.tardyon.maven.hms.push.http.HmsHttpTransport;
import ru.tardyon.maven.hms.push.http.jdk.JdkHmsHttpTransport;
import ru.tardyon.maven.hms.push.internal.auth.DefaultHmsAuthClient;
import ru.tardyon.maven.hms.push.internal.client.DefaultAsyncHmsPushClient;
import ru.tardyon.maven.hms.push.internal.client.DefaultHmsPushClient;
import ru.tardyon.maven.hms.push.internal.response.HmsSendResponseParser;
import ru.tardyon.maven.hms.push.internal.serialization.HmsSendRequestJsonSerializer;
import ru.tardyon.maven.hms.push.jackson.JacksonHmsJsonCodec;
import ru.tardyon.maven.hms.push.json.HmsJsonCodec;
import ru.tardyon.maven.hms.push.retry.ExponentialBackoffHmsRetryPolicy;
import ru.tardyon.maven.hms.push.retry.ThreadHmsSleeper;
import ru.tardyon.maven.hms.push.validation.DefaultHmsMessageValidator;

import java.net.http.HttpClient;
import java.time.Clock;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;

public final class HmsPushClientFactory {
    private HmsPushClientFactory() {
    }

    public static HmsPushClient create(HmsPushOptions options) {
        HmsPushOptions checkedOptions = Objects.requireNonNull(options, "options");
        HmsJsonCodec jsonCodec = new JacksonHmsJsonCodec();
        HmsHttpTransport transport = new JdkHmsHttpTransport(HttpClient.newBuilder()
                .connectTimeout(checkedOptions.connectTimeout())
                .build());
        HmsAuthClient authClient = new DefaultHmsAuthClient(checkedOptions, transport, jsonCodec, Clock.systemUTC());
        HmsAccessTokenProvider tokenProvider = new CachingHmsAccessTokenProvider(
                authClient,
                Clock.systemUTC(),
                checkedOptions.tokenRefreshBeforeExpiration());
        return new DefaultHmsPushClient(
                checkedOptions,
                tokenProvider,
                transport,
                jsonCodec,
                new HmsSendRequestJsonSerializer(),
                new HmsSendResponseParser(),
                new DefaultHmsMessageValidator(),
                ExponentialBackoffHmsRetryPolicy.builder().build(),
                new ThreadHmsSleeper());
    }

    public static AsyncHmsPushClient createAsync(HmsPushOptions options) {
        return createAsync(options, ForkJoinPool.commonPool());
    }

    public static AsyncHmsPushClient createAsync(HmsPushOptions options, Executor executor) {
        return new DefaultAsyncHmsPushClient(create(options), Objects.requireNonNull(executor, "executor"));
    }
}
