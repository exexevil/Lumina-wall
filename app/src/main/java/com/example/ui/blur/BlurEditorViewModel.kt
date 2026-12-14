package com.example.ui.blur

import android.graphics.Bitmap
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.blur.BlurEngine
import com.example.core.WallpaperTarget
import com.example.wallpaper.WallpaperApplier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BlurEditorUiState(
  val uriString: String = "",
  val title: String = "",
  val blurPercent: Int = 0,
  val appliedBlurPercent: Int = 0,
  val baseBitmap: Bitmap? = null,
  val blurredBitmap: Bitmap? = null,
  val isLoadingImage: Boolean = true,
  val isSavingCopy: Boolean = false,
  val isApplyingWallpaper: Boolean = false,
  val loadError: String? = null,
)

class BlurEditorViewModel(
  private val blurEngine: BlurEngine,
  private val wallpaperApplier: WallpaperApplier,
) : ViewModel() {

  private val _uiState = MutableStateFlow(BlurEditorUiState())
  val uiState: StateFlow<BlurEditorUiState> = _uiState.asStateFlow()

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  private var blurJob: Job? = null
  private var loadedUri: String? = null

  fun init(uriString: String, title: String, initialBlurPercent: Int) {
    if (loadedUri == uriString) return
    loadedUri = uriString
    _uiState.value =
      BlurEditorUiState(
        uriString = uriString,
        title = title,
        blurPercent = initialBlurPercent.coerceIn(0, 100),
        appliedBlurPercent = initialBlurPercent.coerceIn(0, 100),
        isLoadingImage = true,
      )
    viewModelScope.launch {
      blurEngine
        .loadPreviewBaseBitmap(uriString)
        .onSuccess { base ->
          _uiState.value =
            _uiState.value.copy(
              baseBitmap = base,
              blurredBitmap = base,
              isLoadingImage = false,
              loadError = null,
            )
          if (initialBlurPercent > 0 && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            scheduleFallbackBlur(base, initialBlurPercent)
          }
        }
        .onFailure { err ->
          _uiState.value =
            _uiState.value.copy(
              isLoadingImage = false,
              loadError = err.localizedMessage ?: "Unable to open image for blur editing",
            )
        }
    }
  }

  fun onBlurPercentChanged(newPercent: Int) {
    val clamped = newPercent.coerceIn(0, 100)
    if (clamped == _uiState.value.blurPercent) return
    _uiState.value = _uiState.value.copy(blurPercent = clamped)

    // On Android 12+ (API 31+), live preview uses GPU RenderEffect at 60 FPS with zero bitmap churn.
    // On API < 31, run debounced O(1) StackBlur on the cached downscaled preview bitmap.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
      val base = _uiState.value.baseBitmap ?: return
      scheduleFallbackBlur(base, clamped)
    }
  }

  private fun scheduleFallbackBlur(base: Bitmap, percent: Int) {
    blurJob?.cancel()
    blurJob =
      viewModelScope.launch {
        delay(28L)
        val result = blurEngine.renderBlurredPreview(base, percent)
        _uiState.value = _uiState.value.copy(blurredBitmap = result)
      }
  }

  fun resetBlur() {
    onBlurPercentChanged(0)
    _uiState.value = _uiState.value.copy(appliedBlurPercent = 0)
  }

  fun applyBlur() {
    val current = _uiState.value.blurPercent
    _uiState.value = _uiState.value.copy(appliedBlurPercent = current)
    viewModelScope.launch {
      _events.emit("Blur intensity applied ($current%)")
    }
  }

  fun saveBlurredCopy(onGallerySaved: () -> Unit) {
    val state = _uiState.value
    if (state.isSavingCopy || state.uriString.isBlank()) return
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isSavingCopy = true)
      blurEngine
        .saveBlurredCopy(state.uriString, state.blurPercent)
        .onSuccess {
          onGallerySaved()
          _events.emit("Saved blurred copy to Pictures/Lumina")
        }
        .onFailure { err ->
          _events.emit(
            "Failed to save blurred copy: ${err.localizedMessage ?: "Storage unavailable"}"
          )
        }
      _uiState.value = _uiState.value.copy(isSavingCopy = false)
    }
  }

  fun setAsWallpaper(target: WallpaperTarget) {
    val state = _uiState.value
    if (state.isApplyingWallpaper || state.uriString.isBlank()) return
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isApplyingWallpaper = true)
      wallpaperApplier
        .applyWallpaper(state.uriString, state.blurPercent, target)
        .onSuccess { _events.emit("Wallpaper updated successfully") }
        .onFailure { err ->
          _events.emit(
            "Could not apply wallpaper: ${err.localizedMessage ?: "Unknown error"}"
          )
        }
      _uiState.value = _uiState.value.copy(isApplyingWallpaper = false)
    }
  }

  class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return BlurEditorViewModel(
        blurEngine = container.blurEngine,
        wallpaperApplier = container.wallpaperApplier,
      ) as T
    }
  }
}
