package ru.tardyon.maven.hms.push.spring;

import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = HmsPushAutoConfiguration.class)
@ConditionalOnClass(HealthIndicator.class)
@ConditionalOnProperty(prefix = "hms.push", name = "enabled", havingValue = "true", matchIfMissing = true)
public class HmsPushHealthAutoConfiguration {
    @Bean
    @ConditionalOnBean(HmsPushClientRegistry.class)
    @ConditionalOnMissingBean
    @ConditionalOnProperty(
            prefix = "hms.push.observability",
            name = "health-enabled",
            havingValue = "true",
            matchIfMissing = true)
    HmsPushHealthIndicator hmsPushHealthIndicator(HmsPushProperties properties, HmsPushClientRegistry registry) {
        return new HmsPushHealthIndicator(properties, registry);
    }
}
