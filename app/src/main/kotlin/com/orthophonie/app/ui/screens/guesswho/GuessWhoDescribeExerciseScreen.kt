package com.orthophonie.app.ui.screens.guesswho

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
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
import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.CharacterLooks
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DescriptionTileRole
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoDescribeRound
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguageRegistry
import com.orthophonie.app.domain.usecase.GuessWhoDescribeEngine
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
import com.orthophonie.app.ui.guesswho.CharacterPortrait
import com.orthophonie.app.ui.guesswho.GuessWhoResourceMapper
import com.orthophonie.app.ui.guesswho.tilePictogram
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.random.Random

internal const val GUESS_WHO_DESCRIBE_TILE_TAG_PREFIX = "guess_who_describe_tile_"
internal const val GUESS_WHO_DESCRIBE_TILE_ICON_TAG_PREFIX = "guess_who_describe_tile_icon_"
internal const val GUESS_WHO_DESCRIBE_PLACED_TAG_PREFIX = "guess_who_describe_placed_"
internal const val GUESS_WHO_DESCRIBE_CHECK_TAG = "guess_who_describe_check"
internal const val GUESS_WHO_DESCRIBE_CLEAR_TAG = "guess_who_describe_clear"
internal const val GUESS_WHO_DESCRIBE_LISTEN_TAG = "guess_who_describe_listen"
internal const val GUESS_WHO_DESCRIBE_NEXT_TAG = "guess_who_describe_next"
internal const val GUESS_WHO_DESCRIBE_SUMMARY_TAG = "guess_who_describe_summary"
internal const val GUESS_WHO_DESCRIBE_FEEDBACK_TAG = "guess_who_describe_feedback"
internal const val GUESS_WHO_DESCRIBE_FEEDBACK_REPLAY_TAG = "guess_who_describe_feedback_replay"
internal const val GUESS_WHO_DESCRIBE_STARTER_TOGGLE_TAG = "guess_who_describe_starter_toggle"
internal const val GUESS_WHO_DESCRIBE_STARTER_CARD_TAG = "guess_who_describe_starter_card"
internal const val GUESS_WHO_DESCRIBE_STARTER_APPLY_TAG = "guess_who_describe_starter_apply"

private val TargetAvatarSize = 96.dp
private val CandidateAvatarSize = 60.dp
private val SummaryAvatarSize = 68.dp
private val TilePictogramSize = 20.dp
private const val NON_MATCHING_CANDIDATE_ALPHA = 0.38f
private const val TARGET_PANEL_WEIGHT = 0.42f
private const val CANDIDATES_PANEL_WEIGHT = 0.58f

@Composable
fun GuessWhoDescribeSessionScreen(
  sessionState: GuessWhoDescribeSessionState,
  speechPrompter: SpeechPrompter,
  onAppendTile: (DescriptionTileId) -> Unit,
  onRemoveTileAt: (Int) -> Unit,
  onClearTiles: () -> Unit,
  onCheckDescription: () -> Unit,
  onNextRound: () -> Unit,
  onRestartSession: () -> Unit,
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(),
  tileBankGroups: List<List<DescriptionTileId>> =
    MorphosyntaxLanguageRegistry.resolve(sessionState.languageCode).descriptionGrammar.tileBankGroups,
  onShowStarterModel: () -> Unit = {},
  onApplyStarterModel: () -> Unit = {},
  starterModelTiles: List<DescriptionTileId> =
    sessionState.currentRound
      ?.let { round ->
        MorphosyntaxLanguageRegistry
          .resolve(sessionState.languageCode)
          .descriptionGrammar
          .starterModelFor(round.targetCharacter)
      }.orEmpty(),
) {
  val spacing = AppTheme.spacing
  val currentRound = sessionState.currentRound

  ScreenContentContainer(
    modifier = modifier,
    contentPadding = contentPadding,
    verticalArrangement = Arrangement.spacedBy(spacing.sectionGap),
  ) {
    ExerciseBackButton(
      label = stringResource(R.string.guess_who_back_to_modes),
      onClick = onNavigateBack,
    )

    if (sessionState.isSessionFinished || currentRound == null) {
      GuessWhoDescribeSummaryContent(
        sessionState = sessionState,
        speechPrompter = speechPrompter,
        onRestartSession = onRestartSession,
        onNavigateBack = onNavigateBack,
      )
    } else {
      GuessWhoDescribeRoundContent(
        round = currentRound,
        looks = sessionState.looks,
        tileBankGroups = tileBankGroups,
        starterModelTiles = starterModelTiles,
        speechPrompter = speechPrompter,
        onAppendTile = onAppendTile,
        onRemoveTileAt = onRemoveTileAt,
        onClearTiles = onClearTiles,
        onShowStarterModel = onShowStarterModel,
        onApplyStarterModel = onApplyStarterModel,
        onCheckDescription = onCheckDescription,
        onNextRound = onNextRound,
      )
    }
  }
}

