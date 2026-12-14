<div align="center">
  <img src="app/src/main/res/drawable/ic_lumina_foreground.png" alt="Lumina App Icon" width="112" />
  <h1>Lumina</h1>
  <p><strong>Glassmorphism Android Wallpaper Selector with Automatic Local Photo Sync, Curated Search &amp; Real-Time Blur Studio</strong></p>

  <p>
    <a href="https://github.com/exexevil/Lumina-wall/actions/workflows/android-apk-build.yml">
      <img src="https://github.com/exexevil/Lumina-wall/actions/workflows/android-apk-build.yml/badge.svg" alt="Android APK Build &amp; Release" />
    </a>
    <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&amp;logoColor=white" alt="Kotlin 2.4.21" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose Material 3" />
    <img src="https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-3DDC84?logo=android&amp;logoColor=white" alt="Min SDK 24" />
    <img src="https://img.shields.io/badge/Target%20SDK-36%20(Android%2016)-3DDC84?logo=android&amp;logoColor=white" alt="Target SDK 36" />
    <img src="https://img.shields.io/badge/Version-1.1.0%20(build%202)-0284C7" alt="Version 1.1.0" />
  </p>

  <p>
    <a href="#features">Features</a> •
    <a href="#architecture">Architecture</a> •
    <a href="#apk-download--installation">APK Download</a> •
    <a href="#github-actions-cicd">CI/CD</a> •
    <a href="#developer-build-guide">Developer Setup</a> •
    <a href="#privacy--permissions">Privacy</a>
  </p>
</div>

---

## Overview

**Lumina** (`com.aistudio.luminawall.qvxrkm`) is a modern Android wallpaper selection application built with **Kotlin**, **Jetpack Compose**, and a custom **Glassmorphism** design system. It combines automatic on-device photo discovery via **Android MediaStore**, searchable &amp; categorized online wallpapers with offline caching, persistent favorites &amp; recently viewed history, a dedicated **Blur Studio** for non-destructive blur customization, and direct **Home / Lock / Both** screen wallpaper application through `WallpaperManager`.

---

## Features

| Area | Status | Details |
| :--- | :--- | :--- |
| **Automatic Local Photo Sync** | Implemented | Indexes device photos via `MediaStore`, supports **Newest / Oldest** sorting, monitors gallery updates via `ContentObserver`, deduplicates entries, and preserves scroll position across navigation. |
| **Android 13 & 14+ Photo Access** | Implemented | Supports `READ_MEDIA_IMAGES` (API 33+), `READ_MEDIA_VISUAL_USER_SELECTED` partial access banner (API 34+), legacy `READ_EXTERNAL_STORAGE` (API ≤ 32), and zero-permission Android Photo Picker (`PickMultipleVisualMedia`). |
| **Online Search, Categories & Cache** | Implemented | Searches wallpapers via Wallhaven public v1 API (`purity=100` SFW) with Picsum fallback, 10 category filters (**All, Nature, Mountains, Landscapes, Architecture, Abstract, Minimal, Space, Technology, Photography**), infinite scroll pagination, and Room-backed offline cache fallback. |
| **Two-Column Adaptive Gallery** | Implemented | 2-column portrait cards on phones (scaling to 3–4 columns on tablets/foldables) with Coil memory/disk caching, spring press feedback, high-contrast bottom scrims, and long-press quick actions. |
| **Full-Screen Preview & Downloads** | Implemented | Edge-to-edge preview with pinch/double-tap zoom, tap-to-toggle glass controls, **Details** bottom sheet (resolution, size, format, source link), **Download Original** (`Pictures/Lumina`), Blur Studio shortcut, and `WallpaperManager` target selection (**Home**, **Lock**, **Both**). |
| **Dedicated Blur Studio (Blur Only)** | Implemented | Adjustable `0%–100%` slider with `0%`, `Low`, `Medium`, `High`, and `Max` presets, haptic feedback, press-and-hold **Original** comparison, **Reset**, **Apply Blur**, non-destructive **Save Blurred Copy** (`Pictures/Lumina`), and direct **Set as Wallpaper**. |
| **High-Performance Blur Engine** | Implemented | Hardware-accelerated GPU `RenderEffect` for 60 FPS live preview on Android 12+ (`API 31+`) paired with an allocation-bounded O(1) Kotlin `StackBlurProcessor` for exports, wallpapers, and Android 7–11 previews. |
| **Favorites & Recently Viewed** | Implemented | Room-backed local favorites storage (`AppDatabase` v2 with safe migration) plus a **Recently Viewed** horizontal strip capped at the 20 latest wallpapers. |
| **Glassmorphism Settings & Onboarding** | Implemented | First-launch onboarding dialog, **Dark Obsidian**, **Frosted Light**, and **System Default** themes with adaptive system bar icon contrast, sync timestamps, permission manager, and **Thumbnail / Blur / Total Cache** inspection with Clear Cache confirmation. |
| **Native C++ / NDK Blur Backend** | Planned | Currently implemented in Kotlin + GPU `RenderEffect`; optional JNI/CMake acceleration is tracked on the roadmap. |

