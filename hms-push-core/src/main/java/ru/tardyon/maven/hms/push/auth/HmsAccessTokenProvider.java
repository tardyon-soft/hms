package ru.tardyon.maven.hms.push.auth;

public interface HmsAccessTokenProvider {
    HmsAccessToken getToken();

    HmsAccessToken refreshToken();
}
