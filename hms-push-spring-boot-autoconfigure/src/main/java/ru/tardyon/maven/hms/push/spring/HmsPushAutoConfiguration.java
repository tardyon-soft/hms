package ru.tardyon.maven.hms.push.spring;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.HmsPushOptions;
import ru.tardyon.maven.hms.push.auth.CachingHmsAccessTokenProvider;
import ru.tardyon.maven.hms.push.auth.HmsAccessTokenProvider;
import ru.tardyon.maven.hms.push.auth.HmsAuthClient;
import ru.tardyon.maven.hms.push.http.HmsHttpTransport;
import ru.tardyon.maven.hms.push.http.jdk.JdkHmsHttpTransport;
import ru.tardyon.maven.hms.push.internal.auth.DefaultHmsAuthClient;
import ru.tardyon.maven.hms.push.internal.client.DefaultHmsPushClient;
import ru.tardyon.maven.hms.push.internal.response.HmsSendResponseParser;
import ru.tardyon.maven.hms.push.internal.serialization.HmsSendRequestJsonSerializer;
import ru.tardyon.maven.hms.push.jackson.JacksonHmsJsonCodec;
import ru.tardyon.maven.hms.push.json.HmsJsonCodec;
import ru.tardyon.maven.hms.push.retry.ExponentialBackoffHmsRetryPolicy;
import ru.tardyon.maven.hms.push.retry.HmsRetryPolicy;
import ru.tardyon.maven.hms.push.retry.ThreadHmsSleeper;
import ru.tardyon.maven.hms.push.validation.DefaultHmsMessageValidator;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@AutoConfiguration
@EnableConfigurationProperties(HmsPushProperties.class)
@ConditionalOnClass(HmsPushClient.class)
@ConditionalOnProperty(prefix = "hms.push", name = "enabled", havingValue = "true", matchIfMissing = true)
public class HmsPushAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    HmsJsonCodec hmsJsonCodec(ObjectProvider<ObjectMapper> objectMapper) {
        ObjectMapper mapper = objectMapper.getIfAvailable();
        return mapper == null ? new JacksonHmsJsonCodec() : new JacksonHmsJsonCodec(mapper);
    }

    @Bean
    @ConditionalOnMissingBean
    HmsHttpTransport hmsHttpTransport() {
        return new JdkHmsHttpTransport();
    }

    @Bean
    @ConditionalOnMissingBean({HmsPushClientRegistry.class, HmsPushClient.class})
    HmsPushClientRegistry hmsPushClientRegistry(
            HmsPushProperties properties,
            HmsJsonCodec jsonCodec,
            HmsHttpTransport transport,
            ObjectProvider<HmsAccessTokenProviderCustomizer> tokenProviderCustomizers) {
        if (properties.getApps().isEmpty()) {
            throw new IllegalStateException("No HMS Push apps configured. Configure at least one app under hms.push.apps.");
        }
        if (!properties.getApps().containsKey(properties.getDefaultApp())) {
            throw new IllegalStateException("Default HMS Push app '" + properties.getDefaultApp()
                    + "' is not configured under hms.push.apps.");
        }

        Map<String, HmsPushClient> clients = new LinkedHashMap<>();
        properties.getApps().forEach((appName, appProperties) ->
                clients.put(appName, createClient(
                        appName,
                        properties,
                        appProperties,
                        jsonCodec,
                        transport,
                        tokenProviderCustomizers)));
        return new HmsPushClientRegistry(clients);
    }

    @Bean
    @ConditionalOnMissingBean
    HmsPushClient hmsPushClient(HmsPushProperties properties, HmsPushClientRegistry registry) {
        return registry.getClient(properties.getDefaultApp());
    }

    private static HmsPushClient createClient(
            String appName,
            HmsPushProperties properties,
            HmsPushAppProperties app,
            HmsJsonCodec jsonCodec,
            HmsHttpTransport transport,
            ObjectProvider<HmsAccessTokenProviderCustomizer> tokenProviderCustomizers) {
        HmsPushOptions options = options(properties, app);
        Clock clock = Clock.systemUTC();
        HmsAuthClient authClient = new DefaultHmsAuthClient(options, transport, jsonCodec, clock);
        HmsAccessTokenProvider tokenProvider = new CachingHmsAccessTokenProvider(
                authClient,
                clock,
                options.tokenRefreshBeforeExpiration());
        for (HmsAccessTokenProviderCustomizer customizer : tokenProviderCustomizers) {
            tokenProvider = customizer.customize(appName, tokenProvider);
        }
        return new DefaultHmsPushClient(
                options,
                tokenProvider,
                transport,
                jsonCodec,
                serializer(jsonCodec),
                parser(jsonCodec),
                new DefaultHmsMessageValidator(),
                retryPolicy(properties.getRetry()),
                new ThreadHmsSleeper());
    }

    private static HmsPushOptions options(HmsPushProperties properties, HmsPushAppProperties app) {
        Objects.requireNonNull(app, "app");
        HmsPushOptions.Builder builder = HmsPushOptions.builder()
                .clientId(app.getClientId())
                .clientSecret(app.getClientSecret())
                .appId(app.getAppId())
                .projectId(app.getProjectId())
                .apiVersion(app.getApiVersion())
                .connectTimeout(properties.getHttp().getConnectTimeout())
                .requestTimeout(properties.getHttp().getRequestTimeout());
        if (app.getTokenUrl() != null) {
            builder.tokenUrl(app.getTokenUrl());
        }
        if (app.getPushBaseUrl() != null) {
            builder.pushBaseUrl(app.getPushBaseUrl());
        }
        return builder.build();
    }

    private static HmsRetryPolicy retryPolicy(HmsPushRetryProperties retry) {
        int maxAttempts = retry.isEnabled() ? retry.getMaxAttempts() : 1;
        return ExponentialBackoffHmsRetryPolicy.builder()
                .maxAttempts(maxAttempts)
                .initialDelay(retry.getInitialDelay())
                .maxDelay(retry.getMaxDelay())
                .jitter(retry.isJitter())
                .build();
    }

    private static HmsSendRequestJsonSerializer serializer(HmsJsonCodec jsonCodec) {
        if (jsonCodec instanceof JacksonHmsJsonCodec jackson) {
            return new HmsSendRequestJsonSerializer(jackson.objectMapper());
        }
        return new HmsSendRequestJsonSerializer();
    }

    private static HmsSendResponseParser parser(HmsJsonCodec jsonCodec) {
        if (jsonCodec instanceof JacksonHmsJsonCodec jackson) {
            return new HmsSendResponseParser(jackson.objectMapper());
        }
        return new HmsSendResponseParser();
    }
}
