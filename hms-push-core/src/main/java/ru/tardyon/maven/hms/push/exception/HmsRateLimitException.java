package ru.tardyon.maven.hms.push.exception;

public final class HmsRateLimitException extends HmsPushException {
    public HmsRateLimitException(String message) {
        super(HmsErrorType.RATE_LIMIT, message);
    }

    public HmsRateLimitException(String message, Throwable cause) {
        super(HmsErrorType.RATE_LIMIT, message, cause);
    }

    public HmsRateLimitException(int httpStatus, String huaweiCode, String huaweiMessage, String requestId) {
        super(HmsErrorType.RATE_LIMIT, httpStatus, huaweiCode, huaweiMessage, requestId);
    }
}
