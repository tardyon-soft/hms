package ru.tardyon.maven.hms.push.core;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public final class HmsPushSendResponse {
    private final String code;
    private final String msg;
    private final String requestId;

    @JsonCreator
    public HmsPushSendResponse(
            @JsonProperty("code") String code,
            @JsonProperty("msg") String msg,
            @JsonProperty("requestId") String requestId) {
        this.code = code;
        this.msg = msg;
        this.requestId = requestId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String code() {
        return code;
    }

    public String msg() {
        return msg;
    }

    public String requestId() {
        return requestId;
    }

    public static final class Builder {
        private String code;
        private String msg;
        private String requestId;

        private Builder() {
        }

        public Builder code(String code) {
            this.code = code;
            return this;
        }

        public Builder msg(String msg) {
            this.msg = msg;
            return this;
        }

        public Builder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public HmsPushSendResponse build() {
            return new HmsPushSendResponse(code, msg, requestId);
        }
    }
}
