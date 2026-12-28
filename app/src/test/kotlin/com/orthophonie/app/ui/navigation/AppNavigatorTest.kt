package com.orthophonie.app.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigatorTest {
  @Test
  fun navigateTo_maintainsSingleRootBackStackAndNavigatesBackToHome() {
    val navigator = AppNavigator()

    assertEquals(AppDestination.HOME, navigator.currentDestination)
    assertFalse(navigator.canNavigateBack)

    navigator.navigateTo(AppDestination.EXERCISES)
    assertEquals(AppDestination.EXERCISES, navigator.currentDestination)
    assertTrue(navigator.canNavigateBack)
    assertEquals(listOf(AppDestination.HOME, AppDestination.EXERCISES), navigator.backStack)

    // Navigating to the current destination does not duplicate entries.
    navigator.navigateTo(AppDestination.EXERCISES)
    assertEquals(listOf(AppDestination.HOME, AppDestination.EXERCISES), navigator.backStack)

    // Switching to another top-level destination keeps Home as the root back target.
    navigator.navigateTo(AppDestination.PROFILE)
    assertEquals(AppDestination.PROFILE, navigator.currentDestination)
    assertEquals(listOf(AppDestination.HOME, AppDestination.PROFILE), navigator.backStack)

    navigator.navigateTo(AppDestination.SETTINGS)
    assertEquals(AppDestination.SETTINGS, navigator.currentDestination)
    assertEquals(listOf(AppDestination.HOME, AppDestination.SETTINGS), navigator.backStack)

    assertTrue(navigator.navigateBack())
    assertEquals(AppDestination.HOME, navigator.currentDestination)
    assertFalse(navigator.canNavigateBack)
    assertFalse(navigator.navigateBack())
  }
}
