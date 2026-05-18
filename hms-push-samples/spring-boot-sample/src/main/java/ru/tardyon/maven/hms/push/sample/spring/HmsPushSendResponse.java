package ru.tardyon.maven.hms.push.sample.spring;

public record HmsPushSendResponse(
        String code,
        String message,
        String requestId) {
}
