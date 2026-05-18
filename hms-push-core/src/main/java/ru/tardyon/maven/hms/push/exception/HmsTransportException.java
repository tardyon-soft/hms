package ru.tardyon.maven.hms.push.exception;

public final class HmsTransportException extends HmsPushException {
    public HmsTransportException(String message) {
        super(HmsErrorType.TRANSPORT, message);
    }

    public HmsTransportException(String message, Throwable cause) {
        super(HmsErrorType.TRANSPORT, message, cause);
    }

    public HmsTransportException(int httpStatus, String huaweiCode, String huaweiMessage, String requestId) {
        super(HmsErrorType.TRANSPORT, httpStatus, huaweiCode, huaweiMessage, requestId);
    }
}
