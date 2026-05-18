# hms-push-test-support

WireMock-based helpers for testing code that uses `hms-push-core`.

## Helpers

`HmsPushWireMockServer` starts an isolated WireMock server and provides stubs for token and send endpoints:

```java
HmsPushWireMockServer server = HmsPushWireMockServer.start();
try {
    server.stubTokenSuccess("access-token", 3600);
    server.stubSendSuccessV2("project-id");
} finally {
    server.stop();
}
```

`HmsPushJsonFixtures` contains reusable token, send success, and error JSON fixtures.
