package ru.tardyon.maven.hms.push.core;

public interface HmsPushTokenProvider {
    AccessToken getToken() throws HmsPushException;
}
