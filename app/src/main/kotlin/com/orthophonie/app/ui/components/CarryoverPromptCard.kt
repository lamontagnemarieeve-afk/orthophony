package com.orthophonie.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.CarryoverPromptId
import com.orthophonie.app.ui.ScreenLayoutType
import com.orthophonie.app.ui.theme.AppTheme

internal const val CARRYOVER_CARD_TAG = "carryover_prompt_card"
internal const val CARRYOVER_SKIP_BUTTON_TAG = "carryover_prompt_skip"

private data class CarryoverPromptResources(
  @param:StringRes val titleRes: Int,
  @param:StringRes val whenRes: Int,
  @param:StringRes val modelRes: Int,
  @param:StringRes val pauseRes: Int,
  @param:StringRes val recastRes: Int,
)

private data class CarryoverStep(
  @param:StringRes val labelRes: Int,
  @param:StringRes val bodyRes: Int,
)

/**
 * Optional, single-tap-skippable post-session caregiver prompt card (`interaction.hybrid_partner_assisted`).
 *
 * Offline-first static copy: collects zero PII and adapts from a single column on phones
 * to a 2x2 grid on medium/expanded screens.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CarryoverPromptCard(
  promptId: CarryoverPromptId,
  modifier: Modifier = Modifier,
) {
  var isDismissed by rememberSaveable(promptId.ontologyId) { mutableStateOf(false) }
  if (isDismissed) return

  val resources = promptResources(promptId)
  val steps =
    listOf(
      CarryoverStep(R.string.carryover_step_label_when, resources.whenRes),
      CarryoverStep(R.string.carryover_step_label_model, resources.modelRes),
      CarryoverStep(R.string.carryover_step_label_pause, resources.pauseRes),
      CarryoverStep(R.string.carryover_step_label_recast, resources.recastRes),
    )
  val spacing = AppTheme.spacing
  val isWide = AppTheme.layoutType != ScreenLayoutType.COMPACT

  AppOutlinedCard(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag(CARRYOVER_CARD_TAG),
  ) {
    CarryoverCardHeader(onDismiss = { isDismissed = true })
    AppSectionHeader(title = stringResource(resources.titleRes))
    ExerciseAdaptiveGrid(
      items = steps,
      columns = if (isWide) 2 else 1,
      itemGap = spacing.sm,
    ) { step, itemModifier ->
      Column(
        modifier = itemModifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
      ) {
        Text(
          text = stringResource(step.labelRes),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = stringResource(step.bodyRes),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CarryoverCardHeader(onDismiss: () -> Unit) {
  val spacing = AppTheme.spacing
  val skipCd = stringResource(R.string.carryover_card_skip_cd)
  FlowRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
    itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    AppCategoryChip(
      label = stringResource(R.string.carryover_card_badge),
      containerColor = MaterialTheme.colorScheme.tertiaryContainer,
      contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
    )
    TextButton(
      onClick = onDismiss,
      modifier =
        Modifier
          .heightIn(min = spacing.minTouchTarget)
          .testTag(CARRYOVER_SKIP_BUTTON_TAG)
          .semantics { contentDescription = skipCd },
    ) {
      Text(
        text = stringResource(R.string.carryover_card_skip),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

private val MemoryErrandResources =
  CarryoverPromptResources(
    titleRes = R.string.carryover_memory_errand_title,
    whenRes = R.string.carryover_memory_errand_when,
    modelRes = R.string.carryover_memory_errand_model,
    pauseRes = R.string.carryover_memory_errand_pause,
    recastRes = R.string.carryover_memory_errand_recast,
  )

private fun promptResources(promptId: CarryoverPromptId): CarryoverPromptResources =
  when (promptId) {
    CarryoverPromptId.DAILY_HYGIENE_NAMING -> {
      CarryoverPromptResources(
        titleRes = R.string.carryover_hygiene_naming_title,
        whenRes = R.string.carryover_hygiene_naming_when,
        modelRes = R.string.carryover_hygiene_naming_model,
        pauseRes = R.string.carryover_hygiene_naming_pause,
        recastRes = R.string.carryover_hygiene_naming_recast,
      )
    }

    CarryoverPromptId.DAILY_HYGIENE_CHOICE_AND_PRINT -> {
      CarryoverPromptResources(
        titleRes = R.string.carryover_hygiene_choice_title,
        whenRes = R.string.carryover_hygiene_choice_when,
        modelRes = R.string.carryover_hygiene_choice_model,
        pauseRes = R.string.carryover_hygiene_choice_pause,
        recastRes = R.string.carryover_hygiene_choice_recast,
      )
    }

    CarryoverPromptId.ANIMALS_SHARED_LOOKING -> {
      CarryoverPromptResources(
        titleRes = R.string.carryover_animals_looking_title,
        whenRes = R.string.carryover_animals_looking_when,
        modelRes = R.string.carryover_animals_looking_model,
        pauseRes = R.string.carryover_animals_looking_pause,
        recastRes = R.string.carryover_animals_looking_recast,
      )
    }

    CarryoverPromptId.MEMORY_TWO_THINGS_ERRAND -> {
      MemoryErrandResources
    }

    CarryoverPromptId.GUESS_WHO_ONE_CLUE_ROUTINE -> {
      CarryoverPromptResources(
        titleRes = R.string.carryover_guess_who_one_clue_title,
        whenRes = R.string.carryover_guess_who_one_clue_when,
        modelRes = R.string.carryover_guess_who_one_clue_model,
        pauseRes = R.string.carryover_guess_who_one_clue_pause,
        recastRes = R.string.carryover_guess_who_one_clue_recast,
      )
    }

    CarryoverPromptId.GUESS_WHO_NEGATION_PLAY -> {
      CarryoverPromptResources(
        titleRes = R.string.carryover_guess_who_negation_title,
        whenRes = R.string.carryover_guess_who_negation_when,
        modelRes = R.string.carryover_guess_who_negation_model,
        pauseRes = R.string.carryover_guess_who_negation_pause,
        recastRes = R.string.carryover_guess_who_negation_recast,
      )
    }

    CarryoverPromptId.GUESS_WHO_PARTNER_DESCRIBE_TURN -> {
      CarryoverPromptResources(
        titleRes = R.string.carryover_guess_who_describe_title,
        whenRes = R.string.carryover_guess_who_describe_when,
        modelRes = R.string.carryover_guess_who_describe_model,
        pauseRes = R.string.carryover_guess_who_describe_pause,
        recastRes = R.string.carryover_guess_who_describe_recast,
      )
    }
  }
