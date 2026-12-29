# 0008. Exercise Session Adaptation Contract

Date: 2026-12-29

## Status

Accepted

## Context

The audit of OrthophonApp's three active exercise engines (`LexiconSessionEngine`, `GuessWhoSessionEngine`, and `GuessWhoDescribeEngine`) flagged five `DesignIssue` gaps against `docs/ontology/concepts.md` §9–§10, including hardcoded 6-round session lengths (`HARDCODED_DOSAGE`) and the absence of avoidance-aware temporary fallback after repeated errors (`NO_STEP_DOWN_FALLBACK`).

Forces shaping the design:
- **Heterogeneous interaction primitives:** Active and planned engines span distinct mechanics (`primitive.receptive_choice`, `primitive.sequence_ordering`, future `primitive.auditory_discrimination` and `primitive.partner_prompt_recast`). Forcing them into a single generic state machine would require awkward type parameters and overridable hooks.
- **Clinical & ontology boundaries (`concepts.md` §10.2):** Dosage lengths and step-down error thresholds must remain configurable presets rather than hardcoded clinical rules, and fallback must be temporary and non-punitive while keeping accessibility accommodations active.
- **Precedent from [ADR 0006](0006-open-closed-morphosyntax-languages.md):** Enforce invariants and share focused helpers rather than templating disparate mechanics inside a rigid base class.
- **Layer boundaries:** All session adaptation types and helpers must stay pure Kotlin inside `com.orthophonie.app.domain.usecase` with zero `android.*` or `androidx.*` imports.
- **Deferred clinical design:** Defining per-`LearningPhase` scaffolding defaults (`ACQUISITION`, `CONSOLIDATION`, `GENERALIZATION`) is premature before the concrete scaffolding levers (dosage, step-down, written fallback, starter model) exist in the engines and UI.

## Decision

> We will use composition with a lightweight pure-Kotlin session adaptation contract (`SessionAdaptation.kt`) paired with compile-time checks and a shared engine conformance test suite, instead of introducing a `BaseExerciseEngine` inheritance hierarchy.

Key properties:
- **Shared pure-Kotlin contract (`SessionAdaptation.kt`):**
  - Exposes configurable preset constants (`DEFAULT_ROUND_COUNT`, `AVAILABLE_ROUND_COUNTS`, `DEFAULT_STEP_DOWN_ERROR_THRESHOLD`).
  - Defines immutable `SessionConfig` and `StepDownState` value types that validate positive bounds (`>= 1`) and isolate transition rules (`onError(roundErrorCount)`, `onSuccess(firstTry)`).
  - Provides `scaleStepProgression(defaultSteps, roundCount)` using even sampling so shorter micro-sets preserve each engine's pedagogical ramp without duplicating sampling math.
- **Engine-owned step-down mechanics:** Each engine composes `SessionConfig`, `StepDownState`, and `scaleStepProgression` directly while choosing the step-down adaptation appropriate to its primitive (e.g., easier step type in lexicon, simpler ICW clue in receptive *Qui est-ce ?*, visible starter model in expressive *Qui est-ce ?*).
- **Compile-time and test-time enforcement (subsequent steps):** A shared `ExerciseEngineConformanceTest` will verify dosage scaling, step-down triggering and recovery, and `ExerciseMetadata` invariants across all active engines, complemented by exhaustive `when` mappers and Compose UI tests for modalities and feedback.
- **Explicit deferral of `LearningPhasePolicy`:** Per-phase policy defaults for `LearningPhase` (`ACQUISITION`, `CONSOLIDATION`, `GENERALIZATION`) are deferred to their own dedicated scope once the concrete scaffolding levers are implemented.

## Consequences

- **Positive:**
  - Zero forced inheritance coupling between `receptive_choice`, `sequence_ordering`, and future exercise primitives (`auditory_discrimination`, `partner_prompt_recast`).
  - Pure, deterministic, easily unit-tested domain contract with zero Android dependencies and zero new library dependencies.
  - Existing engine signatures can evolve with default arguments, keeping `DRAFT` / `FUTURE_SENSOR_GATED` code (`GuessWhoVoiceEngine`) untouched until gated.
  - Configurable `SessionConfig` and `StepDownState` align directly with `docs/ontology/concepts.md` §10.2.
- **Negative / Trade-offs:**
  - Future engines are not forced by inheritance to adopt `SessionConfig` or `StepDownState`; adoption relies on review and registering the engine in the shared conformance test suite.
  - Domain conformance tests validate invariants only; UI modality and spoken feedback guarantees still rely on exhaustive mappers and Compose UI tests.
- **Neutral:**
  - `LearningPhasePolicy` remains intentionally absent from `SessionAdaptation.kt` until the concrete scaffolding mechanisms are in place and clinically aligned.
