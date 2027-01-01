package com.orthophonie.app.ui.screens.memory

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.model.MemorySpanRound
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.audio.speakInTurn
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.ExerciseAdaptiveGrid
import com.orthophonie.app.ui.components.ExerciseFeedbackBanner
import com.orthophonie.app.ui.lexicon.LexiconResourceMapper
import com.orthophonie.app.ui.theme.AppTheme

/** Silence around each presented word. A `Draft` engineering preset, not a clinical value. */
private const val WORD_PAUSE_MS = 1_000L
private const val PLACED_CARD_ALPHA = 0.38f
private val PresentedImageSize = 160.dp
private val PresentedMinHeight = 240.dp
private val OptionImageSize = 84.dp
private val SlotImageSize = 56.dp
private val OptionMinHeight = 120.dp

private enum class MemoryPhase {
  READY,
  LISTENING,
  ANSWERING,
}

@Composable
internal fun MemoryRound(
  round: MemorySpanRound,
  speechPrompter: SpeechPrompter,
  onSelectWord: (LexiconWordId) -> Unit,
  onNextRound: () -> Unit,
) {
  // Keyed on the sequence too, so a restarted session never inherits the previous round's phase.
  var phase by remember(round.index, round.sequence) { mutableStateOf(MemoryPhase.READY) }
  var lastTapWasWrong by remember(round.index, round.sequence) { mutableStateOf(false) }

  Text(
    text = stringResource(R.string.memory_span_progress, round.index + 1, round.totalRounds),
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
  )

  when (phase) {
    MemoryPhase.READY -> {
      ReadyCard(onListen = { phase = MemoryPhase.LISTENING })
    }

    MemoryPhase.LISTENING -> {
      ListeningCard(
        sequence = round.sequence,
        speechPrompter = speechPrompter,
        onFinished = { heardAll -> phase = if (heardAll) MemoryPhase.ANSWERING else MemoryPhase.READY },
      )
    }

    MemoryPhase.ANSWERING -> {
      AnswerContent(
        round = round,
        lastTapWasWrong = lastTapWasWrong,
        onReplay = { phase = MemoryPhase.LISTENING },
        onSelectWord = { wordId ->
          lastTapWasWrong = wordId != round.sequence.getOrNull(round.placedCount)
          onSelectWord(wordId)
        },
        onNextRound = onNextRound,
      )
    }
  }
}

@Composable
private fun ReadyCard(onListen: () -> Unit) {
  AppElevatedCard(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = stringResource(R.string.memory_span_instruction),
      style = MaterialTheme.typography.titleMedium,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )
    AppPrimaryButton(
      text = stringResource(R.string.memory_span_listen),
      onClick = onListen,
      modifier = Modifier.fillMaxWidth().testTag(MEMORY_LISTEN_BUTTON_TAG),
    )
  }
}

/** Presents the words one at a time. Hidden from TalkBack so it does not talk over the app's voice. */
@Composable
private fun ListeningCard(
  sequence: List<LexiconWordId>,
  speechPrompter: SpeechPrompter,
  onFinished: (heardAll: Boolean) -> Unit,
) {
  val labels = sequence.map { wordLabel(it) }
  var shownIndex by remember { mutableStateOf<Int?>(null) }
  val currentOnFinished by rememberUpdatedState(onFinished)

  LaunchedEffect(sequence) {
    currentOnFinished(speechPrompter.speakInTurn(labels, WORD_PAUSE_MS) { shownIndex = it })
  }
  // Words missed while the app is in the background are presented again from the start.
  LifecycleEventEffect(Lifecycle.Event.ON_STOP) { currentOnFinished(false) }

  AppElevatedCard(
    modifier = Modifier.fillMaxWidth().clearAndSetSemantics { testTag = MEMORY_LISTENING_TAG },
  ) {
    Text(
      text = stringResource(R.string.memory_span_listening),
      style = MaterialTheme.typography.titleMedium,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )
    Column(
      modifier = Modifier.fillMaxWidth().heightIn(min = PresentedMinHeight),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      shownIndex?.let { WordPicture(sequence[it], PresentedImageSize) }
    }
  }
}

