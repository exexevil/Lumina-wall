package com.example.blur

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.LruCache
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

data class CacheStats(
  val thumbnailCacheBytes: Long = 0L,
  val blurCacheBytes: Long = 0L,
) {
  val totalBytes: Long
    get() = thumbnailCacheBytes + blurCacheBytes
}

class BlurEngine(private val context: Context) {
  // 16 MB in-memory LRU cache for downscaled preview source bitmaps
  private val previewBaseCache =
    object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
      override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }

  suspend fun loadPreviewBaseBitmap(uriString: String, maxEdgePx: Int = 720): Result<Bitmap> =
    withContext(Dispatchers.IO) {
      runCatching {
        val cacheKey = "${uriString}_$maxEdgePx"
        previewBaseCache.get(cacheKey)?.let { cached ->
          if (!cached.isRecycled) return@runCatching cached
        }
        ensureActive()
        val decoded =
          decodeScaledBitmap(uriString, maxEdgePx)
            ?: throw IllegalStateException("Unable to decode image")
        previewBaseCache.put(cacheKey, decoded)
        decoded
      }
    }

  suspend fun renderBlurredPreview(
    baseBitmap: Bitmap,
    blurPercent: Int,
  ): Bitmap =
    withContext(Dispatchers.Default) {
      ensureActive()
      val clamped = blurPercent.coerceIn(0, 100)
      if (clamped == 0) {
        return@withContext baseBitmap
      }
      val radius = ((clamped / 100f) * 34f).roundToInt().coerceAtLeast(1)
      StackBlurProcessor.blur(baseBitmap, radius)
    }

  suspend fun renderWallpaperBitmap(uriString: String, blurPercent: Int): Result<Bitmap> =
    withContext(Dispatchers.IO) {
      runCatching {
        ensureActive()
        val source =
          decodeScaledBitmap(uriString, maxEdgePx = 2160)
            ?: throw IllegalStateException("Unable to decode high-resolution image")
        val clamped = blurPercent.coerceIn(0, 100)
        if (clamped == 0) return@runCatching source
        val maxDim = maxOf(source.width, source.height).toFloat()
        val scaleFactor = (maxDim / 720f).coerceIn(1f, 3f)
        val radius = ((clamped / 100f) * 34f * scaleFactor).roundToInt().coerceIn(1, 110)
        ensureActive()
        StackBlurProcessor.blur(source, radius)
      }
    }

  suspend fun saveBlurredCopy(uriString: String, blurPercent: Int): Result<Uri> =
    withContext(Dispatchers.IO) {
      runCatching {
        val outputBitmap = renderWallpaperBitmap(uriString, blurPercent).getOrThrow()
        val fileName = "Lumina_Blur_${blurPercent}_${System.currentTimeMillis()}.jpg"
        writeBitmapToPictures(outputBitmap, fileName)
      }
    }

  suspend fun downloadOriginalWallpaper(uriString: String, title: String): Result<Uri> =
    withContext(Dispatchers.IO) {
      runCatching {
        val bitmap =
          decodeScaledBitmap(uriString, maxEdgePx = 3840)
            ?: throw IllegalStateException("Unable to download wallpaper")
        val safeTitle =
          title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "Wallpaper" }
        val fileName = "Lumina_${safeTitle}_${System.currentTimeMillis()}.jpg"
        writeBitmapToPictures(bitmap, fileName)
      }
    }

  private fun writeBitmapToPictures(outputBitmap: Bitmap, fileName: String): Uri {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val values =
        ContentValues().apply {
          put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
          put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
          put(
            MediaStore.Images.Media.RELATIVE_PATH,
            "${Environment.DIRECTORY_PICTURES}/Lumina",
          )
          put(MediaStore.Images.Media.IS_PENDING, 1)
        }
      val resolver = context.contentResolver
      val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
      val itemUri =
        resolver.insert(collection, values)
          ?: throw IllegalStateException("MediaStore failed to allocate output file")
      try {
        resolver.openOutputStream(itemUri)?.use { out ->
          if (!outputBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) {
            throw IllegalStateException("Failed to compress JPEG image")
          }
        } ?: throw IllegalStateException("Failed to open output stream")

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(itemUri, values, null, null)
        return itemUri
      } catch (t: Throwable) {
        resolver.delete(itemUri, null, null)
        throw t
      }
    } else {
      @Suppress("DEPRECATION")
      val picturesDir =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
      val luminaDir = File(picturesDir, "Lumina").apply { mkdirs() }
      val file = File(luminaDir, fileName)
      FileOutputStream(file).use { out ->
        if (!outputBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) {
          throw IllegalStateException("Failed to compress JPEG image")
        }
      }
      MediaScannerConnection.scanFile(
        context,
        arrayOf(file.absolutePath),
        arrayOf("image/jpeg"),
        null,
      )
      return Uri.fromFile(file)
    }
  }

  suspend fun clearCaches() =
    withContext(Dispatchers.IO) {
      previewBaseCache.evictAll()
      runCatching {
        context.imageLoader.memoryCache?.clear()
        context.imageLoader.diskCache?.clear()
      }
    }

  suspend fun getCacheStats(): CacheStats =
    withContext(Dispatchers.IO) {
      val blurCacheBytes = previewBaseCache.size().toLong()
      val coilDiskBytes = runCatching { context.imageLoader.diskCache?.size ?: 0L }.getOrDefault(0L)
      val coilMemBytes =
        runCatching { context.imageLoader.memoryCache?.size?.toLong() ?: 0L }.getOrDefault(0L)
      CacheStats(
        thumbnailCacheBytes = coilDiskBytes + coilMemBytes,
        blurCacheBytes = blurCacheBytes,
      )
    }

  private suspend fun decodeScaledBitmap(uriString: String, maxEdgePx: Int): Bitmap? {
    if (uriString.startsWith("http://") || uriString.startsWith("https://")) {
      val request =
        ImageRequest.Builder(context)
          .data(uriString)
          .size(maxEdgePx)
          .allowHardware(false)
          .build()
      val result = context.imageLoader.execute(request)
      if (result is SuccessResult) {
        val drawable = result.drawable
        if (drawable is android.graphics.drawable.BitmapDrawable) {
          return drawable.bitmap.copy(Bitmap.Config.ARGB_8888, false)
        }
      }
      return null
    }

    val uri = Uri.parse(uriString)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    openUriStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
      return null
    }

    var sampleSize = 1
    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
    while (maxDim / sampleSize > maxEdgePx * 2) {
      sampleSize *= 2
    }

    val decodeOpts =
      BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }

    val rawBitmap =
      openUriStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) } ?: return null

    val rotated = applyExifOrientation(uri, rawBitmap)
    val currentMax = maxOf(rotated.width, rotated.height)
    return if (currentMax > maxEdgePx) {
      val ratio = maxEdgePx.toFloat() / currentMax.toFloat()
      val targetW = (rotated.width * ratio).roundToInt().coerceAtLeast(1)
      val targetH = (rotated.height * ratio).roundToInt().coerceAtLeast(1)
      val scaled = Bitmap.createScaledBitmap(rotated, targetW, targetH, true)
      if (scaled !== rotated) rotated.recycle()
      scaled
    } else {
      rotated
    }
  }

  private fun applyExifOrientation(uri: Uri, bitmap: Bitmap): Bitmap {
    val orientation =
      runCatching {
          openUriStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
              ExifInterface.TAG_ORIENTATION,
              ExifInterface.ORIENTATION_NORMAL,
            )
          } ?: ExifInterface.ORIENTATION_NORMAL
        }
        .getOrDefault(ExifInterface.ORIENTATION_NORMAL)

    val matrix = Matrix()
    when (orientation) {
      ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
      ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
      ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
      ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
      ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
      else -> return bitmap
    }

    return runCatching {
        val transformed =
          Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (transformed !== bitmap) bitmap.recycle()
        transformed
      }
      .getOrDefault(bitmap)
  }

  private fun openUriStream(uri: Uri): InputStream? {
    return runCatching { context.contentResolver.openInputStream(uri) }.getOrNull()
  }
}
