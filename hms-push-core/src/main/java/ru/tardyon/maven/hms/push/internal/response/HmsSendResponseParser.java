package ru.tardyon.maven.hms.push.internal.response;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.tardyon.maven.hms.push.exception.HmsAuthenticationException;
import ru.tardyon.maven.hms.push.exception.HmsAuthorizationException;
import ru.tardyon.maven.hms.push.exception.HmsPushException;
import ru.tardyon.maven.hms.push.exception.HmsRateLimitException;
import ru.tardyon.maven.hms.push.exception.HmsTemporaryException;
import ru.tardyon.maven.hms.push.exception.HmsUnknownException;
import ru.tardyon.maven.hms.push.exception.HmsValidationException;
import ru.tardyon.maven.hms.push.http.HmsHttpResponse;
import ru.tardyon.maven.hms.push.jackson.JacksonHmsJsonCodec;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

import java.io.IOException;
import java.util.Objects;

public final class HmsSendResponseParser {
    private static final String SUCCESS_CODE = "80000000";

    private final ObjectMapper objectMapper;

    public HmsSendResponseParser() {
        this(new JacksonHmsJsonCodec().objectMapper());
    }

    public HmsSendResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    }

    public HmsSendResponse parse(HmsHttpResponse response) {
        Objects.requireNonNull(response, "response");
        ParsedResponse parsed = parseBody(response);
        if (response.statusCode() == 200 && SUCCESS_CODE.equals(parsed.code())) {
            return HmsSendResponse.builder()
                    .code(parsed.code())
                    .message(parsed.message())
                    .requestId(parsed.requestId())
                    .build();
        }
        throw mapException(response.statusCode(), parsed);
    }

    private ParsedResponse parseBody(HmsHttpResponse response) {
        try {
            JsonNode root = objectMapper.readTree(response.body() == null ? "" : response.body());
            return new ParsedResponse(text(root, "code"), message(root), text(root, "requestId"));
        } catch (IOException e) {
            throw new HmsUnknownException(response.statusCode(), null, "Malformed HMS send response", null);
        }
    }

    private static HmsPushException mapException(int httpStatus, ParsedResponse parsed) {
        return switch (httpStatus) {
            case 401 -> new HmsAuthenticationException(httpStatus, parsed.code(), parsed.message(), parsed.requestId());
            case 403 -> new HmsAuthorizationException(httpStatus, parsed.code(), parsed.message(), parsed.requestId());
            case 429 -> new HmsRateLimitException(httpStatus, parsed.code(), parsed.message(), parsed.requestId());
            default -> {
                if (httpStatus >= 500) {
                    yield new HmsTemporaryException(httpStatus, parsed.code(), parsed.message(), parsed.requestId());
                }
                // TODO: add Huawei-code-specific rate-limit/temporary mappings only when confirmed by documentation or samples.
                yield new HmsValidationException(httpStatus, parsed.code(), parsed.message(), parsed.requestId());
            }
        };
    }

    private static String message(JsonNode root) {
        String msg = text(root, "msg");
        return msg == null ? text(root, "message") : msg;
    }

    private static String text(JsonNode root, String fieldName) {
        JsonNode value = root.path(fieldName);
        return value.isTextual() ? value.asText() : null;
    }

    private record ParsedResponse(String code, String message, String requestId) {
    }
}
