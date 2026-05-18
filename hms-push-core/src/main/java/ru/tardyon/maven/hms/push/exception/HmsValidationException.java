package ru.tardyon.maven.hms.push.exception;

public final class HmsValidationException extends HmsPushException {
    public HmsValidationException(String message) {
        super(HmsErrorType.VALIDATION, message);
    }

    public HmsValidationException(String message, Throwable cause) {
        super(HmsErrorType.VALIDATION, message, cause);
    }

    public HmsValidationException(int httpStatus, String huaweiCode, String huaweiMessage, String requestId) {
        super(HmsErrorType.VALIDATION, httpStatus, huaweiCode, huaweiMessage, requestId);
    }
}
