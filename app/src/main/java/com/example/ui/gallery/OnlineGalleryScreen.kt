package com.example.ui.gallery

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.OnlineCategory
import com.example.core.WallpaperItem
import com.example.ui.components.GlassPanel
import com.example.ui.components.WallpaperGridCard

@Composable
fun OnlineGalleryScreen(
  state: OnlineGalleryState,
  favoriteIds: Set<String>,
  gridState: LazyGridState,
  onEnsureLoaded: () -> Unit,
  onSearchQueryChanged: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onSelectCategory: (OnlineCategory) -> Unit,
  onRefresh: () -> Unit,
  onLoadMore: () -> Unit,
  onOpenPreview: (WallpaperItem) -> Unit,
  onLongPressItem: (WallpaperItem) -> Unit,
  onToggleFavorite: (WallpaperItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  LaunchedEffect(Unit) { onEnsureLoaded() }

  val shouldLoadMore by
    remember(gridState, state.items.size, state.isAppending, state.endReached, state.isFromCache) {
      derivedStateOf {
        val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        state.items.isNotEmpty() &&
          !state.isAppending &&
          !state.endReached &&
          !state.isFromCache &&
          lastVisible >= state.items.size - 4
      }
    }

  LaunchedEffect(shouldLoadMore) {
    if (shouldLoadMore) onLoadMore()
  }

  Column(modifier = modifier.fillMaxSize().statusBarsPadding()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.online_title),
          style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.online_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      GlassPanel(shape = CircleShape, shadowElevation = 4.dp) {
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.size(48.dp).testTag("online_refresh_button"),
        ) {
          if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
          } else {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.online_retry),
            )
          }
        }
      }
    }

    // Glass Search Bar
    GlassPanel(
      shape = RoundedCornerShape(18.dp),
      shadowElevation = 4.dp,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f).padding(vertical = 10.dp)) {
          if (state.searchQuery.isEmpty()) {
            Text(
              text = stringResource(R.string.online_search_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          BasicTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChanged,
            singleLine = true,
            textStyle =
              MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions =
              KeyboardActions(
                onSearch = {
                  focusManager.clearFocus()
                  onSearchSubmit()
                }
              ),
            modifier = Modifier.fillMaxWidth().testTag("online_search_input"),
          )
        }
        if (state.searchQuery.isNotEmpty()) {
          IconButton(
            onClick = {
              onSearchQueryChanged("")
              focusManager.clearFocus()
            },
            modifier = Modifier.size(40.dp).testTag("online_search_clear"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Clear,
              contentDescription = stringResource(R.string.online_search_clear),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }

    // Category Filter Chips
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth().testTag("online_category_row"),
    ) {
      items(OnlineCategory.entries, key = { it.name }) { category ->
        val selected = state.selectedCategory == category
        FilterChip(
          selected = selected,
          onClick = { onSelectCategory(category) },
          label = { Text(category.label, style = MaterialTheme.typography.labelMedium) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
          modifier = Modifier.testTag("online_category_${category.name.lowercase()}"),
        )
      }
    }

    // Offline Cache Banner
    AnimatedVisibility(visible = state.isFromCache) {
      GlassPanel(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.online_offline_cached),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
          )
          TextButton(onClick = onRefresh) {
            Text(stringResource(R.string.online_retry))
          }
        }
      }
    }

    when {
      state.isLoading && state.items.isEmpty() -> {
        Box(
          modifier = Modifier.fillMaxSize().padding(bottom = 100.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.online_loading),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      state.errorMessage != null && state.items.isEmpty() -> {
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
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp),
              )
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = stringResource(R.string.online_error_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.online_error_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(20.dp))
              Button(
                onClick = onRefresh,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp).testTag("online_retry_button"),
              ) {
                Text(stringResource(R.string.online_retry))
              }
            }
          }
        }
      }
      state.items.isEmpty() -> {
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
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(42.dp),
              )
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = stringResource(R.string.online_empty_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.online_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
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
              PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().testTag("online_gallery_grid"),
          ) {
            items(items = state.items, key = { it.id }) { item ->
              WallpaperGridCard(
                item = item,
                isFavorite = item.id in favoriteIds,
                onClick = { onOpenPreview(item) },
                onLongClick = { onLongPressItem(item) },
                onToggleFavorite = { onToggleFavorite(item) },
              )
            }

            if (state.isAppending || (!state.endReached && !state.isFromCache)) {
              item(span = { GridItemSpan(columns) }) {
                Box(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  if (state.isAppending) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                  } else {
                    OutlinedButton(
                      onClick = onLoadMore,
                      shape = RoundedCornerShape(14.dp),
                      modifier = Modifier.height(48.dp),
                    ) {
                      Text(stringResource(R.string.online_load_more))
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
