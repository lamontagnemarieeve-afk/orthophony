package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoVoiceRound
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import com.orthophonie.app.domain.model.GuessWhoVoiceSubmitResult
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.ParsedVoiceTraits
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.VerificationStatus
import com.orthophonie.app.domain.model.VoiceCheckResult
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguagePack
import com.orthophonie.app.domain.morphosyntax.MorphosyntaxLanguageRegistry
import com.orthophonie.app.domain.morphosyntax.VoiceTraitParser
import kotlin.random.Random

/**
 * Pure Kotlin state machine for the experimental voice-recognition "Who is it?" (*Qui est-ce ?*) mode.
 *
 * Open/Closed with respect to language: delegates transcript trait extraction to the active
 * [MorphosyntaxLanguagePack]'s [VoiceTraitParser] while centrally enforcing transcript length caps
 * and deterministic uniqueness evaluation.
 */
object GuessWhoVoiceEngine {
  private const val TARGET_ID = "target.expressive_voice_description"
  const val MAX_TRANSCRIPT_LENGTH = 300

  private val Metadata =
    ExerciseMetadata(
      pillarId = PillarId.MORPHOSYNTAX,
      targetId = TARGET_ID,
      icfDimensions =
        setOf(
          IcfDimension.ACTIVITIES_PARTICIPATION,
          IcfDimension.BODY_FUNCTIONS_STRUCTURES,
        ),
      interactionTier = InteractionTier.FUTURE_SENSOR_GATED,
      modalityIds =
        setOf(
          SupportModality.SPOKEN_AUDIO,
          SupportModality.AAC_PICTOGRAM,
          SupportModality.ORTHOGRAPHIC_PRINT,
        ),
      sourceRefs = listOf("SRC-DERBYSHIRE", "SRC-RONDAL-2013", "SRC-BUCKLEY"),
      verificationStatus = VerificationStatus.DRAFT,
    )

  fun createSession(
    characters: List<GuessWhoCharacter>,
    random: Random = Random.Default,
    languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve(),
  ): GuessWhoVoiceSessionState {
    val describeSession = GuessWhoDescribeEngine.createSession(characters, random, languagePack)
    val rounds =
      describeSession.rounds.map { round ->
        GuessWhoVoiceRound(
          index = round.index,
          totalRounds = round.totalRounds,
          targetCharacter = round.targetCharacter,
          candidates = round.candidates,
          stepType = round.stepType,
          metadata = Metadata,
        )
      }
    return GuessWhoVoiceSessionState(
      rounds = rounds,
      languageCode = languagePack.languageCode,
    )
  }

  fun submitTranscript(
    state: GuessWhoVoiceSessionState,
    transcript: String,
    languagePack: MorphosyntaxLanguagePack = MorphosyntaxLanguageRegistry.resolve(state.languageCode),
  ): GuessWhoVoiceSubmitResult {
    val round = state.currentRound
    if (round == null || round.isCompleted) {
      return GuessWhoVoiceSubmitResult(
        state = state,
        result = VoiceCheckResult.Empty,
        isUniqueSuccess = false,
        wasIgnored = true,
      )
    }

    val result =
      evaluateTranscript(
        rawText = transcript,
        target = round.targetCharacter,
        candidates = round.candidates,
        parser = languagePack.voiceTraitParser,
      )
    val isUniqueSuccess = result is VoiceCheckResult.UniqueMatch
    val isFailureAttempt = result !is VoiceCheckResult.Empty && !isUniqueSuccess
    val updatedState =
      updateCurrentRound(state) {
        it.copy(
          lastTranscript = transcript.take(MAX_TRANSCRIPT_LENGTH).trim(),
          lastCheckResult = result,
          isCompleted = isUniqueSuccess,
          hadIncorrectAttempt = it.hadIncorrectAttempt || isFailureAttempt,
        )
      }
    return GuessWhoVoiceSubmitResult(
      state = updatedState,
      result = result,
      isUniqueSuccess = isUniqueSuccess,
      wasIgnored = false,
    )
  }

  /**
   * Advances to the next round. Unlike tile-built mode, this prototype lets the user/clinician
   * advance even when recognition did not reach a unique match, to avoid frustrating ASR dead-ends.
   */
  fun advanceToNextRound(state: GuessWhoVoiceSessionState): GuessWhoVoiceSessionState {
    if (state.currentRound == null) return state
    val nextIndex = state.currentRoundIndex + 1
    return if (nextIndex >= state.rounds.size) {
      state.copy(isSessionFinished = true)
    } else {
      state.copy(currentRoundIndex = nextIndex)
    }
  }

  fun evaluateTranscript(
    rawText: String,
    target: GuessWhoCharacter,
    candidates: List<GuessWhoCharacter>,
    parser: VoiceTraitParser = MorphosyntaxLanguageRegistry.resolve().voiceTraitParser,
  ): VoiceCheckResult {
    val trimmed = rawText.take(MAX_TRANSCRIPT_LENGTH).trim()
    if (trimmed.isEmpty()) return VoiceCheckResult.Empty

    val parsed = parseTraits(trimmed, parser)
    if (parsed.hasContradiction) {
      return VoiceCheckResult.Contradiction(parsed)
    }
    if (!parsed.hasAnyTrait) {
      return VoiceCheckResult.NoTraitsRecognized(parsed)
    }

    val matchingIds =
      candidates
        .filter { matches(it, parsed) }
        .map { it.id }
        .toSet()

    return when {
      target.id !in matchingIds -> VoiceCheckResult.DoesNotMatchTarget(matchingIds, parsed)
      matchingIds.size > 1 -> VoiceCheckResult.Ambiguous(matchingIds, parsed)
      else -> VoiceCheckResult.UniqueMatch(target.id, parsed)
    }
  }

  fun parseTraits(
    rawText: String,
    parser: VoiceTraitParser = MorphosyntaxLanguageRegistry.resolve().voiceTraitParser,
  ): ParsedVoiceTraits {
    val capped = rawText.take(MAX_TRANSCRIPT_LENGTH).trim()
    return parser.parseTraits(capped)
  }

  private fun matches(
    character: GuessWhoCharacter,
    parsed: ParsedVoiceTraits,
  ): Boolean {
    if (parsed.gender != null && character.gender != parsed.gender) return false
    if (parsed.hairColor != null && character.hairColor != parsed.hairColor) return false
    if (parsed.hasGlasses != null && character.hasGlasses != parsed.hasGlasses) return false
    if (parsed.hasHat != null && character.hasHat != parsed.hasHat) return false
    return true
  }

  private fun updateCurrentRound(
    state: GuessWhoVoiceSessionState,
    transform: (GuessWhoVoiceRound) -> GuessWhoVoiceRound,
  ): GuessWhoVoiceSessionState {
    val updatedRounds =
      state.rounds.mapIndexed { index, round ->
        if (index == state.currentRoundIndex) transform(round) else round
      }
    return state.copy(rounds = updatedRounds)
  }
}
