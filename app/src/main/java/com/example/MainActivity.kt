package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.ThemeMode
import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
import com.example.ui.blur.BlurEditorScreen
import com.example.ui.blur.BlurEditorViewModel
import com.example.ui.components.FirstLaunchOnboardingDialog
import com.example.ui.components.GlassBottomNavBar
import com.example.ui.components.LuminaAmbientBackdrop
import com.example.ui.components.MainTab
import com.example.ui.components.PhotoActionsSheet
import com.example.ui.components.WallpaperDetailsSheet
import com.example.ui.components.WallpaperTargetSheet
import com.example.ui.gallery.FavoriteGalleryScreen
import com.example.ui.gallery.GalleryViewModel
import com.example.ui.gallery.LocalGalleryScreen
import com.example.ui.gallery.OnlineGalleryScreen
import com.example.ui.preview.WallpaperPreviewScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.LuminaTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val container = (application as LuminaApplication).container

    setContent {
      val settingsViewModel: SettingsViewModel =
        viewModel(factory = SettingsViewModel.Factory(container))
      val userSettings by settingsViewModel.userSettings.collectAsStateWithLifecycle()

      val isDark =
        when (userSettings.themeMode) {
          ThemeMode.DARK -> true
          ThemeMode.LIGHT -> false
          ThemeMode.SYSTEM -> isSystemInDarkTheme()
        }

      LaunchedEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle =
            if (isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
          navigationBarStyle =
            if (isDark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
      }

      LuminaTheme(themeMode = userSettings.themeMode) {
        LuminaApp(
          container = container,
          settingsViewModel = settingsViewModel,
        )
      }
    }
  }
}

