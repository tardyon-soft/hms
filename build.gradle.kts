import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.plugins.JavaApplication
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test

plugins {
    base
    id("org.springframework.boot") version "3.3.7" apply false
    id("org.jreleaser") version "1.23.0"
}

val springBootVersion = "3.3.7"
val jacksonVersion = "2.17.3"
val junitVersion = "5.10.5"
val junitPlatformVersion = "1.10.5"
val assertjVersion = "3.27.2"
val mockitoVersion = "5.15.2"
val wireMockVersion = "3.10.0"
val slf4jVersion = "2.0.16"
val logbackVersion = "1.5.16"

allprojects {
    group = "ru.tardyon.maven"
    version = providers.environmentVariable("RELEASE_VERSION").orElse("0.1.0-SNAPSHOT").get()

    repositories {
        mavenCentral()
    }
}

val publishableProjects = setOf(
    "hms-push-core",
    "hms-push-spring-boot-autoconfigure",
    "hms-push-spring-boot-starter",
    "hms-push-test-support"
)

configure(subprojects.filter { it.name in publishableProjects }) {
    apply(plugin = "java-library")
}

configure(listOf(project(":hms-push-samples:java-console-sample"))) {
    apply(plugin = "java-library")
    apply(plugin = "application")
}

subprojects {
    pluginManager.withPlugin("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(17))
            }
        }
    }
}

configure(subprojects.filter { it.name in publishableProjects }) {
    extensions.configure<JavaPluginExtension> {
        withSourcesJar()
        withJavadocJar()
    }
}

subprojects {
    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(17)
        options.compilerArgs.add("-parameters")
    }

    tasks.withType<Javadoc>().configureEach {
        options.encoding = "UTF-8"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    pluginManager.withPlugin("java") {
        dependencies {
            "testImplementation"("org.junit.jupiter:junit-jupiter:$junitVersion")
            "testRuntimeOnly"("org.junit.platform:junit-platform-launcher:$junitPlatformVersion")
            "testImplementation"("org.assertj:assertj-core:$assertjVersion")
            "testImplementation"("org.mockito:mockito-core:$mockitoVersion")
            "testRuntimeOnly"("ch.qos.logback:logback-classic:$logbackVersion")
        }
    }
}

val pomDescriptions = mapOf(
    "hms-push-core" to "Core Java 17 server-side SDK for Huawei Push Kit.",
    "hms-push-spring-boot-autoconfigure" to "Spring Boot 3 auto-configuration for Huawei Push Kit server-side SDK.",
    "hms-push-spring-boot-starter" to "Spring Boot 3 starter for Huawei Push Kit server-side SDK.",
    "hms-push-test-support" to "Test support utilities for Huawei Push Kit server-side SDK."
)

configure(subprojects.filter { it.name in publishableProjects }) {
    apply(plugin = "maven-publish")

    extensions.configure<PublishingExtension> {
        publications {
            create<MavenPublication>("mavenJava") {
                from(components["java"])
                artifactId = project.name
                pom {
                    name.set(project.name)
                    description.set(pomDescriptions.getValue(project.name))
                    url.set("https://github.com/tardyon-soft/hms")
                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("https://opensource.org/licenses/MIT")
                        }
                    }
                    developers {
                        developer {
                            id.set("tardyon")
                            name.set("Sergej Gerasimov")
                            email.set("tardyon@yandex.ru")
                        }
                    }
                    scm {
                        connection.set("scm:git:https://github.com/tardyon-soft/hms.git")
                        developerConnection.set("scm:git:ssh://git@github.com:tardyon-soft/hms.git")
                        url.set("https://github.com/tardyon-soft/hms")
                    }
                }
            }
        }
        repositories {
            maven {
                name = "staging"
                url = uri(rootProject.layout.buildDirectory.dir("staging-deploy"))
            }
        }
    }
}

project(":hms-push-core") {
    dependencies {
        "api"("com.fasterxml.jackson.core:jackson-databind:$jacksonVersion")
        "api"("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:$jacksonVersion")
        "api"("org.slf4j:slf4j-api:$slf4jVersion")
        "testImplementation"(project(":hms-push-test-support"))
        "testImplementation"("org.wiremock:wiremock:$wireMockVersion")
    }
}

project(":hms-push-test-support") {
    dependencies {
        "api"(project(":hms-push-core"))
        "api"("org.wiremock:wiremock:$wireMockVersion")
        "api"("org.assertj:assertj-core:$assertjVersion")
    }
}

project(":hms-push-spring-boot-autoconfigure") {
    dependencies {
        "api"(project(":hms-push-core"))
        "compileOnly"(platform("org.springframework.boot:spring-boot-dependencies:$springBootVersion"))
        "testImplementation"(platform("org.springframework.boot:spring-boot-dependencies:$springBootVersion"))
        "compileOnly"("org.springframework.boot:spring-boot-autoconfigure")
        "compileOnly"("org.springframework.boot:spring-boot-actuator")
        "compileOnly"("io.micrometer:micrometer-core")
        "compileOnly"("org.springframework.boot:spring-boot-configuration-processor:$springBootVersion")
        "annotationProcessor"("org.springframework.boot:spring-boot-configuration-processor:$springBootVersion")
        "testImplementation"("org.springframework.boot:spring-boot-actuator")
        "testImplementation"("io.micrometer:micrometer-core")
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    }
}

project(":hms-push-spring-boot-starter") {
    dependencies {
        "api"(project(":hms-push-core"))
        "api"(project(":hms-push-spring-boot-autoconfigure"))
        "api"("org.springframework.boot:spring-boot-starter:$springBootVersion")
        "api"("com.fasterxml.jackson.core:jackson-databind:$jacksonVersion")
    }
}

project(":hms-push-samples:java-console-sample") {
    dependencies {
        "implementation"(project(":hms-push-core"))
        "runtimeOnly"("ch.qos.logback:logback-classic:$logbackVersion")
    }
    extensions.configure<JavaApplication> {
        mainClass.set("ru.tardyon.maven.hms.push.sample.console.JavaConsoleSample")
    }
}

project(":hms-push-samples:spring-boot-sample") {
    apply(plugin = "java")
    apply(plugin = "org.springframework.boot")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(17))
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(17)
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }

    dependencies {
        "implementation"(project(":hms-push-spring-boot-starter"))
        "implementation"("org.springframework.boot:spring-boot-starter:$springBootVersion")
        "implementation"("org.springframework.boot:spring-boot-starter-web:$springBootVersion")
        "runtimeOnly"("ch.qos.logback:logback-classic:$logbackVersion")
    }
}

jreleaser {
    signing {
        pgp {
            active = org.jreleaser.model.Active.ALWAYS
            armored = true
        }
    }

    deploy {
        maven {
            mavenCentral {
                create("sonatype") {
                    active = org.jreleaser.model.Active.RELEASE
                    url = "https://central.sonatype.com/api/v1/publisher"
                    stagingRepository("build/staging-deploy")
                }
            }
        }
    }
}
