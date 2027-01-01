package com.orthophonie.app.ui.screens.lexicon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.LexiconOption
import com.orthophonie.app.domain.model.LexiconRound
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconStepType
import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.model.LexiconWordId
import com.orthophonie.app.domain.usecase.DEFAULT_ROUND_COUNT
import com.orthophonie.app.domain.usecase.LexiconSessionEngine
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.components.AppCategoryChip
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.components.CarryoverPromptCard
import com.orthophonie.app.ui.components.ExerciseAdaptiveGrid
import com.orthophonie.app.ui.components.ExerciseBackButton
import com.orthophonie.app.ui.components.ExerciseFeedbackBanner
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.lexicon.LexiconResourceMapper
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.random.Random

internal const val LEXICON_LISTEN_BUTTON_TAG = "lexicon_listen_button"
internal const val LEXICON_NEXT_BUTTON_TAG = "lexicon_next_button"
internal const val LEXICON_OPTION_TAG_PREFIX = "lexicon_option_"
internal const val LEXICON_SUMMARY_TAG = "lexicon_summary"
internal const val LEXICON_WRITTEN_FALLBACK_TAG = "lexicon_written_fallback"
internal const val LEXICON_FEEDBACK_REPLAY_TAG = "lexicon_feedback_replay"

private val PromptImageSize = 112.dp
private val OptionImageSize = 84.dp
private val SummaryImageSize = 64.dp
private val OptionPictureMinHeight = 120.dp
private val OptionWordMinHeight = 68.dp
private const val ELIMINATED_OPTION_ALPHA = 0.38f
private const val THEME_PREVIEW_COUNT = 3

@Composable
fun LexiconThemePickerScreen(
  themes: List<LexiconTheme>,
  onSelectTheme: (LexiconThemeId) -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  selectedRoundCount: Int = DEFAULT_ROUND_COUNT,
) {
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val spacing = AppTheme.spacing

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    ExerciseBackButton(
      label = stringResource(R.string.lexicon_back_to_exercises),
      onClick = onNavigateBack,
    )

    AppSectionHeader(
      title = stringResource(R.string.lexicon_hub_title),
      subtitle = stringResource(R.string.lexicon_hub_subtitle),
    )

    ExerciseAdaptiveGrid(
      items = themes,
      columns = if (isWide) 2 else 1,
      itemGap = spacing.itemGap,
    ) { theme, itemModifier ->
      LexiconThemeCard(
        theme = theme,
        selectedRoundCount = selectedRoundCount,
        onStart = { onSelectTheme(theme.id) },
        modifier = itemModifier,
      )
    }
  }
}

@Composable
fun LexiconSessionScreen(
  sessionState: LexiconSessionState,
  speechPrompter: SpeechPrompter,
  onSelectOption: (LexiconWordId) -> Unit,
  onNextRound: () -> Unit,
  onRestartSession: () -> Unit,
  onChangeTheme: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
) {
  val spacing = AppTheme.spacing
  val currentRound = sessionState.currentRound

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    ExerciseBackButton(
      label = stringResource(R.string.lexicon_back_to_themes),
      onClick = onChangeTheme,
    )

    if (sessionState.isSessionFinished || currentRound == null) {
      LexiconSessionSummaryContent(
        sessionState = sessionState,
        speechPrompter = speechPrompter,
        onRestartSession = onRestartSession,
        onChangeTheme = onChangeTheme,
      )
    } else {
      LexiconRoundContent(
        round = currentRound,
        stepDownErrorThreshold = sessionState.sessionConfig.stepDownErrorThreshold,
        speechPrompter = speechPrompter,
        onSelectOption = onSelectOption,
        onNextRound = onNextRound,
      )
    }
  }
}

