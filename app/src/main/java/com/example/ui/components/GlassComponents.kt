package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.R
import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
import com.example.core.WallpaperTarget
import com.example.ui.theme.IceCyan
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.RoseFavorite
import com.example.ui.theme.SoftPeriwinkle

@Composable
fun LuminaAmbientBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val tokens = LocalGlassTokens.current
  val baseColor = tokens.backdrop
  val topGlow =
    if (tokens.isDark) IceCyan.copy(alpha = 0.09f) else IceCyan.copy(alpha = 0.16f)
  val bottomGlow =
    if (tokens.isDark) SoftPeriwinkle.copy(alpha = 0.08f) else SoftPeriwinkle.copy(alpha = 0.15f)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(baseColor)
        .drawBehind {
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(topGlow, Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.08f),
                radius = size.width * 0.85f,
              ),
            radius = size.width * 0.85f,
            center = Offset(size.width * 0.12f, size.height * 0.08f),
          )
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(bottomGlow, Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.82f),
                radius = size.width * 0.9f,
              ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 0.92f, size.height * 0.82f),
          )
        },
    content = content,
  )
}

@Composable
fun GlassPanel(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  elevated: Boolean = false,
  shadowElevation: Dp = 8.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val tokens = LocalGlassTokens.current
  val fill = if (elevated) tokens.glassElevated else tokens.glassSurface
  val borderBrush =
    Brush.verticalGradient(colors = listOf(tokens.borderTop, tokens.borderBottom))

  Box(
    modifier =
      modifier
        .shadow(
          elevation = shadowElevation,
          shape = shape,
          ambientColor = Color.Black.copy(alpha = if (tokens.isDark) 0.35f else 0.12f),
          spotColor = Color.Black.copy(alpha = if (tokens.isDark) 0.35f else 0.12f),
        )
        .clip(shape)
        .background(fill)
        .border(width = 1.dp, brush = borderBrush, shape = shape),
    content = content,
  )
}

enum class MainTab(
  val route: String,
  val labelRes: Int,
  val activeIcon: ImageVector,
  val inactiveIcon: ImageVector,
  val testTag: String,
) {
  ONLINE(
    route = "online",
    labelRes = R.string.nav_online,
    activeIcon = Icons.Rounded.Explore,
    inactiveIcon = Icons.Outlined.Explore,
    testTag = "nav_tab_online",
  ),
  LOCAL(
    route = "local",
    labelRes = R.string.nav_local,
    activeIcon = Icons.Rounded.PhotoLibrary,
    inactiveIcon = Icons.Outlined.PhotoLibrary,
    testTag = "nav_tab_local",
  ),
  FAVORITE(
    route = "favorite",
    labelRes = R.string.nav_favorite,
    activeIcon = Icons.Rounded.Favorite,
    inactiveIcon = Icons.Outlined.FavoriteBorder,
    testTag = "nav_tab_favorite",
  ),
  SETTINGS(
    route = "settings",
    labelRes = R.string.nav_settings,
    activeIcon = Icons.Rounded.Settings,
    inactiveIcon = Icons.Outlined.Settings,
    testTag = "nav_tab_settings",
  ),
}

