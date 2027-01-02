package com.orthophonie.app.ui.screens.memory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.testTag
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.MemorySpanSessionState
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.usecase.MemorySpanSessionEngine
import com.orthophonie.app.domain.usecase.SessionConfig
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.components.CarryoverPromptCard
import com.orthophonie.app.ui.components.ExerciseBackButton
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.random.Random

internal const val MEMORY_LISTEN_BUTTON_TAG = "memory_listen_button"
internal const val MEMORY_LISTENING_TAG = "memory_listening"
internal const val MEMORY_REPLAY_BUTTON_TAG = "memory_replay_button"
internal const val MEMORY_NEXT_BUTTON_TAG = "memory_next_button"
internal const val MEMORY_OPTION_TAG_PREFIX = "memory_option_"
internal const val MEMORY_SLOT_TAG_PREFIX = "memory_slot_"
internal const val MEMORY_SUMMARY_TAG = "memory_summary"
internal const val MEMORY_FEEDBACK_REPLAY_TAG = "memory_feedback_replay"

/** Owns one serial-recall session (`target.vwm_visual_anchored_span`) for as long as it is on screen. */
@Composable
fun MemorySpanRoute(
  speechPrompter: SpeechPrompter,
  selectedRoundCount: Int,
  random: Random,
  onRoundEvaluated: (pillarId: PillarId, firstTrySuccess: Boolean) -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
) {
  fun newSession() =
    MemorySpanSessionEngine.createSession(
      words = LexiconWordId.entries,
      random = random,
      sessionConfig = SessionConfig(roundCount = selectedRoundCount),
    )
  var session by remember { mutableStateOf(newSession()) }

  MemorySpanSessionScreen(
    sessionState = session,
    speechPrompter = speechPrompter,
    onSelectWord = { wordId ->
      val result = MemorySpanSessionEngine.submitSelection(session, wordId)
      session = result.state
      val round = result.state.currentRound
      if (!result.wasIgnored && round != null && round.isCompleted) {
        onRoundEvaluated(PillarId.VERBAL_WORKING_MEMORY, !round.hadIncorrectAttempt)
      }
    },
    onNextRound = { session = MemorySpanSessionEngine.advanceToNextRound(session) },
    onRestartSession = { session = newSession() },
    onNavigateBack = onNavigateBack,
    modifier = modifier,
    contentPadding = contentPadding,
  )
}

@Composable
fun MemorySpanSessionScreen(
  sessionState: MemorySpanSessionState,
  speechPrompter: SpeechPrompter,
  onSelectWord: (LexiconWordId) -> Unit,
  onNextRound: () -> Unit,
  onRestartSession: () -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
) {
  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sectionGap),
  ) {
    ExerciseBackButton(label = stringResource(R.string.memory_span_back), onClick = onNavigateBack)

    val round = sessionState.currentRound
    when {
      sessionState.isSessionFinished || round == null -> {
        MemorySummary(sessionState, onRestartSession, onNavigateBack)
      }

      // shortcut: also true while TTS starts up (brief message after rotation); add a loading state if it shows.
      !speechPrompter.isAvailable -> {
        NoVoiceMessage()
      }

      else -> {
        MemoryRound(round, speechPrompter, onSelectWord, onNextRound)
      }
    }
  }
}

@Composable
private fun NoVoiceMessage() {
  AppElevatedCard(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = stringResource(R.string.memory_span_no_voice),
      style = MaterialTheme.typography.titleMedium,
    )
    Text(
      text = stringResource(R.string.memory_span_no_voice_help),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun MemorySummary(
  sessionState: MemorySpanSessionState,
  onRestartSession: () -> Unit,
  onNavigateBack: () -> Unit,
) {
  val spacing = AppTheme.spacing
  AppElevatedCard(modifier = Modifier.fillMaxWidth().testTag(MEMORY_SUMMARY_TAG)) {
    AppSectionHeader(
      title = stringResource(R.string.memory_span_summary_title),
      subtitle = stringResource(R.string.memory_span_summary_subtitle, sessionState.rounds.count { it.isCompleted }),
    )
    AppPrimaryButton(
      text = stringResource(R.string.memory_span_restart),
      onClick = onRestartSession,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedButton(
      onClick = onNavigateBack,
      modifier = Modifier.fillMaxWidth().heightIn(min = spacing.minTouchTarget),
      shape = MaterialTheme.shapes.medium,
    ) {
      Text(text = stringResource(R.string.memory_span_back), style = MaterialTheme.typography.labelLarge)
    }
  }

  sessionState.rounds
    .firstNotNullOfOrNull { CarryoverPromptCatalog.findById(it.metadata.generalizationPromptId) }
    ?.let { CarryoverPromptCard(promptId = it) }
}