@Composable
private fun LexiconThemeCard(
  theme: LexiconTheme,
  selectedRoundCount: Int,
  onStart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val resources = LexiconResourceMapper.themeResources(theme.id)
  val spacing = AppTheme.spacing

  AppElevatedCard(modifier = modifier) {
    AppCategoryChip(label = stringResource(R.string.exercises_badge_independent))
    Text(
      text = stringResource(resources.titleRes),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = stringResource(resources.descriptionRes),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      theme.words.take(THEME_PREVIEW_COUNT).forEach { word ->
        val wordRes = LexiconResourceMapper.wordResources(word.id)
        Image(
          painter = painterResource(wordRes.illustrationRes),
          contentDescription = null,
          modifier = Modifier.size(44.dp),
        )
      }
    }
    val wordCount = LexiconSessionEngine.newWordCount(selectedRoundCount.coerceAtMost(theme.words.size))
    AppPrimaryButton(
      text = stringResource(R.string.lexicon_start_theme, wordCount),
      onClick = onStart,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun LexiconRoundContent(
  round: LexiconRound,
  stepDownErrorThreshold: Int,
  speechPrompter: SpeechPrompter,
  onSelectOption: (LexiconWordId) -> Unit,
  onNextRound: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val targetWordRes = LexiconResourceMapper.wordResources(round.prompt.targetWordId)
  val targetWordLabel = stringResource(targetWordRes.labelRes)
  val stepType = round.prompt.stepType
  val isAudioOnlyStep = stepType == LexiconStepType.SELECT_PICTURE_FROM_AUDIO
  val isAudioUnavailableOnAudioOnlyStep = !speechPrompter.isAvailable && isAudioOnlyStep
  val showStepDownWrittenFallback =
    isAudioOnlyStep && round.incorrectAttemptCount >= stepDownErrorThreshold

  LaunchedEffect(round.index, round.prompt.targetWordId) {
    speechPrompter.speak(targetWordLabel)
  }

  Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
    Text(
      text = stringResource(R.string.lexicon_progress, round.index + 1, round.totalRounds),
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    LinearProgressIndicator(
      progress = { (round.index + (if (round.isCompleted) 1 else 0)).toFloat() / round.totalRounds },
      modifier = Modifier.fillMaxWidth(),
    )
  }

  AppElevatedCard(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = stringResource(LexiconResourceMapper.instructionRes(stepType)),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    val showWrittenFallback =
      stepType.promptShowsWrittenWord || isAudioUnavailableOnAudioOnlyStep || showStepDownWrittenFallback
    if (stepType.promptShowsPicture || showWrittenFallback) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
      ) {
        if (stepType.promptShowsPicture) {
          Image(
            painter = painterResource(targetWordRes.illustration(round.showsAlternateExemplar)),
            contentDescription = stringResource(R.string.lexicon_word_card_cd, targetWordLabel),
            modifier = Modifier.size(PromptImageSize),
          )
        }
        if (showWrittenFallback) {
          Text(
            text = targetWordLabel,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier =
              Modifier
                .testTag(LEXICON_WRITTEN_FALLBACK_TAG)
                .then(
                  if (showStepDownWrittenFallback && !isAudioUnavailableOnAudioOnlyStep) {
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                  } else {
                    Modifier
                  },
                ),
          )
        }
      }
    }

    val listenCd = stringResource(R.string.lexicon_listen_again_cd)
    FilledTonalButton(
      onClick = { speechPrompter.speak(targetWordLabel) },
      modifier =
        Modifier
          .align(Alignment.CenterHorizontally)
          .heightIn(min = spacing.minTouchTarget)
          .testTag(LEXICON_LISTEN_BUTTON_TAG)
          .semantics { contentDescription = listenCd },
      shape = MaterialTheme.shapes.medium,
      colors =
        ButtonDefaults.filledTonalButtonColors(
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
      Icon(
        painter = painterResource(R.drawable.ic_speaker),
        contentDescription = null,
      )
      Spacer(modifier = Modifier.width(spacing.xs))
      Text(
        text = stringResource(R.string.lexicon_listen_again),
        style = MaterialTheme.typography.labelLarge,
      )
    }

    if (isAudioUnavailableOnAudioOnlyStep) {
      Text(
        text = stringResource(R.string.lexicon_audio_fallback_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    } else if (showStepDownWrittenFallback) {
      Text(
        text = stringResource(R.string.lexicon_step_down_written_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }

  val columns =
    when {
      isWide && round.options.size <= 4 -> if (round.options.size == 4) 2 else round.options.size
      round.options.size >= 4 -> 2
      else -> if (stepType.optionShowsPicture) 2 else 1
    }

  ExerciseAdaptiveGrid(
    items = round.options,
    columns = columns,
    itemGap = spacing.itemGap,
  ) { option, itemModifier ->
    val isEliminated = option.wordId in round.eliminatedOptionIds
    val isWinningCard = round.isCompleted && option.wordId == round.prompt.targetWordId

    LexiconOptionCard(
      option = option,
      showsAlternateExemplar = round.showsAlternateExemplar,
      isEliminated = isEliminated,
      isWinningCard = isWinningCard,
      enabled = !round.isCompleted && !isEliminated,
      onClick = { onSelectOption(option.wordId) },
      modifier = itemModifier.testTag("$LEXICON_OPTION_TAG_PREFIX${option.wordId.name}"),
    )
  }

  LexiconFeedback(round = round, targetWordLabel = targetWordLabel, speechPrompter = speechPrompter)

  if (round.isCompleted) {
    val nextLabel =
      if (round.index + 1 >= round.totalRounds) {
        stringResource(R.string.lexicon_finish_session)
      } else {
        stringResource(R.string.lexicon_next_round)
      }
    AppPrimaryButton(
      text = nextLabel,
      onClick = onNextRound,
      modifier =
        Modifier
          .fillMaxWidth()
          .testTag(LEXICON_NEXT_BUTTON_TAG),
    )
  }
}

/** Result banner, read aloud and replayable; a miss names both the picked word and the one to find. */
@Composable
private fun LexiconFeedback(
  round: LexiconRound,
  targetWordLabel: String,
  speechPrompter: SpeechPrompter,
) {
  // The set keeps insertion order, so the last element is the latest miss.
  val missedId = round.eliminatedOptionIds.lastOrNull()
  val text =
    when {
      round.isCompleted -> {
        stringResource(R.string.lexicon_feedback_correct, targetWordLabel)
      }

      missedId != null -> {
        val missedLabel = stringResource(LexiconResourceMapper.wordResources(missedId).labelRes)
        stringResource(R.string.lexicon_feedback_retry, missedLabel, targetWordLabel)
      }

      else -> {
        return
      }
    }

  LaunchedEffect(round.index, round.incorrectAttemptCount, round.isCompleted) {
    speechPrompter.speak(text)
  }

  ExerciseFeedbackBanner(
    text = text,
    isPositive = round.isCompleted,
    onReplayClick = { speechPrompter.speak(text) },
    replayContentDescription = stringResource(R.string.lexicon_feedback_replay_cd),
    replayTestTag = LEXICON_FEEDBACK_REPLAY_TAG,
  )
}

@Composable
private fun LexiconOptionCard(
  option: LexiconOption,
  showsAlternateExemplar: Boolean,
  isEliminated: Boolean,
  isWinningCard: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  val wordRes = LexiconResourceMapper.wordResources(option.wordId)
  val wordLabel = stringResource(wordRes.labelRes)
  val cardCd =
    if (isEliminated) {
      stringResource(R.string.lexicon_word_eliminated_cd, wordLabel)
    } else {
      stringResource(R.string.lexicon_word_card_cd, wordLabel)
    }

  val containerColor =
    when {
      isWinningCard -> MaterialTheme.colorScheme.primaryContainer
      isEliminated -> MaterialTheme.colorScheme.surfaceVariant
      else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
  val borderColor =
    when {
      isWinningCard -> MaterialTheme.colorScheme.primary
      isEliminated -> MaterialTheme.colorScheme.outlineVariant
      else -> MaterialTheme.colorScheme.outline
    }
  val minHeight = if (option.showPicture) OptionPictureMinHeight else OptionWordMinHeight

  OutlinedCard(
    onClick = onClick,
    enabled = enabled,
    modifier =
      modifier
        .heightIn(min = minHeight)
        .alpha(if (isEliminated) ELIMINATED_OPTION_ALPHA else 1f)
        .semantics(mergeDescendants = true) { contentDescription = cardCd },
    shape = MaterialTheme.shapes.large,
    border = BorderStroke(width = if (isWinningCard) 2.dp else 1.dp, color = borderColor),
    colors =
      CardDefaults.outlinedCardColors(
        containerColor = containerColor,
        disabledContainerColor = containerColor,
      ),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(spacing.md),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(spacing.xs, Alignment.CenterVertically),
    ) {
      if (option.showPicture) {
        Image(
          painter = painterResource(wordRes.illustration(showsAlternateExemplar)),
          contentDescription = null,
          modifier = Modifier.size(OptionImageSize),
        )
      }
      if (option.showWrittenWord) {
        Text(
          text = wordLabel,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Medium,
          color =
            if (isWinningCard) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.onSurface
            },
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun LexiconSessionSummaryContent(
  sessionState: LexiconSessionState,
  speechPrompter: SpeechPrompter,
  onRestartSession: () -> Unit,
  onChangeTheme: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val practicedWords = sessionState.practicedWordIds.distinct()

  AppElevatedCard(
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag(LEXICON_SUMMARY_TAG),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
      Icon(
        painter = painterResource(R.drawable.ic_check_circle),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(32.dp),
      )
      AppSectionHeader(
        title = stringResource(R.string.lexicon_summary_title),
        subtitle = stringResource(R.string.lexicon_summary_subtitle, practicedWords.size),
      )
    }

    ExerciseAdaptiveGrid(
      items = practicedWords,
      columns = if (isWide) 3 else 2,
      itemGap = spacing.sm,
    ) { wordId, itemModifier ->
      val wordRes = LexiconResourceMapper.wordResources(wordId)
      val wordLabel = stringResource(wordRes.labelRes)
      OutlinedCard(
        onClick = { speechPrompter.speak(wordLabel) },
        modifier =
          itemModifier
            .heightIn(min = spacing.minTouchTarget)
            .semantics(mergeDescendants = true) {
              contentDescription = wordLabel
            },
        shape = MaterialTheme.shapes.medium,
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(spacing.sm),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        ) {
          Image(
            painter = painterResource(wordRes.illustrationRes),
            contentDescription = null,
            modifier = Modifier.size(SummaryImageSize),
          )
          Text(
            text = wordLabel,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
      AppPrimaryButton(
        text = stringResource(R.string.lexicon_restart_session),
        onClick = onRestartSession,
        modifier = Modifier.weight(1f),
      )
      OutlinedButton(
        onClick = onChangeTheme,
        modifier =
          Modifier
            .weight(1f)
            .heightIn(min = spacing.minTouchTarget),
        shape = MaterialTheme.shapes.medium,
      ) {
        Text(
          text = stringResource(R.string.lexicon_back_to_themes),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }

  val carryoverPrompt =
    sessionState.rounds.firstNotNullOfOrNull {
      CarryoverPromptCatalog.findById(it.prompt.metadata.generalizationPromptId)
    }
  if (carryoverPrompt != null) {
    CarryoverPromptCard(promptId = carryoverPrompt)
  }
}

@Preview(name = "Theme Picker - Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun LexiconThemePickerPhonePreview() {
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    LexiconThemePickerScreen(
      themes = BuiltInLexiconCatalog.getThemes(),
      onSelectTheme = {},
      onNavigateBack = {},
    )
  }
}

@Preview(name = "Session - Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun LexiconSessionTabletPreview() {
  val hygiene = BuiltInLexiconCatalog.getTheme(LexiconThemeId.HYGIENE)!!
  val previewSession = LexiconSessionEngine.createSession(hygiene, Random(42))
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    LexiconSessionScreen(
      sessionState = previewSession,
      speechPrompter = NoOpSpeechPrompter,
      onSelectOption = {},
      onNextRound = {},
      onRestartSession = {},
      onChangeTheme = {},
    )
  }
}
