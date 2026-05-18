package ru.tardyon.maven.hms.push.validation;

import ru.tardyon.maven.hms.push.exception.HmsValidationException;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidConfig;
import ru.tardyon.maven.hms.push.message.android.HmsAndroidNotification;

public final class DefaultHmsMessageValidator implements HmsMessageValidator {
    @Override
    public void validate(HmsSendRequest request) {
        if (request == null) {
            throw new HmsValidationException("HMS send request must not be null");
        }

        HmsMessage message = request.message();
        if (message == null) {
            throw new HmsValidationException("HMS message must not be null");
        }

        validateTarget(message);
        validatePayload(message);
        validateAndroid(message.android());
    }

    private static void validateTarget(HmsMessage message) {
        int targetCount = 0;
        if (message.tokens() != null && !message.tokens().isEmpty()) {
            targetCount++;
            for (String token : message.tokens()) {
                if (token == null || token.isBlank()) {
                    throw new HmsValidationException("HMS message token values must not be blank");
                }
            }
        }
        if (message.topic() != null) {
            if (message.topic().isBlank()) {
                throw new HmsValidationException("HMS message topic must not be blank");
            }
            targetCount++;
        }
        if (message.condition() != null) {
            if (message.condition().isBlank()) {
                throw new HmsValidationException("HMS message condition must not be blank");
            }
            targetCount++;
        }

        if (targetCount == 0) {
            throw new HmsValidationException("HMS message must have exactly one target");
        }
        if (targetCount > 1) {
            throw new HmsValidationException("HMS message must not have several targets");
        }
    }

    private static void validatePayload(HmsMessage message) {
        boolean hasData = message.data() != null && !message.data().isEmpty();
        boolean hasRawData = message.rawData() != null;
        boolean hasAndroid = message.android() != null;

        if (hasData && hasRawData) {
            throw new HmsValidationException("HMS message data and rawData cannot both be set");
        }
        if (message.notification() == null && !hasData && !hasRawData && !hasAndroid) {
            throw new HmsValidationException("HMS message must contain notification, data, rawData, or android");
        }
    }

    private static void validateAndroid(HmsAndroidConfig android) {
        if (android == null) {
            return;
        }
        if (android.ttl() != null && (android.ttl().isZero() || android.ttl().isNegative())) {
            throw new HmsValidationException("HMS Android ttl must be positive");
        }

        HmsAndroidNotification notification = android.notification();
        if (notification != null && notification.notifyId() != null && notification.notifyId() <= 0) {
            throw new HmsValidationException("HMS Android notification notifyId must be positive");
        }
    }
}
