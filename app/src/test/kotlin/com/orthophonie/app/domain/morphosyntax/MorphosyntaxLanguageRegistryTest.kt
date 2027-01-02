package com.orthophonie.app.domain.morphosyntax

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionSyntaxIssue
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DescriptionTileRole
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoDescribeSubmitResult
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.ParsedVoiceTraits
import com.orthophonie.app.domain.model.VoiceCheckResult
import com.orthophonie.app.domain.usecase.GuessWhoDescribeEngine
import com.orthophonie.app.domain.usecase.GuessWhoVoiceEngine
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.mockk.every
import io.mockk.mockk
import org.junit.After
import org.junit.Test
import kotlin.random.Random

class MorphosyntaxLanguageRegistryTest {
  private val characters: List<GuessWhoCharacter> = BuiltInGuessWhoCatalog.getCharacters()

  @After
  fun tearDown() {
    MorphosyntaxLanguageRegistry.resetToDefaults()
  }

  @Test
  fun `Given the built-in packs, When the default pack is read, Then it is French`() {
    // Arrange
    val builtInDefault: MorphosyntaxLanguagePack = FrenchMorphosyntaxPack

    // Act
    val defaultPack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.defaultPack

    // Assert
    defaultPack shouldBeSameInstanceAs builtInDefault
  }

  @Test
  fun `Given no language tag, When a pack is resolved, Then it is French`() {
    // Arrange
    val noLanguageTag: String? = null

    // Act
    val languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve(noLanguageTag)

    // Assert
    languagePack shouldBeSameInstanceAs FrenchMorphosyntaxPack
  }

  @Test
  fun `Given regional or mixed-case French tags, When packs are resolved, Then each is French`() {
    // Arrange
    val languageTags: List<String> = listOf("fr_CA", "FR-fr")

    // Act and Assert
    languageTags.forEach { languageTag ->
      withClue(languageTag) {
        MorphosyntaxLanguageRegistry.resolve(languageTag) shouldBeSameInstanceAs FrenchMorphosyntaxPack
      }
    }
  }

  @Test
  fun `Given regional or mixed-case English tags, When packs are resolved, Then each is English`() {
    // Arrange
    val languageTags: List<String> = listOf("en", "en_GB", "EN-US")

    // Act and Assert
    languageTags.forEach { languageTag ->
      withClue(languageTag) {
        MorphosyntaxLanguageRegistry.resolve(languageTag) shouldBeSameInstanceAs EnglishMorphosyntaxPack
      }
    }
  }

  @Test
  fun `Given an unregistered language, When a pack is searched for, Then none is found`() {
    // Arrange
    val unregisteredTag: String = "ja-JP"

    // Act
    val languagePack: MorphosyntaxLanguagePack? = MorphosyntaxLanguageRegistry.find(unregisteredTag)

    // Assert
    languagePack.shouldBeNull()
  }

  @Test
  fun `Given an unregistered language, When a pack is resolved, Then it falls back to French`() {
    // Arrange
    val unregisteredTag: String = "ja-JP"

    // Act
    val languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve(unregisteredTag)

    // Assert
    languagePack shouldBeSameInstanceAs FrenchMorphosyntaxPack
  }

  @Test
  fun `Given the built-in registry, When registered packs are listed, Then French and English are among them`() {
    // Arrange
    val builtInLanguages: List<String> = listOf("fr", "en")

    // Act
    val registeredLanguages: List<String> = MorphosyntaxLanguageRegistry.registeredPacks().map { it.languageCode }

    // Assert
    registeredLanguages shouldContainAll builtInLanguages
  }

  @Test
  fun `Given a registered Canadian French pack, When Canadian French is resolved, Then that pack is used`() {
    // Arrange
    val canadianFrench: MorphosyntaxLanguagePack = aLanguagePackFor("fr-CA")
    MorphosyntaxLanguageRegistry.register(canadianFrench)

    // Act
    val languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve("fr_CA")

    // Assert
    languagePack shouldBeSameInstanceAs canadianFrench
  }

  @Test
  fun `Given a registered Canadian French pack, When France French is resolved, Then the base French pack is used`() {
    // Arrange
    MorphosyntaxLanguageRegistry.register(aLanguagePackFor("fr-CA"))

    // Act
    val languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve("fr-FR")

    // Assert
    languagePack shouldBeSameInstanceAs FrenchMorphosyntaxPack
  }

