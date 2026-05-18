package ru.tardyon.maven.hms.push.spring;

import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.json.HmsJsonCodec;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsSendRequest;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionRequest;
import ru.tardyon.maven.hms.push.topic.HmsTopicSubscriptionResponse;

import static org.assertj.core.api.Assertions.assertThat;

class HmsPushAutoConfigurationTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    HmsPushAutoConfiguration.class,
                    HmsPushHealthAutoConfiguration.class));

    @Test
    void autoConfigCreatesHmsPushClient() {
        contextRunner
                .withPropertyValues(defaultAppProperties())
                .run(context -> {
                    assertThat(context).hasSingleBean(HmsJsonCodec.class);
                    assertThat(context).hasSingleBean(HmsPushClientRegistry.class);
                    assertThat(context).hasSingleBean(HmsPushClient.class);
                    assertThat(context).hasSingleBean(HmsPushHealthIndicator.class);
                });
    }

    @Test
    void disabledPropertyDoesNotCreateBeans() {
        contextRunner
                .withPropertyValues("hms.push.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(HmsJsonCodec.class);
                    assertThat(context).doesNotHaveBean(HmsPushClientRegistry.class);
                    assertThat(context).doesNotHaveBean(HmsPushClient.class);
                    assertThat(context).doesNotHaveBean(HmsPushHealthIndicator.class);
                });
    }

    @Test
    void multipleAppsCreateRegistry() {
        contextRunner
                .withPropertyValues(
                        "hms.push.default-app=primary",
                        "hms.push.apps.primary.client-id=client-id-1",
                        "hms.push.apps.primary.client-secret=client-secret-1",
                        "hms.push.apps.primary.project-id=project-id-1",
                        "hms.push.apps.secondary.client-id=client-id-2",
                        "hms.push.apps.secondary.client-secret=client-secret-2",
                        "hms.push.apps.secondary.project-id=project-id-2")
                .run(context -> {
                    HmsPushClientRegistry registry = context.getBean(HmsPushClientRegistry.class);

                    assertThat(registry.getAppNames()).containsExactly("primary", "secondary");
                    assertThat(registry.getClient("primary")).isSameAs(context.getBean(HmsPushClient.class));
                    assertThat(registry.getClient("secondary")).isNotNull();
                });
    }

    @Test
    void missingDefaultAppFails() {
        contextRunner
                .withPropertyValues(
                        "hms.push.default-app=missing",
                        "hms.push.apps.primary.client-id=client-id",
                        "hms.push.apps.primary.client-secret=client-secret",
                        "hms.push.apps.primary.project-id=project-id")
                .run(context -> assertThat(context)
                        .hasFailed()
                        .getFailure()
                        .hasMessageContaining("Default HMS Push app 'missing' is not configured"));
    }

    @Test
    void noAppsConfiguredFails() {
        contextRunner
                .run(context -> assertThat(context)
                        .hasFailed()
                        .getFailure()
                        .hasMessageContaining("No HMS Push apps configured"));
    }

    @Test
    void userDefinedHmsPushClientBacksOff() {
        contextRunner
                .withUserConfiguration(UserClientConfiguration.class)
                .run(context -> {
                    assertThat(context).hasSingleBean(HmsPushClient.class);
                    assertThat(context.getBean(HmsPushClient.class)).isInstanceOf(UserDefinedHmsPushClient.class);
                    assertThat(context).doesNotHaveBean(HmsPushClientRegistry.class);
                    assertThat(context).doesNotHaveBean(HmsPushHealthIndicator.class);
                });
    }

    @Test
    void healthIsUpWhenConfigValid() {
        contextRunner
                .withPropertyValues(defaultAppProperties())
                .run(context -> {
                    HmsPushHealthIndicator healthIndicator = context.getBean(HmsPushHealthIndicator.class);

                    Health health = healthIndicator.health();

                    assertThat(health.getStatus()).isEqualTo(Status.UP);
                    assertThat(health.getDetails())
                            .containsEntry("defaultApp", "default")
                            .containsEntry("tokenCheck", "disabled");
                    assertThat(health.getDetails().get("appNames").toString()).contains("default");
                    assertThat(health.getDetails().get("apiVersions").toString()).contains("V2");
                });
    }

    @Test
    void healthDetailsDoNotExposeSecrets() {
        contextRunner
                .withPropertyValues(
                        "hms.push.apps.default.client-id=client-id",
                        "hms.push.apps.default.client-secret=very-secret-client-secret",
                        "hms.push.apps.default.project-id=project-id")
                .run(context -> {
                    Health health = context.getBean(HmsPushHealthIndicator.class).health();

                    assertThat(health.getDetails().toString())
                            .doesNotContain("very-secret-client-secret")
                            .doesNotContain("client-secret")
                            .doesNotContain("access-token")
                            .doesNotContain("device-token");
                });
    }

    @Test
    void healthIndicatorBacksOffWhenDisabled() {
        contextRunner
                .withPropertyValues(concat(defaultAppProperties(), "hms.push.observability.health-enabled=false"))
                .run(context -> assertThat(context).doesNotHaveBean(HmsPushHealthIndicator.class));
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
    static class UserClientConfiguration {
        @Bean
        HmsPushClient hmsPushClient() {
            return new UserDefinedHmsPushClient();
        }
    }

    static final class UserDefinedHmsPushClient implements HmsPushClient {
        @Override
        public HmsSendResponse send(HmsSendRequest request) {
            return HmsSendResponse.success("request-id");
        }

        @Override
        public HmsSendResponse send(HmsMessage message) {
            return HmsSendResponse.success("request-id");
        }

        @Override
        public HmsSendResponse validate(HmsMessage message) {
            return HmsSendResponse.success("request-id");
        }

        @Override
        public HmsTopicSubscriptionResponse subscribe(HmsTopicSubscriptionRequest request) {
            return HmsTopicSubscriptionResponse.success("request-id");
        }

        @Override
        public HmsTopicSubscriptionResponse unsubscribe(HmsTopicSubscriptionRequest request) {
            return HmsTopicSubscriptionResponse.success("request-id");
        }
    }
}
