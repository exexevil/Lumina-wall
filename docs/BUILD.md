# Build & CI/CD Guide

## Local Development Setup

### Requirements
- **JDK:** 21 (Temurin recommended; Java 11 bytecode target)
- **Android Gradle Plugin:** `9.1.1`
- **Gradle Wrapper:** `9.3.1` (`./gradlew`)
- **Compile SDK:** `36.1` (`compileSdk { version = release(36) { minorApiLevel = 1 } }`)
- **Min / Target SDK:** `24` / `36`

Install the required Android SDK packages if building from CLI:

```bash
sdkmanager "platform-tools" "platforms;android-36" "platforms;android-36.1" "build-tools;36.0.0"
```

### Build & Test Commands

```bash
# Verify Gradle configuration
./gradlew help

# Run unit and Robolectric Compose UI tests
./gradlew :app:testDebugUnitTest

# Build Debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleDebug
```

> **Note on Robolectric Tests:** `app/build.gradle.kts` checks `~/.m2/repository/org/robolectric/android-all-instrumented/16-robolectric-13921718-i7` (and `/home/appuser/.m2/...`) to run Robolectric offline when pre-cached, falling back to normal Maven resolution when run in standard environments like GitHub Actions.

### Release APK Build

`app/build.gradle.kts` configures release signing via environment variables (without hardcoding secrets):

- `KEYSTORE_PATH` (defaults to `${rootDir}/my-upload-key.jks`)
- `STORE_PASSWORD`
- `KEY_PASSWORD`
- `keyAlias = "upload"`

```bash
KEYSTORE_PATH=/path/to/upload-key.jks \
STORE_PASSWORD=your_store_password \
KEY_PASSWORD=your_key_password \
./gradlew :app:assembleRelease
```

## GitHub Actions Workflow

The CI workflow at `.github/workflows/android-apk-build.yml` executes on:
- `workflow_dispatch` (manual trigger)
- `push` to `main`
- `release` (`published`)

### Workflow Outputs
- **Artifact Name:** `Wallpaper-App-APK`
- **Packaged Filename:** `dist/WallpaperApp-v1.1.0.apk` (30-day retention; dynamically uses `versionName` from `app/build.gradle.kts`)
- **Release Asset:** Automatically attached as `WallpaperApp-v1.1.0.apk` when triggered by a published GitHub Release.
- **Release Secrets (Optional):** Configure `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` in repository secrets to produce a signed Release APK in CI; otherwise CI packages the Debug APK (`assembleDebug`).
