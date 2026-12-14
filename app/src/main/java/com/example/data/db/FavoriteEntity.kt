package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
  @PrimaryKey val id: String,
  val uriString: String,
  val thumbnailUriString: String,
  val title: String,
  val subtitle: String,
  val width: Int,
  val height: Int,
  val source: String,
  val attributionUrl: String = "",
  val favoritedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cached_online")
data class CachedOnlineEntity(
  @PrimaryKey val id: String,
  val categoryKey: String,
  val uriString: String,
  val thumbnailUriString: String,
  val title: String,
  val subtitle: String,
  val width: Int,
  val height: Int,
  val sizeBytes: Long,
  val mimeType: String,
  val attributionUrl: String,
  val cachedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
  @PrimaryKey val id: String,
  val uriString: String,
  val thumbnailUriString: String,
  val title: String,
  val subtitle: String,
  val width: Int,
  val height: Int,
  val sizeBytes: Long,
  val mimeType: String,
  val source: String,
  val attributionUrl: String,
  val viewedAtMillis: Long = System.currentTimeMillis(),
)
