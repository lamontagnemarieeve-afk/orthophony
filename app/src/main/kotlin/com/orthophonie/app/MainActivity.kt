package com.orthophonie.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.computePillarEvaluations
import com.orthophonie.app.ui.audio.rememberSpeechPrompter
import com.orthophonie.app.ui.audio.rememberSpeechRecognizer
import com.orthophonie.app.ui.devmode.rememberDevModeContent
import com.orthophonie.app.ui.navigation.AppDestination
import com.orthophonie.app.ui.navigation.AppNavigationShell
import com.orthophonie.app.ui.navigation.rememberAppNavigator
import com.orthophonie.app.ui.screens.ExercisesScreen
import com.orthophonie.app.ui.screens.ExercisesViewModel
import com.orthophonie.app.ui.screens.HomeScreen
import com.orthophonie.app.ui.screens.ProfileScreen
import com.orthophonie.app.ui.screens.SettingsScreen
import com.orthophonie.app.ui.theme.AppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val exercisesViewModel: ExercisesViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val app = application as OrthophonApplication
    setContent {
      AppTheme {
        val devToolsContent = rememberDevModeContent(app)
        OrthophonAppRoot(
          appContainer = app.appContainer,
          exercisesViewModel = exercisesViewModel,
          devToolsContent = devToolsContent,
        )
      }
    }
  }
}

@Composable
fun OrthophonAppRoot(
  appContainer: AppContainer,
  exercisesViewModel: ExercisesViewModel,
  devToolsContent: (@Composable () -> Unit)? = null,
) {
  val navigator = rememberAppNavigator()
  val appScope = rememberCoroutineScope()
  val evaluationRecords by appContainer.evaluationRepository.records.collectAsState()
  val selectedRoundCount by appContainer.sessionSettingsRepository.roundCount.collectAsState()
  val pillarEvaluations = remember(evaluationRecords) { computePillarEvaluations(evaluationRecords) }

  LaunchedEffect(appContainer.evaluationRepository) {
    appContainer.evaluationRepository.load()
  }
  LaunchedEffect(appContainer.sessionSettingsRepository) {
    appContainer.sessionSettingsRepository.load()
  }

  AppNavigationShell(navigator = navigator) { destination, contentPadding ->
    when (destination) {
      AppDestination.HOME -> {
        HomeScreen(
          onNavigateToExercises = { navigator.navigateTo(AppDestination.EXERCISES) },
          contentPadding = contentPadding,
        )
      }

      AppDestination.EXERCISES -> {
        // A width change or recreation disposes this too, but leaves the destination on EXERCISES.
        DisposableEffect(exercisesViewModel) {
          onDispose {
            if (navigator.currentDestination != AppDestination.EXERCISES) exercisesViewModel.leaveTab()
          }
        }
        ExercisesDestinationContent(
          appContainer = appContainer,
          exercisesViewModel = exercisesViewModel,
          contentPadding = contentPadding,
          selectedRoundCount = selectedRoundCount,
          onRoundEvaluated = { pillarId, firstTrySuccess ->
            appScope.launch {
              appContainer.evaluationRepository.recordRound(pillarId, firstTrySuccess)
            }
          },
        )
      }

      AppDestination.PROFILE -> {
        ProfileScreen(
          evaluations = pillarEvaluations,
          contentPadding = contentPadding,
        )
      }

      AppDestination.SETTINGS -> {
        SettingsScreen(
          contentPadding = contentPadding,
          selectedRoundCount = selectedRoundCount,
          onSelectRoundCount = { count ->
            appScope.launch {
              appContainer.sessionSettingsRepository.setRoundCount(count)
            }
          },
          devToolsContent = devToolsContent,
        )
      }
    }
  }
}

@Composable
private fun ExercisesDestinationContent(
  appContainer: AppContainer,
  exercisesViewModel: ExercisesViewModel,
  contentPadding: PaddingValues,
  selectedRoundCount: Int,
  onRoundEvaluated: (pillarId: PillarId, firstTrySuccess: Boolean) -> Unit,
) {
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
    viewModel = exercisesViewModel,
    contentPadding = contentPadding,
    selectedRoundCount = selectedRoundCount,
    random = appContainer.random,
    onRoundEvaluated = onRoundEvaluated,
  )
}
