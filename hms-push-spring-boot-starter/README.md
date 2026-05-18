# hms-push-spring-boot-starter

Spring Boot 3 starter for Huawei Push Kit / HMS Push server-side integration.

The starter brings in:

- `hms-push-core`
- `hms-push-spring-boot-autoconfigure`
- `spring-boot-starter`
- `jackson-databind`

It does not include `spring-boot-starter-web`, WebClient, or Reactor by default.

## Dependency

Gradle Kotlin DSL:

```kotlin
implementation("ru.tardyon.maven:hms-push-spring-boot-starter:0.1.0")
```

Maven:

```xml
<dependency>
    <groupId>ru.tardyon.maven</groupId>
    <artifactId>hms-push-spring-boot-starter</artifactId>
    <version>0.1.0</version>
</dependency>
```

## Configuration

```yaml
hms:
  push:
    enabled: true
    default-app: default
    apps:
      default:
        client-id: ${HMS_PUSH_CLIENT_ID}
        client-secret: ${HMS_PUSH_CLIENT_SECRET}
        project-id: ${HMS_PUSH_PROJECT_ID}
        api-version: V2
    http:
      connect-timeout: 3s
      request-timeout: 10s
    retry:
      enabled: true
      max-attempts: 3
      initial-delay: 200ms
      max-delay: 2s
      jitter: true
```

For V1 API, configure `app-id` and `api-version: V1` instead of `project-id`.

## Usage

```java
package com.example.push;

import org.springframework.stereotype.Service;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;

@Service
public class PushService {
    private final HmsPushClient hmsPushClient;

    public PushService(HmsPushClient hmsPushClient) {
        this.hmsPushClient = hmsPushClient;
    }

    public void send(String deviceToken) {
        HmsMessage message = HmsMessage.builder()
                .token(deviceToken)
                .notification(HmsNotification.builder()
                        .title("Order update")
                        .body("Your order status changed")
                        .build())
                .build();

        hmsPushClient.send(message);
    }
}
```

## Multi-App

```yaml
hms:
  push:
    default-app: eu
    apps:
      eu:
        client-id: ${HMS_PUSH_EU_CLIENT_ID}
        client-secret: ${HMS_PUSH_EU_CLIENT_SECRET}
        project-id: ${HMS_PUSH_EU_PROJECT_ID}
      asia:
        client-id: ${HMS_PUSH_ASIA_CLIENT_ID}
        client-secret: ${HMS_PUSH_ASIA_CLIENT_SECRET}
        project-id: ${HMS_PUSH_ASIA_PROJECT_ID}
```

```java
package com.example.push;

import org.springframework.stereotype.Service;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.spring.HmsPushClientRegistry;

@Service
public class RegionalPushService {
    private final HmsPushClientRegistry registry;

    public RegionalPushService(HmsPushClientRegistry registry) {
        this.registry = registry;
    }

    public void sendToAsia(HmsMessage message) {
        HmsPushClient client = registry.getClient("asia");
        client.send(message);
    }
}
```
