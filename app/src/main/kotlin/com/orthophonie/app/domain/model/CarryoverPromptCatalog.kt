package com.orthophonie.app.domain.model

/**
 * Immutable `prompt.*` identifiers mapped 1:1 to `docs/ontology/carryover-prompts.md`.
 *
 * Offline-first static caregiver/partner routine prompts for `calibration.ds_partner_generalization_bridge`.
 * French caregiver copy remains `Draft` pending qualified *orthophoniste* review.
 */
enum class CarryoverPromptId(
  val ontologyId: String,
  val targetIds: Set<TargetId>,
  val themeId: LexiconThemeId? = null,
) {
  DAILY_HYGIENE_NAMING(
    ontologyId = "prompt.daily_hygiene_naming",
    targetIds = setOf(TargetId.LEXICAL_MATCHING, TargetId.RECEPTIVE_WORD_SELECTION),
    themeId = LexiconThemeId.HYGIENE,
  ),
  DAILY_HYGIENE_CHOICE_AND_PRINT(
    ontologyId = "prompt.daily_hygiene_choice_and_print",
    targetIds = setOf(TargetId.LEXICAL_MATCHING, TargetId.RECEPTIVE_WORD_SELECTION),
    themeId = LexiconThemeId.HYGIENE,
  ),
  ANIMALS_SHARED_LOOKING(
    ontologyId = "prompt.animals_shared_looking",
    targetIds = setOf(TargetId.LEXICAL_MATCHING, TargetId.RECEPTIVE_WORD_SELECTION),
    themeId = LexiconThemeId.ANIMALS,
  ),
  MEMORY_TWO_THINGS_ERRAND(
    ontologyId = "prompt.memory_two_things_errand",
    targetIds = setOf(TargetId.VWM_VISUAL_ANCHORED_SPAN),
  ),
  GUESS_WHO_ONE_CLUE_ROUTINE(
    ontologyId = "prompt.guess_who_one_clue_routine",
    targetIds = setOf(TargetId.RECEPTIVE_ATTRIBUTE_IDENTIFICATION),
  ),
  GUESS_WHO_NEGATION_PLAY(
    ontologyId = "prompt.guess_who_negation_play",
    targetIds =
      setOf(
        TargetId.RECEPTIVE_ATTRIBUTE_IDENTIFICATION,
        TargetId.EXPRESSIVE_ATTRIBUTE_DESCRIPTION,
      ),
  ),
  GUESS_WHO_PARTNER_DESCRIBE_TURN(
    ontologyId = "prompt.guess_who_partner_describe_turn",
    targetIds = setOf(TargetId.EXPRESSIVE_ATTRIBUTE_DESCRIPTION),
  ),
}

/**
 * Pure Kotlin lookup mapping `prompt.*` IDs to active clinical targets and lexicon themes.
 */
object CarryoverPromptCatalog {
  private val byOntologyId: Map<String, CarryoverPromptId> =
    CarryoverPromptId.entries.associateBy { it.ontologyId }

  fun findById(ontologyId: String?): CarryoverPromptId? = ontologyId?.let(byOntologyId::get)

  fun forLexicon(
    themeId: LexiconThemeId,
    targetId: TargetId,
  ): CarryoverPromptId =
    when (themeId) {
      LexiconThemeId.HYGIENE -> {
        if (targetId == TargetId.LEXICAL_MATCHING) {
          CarryoverPromptId.DAILY_HYGIENE_NAMING
        } else {
          CarryoverPromptId.DAILY_HYGIENE_CHOICE_AND_PRINT
        }
      }

      LexiconThemeId.ANIMALS -> {
        CarryoverPromptId.ANIMALS_SHARED_LOOKING
      }
    }

  fun forGuessWhoReceptive(stepType: GuessWhoStepType): CarryoverPromptId =
    when (stepType) {
      GuessWhoStepType.ONE_TRAIT,
      GuessWhoStepType.TWO_TRAITS,
      -> CarryoverPromptId.GUESS_WHO_ONE_CLUE_ROUTINE

      GuessWhoStepType.THREE_TRAITS_WITH_NEGATION -> CarryoverPromptId.GUESS_WHO_NEGATION_PLAY
    }

  fun forGuessWhoDescribe(stepType: GuessWhoDescribeStepType): CarryoverPromptId =
    when (stepType) {
      GuessWhoDescribeStepType.SIMPLE_CLAUSE -> CarryoverPromptId.GUESS_WHO_PARTNER_DESCRIBE_TURN
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION -> CarryoverPromptId.GUESS_WHO_NEGATION_PLAY
    }
}
