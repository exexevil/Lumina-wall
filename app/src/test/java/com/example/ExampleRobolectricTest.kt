package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.blur.StackBlurProcessor
import com.example.core.WallpaperItem
import com.example.core.WallpaperSource
import com.example.data.db.AppDatabase
import com.example.data.db.FavoritesRepository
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
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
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
        )

      val added = repo.toggleFavorite(item)
      assertTrue(added)
      assertEquals(1, repo.favorites.first().size)
      assertTrue("test_1" in repo.favoriteIds.first())

      val removed = repo.toggleFavorite(item)
      assertFalse(removed)
      assertTrue(repo.favorites.first().isEmpty())
    } finally {
      db.close()
    }
  }

  @Test
  fun `bottom navigation switches across Local Favorite Settings and Online tabs`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Local Gallery").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_favorite").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("No Favorites Yet").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_settings").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("APPEARANCE").assertIsDisplayed()
    composeTestRule.onNodeWithTag("settings_list").performScrollToNode(hasText("On-Device Privacy"))
    composeTestRule.onNodeWithText("On-Device Privacy").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_local").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Local Gallery").assertIsDisplayed()
  }
}
