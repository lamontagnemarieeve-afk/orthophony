package com.orthophonie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.orthophonie.app.ui.audio.rememberSpeechPrompter
import com.orthophonie.app.ui.audio.rememberSpeechRecognizer
import com.orthophonie.app.ui.devmode.rememberDevModeContent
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
    val app = application as OrthophonApplication
    setContent {
      AppTheme {
        val devToolsContent = rememberDevModeContent(app)
        OrthophonAppRoot(
          appContainer = app.appContainer,
          devToolsContent = devToolsContent,
        )
      }
    }
  }
}

@Composable
fun OrthophonAppRoot(
  appContainer: AppContainer,
  devToolsContent: (@Composable () -> Unit)? = null,
) {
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
        val languageTag = stringResource(R.string.morphosyntax_language_tag)
        val morphosyntaxLanguagePack =
          remember(appContainer, languageTag) {
            appContainer.resolveMorphosyntaxLanguagePack(languageTag)
          }
        val speechPrompter =
          rememberSpeechPrompter(
            localeTag = morphosyntaxLanguagePack.defaultSpeechLocale,
            factory = appContainer.speechPrompterFactory,
          )
        val speechRecognizer =
          rememberSpeechRecognizer(
            languageCode = morphosyntaxLanguagePack.languageCode,
            defaultLocale = morphosyntaxLanguagePack.defaultSpeechLocale,
            factory = appContainer.speechRecognizerFactory,
          )
        ExercisesScreen(
          catalogRepository = appContainer.lexiconCatalogRepository,
          guessWhoCatalogRepository = appContainer.guessWhoCatalogRepository,
          morphosyntaxLanguagePack = morphosyntaxLanguagePack,
          speechPrompter = speechPrompter,
          speechRecognizer = speechRecognizer,
          contentPadding = contentPadding,
          random = appContainer.random,
        )
      }

      AppDestination.SETTINGS -> {
        SettingsScreen(
          contentPadding = contentPadding,
          devToolsContent = devToolsContent,
        )
      }
    }
  }
}
