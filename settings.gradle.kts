pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
    plugins {
        id("org.springframework.boot") version "3.3.7"
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "hms-push-java"

include(
    "hms-push-core",
    "hms-push-spring-boot-autoconfigure",
    "hms-push-spring-boot-starter",
    "hms-push-test-support",
    "hms-push-samples:spring-boot-sample",
    "hms-push-samples:java-console-sample"
)
