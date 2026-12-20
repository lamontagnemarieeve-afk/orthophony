package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.ExerciseMetadata
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.GuessWhoVoiceRound
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import com.orthophonie.app.domain.model.GuessWhoVoiceSubmitResult
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.IcfDimension
import com.orthophonie.app.domain.model.InteractionTier
import com.orthophonie.app.domain.model.ParsedVoiceTraits
import com.orthophonie.app.domain.model.PillarId
import com.orthophonie.app.domain.model.SupportModality
import com.orthophonie.app.domain.model.VerificationStatus
import com.orthophonie.app.domain.model.VoiceCheckResult
import java.text.Normalizer
import java.util.Locale
import kotlin.random.Random

/**
 * Pure Kotlin state machine and lightweight French trait extractor for the experimental
 * voice-recognition "Who is it?" (*Qui est-ce ?*) mode.
 *
 * Reuses candidate board generation from [GuessWhoDescribeEngine] so every round has a
 * guaranteed solvable set of distractors, while keeping evaluation intentionally simple
 * and transparent for debugging.
 */
object GuessWhoVoiceEngine {
  private const val TARGET_ID = "target.expressive_voice_description"
  const val MAX_TRANSCRIPT_LENGTH = 300

  private val CombiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
  private val NonWordRegex = Regex("[^a-z0-9'\\s]")
  private val WhitespaceRegex = Regex("\\s+")

  private val MasculineRegex = Regex("\\b(il|garcon|homme|monsieur|gars)\\b")
  private val FeminineRegex = Regex("\\b(elle|fille|femme|dame)\\b")

  private val BlondRegex = Regex("\\b(blond|blonde|blonds|blondes)\\b")
  private val BrownRegex = Regex("\\b(brun|brune|bruns|brunes|chatain|chatains|marron|fonce|fonces|foncee|foncees)\\b")

  private val NegatedGlassesRegex =
    Regex("\\b(?:sans|pas\\s+de|pas\\s+d'|ni\\s+de|ni|aucun|aucune|aucunes)\\s+(?:des?\\s+|les?\\s+)?lunettes?\\b")
  private val PositiveGlassesRegex = Regex("\\blunettes?\\b")

  private val NegatedHatRegex =
    Regex(
      "\\b(?:sans|pas\\s+de|pas\\s+d'|ni\\s+de|ni|aucun|aucune)\\s+" +
        "(?:un\\s+|une\\s+|des?\\s+|le\\s+|la\\s+|les?\\s+)?(?:chapeaux?|casquettes?|bonnets?)\\b",
    )
  private val PositiveHatRegex = Regex("\\b(?:chapeaux?|casquettes?|bonnets?)\\b")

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
  ): GuessWhoVoiceSessionState {
    val describeSession = GuessWhoDescribeEngine.createSession(characters, random)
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
    return GuessWhoVoiceSessionState(rounds = rounds)
  }

  fun submitTranscript(
    state: GuessWhoVoiceSessionState,
    transcript: String,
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

    val result = evaluateTranscript(transcript, round.targetCharacter, round.candidates)
    val isUniqueSuccess = result is VoiceCheckResult.UniqueMatch
    val updatedState =
      updateCurrentRound(state) {
        it.copy(
          lastTranscript = transcript.take(MAX_TRANSCRIPT_LENGTH).trim(),
          lastCheckResult = result,
          isCompleted = isUniqueSuccess,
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
  ): VoiceCheckResult {
    val trimmed = rawText.take(MAX_TRANSCRIPT_LENGTH).trim()
    if (trimmed.isEmpty()) return VoiceCheckResult.Empty

    val parsed = parseTraits(trimmed)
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

  fun parseTraits(rawText: String): ParsedVoiceTraits {
    val capped = rawText.take(MAX_TRANSCRIPT_LENGTH).trim()
    val normalized = normalize(capped)

    val hasMasculine = MasculineRegex.containsMatchIn(normalized)
    val hasFeminine = FeminineRegex.containsMatchIn(normalized)

    val hasBlond = BlondRegex.containsMatchIn(normalized)
    val hasBrown = BrownRegex.containsMatchIn(normalized)

    val hasNegatedGlasses = NegatedGlassesRegex.containsMatchIn(normalized)
    val withoutNegatedGlasses = NegatedGlassesRegex.replace(normalized, " ")
    val hasPositiveGlasses = PositiveGlassesRegex.containsMatchIn(withoutNegatedGlasses)

    val hasNegatedHat = NegatedHatRegex.containsMatchIn(normalized)
    val withoutNegatedHat = NegatedHatRegex.replace(normalized, " ")
    val hasPositiveHat = PositiveHatRegex.containsMatchIn(withoutNegatedHat)

    val hasContradiction =
      (hasMasculine && hasFeminine) ||
        (hasBlond && hasBrown) ||
        (hasNegatedGlasses && hasPositiveGlasses) ||
        (hasNegatedHat && hasPositiveHat)

    val gender =
      when {
        hasMasculine && !hasFeminine -> CharacterGender.MASCULINE
        hasFeminine && !hasMasculine -> CharacterGender.FEMININE
        else -> null
      }
    val hairColor =
      when {
        hasBlond && !hasBrown -> HairColor.BLOND
        hasBrown && !hasBlond -> HairColor.BROWN
        else -> null
      }
    val hasGlasses =
      when {
        hasPositiveGlasses && !hasNegatedGlasses -> true
        hasNegatedGlasses && !hasPositiveGlasses -> false
        else -> null
      }
    val hasHat =
      when {
        hasPositiveHat && !hasNegatedHat -> true
        hasNegatedHat && !hasPositiveHat -> false
        else -> null
      }

    return ParsedVoiceTraits(
      rawText = capped,
      normalizedText = normalized,
      gender = gender,
      hairColor = hairColor,
      hasGlasses = hasGlasses,
      hasHat = hasHat,
      hasContradiction = hasContradiction,
    )
  }

  private fun normalize(text: String): String {
    val lowercase =
      text
        .lowercase(Locale.FRENCH)
        .replace('’', '\'')
        .replace('‘', '\'')
    val deAccented =
      Normalizer
        .normalize(lowercase, Normalizer.Form.NFD)
        .replace(CombiningMarksRegex, "")
    return deAccented
      .replace(NonWordRegex, " ")
      .replace(WhitespaceRegex, " ")
      .trim()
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
