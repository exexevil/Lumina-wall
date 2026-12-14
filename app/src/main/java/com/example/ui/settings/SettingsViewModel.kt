package com.example.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.blur.BlurEngine
import com.example.blur.CacheStats
import com.example.core.ThemeMode
import com.example.data.local.LocalSyncRepository
import com.example.data.local.LocalSyncState
import com.example.data.prefs.SettingsRepository
import com.example.data.prefs.UserSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
  private val settingsRepository: SettingsRepository,
  private val localSyncRepository: LocalSyncRepository,
  private val blurEngine: BlurEngine,
) : ViewModel() {

  val userSettings: StateFlow<UserSettings> =
    settingsRepository.settings.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserSettings(),
    )

  val localSyncState: StateFlow<LocalSyncState> = localSyncRepository.syncState

  private val _cacheStats = MutableStateFlow(CacheStats())
  val cacheStats: StateFlow<CacheStats> = _cacheStats.asStateFlow()

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  init {
    refreshCacheStats()
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { settingsRepository.setThemeMode(mode) }
  }

  fun completeOnboarding() {
    viewModelScope.launch { settingsRepository.setOnboardingCompleted(true) }
  }

  fun refreshLocalGallery() {
    viewModelScope.launch {
      localSyncRepository.syncNow(forceRefresh = true)
      _events.emit("Local gallery synchronized")
    }
  }

  fun refreshCacheStats() {
    viewModelScope.launch { _cacheStats.value = blurEngine.getCacheStats() }
  }

  fun clearCache() {
    viewModelScope.launch {
      blurEngine.clearCaches()
      _cacheStats.value = blurEngine.getCacheStats()
      _events.emit("Cache cleared")
    }
  }

  fun refreshPermissions() {
    localSyncRepository.refreshPermissionState()
  }

  class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return SettingsViewModel(
        settingsRepository = container.settingsRepository,
        localSyncRepository = container.localSyncRepository,
        blurEngine = container.blurEngine,
      ) as T
    }
  }
}
