package com.example.ui.gallery

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalSortOrder
import com.example.core.PhotoAccessLevel
import com.example.core.PhotoPermissionHelper
import com.example.core.WallpaperItem
import com.example.data.local.LocalSyncState
import com.example.ui.components.GlassPanel
import com.example.ui.components.WallpaperGridCard

@Composable
fun LocalGalleryScreen(
  syncState: LocalSyncState,
  favoriteIds: Set<String>,
  gridState: LazyGridState,
  onPermissionResult: () -> Unit,
  onToggleSortOrder: () -> Unit,
  onRefresh: () -> Unit,
  onPickedPhotos: (List<Uri>) -> Unit,
  onOpenPreview: (WallpaperItem) -> Unit,
  onLongPressItem: (WallpaperItem) -> Unit,
  onToggleFavorite: (WallpaperItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var hasPromptedOnce by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
      hasPromptedOnce = true
      onPermissionResult()
    }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 30)
    ) { uris ->
      if (uris.isNotEmpty()) {
        onPickedPhotos(uris)
      }
    }

  Column(modifier = modifier.fillMaxSize().statusBarsPadding()) {
    // Top Glass Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.local_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(2.dp))
        val sortSuffix =
          if (syncState.items.isNotEmpty()) {
            val label =
              stringResource(
                if (syncState.sortOrder == LocalSortOrder.NEWEST) R.string.local_sort_newest
                else R.string.local_sort_oldest
              )
            " • $label"
          } else {
            ""
          }
        Text(
          text =
            if (syncState.isSyncing && syncState.items.isEmpty()) {
              stringResource(R.string.local_syncing)
            } else {
              stringResource(R.string.local_subtitle_count, syncState.items.size) + sortSuffix
            },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      GlassPanel(shape = CircleShape, shadowElevation = 4.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onToggleSortOrder,
            modifier = Modifier.size(48.dp).testTag("local_sort_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Sort,
              contentDescription =
                stringResource(
                  if (syncState.sortOrder == LocalSortOrder.NEWEST) R.string.local_sort_oldest
                  else R.string.local_sort_newest
                ),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }

          IconButton(
            onClick = {
              photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
              )
            },
            modifier = Modifier.size(48.dp).testTag("local_pick_photos_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AddPhotoAlternate,
              contentDescription = stringResource(R.string.local_pick_photos),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }

          IconButton(
            onClick = onRefresh,
            modifier = Modifier.size(48.dp).testTag("local_refresh_button"),
          ) {
            if (syncState.isSyncing) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.local_refresh),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    // Android 14+ Partial Photo Access Banner
    AnimatedVisibility(visible = syncState.accessLevel == PhotoAccessLevel.PARTIAL) {
      GlassPanel(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.local_partial_access_banner),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          TextButton(
            onClick = { permissionLauncher.launch(PhotoPermissionHelper.permissionsToRequest()) },
            modifier = Modifier.testTag("grant_full_access_button"),
          ) {
            Text(stringResource(R.string.local_grant_full_access))
          }
        }
      }
    }

    // Content Area
    when {
      syncState.accessLevel == PhotoAccessLevel.DENIED && syncState.items.isEmpty() -> {
        LocalPermissionOnboarding(
          hasPromptedOnce = hasPromptedOnce,
          onGrantAccess = {
            permissionLauncher.launch(PhotoPermissionHelper.permissionsToRequest())
          },
          onOpenAppSettings = {
            val intent =
              Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null),
              )
            context.startActivity(intent)
          },
          onPickSpecificPhotos = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
        )
      }
      syncState.items.isEmpty() && !syncState.isSyncing -> {
        EmptyLocalState(
          onRefresh = onRefresh,
          onPickSpecificPhotos = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
        )
      }
      else -> {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val columns =
            when {
              maxWidth < 600.dp -> 2
              maxWidth < 900.dp -> 3
              else -> 4
            }
          LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = gridState,
            contentPadding =
              PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().testTag("local_gallery_grid"),
          ) {
            items(items = syncState.items, key = { it.id }) { item ->
              WallpaperGridCard(
                item = item,
                isFavorite = item.id in favoriteIds,
                onClick = { onOpenPreview(item) },
                onLongClick = { onLongPressItem(item) },
                onToggleFavorite = { onToggleFavorite(item) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LocalPermissionOnboarding(
  hasPromptedOnce: Boolean,
  onGrantAccess: () -> Unit,
  onOpenAppSettings: () -> Unit,
  onPickSpecificPhotos: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).padding(bottom = 100.dp),
    contentAlignment = Alignment.Center,
  ) {
    GlassPanel(
      elevated = true,
      modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(140.dp)
              .clip(RoundedCornerShape(18.dp))
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_gallery_ambient),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          GlassPanel(
            shape = CircleShape,
            modifier = Modifier.align(Alignment.Center).size(56.dp),
          ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.PhotoLibrary,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
          text =
            stringResource(
              if (hasPromptedOnce) R.string.permission_denied_title else R.string.permission_title
            ),
          style = MaterialTheme.typography.headlineSmall,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text =
            stringResource(
              if (hasPromptedOnce) R.string.permission_denied_body else R.string.permission_body
            ),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(22.dp))

        Button(
          onClick = if (hasPromptedOnce) onOpenAppSettings else onGrantAccess,
          shape = RoundedCornerShape(16.dp),
          modifier =
            Modifier.fillMaxWidth()
              .height(50.dp)
              .testTag("grant_photo_permission_button"),
        ) {
          Text(
            text =
              stringResource(
                if (hasPromptedOnce) R.string.permission_open_settings
                else R.string.permission_grant_button
              ),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = onPickSpecificPhotos,
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.outlinedButtonColors(),
          modifier =
            Modifier.fillMaxWidth()
              .height(48.dp)
              .testTag("pick_specific_photos_button"),
        ) {
          Text(
            text = stringResource(R.string.permission_use_picker_button),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyLocalState(
  onRefresh: () -> Unit,
  onPickSpecificPhotos: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).padding(bottom = 100.dp),
    contentAlignment = Alignment.Center,
  ) {
    GlassPanel(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(
          imageVector = Icons.Rounded.PhotoLibrary,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(44.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = stringResource(R.string.empty_local_title),
          style = MaterialTheme.typography.titleLarge,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.empty_local_body),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = onRefresh,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(48.dp),
          ) {
            Text(stringResource(R.string.local_refresh))
          }
          Button(
            onClick = onPickSpecificPhotos,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.height(48.dp),
          ) {
            Text(stringResource(R.string.local_pick_photos))
          }
        }
      }
    }
  }
}
