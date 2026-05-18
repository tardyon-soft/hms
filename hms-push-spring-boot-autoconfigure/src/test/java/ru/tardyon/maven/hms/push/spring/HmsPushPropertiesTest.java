package ru.tardyon.maven.hms.push.spring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import ru.tardyon.maven.hms.push.HmsPushApiVersion;

import java.net.URI;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class HmsPushPropertiesTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesConfiguration.class);

    @Test
    void defaultValuesAreCorrect() {
        contextRunner.run(context -> {
            HmsPushProperties properties = context.getBean(HmsPushProperties.class);

            assertThat(properties.isEnabled()).isTrue();
            assertThat(properties.getDefaultApp()).isEqualTo("default");
            assertThat(properties.getApps()).isEmpty();
            assertThat(properties.getHttp().getConnectTimeout()).isEqualTo(Duration.ofSeconds(3));
            assertThat(properties.getHttp().getRequestTimeout()).isEqualTo(Duration.ofSeconds(10));
            assertThat(properties.getRetry().isEnabled()).isTrue();
            assertThat(properties.getRetry().getMaxAttempts()).isEqualTo(3);
            assertThat(properties.getRetry().getInitialDelay()).isEqualTo(Duration.ofMillis(200));
            assertThat(properties.getRetry().getMaxDelay()).isEqualTo(Duration.ofSeconds(2));
            assertThat(properties.getRetry().isJitter()).isTrue();
            assertThat(properties.getObservability().isMetricsEnabled()).isTrue();
            assertThat(properties.getObservability().isHealthEnabled()).isTrue();
            assertThat(properties.getObservability().isObservationEnabled()).isTrue();
            assertThat(properties.getObservability().isHealthCheckToken()).isFalse();
        });
    }

    @Test
    void propertiesBindCorrectly() {
        contextRunner
                .withPropertyValues(
                        "hms.push.enabled=false",
                        "hms.push.default-app=primary",
                        "hms.push.apps.primary.client-id=client-id",
                        "hms.push.apps.primary.client-secret=client-secret",
                        "hms.push.apps.primary.app-id=app-id",
                        "hms.push.apps.primary.project-id=project-id",
                        "hms.push.apps.primary.api-version=V1",
                        "hms.push.apps.primary.token-url=https://oauth.example.test/token",
                        "hms.push.apps.primary.push-base-url=https://push.example.test",
                        "hms.push.http.connect-timeout=5s",
                        "hms.push.http.request-timeout=20s",
                        "hms.push.retry.enabled=false",
                        "hms.push.retry.max-attempts=5",
                        "hms.push.retry.initial-delay=350ms",
                        "hms.push.retry.max-delay=5s",
                        "hms.push.retry.jitter=false",
                        "hms.push.observability.metrics-enabled=false",
                        "hms.push.observability.health-enabled=false",
                        "hms.push.observability.observation-enabled=false",
                        "hms.push.observability.health-check-token=true")
                .run(context -> {
                    HmsPushProperties properties = context.getBean(HmsPushProperties.class);
                    HmsPushAppProperties app = properties.getApps().get("primary");

                    assertThat(properties.isEnabled()).isFalse();
                    assertThat(properties.getDefaultApp()).isEqualTo("primary");
                    assertThat(app.getClientId()).isEqualTo("client-id");
                    assertThat(app.getClientSecret()).isEqualTo("client-secret");
                    assertThat(app.getAppId()).isEqualTo("app-id");
                    assertThat(app.getProjectId()).isEqualTo("project-id");
                    assertThat(app.getApiVersion()).isEqualTo(HmsPushApiVersion.V1);
                    assertThat(app.getTokenUrl()).isEqualTo(URI.create("https://oauth.example.test/token"));
                    assertThat(app.getPushBaseUrl()).isEqualTo(URI.create("https://push.example.test"));
                    assertThat(properties.getHttp().getConnectTimeout()).isEqualTo(Duration.ofSeconds(5));
                    assertThat(properties.getHttp().getRequestTimeout()).isEqualTo(Duration.ofSeconds(20));
                    assertThat(properties.getRetry().isEnabled()).isFalse();
                    assertThat(properties.getRetry().getMaxAttempts()).isEqualTo(5);
                    assertThat(properties.getRetry().getInitialDelay()).isEqualTo(Duration.ofMillis(350));
                    assertThat(properties.getRetry().getMaxDelay()).isEqualTo(Duration.ofSeconds(5));
                    assertThat(properties.getRetry().isJitter()).isFalse();
                    assertThat(properties.getObservability().isMetricsEnabled()).isFalse();
                    assertThat(properties.getObservability().isHealthEnabled()).isFalse();
                    assertThat(properties.getObservability().isObservationEnabled()).isFalse();
                    assertThat(properties.getObservability().isHealthCheckToken()).isTrue();
                });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(HmsPushProperties.class)
    static class PropertiesConfiguration {
    }
}