@Composable
fun GlassBottomNavBar(
  currentTab: MainTab,
  onSelectTab: (MainTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalGlassTokens.current

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    GlassPanel(
      shape = RoundedCornerShape(30.dp),
      elevated = true,
      shadowElevation = 18.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MainTab.entries.forEach { tab ->
          val selected = tab == currentTab
          val pillColor by
            animateColorAsState(
              targetValue = if (selected) tokens.navPill else Color.Transparent,
              animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
              label = "nav_pill",
            )
          val contentColor by
            animateColorAsState(
              targetValue =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              label = "nav_color",
            )

          Box(
            modifier =
              Modifier.weight(1f)
                .height(50.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(pillColor)
                .clickable { onSelectTab(tab) }
                .testTag(tab.testTag),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                contentDescription = stringResource(tab.labelRes),
                tint = contentColor,
                modifier = Modifier.size(21.dp),
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(tab.labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WallpaperGridCard(
  item: WallpaperItem,
  isFavorite: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalGlassTokens.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.965f else 1f,
      animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
      label = "card_scale",
    )

  val shape = RoundedCornerShape(22.dp)
  val borderBrush =
    Brush.verticalGradient(colors = listOf(tokens.borderTop, tokens.borderBottom))

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(0.66f)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .shadow(10.dp, shape, ambientColor = Color.Black.copy(alpha = 0.3f))
        .clip(shape)
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
          onLongClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongClick()
          },
        )
        .testTag("wallpaper_card_${item.id}")
  ) {
    val context = LocalContext.current
    val imageRequest =
      remember(item.thumbnailUriString) {
        ImageRequest.Builder(context)
          .data(item.thumbnailUriString)
          .crossfade(200)
          .build()
      }

    SubcomposeAsyncImage(
      model = imageRequest,
      contentDescription = item.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    ) {
      when (painter.state) {
        is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
        is AsyncImagePainter.State.Error -> {
          Box(
            modifier =
              Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Wallpaper,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
              modifier = Modifier.size(32.dp),
            )
          }
        }
        else -> {
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
          )
        }
      }
    }

    // Bottom scrim for crisp white caption contrast regardless of theme
    Box(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .height(78.dp)
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Transparent, Color(0xCC06080E))
            )
          )
    )

    // Favorite glass pill button (48dp touch target)
    IconButton(
      onClick = {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onToggleFavorite()
      },
      modifier =
        Modifier.align(Alignment.TopEnd)
          .padding(6.dp)
          .size(48.dp)
          .testTag("favorite_toggle_${item.id}"),
    ) {
      Box(
        modifier =
          Modifier.size(34.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription =
            stringResource(
              if (isFavorite) R.string.preview_favorite_remove else R.string.preview_favorite_add
            ),
          tint = if (isFavorite) RoseFavorite else Color.White,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    // Subtle caption inside dark bottom scrim
    Column(
      modifier =
        Modifier.align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
      if (item.subtitle.isNotBlank()) {
        Text(
          text =
            if (item.source == WallpaperSource.ONLINE) {
              stringResource(R.string.online_photo_by, item.subtitle)
            } else {
              item.subtitle
            },
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.92f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperTargetSheet(
  isApplying: Boolean,
  onSelectTarget: (WallpaperTarget) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = { if (!isApplying) onDismiss() },
    sheetState = sheetState,
    containerColor = LocalGlassTokens.current.glassElevated,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp)
    ) {
      Text(
        text = stringResource(R.string.wallpaper_target_title),
        style = MaterialTheme.typography.headlineSmall,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.wallpaper_target_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(20.dp))

      if (isApplying) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
          Spacer(modifier = Modifier.width(14.dp))
          Text(
            text = stringResource(R.string.wallpaper_applying),
            style = MaterialTheme.typography.titleMedium,
          )
        }
      } else {
        SheetActionRow(
          icon = Icons.Rounded.Home,
          title = stringResource(R.string.wallpaper_target_home),
          testTag = "target_home_button",
          onClick = { onSelectTarget(WallpaperTarget.HOME) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        SheetActionRow(
          icon = Icons.Rounded.Lock,
          title = stringResource(R.string.wallpaper_target_lock),
          testTag = "target_lock_button",
          onClick = { onSelectTarget(WallpaperTarget.LOCK) },
        )
        Spacer(modifier = Modifier.height(10.dp))
        SheetActionRow(
          icon = Icons.Rounded.Smartphone,
          title = stringResource(R.string.wallpaper_target_both),
          testTag = "target_both_button",
          onClick = { onSelectTarget(WallpaperTarget.BOTH) },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoActionsSheet(
  item: WallpaperItem,
  isFavorite: Boolean,
  onPreview: () -> Unit,
  onCustomizeBlur: () -> Unit,
  onShowDetails: () -> Unit,
  onDownload: (() -> Unit)? = null,
  onToggleFavorite: () -> Unit,
  onSetWallpaper: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = LocalGlassTokens.current.glassElevated,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp)
    ) {
      Text(
        text = item.title,
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (item.width > 0 && item.height > 0) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.preview_info_resolution, item.width, item.height),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.height(18.dp))

      SheetActionRow(
        icon = Icons.Rounded.Fullscreen,
        title = stringResource(R.string.action_preview),
        testTag = "sheet_action_preview",
        onClick = {
          onDismiss()
          onPreview()
        },
      )
      Spacer(modifier = Modifier.height(10.dp))
      SheetActionRow(
        icon = Icons.Rounded.BlurOn,
        title = stringResource(R.string.action_blur),
        testTag = "sheet_action_blur",
        onClick = {
          onDismiss()
          onCustomizeBlur()
        },
      )
      if (onDownload != null) {
        Spacer(modifier = Modifier.height(10.dp))
        SheetActionRow(
          icon = Icons.Rounded.Download,
          title = stringResource(R.string.action_download),
          testTag = "sheet_action_download",
          onClick = {
            onDismiss()
            onDownload()
          },
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      SheetActionRow(
        icon = Icons.Rounded.Info,
        title = stringResource(R.string.action_details),
        testTag = "sheet_action_details",
        onClick = {
          onDismiss()
          onShowDetails()
        },
      )
      Spacer(modifier = Modifier.height(10.dp))
      SheetActionRow(
        icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
        title =
          stringResource(
            if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add
          ),
        testTag = "sheet_action_favorite",
        onClick = {
          onToggleFavorite()
          onDismiss()
        },
      )
      Spacer(modifier = Modifier.height(10.dp))
      SheetActionRow(
        icon = Icons.Rounded.Wallpaper,
        title = stringResource(R.string.action_set_wallpaper),
        testTag = "sheet_action_wallpaper",
        onClick = {
          onDismiss()
          onSetWallpaper()
        },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperDetailsSheet(
  item: WallpaperItem,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = LocalGlassTokens.current.glassElevated,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 24.dp)
          .padding(bottom = 28.dp)
    ) {
      Text(
        text = stringResource(R.string.preview_details),
        style = MaterialTheme.typography.headlineSmall,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = item.title,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(16.dp))

      if (item.width > 0 && item.height > 0) {
        DetailRow(
          label = stringResource(R.string.details_resolution_label),
          value = "${item.width} × ${item.height} px",
        )
      }
      if (item.sizeBytes > 0L) {
        DetailRow(
          label = stringResource(R.string.details_size_label),
          value = Formatter.formatShortFileSize(context, item.sizeBytes),
        )
      }
      if (item.mimeType.isNotBlank()) {
        DetailRow(
          label = stringResource(R.string.details_format_label),
          value = item.mimeType.substringAfter('/').uppercase(),
        )
      }
      DetailRow(
        label = stringResource(R.string.details_source_label),
        value =
          stringResource(
            if (item.source == WallpaperSource.LOCAL) R.string.details_source_local
            else R.string.details_source_online
          ),
      )
      if (item.subtitle.isNotBlank()) {
        DetailRow(
          label = stringResource(R.string.details_attribution_label),
          value = item.subtitle,
        )
      }

      if (item.attributionUrl.startsWith("http")) {
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
          onClick = {
            runCatching {
              context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.attributionUrl)))
            }
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("details_open_source"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.details_open_source))
        }
      }
    }
  }
}

@Composable
private fun DetailRow(label: String, value: String) {
  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
  }
}

@Composable
fun FirstLaunchOnboardingDialog(
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    GlassPanel(
      elevated = true,
      shape = RoundedCornerShape(28.dp),
      shadowElevation = 24.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier.size(72.dp)
              .clip(RoundedCornerShape(20.dp))
              .border(1.dp, LocalGlassTokens.current.borderTop, RoundedCornerShape(20.dp))
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_lumina_foreground),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = stringResource(R.string.onboarding_title),
          style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.onboarding_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(18.dp))

        OnboardingPoint(
          icon = Icons.Rounded.PhotoLibrary,
          text = stringResource(R.string.onboarding_point_local),
        )
        Spacer(modifier = Modifier.height(12.dp))
        OnboardingPoint(
          icon = Icons.Rounded.BlurOn,
          text = stringResource(R.string.onboarding_point_blur),
        )
        Spacer(modifier = Modifier.height(12.dp))
        OnboardingPoint(
          icon = Icons.Rounded.Wallpaper,
          text = stringResource(R.string.onboarding_point_apply),
        )

        Spacer(modifier = Modifier.height(22.dp))
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("onboarding_get_started"),
        ) {
          Text(
            text = stringResource(R.string.onboarding_cta),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun OnboardingPoint(icon: ImageVector, text: String) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.padding(top = 2.dp).size(20.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun SheetActionRow(
  icon: ImageVector,
  title: String,
  testTag: String,
  onClick: () -> Unit,
) {
  val tokens = LocalGlassTokens.current
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = if (tokens.isDark) 0.55f else 0.78f),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(14.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.weight(1f),
      )
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
