package com.orthophonie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import com.orthophonie.app.ui.navigation.AppDestination
import com.orthophonie.app.ui.navigation.AppNavigationShell
import com.orthophonie.app.ui.navigation.rememberAppNavigator
import com.orthophonie.app.ui.screens.ExercisesScreen
import com.orthophonie.app.ui.screens.HomeScreen
import com.orthophonie.app.ui.screens.SettingsScreen
import com.orthophonie.app.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AppTheme {
        OrthophonAppRoot()
      }
    }
  }
}

@Composable
fun OrthophonAppRoot() {
  val navigator = rememberAppNavigator()
  AppNavigationShell(navigator = navigator) { destination, contentPadding ->
    when (destination) {
      AppDestination.HOME -> {
        HomeScreen(
          onNavigateToExercises = { navigator.navigateTo(AppDestination.EXERCISES) },
          contentPadding = contentPadding,
        )
      }

      AppDestination.EXERCISES -> {
        ExercisesScreen(
          contentPadding = contentPadding,
        )
      }

      AppDestination.SETTINGS -> {
        SettingsScreen(
          contentPadding = contentPadding,
        )
      }
    }
  }
}
