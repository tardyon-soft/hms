# Публикация hms-push-java в Maven Central

Этот документ описывает release-процесс библиотеки `hms-push-java`.

- Репозиторий кода: https://github.com/tardyon-soft/hms
- CI/CD: GitLab CI
- Публикация: Gradle `maven-publish` + JReleaser `1.23.0`
- Maven `groupId`: `ru.tardyon.maven`
- Формат release tag: `vX.Y.Z`

Публикуемые artifacts:

- `hms-push-core`
- `hms-push-spring-boot-autoconfigure`
- `hms-push-spring-boot-starter`
- `hms-push-test-support`

Sample-модули не публикуются в Maven Central.

## Prerequisites

Перед публикацией нужно проверить:

- Namespace `ru.tardyon.maven` подтвержден в Maven Central / Central Portal.
- GPG ключи подготовлены для подписи release artifacts.
- GitLab CI variables настроены в проекте или группе.
- В репозитории нет secrets: Maven Central credentials и GPG ключи должны храниться только в GitLab CI variables.
- Локально проходит сборка и публикация в staging directory.

## Required GitLab CI Variables

В GitLab нужно настроить protected/masked variables:

- `JRELEASER_MAVENCENTRAL_USERNAME`
- `JRELEASER_MAVENCENTRAL_PASSWORD`
- `JRELEASER_GPG_PUBLIC_KEY`
- `JRELEASER_GPG_SECRET_KEY`
- `JRELEASER_GPG_PASSPHRASE`

Эти значения не должны печататься в job logs. Pipeline только проверяет, что переменные заданы.

## Local Checks

Перед созданием release tag рекомендуется выполнить:

```bash
./gradlew clean build
```

```bash
./gradlew publishToMavenLocal
```

```bash
./gradlew publish
```

После `publish` проверь staging repository:

```bash
find build/staging-deploy -maxdepth 4 -type f
```

В `build/staging-deploy` должны быть только publishable artifacts:

- `ru/tardyon/maven/hms-push-core`
- `ru/tardyon/maven/hms-push-spring-boot-autoconfigure`
- `ru/tardyon/maven/hms-push-spring-boot-starter`
- `ru/tardyon/maven/hms-push-test-support`

Sample-модулей в staging repository быть не должно.

## Release Process

Release запускается только по Git tag вида `vX.Y.Z`.

Пример для версии `0.1.0`:

```bash
git tag v0.1.0
git push origin v0.1.0
```

GitLab CI сам выставит:

```bash
RELEASE_VERSION=0.1.0
```

Job `publish_maven_central` выполнит:

```bash
./gradlew --no-daemon --stacktrace --no-configuration-cache clean publish jreleaserDeploy
```

Команда сначала публикует artifacts в локальный staging repository `build/staging-deploy`, затем JReleaser подписывает и отправляет staging repository в Maven Central через Central Portal.

## Snapshot Behavior

Версия `0.1.0-SNAPSHOT` используется только локально и для branch builds, когда `RELEASE_VERSION` не задан.

Публикация в Maven Central выполняется только по release tag вида `vX.Y.Z`. Для tag `v0.1.0` публикуемая Maven version будет `0.1.0`.

## Troubleshooting

### Missing JRELEASER_MAVENCENTRAL_USERNAME

Ошибка означает, что в GitLab CI не задана переменная `JRELEASER_MAVENCENTRAL_USERNAME`.

Проверь GitLab settings:

- Settings -> CI/CD -> Variables
- variable name совпадает точно
- variable доступна для protected tags, если release tag protected

### Missing GPG Keys

Если JReleaser сообщает об отсутствии GPG ключей, проверь переменные:

- `JRELEASER_GPG_PUBLIC_KEY`
- `JRELEASER_GPG_SECRET_KEY`
- `JRELEASER_GPG_PASSPHRASE`

Ключи должны быть в формате, который поддерживает JReleaser armored signing.

### Namespace Mismatch

Если Central Portal отклоняет публикацию из-за namespace, проверь:

- namespace `ru.tardyon.maven` подтвержден в Central Portal
- Gradle `group` равен `ru.tardyon.maven`
- POM `groupId` не содержит старых значений

Локальная проверка:

```bash
./gradlew publish
grep -R "<groupId>ru.tardyon.maven</groupId>" build/staging-deploy
```

### Invalid POM Metadata

Central Portal может отклонить artifacts, если POM metadata неполные или некорректные.

Проверь в generated POM:

- `name`
- `description`
- `url`
- `licenses`
- `developers`
- `scm`

Generated POM находится в `build/staging-deploy` после `./gradlew publish`.

### javadocJar Failure

Если падает `javadocJar`, сначала запусти:

```bash
./gradlew javadoc
```

Типовые причины:

- некорректные Javadoc ссылки
- public API с ошибками компиляции Javadoc
- недоступные типы в published API

Warnings по отсутствующим комментариям допустимы, если build не падает.

### stagingRepository Is Empty

Если `build/staging-deploy` пустой, проверь:

- выполнялась команда `./gradlew publish`, а не только `build`
- publishable modules перечислены в root `build.gradle.kts`
- publish repository называется `staging`
- publication `mavenJava` создана для library-модулей

Sample-модули намеренно не публикуются.

### Central Portal Validation Errors

Если Central Portal отклоняет deployment, проверь:

- все artifacts подписаны
- есть `.pom`, `.jar`, `-sources.jar`, `-javadoc.jar`
- POM metadata валидна
- `groupId` соответствует подтвержденному namespace
- version не является `SNAPSHOT`
- release с такой же version еще не опубликован

После исправления нужно создать новый release version, потому что Maven Central не позволяет перезаписывать уже опубликованные release artifacts.

## Verification

После успешного release проверь artifact на Central Portal:

https://central.sonatype.com

Затем проверь подключение starter dependency в отдельном проекте:

```kotlin
implementation("ru.tardyon.maven:hms-push-spring-boot-starter:0.1.0")
```

Для Maven:

```xml
<dependency>
    <groupId>ru.tardyon.maven</groupId>
    <artifactId>hms-push-spring-boot-starter</artifactId>
    <version>0.1.0</version>
</dependency>
```
