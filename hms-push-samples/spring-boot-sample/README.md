# spring-boot-sample

Spring Boot 3 sample application using `hms-push-spring-boot-starter`.

## Configuration

The sample reads HMS Push credentials from environment variables:

```bash
export HMS_CLIENT_ID="your-client-id"
export HMS_CLIENT_SECRET="your-client-secret"
export HMS_PROJECT_ID="your-project-id"
```

`application.yml` maps these variables into:

```yaml
hms:
  push:
    apps:
      default:
        client-id: ${HMS_CLIENT_ID}
        client-secret: ${HMS_CLIENT_SECRET}
        project-id: ${HMS_PROJECT_ID}
```

## Run

From the repository root:

```bash
./gradlew :hms-push-samples:spring-boot-sample:bootRun
```

## Send Request

The endpoint sends a validation request by default when `validateOnly` is `true`.

```bash
curl -X POST http://localhost:8080/internal/hms-push/send \
  -H 'Content-Type: application/json' \
  -d '{
    "token": "target-device-token",
    "title": "Hello from HMS Push Java",
    "body": "Spring Boot sample message",
    "data": {
      "key": "value"
    },
    "validateOnly": true
  }'
```

Set `"validateOnly": false` to send a real push notification.

The sample returns only HMS response `code`, `message`, and `requestId`. It does not log or return the full device token, `clientSecret`, or access token.
