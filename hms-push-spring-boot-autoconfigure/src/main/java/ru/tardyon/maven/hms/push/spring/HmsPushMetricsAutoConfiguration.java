package ru.tardyon.maven.hms.push.spring;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.auth.HmsAccessTokenProvider;

import java.util.LinkedHashMap;
import java.util.Map;

@AutoConfiguration(
        before = HmsPushAutoConfiguration.class,
        afterName = "org.springframework.boot.actuate.autoconfigure.metrics.MetricsAutoConfiguration")
@ConditionalOnClass(MeterRegistry.class)
@ConditionalOnBean(MeterRegistry.class)
@ConditionalOnProperty(prefix = "hms.push", name = "enabled", havingValue = "true", matchIfMissing = true)
public class HmsPushMetricsAutoConfiguration {
    @Bean
    @ConditionalOnProperty(
            prefix = "hms.push.observability",
            name = "metrics-enabled",
            havingValue = "true",
            matchIfMissing = true)
    BeanPostProcessor hmsPushMetricsBeanPostProcessor(HmsPushProperties properties, MeterRegistry meterRegistry) {
        return new MeteredHmsPushBeanPostProcessor(properties, meterRegistry);
    }

    @Bean
    @ConditionalOnProperty(
            prefix = "hms.push.observability",
            name = "metrics-enabled",
            havingValue = "true",
            matchIfMissing = true)
    HmsAccessTokenProviderCustomizer hmsAccessTokenProviderMetricsCustomizer(MeterRegistry meterRegistry) {
        return (appName, tokenProvider) -> meterTokenProvider(appName, tokenProvider, meterRegistry);
    }

    private static HmsAccessTokenProvider meterTokenProvider(
            String appName,
            HmsAccessTokenProvider tokenProvider,
            MeterRegistry meterRegistry) {
        if (tokenProvider instanceof MeteredHmsAccessTokenProvider) {
            return tokenProvider;
        }
        return new MeteredHmsAccessTokenProvider(appName, tokenProvider, meterRegistry);
    }

    private static final class MeteredHmsPushBeanPostProcessor implements BeanPostProcessor {
        private final HmsPushProperties properties;
        private final MeterRegistry meterRegistry;

        private MeteredHmsPushBeanPostProcessor(HmsPushProperties properties, MeterRegistry meterRegistry) {
            this.properties = properties;
            this.meterRegistry = meterRegistry;
        }

        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
            if (bean instanceof HmsPushClientRegistry registry) {
                Map<String, HmsPushClient> meteredClients = new LinkedHashMap<>();
                registry.clients().forEach((appName, client) -> meteredClients.put(appName, meter(appName, client)));
                return new HmsPushClientRegistry(meteredClients);
            }
            if (bean instanceof HmsPushClient client && !(client instanceof MeteredHmsPushClient)) {
                return meter(properties.getDefaultApp(), client);
            }
            return bean;
        }

        private HmsPushClient meter(String appName, HmsPushClient client) {
            if (client instanceof MeteredHmsPushClient) {
                return client;
            }
            return new MeteredHmsPushClient(appName, client, meterRegistry);
        }
    }
}
