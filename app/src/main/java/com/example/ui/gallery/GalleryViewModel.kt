package com.example.ui.gallery

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.blur.BlurEngine
import com.example.core.LocalSortOrder
import com.example.core.OnlineCategory
import com.example.core.WallpaperItem
import com.example.core.WallpaperTarget
import com.example.data.db.FavoritesRepository
import com.example.data.db.RecentlyViewedRepository
import com.example.data.local.LocalSyncRepository
import com.example.data.local.LocalSyncState
import com.example.data.remote.OnlineWallpaperRepository
import com.example.wallpaper.WallpaperApplier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
  val searchQuery: String = "",
  val selectedCategory: OnlineCategory = OnlineCategory.ALL,
  val isLoading: Boolean = false,
  val isAppending: Boolean = false,
  val isFromCache: Boolean = false,
  val currentPage: Int = 0,
  val endReached: Boolean = false,
  val errorMessage: String? = null,
)

class GalleryViewModel(
  private val localSyncRepository: LocalSyncRepository,
  private val onlineRepository: OnlineWallpaperRepository,
  private val favoritesRepository: FavoritesRepository,
  private val recentlyViewedRepository: RecentlyViewedRepository,
  private val blurEngine: BlurEngine,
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

  val recentlyViewed: StateFlow<List<WallpaperItem>> =
    recentlyViewedRepository.recentlyViewed.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private val _isApplyingWallpaper = MutableStateFlow(false)
  val isApplyingWallpaper: StateFlow<Boolean> = _isApplyingWallpaper.asStateFlow()

  private val _isDownloading = MutableStateFlow(false)
  val isDownloading: StateFlow<Boolean> = _isDownloading.asStateFlow()

  // Tracks active blur intensity per wallpaper ID between Preview and Blur Studio
  private val _blurMap = MutableStateFlow<Map<String, Int>>(emptyMap())
  val blurMap: StateFlow<Map<String, Int>> = _blurMap.asStateFlow()

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  private var onlineFetchJob: Job? = null
  private var searchDebounceJob: Job? = null

  init {
    viewModelScope.launch { localSyncRepository.syncNow() }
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

  fun toggleLocalSortOrder() {
    val next =
      if (localSyncState.value.sortOrder == LocalSortOrder.NEWEST) LocalSortOrder.OLDEST
      else LocalSortOrder.NEWEST
    viewModelScope.launch { localSyncRepository.setSortOrder(next) }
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

  fun onSearchQueryChanged(newQuery: String) {
    _onlineState.value = _onlineState.value.copy(searchQuery = newQuery)
    searchDebounceJob?.cancel()
    searchDebounceJob =
      viewModelScope.launch {
        delay(420L)
        refreshOnlineGallery()
      }
  }

  fun submitOnlineSearch() {
    searchDebounceJob?.cancel()
    refreshOnlineGallery()
  }

  fun selectOnlineCategory(category: OnlineCategory) {
    if (_onlineState.value.selectedCategory == category && _onlineState.value.items.isNotEmpty()) {
      return
    }
    searchDebounceJob?.cancel()
    _onlineState.value = _onlineState.value.copy(selectedCategory = category)
    refreshOnlineGallery()
  }

  fun refreshOnlineGallery() {
    onlineFetchJob?.cancel()
    val query = _onlineState.value.searchQuery
    val category = _onlineState.value.selectedCategory
    onlineFetchJob =
      viewModelScope.launch {
        _onlineState.value =
          _onlineState.value.copy(
            isLoading = true,
            isAppending = false,
            errorMessage = null,
            endReached = false,
          )
        onlineRepository
          .fetchWallpapers(query = query, category = category, page = 1)
          .onSuccess { result ->
            _onlineState.value =
              _onlineState.value.copy(
                items = result.items,
                isLoading = false,
                isFromCache = result.isFromCache,
                currentPage = 1,
                endReached = !result.hasMore || result.items.isEmpty(),
                errorMessage = null,
              )
          }
          .onFailure { err ->
            _onlineState.value =
              _onlineState.value.copy(
                isLoading = false,
                isFromCache = false,
                errorMessage = err.localizedMessage ?: "Unable to connect",
              )
          }
      }
  }

  fun loadMoreOnline() {
    val state = _onlineState.value
    if (state.isLoading || state.isAppending || state.endReached || state.isFromCache) return
    val nextPage = state.currentPage + 1
    viewModelScope.launch {
      _onlineState.value = state.copy(isAppending = true)
      onlineRepository
        .fetchWallpapers(query = state.searchQuery, category = state.selectedCategory, page = nextPage)
        .onSuccess { result ->
          val existing = _onlineState.value.items
          val merged = (existing + result.items).distinctBy { it.id }
          _onlineState.value =
            _onlineState.value.copy(
              items = merged,
              isAppending = false,
              currentPage = nextPage,
              endReached = !result.hasMore || result.items.isEmpty(),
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

  fun recordRecentlyViewed(item: WallpaperItem) {
    viewModelScope.launch { recentlyViewedRepository.recordViewed(item) }
  }

  fun findWallpaperById(id: String): WallpaperItem? {
    return localSyncState.value.items.firstOrNull { it.id == id }
      ?: onlineState.value.items.firstOrNull { it.id == id }
      ?: favorites.value.firstOrNull { it.id == id }
      ?: recentlyViewed.value.firstOrNull { it.id == id }
  }

  fun setBlurPercentForItem(id: String, percent: Int) {
    _blurMap.value = _blurMap.value + (id to percent.coerceIn(0, 100))
  }

  fun downloadWallpaper(item: WallpaperItem) {
    if (_isDownloading.value) return
    viewModelScope.launch {
      _isDownloading.value = true
      blurEngine
        .downloadOriginalWallpaper(item.uriString, item.title)
        .onSuccess {
          localSyncRepository.syncNow(forceRefresh = true)
          _events.emit("Saved wallpaper to Pictures/Lumina")
        }
        .onFailure { err ->
          _events.emit("Could not save wallpaper: ${err.localizedMessage ?: "Unknown error"}")
        }
      _isDownloading.value = false
    }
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
        recentlyViewedRepository = container.recentlyViewedRepository,
        blurEngine = container.blurEngine,
        wallpaperApplier = container.wallpaperApplier,
      ) as T
    }
  }
}
