# Changelog

All notable changes to **Lumina** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.1.0] — 2026-12-13

### Added
- **Online Search & Categories:** Added a translucent search bar with live debounce and IME submit plus 10 category filter chips (`All`, `Nature`, `Mountains`, `Landscapes`, `Architecture`, `Abstract`, `Minimal`, `Space`, `Technology`, `Photography`) powered by the public Wallhaven v1 SFW API (`Retrofit` + `Moshi`) with Picsum Photos fallback.
- **Offline Online-Gallery Cache:** Added `CachedOnlineEntity` / `CachedOnlineDao` in Room (`AppDatabase` v2 with `MIGRATION_1_2`) so previously loaded online categories display cleanly with an offline banner when offline.
- **Recently Viewed Strip:** Added `RecentlyViewedRepository` (capped at the 20 latest entries) displayed as a horizontal strip above Saved Favorites.
- **Local Gallery Sorting:** Added **Newest / Oldest** sort toggle in `LocalGalleryScreen` without re-scanning storage.
- **Full-Screen Preview Enhancements:** Added pinch-to-zoom and double-tap zoom gestures, a **Wallpaper Details** modal sheet (resolution, file size, MIME format, source, attribution link), and **Download Original** saving to `Pictures/Lumina` for online wallpapers.
- **First-Launch Onboarding:** Added a concise Glassmorphism welcome dialog (`hasCompletedOnboarding` persisted in DataStore).
- **Storage & Cache Breakdown:** Settings now breaks down **Thumbnail Cache**, **Blur Cache**, and **Total Cache Usage** with a confirmation `AlertDialog` before clearing caches.

### Changed
- **Adaptive System Bar Contrast:** Switching between **Dark Obsidian**, **Frosted Light**, and **System** dynamically updates status and navigation bar icon contrast.
- **Card Scrim & Haptics:** Strengthened bottom caption scrim contrast (`#CC06080E`) on wallpaper cards and added subtle haptic feedback on favorite toggles, blur presets, and reset actions.
- **Coroutines Cancellation Safety:** Added `ensureActive()` checks in `BlurEngine` and job cancellation in `GalleryViewModel` when switching online search queries or categories rapidly.
- **Dynamic CI Packaging:** Updated `.github/workflows/android-apk-build.yml` to derive `versionName` directly from `app/build.gradle.kts` (`WallpaperApp-v1.1.0.apk`).
- **Version Bump:** Updated `versionCode = 2` and `versionName = "1.1.0"`.

## [1.0] — Initial Baseline

### Added
- **Glassmorphism UI System:** Dark Obsidian (`#090C12`) and Frosted Light themes with translucent `GlassPanel` surfaces, gradient hairline borders, ambient radial backdrop, floating navigation pill bar, and bundled `Space Grotesk` + `Plus Jakarta Sans` fonts.
- **Automatic Local Photo Sync:** `MediaStorePhotoSource` and `LocalSyncRepository` with newest-first sorting, supported format filtering, live `ContentObserver` updates, and scroll-position preservation.
- **Modern Android Permissions:** Support for `READ_MEDIA_IMAGES` (Android 13+), `READ_MEDIA_VISUAL_USER_SELECTED` partial access banner (Android 14+), legacy `READ_EXTERNAL_STORAGE` (API ≤ 32), and Android Photo Picker (`PickMultipleVisualMedia`).
- **Curated Online Gallery:** `OnlineWallpaperRepository` powered by Picsum Photos v2 API (`Retrofit` + `Moshi`) with infinite-scroll pagination and offline retry states.
- **Blur Studio:** Dedicated blur-only editor with `0%–100%` intensity slider, presets (`0%`, `Low`, `Medium`, `High`, `Max`), press-and-hold **Original** comparison, **Reset**, **Apply Blur**, non-destructive **Save Blurred Copy** to `Pictures/Lumina`, and direct wallpaper application.
- **Blur Processing Engine:** Hardware-accelerated GPU `RenderEffect` preview on Android 12+ (`API 31+`) and O(1) Kotlin `StackBlurProcessor` with EXIF orientation handling and memory-bounded decoding.
- **Wallpaper Application & Favorites:** `WallpaperApplier` (`Home`, `Lock`, and `Both` screens via `WallpaperManager`) and local Room-backed favorites database.
- **Settings Screen:** Theme switcher, manual sync trigger, sync status/timestamp, system permission management shortcut, cache usage estimation, and cache clearing.
- **CI/CD & Testing:** GitHub Actions workflow (`.github/workflows/android-apk-build.yml`) with SDK 36.1 validation, Gradle caching, Robolectric unit/UI tests, artifact upload (`Wallpaper-App-APK`), and release asset upload.