@Composable
private fun GuessWhoDescribeRoundContent(
  round: GuessWhoDescribeRound,
  looks: Map<GuessWhoCharacterId, CharacterLooks>,
  tileBankGroups: List<List<DescriptionTileId>>,
  starterModelTiles: List<DescriptionTileId>,
  speechPrompter: SpeechPrompter,
  onAppendTile: (DescriptionTileId) -> Unit,
  onRemoveTileAt: (Int) -> Unit,
  onClearTiles: () -> Unit,
  onShowStarterModel: () -> Unit,
  onApplyStarterModel: () -> Unit,
  onCheckDescription: () -> Unit,
  onNextRound: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val targetName = stringResource(GuessWhoResourceMapper.characterResources(round.targetCharacter.id).nameRes)
  val sentenceText =
    round.selectedTiles
      .map { stringResource(GuessWhoResourceMapper.tileLabelRes(it)) }
      .joinToString(" ")
  LaunchedEffect(round.index, round.isCompleted) {
    if (round.isCompleted && sentenceText.isNotBlank()) {
      speechPrompter.speak(sentenceText)
    }
  }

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
      TargetCharacterCard(
        round = round,
        looks = looks.getValue(round.targetCharacter.id),
        targetName = targetName,
        modifier = Modifier.weight(TARGET_PANEL_WEIGHT),
      )
      CandidatesBoardCard(
        round = round,
        looks = looks,
        columns = 2,
        modifier = Modifier.weight(CANDIDATES_PANEL_WEIGHT),
      )
    }
  } else {
    TargetCharacterCard(
      round = round,
      looks = looks.getValue(round.targetCharacter.id),
      targetName = targetName,
      modifier = Modifier.fillMaxWidth(),
    )
    CandidatesBoardCard(
      round = round,
      looks = looks,
      columns = if (round.candidates.size == 3) 3 else 2,
      modifier = Modifier.fillMaxWidth(),
    )
  }

  SentenceBuilderCard(
    round = round,
    sentenceText = sentenceText,
    speechPrompter = speechPrompter,
    onRemoveTileAt = onRemoveTileAt,
    onClearTiles = onClearTiles,
  )

  StarterModelSection(
    round = round,
    starterTiles = starterModelTiles,
    onShowStarterModel = onShowStarterModel,
    onApplyStarterModel = onApplyStarterModel,
  )

  if (!round.isCompleted) {
    TileBankCard(
      tileBankGroups = tileBankGroups,
      enabled = round.selectedTiles.size < GuessWhoDescribeEngine.MAX_SELECTED_TILES,
      speechPrompter = speechPrompter,
      onAppendTile = onAppendTile,
    )
  }

  RoundFeedback(
    round = round,
    targetName = targetName,
    speechPrompter = speechPrompter,
  )

  if (round.isCompleted) {
    val nextLabel =
      if (round.index + 1 >= round.totalRounds) {
        stringResource(R.string.guess_who_finish_session)
      } else {
        stringResource(R.string.guess_who_next_round)
      }
    AppPrimaryButton(
      text = nextLabel,
      onClick = onNextRound,
      modifier =
        Modifier
          .fillMaxWidth()
          .testTag(GUESS_WHO_DESCRIBE_NEXT_TAG),
    )
  } else {
    AppPrimaryButton(
      text = stringResource(R.string.guess_who_describe_check),
      onClick = onCheckDescription,
      enabled = round.selectedTiles.isNotEmpty(),
      modifier =
        Modifier
          .fillMaxWidth()
          .testTag(GUESS_WHO_DESCRIBE_CHECK_TAG),
    )
  }
}

