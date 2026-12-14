package com.example.ui.blur

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.BlurPreset
import com.example.core.WallpaperTarget
import com.example.ui.components.GlassPanel
import com.example.ui.components.WallpaperTargetSheet
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlurEditorScreen(
  uiState: BlurEditorUiState,
  onBlurChange: (Int) -> Unit,
  onReset: () -> Unit,
  onApplyBlur: () -> Unit,
  onSaveBlurredCopy: () -> Unit,
  onSetWallpaper: (WallpaperTarget) -> Unit,
  onBack: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  var isComparingOriginal by remember { mutableStateOf(false) }
  var showTargetSheet by remember { mutableStateOf(false) }
  var wasApplying by remember { mutableStateOf(false) }

  val effectiveBlurPercent = if (isComparingOriginal) 0 else uiState.blurPercent

  // Dismiss sheet smoothly once applying completes
  LaunchedEffect(uiState.isApplyingWallpaper) {
    if (uiState.isApplyingWallpaper) {
      wasApplying = true
    } else if (wasApplying) {
      wasApplying = false
      showTargetSheet = false
    }
  }

  val gpuBlurModifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && effectiveBlurPercent > 0) {
      val radiusPx = (effectiveBlurPercent / 100f) * 64f
      Modifier.graphicsLayer {
        renderEffect =
          RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
            .asComposeRenderEffect()
      }
    } else {
      Modifier
    }

  Box(modifier = Modifier.fillMaxSize().background(Color(0xFF06080D))) {
    // Live Preview Canvas
    when {
      uiState.isLoadingImage -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      }
      uiState.loadError != null -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = uiState.loadError,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(24.dp),
          )
        }
      }
      else -> {
        val bitmapToDisplay =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S || isComparingOriginal) {
            uiState.baseBitmap
          } else {
            uiState.blurredBitmap ?: uiState.baseBitmap
          }
        if (bitmapToDisplay != null) {
          Image(
            bitmap = bitmapToDisplay.asImageBitmap(),
            contentDescription = uiState.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().then(gpuBlurModifier),
          )
        }
      }
    }

    // Top scrim + glass toolbar
    Box(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .fillMaxWidth()
          .height(130.dp)
          .background(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent))
          )
    )

    Row(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GlassPanel(shape = CircleShape, elevated = true) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag("blur_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.preview_back),
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      GlassPanel(shape = RoundedCornerShape(20.dp), elevated = true) {
        Text(
          text = stringResource(R.string.blur_title),
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
      }

      Spacer(modifier = Modifier.weight(1f))

      // Hold-to-compare Original image pill
      GlassPanel(
        shape = RoundedCornerShape(20.dp),
        elevated = true,
        modifier =
          Modifier.pointerInput(Unit) {
              detectTapGestures(
                onPress = {
                  isComparingOriginal = true
                  tryAwaitRelease()
                  isComparingOriginal = false
                }
              )
            }
            .testTag("blur_compare_original_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Compare,
            contentDescription = stringResource(R.string.blur_hold_compare),
            tint =
              if (isComparingOriginal) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.blur_hold_compare),
            style = MaterialTheme.typography.labelLarge,
            color =
              if (isComparingOriginal) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    // Bottom Dedicated Blur Controls Panel
    GlassPanel(
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
      elevated = true,
      shadowElevation = 24.dp,
      modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.blur_intensity_label),
            style = MaterialTheme.typography.titleMedium,
          )
          GlassPanel(shape = RoundedCornerShape(12.dp)) {
            Text(
              text = "${effectiveBlurPercent}%",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Slider(
          value = uiState.blurPercent.toFloat(),
          onValueChange = { onBlurChange(it.roundToInt()) },
          valueRange = 0f..100f,
          colors =
            SliderDefaults.colors(
              thumbColor = MaterialTheme.colorScheme.primary,
              activeTrackColor = MaterialTheme.colorScheme.primary,
              inactiveTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
            ),
          modifier = Modifier.fillMaxWidth().testTag("blur_intensity_slider"),
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Blur Preset Pills (0%, Low, Medium, High, Max)
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BlurPreset.entries.forEach { preset ->
            val selected =
              when (preset) {
                BlurPreset.NONE -> uiState.blurPercent == 0
                BlurPreset.LOW -> uiState.blurPercent in 1..34
                BlurPreset.MEDIUM -> uiState.blurPercent in 35..62
                BlurPreset.HIGH -> uiState.blurPercent in 63..89
                BlurPreset.MAX -> uiState.blurPercent >= 90
              }
            val label =
              when (preset) {
                BlurPreset.NONE -> stringResource(R.string.blur_preset_none)
                BlurPreset.LOW -> stringResource(R.string.blur_preset_low)
                BlurPreset.MEDIUM -> stringResource(R.string.blur_preset_medium)
                BlurPreset.HIGH -> stringResource(R.string.blur_preset_high)
                BlurPreset.MAX -> stringResource(R.string.blur_preset_max)
              }
            FilterChip(
              selected = selected,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBlurChange(preset.percent)
              },
              label = { Text(label, style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
              modifier = Modifier.testTag("blur_preset_${preset.name.lowercase()}"),
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Row 1: Reset + Apply Blur
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onReset()
            },
            enabled = uiState.blurPercent > 0,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("blur_reset_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.blur_reset))
          }

          OutlinedButton(
            onClick = onApplyBlur,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("blur_apply_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.blur_apply))
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 2: Save Blurred Copy + Set as Wallpaper
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onSaveBlurredCopy,
            enabled = !uiState.isSavingCopy && uiState.baseBitmap != null,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).height(50.dp).testTag("blur_save_copy_button"),
          ) {
            if (uiState.isSavingCopy) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
              Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.blur_save_copy), maxLines = 1)
            }
          }

          Button(
            onClick = { showTargetSheet = true },
            enabled = !uiState.isApplyingWallpaper && uiState.baseBitmap != null,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).height(50.dp).testTag("blur_set_wallpaper_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Wallpaper,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.blur_set_wallpaper), maxLines = 1)
          }
        }
      }
    }
  }

  if (showTargetSheet) {
    WallpaperTargetSheet(
      isApplying = uiState.isApplyingWallpaper,
      onSelectTarget = { target -> onSetWallpaper(target) },
      onDismiss = { showTargetSheet = false },
    )
  }
}
