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
  val favoritedAtMillis: Long = System.currentTimeMillis(),
)
