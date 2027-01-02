package com.orthophonie.app.ui.screens.guesswho

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.CharacterLooks
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoVoiceRound
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.ParsedVoiceTraits
import com.orthophonie.app.domain.model.VoiceCheckResult
import com.orthophonie.app.domain.usecase.GuessWhoVoiceEngine
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.NoOpSpeechRecognizerClient
import com.orthophonie.app.ui.audio.SpeechEngineMode
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.audio.SpeechRecognitionState
import com.orthophonie.app.ui.audio.SpeechRecognitionStatus
import com.orthophonie.app.ui.audio.SpeechRecognizerClient
import com.orthophonie.app.ui.audio.speechErrorMessageRes
import com.orthophonie.app.ui.components.AppCategoryChip
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.components.ExerciseAdaptiveGrid
import com.orthophonie.app.ui.components.ExerciseBackButton
import com.orthophonie.app.ui.components.ExerciseFeedbackBanner
import com.orthophonie.app.ui.guesswho.CharacterPortrait
import com.orthophonie.app.ui.guesswho.GuessWhoResourceMapper
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.math.roundToInt
import kotlin.random.Random

internal const val GUESS_WHO_VOICE_MIC_TAG = "guess_who_voice_mic"
internal const val GUESS_WHO_VOICE_HEARD_TAG = "guess_who_voice_heard"
internal const val GUESS_WHO_VOICE_DEBUG_TAG = "guess_who_voice_debug"
internal const val GUESS_WHO_VOICE_FEEDBACK_TAG = "guess_who_voice_feedback"
internal const val GUESS_WHO_VOICE_NEXT_TAG = "guess_who_voice_next"
internal const val GUESS_WHO_VOICE_SUMMARY_TAG = "guess_who_voice_summary"
internal const val GUESS_WHO_VOICE_CLEAR_DEBUG_TAG = "guess_who_voice_clear_debug"

private val VoiceTargetAvatarSize = 96.dp
private val VoiceCandidateAvatarSize = 60.dp
private val VoiceSummaryAvatarSize = 68.dp
private const val VOICE_NON_MATCHING_ALPHA = 0.38f
private const val TARGET_PANEL_WEIGHT = 0.42f
private const val CANDIDATES_PANEL_WEIGHT = 0.58f

@Composable
fun GuessWhoVoiceSessionScreen(
  sessionState: GuessWhoVoiceSessionState,
  speechPrompter: SpeechPrompter,
  speechRecognizer: SpeechRecognizerClient,
  onSubmitTranscript: (String) -> Unit,
  onNextRound: () -> Unit,
  onRestartSession: () -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
) {
  val context = LocalContext.current
  val spacing = AppTheme.spacing
  val currentRound = sessionState.currentRound
  val recognizerState = speechRecognizer.state
  val latestOnSubmitTranscript by rememberUpdatedState(onSubmitTranscript)

  LaunchedEffect(speechRecognizer) {
    speechRecognizer.checkLanguageSupport()
  }

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
      if (granted) {
        speechRecognizer.startListening { text -> latestOnSubmitTranscript(text) }
      } else {
        speechRecognizer.markPermissionDenied()
      }
    }

  val onMicButtonClick: () -> Unit = {
    if (recognizerState.isListening) {
      speechRecognizer.stopListening()
    } else {
      val hasPermission =
        ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
      if (hasPermission) {
        speechRecognizer.startListening { text -> latestOnSubmitTranscript(text) }
      } else {
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
      }
    }
  }

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    ExerciseBackButton(
      label = stringResource(R.string.guess_who_back_to_modes),
      onClick = {
        speechRecognizer.stopListening()
        onNavigateBack()
      },
    )

    if (sessionState.isSessionFinished || currentRound == null) {
      GuessWhoVoiceSummaryContent(
        sessionState = sessionState,
        speechPrompter = speechPrompter,
        onRestartSession = {
          speechRecognizer.stopListening()
          speechRecognizer.clearSessionData()
          onRestartSession()
        },
        onNavigateBack = {
          speechRecognizer.stopListening()
          onNavigateBack()
        },
      )
    } else {
      GuessWhoVoiceRoundContent(
        round = currentRound,
        looks = sessionState.looks,
        recognizerState = recognizerState,
        onMicButtonClick = onMicButtonClick,
        onDownloadModel = speechRecognizer::downloadModel,
        onClearDebug = speechRecognizer::clearSessionData,
        onNextRound = {
          speechRecognizer.stopListening()
          onNextRound()
        },
      )
    }
  }
}

