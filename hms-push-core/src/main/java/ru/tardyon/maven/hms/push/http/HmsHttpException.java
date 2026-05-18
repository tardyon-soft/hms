package ru.tardyon.maven.hms.push.http;

public class HmsHttpException extends RuntimeException {
    public HmsHttpException(String message) {
        super(message);
    }

    public HmsHttpException(String message, Throwable cause) {
        super(message, cause);
    }
}
