package ru.tardyon.maven.hms.push.exception;

public final class HmsAuthorizationException extends HmsPushException {
    public HmsAuthorizationException(String message) {
        super(HmsErrorType.AUTHORIZATION, message);
    }

    public HmsAuthorizationException(String message, Throwable cause) {
        super(HmsErrorType.AUTHORIZATION, message, cause);
    }

    public HmsAuthorizationException(int httpStatus, String huaweiCode, String huaweiMessage, String requestId) {
        super(HmsErrorType.AUTHORIZATION, httpStatus, huaweiCode, huaweiMessage, requestId);
    }
}
