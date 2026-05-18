package ru.tardyon.maven.hms.push.response;

public final class HmsSendResponse {
    private static final String SUCCESS_CODE = "80000000";

    private final String code;
    private final String message;
    private final String requestId;

    private HmsSendResponse(Builder builder) {
        this.code = builder.code;
        this.message = builder.message;
        this.requestId = builder.requestId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static HmsSendResponse success(String requestId) {
        return builder().code(SUCCESS_CODE).message("Success").requestId(requestId).build();
    }

    public static HmsSendResponse success(String code, String message, String requestId) {
        return builder().code(code).message(message).requestId(requestId).build();
    }

    public static HmsSendResponse failed(String code, String message, String requestId) {
        return builder().code(code).message(message).requestId(requestId).build();
    }

    public String code() {
        return code;
    }

    public String message() {
        return message;
    }

    public String requestId() {
        return requestId;
    }

    public boolean successful() {
        return SUCCESS_CODE.equals(code);
    }

    public static final class Builder {
        private String code;
        private String message;
        private String requestId;

        private Builder() {
        }

        public Builder code(String code) {
            this.code = code;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public HmsSendResponse build() {
            return new HmsSendResponse(this);
        }
    }
}
