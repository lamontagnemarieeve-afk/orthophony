# 0003. On-Device Android SpeechRecognizer Prototype for Guess Who

Date: 2026-12-20

## Status

Accepted

## Context

Iterations 1 and 2 of the *Qui est-ce ?* (`pillar.morphosyntax`) activity cover receptive clue comprehension (`target.receptive_attribute_identification`) and expressive tile-built sentences (`target.expressive_attribute_description`).

We want a 3rd experimental iteration exploring spoken expressive descriptions where the child verbally describes the target character relative to candidate distractors. For this first iteration, the priorities are:
- Make voice recognition work end-to-end and be easy to debug on a real Android device.
- Clearly display what the recognizer heard (partial text, final hypotheses, confidence, errors, engine mode).
- Keep assessment simple, transparent, and non-blocking rather than attempting exhaustive French natural-language parsing.
- Respect project guardrails: zero unapproved dependencies, offline-first privacy, STRIDE threat modeling for microphone capture (`docs/security/voice-recognition-stride.md`), and keeping `domain` free of `android.*` imports.

## Decision

> We will prototype spoken descriptions using Android's built-in `SpeechRecognizer` (zero new dependencies), strongly preferring on-device recognition (`createOnDeviceSpeechRecognizer` on API 31+ with `EXTRA_PREFER_OFFLINE = true` fallback), paired with an in-memory on-screen debug panel and a lightweight pure-Kotlin trait extractor (`GuessWhoVoiceEngine`).

Key details:
1. **No New Dependencies:** Use the Android SDK `SpeechRecognizer` API behind a Compose-friendly `SpeechRecognizerClient` abstraction (`ui/audio/FrenchSpeechRecognizer.kt`), mirroring `SpeechPrompter`.
2. **Privacy-First & Zero Persistence:** Request `RECORD_AUDIO` only on user action, never persist or log transcripts/audio, cancel/destroy the recognizer in `DisposableEffect`, and surface whether true on-device mode or system fallback is active.
3. **Debuggable First Iteration:** Keep a compact debug panel visible inside the voice screen showing engine mode, status, RMS level, partial text, final n-best hypotheses with confidence scores, normalized text, extracted traits, and a bounded in-memory event log.
4. **Simple, Transparent Assessment:** Normalize French text (lowercase, strip diacritics, handle common negation patterns like `sans`, `pas de`, `n'a pas`) and extract the 4 binary character attributes (`gender`, `hairColor`, `hasGlasses`, `hasHat`). Reuse `GuessWhoDescribeEngine`'s board uniqueness logic while always letting the user skip/advance manually so ASR errors never trap a child.
5. **Ontology & Security Gate:** Classify the new target (`target.expressive_voice_description`) as `Draft` under `interaction.future_sensor_gated`, linked to [`docs/security/voice-recognition-stride.md`](../security/voice-recognition-stride.md).

## Consequences

- **Positive:**
  - Zero new Gradle dependencies and minimal code footprint.
  - Works offline on modern Android devices with French on-device models installed.
  - Highly debuggable on-device: developers and clinicians immediately see raw hypotheses vs. parsed traits.
  - Pure-Kotlin parsing and uniqueness logic is deterministically unit-tested.
- **Negative / Trade-offs:**
  - System fallback on API 24–30 or devices without an offline French model cannot guarantee audio stays offline; mitigated by surfacing the active mode explicitly.
  - Simple keyword/negation matching will miss creative phrasing, synonyms, or heavily dysarthric speech.
- **Neutral:**
  - If Android's built-in recognizer proves insufficient for pediatric French speech, a future ADR can evaluate dedicated offline ASR engines (e.g., Whisper/Vosk) subject to Dependency Governance approval.
