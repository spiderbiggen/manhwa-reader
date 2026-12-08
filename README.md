# Manga Reader

An Android app for reading manga and manhwa without ads from multiple sources.

## Project structure

The project is organized into four Gradle modules:

- `app`: Android application and app-level configuration
- `domain`: Kotlin/JVM business logic, use cases, and models
- `data`: repositories, remote data sources, and local persistence
- `presentation`: Jetpack Compose UI, ViewModels, and navigation

The app follows Clean Architecture principles: `app` depends on `data`, `domain`, and `presentation`; `data` and `presentation` depend on `domain`.

## Requirements

- JDK `21`
- Android SDK platform API `37` with extension level `1`
- Android SDK Build Tools and platform tools installed through Android Studio or the Android SDK manager

The Gradle wrapper uses Gradle `9.7.0`.

## Build and test

Use the Gradle wrapper from the project root:

```text
# macOS/Linux
./gradlew :app:assembleDebug
./gradlew test
./gradlew coverage
./gradlew spotlessCheck

# Windows
gradlew.bat :app:assembleDebug
gradlew.bat test
gradlew.bat coverage
gradlew.bat spotlessCheck
```

The debug build uses the `.debug` application ID suffix and `-debug` version suffix. Release signing values are read from `local.properties` when configured; do not commit signing credentials or generated build artifacts.

The `coverage` task runs host unit tests and writes the aggregate Kover reports to `build/reports/coverage/coverage.xml` and `build/reports/coverage/html/index.html`. Generated code and Compose previews (kept in `*Previews.kt` files) are excluded, along with passive framework adapters under `presentation/framework/adapter`; behavioral presentation and domain/data code remains measured.

Presentation framework adapters are limited to passive wrappers around Compose or Android system integrations. Keep ViewModels, state mapping, repositories, domain logic, and behavior-bearing UI outside this boundary; use `CoverageExcluded` only on reviewed adapter declarations when the wrapper itself cannot provide meaningful host-test coverage. Extract and test any pure calculation or decision before considering an adapter exclusion.

## Contribution messages

Use Conventional Commits for commit subjects and pull request titles:

```text
<type>(<optional-scope>): <lowercase imperative description>
```

Allowed types are `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, and `revert`. Allowed scopes are `app`, `data`, `domain`, `presentation`, `build`, `repo`, `deps`, `ci`, `release`, `docs`, and `auth`; breaking changes use `!` before the colon.

Pull request descriptions must use the `Summary` and `Changes` sections from `.github/pull_request_template.md`, with at least one `-` bullet under each. Do not add verification or testing sections; CI reports that information through GitHub checks.

To enable local commit validation, run this once from the repository root:

```text
git config core.hooksPath .githooks
```

## Releasing

Releases are published by `.github/workflows/ci_release.yaml` when a semantic version tag (`vMAJOR.MINOR.PATCH`) is pushed.

1. Pick the next version from the Conventional Commits merged since the previous tag: `fix` and similar changes bump the patch, `feat` bumps the minor, and breaking changes bump the major.
2. Open a pull request titled `chore(release): bump version to X.Y.Z` that sets `versionName` to `X.Y.Z` and increments `versionCode` by one in `app/build.gradle.kts`, then merge it.
3. Tag the merge commit on `master` and push the tag:

   ```text
   git tag vX.Y.Z <merge-commit>
   git push origin vX.Y.Z
   ```

The workflow builds the signed release APK and bundle, generates release notes from the commit messages since the previous release tag (skipping the `deps`, `release`, `ci`, `docs`, `build` and similar scopes), and publishes a GitHub release marked as the latest one with the APK attached.
