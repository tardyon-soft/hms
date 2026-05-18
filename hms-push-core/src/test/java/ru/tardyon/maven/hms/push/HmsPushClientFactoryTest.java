package ru.tardyon.maven.hms.push;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsPushClientFactoryTest {
    @Test
    void createsSyncClient() {
        HmsPushClient client = HmsPushClientFactory.create(options());

        assertThat(client).isNotNull();
    }

    @Test
    void createsAsyncClient() {
        AsyncHmsPushClient client = HmsPushClientFactory.createAsync(options());

        assertThat(client).isNotNull();
    }

    @Test
    void requiresOptions() {
        assertThatThrownBy(() -> HmsPushClientFactory.create(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("options");
        assertThatThrownBy(() -> HmsPushClientFactory.createAsync(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("options");
        assertThatThrownBy(() -> HmsPushClientFactory.createAsync(options(), null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("executor");
    }

    private static HmsPushOptions options() {
        return HmsPushOptions.builder()
                .clientId("client-id")
                .clientSecret("client-secret")
                .projectId("project-id")
                .build();
    }
}
