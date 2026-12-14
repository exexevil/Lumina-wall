package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.blur.BlurEngine
import com.example.data.db.AppDatabase
import com.example.data.db.FavoritesRepository
import com.example.data.db.RecentlyViewedRepository
import com.example.data.local.LocalSyncRepository
import com.example.data.local.MediaStorePhotoSource
import com.example.data.prefs.SettingsRepository
import com.example.data.remote.OnlineWallpaperRepository
import com.example.wallpaper.WallpaperApplier

class AppContainer(application: Application) {
  private val database by lazy { AppDatabase.getInstance(application) }
  val settingsRepository by lazy { SettingsRepository(application) }
  val favoritesRepository by lazy { FavoritesRepository(database.favoriteDao()) }
  val recentlyViewedRepository by lazy { RecentlyViewedRepository(database.recentlyViewedDao()) }
  private val mediaStorePhotoSource by lazy { MediaStorePhotoSource(application) }
  val localSyncRepository by lazy {
    LocalSyncRepository(application, mediaStorePhotoSource, settingsRepository)
  }
  val onlineWallpaperRepository by lazy { OnlineWallpaperRepository(database.cachedOnlineDao()) }
  val blurEngine by lazy { BlurEngine(application) }
  val wallpaperApplier by lazy { WallpaperApplier(application, blurEngine) }
}

class LuminaApplication : Application(), ImageLoaderFactory {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }

  override fun newImageLoader(): ImageLoader {
    return ImageLoader.Builder(this)
      .memoryCache {
        MemoryCache.Builder(this)
          .maxSizePercent(0.22)
          .build()
      }
      .diskCache {
        DiskCache.Builder()
          .directory(cacheDir.resolve("lumina_image_cache"))
          .maxSizeBytes(128L * 1024L * 1024L)
          .build()
      }
      .crossfade(220)
      .build()
  }
}
