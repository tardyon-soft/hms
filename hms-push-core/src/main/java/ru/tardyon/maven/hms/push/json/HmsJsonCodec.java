package ru.tardyon.maven.hms.push.json;

public interface HmsJsonCodec {
    String encode(Object value);

    <T> T decode(String json, Class<T> type);
}