  @Test
  fun `Given an unregistered Canadian French pack, When Canadian French is resolved, Then base French is used`() {
    // Arrange
    MorphosyntaxLanguageRegistry.register(aLanguagePackFor("fr-CA"))
    MorphosyntaxLanguageRegistry.unregister("fr-CA")

    // Act
    val languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve("fr_CA")

    // Assert
    languagePack shouldBeSameInstanceAs FrenchMorphosyntaxPack
  }

  @Test
  fun `Given a pack with a blank language code, When it is registered, Then it is rejected`() {
    // Arrange
    val blankPack: MorphosyntaxLanguagePack = aLanguagePackFor("   ")

    // Act and Assert
    shouldThrow<IllegalArgumentException> { MorphosyntaxLanguageRegistry.register(blankPack) }
  }

  @Test
  fun `Given English synonyms for worn items, When parsed, Then every trait is recognised`() {
    // Arrange
    val englishParser: VoiceTraitParser = EnglishMorphosyntaxPack.voiceTraitParser

    // Act
    val traits: ParsedVoiceTraits = englishParser.parseTraits("She is a girl, brunette, wearing glasses and a cap!")

    // Assert
    traits.gender shouldBe CharacterGender.FEMININE
    traits.hairColor shouldBe HairColor.BROWN
    traits.hasGlasses shouldBe true
    traits.hasHat shouldBe true
    traits.hasContradiction.shouldBeFalse()
  }

  @Test
  fun `Given the English words no and without, When parsed, Then glasses and hat are negated`() {
    // Arrange
    val englishParser: VoiceTraitParser = EnglishMorphosyntaxPack.voiceTraitParser

    // Act
    val traits: ParsedVoiceTraits = englishParser.parseTraits("He has blond hair, no glasses and without a hat")

    // Assert
    traits.gender shouldBe CharacterGender.MASCULINE
    traits.hairColor shouldBe HairColor.BLOND
    traits.hasGlasses shouldBe false
    traits.hasHat shouldBe false
    traits.hasContradiction.shouldBeFalse()
  }

  @Test
  fun `Given an English neither-nor, When parsed, Then both items are negated and hair is unknown`() {
    // Arrange
    val englishParser: VoiceTraitParser = EnglishMorphosyntaxPack.voiceTraitParser

    // Act
    val traits: ParsedVoiceTraits = englishParser.parseTraits("She has neither glasses nor a hat")

    // Assert
    traits.gender shouldBe CharacterGender.FEMININE
    traits.hairColor.shouldBeNull()
    traits.hasGlasses shouldBe false
    traits.hasHat shouldBe false
    traits.hasContradiction.shouldBeFalse()
  }

  @Test
  fun `Given an English doesn't wear, When parsed, Then only the following item is negated`() {
    // Arrange
    val englishParser: VoiceTraitParser = EnglishMorphosyntaxPack.voiceTraitParser

    // Act
    val traits: ParsedVoiceTraits = englishParser.parseTraits("He doesn't wear glasses and wears a beanie")

    // Assert
    traits.gender shouldBe CharacterGender.MASCULINE
    traits.hasGlasses shouldBe false
    traits.hasHat shouldBe true
    traits.hasContradiction.shouldBeFalse()
  }

  @Test
  fun `Given contradicting English clues, When parsed, Then a contradiction is flagged`() {
    // Arrange
    val englishParser: VoiceTraitParser = EnglishMorphosyntaxPack.voiceTraitParser

    // Act
    val traits: ParsedVoiceTraits = englishParser.parseTraits("He has glasses and no glasses")

    // Assert
    traits.hasContradiction.shouldBeTrue()
  }

  @Test
  fun `Given an English description fitting only the target, When checked, Then the target is the unique match`() {
    // Arrange
    val emma: GuessWhoCharacter = character(GuessWhoCharacterId.EMMA) // F, BLOND, glasses, no hat

    // Act
    val result: VoiceCheckResult = checkAgainstEnglishBoard("She wears glasses without a hat", target = emma)

    // Assert
    result.shouldBeInstanceOf<VoiceCheckResult.UniqueMatch>().characterId shouldBe GuessWhoCharacterId.EMMA
  }

