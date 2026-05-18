package ru.tardyon.maven.hms.push.test;

public final class HmsPushJsonFixtures {
    private static final String SUCCESS_CODE = "80000000";

    private HmsPushJsonFixtures() {
    }

    public static String tokenSuccessResponse(String token, long expiresIn) {
        return "{\"access_token\":\"" + escape(token) + "\",\"expires_in\":" + expiresIn
                + ",\"token_type\":\"Bearer\"}";
    }

    public static String sendSuccessResponse() {
        return "{\"code\":\"" + SUCCESS_CODE + "\",\"msg\":\"Success\",\"requestId\":\"request-id\"}";
    }

    public static String errorResponse(String code, String message) {
        return "{\"code\":\"" + escape(code) + "\",\"msg\":\"" + escape(message)
                + "\",\"requestId\":\"request-id\"}";
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}
