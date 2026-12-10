package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class ExampleRobolectricTest {

  @get:Rule
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Pure Ludo", appName)
  }

  @Test
  fun `only active turn shows die while other corner wells stay empty`() {
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("ludo_board").assertIsDisplayed()
    composeRule.onNodeWithTag("player_pod_red").assertIsDisplayed()
    composeRule.onNodeWithTag("active_die_face_red").assertExists()
    composeRule.onNodeWithTag("active_die_face_green").assertDoesNotExist()
    composeRule.onNodeWithTag("active_die_face_blue").assertDoesNotExist()
    composeRule.onNodeWithTag("active_die_face_yellow").assertDoesNotExist()
    composeRule.onNodeWithTag("sound_toggle_button").assertIsDisplayed()

    // Open Fairness modal
    composeRule.onNodeWithTag("fairness_badge_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("fairness_modal").assertIsDisplayed()
    composeRule.onNodeWithText("100% Pure Luck & Fair RNG").assertIsDisplayed()
    composeRule.onNodeWithTag("close_fairness_button").performClick()
    composeRule.waitForIdle()

    // Open Match Setup modal
    composeRule.onNodeWithTag("setup_match_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("match_setup_modal").assertIsDisplayed()
    composeRule.onNodeWithTag("start_match_button").performClick()
    composeRule.waitForIdle()
  }
}
