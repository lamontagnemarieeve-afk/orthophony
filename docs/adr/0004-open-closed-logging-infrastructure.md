# 0004. Open/Closed Pure-Kotlin Logging Infrastructure

Date: 2026-12-21

## Status

Accepted

## Context

OrthophonApp is growing beyond its initial prototype screens into audio/speech-recognition and exercise features, but had no logging infrastructure. Previously, platform errors (e.g., `TextToSpeech` initialization failures and `SpeechRecognizer` exceptions) were either silently swallowed or unreachable during debugging.

Constraints shaping the design:
- **Layer boundaries:** `domain` must stay pure Kotlin with zero `android.*` imports so exercise and state logic remain testable on the JVM.
- **Privacy & PII:** Patient and child privacy is non-negotiable. Offline-first defaults forbid third-party analytics/telemetry SDKs, and `docs/security/voice-recognition-stride.md` strictly forbids logging speech transcripts, audio, or PII.
- **Extensibility (Open/Closed):** Adding new features should not require editing a central logging registry, and adding new log destinations (e.g., an encrypted local ring buffer, diagnostic export, or opt-in crash handler) should not require editing existing callers.
- **Dependency minimalism:** Avoid adding a third-party dependency (such as Timber or SLF4J) for a small core contract.

## Decision

> We will introduce a dependency-free, pure-Kotlin logging contract in `com.orthophonie.app.domain.logging` (`LogLevel`, `LogEvent`, `LogSink`, `AppLogger`, `AppLog`) paired with an Android Logcat sink (`AndroidLogSink`) in `com.orthophonie.app.data.logging`, installed in `OrthophonApplication.onCreate()`.

Key properties:
- **Open/Closed extension point:** `LogSink` is a `fun interface` receiving immutable `LogEvent` values. New sinks register via `AppLog.install(sink)` without changing any callers, and new metadata can be added as defaulted `LogEvent` properties without breaking existing sinks.
- **Zero-cost disabled logs:** Top-level `inline` extensions (`v`, `d`, `i`, `w`, `e`) take a `() -> String` lambda and evaluate it only when at least one installed sink accepts that `LogLevel`.
- **Safe defaults in tests:** `AppLog` starts with zero sinks so pure JVM unit tests never call `android.util.Log`.
- **Build-type gating:** `OrthophonApplication` installs `AndroidLogSink(minLevel = LogLevel.DEBUG)` in debug builds and `LogLevel.WARN` in release builds using `BuildConfig.DEBUG`.
- **Privacy invariant:** Call sites may log only non-PII diagnostic metadata (engine modes, error codes, exception types). Speech transcripts, partial hypotheses, raw audio, and user identifiers must never be passed to `AppLog`.

## Consequences

- **Positive:**
  - Zero new dependencies and zero `android.*` leakage into `domain`.
  - Features can log via `private val log = AppLog.logger<MyClass>()` immediately without modifying shared logging code.
  - Future sinks (in-memory diagnostic panel, local rolling file, opt-in crash report) plug into `AppLog.install(...)` without touching existing features.
  - Previously swallowed TTS and speech-recognizer exceptions are now visible in debug Logcat without leaking transcripts.
- **Negative / Trade-offs:**
  - Enabling `buildConfig = true` adds minor generated-code overhead to Gradle builds.
  - Privacy compliance relies on developer discipline and code review (no automated PII scrubber is wired yet).
- **Neutral:**
  - `AppLog` uses a process-wide registry for simplicity; if a DI container is introduced later, `AppLogger` instances can be injected through the same interface without changing feature call sites.
