package ru.tardyon.maven.hms.push.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "hms.push")
public class HmsPushProperties {
    private boolean enabled = true;
    private String defaultApp = "default";
    private Map<String, HmsPushAppProperties> apps = new LinkedHashMap<>();
    private HmsPushHttpProperties http = new HmsPushHttpProperties();
    private HmsPushRetryProperties retry = new HmsPushRetryProperties();
    private HmsPushObservabilityProperties observability = new HmsPushObservabilityProperties();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getDefaultApp() {
        return defaultApp;
    }

    public void setDefaultApp(String defaultApp) {
        this.defaultApp = defaultApp;
    }

    public Map<String, HmsPushAppProperties> getApps() {
        return apps;
    }

    public void setApps(Map<String, HmsPushAppProperties> apps) {
        this.apps = apps == null ? new LinkedHashMap<>() : new LinkedHashMap<>(apps);
    }

    public HmsPushHttpProperties getHttp() {
        return http;
    }

    public void setHttp(HmsPushHttpProperties http) {
        this.http = http == null ? new HmsPushHttpProperties() : http;
    }

    public HmsPushRetryProperties getRetry() {
        return retry;
    }

    public void setRetry(HmsPushRetryProperties retry) {
        this.retry = retry == null ? new HmsPushRetryProperties() : retry;
    }

    public HmsPushObservabilityProperties getObservability() {
        return observability;
    }

    public void setObservability(HmsPushObservabilityProperties observability) {
        this.observability = observability == null ? new HmsPushObservabilityProperties() : observability;
    }
}
