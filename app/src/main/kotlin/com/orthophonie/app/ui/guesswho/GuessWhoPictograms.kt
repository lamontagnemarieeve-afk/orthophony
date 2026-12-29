package com.orthophonie.app.ui.guesswho

import com.orthophonie.app.R
import com.orthophonie.app.domain.model.AccessoryTrait
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.GuessWhoClue
import com.orthophonie.app.domain.model.HairColor

private val GenderFemininePictogram =
  AttributePictogram(R.drawable.ic_trait_gender_f, R.string.guess_who_tile_she)

private val GenderMasculinePictogram =
  AttributePictogram(R.drawable.ic_trait_gender_m, R.string.guess_who_tile_he)

private val BlondHairPictogram =
  AttributePictogram(
    iconRes = R.drawable.ic_trait_hair_blond,
    labelRes = R.string.guess_who_trait_hair_blond,
    preserveColors = true,
  )

private val BrownHairPictogram =
  AttributePictogram(
    iconRes = R.drawable.ic_trait_hair_brown,
    labelRes = R.string.guess_who_trait_hair_brown,
    preserveColors = true,
  )

private val GlassesPictogram =
  AttributePictogram(R.drawable.ic_trait_glasses, R.string.guess_who_trait_with_glasses)

private val NoGlassesPictogram =
  AttributePictogram(R.drawable.ic_trait_no_glasses, R.string.guess_who_trait_without_glasses)

private val HatPictogram =
  AttributePictogram(R.drawable.ic_trait_hat, R.string.guess_who_trait_with_hat)

private val NoHatPictogram =
  AttributePictogram(R.drawable.ic_trait_no_hat, R.string.guess_who_trait_without_hat)

/**
 * Attribute pictogram extensions kept in a separate file to keep [GuessWhoResourceMapper] focused
 * and within Detekt's function-count limit.
 */
fun GuessWhoResourceMapper.cluePictograms(clue: GuessWhoClue): List<AttributePictogram> =
  when (clue) {
    is GuessWhoClue.SingleHairColor -> {
      listOf(hairPictogram(clue.hairColor))
    }

    GuessWhoClue.HasGlasses -> {
      listOf(GlassesPictogram)
    }

    GuessWhoClue.HasHat -> {
      listOf(HatPictogram)
    }

    is GuessWhoClue.GenderAndHair -> {
      listOf(genderPictogram(clue.gender), hairPictogram(clue.hairColor))
    }

    is GuessWhoClue.GenderAndAccessory -> {
      listOf(genderPictogram(clue.gender), accessoryPictogram(clue.accessory))
    }

    is GuessWhoClue.GenderAndAccessories -> {
      listOf(
        genderPictogram(clue.gender),
        if (clue.hasGlasses) GlassesPictogram else NoGlassesPictogram,
        if (clue.hasHat) HatPictogram else NoHatPictogram,
      )
    }
  }

fun GuessWhoResourceMapper.tilePictogram(tileId: DescriptionTileId): AttributePictogram =
  when (tileId) {
    DescriptionTileId.SUBJECT_HE -> {
      GenderMasculinePictogram
    }

    DescriptionTileId.SUBJECT_SHE -> {
      GenderFemininePictogram
    }

    DescriptionTileId.VERB_HAS -> {
      AttributePictogram(R.drawable.ic_tile_has, R.string.guess_who_tile_has)
    }

    DescriptionTileId.VERB_WEARS -> {
      AttributePictogram(R.drawable.ic_tile_wears, R.string.guess_who_tile_wears)
    }

    DescriptionTileId.TRAIT_BLOND_HAIR -> {
      AttributePictogram(
        iconRes = R.drawable.ic_trait_hair_blond,
        labelRes = R.string.guess_who_tile_blond_hair,
        preserveColors = true,
      )
    }

    DescriptionTileId.TRAIT_BROWN_HAIR -> {
      AttributePictogram(
        iconRes = R.drawable.ic_trait_hair_brown,
        labelRes = R.string.guess_who_tile_brown_hair,
        preserveColors = true,
      )
    }

    DescriptionTileId.TRAIT_GLASSES -> {
      AttributePictogram(R.drawable.ic_trait_glasses, R.string.guess_who_tile_glasses)
    }

    DescriptionTileId.TRAIT_HAT -> {
      AttributePictogram(R.drawable.ic_trait_hat, R.string.guess_who_tile_hat)
    }

    DescriptionTileId.CONNECTOR_AND -> {
      AttributePictogram(R.drawable.ic_tile_and, R.string.guess_who_tile_and)
    }

    DescriptionTileId.TRAIT_NO_GLASSES -> {
      AttributePictogram(R.drawable.ic_trait_no_glasses, R.string.guess_who_tile_no_glasses)
    }

    DescriptionTileId.TRAIT_NO_HAT -> {
      AttributePictogram(R.drawable.ic_trait_no_hat, R.string.guess_who_tile_no_hat)
    }
  }

private fun genderPictogram(gender: CharacterGender): AttributePictogram =
  when (gender) {
    CharacterGender.FEMININE -> GenderFemininePictogram
    CharacterGender.MASCULINE -> GenderMasculinePictogram
  }

private fun hairPictogram(hairColor: HairColor): AttributePictogram =
  when (hairColor) {
    HairColor.BLOND -> BlondHairPictogram
    HairColor.BROWN -> BrownHairPictogram
  }

private fun accessoryPictogram(accessory: AccessoryTrait): AttributePictogram =
  when (accessory) {
    AccessoryTrait.GLASSES -> GlassesPictogram
    AccessoryTrait.HAT -> HatPictogram
  }
