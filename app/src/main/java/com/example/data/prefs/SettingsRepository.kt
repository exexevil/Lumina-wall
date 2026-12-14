package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.LocalSortOrder
import com.example.core.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.luminaDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "lumina_preferences")

data class UserSettings(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val lastSyncEpochMillis: Long = 0L,
  val pickedPhotoUris: Set<String> = emptySet(),
  val localSortOrder: LocalSortOrder = LocalSortOrder.NEWEST,
  val hasCompletedOnboarding: Boolean = false,
)

class SettingsRepository(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    val PICKED_PHOTO_URIS = stringSetPreferencesKey("picked_photo_uris")
    val LOCAL_SORT_ORDER = stringPreferencesKey("local_sort_order")
    val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
  }

  val settings: Flow<UserSettings> =
    context.luminaDataStore.data.map { prefs ->
      val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
      val themeMode = runCatching { ThemeMode.valueOf(modeName) }.getOrDefault(ThemeMode.DARK)
      val sortName = prefs[Keys.LOCAL_SORT_ORDER] ?: LocalSortOrder.NEWEST.name
      val sortOrder =
        runCatching { LocalSortOrder.valueOf(sortName) }.getOrDefault(LocalSortOrder.NEWEST)
      UserSettings(
        themeMode = themeMode,
        lastSyncEpochMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
        pickedPhotoUris = prefs[Keys.PICKED_PHOTO_URIS] ?: emptySet(),
        localSortOrder = sortOrder,
        hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
      )
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.luminaDataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setLocalSortOrder(order: LocalSortOrder) {
    context.luminaDataStore.edit { prefs -> prefs[Keys.LOCAL_SORT_ORDER] = order.name }
  }

  suspend fun setOnboardingCompleted(completed: Boolean = true) {
    context.luminaDataStore.edit { prefs -> prefs[Keys.HAS_COMPLETED_ONBOARDING] = completed }
  }

  suspend fun updateLastSyncTime(epochMillis: Long = System.currentTimeMillis()) {
    context.luminaDataStore.edit { prefs -> prefs[Keys.LAST_SYNC_MILLIS] = epochMillis }
  }

  suspend fun addPickedPhotoUris(uris: Collection<String>) {
    if (uris.isEmpty()) return
    context.luminaDataStore.edit { prefs ->
      val existing = prefs[Keys.PICKED_PHOTO_URIS] ?: emptySet()
      prefs[Keys.PICKED_PHOTO_URIS] = existing + uris
    }
  }

  suspend fun removePickedPhotoUri(uri: String) {
    context.luminaDataStore.edit { prefs ->
      val existing = prefs[Keys.PICKED_PHOTO_URIS] ?: emptySet()
      prefs[Keys.PICKED_PHOTO_URIS] = existing - uri
    }
  }
}
