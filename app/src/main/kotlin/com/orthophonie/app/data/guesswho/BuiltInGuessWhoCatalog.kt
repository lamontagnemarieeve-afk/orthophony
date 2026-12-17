package com.orthophonie.app.data.guesswho

import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.repository.GuessWhoCatalogRepository

/**
 * Offline built-in cast of 8 characters forming a balanced trait grid
 * (gender x glasses x hat, paired with blond/brown hair) for unambiguous 1-to-3 ICW clues.
 */
object BuiltInGuessWhoCatalog : GuessWhoCatalogRepository {
  private val characters =
    listOf(
      GuessWhoCharacter(
        id = GuessWhoCharacterId.EMMA,
        gender = CharacterGender.FEMININE,
        hairColor = HairColor.BLOND,
        hasGlasses = true,
        hasHat = false,
      ),
      GuessWhoCharacter(
        id = GuessWhoCharacterId.ZOE,
        gender = CharacterGender.FEMININE,
        hairColor = HairColor.BROWN,
        hasGlasses = false,
        hasHat = true,
      ),
      GuessWhoCharacter(
        id = GuessWhoCharacterId.CLAIRE,
        gender = CharacterGender.FEMININE,
        hairColor = HairColor.BROWN,
        hasGlasses = true,
        hasHat = true,
      ),
      GuessWhoCharacter(
        id = GuessWhoCharacterId.JADE,
        gender = CharacterGender.FEMININE,
        hairColor = HairColor.BLOND,
        hasGlasses = false,
        hasHat = false,
      ),
      GuessWhoCharacter(
        id = GuessWhoCharacterId.LUCAS,
        gender = CharacterGender.MASCULINE,
        hairColor = HairColor.BLOND,
        hasGlasses = false,
        hasHat = true,
      ),
      GuessWhoCharacter(
        id = GuessWhoCharacterId.NOAH,
        gender = CharacterGender.MASCULINE,
        hairColor = HairColor.BROWN,
        hasGlasses = true,
        hasHat = false,
      ),
      GuessWhoCharacter(
        id = GuessWhoCharacterId.LEO,
        gender = CharacterGender.MASCULINE,
        hairColor = HairColor.BLOND,
        hasGlasses = true,
        hasHat = true,
      ),
      GuessWhoCharacter(
        id = GuessWhoCharacterId.HUGO,
        gender = CharacterGender.MASCULINE,
        hairColor = HairColor.BROWN,
        hasGlasses = false,
        hasHat = false,
      ),
    )

  override fun getCharacters(): List<GuessWhoCharacter> = characters
}
