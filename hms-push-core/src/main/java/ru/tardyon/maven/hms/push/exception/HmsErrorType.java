package ru.tardyon.maven.hms.push.exception;

public enum HmsErrorType {
    AUTHENTICATION,
    AUTHORIZATION,
    VALIDATION,
    RATE_LIMIT,
    TEMPORARY,
    TRANSPORT,
    UNKNOWN
}
