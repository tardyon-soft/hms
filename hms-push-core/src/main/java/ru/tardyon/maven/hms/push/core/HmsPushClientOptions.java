package ru.tardyon.maven.hms.push.core;

import java.net.URI;
import java.time.Duration;

public final class HmsPushClientOptions {
    public static final URI DEFAULT_TOKEN_ENDPOINT = URI.create("https://oauth-login.cloud.huawei.com/oauth2/v3/token");
    public static final URI DEFAULT_PUSH_ENDPOINT_BASE = URI.create("https://push-api.cloud.huawei.com");
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    private final URI tokenEndpoint;
    private final URI pushEndpointBase;
    private final Duration requestTimeout;

    private HmsPushClientOptions(Builder builder) {
        this.tokenEndpoint = builder.tokenEndpoint == null ? DEFAULT_TOKEN_ENDPOINT : builder.tokenEndpoint;
        this.pushEndpointBase = builder.pushEndpointBase == null ? DEFAULT_PUSH_ENDPOINT_BASE : builder.pushEndpointBase;
        this.requestTimeout = builder.requestTimeout == null ? DEFAULT_TIMEOUT : builder.requestTimeout;
        if (requestTimeout.isZero() || requestTimeout.isNegative()) {
            throw new IllegalArgumentException("requestTimeout must be positive");
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public URI tokenEndpoint() {
        return tokenEndpoint;
    }

    public URI pushEndpointBase() {
        return pushEndpointBase;
    }

    public Duration requestTimeout() {
        return requestTimeout;
    }

    public static final class Builder {
        private URI tokenEndpoint;
        private URI pushEndpointBase;
        private Duration requestTimeout;

        private Builder() {
        }

        public Builder tokenEndpoint(URI tokenEndpoint) {
            this.tokenEndpoint = tokenEndpoint;
            return this;
        }

        public Builder pushEndpointBase(URI pushEndpointBase) {
            this.pushEndpointBase = pushEndpointBase;
            return this;
        }

        public Builder requestTimeout(Duration requestTimeout) {
            this.requestTimeout = requestTimeout;
            return this;
        }

        public HmsPushClientOptions build() {
            return new HmsPushClientOptions(this);
        }
    }
}
