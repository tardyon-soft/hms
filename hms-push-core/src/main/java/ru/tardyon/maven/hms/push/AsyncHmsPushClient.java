package ru.tardyon.maven.hms.push;

import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

import java.util.concurrent.CompletableFuture;

public interface AsyncHmsPushClient {
    CompletableFuture<HmsSendResponse> sendAsync(HmsSendRequest request);

    CompletableFuture<HmsSendResponse> sendAsync(HmsMessage message);

    CompletableFuture<HmsSendResponse> validateAsync(HmsMessage message);
}
