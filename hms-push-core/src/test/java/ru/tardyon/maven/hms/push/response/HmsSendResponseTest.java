package ru.tardyon.maven.hms.push.response;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HmsSendResponseTest {
    @Test
    void exposesSuccessState() {
        assertThat(HmsSendResponse.success("request-id").successful()).isTrue();
        assertThat(HmsSendResponse.failed("80300001", "Failed", "request-id").successful()).isFalse();
    }
}
