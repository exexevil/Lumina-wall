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

enum class LocalSortOrder {
  NEWEST,
  OLDEST,
}

enum class OnlineCategory(val label: String, val query: String) {
  ALL("All", ""),
  NATURE("Nature", "nature"),
  MOUNTAINS("Mountains", "mountains"),
  LANDSCAPES("Landscapes", "landscape"),
  ARCHITECTURE("Architecture", "architecture"),
  ABSTRACT("Abstract", "abstract"),
  MINIMAL("Minimal", "minimalist"),
  SPACE("Space", "space galaxy"),
  TECHNOLOGY("Technology", "technology cyber"),
  PHOTOGRAPHY("Photography", "photography"),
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
  val attributionUrl: String = "",
)

enum class BlurPreset(val percent: Int, val labelResKey: String) {
  NONE(0, "0%"),
  LOW(22, "Low"),
  MEDIUM(48, "Medium"),
  HIGH(75, "High"),
  MAX(100, "Max"),
}
