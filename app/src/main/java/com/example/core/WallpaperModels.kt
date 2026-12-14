package com.example.core

import androidx.compose.runtime.Immutable

enum class WallpaperSource {
  LOCAL,
  ONLINE,
}

enum class WallpaperTarget {
  HOME,
  LOCK,
  BOTH,
}

enum class ThemeMode {
  DARK,
  LIGHT,
  SYSTEM,
}

enum class PhotoAccessLevel {
  FULL,
  PARTIAL,
  DENIED,
}

@Immutable
data class WallpaperItem(
  val id: String,
  val uriString: String,
  val thumbnailUriString: String = uriString,
  val title: String,
  val subtitle: String = "",
  val width: Int = 0,
  val height: Int = 0,
  val dateAddedSeconds: Long = 0L,
  val sizeBytes: Long = 0L,
  val mimeType: String = "image/jpeg",
  val source: WallpaperSource,
)

enum class BlurPreset(val percent: Int, val labelResKey: String) {
  NONE(0, "0%"),
  LOW(22, "Low"),
  MEDIUM(48, "Medium"),
  HIGH(75, "High"),
  MAX(100, "Max"),
}
