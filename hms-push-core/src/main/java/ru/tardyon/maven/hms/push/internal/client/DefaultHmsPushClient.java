package ru.tardyon.maven.hms.push.internal.client;

import ru.tardyon.maven.hms.push.HmsPushApiVersion;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.HmsPushOptions;
import ru.tardyon.maven.hms.push.auth.HmsAccessToken;
import ru.tardyon.maven.hms.push.auth.HmsAccessTokenProvider;
import ru.tardyon.maven.hms.push.exception.HmsAuthenticationException;
import ru.tardyon.maven.hms.push.exception.HmsPushException;
import ru.tardyon.maven.hms.push.exception.HmsTransportException;
import ru.tardyon.maven.hms.push.http.HmsHttpException;
import ru.tardyon.maven.hms.push.http.HmsHttpMethod;
import ru.tardyon.maven.hms.push.http.HmsHttpRequest;
import ru.tardyon.maven.hms.push.http.HmsHttpResponse;
import ru.tardyon.maven.hms.push.http.HmsHttpTransport;
import ru.tardyon.maven.hms.push.internal.response.HmsSendResponseParser;
import ru.tardyon.maven.hms.push.internal.serialization.HmsSendRequestJsonSerializer;
import ru.tardyon.maven.hms.push.json.HmsJsonCodec;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;
import ru.tardyon.maven.hms.push.retry.HmsRetryContext;
import ru.tardyon.maven.hms.push.retry.HmsRetryPolicy;
import ru.tardyon.maven.hms.push.retry.HmsSleeper;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionRequest;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionResponse;
import ru.tardyon.maven.hms.push.validation.HmsMessageValidator;

import java.net.URI;
import java.time.Instant;
import java.util.Objects;

public final class DefaultHmsPushClient implements HmsPushClient {
    private static final String JSON_CONTENT_TYPE = "application/json;charset=utf-8";

    private final HmsPushOptions options;
    private final HmsAccessTokenProvider tokenProvider;
    private final HmsHttpTransport transport;
    @SuppressWarnings("unused")
    private final HmsJsonCodec jsonCodec;
    private final HmsSendRequestJsonSerializer serializer;
    private final HmsSendResponseParser parser;
    private final HmsMessageValidator validator;
    private final HmsRetryPolicy retryPolicy;
    private final HmsSleeper sleeper;

    public DefaultHmsPushClient(
            HmsPushOptions options,
            HmsAccessTokenProvider tokenProvider,
            HmsHttpTransport transport,
            HmsJsonCodec jsonCodec,
            HmsSendRequestJsonSerializer serializer,
            HmsSendResponseParser parser,
            HmsMessageValidator validator,
            HmsRetryPolicy retryPolicy,
            HmsSleeper sleeper) {
        this.options = Objects.requireNonNull(options, "options");
        this.tokenProvider = Objects.requireNonNull(tokenProvider, "tokenProvider");
        this.transport = Objects.requireNonNull(transport, "transport");
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
        this.serializer = Objects.requireNonNull(serializer, "serializer");
        this.parser = Objects.requireNonNull(parser, "parser");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.retryPolicy = Objects.requireNonNull(retryPolicy, "retryPolicy");
        this.sleeper = Objects.requireNonNull(sleeper, "sleeper");
    }

    @Override
    public HmsSendResponse send(HmsSendRequest request) {
        validator.validate(request);
        String body = serializer.serialize(request);
        Instant startedAt = Instant.now();
        int attempt = 1;
        boolean tokenRefreshed = false;
        HmsAccessToken token = tokenProvider.getToken();
        while (true) {
            try {
                return executeOnce(body, token);
            } catch (HmsAuthenticationException e) {
                if (tokenRefreshed) {
                    throw e;
                }
                tokenRefreshed = true;
                token = tokenProvider.refreshToken();
                attempt++;
            } catch (HmsPushException e) {
                HmsRetryContext context = HmsRetryContext.builder()
                        .attempt(attempt)
                        .lastError(e)
                        .startedAt(startedAt)
                        .build();
                if (!retryPolicy.shouldRetry(context)) {
                    throw e;
                }
                sleeper.sleep(retryPolicy.nextDelay(context));
                token = tokenProvider.getToken();
                attempt++;
            }
        }
    }

    private HmsSendResponse executeOnce(String body, HmsAccessToken token) {
        try {
            HmsHttpResponse response = transport.execute(HmsHttpRequest.builder()
                    .method(HmsHttpMethod.POST)
                    .uri(sendEndpoint())
                    .header("Authorization", "Bearer " + token.value())
                    .header("Content-Type", JSON_CONTENT_TYPE)
                    .body(body)
                    .timeout(options.requestTimeout())
                    .build());
            return parser.parse(response);
        } catch (HmsHttpException e) {
            throw new HmsTransportException("HMS Push transport failed", e);
        }
    }

    @Override
    public HmsSendResponse send(HmsMessage message) {
        return send(HmsSendRequest.of(message));
    }

    @Override
    public HmsSendResponse validate(HmsMessage message) {
        return send(HmsSendRequest.validateOnly(message));
    }

    @Override
    public HmsTopicSubscriptionResponse subscribe(HmsTopicSubscriptionRequest request) {
        Objects.requireNonNull(request, "request");
        throw new UnsupportedOperationException(
                "HMS Push topic subscription server endpoint is not enabled yet. "
                        + "TODO: implement after confirming exact URL and wire-format from official Huawei Push Kit server docs or hms-push-serverdemo-java.");
    }

    @Override
    public HmsTopicSubscriptionResponse unsubscribe(HmsTopicSubscriptionRequest request) {
        Objects.requireNonNull(request, "request");
        throw new UnsupportedOperationException(
                "HMS Push topic unsubscription server endpoint is not enabled yet. "
                        + "TODO: implement after confirming exact URL and wire-format from official Huawei Push Kit server docs or hms-push-serverdemo-java.");
    }

    private URI sendEndpoint() {
        String base = options.pushBaseUrl().toString();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (options.apiVersion() == HmsPushApiVersion.V1) {
            return URI.create(base + "/v1/" + options.appId() + "/messages:send");
        }
        return URI.create(base + "/v2/" + options.projectId() + "/messages:send");
    }
}
