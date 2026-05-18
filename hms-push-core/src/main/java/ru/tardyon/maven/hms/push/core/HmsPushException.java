package ru.tardyon.maven.hms.push.core;

public class HmsPushException extends Exception {
    public HmsPushException(String message) {
        super(message);
    }

    public HmsPushException(String message, Throwable cause) {
        super(message, cause);
    }
}
