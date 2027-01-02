package com.orthophonie.app.ui.guesswho

import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.AccessoryTrait
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoClue
import com.orthophonie.app.domain.model.HairColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessWhoResourceMapperTest {
  @Test
  fun portraitLayers_stacksTraitsBackToFront() {
    val cast = BuiltInGuessWhoCatalog.getCharacters().associateBy { it.id }

    fun layers(id: GuessWhoCharacterId) =
      GuessWhoResourceMapper.portraitLayers(cast.getValue(id)).map { it.drawableRes }

    assertEquals(
      listOf(
        R.drawable.guess_who_background,
        R.drawable.guess_who_hair_back_brown,
        R.drawable.guess_who_shirt,
        R.drawable.guess_who_face,
        R.drawable.guess_who_bangs_brown,
        R.drawable.guess_who_glasses,
        R.drawable.guess_who_hat,
      ),
      layers(GuessWhoCharacterId.CLAIRE),
    )
    assertEquals(
      listOf(
        R.drawable.guess_who_background,
        R.drawable.guess_who_shirt,
        R.drawable.guess_who_face,
        R.drawable.guess_who_short_hair_blond,
      ),
      layers(GuessWhoCharacterId.LUCAS) - R.drawable.guess_who_hat,
    )
  }

  @Test
  fun cluePictograms_mapsAllClueVariantsWithValidResourcesAndUntintedHair() {
    val cases =
      listOf(
        GuessWhoClue.SingleHairColor(HairColor.BLOND) to listOf(R.drawable.ic_trait_hair_blond),
        GuessWhoClue.SingleHairColor(HairColor.BROWN) to listOf(R.drawable.ic_trait_hair_brown),
        GuessWhoClue.HasGlasses to listOf(R.drawable.ic_trait_glasses),
        GuessWhoClue.HasHat to listOf(R.drawable.ic_trait_hat),
        GuessWhoClue.GenderAndHair(CharacterGender.FEMININE, HairColor.BLOND) to
          listOf(R.drawable.ic_trait_gender_f, R.drawable.ic_trait_hair_blond),
        GuessWhoClue.GenderAndHair(CharacterGender.MASCULINE, HairColor.BROWN) to
          listOf(R.drawable.ic_trait_gender_m, R.drawable.ic_trait_hair_brown),
        GuessWhoClue.GenderAndAccessory(CharacterGender.FEMININE, AccessoryTrait.GLASSES) to
          listOf(R.drawable.ic_trait_gender_f, R.drawable.ic_trait_glasses),
        GuessWhoClue.GenderAndAccessory(CharacterGender.MASCULINE, AccessoryTrait.HAT) to
          listOf(R.drawable.ic_trait_gender_m, R.drawable.ic_trait_hat),
        GuessWhoClue.GenderAndAccessories(CharacterGender.FEMININE, hasGlasses = true, hasHat = true) to
          listOf(R.drawable.ic_trait_gender_f, R.drawable.ic_trait_glasses, R.drawable.ic_trait_hat),
        GuessWhoClue.GenderAndAccessories(CharacterGender.FEMININE, hasGlasses = true, hasHat = false) to
          listOf(R.drawable.ic_trait_gender_f, R.drawable.ic_trait_glasses, R.drawable.ic_trait_no_hat),
        GuessWhoClue.GenderAndAccessories(CharacterGender.MASCULINE, hasGlasses = false, hasHat = true) to
          listOf(R.drawable.ic_trait_gender_m, R.drawable.ic_trait_no_glasses, R.drawable.ic_trait_hat),
        GuessWhoClue.GenderAndAccessories(CharacterGender.MASCULINE, hasGlasses = false, hasHat = false) to
          listOf(R.drawable.ic_trait_gender_m, R.drawable.ic_trait_no_glasses, R.drawable.ic_trait_no_hat),
      )

    val hairDrawables = setOf(R.drawable.ic_trait_hair_blond, R.drawable.ic_trait_hair_brown)
    cases.forEach { (clue, expectedIcons) ->
      val pictograms = GuessWhoResourceMapper.cluePictograms(clue)
      assertEquals(expectedIcons, pictograms.map { it.iconRes })
      pictograms.forEach { pictogram ->
        assertNotEquals(0, pictogram.iconRes)
        assertNotEquals(0, pictogram.labelRes)
        assertEquals(pictogram.iconRes in hairDrawables, pictogram.preserveColors)
      }
    }
  }

  @Test
  fun tilePictogram_mapsEveryTileIdWithValidResourcesAndUntintedHair() {
    val hairTiles = setOf(DescriptionTileId.TRAIT_BLOND_HAIR, DescriptionTileId.TRAIT_BROWN_HAIR)
    DescriptionTileId.entries.forEach { tileId ->
      val pictogram = GuessWhoResourceMapper.tilePictogram(tileId)
      assertNotEquals(0, pictogram.iconRes)
      assertNotEquals(0, pictogram.labelRes)
      if (tileId in hairTiles) {
        assertTrue(pictogram.preserveColors)
      } else {
        assertFalse(pictogram.preserveColors)
      }
    }

    assertNotEquals(
      GuessWhoResourceMapper.tilePictogram(DescriptionTileId.TRAIT_GLASSES).iconRes,
      GuessWhoResourceMapper.tilePictogram(DescriptionTileId.TRAIT_NO_GLASSES).iconRes,
    )
    assertNotEquals(
      GuessWhoResourceMapper.tilePictogram(DescriptionTileId.TRAIT_HAT).iconRes,
      GuessWhoResourceMapper.tilePictogram(DescriptionTileId.TRAIT_NO_HAT).iconRes,
    )
  }
}
