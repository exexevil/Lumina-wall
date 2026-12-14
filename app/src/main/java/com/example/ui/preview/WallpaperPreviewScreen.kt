package com.example.ui.preview

import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.R
import com.example.blur.BlurEngine
import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
import com.example.core.WallpaperTarget
import com.example.ui.components.GlassPanel
import com.example.ui.components.WallpaperDetailsSheet
import com.example.ui.components.WallpaperTargetSheet
import com.example.ui.theme.RoseFavorite

@Composable
fun WallpaperPreviewScreen(
  item: WallpaperItem,
  blurPercent: Int,
  isFavorite: Boolean,
  isApplyingWallpaper: Boolean,
  isDownloading: Boolean,
  blurEngine: BlurEngine,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onDownload: () -> Unit,
  onOpenBlurStudio: () -> Unit,
  onApplyWallpaper: (WallpaperTarget) -> Unit,
) {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  var showTargetSheet by remember { mutableStateOf(false) }
  var showDetailsSheet by remember { mutableStateOf(false) }
  var wasApplying by remember { mutableStateOf(false) }
  var showChrome by remember { mutableStateOf(true) }
  var fallbackBlurredBitmap by remember { mutableStateOf<Bitmap?>(null) }

  var zoomScale by remember { mutableFloatStateOf(1f) }
  var panOffset by remember { mutableStateOf(Offset.Zero) }

  LaunchedEffect(isApplyingWallpaper) {
    if (isApplyingWallpaper) {
      wasApplying = true
    } else if (wasApplying) {
      wasApplying = false
      showTargetSheet = false
    }
  }

  // On API < 31, compute a blurred preview bitmap via StackBlur if blurPercent > 0
  LaunchedEffect(item.uriString, blurPercent) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && blurPercent > 0) {
      val base = blurEngine.loadPreviewBaseBitmap(item.uriString).getOrNull()
      if (base != null) {
        fallbackBlurredBitmap = blurEngine.renderBlurredPreview(base, blurPercent)
      }
    } else {
      fallbackBlurredBitmap = null
    }
  }

  val blurModifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPercent > 0) {
      val radiusPx = (blurPercent / 100f) * 64f
      Modifier.graphicsLayer {
        renderEffect =
          RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
            .asComposeRenderEffect()
      }
    } else {
      Modifier
    }

  val zoomModifier =
    Modifier.graphicsLayer {
      scaleX = zoomScale
      scaleY = zoomScale
      translationX = panOffset.x
      translationY = panOffset.y
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF06080D))
        .pointerInput(Unit) {
          detectTapGestures(
            onTap = { showChrome = !showChrome },
            onDoubleTap = {
              if (zoomScale > 1.05f) {
                zoomScale = 1f
                panOffset = Offset.Zero
              } else {
                zoomScale = 2.2f
              }
            },
          )
        }
        .pointerInput(Unit) {
          detectTransformGestures { _, pan, zoom, _ ->
            val nextScale = (zoomScale * zoom).coerceIn(1f, 3.5f)
            zoomScale = nextScale
            panOffset =
              if (nextScale <= 1.01f) {
                Offset.Zero
              } else {
                panOffset + pan
              }
          }
        }
  ) {
    val fallback = fallbackBlurredBitmap
    if (fallback != null && Build.VERSION.SDK_INT < Build.VERSION_CODES.S && blurPercent > 0) {
      Image(
        bitmap = fallback.asImageBitmap(),
        contentDescription = item.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().then(zoomModifier),
      )
    } else {
      val request =
        remember(item.uriString) {
          ImageRequest.Builder(context)
            .data(item.uriString)
            .crossfade(220)
            .build()
        }
      SubcomposeAsyncImage(
        model = request,
        contentDescription = item.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().then(zoomModifier).then(blurModifier),
      ) {
        when (painter.state) {
          is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
          is AsyncImagePainter.State.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.BrokenImage,
                  contentDescription = null,
                  tint = Color.White.copy(alpha = 0.6f),
                  modifier = Modifier.size(48.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = stringResource(R.string.preview_load_error),
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White.copy(alpha = 0.8f),
                )
              }
            }
          }
          else -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          }
        }
      }
    }

    // Subtle top & bottom gradient scrims for glass controls legibility
    Box(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .fillMaxWidth()
          .height(140.dp)
          .background(
            Brush.verticalGradient(
              listOf(Color.Black.copy(alpha = 0.58f), Color.Transparent)
            )
          )
    )
    Box(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .height(210.dp)
          .background(
            Brush.verticalGradient(
              listOf(Color.Transparent, Color.Black.copy(alpha = 0.74f))
            )
          )
    )

    // Floating Top Glass Controls
    AnimatedVisibility(
      visible = showChrome,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter),
    ) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GlassPanel(shape = CircleShape, elevated = true) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp).testTag("preview_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.preview_back),
            )
          }
        }

        Spacer(modifier = Modifier.width(10.dp))

        GlassPanel(
          shape = RoundedCornerShape(20.dp),
          elevated = true,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
              text = item.title,
              style = MaterialTheme.typography.titleSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val meta =
              buildString {
                if (item.width > 0 && item.height > 0) {
                  append("${item.width} × ${item.height}")
                } else if (item.subtitle.isNotBlank()) {
                  append(item.subtitle)
                }
                if (blurPercent > 0) {
                  if (isNotEmpty()) append(" • ")
                  append("Blur $blurPercent%")
                }
              }
            if (meta.isNotEmpty()) {
              Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        GlassPanel(shape = CircleShape, elevated = true) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.source == WallpaperSource.ONLINE) {
              IconButton(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onDownload()
                },
                enabled = !isDownloading,
                modifier = Modifier.size(48.dp).testTag("preview_download_button"),
              ) {
                if (isDownloading) {
                  CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = stringResource(R.string.preview_download),
                  )
                }
              }
            }

            IconButton(
              onClick = { showDetailsSheet = true },
              modifier = Modifier.size(48.dp).testTag("preview_details_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = stringResource(R.string.preview_details),
              )
            }

            IconButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleFavorite()
              },
              modifier = Modifier.size(48.dp).testTag("preview_favorite_button"),
            ) {
              Icon(
                imageVector =
                  if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription =
                  stringResource(
                    if (isFavorite) R.string.preview_favorite_remove
                    else R.string.preview_favorite_add
                  ),
                tint = if (isFavorite) RoseFavorite else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    // Floating Bottom Action Dock
    AnimatedVisibility(
      visible = showChrome,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      GlassPanel(
        shape = RoundedCornerShape(28.dp),
        elevated = true,
        shadowElevation = 18.dp,
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onOpenBlurStudio,
            shape = RoundedCornerShape(18.dp),
            modifier =
              Modifier.weight(1f)
                .height(52.dp)
                .testTag("preview_blur_studio_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.BlurOn,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.preview_blur_action),
              style = MaterialTheme.typography.labelLarge,
            )
          }

          Button(
            onClick = { showTargetSheet = true },
            shape = RoundedCornerShape(18.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier =
              Modifier.weight(1.2f)
                .height(52.dp)
                .testTag("preview_set_wallpaper_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Wallpaper,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.preview_set_wallpaper),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }

  if (showDetailsSheet) {
    WallpaperDetailsSheet(item = item, onDismiss = { showDetailsSheet = false })
  }

  if (showTargetSheet) {
    WallpaperTargetSheet(
      isApplying = isApplyingWallpaper,
      onSelectTarget = { target -> onApplyWallpaper(target) },
      onDismiss = { showTargetSheet = false },
    )
  }
}
