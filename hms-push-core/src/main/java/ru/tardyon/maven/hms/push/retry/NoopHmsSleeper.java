package ru.tardyon.maven.hms.push.retry;

import java.time.Duration;

public final class NoopHmsSleeper implements HmsSleeper {
    @Override
    public void sleep(Duration duration) {
        // Intentionally empty for tests and externally managed retry scheduling.
    }
}
