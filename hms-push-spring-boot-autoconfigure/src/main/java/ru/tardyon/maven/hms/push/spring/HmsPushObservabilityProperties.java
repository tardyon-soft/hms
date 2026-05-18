package ru.tardyon.maven.hms.push.spring;

public class HmsPushObservabilityProperties {
    private boolean metricsEnabled = true;
    private boolean healthEnabled = true;
    private boolean observationEnabled = true;
    private boolean healthCheckToken;

    public boolean isMetricsEnabled() {
        return metricsEnabled;
    }

    public void setMetricsEnabled(boolean metricsEnabled) {
        this.metricsEnabled = metricsEnabled;
    }

    public boolean isHealthEnabled() {
        return healthEnabled;
    }

    public void setHealthEnabled(boolean healthEnabled) {
        this.healthEnabled = healthEnabled;
    }

    public boolean isObservationEnabled() {
        return observationEnabled;
    }

    public void setObservationEnabled(boolean observationEnabled) {
        this.observationEnabled = observationEnabled;
    }

    public boolean isHealthCheckToken() {
        return healthCheckToken;
    }

    public void setHealthCheckToken(boolean healthCheckToken) {
        this.healthCheckToken = healthCheckToken;
    }
}
