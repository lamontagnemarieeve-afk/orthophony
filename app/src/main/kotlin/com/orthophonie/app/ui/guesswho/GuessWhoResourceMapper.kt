package com.orthophonie.app.ui.guesswho

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.orthophonie.app.R
import com.orthophonie.app.domain.model.AccessoryTrait
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionSyntaxIssue
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DescriptionTileRole
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoClue
import com.orthophonie.app.domain.model.GuessWhoDescribeStepType
import com.orthophonie.app.domain.model.GuessWhoStepType
import com.orthophonie.app.domain.model.HairColor

data class GuessWhoCharacterResources(
  @param:StringRes val nameRes: Int,
  @param:ColorRes val backgroundColorRes: Int,
  @param:ColorRes val shirtColorRes: Int,
)

data class PortraitLayer(
  @param:DrawableRes val drawableRes: Int,
  @param:ColorRes val tintRes: Int? = null,
)

data class AttributePictogram(
  @param:DrawableRes val iconRes: Int,
  @param:StringRes val labelRes: Int,
  val preserveColors: Boolean = false,
)

/**
 * Maps language-neutral Guess Who domain models to localized French strings and vector drawables.
 */
object GuessWhoResourceMapper {
  fun characterResources(id: GuessWhoCharacterId): GuessWhoCharacterResources =
    when (id) {
      GuessWhoCharacterId.EMMA -> {
        GuessWhoCharacterResources(
          R.string.guess_who_name_emma,
          R.color.guess_who_background_emma,
          R.color.guess_who_shirt_emma,
        )
      }

      GuessWhoCharacterId.ZOE -> {
        GuessWhoCharacterResources(
          R.string.guess_who_name_zoe,
          R.color.guess_who_background_zoe,
          R.color.guess_who_shirt_zoe,
        )
      }

      GuessWhoCharacterId.CLAIRE -> {
        GuessWhoCharacterResources(
          R.string.guess_who_name_claire,
          R.color.guess_who_background_claire,
          R.color.guess_who_shirt_claire,
        )
      }

      GuessWhoCharacterId.JADE -> {
        GuessWhoCharacterResources(
          R.string.guess_who_name_jade,
          R.color.guess_who_background_jade,
          R.color.guess_who_shirt_jade,
        )
      }

      GuessWhoCharacterId.LUCAS -> {
        GuessWhoCharacterResources(
          R.string.guess_who_name_lucas,
          R.color.guess_who_background_lucas,
          R.color.guess_who_shirt_lucas,
        )
      }

      GuessWhoCharacterId.NOAH -> {
        GuessWhoCharacterResources(
          R.string.guess_who_name_noah,
          R.color.guess_who_background_noah,
          R.color.guess_who_shirt_noah,
        )
      }

      GuessWhoCharacterId.LEO -> {
        GuessWhoCharacterResources(
          R.string.guess_who_name_leo,
          R.color.guess_who_background_leo,
          R.color.guess_who_shirt_leo,
        )
      }

      GuessWhoCharacterId.HUGO -> {
        GuessWhoCharacterResources(
          R.string.guess_who_name_hugo,
          R.color.guess_who_background_hugo,
          R.color.guess_who_shirt_hugo,
        )
      }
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
      is GuessWhoClue.SingleHairColor -> {
        when (clue.hairColor) {
          HairColor.BLOND -> R.string.guess_who_clue_blond_hair
          HairColor.BROWN -> R.string.guess_who_clue_brown_hair
        }
      }

      GuessWhoClue.HasGlasses -> {
        R.string.guess_who_clue_glasses
      }

      GuessWhoClue.HasHat -> {
        R.string.guess_who_clue_hat
      }

      is GuessWhoClue.GenderAndHair -> {
        when (clue.gender to clue.hairColor) {
          CharacterGender.FEMININE to HairColor.BLOND -> R.string.guess_who_clue_she_blond_hair
          CharacterGender.FEMININE to HairColor.BROWN -> R.string.guess_who_clue_she_brown_hair
          CharacterGender.MASCULINE to HairColor.BLOND -> R.string.guess_who_clue_he_blond_hair
          else -> R.string.guess_who_clue_he_brown_hair
        }
      }

      is GuessWhoClue.GenderAndAccessory -> {
        when (clue.gender to clue.accessory) {
          CharacterGender.FEMININE to AccessoryTrait.GLASSES -> R.string.guess_who_clue_she_glasses
          CharacterGender.FEMININE to AccessoryTrait.HAT -> R.string.guess_who_clue_she_hat
          CharacterGender.MASCULINE to AccessoryTrait.GLASSES -> R.string.guess_who_clue_he_glasses
          else -> R.string.guess_who_clue_he_hat
        }
      }

      is GuessWhoClue.GenderAndAccessories -> {
        when (clue.gender) {
          CharacterGender.FEMININE -> {
            when {
              clue.hasGlasses && clue.hasHat -> R.string.guess_who_clue_she_glasses_and_hat
              clue.hasGlasses -> R.string.guess_who_clue_she_glasses_no_hat
              clue.hasHat -> R.string.guess_who_clue_she_hat_no_glasses
              else -> R.string.guess_who_clue_she_neither
            }
          }

          CharacterGender.MASCULINE -> {
            when {
              clue.hasGlasses && clue.hasHat -> R.string.guess_who_clue_he_glasses_and_hat
              clue.hasGlasses -> R.string.guess_who_clue_he_glasses_no_hat
              clue.hasHat -> R.string.guess_who_clue_he_hat_no_glasses
              else -> R.string.guess_who_clue_he_neither
            }
          }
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

  @StringRes
  fun describeInstructionRes(stepType: GuessWhoDescribeStepType): Int =
    when (stepType) {
      GuessWhoDescribeStepType.SIMPLE_CLAUSE -> R.string.guess_who_describe_instruction_simple
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION -> R.string.guess_who_describe_instruction_compound
    }

  @StringRes
  fun voiceInstructionRes(stepType: GuessWhoDescribeStepType): Int =
    when (stepType) {
      GuessWhoDescribeStepType.SIMPLE_CLAUSE -> R.string.guess_who_voice_instruction_simple
      GuessWhoDescribeStepType.COMPOUND_OR_NEGATION -> R.string.guess_who_voice_instruction_compound
    }

  @StringRes
  fun tileLabelRes(tileId: DescriptionTileId): Int =
    when (tileId) {
      DescriptionTileId.SUBJECT_HE -> R.string.guess_who_tile_he
      DescriptionTileId.SUBJECT_SHE -> R.string.guess_who_tile_she
      DescriptionTileId.VERB_HAS -> R.string.guess_who_tile_has
      DescriptionTileId.VERB_WEARS -> R.string.guess_who_tile_wears
      DescriptionTileId.TRAIT_BLOND_HAIR -> R.string.guess_who_tile_blond_hair
      DescriptionTileId.TRAIT_BROWN_HAIR -> R.string.guess_who_tile_brown_hair
      DescriptionTileId.TRAIT_GLASSES -> R.string.guess_who_tile_glasses
      DescriptionTileId.TRAIT_HAT -> R.string.guess_who_tile_hat
      DescriptionTileId.CONNECTOR_AND -> R.string.guess_who_tile_and
      DescriptionTileId.TRAIT_NO_GLASSES -> R.string.guess_who_tile_no_glasses
      DescriptionTileId.TRAIT_NO_HAT -> R.string.guess_who_tile_no_hat
    }

  @StringRes
  fun tileRoleLabelRes(role: DescriptionTileRole): Int =
    when (role) {
      DescriptionTileRole.SUBJECT -> R.string.guess_who_describe_role_subject
      DescriptionTileRole.VERB -> R.string.guess_who_describe_role_verb
      DescriptionTileRole.POSITIVE_TRAIT -> R.string.guess_who_describe_role_trait
      DescriptionTileRole.CONNECTOR -> R.string.guess_who_describe_role_connector
      DescriptionTileRole.NEGATION_TRAIT -> R.string.guess_who_describe_role_negation
    }

  @StringRes
  fun syntaxIssueRes(issue: DescriptionSyntaxIssue): Int =
    when (issue) {
      DescriptionSyntaxIssue.MISSING_SUBJECT -> R.string.guess_who_describe_issue_missing_subject
      DescriptionSyntaxIssue.MISSING_VERB -> R.string.guess_who_describe_issue_missing_verb
      DescriptionSyntaxIssue.MISSING_TRAIT -> R.string.guess_who_describe_issue_missing_trait
      DescriptionSyntaxIssue.WRONG_ORDER -> R.string.guess_who_describe_issue_wrong_order
      DescriptionSyntaxIssue.VERB_TRAIT_MISMATCH -> R.string.guess_who_describe_issue_verb_mismatch
      DescriptionSyntaxIssue.DUPLICATE_TRAIT -> R.string.guess_who_describe_issue_duplicate
      DescriptionSyntaxIssue.CONTRADICTION -> R.string.guess_who_describe_issue_contradiction
    }
}