---

## Visual Design & Assets

Lumina uses a translucent **Glassmorphism** aesthetic built on Material Design 3:

- **Obsidian Dark (Default) & Frosted Light Modes:** Deep `#090C12` dark canvas and crisp `#EEF3F9` light canvas with subtle ambient radial light gradients, translucent glass cards (`GlassPanel`), gradient hairline borders, adaptive system bar icon colors, and a floating pill bottom navigation bar respecting `WindowInsets`.
- **Custom Typography:** Pairs **Space Grotesk** for architectural headlines with **Plus Jakarta Sans** for clean UI body copy.
- **Included Brand Artwork:**

| App Launcher Emblem | Gallery Ambient Backdrop |
| :---: | :---: |
| <img src="app/src/main/res/drawable/ic_lumina_foreground.png" alt="Lumina Launcher Emblem" width="160" /> | <img src="app/src/main/res/drawable/img_gallery_ambient.jpg" alt="Lumina Ambient Backdrop" width="160" /> |

> *Note: On-device UI screenshots are not currently checked into the repository. See the [Roadmap](#roadmap) for planned device captures.*

---

## Technology Stack

- **Language:** Kotlin (`2.4.21`)
- **UI Toolkit:** Jetpack Compose (Material 3, Navigation Compose, Edge-to-Edge `SystemBarStyle`)
- **Typography:** Bundled static `.ttf` fonts (`Space Grotesk`, `Plus Jakarta Sans`)
- **Async & Reactivity:** Kotlin Coroutines, `StateFlow`, `Flow`
- **Image Loading & Caching:** Coil (`coil-compose`) with memory & disk caches
- **Blur Processing:** Android GPU `RenderEffect` (API 31+) + Kotlin O(1) `StackBlurProcessor` (`BlurEngine`)
- **Networking:** Retrofit `2.12.0`, Moshi `1.15.2`, OkHttp `4.10.0` (Wallhaven v1 + Picsum v2 public APIs)
- **Local Persistence:** Room `2.7.0` (`AppDatabase` v2: Favorites, Recently Viewed, Cached Online) + Jetpack DataStore Preferences `1.1.7`
- **System Integration:** `MediaStore`, `ContentObserver`, Android Photo Picker, `WallpaperManager`, `ExifInterface`
- **Testing:** JUnit 4, Kotlin Coroutines Test, Robolectric `4.16.1`, Compose UI Test
- **Build System & CI:** Gradle `9.3.1` (Kotlin DSL), Android Gradle Plugin `9.1.1`, GitHub Actions

---

## Architecture

Lumina follows a modular **MVVM + Repository** architecture organized by feature and responsibility under `app/src/main/java/com/example/`:

```text
com.example
├── core/          # Domain models (WallpaperItem, OnlineCategory, LocalSortOrder, BlurPreset, ThemeMode), PhotoPermissionHelper
├── data/
│   ├── local/     # MediaStorePhotoSource, ContentObserver sync, LocalSyncRepository
│   ├── remote/    # WallhavenApi, PicsumApi (Retrofit + Moshi), OnlineWallpaperRepository (with cache fallback)
│   ├── db/        # Room AppDatabase v2 (MIGRATION_1_2), DAOs, FavoritesRepository, RecentlyViewedRepository
│   └── prefs/     # DataStore SettingsRepository & UserSettings
├── blur/          # StackBlurProcessor (O(1) separable blur), BlurEngine (LRU cache, CacheStats, export & download)
├── wallpaper/     # WallpaperApplier wrapping WallpaperManager (Home, Lock, Both)
├── ui/
│   ├── theme/     # Color, Type, Theme, LocalGlassTokens
│   ├── components/# LuminaAmbientBackdrop, GlassPanel, GlassBottomNavBar, WallpaperGridCard, sheets & onboarding
│   ├── gallery/   # LocalGalleryScreen, OnlineGalleryScreen, FavoriteGalleryScreen, GalleryViewModel
│   ├── preview/   # WallpaperPreviewScreen (zoom, details, download, apply)
│   ├── blur/      # BlurEditorScreen, BlurEditorViewModel
│   └── settings/  # SettingsScreen, SettingsViewModel
├── LuminaApplication.kt
└── MainActivity.kt
```

For a deeper technical walkthrough, see [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## APK Download & Installation

Pre-built APKs are distributed through **GitHub Releases** (for tagged releases like `v1.1.0`) and **GitHub Actions Workflow Artifacts** from runs on `main`.

### Downloading from GitHub Actions

1. Open the [**Android APK Build & Release**](https://github.com/exexevil/Lumina-wall/actions/workflows/android-apk-build.yml) workflow page.
2. Select the latest successful workflow run (for example, runs on `main`).
3. Scroll down to **Artifacts** and download **`Wallpaper-App-APK`**.
4. Extract the ZIP archive to obtain **`WallpaperApp-v1.1.0.apk`**.
5. Transfer the APK to an Android 7.0+ (`API 24+`) device, allow installation from unknown sources if prompted, and install.

*Debug vs. Release Builds:* By default, CI produces a Debug-signed APK (`assembleDebug`) when no release signing secrets are configured. When repository release signing secrets are present, CI builds and packages the signed Release APK (`assembleRelease`).

---

## GitHub Actions CI/CD

The automated build pipeline is defined in [`.github/workflows/android-apk-build.yml`](.github/workflows/android-apk-build.yml).

### Triggers

- **`workflow_dispatch`:** Manual execution from the GitHub **Actions** tab.
- **`push` (`main`):** Runs automatically on commits pushed to `main`.
- **`release` (`published`):** Builds and attaches `WallpaperApp-v<versionName>.apk` (e.g., `WallpaperApp-v1.1.0.apk`) directly to the published GitHub Release without creating duplicate releases.

### Pipeline Stages

1. Checks out source and sets up **Temurin JDK 21**.
2. Sets up Android SDK (`platform-tools`) via `android-actions/setup-android@v3`.
3. Caches and installs `platforms;android-36`, `platforms;android-36.1`, and `build-tools;36.0.0`.
4. Validates SDK availability (`sdkmanager --sdk_root="$SDK_ROOT" --list_installed`).
5. Enables Gradle caching via `gradle/actions/setup-gradle@v4` and grants execute permission to `gradlew`.
6. Generates an ephemeral `debug.keystore` if absent (since `debug.keystore` is gitignored).
7. Runs `./gradlew help --no-daemon`, `./gradlew :app:testDebugUnitTest --no-daemon`, and `./gradlew :app:assembleDebug --no-daemon`.
8. Optionally runs `./gradlew :app:assembleRelease --no-daemon` when release signing secrets are configured.
9. Extracts `versionName` from `app/build.gradle.kts`, verifies the non-empty APK, and uploads `dist/WallpaperApp-v1.1.0.apk` as **`Wallpaper-App-APK`** (30-day retention).

### Optional Release Signing Secrets

To build a signed Release APK in GitHub Actions without exposing credentials, configure these repository secrets under **Settings → Secrets and variables → Actions**:

| Secret Name | Purpose |
| :--- | :--- |
| `RELEASE_KEYSTORE_BASE64` | Base64-encoded `.jks` upload keystore (with key alias `upload`) |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Key password for alias `upload` |

---

## Developer Build Guide

### Prerequisites

- **JDK 21** (Temurin or equivalent)
- **Android SDK** with `platforms;android-36`, `platforms;android-36.1`, and `build-tools;36.0.0`
- **Gradle Wrapper** included (`./gradlew`, Gradle `9.3.1`)

### Build & Test Commands

```bash
# Clone the repository
git clone https://github.com/exexevil/Lumina-wall.git
cd Lumina-wall

# Make Gradle wrapper executable (Linux/macOS)
chmod +x gradlew

# Run unit and Robolectric Compose UI tests
./gradlew :app:testDebugUnitTest

# Build Debug APK -> app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleDebug
```

See [`docs/BUILD.md`](docs/BUILD.md) for signing details, Robolectric offline cache notes, and Release build instructions.

---

## Privacy & Permissions

Lumina processes local photos **strictly on your device**:

- **Zero Cloud Uploads:** Local photo indexing via `MediaStore` never uploads personal photos to external servers.
- **Original Photos Stay Untouched:** Saving a blurred image or downloading an online wallpaper writes a separate JPEG file to `Pictures/Lumina` without overwriting originals.

### Declared Android Permissions

| Permission | Scope | Purpose |
| :--- | :--- | :--- |
| `READ_MEDIA_IMAGES` | Android 13+ (`API 33+`) | Automatic local gallery discovery and live `MediaStore` sync |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Android 14+ (`API 34+`) | Partial photo access support when users grant selected photos |
| `READ_EXTERNAL_STORAGE` | `maxSdkVersion="32"` | Legacy photo discovery on Android 7–12 |
| `WRITE_EXTERNAL_STORAGE` | `maxSdkVersion="28"` | Saving blurred copies or downloads to `Pictures/Lumina` on Android 7–9 |
| `SET_WALLPAPER` / `SET_WALLPAPER_HINTS` | All versions | Applying wallpapers to Home, Lock, or Both screens via `WallpaperManager` |
| `INTERNET` / `ACCESS_NETWORK_STATE` | All versions | Searching and fetching wallpapers in the **Online** tab |

---

## Compatibility & Known Limitations

- **Minimum Android Version:** Android 7.0 (`minSdk = 24`)
- **Target / Compile SDK:** Android 16 (`targetSdk = 36`, `compileSdk = 36.1`)
- **Blur Implementation:** Android 12+ (`API 31+`) uses hardware-accelerated GPU `RenderEffect` for live preview scrubbing; Android 7–11 (`API 24–30`) falls back to debounced Kotlin `StackBlurProcessor` on a downscaled cached bitmap.
- **No Native C++/NDK Module:** Blur processing is implemented in pure Kotlin rather than C++/JNI; large images are automatically sampled (`maxEdgePx = 2160` for blur export, `3840` for online download, `720` for preview) to prevent OOM errors on entry-level devices.
- **Online Gallery Source:** Uses the public Wallhaven v1 SFW search API with Picsum Photos v2 fallback; cached results are available offline after an initial load, while new searches require an active internet connection.

---

## Roadmap

- [ ] Capture and add real device UI screenshots across Dark Obsidian and Frosted Light themes
- [ ] Optional C++ / Android NDK (`CMake`) blur backend for ultra-high-resolution export acceleration on older API levels
- [ ] Multi-aspect wallpaper cropper before applying Home/Lock screen wallpapers

---

## Contributing & Security

- Contributions are welcome — please review [`CONTRIBUTING.md`](CONTRIBUTING.md) before opening a pull request.
- To report a security or privacy issue, follow [`SECURITY.md`](SECURITY.md).
- Release history is tracked in [`CHANGELOG.md`](CHANGELOG.md).

---

## License

No open-source `LICENSE` file is currently present in this repository. All rights are reserved by the repository owner until an explicit license is added.

## Repository Information

- **Repository:** [https://github.com/exexevil/Lumina-wall](https://github.com/exexevil/Lumina-wall)
- **Package / Application ID:** `com.aistudio.luminawall.qvxrkm`
- **Current Version:** `1.1.0` (`versionCode = 2`)
