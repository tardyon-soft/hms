package ru.tardyon.maven.hms.push.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HmsPushExceptionTest {
    @Test
    void fieldsAreAvailable() {
        HmsPushException exception = new HmsValidationException(
                400,
                "80300007",
                "Invalid message",
                "request-id");

        assertThat(exception.type()).isEqualTo(HmsErrorType.VALIDATION);
        assertThat(exception.httpStatus()).isEqualTo(400);
        assertThat(exception.huaweiCode()).isEqualTo("80300007");
        assertThat(exception.huaweiMessage()).isEqualTo("Invalid message");
        assertThat(exception.requestId()).isEqualTo("request-id");
    }

    @Test
    void messageContainsUsefulDiagnosticInfo() {
        HmsPushException exception = new HmsRateLimitException(
                429,
                "80300010",
                "Too many requests",
                "request-id");

        assertThat(exception.getMessage())
                .contains("type=RATE_LIMIT")
                .contains("httpStatus=429")
                .contains("huaweiCode=80300010")
                .contains("requestId=request-id")
                .contains("huaweiMessage=Too many requests");
    }

    @Test
    void messageAndHuaweiMessageDoNotContainSecrets() {
        HmsPushException exception = new HmsAuthenticationException(
                401,
                "80200003",
                "client_secret=client-secret access_token=access-token Authorization: Bearer bearer-token deviceToken=full-device-token",
                "request-id");

        assertThat(exception.getMessage())
                .doesNotContain("client-secret")
                .doesNotContain("access-token")
                .doesNotContain("bearer-token")
                .doesNotContain("full-device-token")
                .contains("client_secret=[REDACTED]")
                .contains("access_token=[REDACTED]")
                .contains("Bearer [REDACTED]")
                .contains("deviceToken=[REDACTED]");
        assertThat(exception.huaweiMessage())
                .doesNotContain("client-secret")
                .doesNotContain("access-token")
                .doesNotContain("bearer-token")
                .doesNotContain("full-device-token");
    }

    @Test
    void subclassesMapToErrorTypes() {
        assertThat(new HmsAuthenticationException("auth").type()).isEqualTo(HmsErrorType.AUTHENTICATION);
        assertThat(new HmsAuthorizationException("authorization").type()).isEqualTo(HmsErrorType.AUTHORIZATION);
        assertThat(new HmsValidationException("validation").type()).isEqualTo(HmsErrorType.VALIDATION);
        assertThat(new HmsRateLimitException("rate").type()).isEqualTo(HmsErrorType.RATE_LIMIT);
        assertThat(new HmsTemporaryException("temporary").type()).isEqualTo(HmsErrorType.TEMPORARY);
        assertThat(new HmsTransportException("transport").type()).isEqualTo(HmsErrorType.TRANSPORT);
        assertThat(new HmsUnknownException("unknown").type()).isEqualTo(HmsErrorType.UNKNOWN);
    }
}
