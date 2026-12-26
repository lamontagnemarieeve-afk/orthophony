# 0007. Manual Composition Root with AppContainer

Date: 2026-12-26

## Status

Accepted

## Context

`ExercisesScreen` previously instantiated its default concrete dependencies directly inside its Composable parameter list (`BuiltInLexiconCatalog`, `BuiltInGuessWhoCatalog`, `MorphosyntaxLanguageRegistry.resolve(...)`, `rememberSpeechPrompter(...)`, `rememberSpeechRecognizer(...)`, and `Random.Default`). `OrthophonAppRoot` invoked `ExercisesScreen()` with no arguments, so even navigation shell tests (`AppNavigationShellTest`) constructed real Android `TextToSpeech` and `SpeechRecognizer` wrappers when visiting the Exercises tab.

Constraints shaping the design:
- **Dependency minimalism:** Avoid introducing a DI framework (Hilt, Koin, Dagger) or annotation-processing overhead (KSP/kapt) for a small graph of repositories and factories.
- **Lifecycle safety:** `TextToSpeech` and `SpeechRecognizer` hold platform resources that should still be created only when entering `AppDestination.EXERCISES` and released when leaving it.
- **No `Activity` leaks:** Android audio factories only require `applicationContext`, so the app-level container must never retain an `Activity` reference.
- **Testability:** Unit tests and Compose UI tests need a simple, explicit way to swap fake repositories, language packs, audio clients, and deterministic `Random` instances without global state.

## Decision

> We will use a dependency-free manual composition root (`AppContainer` + `createAppContainer(context)`) owned lazily by `OrthophonApplication` and passed explicitly into `OrthophonAppRoot` and `ExercisesScreen`.

Key properties:
- **Single container definition:** `AppContainer` is a `data class` holding `lexiconCatalogRepository`, `guessWhoCatalogRepository`, `resolveMorphosyntaxLanguagePack`, `speechPrompterFactory`, `speechRecognizerFactory`, and `random`. Tests override individual collaborators with `copy(...)`.
- **Required audio factories:** `speechPrompterFactory` and `speechRecognizerFactory` have no defaults so production entry points cannot silently fall back to no-op audio implementations.
- **Pure lifecycle binders:** `SpeechPrompter` and `SpeechRecognizerClient` expose a defaulted `release()` hook (implemented by `AndroidFrenchTtsPrompter.shutdown()` and `AndroidFrenchSpeechRecognizer.destroy()`). `rememberSpeechPrompter` and `rememberSpeechRecognizer` accept the injected factory and handle `remember` + `DisposableEffect` cleanup without referencing `LocalContext` or concrete Android classes.
- **Explicit screen wiring:** `ExercisesScreen` no longer imports `data.*` catalogs, `MorphosyntaxLanguageRegistry`, or Android audio constructors. `OrthophonAppRoot` resolves dependencies from `AppContainer` lazily inside the `AppDestination.EXERCISES` branch.
- **Out of scope:** `LocalCrashReportStore` and `debugLogBuffer` stay on `OrthophonApplication` until a UI screen actually consumes them. No `CompositionLocal` or DI framework is introduced.

## Consequences

- **Positive:**
  - Zero new dependencies, zero build-time code generation, and compile-time checked wiring.
  - `AppNavigationShellTest` passes a fake `AppContainer` using `NoOpSpeechPrompter` and `NoOpSpeechRecognizerClient`, avoiding real `TextToSpeech`/`SpeechRecognizer` construction during navigation tests.
  - `AppContainer` can be constructed and verified with fakes in pure JVM unit tests.
  - Adding future repositories or ViewModel factories extends a single composition root rather than scattering defaults across Composables.
- **Negative / Trade-offs:**
  - If the screen hierarchy deepens beyond `OrthophonAppRoot` -> feature screen, explicit parameter passing can become verbose and may justify introducing a `CompositionLocal` or DI framework in a future ADR.
  - Callers of `ExercisesScreen` (including Compose tests) must pass its collaborators explicitly instead of relying on built-in defaults.
- **Neutral:**
  - Session screen `@Preview` functions continue to reference `BuiltIn*Catalog` directly for design-time preview data.
