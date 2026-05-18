package ru.tardyon.maven.hms.push.exception;

public class HmsPushException extends RuntimeException {
    public static final int HTTP_STATUS_UNAVAILABLE = -1;

    private final HmsErrorType type;
    private final int httpStatus;
    private final String huaweiCode;
    private final String huaweiMessage;
    private final String requestId;

    public HmsPushException(HmsErrorType type, String message) {
        this(type, HTTP_STATUS_UNAVAILABLE, null, message, null, null);
    }

    public HmsPushException(HmsErrorType type, String message, Throwable cause) {
        this(type, HTTP_STATUS_UNAVAILABLE, null, message, null, cause);
    }

    public HmsPushException(
            HmsErrorType type,
            int httpStatus,
            String huaweiCode,
            String huaweiMessage,
            String requestId) {
        this(type, httpStatus, huaweiCode, huaweiMessage, requestId, null);
    }

    public HmsPushException(
            HmsErrorType type,
            int httpStatus,
            String huaweiCode,
            String huaweiMessage,
            String requestId,
            Throwable cause) {
        super(formatMessage(type, httpStatus, huaweiCode, huaweiMessage, requestId), cause);
        this.type = type == null ? HmsErrorType.UNKNOWN : type;
        this.httpStatus = httpStatus;
        this.huaweiCode = huaweiCode;
        this.huaweiMessage = redact(huaweiMessage);
        this.requestId = requestId;
    }

    public HmsErrorType type() {
        return type;
    }

    public int httpStatus() {
        return httpStatus;
    }

    public String huaweiCode() {
        return huaweiCode;
    }

    public String huaweiMessage() {
        return huaweiMessage;
    }

    public String requestId() {
        return requestId;
    }

    private static String formatMessage(
            HmsErrorType type,
            int httpStatus,
            String huaweiCode,
            String huaweiMessage,
            String requestId) {
        StringBuilder builder = new StringBuilder("HMS Push error");
        builder.append(" type=").append(type == null ? HmsErrorType.UNKNOWN : type);
        if (httpStatus != HTTP_STATUS_UNAVAILABLE) {
            builder.append(" httpStatus=").append(httpStatus);
        }
        if (huaweiCode != null && !huaweiCode.isBlank()) {
            builder.append(" huaweiCode=").append(huaweiCode);
        }
        if (requestId != null && !requestId.isBlank()) {
            builder.append(" requestId=").append(requestId);
        }
        if (huaweiMessage != null && !huaweiMessage.isBlank()) {
            builder.append(" huaweiMessage=").append(redact(huaweiMessage));
        }
        return builder.toString();
    }

    private static String redact(String value) {
        if (value == null) {
            return null;
        }
        return value
                .replaceAll("(?i)(client[_-]?secret=)[^\\s&]+", "$1[REDACTED]")
                .replaceAll("(?i)(access[_-]?token=)[^\\s&]+", "$1[REDACTED]")
                .replaceAll("(?i)(bearer\\s+)[A-Za-z0-9._~+/=-]+", "$1[REDACTED]")
                .replaceAll("(?i)(device[_-]?token=)[^\\s&]+", "$1[REDACTED]");
    }
}
