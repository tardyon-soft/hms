package ru.tardyon.maven.hms.push.spring;

import ru.tardyon.maven.hms.push.HmsPushApiVersion;

import java.net.URI;

public class HmsPushAppProperties {
    private String clientId;
    private String clientSecret;
    private String appId;
    private String projectId;
    private HmsPushApiVersion apiVersion = HmsPushApiVersion.V2;
    private URI tokenUrl;
    private URI pushBaseUrl;

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public HmsPushApiVersion getApiVersion() {
        return apiVersion;
    }

    public void setApiVersion(HmsPushApiVersion apiVersion) {
        this.apiVersion = apiVersion == null ? HmsPushApiVersion.V2 : apiVersion;
    }

    public URI getTokenUrl() {
        return tokenUrl;
    }

    public void setTokenUrl(URI tokenUrl) {
        this.tokenUrl = tokenUrl;
    }

    public URI getPushBaseUrl() {
        return pushBaseUrl;
    }

    public void setPushBaseUrl(URI pushBaseUrl) {
        this.pushBaseUrl = pushBaseUrl;
    }
}
