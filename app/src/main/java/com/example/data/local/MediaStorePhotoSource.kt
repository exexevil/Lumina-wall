package com.example.data.local

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.withContext

class MediaStorePhotoSource(private val context: Context) {
  private val contentResolver: ContentResolver = context.contentResolver

  private val supportedMimeTypes =
    setOf(
      "image/jpeg",
      "image/jpg",
      "image/png",
      "image/webp",
      "image/heic",
      "image/heif",
      "image/avif",
    )

  suspend fun queryDevicePhotos(limit: Int = 500): List<WallpaperItem> =
    withContext(Dispatchers.IO) {
      val items = mutableListOf<WallpaperItem>()
      val collection =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
          MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

      val projection =
        mutableListOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.MIME_TYPE,
          )
          .apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
              add(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
              add(MediaStore.Images.Media.IS_PENDING)
            }
          }
          .toTypedArray()

      val selection =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          "${MediaStore.Images.Media.SIZE} > 0 AND ${MediaStore.Images.Media.IS_PENDING} = 0"
        } else {
          "${MediaStore.Images.Media.SIZE} > 0"
        }

      val sortOrder =
        "${MediaStore.Images.Media.DATE_ADDED} DESC, ${MediaStore.Images.Media._ID} DESC"

      runCatching {
        contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
          val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
          val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
          val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
          val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
          val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
          val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
          val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
          val bucketCol =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
              cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            } else {
              -1
            }

          while (cursor.moveToNext() && items.size < limit) {
            val mime = cursor.getString(mimeCol)?.lowercase() ?: ""
            if (mime.isNotEmpty() && mime !in supportedMimeTypes) continue

            val id = cursor.getLong(idCol)
            val contentUri =
              ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
            val name = cursor.getString(nameCol) ?: "Photo $id"
            val width = cursor.getInt(widthCol)
            val height = cursor.getInt(heightCol)
            val dateAdded = cursor.getLong(dateCol)
            val sizeBytes = cursor.getLong(sizeCol)
            val bucket = if (bucketCol >= 0) cursor.getString(bucketCol) ?: "Device" else "Device"

            items.add(
              WallpaperItem(
                id = "local_$id",
                uriString = contentUri.toString(),
                thumbnailUriString = contentUri.toString(),
                title = name.substringBeforeLast('.'),
                subtitle = bucket,
                width = width,
                height = height,
                dateAddedSeconds = dateAdded,
                sizeBytes = sizeBytes,
                mimeType = mime.ifEmpty { "image/jpeg" },
                source = WallpaperSource.LOCAL,
              )
            )
          }
        }
      }
      items
    }

  suspend fun resolvePickedUri(uriString: String): WallpaperItem? =
    withContext(Dispatchers.IO) {
      val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return@withContext null
      var displayName = "Selected Photo"
      var sizeBytes = 0L

      val exists =
        runCatching {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
              if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                if (sizeIdx >= 0) sizeBytes = cursor.getLong(sizeIdx)
                true
              } else {
                false
              }
            } ?: false
          }
          .getOrDefault(false)

      if (!exists) return@withContext null

      WallpaperItem(
        id = "picked_${uriString.hashCode()}",
        uriString = uriString,
        thumbnailUriString = uriString,
        title = displayName.substringBeforeLast('.'),
        subtitle = "Selected",
        sizeBytes = sizeBytes,
        source = WallpaperSource.LOCAL,
      )
    }

  @OptIn(FlowPreview::class)
  fun observeMediaChanges(): Flow<Unit> =
    callbackFlow {
        val observer =
          object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
              trySend(Unit)
            }

            override fun onChange(selfChange: Boolean, uri: Uri?) {
              trySend(Unit)
            }
          }
        contentResolver.registerContentObserver(
          MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
          true,
          observer,
        )
        awaitClose { contentResolver.unregisterContentObserver(observer) }
      }
      .debounce(350L)
}
