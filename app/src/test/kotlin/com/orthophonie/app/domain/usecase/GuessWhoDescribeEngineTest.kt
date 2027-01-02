package com.orthophonie.app.domain.usecase

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.CalibrationId
import com.orthophonie.app.domain.model.CarryoverPromptCatalog
import com.orthophonie.app.domain.model.CarryoverPromptId
import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionCheckResult
import com.orthophonie.app.domain.model.DescriptionSyntaxIssue
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.DesignIssue
import com.orthophonie.app.domain.model.DesignPrincipleId
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoCharacterId
import com.orthophonie.app.domain.model.GuessWhoDescribeRound
import com.orthophonie.app.domain.model.GuessWhoDescribeStepType
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionPrimitive
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.LearningPhase
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.TargetId
import com.orthophonie.app.domain.model.VerificationStatus
import com.orthophonie.app.domain.morphosyntax.DescriptionGrammar
import com.orthophonie.app.domain.morphosyntax.DescriptionGrammarResult
import com.orthophonie.app.domain.morphosyntax.FrenchMorphosyntaxPack
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguagePack
import com.orthophonie.app.domain.morphosyntax.VoiceTraitParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GuessWhoDescribeEngineTest {
  private val characters = BuiltInGuessWhoCatalog.getCharacters()

  private fun character(id: GuessWhoCharacterId): GuessWhoCharacter = characters.first { it.id == id }

  private fun assertDescribeMetadata(round: GuessWhoDescribeRound) {
    val metadata = round.metadata
    assertEquals(PillarId.MORPHOSYNTAX, metadata.pillarId)
    assertEquals(TargetId.EXPRESSIVE_ATTRIBUTE_DESCRIPTION, metadata.targetId)
    assertEquals(InteractionTier.INDEPENDENT_APP_VERIFIABLE, metadata.interactionTier)
    assertEquals(InteractionPrimitive.SEQUENCE_ORDERING, metadata.primitiveId)
    assertEquals(LearningPhase.CONSOLIDATION, metadata.learningPhase)
    assertFalse(DesignIssue.UNINFORMATIVE_FEEDBACK in metadata.knownDesignIssues)
    assertFalse(DesignIssue.MISSING_SCAFFOLDING_MODEL in metadata.knownDesignIssues)
    assertTrue(DesignIssue.SENSORY_CLUTTER in metadata.knownDesignIssues)
    assertFalse(DesignIssue.MISSING_DECLARED_MODALITY in metadata.knownDesignIssues)
    assertFalse(DesignIssue.NO_TRANSFER_BRIDGE in metadata.knownDesignIssues)
    assertFalse(DesignIssue.SHORT_TERM_FLUENCY_TRAP in metadata.knownDesignIssues)
    assertTrue(DesignPrincipleId.SCAFFOLDING_FADING in metadata.designPrincipleIds)
    assertTrue(DesignPrincipleId.TRANSFER_CO_ENGAGEMENT in metadata.designPrincipleIds)
    assertTrue(CalibrationId.DS_VISUAL_ORTHOGRAPHIC_SCAFFOLDING in metadata.calibrationIds)
    assertTrue(CalibrationId.DS_CLEAR_AUDIO_VISUAL_FEEDBACK in metadata.calibrationIds)
    assertTrue(CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE in metadata.calibrationIds)
    val expectedPrompt =
      if (round.stepType == GuessWhoDescribeStepType.SIMPLE_CLAUSE) {
        CarryoverPromptId.GUESS_WHO_PARTNER_DESCRIBE_TURN
      } else {
        CarryoverPromptId.GUESS_WHO_NEGATION_PLAY
      }
    assertEquals(expectedPrompt, CarryoverPromptCatalog.findById(metadata.generalizationPromptId))
    assertEquals(VerificationStatus.CLINICALLY_VERIFIED, metadata.verificationStatus)
    assertTrue(IcfDimension.ACTIVITIES_PARTICIPATION in metadata.icfDimensions)
    assertTrue(SupportModality.ORTHOGRAPHIC_PRINT in metadata.modalityIds)
  }

  @Test
  fun appendTile_stopsAtTheTileLimit() {
    var state = GuessWhoDescribeEngine.createSession(characters, Random(1))

    repeat(GuessWhoDescribeEngine.MAX_SELECTED_TILES + 1) {
      state = GuessWhoDescribeEngine.appendTile(state, DescriptionTileId.VERB_HAS)
    }

    assertEquals(GuessWhoDescribeEngine.MAX_SELECTED_TILES, state.currentRound!!.selectedTiles.size)
  }

  @Test
  fun createSession_buildsSixRoundsWithValidMetadataAndCandidateInvariants() {
    val session = GuessWhoDescribeEngine.createSession(characters, Random(1234))

    assertEquals(6, session.rounds.size)
    assertEquals(0, session.currentRoundIndex)
    assertFalse(session.isSessionFinished)
    assertEquals(
      6,
      session.targetCharacters
        .map { it.id }
        .distinct()
        .size,
    )

    assertEquals(
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      ),
      session.rounds.map { it.stepType },
    )

    session.rounds.forEach { round ->
      assertEquals(round.stepType.candidateCount, round.candidates.size)
      assertEquals(
        round.candidates.size,
        round.candidates
          .map { it.id }
          .distinct()
          .size,
      )
      assertTrue(round.targetCharacter in round.candidates)

      assertDescribeMetadata(round)
    }
  }

  @Test
  fun evaluateTiles_checksFrenchSequenceOrderVerbAgreementAndContradictions() {
    val lucas = character(GuessWhoCharacterId.LUCAS) // M, BLOND, glasses=false, hat=true
    val board = listOf(lucas, character(GuessWhoCharacterId.HUGO))

    assertEquals(DescriptionCheckResult.Empty, GuessWhoDescribeEngine.evaluateTiles(emptyList(), lucas, board))
    assertEquals(
      DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_SUBJECT),
      GuessWhoDescribeEngine.evaluateTiles(listOf(DescriptionTileId.VERB_WEARS), lucas, board),
    )
    assertEquals(
      DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.WRONG_ORDER),
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(DescriptionTileId.VERB_WEARS, DescriptionTileId.SUBJECT_HE, DescriptionTileId.TRAIT_HAT),
        lucas,
        board,
      ),
    )
    assertEquals(
      DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_VERB),
      GuessWhoDescribeEngine.evaluateTiles(listOf(DescriptionTileId.SUBJECT_HE), lucas, board),
    )
    assertEquals(
      DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_TRAIT),
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_WEARS),
        lucas,
        board,
      ),
    )
    assertEquals(
      DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_TRAIT),
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(
          DescriptionTileId.SUBJECT_HE,
          DescriptionTileId.VERB_WEARS,
          DescriptionTileId.TRAIT_HAT,
          DescriptionTileId.CONNECTOR_AND,
        ),
        lucas,
        board,
      ),
    )
    assertEquals(
      DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.VERB_TRAIT_MISMATCH),
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_BLOND_HAIR),
        lucas,
        board,
      ),
    )
    assertEquals(
      DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.DUPLICATE_TRAIT),
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(
          DescriptionTileId.SUBJECT_HE,
          DescriptionTileId.VERB_WEARS,
          DescriptionTileId.TRAIT_HAT,
          DescriptionTileId.CONNECTOR_AND,
          DescriptionTileId.TRAIT_HAT,
        ),
        lucas,
        board,
      ),
    )
    assertEquals(
      DescriptionCheckResult.SyntaxProblem(DescriptionSyntaxIssue.CONTRADICTION),
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(
          DescriptionTileId.SUBJECT_HE,
          DescriptionTileId.VERB_WEARS,
          DescriptionTileId.TRAIT_HAT,
          DescriptionTileId.TRAIT_NO_HAT,
        ),
        lucas,
        board,
      ),
    )
  }

  @Test
  fun evaluateTiles_checksMismatchAmbiguityAndUniqueMatchDeterministically() {
    val emma = character(GuessWhoCharacterId.EMMA) // F, BLOND, glasses=true, hat=false
    val jade = character(GuessWhoCharacterId.JADE) // F, BLOND, glasses=false, hat=false
    val claire = character(GuessWhoCharacterId.CLAIRE) // F, BROWN, glasses=true, hat=true
    val noah = character(GuessWhoCharacterId.NOAH) // M, BROWN, glasses=true, hat=false
    val board = listOf(emma, jade, claire, noah)

    // Wrong pronoun -> matches Noah only, not Emma.
    val mismatch =
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(DescriptionTileId.SUBJECT_HE, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_GLASSES),
        emma,
        board,
      )
    assertEquals(DescriptionCheckResult.DoesNotMatchTarget(setOf(GuessWhoCharacterId.NOAH)), mismatch)

    // Ambiguous: both Emma and Claire wear glasses.
    val ambiguous =
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(DescriptionTileId.SUBJECT_SHE, DescriptionTileId.VERB_WEARS, DescriptionTileId.TRAIT_GLASSES),
        emma,
        board,
      )
    assertEquals(
      DescriptionCheckResult.Ambiguous(setOf(GuessWhoCharacterId.EMMA, GuessWhoCharacterId.CLAIRE)),
      ambiguous,
    )

    // Unique via negation.
    val uniqueNegation =
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(
          DescriptionTileId.SUBJECT_SHE,
          DescriptionTileId.VERB_WEARS,
          DescriptionTileId.TRAIT_GLASSES,
          DescriptionTileId.TRAIT_NO_HAT,
        ),
        emma,
        board,
      )
    assertEquals(DescriptionCheckResult.UniqueMatch(GuessWhoCharacterId.EMMA), uniqueNegation)

    // Unique via compound hair + accessory.
    val uniqueCompound =
      GuessWhoDescribeEngine.evaluateTiles(
        listOf(
          DescriptionTileId.SUBJECT_SHE,
          DescriptionTileId.VERB_HAS,
          DescriptionTileId.TRAIT_BLOND_HAIR,
          DescriptionTileId.CONNECTOR_AND,
          DescriptionTileId.TRAIT_GLASSES,
        ),
        emma,
        board,
      )
    assertEquals(DescriptionCheckResult.UniqueMatch(GuessWhoCharacterId.EMMA), uniqueCompound)
  }

  @Test
  fun fullCatalog_everyCharacterHasUniqueNaturalDescriptionAcrossAllEight() {
    characters.forEach { target ->
      val tiles = uniqueDescriptionFor(target, characters)
      assertEquals(
        "Expected unique description for ${target.id} using $tiles",
        DescriptionCheckResult.UniqueMatch(target.id),
        GuessWhoDescribeEngine.evaluateTiles(tiles, target, characters),
      )
    }
  }

  @Test
  fun tileEditingAndRoundProgression_completeSessionCleanly() {
    var state = GuessWhoDescribeEngine.createSession(characters, Random(7))

    state = GuessWhoDescribeEngine.appendTile(state, DescriptionTileId.VERB_HAS)
    val badSubmit = GuessWhoDescribeEngine.submitDescription(state)
    assertFalse(badSubmit.isUniqueSuccess)
    assertTrue(badSubmit.state.currentRound!!.hadIncorrectAttempt)

    // Removing the tile clears the stale feedback.
    state = GuessWhoDescribeEngine.removeTileAt(badSubmit.state, 0)
    assertTrue(state.currentRound!!.selectedTiles.isEmpty())
    assertEquals(null, state.currentRound!!.lastCheckResult)

    // Advancing before completion is ignored.
    assertEquals(0, GuessWhoDescribeEngine.advanceToNextRound(state).currentRoundIndex)

    // Complete all rounds with valid unique descriptions.
    repeat(state.rounds.size) { index ->
      val current = state.currentRound!!
      val tiles = uniqueDescriptionFor(current.targetCharacter, current.candidates)
      tiles.forEach { tile -> state = GuessWhoDescribeEngine.appendTile(state, tile) }
      val result = GuessWhoDescribeEngine.submitDescription(state)
      assertTrue(result.isUniqueSuccess)
      state = result.state
      assertEquals(index + 1, state.completedCount)
      state = GuessWhoDescribeEngine.advanceToNextRound(state)
    }

    assertTrue(state.isSessionFinished)
    assertEquals(null, state.currentRound)
  }

  @Test(expected = IllegalArgumentException::class)
  fun createSession_rejectsFewerThanSixCharacters() {
    GuessWhoDescribeEngine.createSession(characters.take(5))
  }

  @Test
  fun createSession_scalesStepProgressionForPresetRoundCounts() {
    val threeRounds =
      GuessWhoDescribeEngine.createSession(characters, Random(1), sessionConfig = SessionConfig(roundCount = 3))
    assertEquals(
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      ),
      threeRounds.rounds.map { it.stepType },
    )

    val fourRounds =
      GuessWhoDescribeEngine.createSession(characters, Random(1), sessionConfig = SessionConfig(roundCount = 4))
    assertEquals(
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      ),
      fourRounds.rounds.map { it.stepType },
    )

    val sixRounds =
      GuessWhoDescribeEngine.createSession(characters, Random(1), sessionConfig = SessionConfig(roundCount = 6))
    assertEquals(
      listOf(
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.SIMPLE_CLAUSE,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
        GuessWhoDescribeStepType.COMPOUND_OR_NEGATION,
      ),
      sixRounds.rounds.map { it.stepType },
    )
  }

  @Test
  fun stepDown_showsStarterModelOnRepeatedErrorsAndNextRoundAndIgnoresEmptySubmit() {
    var state = GuessWhoDescribeEngine.createSession(characters, Random(13))
    assertFalse(state.currentRound!!.isStarterModelVisible)

    // Empty submission does not count as an error.
    val emptyResult = GuessWhoDescribeEngine.submitDescription(state)
    assertEquals(DescriptionCheckResult.Empty, emptyResult.result)
    assertEquals(0, emptyResult.state.currentRound!!.incorrectAttemptCount)
    assertFalse(emptyResult.state.stepDownState.isStepDownActive)

    // First error stays below threshold (2).
    state = GuessWhoDescribeEngine.appendTile(emptyResult.state, DescriptionTileId.VERB_HAS)
    state = GuessWhoDescribeEngine.submitDescription(state).state
    assertEquals(1, state.currentRound!!.incorrectAttemptCount)
    assertFalse(state.currentRound!!.isStarterModelVisible)
    assertFalse(state.stepDownState.isStepDownActive)

    // Second error activates step-down and reveals starter model on current round.
    state = GuessWhoDescribeEngine.submitDescription(state).state
    assertEquals(2, state.currentRound!!.incorrectAttemptCount)
    assertTrue(state.currentRound!!.isStarterModelVisible)
    assertTrue(state.stepDownState.isStepDownActive)

    // Assisted completion keeps step-down active and reveals starter model on the next round.
    state = GuessWhoDescribeEngine.clearTiles(state)
    val firstRound = state.currentRound!!
    uniqueDescriptionFor(firstRound.targetCharacter, firstRound.candidates).forEach { tile ->
      state = GuessWhoDescribeEngine.appendTile(state, tile)
    }
    state = GuessWhoDescribeEngine.submitDescription(state).state
    assertTrue(state.stepDownState.isStepDownActive)

    state = GuessWhoDescribeEngine.advanceToNextRound(state)
    assertTrue(state.currentRound!!.isStepDownApplied)
    assertTrue(state.currentRound!!.isStarterModelVisible)
  }

  @Test
  fun createSession_showsStarterModelOnArrivalOnlyInAcquisition() {
    // Null follows the rounds' own metadata (consolidation), so the model waits for a tap.
    listOf(null, *LearningPhase.entries.toTypedArray()).forEach { phase ->
      val session =
        GuessWhoDescribeEngine.createSession(
          characters,
          Random(19),
          sessionConfig = SessionConfig(learningPhase = phase),
        )
      session.rounds.forEach { round ->
        assertEquals("$phase", phase == LearningPhase.ACQUISITION, round.isStarterModelVisible)
        // The override changes scaffolding only, never recorded metadata.
        assertEquals(LearningPhase.CONSOLIDATION, round.metadata.learningPhase)
      }
    }
  }

  @Test
  fun starterModel_showAndApplyRespectRoundStateAndClearStaleFeedback() {
    val initial = GuessWhoDescribeEngine.createSession(characters, Random(19))
    assertFalse(initial.currentRound!!.isStarterModelVisible)

    // showStarterModel reveals the model once and is a no-op when already visible.
    val shown = GuessWhoDescribeEngine.showStarterModel(initial)
    assertTrue(shown.currentRound!!.isStarterModelVisible)
    assertEquals(shown, GuessWhoDescribeEngine.showStarterModel(shown))

    // Trigger a failing check result, then applyStarterModel populates starter tiles and clears feedback.
    val failed =
      GuessWhoDescribeEngine
        .submitDescription(
          GuessWhoDescribeEngine.appendTile(shown, DescriptionTileId.VERB_HAS),
        ).state
    assertTrue(failed.currentRound!!.lastCheckResult is DescriptionCheckResult.SyntaxProblem)

    val applied = GuessWhoDescribeEngine.applyStarterModel(failed)
    val expectedStarter =
      FrenchMorphosyntaxPack.descriptionGrammar.starterModelFor(applied.currentRound!!.targetCharacter)
    assertTrue(expectedStarter.isNotEmpty())
    assertEquals(expectedStarter, applied.currentRound!!.selectedTiles)
    assertNull(applied.currentRound!!.lastCheckResult)
    assertTrue(applied.currentRound!!.isStarterModelVisible)

    // Empty starter model is a no-op.
    val emptyPack =
      object : MorphosyntaxLanguagePack {
        override val languageCode: String = "xx-empty"
        override val defaultSpeechLocale: String = "fr-FR"
        override val descriptionGrammar: DescriptionGrammar =
          object : DescriptionGrammar {
            override val tileBankGroups: List<List<DescriptionTileId>> = emptyList()

            override fun validate(tiles: List<DescriptionTileId>): DescriptionGrammarResult =
              DescriptionGrammarResult.SyntaxProblem(DescriptionSyntaxIssue.MISSING_SUBJECT)

            override fun simplePositiveCluesFor(target: GuessWhoCharacter): List<List<DescriptionTileId>> = emptyList()
          }
        override val voiceTraitParser: VoiceTraitParser = FrenchMorphosyntaxPack.voiceTraitParser
      }
    assertEquals(applied, GuessWhoDescribeEngine.applyStarterModel(applied, emptyPack))

    // Completed round ignores both showStarterModel and applyStarterModel.
    var completed = GuessWhoDescribeEngine.clearTiles(initial)
    val round = completed.currentRound!!
    uniqueDescriptionFor(round.targetCharacter, round.candidates).forEach { tile ->
      completed = GuessWhoDescribeEngine.appendTile(completed, tile)
    }
    completed = GuessWhoDescribeEngine.submitDescription(completed).state
    assertTrue(completed.currentRound!!.isCompleted)
    assertEquals(completed, GuessWhoDescribeEngine.showStarterModel(completed))
    assertEquals(completed, GuessWhoDescribeEngine.applyStarterModel(completed))
  }

  private fun uniqueDescriptionFor(
    target: GuessWhoCharacter,
    candidates: List<GuessWhoCharacter>,
  ): List<DescriptionTileId> {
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
    val tiles =
      mutableListOf(
        subject,
        DescriptionTileId.VERB_HAS,
        hair,
        if (target.hasGlasses) DescriptionTileId.CONNECTOR_AND else DescriptionTileId.TRAIT_NO_GLASSES,
      )
    if (target.hasGlasses) tiles += DescriptionTileId.TRAIT_GLASSES
    tiles +=
      if (target.hasHat) {
        listOf(DescriptionTileId.CONNECTOR_AND, DescriptionTileId.TRAIT_HAT)
      } else {
        listOf(DescriptionTileId.TRAIT_NO_HAT)
      }
    // Sanity check it's always unique across the candidate set.
    check(GuessWhoDescribeEngine.evaluateTiles(tiles, target, candidates) is DescriptionCheckResult.UniqueMatch)
    return tiles
  }
}
