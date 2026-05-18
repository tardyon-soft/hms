package ru.tardyon.maven.hms.push.retry;

import java.time.Duration;

public interface HmsSleeper {
    void sleep(Duration duration);
}
