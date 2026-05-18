package ru.tardyon.maven.hms.push;

import java.net.URI;
import java.time.Duration;

public final class HmsPushOptions {
    public static final URI DEFAULT_TOKEN_URL = URI.create("https://oauth-login.cloud.huawei.com/oauth2/v3/token");
    public static final URI DEFAULT_PUSH_BASE_URL = URI.create("https://push-api.cloud.huawei.com");
    public static final HmsPushApiVersion DEFAULT_API_VERSION = HmsPushApiVersion.V2;
    public static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(3);
    public static final Duration DEFAULT_REQUEST_TIMEOUT = Duration.ofSeconds(10);
    public static final Duration DEFAULT_TOKEN_REFRESH_BEFORE_EXPIRATION = Duration.ofSeconds(60);

    private final String clientId;
    private final String clientSecret;
    private final String appId;
    private final String projectId;
    private final HmsPushApiVersion apiVersion;
    private final URI tokenUrl;
    private final URI pushBaseUrl;
    private final Duration connectTimeout;
    private final Duration requestTimeout;
    private final Duration tokenRefreshBeforeExpiration;

    private HmsPushOptions(Builder builder) {
        this.clientId = requireText(builder.clientId, "clientId");
        this.clientSecret = requireText(builder.clientSecret, "clientSecret");
        this.appId = normalize(builder.appId);
        this.projectId = normalize(builder.projectId);
        this.apiVersion = builder.apiVersion == null ? DEFAULT_API_VERSION : builder.apiVersion;
        this.tokenUrl = requireNonNull(builder.tokenUrl == null ? DEFAULT_TOKEN_URL : builder.tokenUrl, "tokenUrl");
        this.pushBaseUrl = requireNonNull(builder.pushBaseUrl == null ? DEFAULT_PUSH_BASE_URL : builder.pushBaseUrl, "pushBaseUrl");
        this.connectTimeout = requirePositive(builder.connectTimeout == null ? DEFAULT_CONNECT_TIMEOUT : builder.connectTimeout, "connectTimeout");
        this.requestTimeout = requirePositive(builder.requestTimeout == null ? DEFAULT_REQUEST_TIMEOUT : builder.requestTimeout, "requestTimeout");
        this.tokenRefreshBeforeExpiration = requirePositive(
                builder.tokenRefreshBeforeExpiration == null
                        ? DEFAULT_TOKEN_REFRESH_BEFORE_EXPIRATION
                        : builder.tokenRefreshBeforeExpiration,
                "tokenRefreshBeforeExpiration");
        if (apiVersion == HmsPushApiVersion.V1) {
            requireText(appId, "appId");
        }
        if (apiVersion == HmsPushApiVersion.V2) {
            requireText(projectId, "projectId");
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public String clientId() {
        return clientId;
    }

    public String clientSecret() {
        return clientSecret;
    }

    public String appId() {
        return appId;
    }

    public String projectId() {
        return projectId;
    }

    public HmsPushApiVersion apiVersion() {
        return apiVersion;
    }

    public URI tokenUrl() {
        return tokenUrl;
    }

    public URI pushBaseUrl() {
        return pushBaseUrl;
    }

    public Duration connectTimeout() {
        return connectTimeout;
    }

    public Duration requestTimeout() {
        return requestTimeout;
    }

    public Duration tokenRefreshBeforeExpiration() {
        return tokenRefreshBeforeExpiration;
    }

    @Override
    public String toString() {
        return "HmsPushOptions{"
                + "clientId='" + clientId + '\''
                + ", clientSecret='[REDACTED]'"
                + ", appId='" + appId + '\''
                + ", projectId='" + projectId + '\''
                + ", apiVersion=" + apiVersion
                + ", tokenUrl=" + tokenUrl
                + ", pushBaseUrl=" + pushBaseUrl
                + ", connectTimeout=" + connectTimeout
                + ", requestTimeout=" + requestTimeout
                + ", tokenRefreshBeforeExpiration=" + tokenRefreshBeforeExpiration
                + '}';
    }

    static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static <T> T requireNonNull(T value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
        return value;
    }

    private static Duration requirePositive(Duration value, String name) {
        requireNonNull(value, name);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return value;
    }

    public static final class Builder {
        private String clientId;
        private String clientSecret;
        private String appId;
        private String projectId;
        private HmsPushApiVersion apiVersion;
        private URI tokenUrl;
        private URI pushBaseUrl;
        private Duration connectTimeout;
        private Duration requestTimeout;
        private Duration tokenRefreshBeforeExpiration;

        private Builder() {
        }

        public Builder clientId(String clientId) {
            this.clientId = clientId;
            return this;
        }

        public Builder clientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
            return this;
        }

        public Builder appId(String appId) {
            this.appId = appId;
            return this;
        }

        public Builder projectId(String projectId) {
            this.projectId = projectId;
            return this;
        }

        public Builder apiVersion(HmsPushApiVersion apiVersion) {
            this.apiVersion = apiVersion;
            return this;
        }

        public Builder tokenUrl(URI tokenUrl) {
            requireNonNull(tokenUrl, "tokenUrl");
            this.tokenUrl = tokenUrl;
            return this;
        }

        public Builder pushBaseUrl(URI pushBaseUrl) {
            requireNonNull(pushBaseUrl, "pushBaseUrl");
            this.pushBaseUrl = pushBaseUrl;
            return this;
        }

        public Builder connectTimeout(Duration connectTimeout) {
            requireNonNull(connectTimeout, "connectTimeout");
            this.connectTimeout = connectTimeout;
            return this;
        }

        public Builder requestTimeout(Duration requestTimeout) {
            requireNonNull(requestTimeout, "requestTimeout");
            this.requestTimeout = requestTimeout;
            return this;
        }

        public Builder tokenRefreshBeforeExpiration(Duration tokenRefreshBeforeExpiration) {
            requireNonNull(tokenRefreshBeforeExpiration, "tokenRefreshBeforeExpiration");
            this.tokenRefreshBeforeExpiration = tokenRefreshBeforeExpiration;
            return this;
        }

        public HmsPushOptions build() {
            return new HmsPushOptions(this);
        }
    }
}
