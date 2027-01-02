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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoRound
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.usecase.GuessWhoSessionEngine
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.audio.NoOpSpeechPrompter
import com.orthophonie.app.ui.audio.SpeechPrompter
import com.orthophonie.app.ui.components.AppElevatedCard
import com.orthophonie.app.ui.components.AppPrimaryButton
import com.orthophonie.app.ui.components.AppSectionHeader
import com.orthophonie.app.ui.components.CarryoverPromptCard
import com.orthophonie.app.ui.components.ExerciseAdaptiveGrid
import com.orthophonie.app.ui.components.ExerciseBackButton
import com.orthophonie.app.ui.components.ExerciseFeedbackBanner
import com.orthophonie.app.ui.guesswho.AttributePictogram
import com.orthophonie.app.ui.guesswho.CharacterPortrait
import com.orthophonie.app.ui.guesswho.GuessWhoResourceMapper
import com.orthophonie.app.ui.guesswho.cluePictograms
import com.orthophonie.app.ui.layout.ScreenContentContainer
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.random.Random

internal const val GUESS_WHO_CLUE_PICTOGRAMS_TAG = "guess_who_clue_pictograms"
internal const val GUESS_WHO_LISTEN_BUTTON_TAG = "guess_who_listen_button"
internal const val GUESS_WHO_NEXT_BUTTON_TAG = "guess_who_next_button"
internal const val GUESS_WHO_OPTION_TAG_PREFIX = "guess_who_option_"
internal const val GUESS_WHO_SUMMARY_TAG = "guess_who_summary"

private val CharacterAvatarSize = 92.dp
private val SummaryAvatarSize = 68.dp
private val CluePictogramSize = 24.dp
private val CharacterCardMinHeight = 148.dp
private const val ELIMINATED_CARD_ALPHA = 0.38f

@Composable
fun GuessWhoSessionScreen(
  sessionState: GuessWhoSessionState,
  speechPrompter: SpeechPrompter,
  onSelectCharacter: (GuessWhoCharacterId) -> Unit,
  onNextRound: () -> Unit,
  onRestartSession: () -> Unit,
  onNavigateBack: () -> Unit,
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
      label = stringResource(R.string.guess_who_back_to_modes),
      onClick = onNavigateBack,
    )

    if (sessionState.isSessionFinished || currentRound == null) {
      GuessWhoSummaryContent(
        sessionState = sessionState,
        speechPrompter = speechPrompter,
        onRestartSession = onRestartSession,
        onNavigateBack = onNavigateBack,
      )
    } else {
      GuessWhoRoundContent(
        round = currentRound,
        looks = sessionState.looks,
        speechPrompter = speechPrompter,
        onSelectCharacter = onSelectCharacter,
        onNextRound = onNextRound,
      )
    }
  }
}

