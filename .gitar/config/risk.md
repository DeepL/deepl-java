## Jira projects

- AX

## 1. Risk assessment

### High risk

An MR is **High** risk when it does any of the following:

- Breaks the public API under `deepl-java/src/main/java/com/deepl/api/**`. Every public type
  in these packages is public API. A break is a removed or renamed public class, interface,
  method, constructor, parameter, field, constant, enum value or exception type; a changed
  signature, return type, thrown exception or default value; or a behavior change of an
  existing public method, for example a different result, exception or null handling.
- Raises the minimum supported Java version (Java 8). It is declared in
  `deepl-java/build.gradle.kts` (`sourceCompatibility`, `targetCompatibility`,
  `options.release`, the `java.version` POM property) and in `README.md`.
- Changes how the library builds or sends requests: the server URL selection and the Free/Pro
  detection (`isFreeAccountAuthKey`, the default server URLs in `DeepLClient.java` and
  `DeepLAdminClient.java`), the auth or user-agent headers (`ApiClientHelper.java`), retries,
  timeouts, redirects or proxy handling (`HttpClientWrapper.java`, `utils/BackoffTimer.java`,
  `ProxyUrl.java`), or the default values in `TranslatorOptions.java`,
  `DeepLClientOptions.java` and `DeepLAdminClientOptions.java`.
- Adds or removes a runtime dependency in the main `dependencies` block of
  `deepl-java/build.gradle.kts`.
- Changes the published package or how it is published: the Maven coordinates
  `com.deepl.api:deepl-java` (`group` in `deepl-java/build.gradle.kts`, the project name in
  `settings.gradle.kts`), the published artifacts (the `java` component, `sourcesJar`,
  `javadocJar`, the test-fixture exclusion), the POM, the `publishing`, `signing` or
  `triggerDeployment` blocks, the `publish` jobs in `.gitlab-ci.yml`, `.releaserc.mjs` or
  `.github/workflows/release.yml`.
- Adds an internal DeepL reference (an internal hostname, URL, project path or chat channel)
  to any file. The repository is published on public GitHub.

### Medium risk

An MR is **Medium** risk when it does any of the following and nothing in the High list:

- Changes any other code under `deepl-java/src/main/java/**`, including new public API and
  response parsing in `parsing/**`.
- Adds a test dependency or a Gradle plugin, or changes the build or test configuration in
  `deepl-java/build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` or `gradle/**`.
- Changes `.gitlab-ci.yml` or `.github/workflows/**`.
- Changes the example project under `examples/**` outside its documentation.
- Changes more than 15 files or 500 lines outside tests and documentation.

## 2. Auto-approval criteria

None beyond the central policy.

## 3. Auto-apply criteria

Gitar must **not** apply changes on its own when:

- The change alters code, not only comments, under `deepl-java/src/main/java/**`.
- The change touches `deepl-java/build.gradle.kts`, `settings.gradle.kts`, `.bumpversion.toml`,
  `.releaserc.mjs` or `gradle/**`.
- The change edits a released section of `CHANGELOG.md` (any section other than
  `[Unreleased]`).
