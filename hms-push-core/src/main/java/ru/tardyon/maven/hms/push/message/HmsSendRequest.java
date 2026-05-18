package ru.tardyon.maven.hms.push.message;

import java.util.Objects;

public final class HmsSendRequest {
    private final boolean validateOnly;
    private final HmsMessage message;

    private HmsSendRequest(Builder builder) {
        this.validateOnly = builder.validateOnly;
        this.message = Objects.requireNonNull(builder.message, "message");
    }

    public static Builder builder() {
        return new Builder();
    }

    public static HmsSendRequest of(HmsMessage message) {
        return builder().message(message).build();
    }

    public static HmsSendRequest validateOnly(HmsMessage message) {
        return builder().message(message).validateOnly(true).build();
    }

    public boolean validateOnly() {
        return validateOnly;
    }

    public HmsMessage message() {
        return message;
    }

    public static final class Builder {
        private boolean validateOnly;
        private HmsMessage message;

        private Builder() {
        }

        public Builder validateOnly(boolean validateOnly) {
            this.validateOnly = validateOnly;
            return this;
        }

        public Builder message(HmsMessage message) {
            this.message = message;
            return this;
        }

        public HmsSendRequest build() {
            return new HmsSendRequest(this);
        }
    }
}
