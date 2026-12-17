package com.orthophonie.app.ui.guesswho

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.AccessoryTrait
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoClue
import com.orthophonie.app.domain.model.GuessWhoStepType
import com.orthophonie.app.domain.model.HairColor

data class GuessWhoCharacterResources(
  @param:StringRes val nameRes: Int,
  @param:DrawableRes val illustrationRes: Int,
)

/**
 * Maps language-neutral Guess Who domain models to localized French strings and vector drawables.
 */
object GuessWhoResourceMapper {
  fun characterResources(id: GuessWhoCharacterId): GuessWhoCharacterResources =
    when (id) {
      GuessWhoCharacterId.EMMA -> GuessWhoCharacterResources(R.string.guess_who_name_emma, R.drawable.guess_who_emma)
      GuessWhoCharacterId.ZOE -> GuessWhoCharacterResources(R.string.guess_who_name_zoe, R.drawable.guess_who_zoe)
      GuessWhoCharacterId.CLAIRE -> GuessWhoCharacterResources(R.string.guess_who_name_claire, R.drawable.guess_who_claire)
      GuessWhoCharacterId.JADE -> GuessWhoCharacterResources(R.string.guess_who_name_jade, R.drawable.guess_who_jade)
      GuessWhoCharacterId.LUCAS -> GuessWhoCharacterResources(R.string.guess_who_name_lucas, R.drawable.guess_who_lucas)
      GuessWhoCharacterId.NOAH -> GuessWhoCharacterResources(R.string.guess_who_name_noah, R.drawable.guess_who_noah)
      GuessWhoCharacterId.LEO -> GuessWhoCharacterResources(R.string.guess_who_name_leo, R.drawable.guess_who_leo)
      GuessWhoCharacterId.HUGO -> GuessWhoCharacterResources(R.string.guess_who_name_hugo, R.drawable.guess_who_hugo)
    }

  @StringRes
  fun instructionRes(stepType: GuessWhoStepType): Int =
    when (stepType) {
      GuessWhoStepType.ONE_TRAIT -> R.string.guess_who_instruction_one_trait
      GuessWhoStepType.TWO_TRAITS -> R.string.guess_who_instruction_two_traits
      GuessWhoStepType.THREE_TRAITS_WITH_NEGATION -> R.string.guess_who_instruction_three_traits
    }

  @StringRes
  fun clueRes(clue: GuessWhoClue): Int =
    when (clue) {
      is GuessWhoClue.SingleHairColor ->
        when (clue.hairColor) {
          HairColor.BLOND -> R.string.guess_who_clue_blond_hair
          HairColor.BROWN -> R.string.guess_who_clue_brown_hair
        }
      GuessWhoClue.HasGlasses -> R.string.guess_who_clue_glasses
      GuessWhoClue.HasHat -> R.string.guess_who_clue_hat
      is GuessWhoClue.GenderAndHair ->
        when (clue.gender to clue.hairColor) {
          CharacterGender.FEMININE to HairColor.BLOND -> R.string.guess_who_clue_she_blond_hair
          CharacterGender.FEMININE to HairColor.BROWN -> R.string.guess_who_clue_she_brown_hair
          CharacterGender.MASCULINE to HairColor.BLOND -> R.string.guess_who_clue_he_blond_hair
          else -> R.string.guess_who_clue_he_brown_hair
        }
      is GuessWhoClue.GenderAndAccessory ->
        when (clue.gender to clue.accessory) {
          CharacterGender.FEMININE to AccessoryTrait.GLASSES -> R.string.guess_who_clue_she_glasses
          CharacterGender.FEMININE to AccessoryTrait.HAT -> R.string.guess_who_clue_she_hat
          CharacterGender.MASCULINE to AccessoryTrait.GLASSES -> R.string.guess_who_clue_he_glasses
          else -> R.string.guess_who_clue_he_hat
        }
      is GuessWhoClue.GenderAndAccessories ->
        when (clue.gender) {
          CharacterGender.FEMININE ->
            when {
              clue.hasGlasses && clue.hasHat -> R.string.guess_who_clue_she_glasses_and_hat
              clue.hasGlasses -> R.string.guess_who_clue_she_glasses_no_hat
              clue.hasHat -> R.string.guess_who_clue_she_hat_no_glasses
              else -> R.string.guess_who_clue_she_neither
            }
          CharacterGender.MASCULINE ->
            when {
              clue.hasGlasses && clue.hasHat -> R.string.guess_who_clue_he_glasses_and_hat
              clue.hasGlasses -> R.string.guess_who_clue_he_glasses_no_hat
              clue.hasHat -> R.string.guess_who_clue_he_hat_no_glasses
              else -> R.string.guess_who_clue_he_neither
            }
        }
    }

  @StringRes
  fun hairTraitRes(character: GuessWhoCharacter): Int =
    when (character.hairColor) {
      HairColor.BLOND -> R.string.guess_who_trait_hair_blond
      HairColor.BROWN -> R.string.guess_who_trait_hair_brown
    }

  @StringRes
  fun glassesTraitRes(character: GuessWhoCharacter): Int =
    if (character.hasGlasses) R.string.guess_who_trait_with_glasses else R.string.guess_who_trait_without_glasses

  @StringRes
  fun hatTraitRes(character: GuessWhoCharacter): Int =
    if (character.hasHat) R.string.guess_who_trait_with_hat else R.string.guess_who_trait_without_hat
}