@Composable
private fun GuessWhoVoiceRoundContent(
  round: GuessWhoVoiceRound,
  looks: Map<GuessWhoCharacterId, CharacterLooks>,
  recognizerState: SpeechRecognitionState,
  onMicButtonClick: () -> Unit,
  onDownloadModel: () -> Unit,
  onClearDebug: () -> Unit,
  onNextRound: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val targetName = stringResource(GuessWhoResourceMapper.characterResources(round.targetCharacter.id).nameRes)

  Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
    Text(
      text = stringResource(R.string.guess_who_describe_progress, round.index + 1, round.totalRounds),
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
    LinearProgressIndicator(
      progress = { (round.index + (if (round.isCompleted) 1 else 0)).toFloat() / round.totalRounds },
      modifier = Modifier.fillMaxWidth(),
    )
  }

  if (isWide) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing.itemGap),
      verticalAlignment = Alignment.Top,
    ) {
      VoiceTargetCharacterCard(
        round = round,
        looks = looks.getValue(round.targetCharacter.id),
        targetName = targetName,
        modifier = Modifier.weight(TARGET_PANEL_WEIGHT),
      )
      VoiceCandidatesBoardCard(
        round = round,
        looks = looks,
        columns = 2,
        modifier = Modifier.weight(CANDIDATES_PANEL_WEIGHT),
      )
    }
  } else {
    VoiceTargetCharacterCard(
      round = round,
      looks = looks.getValue(round.targetCharacter.id),
      targetName = targetName,
      modifier = Modifier.fillMaxWidth(),
    )
    VoiceCandidatesBoardCard(
      round = round,
      looks = looks,
      columns = if (round.candidates.size == 3) 3 else 2,
      modifier = Modifier.fillMaxWidth(),
    )
  }

  VoiceInputCard(
    round = round,
    recognizerState = recognizerState,
    onMicButtonClick = onMicButtonClick,
  )

  when (recognizerState.status) {
    SpeechRecognitionStatus.PERMISSION_DENIED -> {
      ExerciseFeedbackBanner(
        text = stringResource(R.string.guess_who_voice_permission_denied),
        isPositive = false,
      )
    }

    SpeechRecognitionStatus.UNAVAILABLE -> {
      ExerciseFeedbackBanner(
        text = stringResource(R.string.guess_who_voice_unavailable),
        isPositive = false,
      )
    }

    else -> {
      Unit
    }
  }

  round.lastCheckResult?.let { result ->
    val feedbackText = voiceFeedbackText(result, targetName)
    if (feedbackText != null) {
      ExerciseFeedbackBanner(
        text = feedbackText,
        isPositive = result is VoiceCheckResult.UniqueMatch,
        modifier = Modifier.testTag(GUESS_WHO_VOICE_FEEDBACK_TAG),
      )
    }
  }

  VoiceDebugCard(
    recognizerState = recognizerState,
    lastCheckResult = round.lastCheckResult,
    onDownloadModel = onDownloadModel,
    onClearDebug = onClearDebug,
  )

  val isLastRound = round.index + 1 >= round.totalRounds
  if (round.isCompleted) {
    AppPrimaryButton(
      text =
        stringResource(
          if (isLastRound) R.string.guess_who_finish_session else R.string.guess_who_next_round,
        ),
      onClick = onNextRound,
      modifier =
        Modifier
          .fillMaxWidth()
          .testTag(GUESS_WHO_VOICE_NEXT_TAG),
    )
  } else {
    OutlinedButton(
      onClick = onNextRound,
      modifier =
        Modifier
          .fillMaxWidth()
          .heightIn(min = spacing.minTouchTarget)
          .testTag(GUESS_WHO_VOICE_NEXT_TAG),
      shape = MaterialTheme.shapes.medium,
    ) {
      Text(
        text =
          stringResource(
            if (isLastRound) R.string.guess_who_finish_session else R.string.guess_who_voice_skip_next,
          ),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

@Composable
private fun VoiceTargetCharacterCard(
  round: GuessWhoVoiceRound,
  looks: CharacterLooks,
  targetName: String,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  val charRes = GuessWhoResourceMapper.characterResources(round.targetCharacter.id)
  val cardCd =
    stringResource(
      R.string.guess_who_card_cd,
      targetName,
      stringResource(GuessWhoResourceMapper.hairTraitRes(round.targetCharacter)),
      stringResource(GuessWhoResourceMapper.glassesTraitRes(round.targetCharacter)),
      stringResource(GuessWhoResourceMapper.hatTraitRes(round.targetCharacter)),
    )

  AppElevatedCard(
    modifier = modifier.semantics(mergeDescendants = true) { contentDescription = cardCd },
  ) {
    AppCategoryChip(
      label = stringResource(R.string.guess_who_describe_target_badge),
      containerColor = MaterialTheme.colorScheme.primaryContainer,
      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    )
    Text(
      text = stringResource(GuessWhoResourceMapper.voiceInstructionRes(round.stepType), targetName),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      CharacterPortrait(round.targetCharacter, looks, Modifier.size(VoiceTargetAvatarSize))
      Text(
        text = targetName,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun VoiceCandidatesBoardCard(
  round: GuessWhoVoiceRound,
  looks: Map<GuessWhoCharacterId, CharacterLooks>,
  columns: Int,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  val matchingIds =
    when (val result = round.lastCheckResult) {
      is VoiceCheckResult.Ambiguous -> result.matchingCharacterIds
      is VoiceCheckResult.DoesNotMatchTarget -> result.matchingCharacterIds
      is VoiceCheckResult.UniqueMatch -> setOf(result.characterId)
      else -> null
    }

  AppElevatedCard(modifier = modifier) {
    Text(
      text = stringResource(R.string.guess_who_describe_candidates_title),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    ExerciseAdaptiveGrid(
      items = round.candidates,
      columns = columns,
      itemGap = spacing.xs,
    ) { candidate, itemModifier ->
      VoiceCandidateMiniCard(
        character = candidate,
        looks = looks.getValue(candidate.id),
        isTarget = candidate.id == round.targetCharacter.id,
        isHighlightedMatch = matchingIds != null && candidate.id in matchingIds,
        isDimmed = matchingIds != null && candidate.id !in matchingIds,
        isRoundCompleted = round.isCompleted,
        modifier = itemModifier,
      )
    }
  }
}

@Composable
private fun VoiceCandidateMiniCard(
  character: GuessWhoCharacter,
  looks: CharacterLooks,
  isTarget: Boolean,
  isHighlightedMatch: Boolean,
  isDimmed: Boolean,
  isRoundCompleted: Boolean,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  val charRes = GuessWhoResourceMapper.characterResources(character.id)
  val charName = stringResource(charRes.nameRes)
  val statusCd =
    when {
      isHighlightedMatch -> stringResource(R.string.guess_who_describe_candidate_match_cd, charName)
      isDimmed -> stringResource(R.string.guess_who_describe_candidate_no_match_cd, charName)
      else -> charName
    }
  val containerColor =
    when {
      isRoundCompleted && isTarget -> MaterialTheme.colorScheme.primaryContainer
      isDimmed -> MaterialTheme.colorScheme.surfaceVariant
      else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
  val borderColor =
    when {
      isHighlightedMatch -> MaterialTheme.colorScheme.primary
      isTarget -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.outlineVariant
    }

  OutlinedCard(
    modifier =
      modifier
        .alpha(if (isDimmed) VOICE_NON_MATCHING_ALPHA else 1f)
        .semantics(mergeDescendants = true) { contentDescription = statusCd },
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(width = if (isHighlightedMatch || isTarget) 2.dp else 1.dp, color = borderColor),
    colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(spacing.xs),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(spacing.xxs),
    ) {
      CharacterPortrait(character, looks, Modifier.size(VoiceCandidateAvatarSize))
      Text(
        text = charName,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun VoiceInputCard(
  round: GuessWhoVoiceRound,
  recognizerState: SpeechRecognitionState,
  onMicButtonClick: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val isListening = recognizerState.isListening
  val isUnavailable = recognizerState.engineMode == SpeechEngineMode.UNAVAILABLE
  val buttonLabel =
    stringResource(if (isListening) R.string.guess_who_voice_mic_stop else R.string.guess_who_voice_mic_start)
  val buttonCd =
    stringResource(if (isListening) R.string.guess_who_voice_mic_stop_cd else R.string.guess_who_voice_mic_start_cd)

  AppElevatedCard(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = stringResource(R.string.guess_who_voice_heard_title),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )

    val displayedText =
      when {
        recognizerState.partialText.isNotBlank() -> {
          stringResource(R.string.guess_who_voice_heard_partial, recognizerState.partialText)
        }

        !round.lastTranscript.isNullOrBlank() -> {
          round.lastTranscript
        }

        else -> {
          null
        }
      }

    Text(
      text = displayedText ?: stringResource(R.string.guess_who_voice_heard_empty),
      style = if (displayedText != null) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
      color =
        if (displayedText != null) {
          MaterialTheme.colorScheme.onSurface
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
      modifier =
        Modifier
          .fillMaxWidth()
          .testTag(GUESS_WHO_VOICE_HEARD_TAG),
    )

    if (!round.isCompleted) {
      FilledTonalButton(
        onClick = onMicButtonClick,
        enabled = !isUnavailable,
        modifier =
          Modifier
            .fillMaxWidth()
            .heightIn(min = spacing.minTouchTarget)
            .testTag(GUESS_WHO_VOICE_MIC_TAG)
            .semantics { contentDescription = buttonCd },
        shape = MaterialTheme.shapes.medium,
        colors =
          ButtonDefaults.filledTonalButtonColors(
            containerColor =
              if (isListening) {
                MaterialTheme.colorScheme.errorContainer
              } else {
                MaterialTheme.colorScheme.primaryContainer
              },
            contentColor =
              if (isListening) {
                MaterialTheme.colorScheme.onErrorContainer
              } else {
                MaterialTheme.colorScheme.onPrimaryContainer
              },
          ),
      ) {
        Icon(
          painter = painterResource(if (isListening) R.drawable.ic_stop else R.drawable.ic_mic),
          contentDescription = null,
        )
        Spacer(modifier = Modifier.width(spacing.xs))
        Text(
          text = buttonLabel,
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceDebugCard(
  recognizerState: SpeechRecognitionState,
  lastCheckResult: VoiceCheckResult?,
  onDownloadModel: () -> Unit,
  onClearDebug: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val clearCd = stringResource(R.string.guess_who_voice_debug_clear_cd)
  val parsedTraits = extractParsedTraits(lastCheckResult)

  OutlinedCard(
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag(GUESS_WHO_VOICE_DEBUG_TAG),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(spacing.md),
      verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.guess_who_voice_debug_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(
          onClick = onClearDebug,
          modifier =
            Modifier
              .heightIn(min = spacing.minTouchTarget)
              .testTag(GUESS_WHO_VOICE_CLEAR_DEBUG_TAG)
              .semantics { contentDescription = clearCd },
        ) {
          Text(
            text = stringResource(R.string.guess_who_voice_debug_clear),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      Text(
        text = stringResource(R.string.guess_who_voice_debug_privacy_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Text(
        text = engineModeLabel(recognizerState.engineMode),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = stringResource(R.string.guess_who_voice_debug_locale, recognizerState.requestedLocale),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (recognizerState.engineMode == SpeechEngineMode.ON_DEVICE && recognizerState.isLanguageSupportChecked) {
        val installedLabel =
          if (recognizerState.installedLocales.isNotEmpty()) {
            recognizerState.installedLocales.joinToString(", ")
          } else {
            stringResource(R.string.guess_who_voice_debug_installed_locales_none)
          }
        Text(
          text = stringResource(R.string.guess_who_voice_debug_installed_locales, installedLabel),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        val downloadableLocale = recognizerState.downloadableLocale
        if (downloadableLocale != null && recognizerState.installedLocales.isEmpty()) {
          val downloadCd = stringResource(R.string.guess_who_voice_download_model_cd, downloadableLocale)
          OutlinedButton(
            onClick = onDownloadModel,
            enabled = !recognizerState.isModelDownloadPending,
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = spacing.minTouchTarget)
                .semantics { contentDescription = downloadCd },
            shape = MaterialTheme.shapes.medium,
          ) {
            Text(
              text =
                stringResource(
                  if (recognizerState.isModelDownloadPending) {
                    R.string.guess_who_voice_download_model_pending
                  } else {
                    R.string.guess_who_voice_download_model
                  },
                  downloadableLocale,
                ),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }

      Text(
        text = statusLabel(recognizerState),
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = stringResource(R.string.guess_who_voice_debug_rms, recognizerState.rmsDb),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (parsedTraits != null) {
        Text(
          text = stringResource(R.string.guess_who_voice_debug_normalized, parsedTraits.normalizedText),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.guess_who_voice_debug_traits_title),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val traitLabels = buildTraitLabels(parsedTraits)
        if (traitLabels.isEmpty()) {
          Text(
            text = stringResource(R.string.guess_who_voice_debug_trait_none),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
          ) {
            traitLabels.forEach { label ->
              AppCategoryChip(
                label = label,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
      }

      if (recognizerState.hypotheses.isNotEmpty()) {
        Text(
          text = stringResource(R.string.guess_who_voice_debug_alternatives_title),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        recognizerState.hypotheses.forEachIndexed { index, hypothesis ->
          val line =
            if (hypothesis.confidence != null) {
              stringResource(
                R.string.guess_who_voice_debug_alternative_with_score,
                index + 1,
                hypothesis.text,
                (hypothesis.confidence * 100f).roundToInt(),
              )
            } else {
              stringResource(
                R.string.guess_who_voice_debug_alternative_no_score,
                index + 1,
                hypothesis.text,
              )
            }
          Text(
            text = line,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      if (recognizerState.events.isNotEmpty()) {
        Text(
          text = stringResource(R.string.guess_who_voice_debug_events_title),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = recognizerState.events.joinToString(" → "),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun engineModeLabel(engineMode: SpeechEngineMode): String =
  when (engineMode) {
    SpeechEngineMode.ON_DEVICE -> stringResource(R.string.guess_who_voice_debug_engine_on_device)
    SpeechEngineMode.SYSTEM_OFFLINE_PREFERRED -> stringResource(R.string.guess_who_voice_debug_engine_system)
    SpeechEngineMode.UNAVAILABLE -> stringResource(R.string.guess_who_voice_debug_engine_unavailable)
  }

@Composable
private fun statusLabel(state: SpeechRecognitionState): String =
  when (state.status) {
    SpeechRecognitionStatus.IDLE -> {
      stringResource(R.string.guess_who_voice_debug_status_idle)
    }

    SpeechRecognitionStatus.LISTENING -> {
      stringResource(R.string.guess_who_voice_debug_status_listening)
    }

    SpeechRecognitionStatus.PROCESSING -> {
      stringResource(R.string.guess_who_voice_debug_status_processing)
    }

    SpeechRecognitionStatus.PERMISSION_DENIED -> {
      stringResource(R.string.guess_who_voice_debug_status_permission)
    }

    SpeechRecognitionStatus.UNAVAILABLE -> {
      stringResource(R.string.guess_who_voice_debug_status_unavailable)
    }

    SpeechRecognitionStatus.ERROR -> {
      val code = state.lastErrorCode ?: -1
      val errorText = stringResource(speechErrorMessageRes(code), code)
      stringResource(R.string.guess_who_voice_debug_status_error, errorText)
    }
  }

private fun extractParsedTraits(result: VoiceCheckResult?): ParsedVoiceTraits? =
  when (result) {
    is VoiceCheckResult.NoTraitsRecognized -> result.parsed
    is VoiceCheckResult.Contradiction -> result.parsed
    is VoiceCheckResult.DoesNotMatchTarget -> result.parsed
    is VoiceCheckResult.Ambiguous -> result.parsed
    is VoiceCheckResult.UniqueMatch -> result.parsed
    VoiceCheckResult.Empty, null -> null
  }

@Composable
private fun buildTraitLabels(parsed: ParsedVoiceTraits): List<String> =
  buildList {
    when (parsed.gender) {
      CharacterGender.MASCULINE -> add(stringResource(R.string.guess_who_voice_debug_trait_gender_m))
      CharacterGender.FEMININE -> add(stringResource(R.string.guess_who_voice_debug_trait_gender_f))
      null -> Unit
    }
    when (parsed.hairColor) {
      HairColor.BLOND -> add(stringResource(R.string.guess_who_voice_debug_trait_hair_blond))
      HairColor.BROWN -> add(stringResource(R.string.guess_who_voice_debug_trait_hair_brown))
      null -> Unit
    }
    when (parsed.hasGlasses) {
      true -> add(stringResource(R.string.guess_who_voice_debug_trait_glasses_yes))
      false -> add(stringResource(R.string.guess_who_voice_debug_trait_glasses_no))
      null -> Unit
    }
    when (parsed.hasHat) {
      true -> add(stringResource(R.string.guess_who_voice_debug_trait_hat_yes))
      false -> add(stringResource(R.string.guess_who_voice_debug_trait_hat_no))
      null -> Unit
    }
  }

@Composable
private fun voiceFeedbackText(
  result: VoiceCheckResult,
  targetName: String,
): String? =
  when (result) {
    VoiceCheckResult.Empty -> {
      null
    }

    is VoiceCheckResult.NoTraitsRecognized -> {
      stringResource(R.string.guess_who_voice_feedback_no_traits)
    }

    is VoiceCheckResult.Contradiction -> {
      stringResource(R.string.guess_who_voice_feedback_contradiction)
    }

    is VoiceCheckResult.DoesNotMatchTarget -> {
      stringResource(R.string.guess_who_voice_feedback_mismatch, targetName)
    }

    is VoiceCheckResult.Ambiguous -> {
      pluralStringResource(
        R.plurals.guess_who_voice_feedback_ambiguous,
        result.matchingCharacterIds.size,
        result.matchingCharacterIds.size,
      )
    }

    is VoiceCheckResult.UniqueMatch -> {
      stringResource(R.string.guess_who_voice_feedback_correct, targetName)
    }
  }

@Composable
private fun GuessWhoVoiceSummaryContent(
  sessionState: GuessWhoVoiceSessionState,
  speechPrompter: SpeechPrompter,
  onRestartSession: () -> Unit,
  onNavigateBack: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val targets = sessionState.targetCharacters

  AppElevatedCard(
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag(GUESS_WHO_VOICE_SUMMARY_TAG),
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
        title = stringResource(R.string.guess_who_voice_summary_title),
        subtitle =
          pluralStringResource(
            R.plurals.guess_who_voice_summary_subtitle,
            targets.size,
            targets.size,
            sessionState.completedCount,
          ),
      )
    }

    ExerciseAdaptiveGrid(
      items = targets,
      columns = if (isWide) 3 else 2,
      itemGap = spacing.sm,
    ) { character, itemModifier ->
      val charRes = GuessWhoResourceMapper.characterResources(character.id)
      val charName = stringResource(charRes.nameRes)
      OutlinedCard(
        onClick = { speechPrompter.speak(charName) },
        modifier =
          itemModifier
            .heightIn(min = spacing.minTouchTarget)
            .semantics(mergeDescendants = true) { contentDescription = charName },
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
          CharacterPortrait(character, sessionState.looks.getValue(character.id), Modifier.size(VoiceSummaryAvatarSize))
          Text(
            text = charName,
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
        text = stringResource(R.string.guess_who_restart_session),
        onClick = onRestartSession,
        modifier = Modifier.weight(1f),
      )
      OutlinedButton(
        onClick = onNavigateBack,
        modifier =
          Modifier
            .weight(1f)
            .heightIn(min = spacing.minTouchTarget),
        shape = MaterialTheme.shapes.medium,
      ) {
        Text(
          text = stringResource(R.string.guess_who_back_to_modes),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Preview(name = "Guess Who Voice - Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun GuessWhoVoicePhonePreview() {
  val session = GuessWhoVoiceEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), Random(42))
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    GuessWhoVoiceSessionScreen(
      sessionState = session,
      speechPrompter = NoOpSpeechPrompter,
      speechRecognizer = NoOpSpeechRecognizerClient,
      onSubmitTranscript = {},
      onNextRound = {},
      onRestartSession = {},
      onNavigateBack = {},
    )
  }
}

@Preview(name = "Guess Who Voice - Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun GuessWhoVoiceTabletPreview() {
  val session = GuessWhoVoiceEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), Random(42))
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    GuessWhoVoiceSessionScreen(
      sessionState = session,
      speechPrompter = NoOpSpeechPrompter,
      speechRecognizer = NoOpSpeechRecognizerClient,
      onSubmitTranscript = {},
      onNextRound = {},
      onRestartSession = {},
      onNavigateBack = {},
    )
  }
}
