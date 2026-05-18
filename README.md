# hms-push-java

`hms-push-java` - серверный SDK на Java 17 для интеграции серверных приложений с Huawei Push Kit / HMS Push.

Проект состоит из core-модуля без Spring и starter-модулей для Spring Boot 3. Core не зависит от Spring, использует Jackson для JSON и `java.net.http.HttpClient` для HTTP.

## Модули

- `hms-push-core` - базовый клиент, модели сообщений, получение OAuth-токена, HTTP-transport, retry, validation и типизированные ошибки.
- `hms-push-spring-boot-autoconfigure` - автоконфигурация Spring Boot 3, configuration properties, health indicator и Micrometer metrics.
- `hms-push-spring-boot-starter` - starter-зависимость для Spring Boot приложений.
- `hms-push-test-support` - WireMock helpers для интеграционных тестов.
- `hms-push-samples:spring-boot-sample` - пример Spring Boot 3 приложения с REST endpoint.
- `hms-push-samples:java-console-sample` - пример консольного Java-приложения.

## Maven-координаты

`groupId`: `ru.tardyon.maven`

Публикуемые library artifact IDs:

- `hms-push-core`
- `hms-push-spring-boot-starter`
- `hms-push-spring-boot-autoconfigure`
- `hms-push-test-support`

Примерочные модули не предназначены для публикации в Maven Central.

## Установка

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

Для приложения без Spring можно подключить только core:

```kotlin
implementation("ru.tardyon.maven:hms-push-core:0.1.0")
```

## Использование core

Создание клиента:

```java
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.HmsPushClientFactory;
import ru.tardyon.maven.hms.push.HmsPushOptions;

HmsPushClient client = HmsPushClientFactory.create(HmsPushOptions.builder()
        .clientId(System.getenv("HMS_CLIENT_ID"))
        .clientSecret(System.getenv("HMS_CLIENT_SECRET"))
        .projectId(System.getenv("HMS_PROJECT_ID"))
        .build());
```

Отправка notification-сообщения:

```java
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

HmsMessage message = HmsMessage.builder()
        .token(deviceToken)
        .notification(HmsNotification.builder()
                .title("Заказ обновлен")
                .body("Статус заказа изменился")
                .build())
        .build();

HmsSendResponse response = client.send(message);
```

Отправка data-сообщения:

```java
import java.util.Map;
import ru.tardyon.maven.hms.push.message.HmsMessage;

HmsMessage message = HmsMessage.builder()
        .token(deviceToken)
        .data(Map.of("orderId", "123"))
        .build();

HmsSendResponse response = client.send(message);
```

Проверка без доставки сообщения:

```java
HmsSendResponse response = client.validate(message);
```

`validate` отправляет запрос с `validate_only=true`. Такой запрос проверяет корректность сообщения, но не доставляет push-уведомление на устройство.

## Использование Spring Boot

Зависимость:

```kotlin
implementation("ru.tardyon.maven:hms-push-spring-boot-starter:0.1.0")
```

`application.yml`:

```yaml
hms:
  push:
    default-app: default
    apps:
      default:
        client-id: ${HMS_CLIENT_ID}
        client-secret: ${HMS_CLIENT_SECRET}
        project-id: ${HMS_PROJECT_ID}
        api-version: V2
```

Инъекция `HmsPushClient`:

```java
import org.springframework.stereotype.Service;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

@Service
public class PushService {
    private final HmsPushClient hmsPushClient;

    public PushService(HmsPushClient hmsPushClient) {
        this.hmsPushClient = hmsPushClient;
    }

    public HmsSendResponse send(String token) {
        HmsMessage message = HmsMessage.builder()
                .token(token)
                .notification(HmsNotification.builder()
                        .title("Заголовок")
                        .body("Текст")
                        .build())
                .build();
        return hmsPushClient.send(message);
    }
}
```

Конфигурация нескольких приложений:

```yaml
hms:
  push:
    default-app: primary
    apps:
      primary:
        client-id: ${HMS_PRIMARY_CLIENT_ID}
        client-secret: ${HMS_PRIMARY_CLIENT_SECRET}
        project-id: ${HMS_PRIMARY_PROJECT_ID}
        api-version: V2
      secondary:
        client-id: ${HMS_SECONDARY_CLIENT_ID}
        client-secret: ${HMS_SECONDARY_CLIENT_SECRET}
        project-id: ${HMS_SECONDARY_PROJECT_ID}
        api-version: V2
```

Использование `HmsPushClientRegistry`:

```java
import org.springframework.stereotype.Service;
import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;
import ru.tardyon.maven.hms.push.spring.HmsPushClientRegistry;

@Service
public class MultiAppPushService {
    private final HmsPushClientRegistry registry;

    public MultiAppPushService(HmsPushClientRegistry registry) {
        this.registry = registry;
    }

    public HmsSendResponse sendViaSecondary(HmsMessage message) {
        HmsPushClient client = registry.getClient("secondary");
        return client.send(message);
    }
}
```

## Безопасность

- Не логируйте `clientSecret`, `accessToken` и полный `deviceToken`.
- Храните credentials в переменных окружения, secret manager или другом защищенном хранилище.
- Не добавляйте токены, topic, condition или значения payload в metrics tags.
- `validateOnly` не доставляет сообщения; используйте его для проверки wire-format и credentials перед реальной отправкой.
- В примерах вывода печатайте только `code`, `message` и `requestId`.

## Матрица возможностей

| Возможность | Статус |
| --- | --- |
| OAuth token через client credentials | Поддерживается |
| Android notification | Поддерживается |
| Android data | Поддерживается |
| Отправка на topic | Поддерживается через `HmsMessage.topic(...)` |
| Отправка по condition | Поддерживается через `HmsMessage.condition(...)` |
| Topic subscribe / unsubscribe | Публичные модели и API добавлены; точный endpoint не реализован до подтверждения официальной документацией или sample-кодом |
| WebPush | Запланировано |
| APNs | Запланировано |
| Quick App | Запланировано |

## План развития

- Подтвердить официальный wire-format и endpoint для topic subscribe / unsubscribe и реализовать transport layer.
- Расширить покрытие Android notification полей только после подтверждения документацией или официальным sample-кодом.
- Добавить WebPush, APNs и Quick App модели после проверки wire-format.
- Добавить больше observability hooks без sensitive labels.
- Подготовить release pipeline для Maven Central через signing и JReleaser.

## Сборка

```bash
./gradlew clean build publishToMavenLocal
```

Версия берется из `RELEASE_VERSION`. Если переменная окружения не задана, используется `0.1.0-SNAPSHOT`.
