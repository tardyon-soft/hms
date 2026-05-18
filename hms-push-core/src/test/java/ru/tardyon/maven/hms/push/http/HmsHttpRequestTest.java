package ru.tardyon.maven.hms.push.http;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsHttpRequestTest {
    @Test
    void buildsRequest() {
        HmsHttpRequest request = HmsHttpRequest.builder()
                .method(HmsHttpMethod.POST)
                .uri(URI.create("https://example.com"))
                .header("Content-Type", "application/json")
                .body("{}")
                .timeout(Duration.ofSeconds(10))
                .build();

        assertThat(request.method()).isEqualTo(HmsHttpMethod.POST);
        assertThat(request.uri()).isEqualTo(URI.create("https://example.com"));
        assertThat(request.headers()).containsEntry("Content-Type", "application/json");
        assertThat(request.body()).isEqualTo("{}");
        assertThat(request.timeout()).isEqualTo(Duration.ofSeconds(10));
    }

    @Test
    void defensivelyCopiesHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Authorization", "Bearer token");

        HmsHttpRequest request = HmsHttpRequest.builder()
                .method(HmsHttpMethod.POST)
                .uri(URI.create("https://example.com"))
                .headers(headers)
                .build();

        headers.put("Authorization", "changed");

        assertThat(request.headers()).containsEntry("Authorization", "Bearer token");
        assertThatThrownBy(() -> request.headers().put("Other", "value"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void requiresMethodAndUri() {
        assertThatThrownBy(() -> HmsHttpRequest.builder()
                .uri(URI.create("https://example.com"))
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("method");

        assertThatThrownBy(() -> HmsHttpRequest.builder()
                .method(HmsHttpMethod.POST)
                .build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("uri");
    }
}
