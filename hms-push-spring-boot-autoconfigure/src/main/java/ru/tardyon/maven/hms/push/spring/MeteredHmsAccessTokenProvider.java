package ru.tardyon.maven.hms.push.spring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import ru.tardyon.maven.hms.push.auth.HmsAccessToken;
import ru.tardyon.maven.hms.push.auth.HmsAccessTokenProvider;
import ru.tardyon.maven.hms.push.exception.HmsErrorType;
import ru.tardyon.maven.hms.push.exception.HmsPushException;

import java.util.List;
import java.util.Objects;

final class MeteredHmsAccessTokenProvider implements HmsAccessTokenProvider {
    private static final String TOKEN_REFRESH_METRIC = "hms.push.token.refresh";
    private static final String NONE = "none";

    private final String appName;
    private final HmsAccessTokenProvider delegate;
    private final MeterRegistry meterRegistry;

    MeteredHmsAccessTokenProvider(String appName, HmsAccessTokenProvider delegate, MeterRegistry meterRegistry) {
        this.appName = requireText(appName, "appName");
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        this.meterRegistry = Objects.requireNonNull(meterRegistry, "meterRegistry");
    }

    @Override
    public HmsAccessToken getToken() {
        return delegate.getToken();
    }

    @Override
    public HmsAccessToken refreshToken() {
        try {
            HmsAccessToken token = delegate.refreshToken();
            record("success", NONE, NONE);
            return token;
        } catch (RuntimeException e) {
            record("failure", errorType(e), huaweiCode(e));
            throw e;
        }
    }

    private void record(String result, String errorType, String huaweiCode) {
        List<Tag> tags = List.of(
                Tag.of("app", appName),
                Tag.of("operation", "refreshToken"),
                Tag.of("result", result),
                Tag.of("errorType", errorType),
                Tag.of("huaweiCode", normalize(huaweiCode)));
        Counter.builder(TOKEN_REFRESH_METRIC)
                .tags(tags)
                .register(meterRegistry)
                .increment();
    }

    private static String errorType(RuntimeException exception) {
        if (exception instanceof HmsPushException hmsPushException) {
            HmsErrorType type = hmsPushException.type();
            return type == null ? HmsErrorType.UNKNOWN.name() : type.name();
        }
        return HmsErrorType.UNKNOWN.name();
    }

    private static String huaweiCode(RuntimeException exception) {
        if (exception instanceof HmsPushException hmsPushException) {
            return hmsPushException.huaweiCode();
        }
        return null;
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? NONE : value;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
