# Changelog

All notable changes to **Lumina** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.0] — Unreleased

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
