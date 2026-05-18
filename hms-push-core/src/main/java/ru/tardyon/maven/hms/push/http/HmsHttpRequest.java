package ru.tardyon.maven.hms.push.http;

import java.net.URI;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class HmsHttpRequest {
    private final HmsHttpMethod method;
    private final URI uri;
    private final Map<String, String> headers;
    private final String body;
    private final Duration timeout;

    private HmsHttpRequest(Builder builder) {
        this.method = Objects.requireNonNull(builder.method, "method");
        this.uri = Objects.requireNonNull(builder.uri, "uri");
        this.headers = immutableMap(builder.headers);
        this.body = builder.body;
        this.timeout = builder.timeout;
    }

    public static Builder builder() {
        return new Builder();
    }

    public HmsHttpMethod method() {
        return method;
    }

    public URI uri() {
        return uri;
    }

    public Map<String, String> headers() {
        return headers;
    }

    public String body() {
        return body;
    }

    public Duration timeout() {
        return timeout;
    }

    private static Map<String, String> immutableMap(Map<String, String> value) {
        if (value == null || value.isEmpty()) {
            return Map.of();
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(value));
    }

    public static final class Builder {
        private HmsHttpMethod method;
        private URI uri;
        private Map<String, String> headers;
        private String body;
        private Duration timeout;

        private Builder() {
        }

        public Builder method(HmsHttpMethod method) {
            this.method = method;
            return this;
        }

        public Builder uri(URI uri) {
            this.uri = uri;
            return this;
        }

        public Builder headers(Map<String, String> headers) {
            this.headers = headers;
            return this;
        }

        public Builder header(String name, String value) {
            if (this.headers == null) {
                this.headers = new LinkedHashMap<>();
            }
            this.headers.put(name, value);
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public HmsHttpRequest build() {
            return new HmsHttpRequest(this);
        }
    }
}
