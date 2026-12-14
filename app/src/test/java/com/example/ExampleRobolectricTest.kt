package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.blur.BlurEngine
import com.example.blur.StackBlurProcessor
import com.example.core.LocalSortOrder
import com.example.core.OnlineCategory
import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
import com.example.data.db.AppDatabase
import com.example.data.db.CachedOnlineEntity
import com.example.data.db.FavoritesRepository
import com.example.data.db.RecentlyViewedRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  private fun dismissOnboardingIfShown() {
    composeTestRule.waitForIdle()
    val onboardingCta = composeTestRule.onAllNodesWithTag("onboarding_get_started")
    if (onboardingCta.fetchSemanticsNodes().isNotEmpty()) {
      composeTestRule.onNodeWithTag("onboarding_get_started").performClick()
      composeTestRule.waitForIdle()
    }
  }

  @Test
  fun `app name matches Lumina`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Lumina", appName)
  }

  @Test
  fun `stack blur produces distinct blurred bitmap without mutating source`() {
    val source = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
    source.eraseColor(Color.BLACK)
    source.setPixel(16, 16, Color.WHITE)

    val zeroBlur = StackBlurProcessor.blur(source, 0)
    assertEquals(Color.WHITE, zeroBlur.getPixel(16, 16))
    assertEquals(Color.BLACK, zeroBlur.getPixel(0, 0))

    val blurred = StackBlurProcessor.blur(source, 6)
    // Original bitmap must remain unmodified
    assertEquals(Color.WHITE, source.getPixel(16, 16))
    assertEquals(Color.BLACK, source.getPixel(15, 16))
    // Blurred bitmap spreads energy to neighbor pixels
    assertNotEquals(Color.WHITE, blurred.getPixel(16, 16))
    assertNotEquals(Color.BLACK, blurred.getPixel(15, 16))
  }

  @Test
  fun `favorites repository persists and toggles wallpaper items`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db =
      Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    try {
      val repo = FavoritesRepository(db.favoriteDao())
      val item =
        WallpaperItem(
          id = "test_1",
          uriString = "content://media/external/images/media/1",
          title = "Aurora",
          subtitle = "Camera",
          width = 1440,
          height = 2560,
          source = WallpaperSource.LOCAL,
          attributionUrl = "https://example.com/aurora",
        )

      val added = repo.toggleFavorite(item)
      assertTrue(added)
      val saved = repo.favorites.first()
      assertEquals(1, saved.size)
      assertEquals("https://example.com/aurora", saved.first().attributionUrl)
      assertTrue("test_1" in repo.favoriteIds.first())

      val removed = repo.toggleFavorite(item)
      assertFalse(removed)
      assertTrue(repo.favorites.first().isEmpty())
    } finally {
      db.close()
    }
  }

  @Test
  fun `recently viewed and online cache daos store and retrieve items`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db =
      Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    try {
      val recentRepo = RecentlyViewedRepository(db.recentlyViewedDao())
      val firstItem =
        WallpaperItem(
          id = "recent_1",
          uriString = "https://example.com/1.jpg",
          title = "Ridge",
          subtitle = "Alex",
          source = WallpaperSource.ONLINE,
        )
      val secondItem =
        WallpaperItem(
          id = "recent_2",
          uriString = "https://example.com/2.jpg",
          title = "Ocean",
          subtitle = "Sam",
          source = WallpaperSource.ONLINE,
        )
      recentRepo.recordViewed(firstItem)
      recentRepo.recordViewed(secondItem)
      val recents = recentRepo.recentlyViewed.first()
      assertEquals(2, recents.size)
      assertTrue(recents.any { it.id == "recent_1" } && recents.any { it.id == "recent_2" })

      val cachedDao = db.cachedOnlineDao()
      cachedDao.insertAll(
        listOf(
          CachedOnlineEntity(
            id = "cache_1",
            categoryKey = "cat_NATURE",
            uriString = "https://example.com/nature.jpg",
            thumbnailUriString = "https://example.com/nature_thumb.jpg",
            title = "Forest",
            subtitle = "Nature",
            width = 1920,
            height = 1080,
            sizeBytes = 1024L,
            mimeType = "image/jpeg",
            attributionUrl = "https://wallhaven.cc/w/cache_1",
            cachedAtMillis = 100L,
          )
        )
      )
      val cached = cachedDao.getByCategory("cat_NATURE")
      assertEquals(1, cached.size)
      assertEquals("Forest", cached.first().title)
    } finally {
      db.close()
    }
  }

  @Test
  fun `online category and blur cache stats expose expected defaults`() = runTest {
    assertTrue(OnlineCategory.entries.size >= 8)
    assertEquals("", OnlineCategory.ALL.query)
    assertEquals("mountains", OnlineCategory.MOUNTAINS.query)
    assertEquals(LocalSortOrder.NEWEST, LocalSortOrder.entries.first())

    val context = ApplicationProvider.getApplicationContext<Context>()
    val stats = BlurEngine(context).getCacheStats()
    assertTrue(stats.totalBytes >= 0L)
    assertEquals(stats.thumbnailCacheBytes + stats.blurCacheBytes, stats.totalBytes)
  }

  @Test
  fun `onboarding dismisses and bottom navigation switches across all tabs and settings dialog`() {
    dismissOnboardingIfShown()
    composeTestRule.onNodeWithText("Local Gallery").assertIsDisplayed()
    composeTestRule.onNodeWithTag("local_sort_button").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_online").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("online_search_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("online_category_row").assertIsDisplayed()
    composeTestRule.onNodeWithTag("online_category_mountains").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_favorite").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("No Favorites Yet").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_settings").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("APPEARANCE").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasText("Clear Cache"))
    composeTestRule.onNodeWithTag("settings_clear_cache").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("confirm_clear_cache_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasText("On-Device Privacy"))
    composeTestRule.onNodeWithText("On-Device Privacy").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_local").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Local Gallery").assertIsDisplayed()
  }
}
