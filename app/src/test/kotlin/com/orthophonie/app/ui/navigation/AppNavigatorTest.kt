package com.orthophonie.app.ui.navigation

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import org.junit.Test

class AppNavigatorTest {
  @Test
  fun `Given a fresh app, When the navigator is created, Then Home is shown with nothing to go back to`() {
    // Arrange
    val initialDestination: AppDestination = AppDestination.HOME

    // Act
    val navigator: AppNavigator = AppNavigator(initialDestination)

    // Assert
    navigator.currentDestination shouldBe AppDestination.HOME
    navigator.canNavigateBack.shouldBeFalse()
  }

  @Test
  fun `Given Home is shown, When Exercises is opened, Then it is stacked on Home and can be left`() {
    // Arrange
    val navigator: AppNavigator = AppNavigator()

    // Act
    navigator.navigateTo(AppDestination.EXERCISES)

    // Assert
    navigator.currentDestination shouldBe AppDestination.EXERCISES
    navigator.canNavigateBack.shouldBeTrue()
    navigator.backStack.shouldContainExactly(AppDestination.HOME, AppDestination.EXERCISES)
  }

  @Test
  fun `Given Exercises is shown, When Exercises is opened again, Then it is not stacked twice`() {
    // Arrange
    val navigator: AppNavigator = givenNavigatorShowing(AppDestination.EXERCISES)

    // Act
    navigator.navigateTo(AppDestination.EXERCISES)

    // Assert
    navigator.backStack.shouldContainExactly(AppDestination.HOME, AppDestination.EXERCISES)
  }

  @Test
  fun `Given Exercises is shown, When Profile is opened, Then Home stays the only screen behind it`() {
    // Arrange
    val navigator: AppNavigator = givenNavigatorShowing(AppDestination.EXERCISES)

    // Act
    navigator.navigateTo(AppDestination.PROFILE)

    // Assert
    navigator.currentDestination shouldBe AppDestination.PROFILE
    navigator.backStack.shouldContainExactly(AppDestination.HOME, AppDestination.PROFILE)
  }

  @Test
  fun `Given Profile is shown, When Settings is opened, Then Home stays the only screen behind it`() {
    // Arrange
    val navigator: AppNavigator = givenNavigatorShowing(AppDestination.PROFILE)

    // Act
    navigator.navigateTo(AppDestination.SETTINGS)

    // Assert
    navigator.currentDestination shouldBe AppDestination.SETTINGS
    navigator.backStack.shouldContainExactly(AppDestination.HOME, AppDestination.SETTINGS)
  }

  @Test
  fun `Given Settings is shown, When going back, Then Home is shown with nothing to go back to`() {
    // Arrange
    val navigator: AppNavigator = givenNavigatorShowing(AppDestination.SETTINGS)

    // Act
    val wentBack: Boolean = navigator.navigateBack()

    // Assert
    wentBack.shouldBeTrue()
    navigator.currentDestination shouldBe AppDestination.HOME
    navigator.canNavigateBack.shouldBeFalse()
  }

  @Test
  fun `Given Home is shown, When going back, Then the navigator declines`() {
    // Arrange
    val navigator: AppNavigator = AppNavigator()

    // Act
    val wentBack: Boolean = navigator.navigateBack()

    // Assert
    wentBack.shouldBeFalse()
  }

  private fun givenNavigatorShowing(destination: AppDestination): AppNavigator =
    AppNavigator().apply { navigateTo(destination) }
}
