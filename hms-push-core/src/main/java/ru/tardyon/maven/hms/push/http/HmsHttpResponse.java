package ru.tardyon.maven.hms.push.http;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HmsHttpResponse {
    private final int statusCode;
    private final Map<String, List<String>> headers;
    private final String body;

    private HmsHttpResponse(Builder builder) {
        this.statusCode = builder.statusCode;
        this.headers = immutableHeaders(builder.headers);
        this.body = builder.body;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int statusCode() {
        return statusCode;
    }

    public Map<String, List<String>> headers() {
        return headers;
    }

    public String body() {
        return body;
    }

    private static Map<String, List<String>> immutableHeaders(Map<String, List<String>> value) {
        if (value == null || value.isEmpty()) {
            return Map.of();
        }
        Map<String, List<String>> copy = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : value.entrySet()) {
            List<String> values = entry.getValue() == null
                    ? List.of()
                    : Collections.unmodifiableList(new ArrayList<>(entry.getValue()));
            copy.put(entry.getKey(), values);
        }
        return Collections.unmodifiableMap(copy);
    }

    public static final class Builder {
        private int statusCode;
        private Map<String, List<String>> headers;
        private String body;

        private Builder() {
        }

        public Builder statusCode(int statusCode) {
            this.statusCode = statusCode;
            return this;
        }

        public Builder headers(Map<String, List<String>> headers) {
            this.headers = headers;
            return this;
        }

        public Builder header(String name, List<String> values) {
            if (this.headers == null) {
                this.headers = new LinkedHashMap<>();
            }
            this.headers.put(name, values);
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public HmsHttpResponse build() {
            return new HmsHttpResponse(this);
        }
    }
}
