package ru.tardyon.maven.hms.push.exception;

public final class HmsUnknownException extends HmsPushException {
    public HmsUnknownException(String message) {
        super(HmsErrorType.UNKNOWN, message);
    }

    public HmsUnknownException(String message, Throwable cause) {
        super(HmsErrorType.UNKNOWN, message, cause);
    }

    public HmsUnknownException(int httpStatus, String huaweiCode, String huaweiMessage, String requestId) {
        super(HmsErrorType.UNKNOWN, httpStatus, huaweiCode, huaweiMessage, requestId);
    }
}