  @Test
  fun `Given an English description of someone else, When checked, Then the matching characters are reported`() {
    // Arrange
    val emma: GuessWhoCharacter = character(GuessWhoCharacterId.EMMA) // F, BLOND, glasses, no hat

    // Act
    val result: VoiceCheckResult = checkAgainstEnglishBoard("He wears glasses", target = emma)

    // Assert
    val mismatch: VoiceCheckResult.DoesNotMatchTarget = result.shouldBeInstanceOf()
    mismatch.matchingCharacterIds shouldBe setOf(GuessWhoCharacterId.NOAH)
  }

  @Test
  fun `Given the English pack, When a voice session is created, Then it is an English session`() {
    // Arrange
    val randomSeed: Random = Random(11)

    // Act
    val session: GuessWhoVoiceSessionState =
      GuessWhoVoiceEngine.createSession(characters, randomSeed, EnglishMorphosyntaxPack)

    // Assert
    session.languageCode shouldBe "en"
  }

  @Test
  fun `Given an English voice session, When the target is described, Then the round succeeds`() {
    // Arrange
    val session: GuessWhoVoiceSessionState =
      GuessWhoVoiceEngine.createSession(characters, Random(11), EnglishMorphosyntaxPack)
    val description: String = englishDescriptionFor(session.currentRound!!.targetCharacter)

    // Act
    val succeeded: Boolean = GuessWhoVoiceEngine.submitTranscript(session, description).isUniqueSuccess

    // Assert
    succeeded.shouldBeTrue()
  }

  @Test
  fun `Given a custom language pack, When it is registered, Then it can be found`() {
    // Arrange
    val sovPack: MorphosyntaxLanguagePack = aSovLanguagePack()

    // Act
    MorphosyntaxLanguageRegistry.register(sovPack)

    // Assert
    MorphosyntaxLanguageRegistry.find("xx-sov").shouldNotBeNull()
  }

  @Test
  fun `Given an SOV grammar, When tiles are in SVO order, Then the word order is rejected`() {
    // Arrange
    val sovPack: MorphosyntaxLanguagePack = aSovLanguagePack()
    MorphosyntaxLanguageRegistry.register(sovPack)
    val emma: GuessWhoCharacter = character(GuessWhoCharacterId.EMMA)
    val board: List<GuessWhoCharacter> = listOf(emma, character(GuessWhoCharacterId.JADE))

    // Act
    val result: DescriptionCheckResult =
      GuessWhoDescribeEngine.evaluateTiles(
        tiles = listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_GLASSES),
        target = emma,
        candidates = board,
        grammar = sovPack.descriptionGrammar,
      )