@Composable
private fun LuminaApp(
  container: AppContainer,
  settingsViewModel: SettingsViewModel,
) {
  val galleryViewModel: GalleryViewModel =
    viewModel(factory = GalleryViewModel.Factory(container))

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val localSyncState by galleryViewModel.localSyncState.collectAsStateWithLifecycle()
  val onlineState by galleryViewModel.onlineState.collectAsStateWithLifecycle()
  val favorites by galleryViewModel.favorites.collectAsStateWithLifecycle()
  val favoriteIds by galleryViewModel.favoriteIds.collectAsStateWithLifecycle()
  val recentlyViewed by galleryViewModel.recentlyViewed.collectAsStateWithLifecycle()
  val isApplyingWallpaper by galleryViewModel.isApplyingWallpaper.collectAsStateWithLifecycle()
  val isDownloading by galleryViewModel.isDownloading.collectAsStateWithLifecycle()
  val blurMap by galleryViewModel.blurMap.collectAsStateWithLifecycle()
  val userSettings by settingsViewModel.userSettings.collectAsStateWithLifecycle()
  val cacheStats by settingsViewModel.cacheStats.collectAsStateWithLifecycle()

  // Hoisted grid states to preserve exact scroll positions across tabs & previews
  val localGridState = rememberLazyGridState()
  val onlineGridState = rememberLazyGridState()
  val favoriteGridState = rememberLazyGridState()

  val snackbarHostState = remember { SnackbarHostState() }

  // Refresh permissions & local sync automatically when returning from Android System Settings
  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        galleryViewModel.onPermissionUpdated()
        settingsViewModel.refreshPermissions()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(Unit) {
    galleryViewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
  }
  LaunchedEffect(Unit) {
    settingsViewModel.events.collect { message -> snackbarHostState.showSnackbar(message) }
  }

  var longPressedItem by remember { mutableStateOf<WallpaperItem?>(null) }
  var detailsItem by remember { mutableStateOf<WallpaperItem?>(null) }
  var pendingWallpaperItem by remember { mutableStateOf<WallpaperItem?>(null) }

  val activeTab =
    when (currentRoute) {
      MainTab.ONLINE.route -> MainTab.ONLINE
      MainTab.LOCAL.route -> MainTab.LOCAL
      MainTab.FAVORITE.route -> MainTab.FAVORITE
      MainTab.SETTINGS.route -> MainTab.SETTINGS
      else -> null
    }

  val openPreview: (WallpaperItem) -> Unit = { item ->
    galleryViewModel.recordRecentlyViewed(item)
    val encodedId = Uri.encode(item.id)
    navController.navigate("preview/$encodedId")
  }

  val openBlurEditor: (WallpaperItem) -> Unit = { item ->
    galleryViewModel.recordRecentlyViewed(item)
    val encodedId = Uri.encode(item.id)
    navController.navigate("blur/$encodedId")
  }

  LuminaAmbientBackdrop {
    NavHost(
      navController = navController,
      startDestination = MainTab.LOCAL.route,
      enterTransition = { fadeIn() },
      exitTransition = { fadeOut() },
      modifier = Modifier.fillMaxSize(),
    ) {
      composable(MainTab.ONLINE.route) {
        OnlineGalleryScreen(
          state = onlineState,
          favoriteIds = favoriteIds,
          gridState = onlineGridState,
          onEnsureLoaded = galleryViewModel::ensureOnlineLoaded,
          onSearchQueryChanged = galleryViewModel::onSearchQueryChanged,
          onSearchSubmit = galleryViewModel::submitOnlineSearch,
          onSelectCategory = galleryViewModel::selectOnlineCategory,
          onRefresh = galleryViewModel::refreshOnlineGallery,
          onLoadMore = galleryViewModel::loadMoreOnline,
          onOpenPreview = openPreview,
          onLongPressItem = { longPressedItem = it },
          onToggleFavorite = galleryViewModel::toggleFavorite,
        )
      }

      composable(MainTab.LOCAL.route) {
        LocalGalleryScreen(
          syncState = localSyncState,
          favoriteIds = favoriteIds,
          gridState = localGridState,
          onPermissionResult = galleryViewModel::onPermissionUpdated,
          onToggleSortOrder = galleryViewModel::toggleLocalSortOrder,
          onRefresh = galleryViewModel::refreshLocalGallery,
          onPickedPhotos = galleryViewModel::onPickedPhotos,
          onOpenPreview = openPreview,
          onLongPressItem = { longPressedItem = it },
          onToggleFavorite = galleryViewModel::toggleFavorite,
        )
      }

      composable(MainTab.FAVORITE.route) {
        FavoriteGalleryScreen(
          favorites = favorites,
          recentlyViewed = recentlyViewed,
          gridState = favoriteGridState,
          onOpenPreview = openPreview,
          onLongPressItem = { longPressedItem = it },
          onToggleFavorite = galleryViewModel::toggleFavorite,
        )
      }

      composable(MainTab.SETTINGS.route) {
        SettingsScreen(
          userSettings = userSettings,
          syncState = localSyncState,
          cacheStats = cacheStats,
          onSelectTheme = settingsViewModel::setThemeMode,
          onRefreshSync = settingsViewModel::refreshLocalGallery,
          onClearCache = settingsViewModel::clearCache,
          onRefreshCacheStats = settingsViewModel::refreshCacheStats,
        )
      }

      composable(
        route = "preview/{itemId}",
        arguments = listOf(navArgument("itemId") { type = NavType.StringType }),
      ) { entry ->
        val rawId = Uri.decode(entry.arguments?.getString("itemId").orEmpty())
        val item = galleryViewModel.findWallpaperById(rawId)
        if (item == null) {
          LaunchedEffect(Unit) { navController.popBackStack() }
        } else {
          val blurPercent = blurMap[item.id] ?: 0
          WallpaperPreviewScreen(
            item = item,
            blurPercent = blurPercent,
            isFavorite = item.id in favoriteIds,
            isApplyingWallpaper = isApplyingWallpaper,
            isDownloading = isDownloading,
            blurEngine = container.blurEngine,
            onBack = { navController.popBackStack() },
            onToggleFavorite = { galleryViewModel.toggleFavorite(item) },
            onDownload = { galleryViewModel.downloadWallpaper(item) },
            onOpenBlurStudio = { openBlurEditor(item) },
            onApplyWallpaper = { target ->
              galleryViewModel.applyWallpaper(item, target, blurPercent)
            },
          )
        }
      }

      composable(
        route = "blur/{itemId}",
        arguments = listOf(navArgument("itemId") { type = NavType.StringType }),
      ) { entry ->
        val rawId = Uri.decode(entry.arguments?.getString("itemId").orEmpty())
        val item = galleryViewModel.findWallpaperById(rawId)
        if (item == null) {
          LaunchedEffect(Unit) { navController.popBackStack() }
        } else {
          val blurEditorViewModel: BlurEditorViewModel =
            viewModel(factory = BlurEditorViewModel.Factory(container))
          val blurUiState by blurEditorViewModel.uiState.collectAsStateWithLifecycle()

          LaunchedEffect(item.id) {
            blurEditorViewModel.init(
              uriString = item.uriString,
              title = item.title,
              initialBlurPercent = blurMap[item.id] ?: 0,
            )
          }

          LaunchedEffect(Unit) {
            blurEditorViewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
          }

          BlurEditorScreen(
            uiState = blurUiState,
            onBlurChange = { percent ->
              blurEditorViewModel.onBlurPercentChanged(percent)
              galleryViewModel.setBlurPercentForItem(item.id, percent)
            },
            onReset = {
              blurEditorViewModel.resetBlur()
              galleryViewModel.setBlurPercentForItem(item.id, 0)
            },
            onApplyBlur = {
              blurEditorViewModel.applyBlur()
              galleryViewModel.setBlurPercentForItem(item.id, blurUiState.blurPercent)
            },
            onSaveBlurredCopy = {
              blurEditorViewModel.saveBlurredCopy(onGallerySaved = galleryViewModel::refreshLocalGallery)
            },
            onSetWallpaper = { target -> blurEditorViewModel.setAsWallpaper(target) },
            onBack = { navController.popBackStack() },
          )
        }
      }
    }

    // Floating Glass Bottom Navigation Bar on top-level tabs
    AnimatedVisibility(
      visible = activeTab != null,
      enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
      exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      if (activeTab != null) {
        GlassBottomNavBar(
          currentTab = activeTab,
          onSelectTab = { tab ->
            if (tab != activeTab) {
              navController.navigate(tab.route) {
                popUpTo(MainTab.LOCAL.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
              }
            }
          },
        )
      }
    }

    // Floating Snackbar feedback
    SnackbarHost(
      hostState = snackbarHostState,
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .padding(bottom = if (activeTab != null) 92.dp else 24.dp, start = 16.dp, end = 16.dp),
    ) { data ->
      val tokens = LocalGlassTokens.current
      Snackbar(
        snackbarData = data,
        shape = RoundedCornerShape(18.dp),
        containerColor = tokens.glassElevated,
      )
    }
  }

  // First-launch onboarding dialog
  if (!userSettings.hasCompletedOnboarding) {
    FirstLaunchOnboardingDialog(onDismiss = settingsViewModel::completeOnboarding)
  }

  // Long-press quick actions bottom sheet
  longPressedItem?.let { item ->
    PhotoActionsSheet(
      item = item,
      isFavorite = item.id in favoriteIds,
      onPreview = { openPreview(item) },
      onCustomizeBlur = { openBlurEditor(item) },
      onShowDetails = { detailsItem = item },
      onDownload =
        if (item.source == WallpaperSource.ONLINE) {
          { galleryViewModel.downloadWallpaper(item) }
        } else {
          null
        },
      onToggleFavorite = { galleryViewModel.toggleFavorite(item) },
      onSetWallpaper = { pendingWallpaperItem = item },
      onDismiss = { longPressedItem = null },
    )
  }

  // Details bottom sheet
  detailsItem?.let { item ->
    WallpaperDetailsSheet(item = item, onDismiss = { detailsItem = null })
  }

  // Set wallpaper target modal triggered from long-press sheet
  pendingWallpaperItem?.let { item ->
    var wasApplying by remember(item.id) { mutableStateOf(false) }
    LaunchedEffect(isApplyingWallpaper) {
      if (isApplyingWallpaper) {
        wasApplying = true
      } else if (wasApplying) {
        wasApplying = false
        pendingWallpaperItem = null
      }
    }
    WallpaperTargetSheet(
      isApplying = isApplyingWallpaper,
      onSelectTarget = { target ->
        galleryViewModel.applyWallpaper(item, target, blurMap[item.id] ?: 0)
      },
      onDismiss = { pendingWallpaperItem = null },
    )
  }
}