@Composable
private fun GuessWhoRoundContent(
  round: GuessWhoRound,
  looks: Map<GuessWhoCharacterId, CharacterLooks>,
  speechPrompter: SpeechPrompter,
  onSelectCharacter: (GuessWhoCharacterId) -> Unit,
  onNextRound: () -> Unit,
) {
  val spacing = AppTheme.spacing
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT
  val clueText = stringResource(GuessWhoResourceMapper.clueRes(round.prompt.clue))
  val targetName = stringResource(GuessWhoResourceMapper.characterResources(round.prompt.targetCharacter.id).nameRes)

  LaunchedEffect(round.index, round.prompt.targetCharacter.id) {
    speechPrompter.speak(clueText)
  }

  Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
    Text(
      text = stringResource(R.string.guess_who_progress, round.index + 1, round.totalRounds),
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
      text = stringResource(GuessWhoResourceMapper.instructionRes(round.prompt.stepType)),
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    Text(
      text = clueText,
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )

    CluePictogramRow(
      pictograms = GuessWhoResourceMapper.cluePictograms(round.prompt.clue),
      modifier = Modifier.fillMaxWidth(),
    )

    val listenCd = stringResource(R.string.guess_who_listen_clue_cd)
    FilledTonalButton(
      onClick = { speechPrompter.speak(clueText) },
      modifier =
        Modifier
          .align(Alignment.CenterHorizontally)
          .heightIn(min = spacing.minTouchTarget)
          .testTag(GUESS_WHO_LISTEN_BUTTON_TAG)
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
        text = stringResource(R.string.guess_who_listen_clue),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }

  val columns = if (isWide && round.options.size == 3) 3 else 2
  ExerciseAdaptiveGrid(
    items = round.options,
    columns = columns,
    itemGap = spacing.itemGap,
  ) { character, itemModifier ->
    val isEliminated = character.id in round.eliminatedCharacterIds
    val isWinningCard = round.isCompleted && character.id == round.prompt.targetCharacter.id
    val charName = stringResource(GuessWhoResourceMapper.characterResources(character.id).nameRes)

    GuessWhoCharacterCard(
      character = character,
      looks = looks.getValue(character.id),
      isEliminated = isEliminated,
      isWinningCard = isWinningCard,
      enabled = !round.isCompleted && !isEliminated,
      onClick = {
        if (character.id != round.prompt.targetCharacter.id) {
          speechPrompter.speak(clueText)
        } else {
          speechPrompter.speak(charName)
        }
        onSelectCharacter(character.id)
      },
      modifier = itemModifier.testTag("$GUESS_WHO_OPTION_TAG_PREFIX${character.id.name}"),
    )
  }

  if (round.isCompleted) {
    ExerciseFeedbackBanner(
      text = stringResource(R.string.guess_who_feedback_correct, targetName),
      isPositive = true,
    )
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
          .testTag(GUESS_WHO_NEXT_BUTTON_TAG),
    )
  } else if (round.hadIncorrectAttempt) {
    ExerciseFeedbackBanner(
      text = stringResource(R.string.guess_who_feedback_retry),
      isPositive = false,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CluePictogramRow(
  pictograms: List<AttributePictogram>,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  FlowRow(
    modifier = modifier.testTag(GUESS_WHO_CLUE_PICTOGRAMS_TAG),
    horizontalArrangement = Arrangement.spacedBy(spacing.xs, Alignment.CenterHorizontally),
    verticalArrangement = Arrangement.spacedBy(spacing.xs),
  ) {
    pictograms.forEach { pictogram ->
      Surface(
        modifier =
          Modifier
            // Clue sentence above is already announced by TalkBack; skip duplicate badge labels.
            .clearAndSetSemantics {},
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(spacing.xxs),
        ) {
          if (pictogram.preserveColors) {
            Image(
              painter = painterResource(pictogram.iconRes),
              contentDescription = null,
              modifier = Modifier.size(CluePictogramSize),
            )
          } else {
            Icon(
              painter = painterResource(pictogram.iconRes),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(CluePictogramSize),
            )
          }
          Text(
            text = stringResource(pictogram.labelRes),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun GuessWhoCharacterCard(
  character: GuessWhoCharacter,
  looks: CharacterLooks,
  isEliminated: Boolean,
  isWinningCard: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  val charRes = GuessWhoResourceMapper.characterResources(character.id)
  val charName = stringResource(charRes.nameRes)
  val cardCd =
    if (isEliminated) {
      stringResource(R.string.guess_who_eliminated_cd, charName)
    } else {
      stringResource(
        R.string.guess_who_card_cd,
        charName,
        stringResource(GuessWhoResourceMapper.hairTraitRes(character)),
        stringResource(GuessWhoResourceMapper.glassesTraitRes(character)),
        stringResource(GuessWhoResourceMapper.hatTraitRes(character)),
      )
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

  OutlinedCard(
    onClick = onClick,
    enabled = enabled,
    modifier =
      modifier
        .heightIn(min = CharacterCardMinHeight)
        .alpha(if (isEliminated) ELIMINATED_CARD_ALPHA else 1f)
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
      CharacterPortrait(character, looks, Modifier.size(CharacterAvatarSize))
      Text(
        text = charName,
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

@Composable
private fun GuessWhoSummaryContent(
  sessionState: GuessWhoSessionState,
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
        .testTag(GUESS_WHO_SUMMARY_TAG),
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
        title = stringResource(R.string.guess_who_summary_title),
        subtitle = pluralStringResource(R.plurals.guess_who_summary_subtitle, targets.size, targets.size),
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
      CarryoverPromptCatalog.findById(it.prompt.metadata.generalizationPromptId)
    }
  if (carryoverPrompt != null) {
    CarryoverPromptCard(promptId = carryoverPrompt)
  }
}

@Preview(name = "Guess Who - Phone", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun GuessWhoPhonePreview() {
  val session = GuessWhoSessionEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), Random(42))
  AppTheme(layoutType = ScreenLayoutType.COMPACT) {
    GuessWhoSessionScreen(
      sessionState = session,
      speechPrompter = NoOpSpeechPrompter,
      onSelectCharacter = {},
      onNextRound = {},
      onRestartSession = {},
      onNavigateBack = {},
    )
  }
}

@Preview(name = "Guess Who - Tablet", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun GuessWhoTabletPreview() {
  val session = GuessWhoSessionEngine.createSession(BuiltInGuessWhoCatalog.getCharacters(), Random(42))
  AppTheme(layoutType = ScreenLayoutType.EXPANDED) {
    GuessWhoSessionScreen(
      sessionState = session,
      speechPrompter = NoOpSpeechPrompter,
      onSelectCharacter = {},
      onNextRound = {},
      onRestartSession = {},
      onNavigateBack = {},
    )
  }
}
