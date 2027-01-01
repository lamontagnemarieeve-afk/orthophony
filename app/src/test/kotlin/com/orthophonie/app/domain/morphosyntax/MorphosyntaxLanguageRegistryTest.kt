package com.orthophonie.app.domain.morphosyntax

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionSyntaxIssue
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DescriptionTileRole
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.ParsedVoiceTraits
import com.orthophonie.app.domain.model.VoiceCheckResult
import com.orthophonie.app.domain.usecase.GuessWhoDescribeEngine
import com.orthophonie.app.domain.usecase.GuessWhoVoiceEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MorphosyntaxLanguageRegistryTest {
  private val characters = BuiltInGuessWhoCatalog.getCharacters()

  @After
  fun tearDown() {
    MorphosyntaxLanguageRegistry.resetToDefaults()
  }

  private fun character(id: GuessWhoCharacterId): GuessWhoCharacter = characters.first { it.id == id }

  @Test
  fun registry_resolvesBuiltInFrenchAndEnglishWithRegionalAndCaseNormalization() {
    assertSame(FrenchMorphosyntaxPack, MorphosyntaxLanguageRegistry.defaultPack)
    assertSame(FrenchMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve(null))
    assertSame(FrenchMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve("fr_CA"))
    assertSame(FrenchMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve("FR-fr"))

    assertSame(EnglishMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve("en"))
    assertSame(EnglishMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve("en_GB"))
    assertSame(EnglishMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve("EN-US"))

    assertNull(MorphosyntaxLanguageRegistry.find("ja-JP"))
    assertSame(FrenchMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve("ja-JP"))
    assertTrue(
      MorphosyntaxLanguageRegistry.registeredPacks().map { it.languageCode }.containsAll(listOf("fr", "en")),
    )
  }

  @Test
  fun registry_supportsExactRegionalOverrideWithoutAffectingBaseLanguage() {
    val canadianFrench =
      object : MorphosyntaxLanguagePack {
        override val languageCode: String = "fr-CA"
        override val defaultSpeechLocale: String = "fr-CA"
        override val descriptionGrammar: DescriptionGrammar = FrenchMorphosyntaxPack.descriptionGrammar
        override val voiceTraitParser: VoiceTraitParser = FrenchMorphosyntaxPack.voiceTraitParser
      }

    MorphosyntaxLanguageRegistry.register(canadianFrench)
    assertSame(canadianFrench, MorphosyntaxLanguageRegistry.resolve("fr_CA"))
    assertSame(FrenchMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve("fr-FR"))

    MorphosyntaxLanguageRegistry.unregister("fr-CA")
    assertSame(FrenchMorphosyntaxPack, MorphosyntaxLanguageRegistry.resolve("fr_CA"))
  }

  @Test(expected = IllegalArgumentException::class)
  fun registry_rejectsBlankLanguageCode() {
    val invalidPack =
      object : MorphosyntaxLanguagePack {
        override val languageCode: String = "   "
        override val defaultSpeechLocale: String = "fr-FR"
        override val descriptionGrammar: DescriptionGrammar = FrenchMorphosyntaxPack.descriptionGrammar
        override val voiceTraitParser: VoiceTraitParser = FrenchMorphosyntaxPack.voiceTraitParser
      }
    MorphosyntaxLanguageRegistry.register(invalidPack)
  }

  @Test
  fun englishPack_parsesSynonymsNegationsAndContradictions() {
    val parser = EnglishMorphosyntaxPack.voiceTraitParser

    val positive = parser.parseTraits("She is a girl, brunette, wearing glasses and a cap!")
    assertEquals(CharacterGender.FEMININE, positive.gender)
    assertEquals(HairColor.BROWN, positive.hairColor)
    assertEquals(true, positive.hasGlasses)
    assertEquals(true, positive.hasHat)
    assertFalse(positive.hasContradiction)

    val negated = parser.parseTraits("He has blond hair, no glasses and without a hat")
    assertEquals(CharacterGender.MASCULINE, negated.gender)
    assertEquals(HairColor.BLOND, negated.hairColor)
    assertEquals(false, negated.hasGlasses)
    assertEquals(false, negated.hasHat)
    assertFalse(negated.hasContradiction)

    val neither = parser.parseTraits("She has neither glasses nor a hat")
    assertEquals(CharacterGender.FEMININE, neither.gender)
    assertNull(neither.hairColor)
    assertEquals(false, neither.hasGlasses)
    assertEquals(false, neither.hasHat)
    assertFalse(neither.hasContradiction)

    val doesntWear = parser.parseTraits("He doesn't wear glasses and wears a beanie")
    assertEquals(CharacterGender.MASCULINE, doesntWear.gender)
    assertEquals(false, doesntWear.hasGlasses)
    assertEquals(true, doesntWear.hasHat)
    assertFalse(doesntWear.hasContradiction)

    assertTrue(parser.parseTraits("He has glasses and no glasses").hasContradiction)
  }

  @Test
  fun englishPack_evaluatesBoardAndCompletesVoiceRound() {
    val parser = EnglishMorphosyntaxPack.voiceTraitParser
    val emma = character(GuessWhoCharacterId.EMMA) // F, BLOND, glasses=true, hat=false
    val jade = character(GuessWhoCharacterId.JADE) // F, BLOND, glasses=false, hat=false
    val claire = character(GuessWhoCharacterId.CLAIRE) // F, BROWN, glasses=true, hat=true
    val noah = character(GuessWhoCharacterId.NOAH) // M, BROWN, glasses=true, hat=false
    val board = listOf(emma, jade, claire, noah)

    val unique =
      GuessWhoVoiceEngine.evaluateTranscript(
        rawText = "She wears glasses without a hat",
        target = emma,
        candidates = board,
        parser = parser,
      )
    assertEquals(GuessWhoCharacterId.EMMA, (unique as VoiceCheckResult.UniqueMatch).characterId)

    val mismatch =
      GuessWhoVoiceEngine.evaluateTranscript(
        rawText = "He wears glasses",
        target = emma,
        candidates = board,
        parser = parser,
      )
    assertEquals(
      setOf(GuessWhoCharacterId.NOAH),
      (mismatch as VoiceCheckResult.DoesNotMatchTarget).matchingCharacterIds,
    )

    val session = GuessWhoVoiceEngine.createSession(characters, Random(11), EnglishMorphosyntaxPack)
    assertEquals("en", session.languageCode)
    val submit =
      GuessWhoVoiceEngine.submitTranscript(
        state = session,
        transcript = englishDescriptionFor(session.currentRound!!.targetCharacter),
      )
    assertTrue(submit.isUniqueSuccess)
  }

  @Test
  fun openClosed_customSovLanguagePackWorksWithDescribeAndVoiceEnginesWithoutModification() {
    val sovPack = createSyntheticSovPack()
    MorphosyntaxLanguageRegistry.register(sovPack)
    assertNotNull(MorphosyntaxLanguageRegistry.find("xx-sov"))

    val emma = character(GuessWhoCharacterId.EMMA)
    val jade = character(GuessWhoCharacterId.JADE)
    val board = listOf(emma, jade)

    // SVO order is rejected by the SOV grammar.
    val wrongOrder =
      GuessWhoDescribeEngine.evaluateTiles(
        tiles = listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_GLASSES),
        target = emma,
        candidates = board,
        grammar = sovPack.descriptionGrammar,
      )
    assertEquals(DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER), wrongOrder)

    // SOV order (SUBJECT TRAIT VERB) succeeds through the exact same engine.
    val validSov =
      GuessWhoDescribeEngine.evaluateTiles(
        tiles = listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.TRAIT_GLASSES, DescriptionTileId.VERB_WEARS),
        target = emma,
        candidates = board,
        grammar = sovPack.descriptionGrammar,
      )
    assertEquals(DescriptionCheckResult.UniqueMatch(GuessWhoCharacterId.EMMA), validSov)

    // Complete a full tile session using the registered SOV pack (resolved via session.languageCode).
    var describeState = GuessWhoDescribeEngine.createSession(characters, Random(21), sovPack)
    assertEquals("xx-sov", describeState.languageCode)
    repeat(describeState.rounds.size) {
      val round = describeState.currentRound!!
      sovDescriptionFor(round.targetCharacter).forEach { tile ->
        describeState = GuessWhoDescribeEngine.appendTile(describeState, tile)
      }
      val result = GuessWhoDescribeEngine.submitDescription(describeState)
      assertTrue(result.isUniqueSuccess)
      describeState = GuessWhoDescribeEngine.advanceToNextRound(result.state)
    }
    assertTrue(describeState.isSessionFinished)

    // Voice session resolves the custom parser from state.languageCode without engine changes.
    val voiceState = GuessWhoVoiceEngine.createSession(characters, Random(21), sovPack)
    assertEquals("xx-sov", voiceState.languageCode)
    val target = voiceState.currentRound!!.targetCharacter
    val spoken =
      buildString {
        append(if (target.gender == CharacterGender.MASCULINE) "M " else "F ")
        append(if (target.hairColor == HairColor.BLOND) "BLOND " else "BROWN ")
        append(if (target.hasGlasses) "G+ " else "G- ")
        append(if (target.hasHat) "H+" else "H-")
      }
    val voiceResult = GuessWhoVoiceEngine.submitTranscript(voiceState, spoken)
    assertTrue(voiceResult.isUniqueSuccess)
  }

  @Test
  fun descriptionGrammar_starterModelMatchesTargetGenderAndRespectsCustomOverrides() {
    val emma = character(GuessWhoCharacterId.EMMA) // F
    val lucas = character(GuessWhoCharacterId.LUCAS) // M

    listOf(FrenchMorphosyntaxPack, EnglishMorphosyntaxPack).forEach { pack ->
      val emmaStarter = pack.descriptionGrammar.starterModelFor(emma)
      val lucasStarter = pack.descriptionGrammar.starterModelFor(lucas)
      assertEquals(listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.VERB_HAS), emmaStarter)
      assertEquals(listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_HAS), lucasStarter)
    }

    val sovPack = createSyntheticSovPack()
    assertEquals(
      listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.TRAIT_BLOND_HAIR),
      sovPack.descriptionGrammar.starterModelFor(emma),
    )

    val customStarter = listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_WEARS)
    val customGrammar =
      object : DescriptionGrammar {
        override val tileBankGroups: List<List<DescriptionTileId>> = emptyList()

        override fun validate(tiles: List<DescriptionTileId>): DescriptionGrammarResult =
          DescriptionGrammarResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_SUBJECT)

        override fun simplePositiveCluesFor(target: GuessWhoCharacter): List<List<DescriptionTileId>> = emptyList()

        override fun starterModelFor(target: GuessWhoCharacter): List<DescriptionTileId> = customStarter
      }
    assertEquals(customStarter, customGrammar.starterModelFor(lucas))
  }

  private fun englishDescriptionFor(target: GuessWhoCharacter): String {
    val subject = if (target.gender == CharacterGender.MASCULINE) "he" else "she"
    val hair = if (target.hairColor == HairColor.BLOND) "blond hair" else "brown hair"
    val glasses = if (target.hasGlasses) "wearing glasses" else "no glasses"
    val hat = if (target.hasHat) "and a hat" else "without a hat"
    return "$subject has $hair, $glasses $hat"
  }

  private fun sovDescriptionFor(target: GuessWhoCharacter): List<DescriptionTileId> {
    val subject =
      if (target.gender == CharacterGender.MASCULINE) {
        DescriptionTileId.SUBJECT_HE
      } else {
        DescriptionTileId.SUBJECT_SHE
      }
    val hair =
      if (target.hairColor == HairColor.BLOND) {
        DescriptionTileId.TRAIT_BLOND_HAIR
      } else {
        DescriptionTileId.TRAIT_BROWN_HAIR
      }
    val glasses = if (target.hasGlasses) DescriptionTileId.TRAIT_GLASSES else DescriptionTileId.TRAIT_NO_GLASSES
    val hat = if (target.hasHat) DescriptionTileId.TRAIT_HAT else DescriptionTileId.TRAIT_NO_HAT
    return listOf(subject, hair, glasses, hat, DescriptionTileId.VERB_HAS)
  }

  private fun createSyntheticSovPack(): MorphosyntaxLanguagePack {
    val sovGrammar =
      object : DescriptionGrammar {
        override val tileBankGroups: List<List<DescriptionTileId>> =
          listOf(
            listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.SUBJECT_SHE),
            listOf(
              DescriptionTileId.TRAIT_BLOND_HAIR,
              DescriptionTileId.TRAIT_BROWN_HAIR,
              DescriptionTileId.TRAIT_GLASSES,
              DescriptionTileId.TRAIT_HAT,
              DescriptionTileId.TRAIT_NO_GLASSES,
              DescriptionTileId.TRAIT_NO_HAT,
            ),
            listOf(DescriptionTileId.VERB_HAS, DescriptionTileId.VERB_WEARS),
          )

        override fun validate(tiles: List<DescriptionTileId>): DescriptionGrammarResult {
          val first = tiles.firstOrNull()
          val last = tiles.lastOrNull()
          val middle = if (tiles.size >= 3) tiles.subList(1, tiles.size - 1) else emptyList()
          val validRoles =
            first?.role == DescriptionTileRole.SUBJECT &&
              last?.role == DescriptionTileRole.VERB &&
              middle.isNotEmpty() &&
              middle.all {
                it.role == DescriptionTileRole.POSITIVE_TRAIT || it.role == DescriptionTileRole.NEGATION_TRAIT
              }
          val result =
            if (!validRoles) {
              DescriptionGrammarResult.SyntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER)
            } else {
              val semanticIssue = SvoDescriptionGrammar.validateVerbTraitAndSemantics(last, middle)
              if (semanticIssue != null) {
                DescriptionGrammarResult.SyntaxProblem(semanticIssue)
              } else {
                val gender =
                  if (first == DescriptionTileId.SUBJECT_HE) CharacterGender.MASCULINE else CharacterGender.FEMININE
                DescriptionGrammarResult.Valid(gender = gender, traits = middle.toSet())
              }
            }
          return result
        }

        override fun simplePositiveCluesFor(target: GuessWhoCharacter): List<List<DescriptionTileId>> {
          val subject =
            if (target.gender == CharacterGender.MASCULINE) {
              DescriptionTileId.SUBJECT_HE
            } else {
              DescriptionTileId.SUBJECT_SHE
            }
          val hair =
            if (target.hairColor == HairColor.BLOND) {
              DescriptionTileId.TRAIT_BLOND_HAIR
            } else {
              DescriptionTileId.TRAIT_BROWN_HAIR
            }
          return buildList {
            add(listOf(subject, hair, DescriptionTileId.VERB_HAS))
            if (target.hasGlasses) add(listOf(subject, DescriptionTileId.TRAIT_GLASSES, DescriptionTileId.VERB_WEARS))
            if (target.hasHat) add(listOf(subject, DescriptionTileId.TRAIT_HAT, DescriptionTileId.VERB_WEARS))
          }
        }
      }

    val sovParser =
      VoiceTraitParser { raw ->
        val tokens = raw.uppercase().split(Regex("\\s+")).toSet()
        ParsedVoiceTraits(
          rawText = raw,
          normalizedText = raw.lowercase(),
          gender =
            when {
              "M" in tokens -> CharacterGender.MASCULINE
              "F" in tokens -> CharacterGender.FEMININE
              else -> null
            },
          hairColor =
            when {
              "BLOND" in tokens -> HairColor.BLOND
              "BROWN" in tokens -> HairColor.BROWN
              else -> null
            },
          hasGlasses =
            when {
              "G+" in tokens -> true
              "G-" in tokens -> false
              else -> null
            },
          hasHat =
            when {
              "H+" in tokens -> true
              "H-" in tokens -> false
              else -> null
            },
        )
      }

    return object : MorphosyntaxLanguagePack {
      override val languageCode: String = "xx-sov"
      override val defaultSpeechLocale: String = "xx-SOV"
      override val descriptionGrammar: DescriptionGrammar = sovGrammar
      override val voiceTraitParser: VoiceTraitParser = sovParser
    }
  }
}
