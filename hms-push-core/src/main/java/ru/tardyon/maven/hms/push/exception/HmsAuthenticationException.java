package ru.tardyon.maven.hms.push.exception;

public final class HmsAuthenticationException extends HmsPushException {
    public HmsAuthenticationException(String message) {
        super(HmsErrorType.AUTHENTICATION, message);
    }

    public HmsAuthenticationException(String message, Throwable cause) {
        super(HmsErrorType.AUTHENTICATION, message, cause);
    }

    public HmsAuthenticationException(int httpStatus, String huaweiCode, String huaweiMessage, String requestId) {
        super(HmsErrorType.AUTHENTICATION, httpStatus, huaweiCode, huaweiMessage, requestId);
    }
}