    // Assert
    result shouldBe DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER)
  }

  @Test
  fun `Given an SOV grammar, When tiles are in SOV order, Then the target is the unique match`() {
    // Arrange
    val sovPack: MorphosyntaxLanguagePack = aSovLanguagePack()
    MorphosyntaxLanguageRegistry.register(sovPack)
    val emma: GuessWhoCharacter = character(GuessWhoCharacterId.EMMA)
    val board: List<GuessWhoCharacter> = listOf(emma, character(GuessWhoCharacterId.JADE))

    // Act
    val result: DescriptionCheckResult =
      GuessWhoDescribeEngine.evaluateTiles(
        tiles = listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.TRAIT_GLASSES, DescriptionTileId.VERB_WEARS),
        target = emma,
        candidates = board,
        grammar = sovPack.descriptionGrammar,
      )

    // Assert
    result shouldBe DescriptionCheckResult.UniqueMatch(GuessWhoCharacterId.EMMA)
  }

  @Test
  fun `Given a custom language pack, When a description session is created, Then it carries that language`() {
    // Arrange
    val sovPack: MorphosyntaxLanguagePack = aSovLanguagePack()
    MorphosyntaxLanguageRegistry.register(sovPack)

    // Act
    val session: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.createSession(characters, Random(21), sovPack)

    // Assert
    session.languageCode shouldBe "xx-sov"
  }

  @Test
  fun `Given a custom language pack, When a voice session is created, Then it carries that language`() {
    // Arrange
    val sovPack: MorphosyntaxLanguagePack = aSovLanguagePack()
    MorphosyntaxLanguageRegistry.register(sovPack)

    // Act
    val session: GuessWhoVoiceSessionState = GuessWhoVoiceEngine.createSession(characters, Random(21), sovPack)

    // Assert
    session.languageCode shouldBe "xx-sov"
  }

  @Test
  fun `Given a custom language tile session, When every target is described, Then every round succeeds and it ends`() {
    // Arrange
    val sovPack: MorphosyntaxLanguagePack = aSovLanguagePack()
    MorphosyntaxLanguageRegistry.register(sovPack)
    var session: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.createSession(characters, Random(21), sovPack)

    // Act and Assert
    repeat(session.rounds.size) {
      sovDescriptionFor(session.currentRound!!.targetCharacter).forEach { tile ->
        session = GuessWhoDescribeEngine.appendTile(session, tile)
      }
      val submission: GuessWhoDescribeSubmitResult = GuessWhoDescribeEngine.submitDescription(session)
      submission.isUniqueSuccess.shouldBeTrue()
      session = GuessWhoDescribeEngine.advanceToNextRound(submission.state)
    }
    session.isSessionFinished.shouldBeTrue()
  }

  @Test
  fun `Given a custom language voice session, When the target is spoken, Then the round succeeds`() {
    // Arrange
    val sovPack: MorphosyntaxLanguagePack = aSovLanguagePack()
    MorphosyntaxLanguageRegistry.register(sovPack)
    val session: GuessWhoVoiceSessionState = GuessWhoVoiceEngine.createSession(characters, Random(21), sovPack)
    val spoken: String = sovTranscriptFor(session.currentRound!!.targetCharacter)

    // Act
    val succeeded: Boolean = GuessWhoVoiceEngine.submitTranscript(session, spoken).isUniqueSuccess

    // Assert
    succeeded.shouldBeTrue()
  }

  @Test
  fun `Given a girl target, When French and English give a starter model, Then it opens with she has`() {
    // Arrange
    val target: GuessWhoCharacter = character(GuessWhoCharacterId.EMMA)
    val builtInPacks: List<MorphosyntaxLanguagePack> = listOf(FrenchMorphosyntaxPack, EnglishMorphosyntaxPack)

    // Act and Assert
    builtInPacks.forEach { languagePack ->
      withClue(languagePack.languageCode) {
        languagePack.descriptionGrammar.starterModelFor(target) shouldBe
          listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.VERB_HAS)
      }
    }
  }

  @Test
  fun `Given a boy target, When French and English give a starter model, Then it opens with he has`() {
    // Arrange
    val target: GuessWhoCharacter = character(GuessWhoCharacterId.LUCAS)
    val builtInPacks: List<MorphosyntaxLanguagePack> = listOf(FrenchMorphosyntaxPack, EnglishMorphosyntaxPack)

    // Act and Assert
    builtInPacks.forEach { languagePack ->
      withClue(languagePack.languageCode) {
        languagePack.descriptionGrammar.starterModelFor(target) shouldBe
          listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_HAS)
      }
    }
  }

  @Test
  fun `Given an SOV grammar, When a starter model is asked for, Then it opens with subject and hair colour`() {
    // Arrange
    val sovGrammar: DescriptionGrammar = aSovLanguagePack().descriptionGrammar

    // Act
    val starter: List<DescriptionTileId> = sovGrammar.starterModelFor(character(GuessWhoCharacterId.EMMA))

    // Assert
    starter shouldBe listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.TRAIT_BLOND_HAIR)
  }

  @Test
  fun `Given a language with its own starter model, When it is applied, Then those tiles are placed`() {
    // Arrange
    val customStarter: List<DescriptionTileId> = listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_WEARS)
    val customLanguagePack: MorphosyntaxLanguagePack =
      mockk { every { descriptionGrammar.starterModelFor(any()) } returns customStarter }
    val session: GuessWhoDescribeSessionState = GuessWhoDescribeEngine.createSession(characters, Random(19))

    // Act
    val applied: GuessWhoDescribeSessionState =
      GuessWhoDescribeEngine.applyStarterModel(session, customLanguagePack)

    // Assert
    applied.currentRound!!.selectedTiles shouldBe customStarter
  }

  private fun character(id: GuessWhoCharacterId): GuessWhoCharacter = characters.first { it.id == id }

  private fun aLanguagePackFor(tag: String): MorphosyntaxLanguagePack = mockk { every { languageCode } returns tag }

  private fun checkAgainstEnglishBoard(
    description: String,
    target: GuessWhoCharacter,
  ): VoiceCheckResult =
    GuessWhoVoiceEngine.evaluateTranscript(
      rawText = description,
      target = target,
      // EMMA, JADE: F, BLOND; CLAIRE: F, BROWN; NOAH: M, BROWN
      candidates =
        listOf(GuessWhoCharacterId.EMMA, GuessWhoCharacterId.JADE, GuessWhoCharacterId.CLAIRE, GuessWhoCharacterId.NOAH)
          .map(::character),
      parser = EnglishMorphosyntaxPack.voiceTraitParser,
    )

  private fun sovTranscriptFor(target: GuessWhoCharacter): String =
    buildString {
      append(if (target.gender == CharacterGender.MASCULINE) "M " else "F ")
      append(if (target.hairColor == HairColor.BLOND) "BLOND " else "BROWN ")
      append(if (target.hasGlasses) "G+ " else "G- ")
      append(if (target.hasHat) "H+" else "H-")
    }

  private fun englishDescriptionFor(target: GuessWhoCharacter): String {
    val subject: String = if (target.gender == CharacterGender.MASCULINE) "he" else "she"
    val hair: String = if (target.hairColor == HairColor.BLOND) "blond hair" else "brown hair"
    val glasses: String = if (target.hasGlasses) "wearing glasses" else "no glasses"
    val hat: String = if (target.hasHat) "and a hat" else "without a hat"
    return "$subject has $hair, $glasses $hat"
  }

  private fun sovDescriptionFor(target: GuessWhoCharacter): List<DescriptionTileId> {
    val subject: DescriptionTileId =
      if (target.gender == CharacterGender.MASCULINE) {
        DescriptionTileId.SUBJECT_HE
      } else {
        DescriptionTileId.SUBJECT_SHE
      }
    val hair: DescriptionTileId =
      if (target.hairColor == HairColor.BLOND) {
        DescriptionTileId.TRAIT_BLOND_HAIR
      } else {
        DescriptionTileId.TRAIT_BROWN_HAIR
      }
    val glasses: DescriptionTileId =
      if (target.hasGlasses) DescriptionTileId.TRAIT_GLASSES else DescriptionTileId.TRAIT_NO_GLASSES
    val hat: DescriptionTileId = if (target.hasHat) DescriptionTileId.TRAIT_HAT else DescriptionTileId.TRAIT_NO_HAT
    return listOf(subject, hair, glasses, hat, DescriptionTileId.VERB_HAS)
  }

  private fun aSovLanguagePack(): MorphosyntaxLanguagePack {
    val sovGrammar: DescriptionGrammar =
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
          val first: DescriptionTileId? = tiles.firstOrNull()
          val last: DescriptionTileId? = tiles.lastOrNull()
          val middle: List<DescriptionTileId> = if (tiles.size >= 3) tiles.subList(1, tiles.size - 1) else emptyList()
          val validRoles: Boolean =
            first?.role == DescriptionTileRole.SUBJECT &&
              last?.role == DescriptionTileRole.VERB &&
              middle.isNotEmpty() &&
              middle.all {
                it.role == DescriptionTileRole.POSITIVE_TRAIT || it.role == DescriptionTileRole.NEGATION_TRAIT
              }
          val result: DescriptionGrammarResult =
            if (!validRoles) {
              DescriptionGrammarResult.SyntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER)
            } else {
              val semanticIssue: DescriptionSyntaxIssue? =
                SvoDescriptionGrammar.validateVerbTraitAndSemantics(last, middle)
              if (semanticIssue != null) {
                DescriptionGrammarResult.SyntaxProblem(semanticIssue)
              } else {
                val gender: CharacterGender =
                  if (first == DescriptionTileId.SUBJECT_HE) CharacterGender.MASCULINE else CharacterGender.FEMININE
                DescriptionGrammarResult.Valid(gender = gender, traits = middle.toSet())
              }
            }
          return result
        }

        override fun simplePositiveCluesFor(target: GuessWhoCharacter): List<List<DescriptionTileId>> {
          val subject: DescriptionTileId =
            if (target.gender == CharacterGender.MASCULINE) {
              DescriptionTileId.SUBJECT_HE
            } else {
              DescriptionTileId.SUBJECT_SHE
            }
          val hair: DescriptionTileId =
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

    val sovParser: VoiceTraitParser =
      VoiceTraitParser { raw ->
        val tokens: Set<String> = raw.uppercase().split(Regex("\\s+")).toSet()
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
