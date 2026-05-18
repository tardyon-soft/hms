package ru.tardyon.maven.hms.push.core;

import com.fasterxml.jackson.annotation.JsonProperty;

public final class HmsPushSendRequest {
    private final boolean validateOnly;
    private final HmsPushMessage message;

    private HmsPushSendRequest(Builder builder) {
        this.validateOnly = builder.validateOnly;
        if (builder.message == null) {
            throw new IllegalArgumentException("message must not be null");
        }
        this.message = builder.message;
    }

    public static Builder builder() {
        return new Builder();
    }

    @JsonProperty("validate_only")
    public boolean validateOnly() {
        return validateOnly;
    }

    @JsonProperty("message")
    public HmsPushMessage message() {
        return message;
    }

    public static final class Builder {
        private boolean validateOnly;
        private HmsPushMessage message;

        private Builder() {
        }

        public Builder validateOnly(boolean validateOnly) {
            this.validateOnly = validateOnly;
            return this;
        }

        public Builder message(HmsPushMessage message) {
            this.message = message;
            return this;
        }

        public HmsPushSendRequest build() {
            return new HmsPushSendRequest(this);
        }
    }
}
