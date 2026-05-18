package ru.tardyon.maven.hms.push.auth;

public class HmsAuthenticationException extends RuntimeException {
    private final int statusCode;

    public HmsAuthenticationException(String message) {
        this(-1, message, null);
    }

    public HmsAuthenticationException(String message, Throwable cause) {
        this(-1, message, cause);
    }

    public HmsAuthenticationException(int statusCode, String message) {
        this(statusCode, message, null);
    }

    public HmsAuthenticationException(int statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int statusCode() {
        return statusCode;
    }
}
