# java-console-sample

Plain Java 17 console application for `hms-push-core`.

## Configuration

The sample reads configuration from environment variables:

```bash
export HMS_CLIENT_ID="your-client-id"
export HMS_CLIENT_SECRET="your-client-secret"
export HMS_PROJECT_ID="your-project-id"
export HMS_DEVICE_TOKEN="target-device-token"
```

By default the sample sends only a `validate_only` request. To send a real notification after validation:

```bash
export HMS_SEND_REAL=true
```

## Run

From the repository root:

```bash
./gradlew :hms-push-samples:java-console-sample:run
```

The application prints only `code`, `message`, and `requestId` for each HMS response. It does not print `clientSecret`, access tokens, or the full device token.
