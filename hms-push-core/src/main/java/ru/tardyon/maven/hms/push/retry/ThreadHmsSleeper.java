package ru.tardyon.maven.hms.push.retry;

import ru.tardyon.maven.hms.push.exception.HmsTransportException;

import java.time.Duration;
import java.util.Objects;

public final class ThreadHmsSleeper implements HmsSleeper {
    @Override
    public void sleep(Duration duration) {
        Objects.requireNonNull(duration, "duration");
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HmsTransportException("Interrupted while waiting before HMS Push retry", e);
        }
    }
}
