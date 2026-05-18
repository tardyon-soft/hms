package ru.tardyon.maven.hms.push.http.jdk;

import ru.tardyon.maven.hms.push.http.HmsHttpException;
import ru.tardyon.maven.hms.push.http.HmsHttpMethod;
import ru.tardyon.maven.hms.push.http.HmsHttpRequest;
import ru.tardyon.maven.hms.push.http.HmsHttpResponse;
import ru.tardyon.maven.hms.push.http.HmsHttpTransport;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class JdkHmsHttpTransport implements HmsHttpTransport {
    private final HttpClient httpClient;

    public JdkHmsHttpTransport() {
        this(HttpClient.newHttpClient());
    }

    public JdkHmsHttpTransport(HttpClient httpClient) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient");
    }

    @Override
    public HmsHttpResponse execute(HmsHttpRequest request) {
        Objects.requireNonNull(request, "request");
        HttpRequest httpRequest = toJdkRequest(request);
        try {
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return HmsHttpResponse.builder()
                    .statusCode(response.statusCode())
                    .headers(response.headers().map())
                    .body(response.body())
                    .build();
        } catch (IOException e) {
            throw new HmsHttpException("Failed to execute HMS HTTP request", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HmsHttpException("Interrupted while executing HMS HTTP request", e);
        }
    }

    private static HttpRequest toJdkRequest(HmsHttpRequest request) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(request.uri());
        if (request.timeout() != null) {
            builder.timeout(request.timeout());
        }
        request.headers().forEach(builder::header);
        if (request.method() == HmsHttpMethod.POST) {
            String body = request.body() == null ? "" : request.body();
            return builder.POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
        }
        throw new HmsHttpException("Unsupported HMS HTTP method: " + request.method());
    }
}
