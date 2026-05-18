package ru.tardyon.maven.hms.push.core;

public final class HmsPushApiException extends HmsPushException {
    private final int statusCode;
    private final String code;

    public HmsPushApiException(int statusCode, String code, String message) {
        super(message);
        this.statusCode = statusCode;
        this.code = code;
    }

    public int statusCode() {
        return statusCode;
    }

    public String code() {
        return code;
    }
}
