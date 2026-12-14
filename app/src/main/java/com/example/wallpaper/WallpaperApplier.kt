package com.example.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import com.example.blur.BlurEngine
import com.example.core.WallpaperTarget
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WallpaperApplier(
  private val context: Context,
  private val blurEngine: BlurEngine,
) {
  suspend fun applyWallpaper(
    uriString: String,
    blurPercent: Int,
    target: WallpaperTarget,
  ): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val manager = WallpaperManager.getInstance(context)
        if (!manager.isWallpaperSupported) {
          throw IllegalStateException("Wallpapers are not supported on this device")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !manager.isSetWallpaperAllowed) {
          throw IllegalStateException("Wallpaper changes are restricted by system policy")
        }

        val rendered = blurEngine.renderWallpaperBitmap(uriString, blurPercent).getOrThrow()
        val prepared = fitForWallpaper(rendered, manager)

        val flag =
          when (target) {
            WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
            WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
            WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
          }

        manager.setBitmap(prepared, null, true, flag)
        Unit
      }
    }

  private fun fitForWallpaper(bitmap: Bitmap, manager: WallpaperManager): Bitmap {
    val desiredW = manager.desiredMinimumWidth.takeIf { it > 0 } ?: 1080
    val desiredH = manager.desiredMinimumHeight.takeIf { it > 0 } ?: 2400
    val maxAllowedEdge = maxOf(desiredW, desiredH, 2160)

    val maxDim = maxOf(bitmap.width, bitmap.height)
    if (maxDim <= maxAllowedEdge) return bitmap

    val scale = maxAllowedEdge.toFloat() / maxDim.toFloat()
    val targetW = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
    val targetH = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }
}
