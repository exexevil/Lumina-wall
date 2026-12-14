package com.example.ui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.WallpaperItem
import com.example.ui.components.GlassPanel
import com.example.ui.components.WallpaperGridCard
import com.example.ui.theme.RoseFavorite

@Composable
fun FavoriteGalleryScreen(
  favorites: List<WallpaperItem>,
  gridState: LazyGridState,
  onOpenPreview: (WallpaperItem) -> Unit,
  onLongPressItem: (WallpaperItem) -> Unit,
  onToggleFavorite: (WallpaperItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize().statusBarsPadding()) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
      Text(
        text = stringResource(R.string.favorite_title),
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = stringResource(R.string.favorite_subtitle_count, favorites.size),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (favorites.isEmpty()) {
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
              imageVector = Icons.Rounded.FavoriteBorder,
              contentDescription = null,
              tint = RoseFavorite,
              modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = stringResource(R.string.empty_favorite_title),
              style = MaterialTheme.typography.titleLarge,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.empty_favorite_body),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else {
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
          modifier = Modifier.fillMaxSize().testTag("favorite_gallery_grid"),
        ) {
          items(items = favorites, key = { it.id }) { item ->
            WallpaperGridCard(
              item = item,
              isFavorite = true,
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
