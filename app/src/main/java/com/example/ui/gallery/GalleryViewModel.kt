package com.example.ui.gallery

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.core.WallpaperItem
import com.example.core.WallpaperTarget
import com.example.data.db.FavoritesRepository
import com.example.data.local.LocalSyncRepository
import com.example.data.local.LocalSyncState
import com.example.data.remote.OnlineWallpaperRepository
import com.example.wallpaper.WallpaperApplier
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OnlineGalleryState(
  val items: List<WallpaperItem> = emptyList(),
  val isLoading: Boolean = false,
  val isAppending: Boolean = false,
  val currentPage: Int = 0,
  val endReached: Boolean = false,
  val errorMessage: String? = null,
)

class GalleryViewModel(
  private val localSyncRepository: LocalSyncRepository,
  private val onlineRepository: OnlineWallpaperRepository,
  private val favoritesRepository: FavoritesRepository,
  private val wallpaperApplier: WallpaperApplier,
) : ViewModel() {

  val localSyncState: StateFlow<LocalSyncState> = localSyncRepository.syncState

  private val _onlineState = MutableStateFlow(OnlineGalleryState())
  val onlineState: StateFlow<OnlineGalleryState> = _onlineState.asStateFlow()

  val favorites: StateFlow<List<WallpaperItem>> =
    favoritesRepository.favorites.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val favoriteIds: StateFlow<Set<String>> =
    favoritesRepository.favoriteIds.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptySet(),
    )

  private val _isApplyingWallpaper = MutableStateFlow(false)
  val isApplyingWallpaper: StateFlow<Boolean> = _isApplyingWallpaper.asStateFlow()

  // Tracks active blur intensity per wallpaper ID between Preview and Blur Studio
  private val _blurMap = MutableStateFlow<Map<String, Int>>(emptyMap())
  val blurMap: StateFlow<Map<String, Int>> = _blurMap.asStateFlow()

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  init {
    viewModelScope.launch {
      localSyncRepository.syncNow()
    }
    viewModelScope.launch {
      localSyncRepository.mediaChanges.collect {
        localSyncRepository.syncNow(forceRefresh = true)
      }
    }
  }

  fun onPermissionUpdated() {
    viewModelScope.launch {
      localSyncRepository.refreshPermissionState()
      localSyncRepository.syncNow(forceRefresh = true)
    }
  }

  fun refreshLocalGallery() {
    viewModelScope.launch { localSyncRepository.syncNow(forceRefresh = true) }
  }

  fun onPickedPhotos(uris: List<Uri>) {
    viewModelScope.launch { localSyncRepository.addPickedPhotos(uris) }
  }

  fun ensureOnlineLoaded() {
    val state = _onlineState.value
    if (state.items.isEmpty() && !state.isLoading) {
      refreshOnlineGallery()
    }
  }

  fun refreshOnlineGallery() {
    if (_onlineState.value.isLoading) return
    viewModelScope.launch {
      _onlineState.value =
        _onlineState.value.copy(isLoading = true, errorMessage = null, endReached = false)
      onlineRepository
        .fetchPage(page = 1)
        .onSuccess { list ->
          _onlineState.value =
            OnlineGalleryState(
              items = list,
              isLoading = false,
              currentPage = 1,
              endReached = list.isEmpty(),
              errorMessage = null,
            )
        }
        .onFailure { err ->
          _onlineState.value =
            _onlineState.value.copy(
              isLoading = false,
              errorMessage = err.localizedMessage ?: "Unable to connect",
            )
        }
    }
  }

  fun loadMoreOnline() {
    val state = _onlineState.value
    if (state.isLoading || state.isAppending || state.endReached) return
    val nextPage = state.currentPage + 1
    viewModelScope.launch {
      _onlineState.value = state.copy(isAppending = true)
      onlineRepository
        .fetchPage(page = nextPage)
        .onSuccess { more ->
          val existing = _onlineState.value.items
          val merged = (existing + more).distinctBy { it.id }
          _onlineState.value =
            _onlineState.value.copy(
              items = merged,
              isAppending = false,
              currentPage = nextPage,
              endReached = more.isEmpty(),
            )
        }
        .onFailure {
          _onlineState.value = _onlineState.value.copy(isAppending = false)
        }
    }
  }

  fun toggleFavorite(item: WallpaperItem) {
    viewModelScope.launch { favoritesRepository.toggleFavorite(item) }
  }

  fun findWallpaperById(id: String): WallpaperItem? {
    return localSyncState.value.items.firstOrNull { it.id == id }
      ?: onlineState.value.items.firstOrNull { it.id == id }
      ?: favorites.value.firstOrNull { it.id == id }
  }

  fun setBlurPercentForItem(id: String, percent: Int) {
    _blurMap.value = _blurMap.value + (id to percent.coerceIn(0, 100))
  }

  fun applyWallpaper(item: WallpaperItem, target: WallpaperTarget, blurPercent: Int = 0) {
    if (_isApplyingWallpaper.value) return
    viewModelScope.launch {
      _isApplyingWallpaper.value = true
      wallpaperApplier
        .applyWallpaper(item.uriString, blurPercent, target)
        .onSuccess { _events.emit("Wallpaper updated successfully") }
        .onFailure { err ->
          _events.emit("Could not apply wallpaper: ${err.localizedMessage ?: "Unknown error"}")
        }
      _isApplyingWallpaper.value = false
    }
  }

  class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return GalleryViewModel(
        localSyncRepository = container.localSyncRepository,
        onlineRepository = container.onlineWallpaperRepository,
        favoritesRepository = container.favoritesRepository,
        wallpaperApplier = container.wallpaperApplier,
      ) as T
    }
  }
}