@Composable
private fun StarterModelSection(
  round: GuessWhoDescribeRound,
  starterTiles: List<DescriptionTileId>,
  onShowStarterModel: () -> Unit,
  onApplyStarterModel: () -> Unit,
) {
  if (round.isCompleted || starterTiles.isEmpty()) return
  if (round.isStarterModelVisible) {
    StarterModelCard(
      starterTiles = starterTiles,
      onApplyStarterModel = onApplyStarterModel,
    )
  } else {
    val toggleCd = stringResource(R.string.guess_who_describe_starter_toggle_cd)
    OutlinedButton(
      onClick = onShowStarterModel,
      shape = MaterialTheme.shapes.medium,
      modifier =
        Modifier
          .heightIn(min = AppTheme.spacing.minTouchTarget)
          .testTag(GUESS_WHO_DESCRIBE_STARTER_TOGGLE_TAG)
          .semantics { contentDescription = toggleCd },
    ) {
      Text(
        text = stringResource(R.string.guess_who_describe_starter_toggle),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

/** Check-result banner; errors are also read aloud and can be replayed. */
@Composable
private fun RoundFeedback(
  round: GuessWhoDescribeRound,
  targetName: String,
  speechPrompter: SpeechPrompter,
) {
  val result = round.lastCheckResult ?: return
  val feedbackText = describeFeedbackText(result, targetName) ?: return
  val isPositive = result is DescriptionCheckResult.UniqueMatch
  val isError = !isPositive && result !is DescriptionCheckResult.Empty

  LaunchedEffect(round.index, round.incorrectAttemptCount, result) {
    if (isError) speechPrompter.speak(feedbackText)
  }

  ExerciseFeedbackBanner(
    text = feedbackText,
    isPositive = isPositive,
    modifier = Modifier.testTag(GUESS_WHO_DESCRIBE_FEEDBACK_TAG),
    onReplayClick = if (isError) ({ speechPrompter.speak(feedbackText) }) else null,
    replayContentDescription =
      if (isError) stringResource(R.string.guess_who_describe_feedback_replay_cd) else null,
    replayTestTag = if (isError) GUESS_WHO_DESCRIBE_FEEDBACK_REPLAY_TAG else null,
  )
}

@Composable
private fun TargetCharacterCard(
  round: GuessWhoDescribeRound,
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
      text = stringResource(GuessWhoResourceMapper.describeInstructionRes(round.stepType), targetName),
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
      CharacterPortrait(round.targetCharacter, looks, Modifier.size(TargetAvatarSize))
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
private fun CandidatesBoardCard(
  round: GuessWhoDescribeRound,
  looks: Map<GuessWhoCharacterId, CharacterLooks>,
  columns: Int,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  val matchingIds =
    when (val result = round.lastCheckResult) {
      is DescriptionCheckResult.Ambiguous -> result.matchingCharacterIds
      is DescriptionCheckResult.DoesNotMatchTarget -> result.matchingCharacterIds
      is DescriptionCheckResult.UniqueMatch -> setOf(result.characterId)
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
      CandidateMiniCard(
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
private fun CandidateMiniCard(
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
        .alpha(if (isDimmed) NON_MATCHING_CANDIDATE_ALPHA else 1f)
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
      CharacterPortrait(character, looks, Modifier.size(CandidateAvatarSize))
      Text(
        text = charName,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceBuilderCard(
  round: GuessWhoDescribeRound,
  sentenceText: String,
  speechPrompter: SpeechPrompter,
  onRemoveTileAt: (Int) -> Unit,
  onClearTiles: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val listenCd = stringResource(R.string.guess_who_describe_listen_cd)
  val clearCd = stringResource(R.string.guess_who_describe_clear_cd)

  AppElevatedCard(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.guess_who_describe_sentence_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (!round.isCompleted && round.selectedTiles.isNotEmpty()) {
        TextButton(
          onClick = onClearTiles,
          modifier =
            Modifier
              .heightIn(min = spacing.minTouchTarget)
              .testTag(GUESS_WHO_DESCRIBE_CLEAR_TAG)
              .semantics { contentDescription = clearCd },
        ) {
          Text(
            text = stringResource(R.string.guess_who_describe_clear),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    if (round.selectedTiles.isEmpty()) {
      Text(
        text = stringResource(R.string.guess_who_describe_sentence_placeholder),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
        modifier = Modifier.fillMaxWidth(),
      ) {
        round.selectedTiles.forEachIndexed { index, tileId ->
          val label = stringResource(GuessWhoResourceMapper.tileLabelRes(tileId))
          val removeCd = stringResource(R.string.guess_who_describe_remove_tile_cd, label)
          WordTileChip(
            tileId = tileId,
            label = label,
            enabled = !round.isCompleted,
            contentDesc = if (round.isCompleted) label else removeCd,
            onClick = { onRemoveTileAt(index) },
            modifier = Modifier.testTag("$GUESS_WHO_DESCRIBE_PLACED_TAG_PREFIX$index"),
          )
        }
      }
    }

    FilledTonalButton(
      onClick = { if (sentenceText.isNotBlank()) speechPrompter.speak(sentenceText) },
      enabled = sentenceText.isNotBlank(),
      modifier =
        Modifier
          .align(Alignment.CenterHorizontally)
          .heightIn(min = spacing.minTouchTarget)
          .testTag(GUESS_WHO_DESCRIBE_LISTEN_TAG)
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
        text = stringResource(R.string.guess_who_describe_listen),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

@Composable
private fun StarterTileChip(tileId: DescriptionTileId) {
  val spacing = AppTheme.spacing
  val (containerColor, contentColor) = tileColorsFor(tileId.role)
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
    contentColor = contentColor,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      TilePictogramIcon(
        tileId = tileId,
        contentColor = contentColor,
      )
      Text(
        text = stringResource(GuessWhoResourceMapper.tileLabelRes(tileId)),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StarterModelCard(
  starterTiles: List<DescriptionTileId>,
  onApplyStarterModel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  val applyCd = stringResource(R.string.guess_who_describe_starter_apply_cd)
  OutlinedCard(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag(GUESS_WHO_DESCRIBE_STARTER_CARD_TAG),
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(spacing.md),
      verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
      Text(
        text = stringResource(R.string.guess_who_describe_starter_title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
        modifier = Modifier.fillMaxWidth(),
      ) {
        starterTiles.forEach { StarterTileChip(it) }
      }
      FilledTonalButton(
        onClick = onApplyStarterModel,
        shape = MaterialTheme.shapes.medium,
        modifier =
          Modifier
            .heightIn(min = spacing.minTouchTarget)
            .testTag(GUESS_WHO_DESCRIBE_STARTER_APPLY_TAG)
            .semantics { contentDescription = applyCd },
      ) {
        Text(
          text = stringResource(R.string.guess_who_describe_starter_apply),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TileBankCard(
  tileBankGroups: List<List<DescriptionTileId>>,
  enabled: Boolean,
  speechPrompter: SpeechPrompter,
  onAppendTile: (DescriptionTileId) -> Unit,
) {
  val spacing = AppTheme.spacing
  AppElevatedCard(modifier = Modifier.fillMaxWidth()) {
    tileBankGroups.forEach { group ->
      if (group.isEmpty()) return@forEach
      val role = group.first().role
      Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
        Text(
          text = stringResource(GuessWhoResourceMapper.tileRoleLabelRes(role)),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(spacing.xs),
          verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
          group.forEach { tileId ->
            val label = stringResource(GuessWhoResourceMapper.tileLabelRes(tileId))
            val addCd = stringResource(R.string.guess_who_describe_add_tile_cd, label)
            WordTileChip(
              tileId = tileId,
              label = label,
              enabled = enabled,
              contentDesc = addCd,
              onClick = {
                speechPrompter.speak(label)
                onAppendTile(tileId)
              },
              modifier = Modifier.testTag("$GUESS_WHO_DESCRIBE_TILE_TAG_PREFIX${tileId.name}"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WordTileChip(
  tileId: DescriptionTileId,
  label: String,
  enabled: Boolean,
  contentDesc: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  val (containerColor, contentColor) = tileColorsFor(tileId.role)

  Surface(
    onClick = onClick,
    enabled = enabled,
    modifier =
      modifier
        .heightIn(min = spacing.minTouchTarget)
        .semantics { contentDescription = contentDesc },
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
    contentColor = contentColor,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
      TilePictogramIcon(
        tileId = tileId,
        contentColor = contentColor,
        modifier = Modifier.testTag("$GUESS_WHO_DESCRIBE_TILE_ICON_TAG_PREFIX${tileId.name}"),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
      )
    }
  }
}

@Composable
private fun TilePictogramIcon(
  tileId: DescriptionTileId,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  val pictogram = GuessWhoResourceMapper.tilePictogram(tileId)
  val iconModifier = modifier.size(TilePictogramSize)
  if (pictogram.preserveColors) {
    Image(
      painter = painterResource(pictogram.iconRes),
      contentDescription = null,
      modifier = iconModifier,
    )
  } else {
    Icon(
      painter = painterResource(pictogram.iconRes),
      contentDescription = null,
      tint = contentColor,
      modifier = iconModifier,
    )
  }
}

@Composable
private fun tileColorsFor(role: DescriptionTileRole): Pair<Color, Color> =
  when (role) {
    DescriptionTileRole.SUBJECT -> {
      MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }

    DescriptionTileRole.VERB -> {
      MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }

    DescriptionTileRole.POSITIVE_TRAIT -> {
      MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
    }

    DescriptionTileRole.CONNECTOR,
    DescriptionTileRole.NEGATION_TRAIT,
    -> {
      MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurface
    }
  }

@Composable
private fun describeFeedbackText(
  result: DescriptionCheckResult,
  targetName: String,
): String? =
  when (result) {
    DescriptionCheckResult.Empty -> {
      null
    }

    is DescriptionCheckResult.SyntaxProblem -> {
      stringResource(GuessWhoResourceMapper.syntaxIssueRes(result.issue))
    }

    is DescriptionCheckResult.DoesNotMatchTarget -> {
      stringResource(R.string.guess_who_describe_feedback_mismatch, targetName)
    }

    is DescriptionCheckResult.Ambiguous -> {
      pluralStringResource(
        R.plurals.guess_who_describe_feedback_ambiguous,
        result.matchingCharacterIds.size,
        result.matchingCharacterIds.size,
      )
    }

    is DescriptionCheckResult.UniqueMatch -> {
      stringResource(R.string.guess_who_describe_feedback_correct, targetName)
    }
  }

@Composable
private fun GuessWhoDescribeSummaryContent(
  sessionState: GuessWhoDescribeSessionState,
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
        .testTag(GUESS_WHO_DESCRIBE_SUMMARY_TAG),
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
        title = stringResource(R.string.guess_who_describe_summary_title),
        subtitle =
          pluralStringResource(
            R.plurals.guess_who_describe_summary_subtitle,
            targets.size,
            targets.size,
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
          CharacterPortrait(character, sessionState.looks.getValue(character.id), Modifier.size(SummaryAvatarSize))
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

  val carryoverPrompt =
    sessionState.rounds.firstNotNullOfOrNull {
      CarryoverPromptCatalog.findById(it.metadata.generalizationPromptId)
    }
  if (carryoverPrompt != null) {
    CarryoverPromptCard(promptId = carryoverPrompt)
  }
}

@Preview(name = "Guess Who Describe - Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun GuessWhoDescribePhonePreview() {
  val session = GuessWhoDescribeEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), Random(42))
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    GuessWhoDescribeSessionScreen(
      sessionState = session,
      speechPrompter = NoOpSpeechPrompter,
      onAppendTile = {},
      onRemoveTileAt = {},
      onClearTiles = {},
      onCheckDescription = {},
      onNextRound = {},
      onRestartSession = {},
      onNavigateBack = {},
    )
  }
}

@Preview(name = "Guess Who Describe - Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun GuessWhoDescribeTabletPreview() {
  val session = GuessWhoDescribeEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), Random(42))
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    GuessWhoDescribeSessionScreen(
      sessionState = session,
      speechPrompter = NoOpSpeechPrompter,
      onAppendTile = {},
      onRemoveTileAt = {},
      onClearTiles = {},
      onCheckDescription = {},
      onNextRound = {},
      onRestartSession = {},
      onNavigateBack = {},
    )
  }
}
