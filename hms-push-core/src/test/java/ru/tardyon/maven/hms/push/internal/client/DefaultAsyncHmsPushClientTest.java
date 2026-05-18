package ru.tardyon.maven.hms.push.internal.client;

import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.exception.HmsValidationException;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DefaultAsyncHmsPushClientTest {
    private static final Executor DIRECT_EXECUTOR = Runnable::run;

    @Test
    void sendAsyncReturnsSuccessfulResponse() throws Exception {
        HmsSendRequest request = HmsSendRequest.of(message());
        HmsSendResponse response = HmsSendResponse.success("request-id");
        HmsPushClient delegate = mock(HmsPushClient.class);
        when(delegate.send(request)).thenReturn(response);
        DefaultAsyncHmsPushClient client = new DefaultAsyncHmsPushClient(delegate, DIRECT_EXECUTOR);

        CompletableFuture<HmsSendResponse> future = client.sendAsync(request);

        assertThat(future.get()).isSameAs(response);
        assertThat(future.get().successful()).isTrue();
    }

    @Test
    void exceptionsCompleteFutureExceptionallyWithOriginalHmsPushException() {
        HmsSendRequest request = HmsSendRequest.of(message());
        HmsValidationException exception = new HmsValidationException("invalid message");
        HmsPushClient delegate = mock(HmsPushClient.class);
        when(delegate.send(request)).thenThrow(exception);
        DefaultAsyncHmsPushClient client = new DefaultAsyncHmsPushClient(delegate, DIRECT_EXECUTOR);

        CompletableFuture<HmsSendResponse> future = client.sendAsync(request);

        assertThat(future).isCompletedExceptionally();
        assertThatThrownBy(future::get)
                .isInstanceOf(ExecutionException.class)
                .cause()
                .isSameAs(exception);
    }

    @Test
    void sendAsyncMessageDelegatesToSyncClient() throws Exception {
        HmsMessage message = message();
        HmsSendResponse response = HmsSendResponse.success("request-id");
        HmsPushClient delegate = mock(HmsPushClient.class);
        when(delegate.send(message)).thenReturn(response);
        DefaultAsyncHmsPushClient client = new DefaultAsyncHmsPushClient(delegate, DIRECT_EXECUTOR);

        assertThat(client.sendAsync(message).get()).isSameAs(response);
    }

    @Test
    void validateAsyncDelegatesToSyncClient() throws Exception {
        HmsMessage message = message();
        HmsSendResponse response = HmsSendResponse.success("request-id");
        HmsPushClient delegate = mock(HmsPushClient.class);
        when(delegate.validate(message)).thenReturn(response);
        DefaultAsyncHmsPushClient client = new DefaultAsyncHmsPushClient(delegate, DIRECT_EXECUTOR);

        assertThat(client.validateAsync(message).get()).isSameAs(response);
    }

    private static HmsMessage message() {
        return HmsMessage.builder()
                .token("device-token")
                .notification(HmsNotification.builder().title("title").body("body").build())
                .build();
    }
}
