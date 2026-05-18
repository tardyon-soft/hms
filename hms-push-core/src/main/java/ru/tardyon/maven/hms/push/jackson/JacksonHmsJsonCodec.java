package ru.tardyon.maven.hms.push.jackson;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ru.tardyon.maven.hms.push.json.HmsJsonCodec;
import ru.tardyon.maven.hms.push.json.HmsJsonException;

import java.util.Objects;

public final class JacksonHmsJsonCodec implements HmsJsonCodec {
    private final ObjectMapper objectMapper;

    public JacksonHmsJsonCodec() {
        this(defaultObjectMapper());
    }

    public JacksonHmsJsonCodec(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    }

    @Override
    public String encode(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new HmsJsonException("Failed to encode JSON", e);
        }
    }

    @Override
    public <T> T decode(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new HmsJsonException("Failed to decode JSON", e);
        }
    }

    public ObjectMapper objectMapper() {
        return objectMapper;
    }

    private static ObjectMapper defaultObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .setSerializationInclusion(JsonInclude.Include.NON_NULL)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }
}
