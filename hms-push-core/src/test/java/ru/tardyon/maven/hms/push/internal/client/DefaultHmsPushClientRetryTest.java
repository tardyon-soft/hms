package ru.tardyon.maven.hms.push.internal.client;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ru.tardyon.maven.hms.push.HmsPushOptions;
import ru.tardyon.maven.hms.push.auth.HmsAccessToken;
import ru.tardyon.maven.hms.push.auth.HmsAccessTokenProvider;
import ru.tardyon.maven.hms.push.exception.HmsAuthenticationException;
import ru.tardyon.maven.hms.push.exception.HmsRateLimitException;
import ru.tardyon.maven.hms.push.exception.HmsTemporaryException;
import ru.tardyon.maven.hms.push.exception.HmsValidationException;
import ru.tardyon.maven.hms.push.http.HmsHttpRequest;
import ru.tardyon.maven.hms.push.http.HmsHttpResponse;
import ru.tardyon.maven.hms.push.http.HmsHttpTransport;
import ru.tardyon.maven.hms.push.internal.response.HmsSendResponseParser;
import ru.tardyon.maven.hms.push.internal.serialization.HmsSendRequestJsonSerializer;
import ru.tardyon.maven.hms.push.json.HmsJsonCodec;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;
import ru.tardyon.maven.hms.push.retry.ExponentialBackoffHmsRetryPolicy;
import ru.tardyon.maven.hms.push.retry.NoopHmsSleeper;
import ru.tardyon.maven.hms.push.validation.HmsMessageValidator;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DefaultHmsPushClientRetryTest {
    private final HmsAccessTokenProvider tokenProvider = mock(HmsAccessTokenProvider.class);
    private final HmsHttpTransport transport = mock(HmsHttpTransport.class);
    private final HmsJsonCodec jsonCodec = mock(HmsJsonCodec.class);
    private final HmsSendRequestJsonSerializer serializer = mock(HmsSendRequestJsonSerializer.class);
    private final HmsSendResponseParser parser = mock(HmsSendResponseParser.class);
    private final HmsMessageValidator validator = mock(HmsMessageValidator.class);

    @Test
    void temporaryThenSuccessRetries() {
        HmsHttpResponse first = response(500);
        HmsHttpResponse second = response(200);
        HmsSendResponse success = HmsSendResponse.success("request-id");
        stubRequest(first, second);
        when(parser.parse(first)).thenThrow(new HmsTemporaryException(500, "500", "temporary", "request-1"));
        when(parser.parse(second)).thenReturn(success);

        HmsSendResponse response = client().send(request());

        assertThat(response).isSameAs(success);
        verify(transport, times(2)).execute(any());
        verify(tokenProvider, times(2)).getToken();
        verify(tokenProvider, never()).refreshToken();
    }

    @Test
    void rateLimitThenSuccessRetries() {
        HmsHttpResponse first = response(429);
        HmsHttpResponse second = response(200);
        HmsSendResponse success = HmsSendResponse.success("request-id");
        stubRequest(first, second);
        when(parser.parse(first)).thenThrow(new HmsRateLimitException(429, "429", "rate limited", "request-1"));
        when(parser.parse(second)).thenReturn(success);

        HmsSendResponse response = client().send(request());

        assertThat(response).isSameAs(success);
        verify(transport, times(2)).execute(any());
    }

    @Test
    void validationExceptionDoesNotRetry() {
        HmsHttpResponse response = response(200);
        HmsValidationException exception = new HmsValidationException(200, "80300007", "invalid", "request-1");
        stubRequest(response);
        when(parser.parse(response)).thenThrow(exception);

        assertThatThrownBy(() -> client().send(request()))
                .isSameAs(exception);

        verify(transport, times(1)).execute(any());
        verify(tokenProvider, times(1)).getToken();
        verify(tokenProvider, never()).refreshToken();
    }

    @Test
    void validatorExceptionDoesNotStartAttempt() {
        HmsValidationException exception = new HmsValidationException("invalid request");
        HmsSendRequest request = request();
        org.mockito.Mockito.doThrow(exception).when(validator).validate(request);

        assertThatThrownBy(() -> client().send(request))
                .isSameAs(exception);

        verifyNoInteractions(tokenProvider, transport, serializer, parser);
    }

    @Test
    void unauthorizedRefreshesTokenAndRetriesOnce() {
        HmsHttpResponse first = response(401);
        HmsHttpResponse second = response(200);
        HmsSendResponse success = HmsSendResponse.success("request-id");
        stubRequest(first, second);
        when(tokenProvider.getToken()).thenReturn(token("old-token"));
        when(tokenProvider.refreshToken()).thenReturn(token("new-token"));
        when(parser.parse(first)).thenThrow(new HmsAuthenticationException(401, "401", "unauthorized", "request-1"));
        when(parser.parse(second)).thenReturn(success);

        HmsSendResponse response = client().send(request());

        assertThat(response).isSameAs(success);
        ArgumentCaptor<HmsHttpRequest> requests = ArgumentCaptor.forClass(HmsHttpRequest.class);
        verify(transport, times(2)).execute(requests.capture());
        assertThat(requests.getAllValues())
                .extracting(request -> request.headers().get("Authorization"))
                .containsExactly("Bearer old-token", "Bearer new-token");
        verify(tokenProvider, times(1)).refreshToken();
    }

    @Test
    void unauthorizedTwiceFails() {
        HmsHttpResponse first = response(401);
        HmsHttpResponse second = response(401);
        HmsAuthenticationException secondException =
                new HmsAuthenticationException(401, "401", "unauthorized again", "request-2");
        stubRequest(first, second);
        when(tokenProvider.getToken()).thenReturn(token("old-token"));
        when(tokenProvider.refreshToken()).thenReturn(token("new-token"));
        when(parser.parse(first)).thenThrow(new HmsAuthenticationException(401, "401", "unauthorized", "request-1"));
        when(parser.parse(second)).thenThrow(secondException);

        assertThatThrownBy(() -> client().send(request()))
                .isSameAs(secondException);

        verify(transport, times(2)).execute(any());
        verify(tokenProvider, times(1)).refreshToken();
    }

    private void stubRequest(HmsHttpResponse first, HmsHttpResponse... rest) {
        when(tokenProvider.getToken()).thenReturn(token("access-token"));
        when(serializer.serialize(any())).thenReturn("{}");
        HmsHttpResponse[] responses = new HmsHttpResponse[rest.length + 1];
        responses[0] = first;
        System.arraycopy(rest, 0, responses, 1, rest.length);
        when(transport.execute(any())).thenReturn(first, rest);
    }

    private DefaultHmsPushClient client() {
        return new DefaultHmsPushClient(
                HmsPushOptions.builder()
                        .clientId("client-id")
                        .clientSecret("client-secret")
                        .projectId("project-id")
                        .pushBaseUrl(URI.create("https://push.example.test"))
                        .build(),
                tokenProvider,
                transport,
                jsonCodec,
                serializer,
                parser,
                validator,
                ExponentialBackoffHmsRetryPolicy.builder()
                        .maxAttempts(3)
                        .initialDelay(Duration.ofMillis(1))
                        .maxDelay(Duration.ofMillis(10))
                        .jitter(false)
                        .build(),
                new NoopHmsSleeper());
    }

    private static HmsSendRequest request() {
        return HmsSendRequest.of(HmsMessage.builder()
                .token("device-token")
                .notification(HmsNotification.builder().title("title").body("body").build())
                .build());
    }

    private static HmsAccessToken token(String value) {
        return HmsAccessToken.builder()
                .value(value)
                .expiresAt(Instant.parse("2026-05-15T11:00:00Z"))
                .build();
    }

    private static HmsHttpResponse response(int statusCode) {
        return HmsHttpResponse.builder()
                .statusCode(statusCode)
                .headers(java.util.Map.of("x-request-id", List.of("request-id")))
                .body("{}")
                .build();
    }
}
