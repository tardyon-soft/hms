package ru.tardyon.maven.hms.push.spring;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class HmsPushHealthIndicator implements HealthIndicator {
    private final HmsPushProperties properties;
    private final HmsPushClientRegistry registry;

    public HmsPushHealthIndicator(HmsPushProperties properties, HmsPushClientRegistry registry) {
        this.properties = Objects.requireNonNull(properties, "properties");
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    @Override
    public Health health() {
        if (registry.getAppNames().isEmpty()) {
            return Health.down()
                    .withDetail("reason", "No HMS Push clients configured")
                    .withDetails(details())
                    .build();
        }
        if (!registry.getAppNames().contains(properties.getDefaultApp())) {
            return Health.down()
                    .withDetail("reason", "Default HMS Push app is not configured")
                    .withDetails(details())
                    .build();
        }
        return Health.up()
                .withDetails(details())
                .build();
    }

    private Map<String, Object> details() {
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("appNames", registry.getAppNames());
        details.put("defaultApp", properties.getDefaultApp());
        details.put("apiVersions", apiVersions());
        details.put("tokenCheck", properties.getObservability().isHealthCheckToken() ? "not-configured" : "disabled");
        return details;
    }

    private Map<String, String> apiVersions() {
        Map<String, String> apiVersions = new LinkedHashMap<>();
        properties.getApps().forEach((appName, app) -> apiVersions.put(appName, app.getApiVersion().name()));
        return apiVersions;
    }
}
