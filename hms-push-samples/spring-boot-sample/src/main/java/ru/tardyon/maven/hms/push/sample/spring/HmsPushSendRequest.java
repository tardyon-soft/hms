package ru.tardyon.maven.hms.push.sample.spring;

import java.util.Map;

public record HmsPushSendRequest(
        String token,
        String title,
        String body,
        Map<String, Object> data,
        boolean validateOnly) {
}
