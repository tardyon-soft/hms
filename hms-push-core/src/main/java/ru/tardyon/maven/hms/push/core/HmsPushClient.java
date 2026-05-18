package ru.tardyon.maven.hms.push.core;

public interface HmsPushClient {
    HmsPushSendResponse send(HmsPushSendRequest request) throws HmsPushException;
}
