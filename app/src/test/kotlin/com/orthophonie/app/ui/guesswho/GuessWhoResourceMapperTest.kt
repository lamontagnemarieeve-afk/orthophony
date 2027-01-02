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
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.Test

class GuessWhoResourceMapperTest {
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
  fun `Given every kind of clue, When its pictograms are built, Then they show the clue's traits in order`() {
    // Arrange
    val expectedIcons: Map<GuessWhoClue, List<Int>> = expectedClueIcons()

    // Act
    val shownIcons: Map<GuessWhoClue, List<Int>> =
      expectedIcons.keys.associateWith { clue -> GuessWhoResourceMapper.cluePictograms(clue).map { it.iconRes } }

    // Assert
    shownIcons shouldBe expectedIcons
  }

  @Test
  fun `Given every kind of clue, When its pictograms are built, Then each has an icon and a label`() {
    // Arrange
    val clues: Set<GuessWhoClue> = expectedClueIcons().keys

    // Act
    val pictograms: List<AttributePictogram> = clues.flatMap(GuessWhoResourceMapper::cluePictograms)

    // Assert
    pictograms.forEach { pictogram ->
      pictogram.iconRes shouldNotBe 0
      pictogram.labelRes shouldNotBe 0
    }
  }

  @Test
  fun `Given every kind of clue, When its pictograms are built, Then only hair keeps its own colors`() {
    // Arrange
    val clues: Set<GuessWhoClue> = expectedClueIcons().keys
    val hairDrawables: Set<Int> = setOf(R.drawable.ic_trait_hair_blond, R.drawable.ic_trait_hair_brown)

    // Act
    val pictograms: List<AttributePictogram> = clues.flatMap(GuessWhoResourceMapper::cluePictograms)

    // Assert
    pictograms.forEach { it.preserveColors shouldBe (it.iconRes in hairDrawables) }
  }

  @Test
  fun `Given every description tile, When its pictogram is built, Then it has an icon and a label`() {
    // Arrange
    val tileIds: List<DescriptionTileId> = DescriptionTileId.entries

    // Act
    val pictograms: List<AttributePictogram> = tileIds.map(GuessWhoResourceMapper::tilePictogram)

    // Assert
    pictograms.forEach { pictogram ->
      pictogram.iconRes shouldNotBe 0
      pictogram.labelRes shouldNotBe 0
    }
  }

  @Test
  fun `Given every description tile, When its pictogram is built, Then only hair tiles keep their own colors`() {
    // Arrange
    val tileIds: List<DescriptionTileId> = DescriptionTileId.entries

    // Act
    val tilesKeepingColors: List<DescriptionTileId> =
      tileIds.filter { GuessWhoResourceMapper.tilePictogram(it).preserveColors }

    // Assert
    tilesKeepingColors.shouldContainExactlyInAnyOrder(
      DescriptionTileId.TRAIT_BLOND_HAIR,
      DescriptionTileId.TRAIT_BROWN_HAIR,
    )
  }

  @Test
  fun `Given the glasses tiles, When their pictograms are built, Then with and without glasses look different`() {
    // Arrange
    val withGlasses: DescriptionTileId = DescriptionTileId.TRAIT_GLASSES
    val withoutGlasses: DescriptionTileId = DescriptionTileId.TRAIT_NO_GLASSES

    // Act
    val withGlassesIcon: Int = GuessWhoResourceMapper.tilePictogram(withGlasses).iconRes
    val withoutGlassesIcon: Int = GuessWhoResourceMapper.tilePictogram(withoutGlasses).iconRes

    // Assert
    withGlassesIcon shouldNotBe withoutGlassesIcon
  }

  @Test
  fun `Given the hat tiles, When their pictograms are built, Then with and without a hat look different`() {
    // Arrange
    val withHat: DescriptionTileId = DescriptionTileId.TRAIT_HAT
    val withoutHat: DescriptionTileId = DescriptionTileId.TRAIT_NO_HAT

    // Act
    val withHatIcon: Int = GuessWhoResourceMapper.tilePictogram(withHat).iconRes
    val withoutHatIcon: Int = GuessWhoResourceMapper.tilePictogram(withoutHat).iconRes

    // Assert
    withHatIcon shouldNotBe withoutHatIcon
  }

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

  private fun expectedClueIcons(): Map<GuessWhoClue, List<Int>> =
    mapOf(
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
}
