# Architecture Overview

Lumina is structured as a modular single-activity Jetpack Compose Android application following **MVVM + Repository** principles with unidirectional state flow (`StateFlow`).

## Module & Package Layout

| Package | Responsibility | Key Classes |
| :--- | :--- | :--- |
| `com.example` | Application DI container, navigation shell, edge-to-edge host | `LuminaApplication`, `AppContainer`, `MainActivity` |
| `com.example.core` | Domain models, enums, Android 13/14+ permission inspection | `WallpaperItem`, `WallpaperTarget`, `OnlineCategory`, `LocalSortOrder`, `ThemeMode`, `BlurPreset`, `PhotoPermissionHelper` |
| `com.example.data.local` | On-device `MediaStore` querying and reactive `ContentObserver` sync | `MediaStorePhotoSource`, `LocalSyncRepository`, `LocalSyncState` |
| `com.example.data.remote` | Searchable & categorized online wallpapers with Room cache fallback | `WallhavenApi`, `PicsumApi`, `OnlineWallpaperRepository`, `OnlineFetchResult` |
| `com.example.data.db` | Local Room database (`version = 2`) for favorites, recently viewed, and online cache | `AppDatabase`, `MIGRATION_1_2`, `FavoriteDao`, `CachedOnlineDao`, `RecentlyViewedDao`, `FavoritesRepository`, `RecentlyViewedRepository` |
| `com.example.data.prefs` | DataStore Preferences for theme mode, sort order, onboarding, sync timestamps, and picked URIs | `SettingsRepository`, `UserSettings` |
| `com.example.blur` | Memory-bounded blur engine, cache metrics, and MediaStore JPEG exporter/downloader | `BlurEngine`, `CacheStats`, `StackBlurProcessor` |
| `com.example.wallpaper` | System wallpaper integration and resolution fitting | `WallpaperApplier` |
| `com.example.ui.*` | Compose screens, ViewModels, and Glassmorphism UI components | `GlassComponents`, `GalleryViewModel`, `BlurEditorViewModel`, `SettingsViewModel` |

## Data Flows

### 1. Automatic Local Photo Synchronization
1. `LocalSyncRepository.syncNow()` inspects `PhotoPermissionHelper.checkAccessLevel(context)` (`FULL`, `PARTIAL`, or `DENIED`).
2. `MediaStorePhotoSource.queryDevicePhotos()` queries `MediaStore.Images.Media` sorted by `DATE_ADDED DESC, _ID DESC`, filtering supported image MIME types (`jpeg`, `png`, `webp`, `heic`, `heif`, `avif`) and skipping zero-byte or pending entries.
3. Any manually chosen Android Photo Picker URIs (`pickedPhotoUris` in DataStore) are resolved, verified for existence, and merged without duplicates.
4. `LocalSyncRepository.setSortOrder(LocalSortOrder)` switches between **Newest** and **Oldest** in memory without redundant disk scans.
5. `MediaStorePhotoSource.observeMediaChanges()` registers a `ContentObserver` on `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` debounced by `350ms` to trigger automatic incremental updates while preserving `LazyGridState` scroll positions.

### 2. Searchable Online Gallery & Offline Cache
1. `OnlineWallpaperRepository` queries the public Wallhaven v1 SFW search endpoint (`categories=100`, `purity=100`) using keyword and category filters (`OnlineCategory`), falling back to Picsum Photos v2 for general browsing if needed.
2. When page 1 succeeds, results are stored in `CachedOnlineDao` (`cached_online` table) keyed by category/query.
3. If the network is unavailable during a page-1 load, `OnlineWallpaperRepository` serves the cached Room entries with `isFromCache = true` so users see an informative offline banner instead of a blank error screen.

### 3. High-Performance Blur Pipeline & Downloads
- **Live Preview (API 31+):** `BlurEditorScreen` and `WallpaperPreviewScreen` apply hardware-accelerated `android.graphics.RenderEffect.createBlurEffect` via Compose `Modifier.graphicsLayer`, allowing 60 FPS slider scrubbing without bitmap reallocation.
- **Live Preview Fallback (API 24–30):** `BlurEditorViewModel` debounces (`28ms`) blur updates over a cached `720px` downscaled bitmap using `StackBlurProcessor`.
- **Export, Download & Wallpaper Rendering:** `BlurEngine` decodes with `inSampleSize` + EXIF orientation correction up to `2160px` max edge (`3840px` for original online downloads), checks `ensureActive()` during background work, scales the StackBlur radius proportionally to match the preview, and writes a separate JPEG (`quality = 95`) under `Pictures/Lumina` via scoped `MediaStore` (API 29+) or `Environment.DIRECTORY_PICTURES` + `MediaScannerConnection` (API 24–28).

### 4. Caching & Memory Management
- **Coil ImageLoader (`LuminaApplication`):** Configured with a `22%` memory cache and a `128 MB` disk cache (`cacheDir/lumina_image_cache`).
- **BlurEngine Preview Cache:** Uses a `16 MB` `LruCache<String, Bitmap>` for downscaled preview base bitmaps so dragging the blur slider never re-decodes the original file.
- **Settings Cache Control:** `SettingsViewModel` exposes `CacheStats` (`thumbnailCacheBytes`, `blurCacheBytes`, `totalBytes`) and clears caches only after explicit confirmation in `SettingsScreen`.
