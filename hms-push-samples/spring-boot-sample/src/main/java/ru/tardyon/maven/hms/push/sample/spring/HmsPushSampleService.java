package ru.tardyon.maven.hms.push.sample.spring;

import org.springframework.stereotype.Service;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

import java.util.Map;

@Service
public class HmsPushSampleService {
    private final HmsPushClient hmsPushClient;

    public HmsPushSampleService(HmsPushClient hmsPushClient) {
        this.hmsPushClient = hmsPushClient;
    }

    public HmsPushSendResponse send(HmsPushSendRequest request) {
        validate(request);
        HmsMessage message = toMessage(request);
        HmsSendResponse response = request.validateOnly()
                ? hmsPushClient.validate(message)
                : hmsPushClient.send(message);
        return new HmsPushSendResponse(response.code(), response.message(), response.requestId());
    }

    private static HmsMessage toMessage(HmsPushSendRequest request) {
        HmsMessage.Builder builder = HmsMessage.builder()
                .token(request.token());

        if (hasText(request.title()) || hasText(request.body())) {
            builder.notification(HmsNotification.builder()
                    .title(normalize(request.title()))
                    .body(normalize(request.body()))
                    .build());
        }
        if (request.data() != null && !request.data().isEmpty()) {
            builder.data(Map.copyOf(request.data()));
        }
        return builder.build();
    }

    private static void validate(HmsPushSendRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("request body is required");
        }
        if (!hasText(request.token())) {
            throw new IllegalArgumentException("token is required");
        }
        if (!hasText(request.title()) && !hasText(request.body())
                && (request.data() == null || request.data().isEmpty())) {
            throw new IllegalArgumentException("title, body, or data is required");
        }
    }

    private static String normalize(String value) {
        return hasText(value) ? value : null;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
