package com.example.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.blur.CacheStats
import com.example.core.PhotoAccessLevel
import com.example.core.ThemeMode
import com.example.data.local.LocalSyncState
import com.example.data.prefs.UserSettings
import com.example.ui.components.GlassPanel
import com.example.ui.theme.LocalGlassTokens

@Composable
fun SettingsScreen(
  userSettings: UserSettings,
  syncState: LocalSyncState,
  cacheStats: CacheStats,
  onSelectTheme: (ThemeMode) -> Unit,
  onRefreshSync: () -> Unit,
  onClearCache: () -> Unit,
  onRefreshCacheStats: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var showClearCacheDialog by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) { onRefreshCacheStats() }

  Box(modifier = modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("settings_list"),
    ) {
      item {
        Text(
          text = stringResource(R.string.settings_title),
          style = MaterialTheme.typography.headlineMedium,
        )
      }

      // Appearance Section
      item {
        SettingsSectionHeader(stringResource(R.string.settings_appearance_section))
        Spacer(modifier = Modifier.height(8.dp))
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.DarkMode,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = stringResource(R.string.settings_theme_label),
                style = MaterialTheme.typography.titleMedium,
              )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ThemeMode.entries.forEach { mode ->
                val label =
                  when (mode) {
                    ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                    ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                    ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                  }
                FilterChip(
                  selected = userSettings.themeMode == mode,
                  onClick = { onSelectTheme(mode) },
                  label = { Text(label, maxLines = 1) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                  modifier = Modifier.weight(1f).testTag("theme_chip_${mode.name.lowercase()}"),
                )
              }
            }
          }
        }
      }

      // Photo Synchronization Section
      item {
        SettingsSectionHeader(stringResource(R.string.settings_sync_section))
        Spacer(modifier = Modifier.height(8.dp))
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            val syncSummary =
              if (syncState.isSyncing) {
                stringResource(R.string.local_syncing)
              } else if (syncState.lastSyncMillis > 0L) {
                val relative =
                  DateUtils.getRelativeTimeSpanString(
                    syncState.lastSyncMillis,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS,
                  )
                "${syncState.items.size} photos • $relative"
              } else {
                stringResource(R.string.settings_sync_never)
              }

            SettingsInfoRow(
              icon = Icons.Rounded.PhotoLibrary,
              title = stringResource(R.string.settings_sync_status),
              subtitle = syncSummary,
            )

            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = onRefreshSync,
              enabled = !syncState.isSyncing,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_refresh_sync"),
            ) {
              if (syncState.isSyncing) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              } else {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.settings_sync_now))
              }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(14.dp))

            val accessText =
              when (syncState.accessLevel) {
                PhotoAccessLevel.FULL -> "Full photo library access"
                PhotoAccessLevel.PARTIAL -> "Selected photos access only"
                PhotoAccessLevel.DENIED -> "Photo access not granted"
              }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                SettingsInfoRow(
                  icon = Icons.Rounded.Security,
                  title = stringResource(R.string.settings_permissions_label),
                  subtitle = accessText,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              OutlinedButton(
                onClick = {
                  val intent =
                    Intent(
                      Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                      Uri.fromParts("package", context.packageName, null),
                    )
                  context.startActivity(intent)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(44.dp).testTag("settings_manage_permissions"),
              ) {
                Text(stringResource(R.string.settings_permissions_manage))
              }
            }
          }
        }
      }

      // Cache & Storage Section
      item {
        SettingsSectionHeader(stringResource(R.string.settings_storage_section))
        Spacer(modifier = Modifier.height(8.dp))
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            CacheMetricRow(
              label = stringResource(R.string.settings_cache_thumbnail),
              value = Formatter.formatShortFileSize(context, cacheStats.thumbnailCacheBytes),
            )
            Spacer(modifier = Modifier.height(8.dp))
            CacheMetricRow(
              label = stringResource(R.string.settings_cache_blur),
              value = Formatter.formatShortFileSize(context, cacheStats.blurCacheBytes),
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                SettingsInfoRow(
                  icon = Icons.Rounded.CleaningServices,
                  title = stringResource(R.string.settings_cache_total),
                  subtitle = Formatter.formatShortFileSize(context, cacheStats.totalBytes),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              OutlinedButton(
                onClick = { showClearCacheDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(44.dp).testTag("settings_clear_cache"),
              ) {
                Text(stringResource(R.string.settings_cache_clear))
              }
            }
          }
        }
      }

      // Privacy & About Section
      item {
        SettingsSectionHeader(stringResource(R.string.settings_privacy_section))
        Spacer(modifier = Modifier.height(8.dp))
        GlassPanel(modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            SettingsInfoRow(
              icon = Icons.Rounded.Lock,
              title = stringResource(R.string.settings_privacy_title),
              subtitle = stringResource(R.string.settings_privacy_body),
            )
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(14.dp))
            SettingsInfoRow(
              icon = Icons.Rounded.Info,
              title = stringResource(R.string.settings_about_title),
              subtitle =
                stringResource(
                  R.string.settings_about_version,
                  BuildConfig.VERSION_NAME,
                  BuildConfig.VERSION_CODE,
                ),
            )
          }
        }
      }
    }
  }

  if (showClearCacheDialog) {
    AlertDialog(
      onDismissRequest = { showClearCacheDialog = false },
      containerColor = LocalGlassTokens.current.glassElevated,
      title = { Text(stringResource(R.string.settings_cache_confirm_title)) },
      text = { Text(stringResource(R.string.settings_cache_confirm_body)) },
      confirmButton = {
        Button(
          onClick = {
            showClearCacheDialog = false
            onClearCache()
          },
          modifier = Modifier.testTag("confirm_clear_cache_button"),
        ) {
          Text(stringResource(R.string.settings_cache_confirm_action))
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearCacheDialog = false }) {
          Text(stringResource(R.string.settings_cache_cancel))
        }
      },
    )
  }
}

@Composable
private fun CacheMetricRow(label: String, value: String) {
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
}

@Composable
private fun SettingsSectionHeader(title: String) {
  Text(
    text = title.uppercase(),
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(horizontal = 4.dp),
  )
}

@Composable
private fun SettingsInfoRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(verticalAlignment = Alignment.Top) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.padding(top = 2.dp).size(20.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(text = title, style = MaterialTheme.typography.titleSmall)
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
