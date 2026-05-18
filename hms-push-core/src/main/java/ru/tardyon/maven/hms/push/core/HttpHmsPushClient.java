package ru.tardyon.maven.hms.push.core;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class HttpHmsPushClient implements HmsPushClient {
    private final String appId;
    private final HmsPushTokenProvider tokenProvider;
    private final HmsPushClientOptions options;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private HttpHmsPushClient(Builder builder) {
        this.appId = HmsPushCredentials.requireText(builder.appId, "appId");
        this.tokenProvider = Objects.requireNonNull(builder.tokenProvider, "tokenProvider");
        this.options = builder.options == null ? HmsPushClientOptions.builder().build() : builder.options;
        this.httpClient = builder.httpClient == null ? HttpClient.newHttpClient() : builder.httpClient;
        this.objectMapper = builder.objectMapper == null ? HmsPushJson.defaultObjectMapper() : builder.objectMapper;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public HmsPushSendResponse send(HmsPushSendRequest request) throws HmsPushException {
        Objects.requireNonNull(request, "request");
        AccessToken token = tokenProvider.getToken();
        String json;
        try {
            json = objectMapper.writeValueAsString(request);
        } catch (IOException e) {
            throw new HmsPushTransportException("Unable to serialize HMS push request", e);
        }

        HttpRequest httpRequest = HttpRequest.newBuilder(sendEndpoint())
                .timeout(options.requestTimeout())
                .header("Authorization", "Bearer " + token.value())
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new HmsPushTransportException("Failed to send HMS push message", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HmsPushTransportException("Interrupted while sending HMS push message", e);
        }

        HmsPushSendResponse body;
        try {
            body = objectMapper.readValue(response.body(), HmsPushSendResponse.class);
        } catch (IOException e) {
            throw new HmsPushApiException(response.statusCode(), null, "Unable to parse HMS push response");
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new HmsPushApiException(response.statusCode(), body.code(), body.msg());
        }
        return body;
    }

    private URI sendEndpoint() {
        return options.pushEndpointBase().resolve("/v1/" + appId + "/messages:send");
    }

    public static final class Builder {
        private String appId;
        private HmsPushTokenProvider tokenProvider;
        private HmsPushClientOptions options;
        private HttpClient httpClient;
        private ObjectMapper objectMapper;

        private Builder() {
        }

        public Builder appId(String appId) {
            this.appId = appId;
            return this;
        }

        public Builder tokenProvider(HmsPushTokenProvider tokenProvider) {
            this.tokenProvider = tokenProvider;
            return this;
        }

        public Builder options(HmsPushClientOptions options) {
            this.options = options;
            return this;
        }

        public Builder httpClient(HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        public Builder objectMapper(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
            return this;
        }

        public HttpHmsPushClient build() {
            return new HttpHmsPushClient(this);
        }
    }
}
