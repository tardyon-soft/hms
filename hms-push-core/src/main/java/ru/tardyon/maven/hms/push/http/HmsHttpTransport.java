package ru.tardyon.maven.hms.push.http;

public interface HmsHttpTransport {
    HmsHttpResponse execute(HmsHttpRequest request);
}
