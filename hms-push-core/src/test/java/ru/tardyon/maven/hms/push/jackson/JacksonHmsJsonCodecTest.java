package ru.tardyon.maven.hms.push.jackson;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import ru.tardyon.maven.hms.push.json.HmsJsonException;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JacksonHmsJsonCodecTest {
    @Test
    void encodesSimpleObject() {
        JacksonHmsJsonCodec codec = new JacksonHmsJsonCodec();

        String json = codec.encode(new SimpleValue("value", null));

        assertThat(json).isEqualTo("{\"name\":\"value\"}");
    }

    @Test
    void decodesSimpleObjectAndIgnoresUnknownFields() {
        JacksonHmsJsonCodec codec = new JacksonHmsJsonCodec();

        SimpleValue value = codec.decode("{\"name\":\"value\",\"createdAt\":\"2026-05-15T10:15:30Z\",\"unknown\":true}", SimpleValue.class);

        assertThat(value.name()).isEqualTo("value");
        assertThat(value.createdAt()).isEqualTo(Instant.parse("2026-05-15T10:15:30Z"));
    }

    @Test
    void wrapsEncodeJsonProcessingException() throws Exception {
        ObjectMapper objectMapper = mock(ObjectMapper.class);
        JsonProcessingException failure = new JsonProcessingException("boom") {
        };
        when(objectMapper.writeValueAsString(any())).thenThrow(failure);
        JacksonHmsJsonCodec codec = new JacksonHmsJsonCodec(objectMapper);

        assertThatThrownBy(() -> codec.encode(new Object()))
                .isInstanceOf(HmsJsonException.class)
                .hasMessage("Failed to encode JSON")
                .hasCause(failure);
    }

    @Test
    void wrapsDecodeJsonProcessingException() throws Exception {
        ObjectMapper objectMapper = mock(ObjectMapper.class);
        JsonProcessingException failure = new JsonProcessingException("boom") {
        };
        when(objectMapper.readValue(eq("{}"), eq(SimpleValue.class))).thenThrow(failure);
        JacksonHmsJsonCodec codec = new JacksonHmsJsonCodec(objectMapper);

        assertThatThrownBy(() -> codec.decode("{}", SimpleValue.class))
                .isInstanceOf(HmsJsonException.class)
                .hasMessage("Failed to decode JSON")
                .hasCause(failure);
    }

    public record SimpleValue(String name, Instant createdAt) {
    }
}
