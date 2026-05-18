package ru.tardyon.maven.hms.push.spring;

import ru.tardyon.maven.hms.push.auth.HmsAccessTokenProvider;

@FunctionalInterface
interface HmsAccessTokenProviderCustomizer {
    HmsAccessTokenProvider customize(String appName, HmsAccessTokenProvider tokenProvider);
}
