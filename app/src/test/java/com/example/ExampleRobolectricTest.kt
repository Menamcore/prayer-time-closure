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
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `app name matches Prayer Windows`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Prayer Windows", appName)
  }

  @Test
  fun `today screen renders hero trip and schedule and switches tabs and language`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hero_status_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("trip_checker_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("schedule_section").assertIsDisplayed()

    // Toggle to Arabic
    composeTestRule.onNodeWithTag("language_toggle_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("أوقات إغلاق المحلات").assertIsDisplayed()

    // Toggle back to English
    composeTestRule.onNodeWithTag("language_toggle_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Prayer Windows").assertIsDisplayed()

    // Navigate to Location tab
    composeTestRule.onNodeWithTag("nav_tab_location").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("gps_location_card").assertIsDisplayed()

    // Navigate to Settings tab
    composeTestRule.onNodeWithTag("nav_tab_settings").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("method_settings_card").assertIsDisplayed()
  }
}
