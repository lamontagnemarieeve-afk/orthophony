package com.orthophonie.app.domain.model

import com.orthophonie.app.domain.usecase.SessionConfig
import com.orthophonie.app.domain.usecase.StepDownState

/**
 * Stable identifiers for characters in the receptive "Who is it?" (*Qui est-ce ?*) cast.
 */
enum class GuessWhoCharacterId {
  EMMA,
  ZOE,
  CLAIRE,
  JADE,
  LUCAS,
  NOAH,
  LEO,
  HUGO,
}

enum class CharacterGender {
  FEMININE,
  MASCULINE,
}

enum class HairColor {
  BLOND,
  BROWN,
}

enum class AccessoryTrait {
  GLASSES,
  HAT,
}

data class GuessWhoCharacter(
  val id: GuessWhoCharacterId,
  val gender: CharacterGender,
  val hairColor: HairColor,
  val hasGlasses: Boolean,
  val hasHat: Boolean,
)

// Pools of portrait art per variable part (ADR 0010). They vary appearance only, never the traits above.
enum class HairStyle {
  ORIGINAL,
}

enum class GlassesStyle {
  ORIGINAL,
}

enum class HatStyle {
  ORIGINAL,
}

/** A character's portrait styles for one session. A style is unused if the character lacks that part. */
data class CharacterLooks(
  val hair: HairStyle,
  val glasses: GlassesStyle,
  val hat: HatStyle,
)

/**
 * Progressive Information-Carrying Word (ICW) levels grounded in the Derbyshire Language Scheme,
 * Rondal (2013), and Buckley.
 */
enum class GuessWhoStepType(
  val optionCount: Int,
  val informationCarryingWords: Int,
) {
  ONE_TRAIT(optionCount = 3, informationCarryingWords = 1),
  TWO_TRAITS(optionCount = 4, informationCarryingWords = 2),
  THREE_TRAITS_WITH_NEGATION(optionCount = 4, informationCarryingWords = 3),
}

/**
 * Language-neutral descriptive clue predicate evaluated against candidate characters.
 */
sealed interface GuessWhoClue {
  fun matches(character: GuessWhoCharacter): Boolean

  /** Counts how many sub-predicates a character satisfies (used to select near-miss distractors). */
  fun matchedTraitCount(character: GuessWhoCharacter): Int

  data class SingleHairColor(
    val hairColor: HairColor,
  ) : GuessWhoClue {
    override fun matches(character: GuessWhoCharacter): Boolean = character.hairColor == hairColor

    override fun matchedTraitCount(character: GuessWhoCharacter): Int = if (matches(character)) 1 else 0
  }

  data object HasGlasses : GuessWhoClue {
    override fun matches(character: GuessWhoCharacter): Boolean = character.hasGlasses

    override fun matchedTraitCount(character: GuessWhoCharacter): Int = if (matches(character)) 1 else 0
  }

  data object HasHat : GuessWhoClue {
    override fun matches(character: GuessWhoCharacter): Boolean = character.hasHat

    override fun matchedTraitCount(character: GuessWhoCharacter): Int = if (matches(character)) 1 else 0
  }

  data class GenderAndHair(
    val gender: CharacterGender,
    val hairColor: HairColor,
  ) : GuessWhoClue {
    override fun matches(character: GuessWhoCharacter): Boolean =
      character.gender == gender && character.hairColor == hairColor

    override fun matchedTraitCount(character: GuessWhoCharacter): Int =
      (if (character.gender == gender) 1 else 0) +
        (if (character.hairColor == hairColor) 1 else 0)
  }

  data class GenderAndAccessory(
    val gender: CharacterGender,
    val accessory: AccessoryTrait,
  ) : GuessWhoClue {
    override fun matches(character: GuessWhoCharacter): Boolean = character.gender == gender && hasAccessory(character)

    override fun matchedTraitCount(character: GuessWhoCharacter): Int =
      (if (character.gender == gender) 1 else 0) +
        (if (hasAccessory(character)) 1 else 0)

    private fun hasAccessory(character: GuessWhoCharacter): Boolean =
      when (accessory) {
        AccessoryTrait.GLASSES -> character.hasGlasses
        AccessoryTrait.HAT -> character.hasHat
      }
  }

  data class GenderAndAccessories(
    val gender: CharacterGender,
    val hasGlasses: Boolean,
    val hasHat: Boolean,
  ) : GuessWhoClue {
    override fun matches(character: GuessWhoCharacter): Boolean =
      character.gender == gender &&
        character.hasGlasses == hasGlasses &&
        character.hasHat == hasHat

    override fun matchedTraitCount(character: GuessWhoCharacter): Int =
      (if (character.gender == gender) 1 else 0) +
        (if (character.hasGlasses == hasGlasses) 1 else 0) +
        (if (character.hasHat == hasHat) 1 else 0)
  }
}

data class GuessWhoRoundPrompt(
  val targetCharacter: GuessWhoCharacter,
  val stepType: GuessWhoStepType,
  val clue: GuessWhoClue,
  val metadata: ExerciseMetadata,
)

data class GuessWhoRound(
  val index: Int,
  val totalRounds: Int,
  val prompt: GuessWhoRoundPrompt,
  val options: List<GuessWhoCharacter>,
  val eliminatedCharacterIds: Set<GuessWhoCharacterId> = emptySet(),
  val isCompleted: Boolean = false,
  val hadIncorrectAttempt: Boolean = false,
  val incorrectAttemptCount: Int = 0,
  val isStepDownApplied: Boolean = false,
  val fallbackRound: GuessWhoRound? = null,
)

data class GuessWhoSessionState(
  val rounds: List<GuessWhoRound>,
  val looks: Map<GuessWhoCharacterId, CharacterLooks>,
  val currentRoundIndex: Int = 0,
  val isSessionFinished: Boolean = false,
  val sessionConfig: SessionConfig = SessionConfig(),
  val stepDownState: StepDownState = StepDownState(errorThreshold = sessionConfig.stepDownErrorThreshold),
) {
  val currentRound: GuessWhoRound?
    get() = if (isSessionFinished) null else rounds.getOrNull(currentRoundIndex)

  val completedCount: Int
    get() = rounds.count { it.isCompleted }

  val targetCharacters: List<GuessWhoCharacter>
    get() = rounds.map { it.prompt.targetCharacter }
}

data class GuessWhoAnswerResult(
  val state: GuessWhoSessionState,
  val isCorrect: Boolean,
  val wasIgnored: Boolean,
)
