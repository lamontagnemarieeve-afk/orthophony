# 0006. Open/Closed Multi-Language Morphosyntax Architecture

Date: 2026-12-26

## Status

Accepted

## Context

The morphosyntax (*Qui est-ce ?*) exercise engines previously embedded French-specific rules directly inside `GuessWhoDescribeEngine` (SVO clause order, verb/trait rules, minimal clue generation), `GuessWhoVoiceEngine` (French regexes and `Locale.FRENCH` normalization), `GuessWhoDescribeExerciseScreen` (fixed tile bank group order), and the Android speech wrappers (`Locale.FRENCH` / `fr-FR`).

Constraints shaping the design:
- **Open/Closed Principle:** Adding support for a new language—including non-SVO languages such as SOV or VSO—or a regional variant must not require modifying the exercise engines, UI screens, or central `when (language)` branches.
- **Layer boundaries:** All morphosyntax contracts, built-in packs, and registry code remain pure Kotlin in `domain.morphosyntax` with zero `android.*` imports (matching ADR 0004).
- **Resource consistency:** Android string resources in `res/values/strings.xml` are currently French-only (`tools:locale="fr"`). Auto-switching grammar/TTS/ASR solely from `Locale.getDefault()` on an English device without matching translated resources would pair English speech/parsing with French tiles and instructions.
- **Backwards compatibility & safety:** Existing French behavior, unit tests, and the centralized `MAX_TRANSCRIPT_LENGTH` guardrail in `GuessWhoVoiceEngine` must stay intact.

## Decision

> We will introduce pure-Kotlin Open/Closed language contracts in `com.orthophonie.app.domain.morphosyntax` (`DescriptionGrammar`, `VoiceTraitParser`, `MorphosyntaxLanguagePack`, `MorphosyntaxLanguageRegistry`) modeled on ADR 0004's snapshot registry, with reusable `SvoDescriptionGrammar` and `RegexVoiceTraitParser` helpers and built-in French (`fr`) and English (`en`) packs.

Key properties:
- **Open/Closed extension point:** New languages implement `MorphosyntaxLanguagePack` (reusing `SvoDescriptionGrammar` / `RegexVoiceTraitParser` or implementing `DescriptionGrammar` / `VoiceTraitParser` directly for non-SVO word orders and non-regex scripts) and register via `MorphosyntaxLanguageRegistry.register(pack)`.
- **Lock-free read resolution:** `MorphosyntaxLanguageRegistry` stores an immutable `Map<String, MorphosyntaxLanguagePack>` snapshot with exact regional tag matching first (e.g. `fr-ca`), then primary subtag fallback (`fr`), and finally `FrenchMorphosyntaxPack`.
- **Session-scoped language:** `GuessWhoDescribeSessionState` and `GuessWhoVoiceSessionState` carry `languageCode` (default `"fr"`) so subsequent submissions resolve the matching pack automatically.
- **Centralized input capping:** `GuessWhoVoiceEngine` caps transcripts to `MAX_TRANSCRIPT_LENGTH` before delegating to any registered `VoiceTraitParser`.
- **UI/audio alignment:** A translatable `morphosyntax_language_tag` string resource (`fr` in default French resources) keeps the resolved `MorphosyntaxLanguagePack`, TTS locale, and on-device ASR locale aligned with the strings actually rendered to the user. `ExercisesScreen` also accepts an explicit `morphosyntaxLanguagePack` parameter for overrides and tests.

## Consequences

- **Positive:**
  - Adding a new language or regional override requires only implementing and registering a `MorphosyntaxLanguagePack`—no edits to `GuessWhoDescribeEngine`, `GuessWhoVoiceEngine`, or exercise screens.
  - French and English share `SvoDescriptionGrammar` and `RegexVoiceTraitParser` without duplicating validation, contradiction, or normalization logic.
  - Non-SVO word orders can define their own `tileBankGroups`, `validate`, and `simplePositiveCluesFor` rules and are proven via a synthetic SOV test pack.
  - Android TTS and on-device speech recognition locale matching are parameterized by `languageCode` and `defaultSpeechLocale`.
- **Negative / Trade-offs:**
  - Full English UI copy (`res/values-en/strings.xml`) is not included in this change because `LocalizationCompletenessTest` requires translating every app string key together.
  - Debug strings describing offline voice packs in `res/values/strings.xml` still mention "français" until generalized or translated per locale.
- **Neutral:**
  - Built-in `FrenchMorphosyntaxPack` and `EnglishMorphosyntaxPack` are pre-seeded in `MorphosyntaxLanguageRegistry` so pure JVM unit tests and existing callers work with zero initialization boilerplate.
