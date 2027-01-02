package com.orthophonie.app.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import com.orthophonie.app.domain.model.LexiconThemeId

enum class ExercisesSubRoute {
  OVERVIEW,
  LEXICON_THEMES,
  LEXICON_SESSION,
  MORPHOSYNTAX_MODES,
  MORPHOSYNTAX_SESSION,
  MORPHOSYNTAX_DESCRIBE_SESSION,
  MORPHOSYNTAX_VOICE_SESSION,
  MEMORY_SESSION,
}

data class ExercisesUiState(
  val subRoute: ExercisesSubRoute = ExercisesSubRoute.OVERVIEW,
  val lexiconThemeId: LexiconThemeId? = null,
  val receptiveSession: GuessWhoSessionState? = null,
  val describeSession: GuessWhoDescribeSessionState? = null,
  val voiceSession: GuessWhoVoiceSessionState? = null,
)

/**
 * Holds the Exercises tab state across configuration and width changes. In memory only, never persisted
 * (ADR 0011): the voice session contains what the person said.
 */
class ExercisesViewModel : ViewModel() {
  var uiState: ExercisesUiState by mutableStateOf(ExercisesUiState())
    private set

  /** The mode picker cannot resume a Guess Who session, so showing it discards them, transcripts included. */
  fun show(subRoute: ExercisesSubRoute) {
    uiState =
      if (subRoute == ExercisesSubRoute.MORPHOSYNTAX_MODES) {
        uiState.copy(subRoute = subRoute, receptiveSession = null, describeSession = null, voiceSession = null)
      } else {
        uiState.copy(subRoute = subRoute)
      }
  }

  fun openLexiconSession(themeId: LexiconThemeId) {
    uiState = uiState.copy(subRoute = ExercisesSubRoute.LEXICON_SESSION, lexiconThemeId = themeId)
  }

  fun updateReceptiveSession(session: GuessWhoSessionState) {
    uiState = uiState.copy(receptiveSession = session)
  }

  fun updateDescribeSession(session: GuessWhoDescribeSessionState) {
    uiState = uiState.copy(describeSession = session)
  }

  fun updateVoiceSession(session: GuessWhoVoiceSessionState) {
    uiState = uiState.copy(voiceSession = session)
  }

  /** Leaving the Exercises tab discards everything, so coming back starts at the overview. */
  fun leaveTab() {
    uiState = ExercisesUiState()
  }
}
