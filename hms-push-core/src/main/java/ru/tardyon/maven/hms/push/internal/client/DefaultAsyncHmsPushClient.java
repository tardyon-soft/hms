package ru.tardyon.maven.hms.push.internal.client;

import ru.tardyon.maven.hms.push.AsyncHmsPushClient;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.exception.HmsPushException;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public final class DefaultAsyncHmsPushClient implements AsyncHmsPushClient {
    private final HmsPushClient delegate;
    private final Executor executor;

    public DefaultAsyncHmsPushClient(HmsPushClient delegate, Executor executor) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        this.executor = Objects.requireNonNull(executor, "executor");
    }

    @Override
    public CompletableFuture<HmsSendResponse> sendAsync(HmsSendRequest request) {
        return submit(() -> delegate.send(request));
    }

    @Override
    public CompletableFuture<HmsSendResponse> sendAsync(HmsMessage message) {
        return submit(() -> delegate.send(message));
    }

    @Override
    public CompletableFuture<HmsSendResponse> validateAsync(HmsMessage message) {
        return submit(() -> delegate.validate(message));
    }

    private CompletableFuture<HmsSendResponse> submit(Operation operation) {
        CompletableFuture<HmsSendResponse> future = new CompletableFuture<>();
        executor.execute(() -> {
            try {
                future.complete(operation.execute());
            } catch (HmsPushException e) {
                future.completeExceptionally(e);
            } catch (RuntimeException e) {
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    @FunctionalInterface
    private interface Operation {
        HmsSendResponse execute();
    }
}
