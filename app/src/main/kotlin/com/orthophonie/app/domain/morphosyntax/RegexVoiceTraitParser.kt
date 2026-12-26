package com.orthophonie.app.domain.morphosyntax

import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.HairColor
import com.orthophonie.app.domain.model.ParsedVoiceTraits
import java.text.Normalizer
import java.util.Locale

/**
 * Reusable [VoiceTraitParser] backed by language-specific regular expressions.
 *
 * Languages whose morphology or script does not fit word-boundary regexes can implement
 * [VoiceTraitParser] directly.
 */
class RegexVoiceTraitParser(
  private val locale: Locale,
  private val masculineRegex: Regex,
  private val feminineRegex: Regex,
  private val blondRegex: Regex,
  private val brownRegex: Regex,
  private val negatedGlassesRegex: Regex,
  private val positiveGlassesRegex: Regex,
  private val negatedHatRegex: Regex,
  private val positiveHatRegex: Regex,
) : VoiceTraitParser {
  override fun parseTraits(rawText: String): ParsedVoiceTraits {
    val trimmed = rawText.trim()
    val normalized = normalize(trimmed)

    val hasMasculine = masculineRegex.containsMatchIn(normalized)
    val hasFeminine = feminineRegex.containsMatchIn(normalized)
    val hasBlond = blondRegex.containsMatchIn(normalized)
    val hasBrown = brownRegex.containsMatchIn(normalized)
    val (hasPositiveGlasses, hasNegatedGlasses) = matchPolarity(normalized, negatedGlassesRegex, positiveGlassesRegex)
    val (hasPositiveHat, hasNegatedHat) = matchPolarity(normalized, negatedHatRegex, positiveHatRegex)

    val hasContradiction =
      (hasMasculine && hasFeminine) ||
        (hasBlond && hasBrown) ||
        (hasNegatedGlasses && hasPositiveGlasses) ||
        (hasNegatedHat && hasPositiveHat)

    return ParsedVoiceTraits(
      rawText = trimmed,
      normalizedText = normalized,
      gender = resolveExclusive(hasMasculine, hasFeminine, CharacterGender.MASCULINE, CharacterGender.FEMININE),
      hairColor = resolveExclusive(hasBlond, hasBrown, HairColor.BLOND, HairColor.BROWN),
      hasGlasses = resolveExclusive(hasPositiveGlasses, hasNegatedGlasses, true, false),
      hasHat = resolveExclusive(hasPositiveHat, hasNegatedHat, true, false),
      hasContradiction = hasContradiction,
    )
  }

  private fun matchPolarity(
    normalized: String,
    negatedRegex: Regex,
    positiveRegex: Regex,
  ): Pair<Boolean, Boolean> {
    val hasNegated = negatedRegex.containsMatchIn(normalized)
    val withoutNegated = negatedRegex.replace(normalized, " ")
    return positiveRegex.containsMatchIn(withoutNegated) to hasNegated
  }

  private fun <T> resolveExclusive(
    firstPresent: Boolean,
    secondPresent: Boolean,
    firstValue: T,
    secondValue: T,
  ): T? =
    when {
      firstPresent && !secondPresent -> firstValue
      secondPresent && !firstPresent -> secondValue
      else -> null
    }

  private fun normalize(text: String): String {
    val lowercase =
      text
        .lowercase(locale)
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

  private companion object {
    val CombiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    val NonWordRegex = Regex("[^a-z0-9'\\s]")
    val WhitespaceRegex = Regex("\\s+")
  }
}
