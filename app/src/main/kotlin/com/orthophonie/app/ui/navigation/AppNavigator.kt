package com.orthophonie.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * State holder for top-level navigation with a single-root back stack anchored at [AppDestination.HOME].
 */
@Stable
class AppNavigator(
  initialDestination: AppDestination = AppDestination.HOME,
  initialBackStack: List<AppDestination> = defaultBackStack(initialDestination),
) {
  var backStack: List<AppDestination> by mutableStateOf(
    initialBackStack.ifEmpty { defaultBackStack(initialDestination) },
  )
    private set

  val currentDestination: AppDestination
    get() = backStack.last()

  val canNavigateBack: Boolean
    get() = backStack.size > 1

  fun navigateTo(destination: AppDestination) {
    if (destination == currentDestination) return
    backStack =
      if (destination == AppDestination.HOME) {
        listOf(AppDestination.HOME)
      } else {
        listOf(AppDestination.HOME, destination)
      }
  }

  fun navigateBack(): Boolean {
    if (backStack.size <= 1) return false
    backStack = backStack.dropLast(1)
    return true
  }

  companion object {
    private fun defaultBackStack(initialDestination: AppDestination): List<AppDestination> =
      if (initialDestination == AppDestination.HOME) {
        listOf(AppDestination.HOME)
      } else {
        listOf(AppDestination.HOME, initialDestination)
      }

    val Saver: Saver<AppNavigator, List<String>> =
      Saver(
        save = { navigator -> navigator.backStack.map { it.name } },
        restore = { savedNames ->
          val restoredStack =
            savedNames.mapNotNull { name ->
              AppDestination.entries.firstOrNull { it.name == name }
            }
          AppNavigator(initialBackStack = restoredStack)
        },
      )
  }
}

@Composable
fun rememberAppNavigator(
  initialDestination: AppDestination = AppDestination.HOME,
): AppNavigator =
  rememberSaveable(initialDestination, saver = AppNavigator.Saver) {
    AppNavigator(initialDestination = initialDestination)
  }
