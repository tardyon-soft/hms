package ru.tardyon.maven.hms.push;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HmsPushOptionsTest {
    @Test
    void appliesDefaultsForV2() {
        HmsPushOptions options = HmsPushOptions.builder()
                .clientId("client-id")
                .clientSecret("client-secret")
                .projectId("project-id")
                .build();

        assertThat(options.apiVersion()).isEqualTo(HmsPushApiVersion.V2);
        assertThat(options.tokenUrl()).isEqualTo(URI.create("https://oauth-login.cloud.huawei.com/oauth2/v3/token"));
        assertThat(options.pushBaseUrl()).isEqualTo(URI.create("https://push-api.cloud.huawei.com"));
        assertThat(options.connectTimeout()).isEqualTo(Duration.ofSeconds(3));
        assertThat(options.requestTimeout()).isEqualTo(Duration.ofSeconds(10));
        assertThat(options.tokenRefreshBeforeExpiration()).isEqualTo(Duration.ofSeconds(60));
        assertThat(options.toString()).doesNotContain("client-secret");
    }

    @Test
    void requiresClientId() {
        assertThatThrownBy(() -> validV2Builder().clientId(" ").build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("clientId must not be blank");
    }

    @Test
    void requiresClientSecret() {
        assertThatThrownBy(() -> validV2Builder().clientSecret(null).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("clientSecret must not be blank");
    }

    @Test
    void requiresAppIdForV1() {
        assertThatThrownBy(() -> validV2Builder()
                .apiVersion(HmsPushApiVersion.V1)
                .projectId(null)
                .build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("appId must not be blank");
    }

    @Test
    void requiresProjectIdForV2() {
        assertThatThrownBy(() -> validV2Builder().projectId(null).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("projectId must not be blank");
    }

    @Test
    void requiresUrls() {
        assertThatThrownBy(() -> validV2Builder().tokenUrl(null).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("tokenUrl must not be null");

        assertThatThrownBy(() -> validV2Builder().pushBaseUrl(null).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("pushBaseUrl must not be null");
    }

    @Test
    void requiresPositiveDurations() {
        assertThatThrownBy(() -> validV2Builder().connectTimeout(Duration.ZERO).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("connectTimeout must be positive");
        assertThatThrownBy(() -> validV2Builder().requestTimeout(Duration.ofSeconds(-1)).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("requestTimeout must be positive");
        assertThatThrownBy(() -> validV2Builder().tokenRefreshBeforeExpiration(Duration.ZERO).build())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("tokenRefreshBeforeExpiration must be positive");
    }

    @Test
    void acceptsV1WithAppId() {
        HmsPushOptions options = HmsPushOptions.builder()
                .clientId("client-id")
                .clientSecret("client-secret")
                .apiVersion(HmsPushApiVersion.V1)
                .appId("app-id")
                .build();

        assertThat(options.appId()).isEqualTo("app-id");
        assertThat(options.apiVersion()).isEqualTo(HmsPushApiVersion.V1);
    }

    private static HmsPushOptions.Builder validV2Builder() {
        return HmsPushOptions.builder()
                .clientId("client-id")
                .clientSecret("client-secret")
                .projectId("project-id");
    }
}
