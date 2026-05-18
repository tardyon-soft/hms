package ru.tardyon.maven.hms.push.exception;

public final class HmsTemporaryException extends HmsPushException {
    public HmsTemporaryException(String message) {
        super(HmsErrorType.TEMPORARY, message);
    }

    public HmsTemporaryException(String message, Throwable cause) {
        super(HmsErrorType.TEMPORARY, message, cause);
    }

    public HmsTemporaryException(int httpStatus, String huaweiCode, String huaweiMessage, String requestId) {
        super(HmsErrorType.TEMPORARY, httpStatus, huaweiCode, huaweiMessage, requestId);
    }
}
