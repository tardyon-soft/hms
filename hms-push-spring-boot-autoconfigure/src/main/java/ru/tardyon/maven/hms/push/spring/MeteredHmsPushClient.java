package ru.tardyon.maven.hms.push.spring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.Timer;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.exception.HmsErrorType;
import ru.tardyon.maven.hms.push.exception.HmsPushException;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionRequest;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionResponse;

import java.util.List;
import java.util.Objects;

public final class MeteredHmsPushClient implements HmsPushClient {
    private static final String REQUESTS_METRIC = "hms.push.requests";
    private static final String REQUESTS_DURATION_METRIC = "hms.push.requests.duration";
    private static final String NONE = "none";

    private final String appName;
    private final HmsPushClient delegate;
    private final MeterRegistry meterRegistry;

    public MeteredHmsPushClient(String appName, HmsPushClient delegate, MeterRegistry meterRegistry) {
        this.appName = requireText(appName, "appName");
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        this.meterRegistry = Objects.requireNonNull(meterRegistry, "meterRegistry");
    }

    @Override
    public HmsSendResponse send(HmsSendRequest request) {
        return recordSend("send", () -> delegate.send(request));
    }

    @Override
    public HmsSendResponse send(HmsMessage message) {
        return recordSend("send", () -> delegate.send(message));
    }

    @Override
    public HmsSendResponse validate(HmsMessage message) {
        return recordSend("validate", () -> delegate.validate(message));
    }

    @Override
    public HmsTopicSubscriptionResponse subscribe(HmsTopicSubscriptionRequest request) {
        return recordTopic("subscribe", () -> delegate.subscribe(request));
    }

    @Override
    public HmsTopicSubscriptionResponse unsubscribe(HmsTopicSubscriptionRequest request) {
        return recordTopic("unsubscribe", () -> delegate.unsubscribe(request));
    }

    private HmsSendResponse recordSend(String operation, SendOperation action) {
        long started = System.nanoTime();
        try {
            HmsSendResponse response = action.execute();
            record(operation, result(response.successful()), NONE, response.code(), started);
            return response;
        } catch (RuntimeException e) {
            record(operation, "failure", errorType(e), huaweiCode(e), started);
            throw e;
        }
    }

    private HmsTopicSubscriptionResponse recordTopic(String operation, TopicOperation action) {
        long started = System.nanoTime();
        try {
            HmsTopicSubscriptionResponse response = action.execute();
            record(operation, result(response.successful()), NONE, response.code(), started);
            return response;
        } catch (RuntimeException e) {
            record(operation, "failure", errorType(e), huaweiCode(e), started);
            throw e;
        }
    }

    private void record(String operation, String result, String errorType, String huaweiCode, long started) {
        List<Tag> tags = List.of(
                Tag.of("app", appName),
                Tag.of("operation", operation),
                Tag.of("result", result),
                Tag.of("errorType", errorType),
                Tag.of("huaweiCode", normalize(huaweiCode)));
        Counter.builder(REQUESTS_METRIC)
                .tags(tags)
                .register(meterRegistry)
                .increment();
        Timer.builder(REQUESTS_DURATION_METRIC)
                .tags(tags)
                .register(meterRegistry)
                .record(System.nanoTime() - started, java.util.concurrent.TimeUnit.NANOSECONDS);
    }

    private static String result(boolean successful) {
        return successful ? "success" : "failure";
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

    @FunctionalInterface
    private interface SendOperation {
        HmsSendResponse execute();
    }

    @FunctionalInterface
    private interface TopicOperation {
        HmsTopicSubscriptionResponse execute();
    }
}
