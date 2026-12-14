package com.example.core

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object PhotoPermissionHelper {
  fun checkAccessLevel(context: Context): PhotoAccessLevel {
    return when {
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
        val full =
          ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) ==
            PackageManager.PERMISSION_GRANTED
        val partial =
          ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
          ) == PackageManager.PERMISSION_GRANTED
        when {
          full -> PhotoAccessLevel.FULL
          partial -> PhotoAccessLevel.PARTIAL
          else -> PhotoAccessLevel.DENIED
        }
      }
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
        val full =
          ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) ==
            PackageManager.PERMISSION_GRANTED
        if (full) PhotoAccessLevel.FULL else PhotoAccessLevel.DENIED
      }
      else -> {
        val legacy =
          ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE,
          ) == PackageManager.PERMISSION_GRANTED
        if (legacy) PhotoAccessLevel.FULL else PhotoAccessLevel.DENIED
      }
    }
  }

  fun permissionsToRequest(): Array<String> {
    return when {
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
        arrayOf(
          Manifest.permission.READ_MEDIA_IMAGES,
          Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
        )
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
        arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
      else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
  }
}
