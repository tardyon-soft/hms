package ru.tardyon.maven.hms.push.spring;

import ru.tardyon.maven.hms.push.HmsPushClient;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class HmsPushClientRegistry {
    private final Map<String, HmsPushClient> clients;

    public HmsPushClientRegistry(Map<String, HmsPushClient> clients) {
        Objects.requireNonNull(clients, "clients");
        this.clients = Collections.unmodifiableMap(new LinkedHashMap<>(clients));
    }

    public HmsPushClient getClient(String appName) {
        HmsPushClient client = clients.get(appName);
        if (client == null) {
            throw new IllegalArgumentException("HMS Push app is not configured: " + appName);
        }
        return client;
    }

    public Set<String> getAppNames() {
        return clients.keySet();
    }

    Map<String, HmsPushClient> clients() {
        return clients;
    }
}