@Composable
private fun AnswerContent(
  round: MemorySpanRound,
  lastTapWasWrong: Boolean,
  onReplay: () -> Unit,
  onSelectWord: (LexiconWordId) -> Unit,
  onNextRound: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT

  Text(
    text = stringResource(R.string.memory_span_answer_instruction),
    style = MaterialTheme.typography.titleMedium,
  )
  OrderSlots(round)
  RoundFeedback(round, lastTapWasWrong)

  val cards = round.options.filterNot { it in round.eliminatedOptionIds }
  ExerciseAdaptiveGrid(
    items = cards,
    columns = if (isWide) round.options.size else 2,
    itemGap = spacing.itemGap,
  ) { wordId, itemModifier ->
    OptionCard(
      wordId = wordId,
      isPlaced = wordId in round.placedWordIds,
      onClick = { onSelectWord(wordId) },
      modifier = itemModifier.testTag("$MEMORY_OPTION_TAG_PREFIX${wordId.name}"),
    )
  }

  FilledTonalButton(
    onClick = onReplay,
    modifier = Modifier.heightIn(min = spacing.minTouchTarget).testTag(MEMORY_REPLAY_BUTTON_TAG),
    shape = MaterialTheme.shapes.medium,
  ) {
    Icon(painter = painterResource(R.drawable.ic_speaker), contentDescription = null)
    Spacer(modifier = Modifier.width(spacing.xs))
    Text(text = stringResource(R.string.memory_span_replay), style = MaterialTheme.typography.labelLarge)
  }

  if (round.isCompleted) {
    val isLast = round.index + 1 >= round.totalRounds
    AppPrimaryButton(
      text = stringResource(if (isLast) R.string.memory_span_finish else R.string.memory_span_next),
      onClick = onNextRound,
      modifier = Modifier.fillMaxWidth().testTag(MEMORY_NEXT_BUTTON_TAG),
    )
  }
}

/** One numbered slot per word; filled slots show the sequence in the right order. */
@Composable
private fun OrderSlots(round: MemorySpanRound) {
  val spacing = AppTheme.spacing
  Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
    round.sequence.indices.forEach { index ->
      val position = index + 1
      val wordId = round.placedWordIds.getOrNull(index)
      val description =
        if (wordId == null) {
          stringResource(R.string.memory_span_slot_empty_cd, position)
        } else {
          stringResource(R.string.memory_span_slot_filled_cd, position, wordLabel(wordId))
        }
      OutlinedCard(
        modifier =
          Modifier
            .weight(1f)
            .testTag("$MEMORY_SLOT_TAG_PREFIX$position")
            .clearAndSetSemantics { contentDescription = description },
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().heightIn(min = OptionMinHeight).padding(spacing.xs),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(text = position.toString(), style = MaterialTheme.typography.labelLarge)
          wordId?.let { WordPicture(it, SlotImageSize) }
        }
      }
    }
  }
}

@Composable
private fun RoundFeedback(
  round: MemorySpanRound,
  lastTapWasWrong: Boolean,
) {
  val text =
    when {
      round.isCompleted -> {
        val words = round.sequence.map { wordLabel(it) }.joinToString()
        stringResource(R.string.memory_span_success, words)
      }

      !lastTapWasWrong -> {
        return
      }

      round.placedCount == 0 -> {
        stringResource(R.string.memory_span_retry_first)
      }

      else -> {
        stringResource(R.string.memory_span_retry_later, round.placedCount + 1)
      }
    }
  ExerciseFeedbackBanner(
    text = text,
    isPositive = round.isCompleted,
    // Merged so the live region node carries the text TalkBack has to announce.
    modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
  )
}

@Composable
private fun OptionCard(
  wordId: LexiconWordId,
  isPlaced: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val label = wordLabel(wordId)
  val description = if (isPlaced) stringResource(R.string.memory_span_placed_card_cd, label) else label
  OutlinedCard(
    onClick = onClick,
    enabled = !isPlaced,
    modifier =
      modifier
        .heightIn(min = OptionMinHeight)
        .alpha(if (isPlaced) PLACED_CARD_ALPHA else 1f)
        .semantics(mergeDescendants = true) { contentDescription = description },
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(AppTheme.spacing.md),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      WordPicture(wordId, OptionImageSize)
    }
  }
}

@Composable
private fun WordPicture(
  wordId: LexiconWordId,
  imageSize: Dp,
) {
  Image(
    painter = painterResource(LexiconResourceMapper.wordResources(wordId).illustrationRes),
    contentDescription = null,
    modifier = Modifier.size(imageSize),
  )
  Text(
    text = wordLabel(wordId),
    style = MaterialTheme.typography.titleLarge,
    fontWeight = FontWeight.Medium,
    textAlign = TextAlign.Center,
  )
}

@Composable
private fun wordLabel(wordId: LexiconWordId): String =
  stringResource(LexiconResourceMapper.wordResources(wordId).labelRes)
