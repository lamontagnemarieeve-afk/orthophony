package com.orthophonie.app.domain.morphosyntax

import com.orthophonie.app.domain.model.CharacterGender
import com.orthophonie.app.domain.model.DescriptionSyntaxIssue
import com.orthophonie.app.domain.model.DescriptionTileId
import com.orthophonie.app.domain.model.GuessWhoCharacter
import com.orthophonie.app.domain.model.ParsedVoiceTraits
import java.util.Locale

/**
 * Outcome of validating a tile sequence against a language's [DescriptionGrammar].
 */
sealed interface DescriptionGrammarResult {
  data class Valid(
    val gender: CharacterGender,
    val traits: Set<DescriptionTileId>,
  ) : DescriptionGrammarResult

  data class SyntaxProblem(
    val issue: DescriptionSyntaxIssue,
  ) : DescriptionGrammarResult
}

private const val STARTER_MODEL_TILE_COUNT = 2

/**
 * Open/Closed extension point for language-specific tile-based morphosyntax rules.
 *
 * Implement this interface directly for non-SVO languages (e.g. SOV, VSO, or post-nominal
 * modifier languages), or reuse [SvoDescriptionGrammar] for SVO languages.
 */
interface DescriptionGrammar {
  /** Grouped tile presentation order matching the language's natural clause structure. */
  val tileBankGroups: List<List<DescriptionTileId>>

  /** Validates tile ordering, agreement, duplicates, and contradictions. */
  fun validate(tiles: List<DescriptionTileId>): DescriptionGrammarResult

  /** Returns minimal valid positive clauses for [target], used to build solvable boards. */
  fun simplePositiveCluesFor(target: GuessWhoCharacter): List<List<DescriptionTileId>>

  /** Returns a valid partial starter sequence for [target] matching the language's clause order. */
  fun starterModelFor(target: GuessWhoCharacter): List<DescriptionTileId> =
    simplePositiveCluesFor(target).firstOrNull()?.take(STARTER_MODEL_TILE_COUNT).orEmpty()
}

/**
 * Open/Closed extension point for extracting character traits from normalized spoken transcripts.
 */
fun interface VoiceTraitParser {
  fun parseTraits(rawText: String): ParsedVoiceTraits
}

/**
 * Language bundle combining tile grammar, voice trait parsing, and speech locale defaults.
 *
 * New languages register via [MorphosyntaxLanguageRegistry.register] without modifying
 * the exercise engines or UI screens.
 */
interface MorphosyntaxLanguagePack {
  /** Canonical BCP-47 language code (e.g. `"fr"`, `"en"`, `"es"`, `"fr-CA"`). */
  val languageCode: String

  /** Default BCP-47 locale tag passed to TTS and speech recognition (e.g. `"fr-FR"`, `"en-US"`). */
  val defaultSpeechLocale: String

  val descriptionGrammar: DescriptionGrammar

  val voiceTraitParser: VoiceTraitParser
}

/**
 * Thread-safe Open/Closed registry of [MorphosyntaxLanguagePack] implementations.
 *
 * Pre-seeded with [FrenchMorphosyntaxPack] (default) and [EnglishMorphosyntaxPack].
 * Additional languages or regional overrides plug in via [register].
 */
object MorphosyntaxLanguageRegistry {
  val defaultPack: MorphosyntaxLanguagePack = FrenchMorphosyntaxPack

  // Immutable snapshot keeps read-side resolution lock-free; mutations are serialized via @Synchronized.
  @Volatile
  private var packsByTag: Map<String, MorphosyntaxLanguagePack> = defaultPacks()

  @Synchronized
  fun register(pack: MorphosyntaxLanguagePack) {
    val normalized = normalizeLanguageTag(pack.languageCode)
    require(normalized.isNotEmpty()) { "MorphosyntaxLanguagePack languageCode must not be blank." }
    packsByTag = packsByTag + (normalized to pack)
  }

  @Synchronized
  fun unregister(languageCode: String) {
    val normalized = normalizeLanguageTag(languageCode)
    if (normalized.isEmpty()) return
    packsByTag = packsByTag - normalized
  }

  @Synchronized
  fun resetToDefaults() {
    packsByTag = defaultPacks()
  }

  fun registeredPacks(): List<MorphosyntaxLanguagePack> = packsByTag.values.toList()

  /**
   * Finds a pack by exact normalized tag first (e.g. `"fr-ca"`), then by primary language subtag (`"fr"`).
   */
  fun find(languageTag: String): MorphosyntaxLanguagePack? {
    val normalized = normalizeLanguageTag(languageTag)
    val snapshot = packsByTag
    return if (normalized.isEmpty()) {
      null
    } else {
      snapshot[normalized] ?: snapshot[normalized.substringBefore('-')]
    }
  }

  /**
   * Resolves a pack for [languageTag], falling back to [defaultPack] when null or unregistered.
   */
  fun resolve(languageTag: String? = null): MorphosyntaxLanguagePack = languageTag?.let(::find) ?: defaultPack

  private fun defaultPacks(): Map<String, MorphosyntaxLanguagePack> =
    listOf(
      FrenchMorphosyntaxPack,
      EnglishMorphosyntaxPack,
    ).associateBy { normalizeLanguageTag(it.languageCode) }
}

/** Normalizes a BCP-47 tag for case-insensitive matching (`"fr_CA"` -> `"fr-ca"`). */
fun normalizeLanguageTag(tag: String): String = tag.trim().replace('_', '-').lowercase(Locale.ROOT)
