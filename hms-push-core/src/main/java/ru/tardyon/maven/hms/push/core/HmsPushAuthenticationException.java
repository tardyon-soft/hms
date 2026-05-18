package ru.tardyon.maven.hms.push.core;

public final class HmsPushAuthenticationException extends HmsPushException {
    private final int statusCode;
    private final String errorCode;

    public HmsPushAuthenticationException(int statusCode, String errorCode, String message) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public int statusCode() {
        return statusCode;
    }

    public String errorCode() {
        return errorCode;
    }
}
