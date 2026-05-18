package ru.tardyon.maven.hms.push.spring;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.tardyon.maven.hms.push.HmsPushClient;

import static org.assertj.core.api.Assertions.assertThat;

class HmsPushMetricsAutoConfigurationTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    HmsPushMetricsAutoConfiguration.class,
                    HmsPushAutoConfiguration.class))
            .withUserConfiguration(MeterRegistryConfiguration.class);

    @Test
    void autoConfigurationWrapsDefaultClientAndRegistryClients() {
        contextRunner
                .withPropertyValues(defaultAppProperties())
                .run(context -> {
                    assertThat(context).hasSingleBean(HmsPushClient.class);
                    assertThat(context.getBean(HmsPushClient.class)).isInstanceOf(MeteredHmsPushClient.class);
                    assertThat(context.getBean(HmsPushClientRegistry.class).getClient("default"))
                            .isInstanceOf(MeteredHmsPushClient.class);
                });
    }

    @Test
    void metricsCanBeDisabled() {
        contextRunner
                .withPropertyValues(concat(defaultAppProperties(), "hms.push.observability.metrics-enabled=false"))
                .run(context -> {
                    assertThat(context).hasSingleBean(HmsPushClient.class);
                    assertThat(context.getBean(HmsPushClient.class)).isNotInstanceOf(MeteredHmsPushClient.class);
                    assertThat(context.getBean(HmsPushClientRegistry.class).getClient("default"))
                            .isNotInstanceOf(MeteredHmsPushClient.class);
                });
    }

    private static String[] defaultAppProperties() {
        return new String[] {
                "hms.push.apps.default.client-id=client-id",
                "hms.push.apps.default.client-secret=client-secret",
                "hms.push.apps.default.project-id=project-id"
        };
    }

    private static String[] concat(String[] values, String value) {
        String[] result = new String[values.length + 1];
        System.arraycopy(values, 0, result, 0, values.length);
        result[values.length] = value;
        return result;
    }

    @Configuration(proxyBeanMethods = false)
    static class MeterRegistryConfiguration {
        @Bean
        SimpleMeterRegistry simpleMeterRegistry() {
            return new SimpleMeterRegistry();
        }
    }
}
