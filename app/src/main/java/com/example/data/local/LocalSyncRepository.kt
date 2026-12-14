package com.example.data.local

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.core.LocalSortOrder
import com.example.core.PhotoAccessLevel
import com.example.core.PhotoPermissionHelper
import com.example.core.WallpaperItem
import com.example.data.prefs.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

data class LocalSyncState(
  val items: List<WallpaperItem> = emptyList(),
  val isSyncing: Boolean = false,
  val accessLevel: PhotoAccessLevel = PhotoAccessLevel.DENIED,
  val lastSyncMillis: Long = 0L,
  val sortOrder: LocalSortOrder = LocalSortOrder.NEWEST,
  val errorMessage: String? = null,
)

class LocalSyncRepository(
  private val context: Context,
  private val photoSource: MediaStorePhotoSource,
  private val settingsRepository: SettingsRepository,
) {
  private val _syncState = MutableStateFlow(LocalSyncState())
  val syncState: StateFlow<LocalSyncState> = _syncState.asStateFlow()

  val mediaChanges: Flow<Unit> = photoSource.observeMediaChanges()

  suspend fun syncNow(forceRefresh: Boolean = false) {
    val access = PhotoPermissionHelper.checkAccessLevel(context)
    val userSettings = settingsRepository.settings.first()

    if (_syncState.value.isSyncing && !forceRefresh) return

    _syncState.value =
      _syncState.value.copy(
        isSyncing = true,
        accessLevel = access,
        sortOrder = userSettings.localSortOrder,
        errorMessage = null,
        lastSyncMillis = userSettings.lastSyncEpochMillis,
      )

    runCatching {
        val mediaStoreItems =
          if (access != PhotoAccessLevel.DENIED) {
            photoSource.queryDevicePhotos()
          } else {
            emptyList()
          }

        val mediaStoreUris = mediaStoreItems.mapTo(HashSet()) { it.uriString }
        val pickedItems = mutableListOf<WallpaperItem>()
        val stalePickedUris = mutableListOf<String>()

        for (uriStr in userSettings.pickedPhotoUris) {
          if (uriStr in mediaStoreUris) continue
          val resolved = photoSource.resolvePickedUri(uriStr)
          if (resolved != null) {
            pickedItems.add(resolved)
          } else {
            stalePickedUris.add(uriStr)
          }
        }

        for (stale in stalePickedUris) {
          settingsRepository.removePickedPhotoUri(stale)
        }

        val merged = sortItems((pickedItems + mediaStoreItems).distinctBy { it.uriString }, userSettings.localSortOrder)
        val now = System.currentTimeMillis()
        settingsRepository.updateLastSyncTime(now)

        _syncState.value =
          LocalSyncState(
            items = merged,
            isSyncing = false,
            accessLevel = access,
            lastSyncMillis = now,
            sortOrder = userSettings.localSortOrder,
            errorMessage = null,
          )
      }
      .onFailure { error ->
        _syncState.value =
          _syncState.value.copy(
            isSyncing = false,
            accessLevel = access,
            errorMessage = error.localizedMessage ?: "Failed to scan local photos",
          )
      }
  }

  suspend fun setSortOrder(order: LocalSortOrder) {
    settingsRepository.setLocalSortOrder(order)
    val current = _syncState.value
    if (current.sortOrder != order) {
      _syncState.value =
        current.copy(
          sortOrder = order,
          items = sortItems(current.items, order),
        )
    }
  }

  private fun sortItems(items: List<WallpaperItem>, order: LocalSortOrder): List<WallpaperItem> {
    return when (order) {
      LocalSortOrder.NEWEST -> items.sortedByDescending { it.dateAddedSeconds }
      LocalSortOrder.OLDEST -> items.sortedBy { it.dateAddedSeconds }
    }
  }

  suspend fun addPickedPhotos(uris: List<Uri>) {
    if (uris.isEmpty()) return
    val persisted = mutableListOf<String>()
    for (uri in uris) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      persisted.add(uri.toString())
    }
    settingsRepository.addPickedPhotoUris(persisted)
    syncNow(forceRefresh = true)
  }

  fun refreshPermissionState() {
    val access = PhotoPermissionHelper.checkAccessLevel(context)
    _syncState.value = _syncState.value.copy(accessLevel = access)
  }
}
