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
    )
}
