package com.orthophonie.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.orthophonie.app.R
import com.orthophonie.app.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test

class HelloWorldScreenTest {
  @get:Rule
  val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun helloWorld_isDisplayed() {
    composeTestRule.setContent {
      AppTheme {
        HelloWorldScreen()
      }
    }

    val expectedHello = composeTestRule.activity.getString(R.string.hello_world)
    composeTestRule.onNodeWithText(expectedHello).assertIsDisplayed()
  }
}
