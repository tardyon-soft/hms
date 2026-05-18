package ru.tardyon.maven.hms.push.http;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsHttpResponseTest {
    @Test
    void buildsResponse() {
        HmsHttpResponse response = HmsHttpResponse.builder()
                .statusCode(200)
                .header("Content-Type", List.of("application/json"))
                .body("{}")
                .build();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers()).containsKey("Content-Type");
        assertThat(response.headers().get("Content-Type")).containsExactly("application/json");
        assertThat(response.body()).isEqualTo("{}");
    }

    @Test
    void defensivelyCopiesHeadersAndValues() {
        List<String> values = new ArrayList<>();
        values.add("application/json");
        Map<String, List<String>> headers = new LinkedHashMap<>();
        headers.put("Content-Type", values);

        HmsHttpResponse response = HmsHttpResponse.builder()
                .statusCode(200)
                .headers(headers)
                .build();

        values.add("text/plain");
        headers.put("Other", List.of("value"));

        assertThat(response.headers()).containsOnlyKeys("Content-Type");
        assertThat(response.headers().get("Content-Type")).containsExactly("application/json");
        assertThatThrownBy(() -> response.headers().put("Other", List.of("value")))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> response.headers().get("Content-Type").add("text/plain"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
