package com.example.data.db

import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepository(private val favoriteDao: FavoriteDao) {
  val favorites: Flow<List<WallpaperItem>> =
    favoriteDao.observeAllFavorites().map { list -> list.map { it.toDomain() } }

  val favoriteIds: Flow<Set<String>> =
    favoriteDao.observeFavoriteIds().map { ids -> ids.toSet() }

  suspend fun toggleFavorite(item: WallpaperItem): Boolean {
    val exists = favoriteDao.isFavorite(item.id)
    if (exists) {
      favoriteDao.deleteById(item.id)
      return false
    } else {
      favoriteDao.upsert(item.toEntity())
      return true
    }
  }

  suspend fun removeFavorite(id: String) {
    favoriteDao.deleteById(id)
  }

  private fun FavoriteEntity.toDomain(): WallpaperItem =
    WallpaperItem(
      id = id,
      uriString = uriString,
      thumbnailUriString = thumbnailUriString,
      title = title,
      subtitle = subtitle,
      width = width,
      height = height,
      source =
        runCatching { WallpaperSource.valueOf(source) }.getOrDefault(WallpaperSource.LOCAL),
      attributionUrl = attributionUrl,
    )

  private fun WallpaperItem.toEntity(): FavoriteEntity =
    FavoriteEntity(
      id = id,
      uriString = uriString,
      thumbnailUriString = thumbnailUriString,
      title = title,
      subtitle = subtitle,
      width = width,
      height = height,
      source = source.name,
      attributionUrl = attributionUrl,
    )
}

class RecentlyViewedRepository(private val dao: RecentlyViewedDao) {
  val recentlyViewed: Flow<List<WallpaperItem>> =
    dao.observeRecent().map { list ->
      list.map { e ->
        WallpaperItem(
          id = e.id,
          uriString = e.uriString,
          thumbnailUriString = e.thumbnailUriString,
          title = e.title,
          subtitle = e.subtitle,
          width = e.width,
          height = e.height,
          sizeBytes = e.sizeBytes,
          mimeType = e.mimeType,
          source =
            runCatching { WallpaperSource.valueOf(e.source) }.getOrDefault(WallpaperSource.LOCAL),
          attributionUrl = e.attributionUrl,
        )
      }
    }

  suspend fun recordViewed(item: WallpaperItem) {
    dao.upsert(
      RecentlyViewedEntity(
        id = item.id,
        uriString = item.uriString,
        thumbnailUriString = item.thumbnailUriString,
        title = item.title,
        subtitle = item.subtitle,
        width = item.width,
        height = item.height,
        sizeBytes = item.sizeBytes,
        mimeType = item.mimeType,
        source = item.source.name,
        attributionUrl = item.attributionUrl,
      )
    )
    dao.trimToLimit()
  }
}
