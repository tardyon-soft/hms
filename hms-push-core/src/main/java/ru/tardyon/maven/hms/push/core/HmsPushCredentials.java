package ru.tardyon.maven.hms.push.core;

import java.util.Objects;

/**
 * Immutable Huawei OAuth client credentials.
 */
public final class HmsPushCredentials {
    private final String clientId;
    private final String clientSecret;

    private HmsPushCredentials(Builder builder) {
        this.clientId = requireText(builder.clientId, "clientId");
        this.clientSecret = requireText(builder.clientSecret, "clientSecret");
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

    @Override
    public String toString() {
        return "HmsPushCredentials{clientId='" + clientId + "', clientSecret='[REDACTED]'}";
    }

    static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    public static final class Builder {
        private String clientId;
        private String clientSecret;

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

        public HmsPushCredentials build() {
            return new HmsPushCredentials(this);
        }
    }
}
