package ru.tardyon.maven.hms.push.retry;

import java.time.Duration;

public interface HmsRetryPolicy {
    boolean shouldRetry(HmsRetryContext context);

    Duration nextDelay(HmsRetryContext context);
}
