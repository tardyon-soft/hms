package ru.tardyon.maven.hms.push.internal.response;

import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.exception.HmsAuthenticationException;
import ru.tardyon.maven.hms.push.exception.HmsAuthorizationException;
import ru.tardyon.maven.hms.push.exception.HmsPushException;
import ru.tardyon.maven.hms.push.exception.HmsRateLimitException;
import ru.tardyon.maven.hms.push.exception.HmsTemporaryException;
import ru.tardyon.maven.hms.push.exception.HmsUnknownException;
import ru.tardyon.maven.hms.push.exception.HmsValidationException;
import ru.tardyon.maven.hms.push.http.HmsHttpResponse;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsSendResponseParserTest {
    private final HmsSendResponseParser parser = new HmsSendResponseParser();

    @Test
    void parsesSuccessResponse() {
        HmsSendResponse response = parser.parse(response(200, "{\"code\":\"80000000\",\"msg\":\"Success\",\"requestId\":\"request-id\"}"));

        assertThat(response.successful()).isTrue();
        assertThat(response.code()).isEqualTo("80000000");
        assertThat(response.message()).isEqualTo("Success");
        assertThat(response.requestId()).isEqualTo("request-id");
    }

    @Test
    void maps401ToAuthenticationException() {
        assertMapped(
                response(401, "{\"code\":\"80200003\",\"msg\":\"Invalid token\",\"requestId\":\"request-id\"}"),
                HmsAuthenticationException.class,
                401);
    }

    @Test
    void maps403ToAuthorizationException() {
        assertMapped(
                response(403, "{\"code\":\"80300013\",\"msg\":\"Forbidden\",\"requestId\":\"request-id\"}"),
                HmsAuthorizationException.class,
                403);
    }

    @Test
    void maps429ToRateLimitException() {
        assertMapped(
                response(429, "{\"code\":\"80300010\",\"msg\":\"Too many requests\",\"requestId\":\"request-id\"}"),
                HmsRateLimitException.class,
                429);
    }

    @Test
    void maps500ToTemporaryException() {
        assertMapped(
                response(500, "{\"code\":\"80300099\",\"msg\":\"Temporary failure\",\"requestId\":\"request-id\"}"),
                HmsTemporaryException.class,
                500);
    }

    @Test
    void mapsHttp200WithNonSuccessHuaweiCodeToValidationException() {
        assertMapped(
                response(200, "{\"code\":\"80300007\",\"msg\":\"Invalid message\",\"requestId\":\"request-id\"}"),
                HmsValidationException.class,
                200);
    }

    @Test
    void malformedResponseThrowsUnknownException() {
        assertThatThrownBy(() -> parser.parse(response(200, "{not-json")))
                .isInstanceOf(HmsUnknownException.class)
                .satisfies(error -> {
                    HmsPushException exception = (HmsPushException) error;
                    assertThat(exception.httpStatus()).isEqualTo(200);
                    assertThat(exception.huaweiMessage()).isEqualTo("Malformed HMS send response");
                });
    }

    private static void assertMapped(
            HmsHttpResponse response,
            Class<? extends HmsPushException> expectedType,
            int expectedStatus) {
        assertThatThrownBy(() -> new HmsSendResponseParser().parse(response))
                .isInstanceOf(expectedType)
                .satisfies(error -> {
                    HmsPushException exception = (HmsPushException) error;
                    assertThat(exception.httpStatus()).isEqualTo(expectedStatus);
                    assertThat(exception.huaweiCode()).isNotBlank();
                    assertThat(exception.huaweiMessage()).isNotBlank();
                    assertThat(exception.requestId()).isEqualTo("request-id");
                    assertThat(exception.getMessage()).doesNotContain("body");
                });
    }

    private static HmsHttpResponse response(int statusCode, String body) {
        return HmsHttpResponse.builder()
                .statusCode(statusCode)
                .body(body)
                .build();
    }
}
