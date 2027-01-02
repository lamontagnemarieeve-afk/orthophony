package com.orthophonie.app.ui.guesswho

import com.orthophonie.app.R
import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.AccessoryTrait
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.CharacterLooks
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.GlassesStyle
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoClue
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.HairStyle
import com.orthophonie.app.domain.model.HatStyle
import io.kotest.matchers.shouldBe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessWhoResourceMapperTest {
  private val expectedPortraits: Map<GuessWhoCharacterId, List<PortraitLayer>> =
    mapOf(
      GuessWhoCharacterId.EMMA to
        listOf(
          PortraitLayer(R.drawable.guess_who_background, R.color.guess_who_background_emma),
          PortraitLayer(R.drawable.guess_who_hair_back_blond),
          PortraitLayer(R.drawable.guess_who_shirt, R.color.guess_who_shirt_emma),
          PortraitLayer(R.drawable.guess_who_face),
          PortraitLayer(R.drawable.guess_who_bangs_blond),
          PortraitLayer(R.drawable.guess_who_glasses),
        ),
      GuessWhoCharacterId.ZOE to
        listOf(
          PortraitLayer(R.drawable.guess_who_background, R.color.guess_who_background_zoe),
          PortraitLayer(R.drawable.guess_who_hair_back_brown),
          PortraitLayer(R.drawable.guess_who_shirt, R.color.guess_who_shirt_zoe),
          PortraitLayer(R.drawable.guess_who_face),
          PortraitLayer(R.drawable.guess_who_bangs_brown),
          PortraitLayer(R.drawable.guess_who_hat),
        ),
      GuessWhoCharacterId.CLAIRE to
        listOf(
          PortraitLayer(R.drawable.guess_who_background, R.color.guess_who_background_claire),
          PortraitLayer(R.drawable.guess_who_hair_back_brown),
          PortraitLayer(R.drawable.guess_who_shirt, R.color.guess_who_shirt_claire),
          PortraitLayer(R.drawable.guess_who_face),
          PortraitLayer(R.drawable.guess_who_bangs_brown),
          PortraitLayer(R.drawable.guess_who_glasses),
          PortraitLayer(R.drawable.guess_who_hat),
        ),
      GuessWhoCharacterId.JADE to
        listOf(
          PortraitLayer(R.drawable.guess_who_background, R.color.guess_who_background_jade),
          PortraitLayer(R.drawable.guess_who_hair_back_blond),
          PortraitLayer(R.drawable.guess_who_shirt, R.color.guess_who_shirt_jade),
          PortraitLayer(R.drawable.guess_who_face),
          PortraitLayer(R.drawable.guess_who_bangs_blond),
        ),
      GuessWhoCharacterId.LUCAS to
        listOf(
          PortraitLayer(R.drawable.guess_who_background, R.color.guess_who_background_lucas),
          PortraitLayer(R.drawable.guess_who_shirt, R.color.guess_who_shirt_lucas),
          PortraitLayer(R.drawable.guess_who_face),
          PortraitLayer(R.drawable.guess_who_short_hair_blond),
          PortraitLayer(R.drawable.guess_who_hat),
        ),
      GuessWhoCharacterId.NOAH to
        listOf(
          PortraitLayer(R.drawable.guess_who_background, R.color.guess_who_background_noah),
          PortraitLayer(R.drawable.guess_who_shirt, R.color.guess_who_shirt_noah),
          PortraitLayer(R.drawable.guess_who_face),
          PortraitLayer(R.drawable.guess_who_short_hair_brown),
          PortraitLayer(R.drawable.guess_who_glasses),
        ),
      GuessWhoCharacterId.LEO to
        listOf(
          PortraitLayer(R.drawable.guess_who_background, R.color.guess_who_background_leo),
          PortraitLayer(R.drawable.guess_who_shirt, R.color.guess_who_shirt_leo),
          PortraitLayer(R.drawable.guess_who_face),
          PortraitLayer(R.drawable.guess_who_short_hair_blond),
          PortraitLayer(R.drawable.guess_who_glasses),
          PortraitLayer(R.drawable.guess_who_hat),
        ),
      GuessWhoCharacterId.HUGO to
        listOf(
          PortraitLayer(R.drawable.guess_who_background, R.color.guess_who_background_hugo),
          PortraitLayer(R.drawable.guess_who_shirt, R.color.guess_who_shirt_hugo),
          PortraitLayer(R.drawable.guess_who_face),
          PortraitLayer(R.drawable.guess_who_short_hair_brown),
        ),
    )

  @Test
  fun `Given today's styles, When the cast's portraits are layered, Then they stack back to front with tints`() {
    // Arrange
    val builtInCast: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters()
    val todaysLooks: CharacterLooks = CharacterLooks(HairStyle.ORIGINAL, GlassesStyle.ORIGINAL, HatStyle.ORIGINAL)

    // Act
    val layeredPortraits: Map<GuessWhoCharacterId, List<PortraitLayer>> =
      builtInCast.associate { it.id to GuessWhoResourceMapper.portraitLayers(it, todaysLooks) }

    // Assert
    layeredPortraits shouldBe expectedPortraits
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
