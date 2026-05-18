package ru.tardyon.maven.hms.push.sample.console;

import ru.tardyon.maven.hms.push.HmsPushClient;
import ru.tardyon.maven.hms.push.HmsPushClientFactory;
import ru.tardyon.maven.hms.push.HmsPushOptions;
import ru.tardyon.maven.hms.push.message.HmsMessage;
import ru.tardyon.maven.hms.push.message.HmsNotification;
import ru.tardyon.maven.hms.push.response.HmsSendResponse;

import java.util.ArrayList;
import java.util.List;

public final class JavaConsoleSample {
    private JavaConsoleSample() {
    }

    public static void main(String[] args) {
        List<String> missingVariables = missingVariables(
                "HMS_CLIENT_ID",
                "HMS_CLIENT_SECRET",
                "HMS_PROJECT_ID",
                "HMS_DEVICE_TOKEN");
        if (!missingVariables.isEmpty()) {
            System.err.println("Missing required environment variables: " + String.join(", ", missingVariables));
            System.exit(1);
        }

        HmsPushOptions options = HmsPushOptions.builder()
                .clientId(env("HMS_CLIENT_ID"))
                .clientSecret(env("HMS_CLIENT_SECRET"))
                .projectId(env("HMS_PROJECT_ID"))
                .build();
        HmsPushClient client = HmsPushClientFactory.create(options);
        HmsMessage message = HmsMessage.builder()
                .notification(HmsNotification.builder()
                        .title("HMS Push Java sample")
                        .body("Validation message from the Java console sample")
                        .build())
                .token(env("HMS_DEVICE_TOKEN"))
                .build();

        HmsSendResponse validationResponse = client.validate(message);
        printResponse("validateOnly", validationResponse);

        if (Boolean.parseBoolean(envOrDefault("HMS_SEND_REAL", "false"))) {
            HmsSendResponse sendResponse = client.send(message);
            printResponse("send", sendResponse);
        }
    }

    private static void printResponse(String operation, HmsSendResponse response) {
        System.out.println(operation + " code=" + nullToEmpty(response.code())
                + " message=" + nullToEmpty(response.message())
                + " requestId=" + nullToEmpty(response.requestId()));
    }

    private static List<String> missingVariables(String... names) {
        List<String> missing = new ArrayList<>();
        for (String name : names) {
            if (env(name).isBlank()) {
                missing.add(name);
            }
        }
        return missing;
    }

    private static String env(String name) {
        return envOrDefault(name, "");
    }

    private static String envOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null ? defaultValue : value;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
