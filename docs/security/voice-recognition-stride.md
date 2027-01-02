# STRIDE Threat Model: Microphone & French Speech Recognition Prototype

Date: 2026-12-20
Scope: Expressive voice description prototype for *Qui est-ce ?* (`target.expressive_voice_description`, `interaction.future_sensor_gated`).

## 1. Trust Boundary & Data Flow

```mermaid
flowchart LR
    Child["Child / Caregiver (Voice Input)"] -->|"RECORD_AUDIO (transient audio stream)"| App["OrthophonApp (UI / Audio Wrapper)"]
    App -->|"RecognizerIntent (fr-FR, EXTRA_PREFER_OFFLINE=true)"| Engine["Android SpeechRecognizer (On-Device API 31+ or System Fallback)"]
    Engine -->|"Partial & final transcripts + confidence (in-memory)"| App
    App -->|"Pure Kotlin trait extraction"| Domain["GuessWhoVoiceEngine"]
    Domain -->|"Check result & matching IDs"| UI["On-Screen Debug Panel & Feedback"]
```

**Data handled:**
- Transient microphone audio stream (never recorded, buffered, or saved to disk by OrthophonApp).
- In-memory French transcript strings, alternative hypotheses, confidence floats, RMS level, and bounded status events (recognizer data is cleared on session restart or screen disposal; each round's last transcript stays with the session in an in-memory `ViewModel` until the user returns to the mode picker or leaves the Exercises tab, or the process ends, see ADR 0011; never written to disk, `SharedPreferences`, backups, or `Log.*`).
- Zero user accounts, names, identifiers, or raw audio files are collected or transmitted by OrthophonApp itself.

## 2. STRIDE Analysis

| Threat | Scenario | Severity | Mitigation in This Iteration | Residual Risk & Future Gate |
| :--- | :--- | :--- | :--- | :--- |
| **Spoofing** | Another user or background voice speaks during a turn; or a malicious app registers a fake `RecognitionService`. | Low | App uses Android's default system/on-device `SpeechRecognizer` (`createOnDeviceSpeechRecognizer` on API 31+ when available); no authentication/identity claims are derived from voice. | No speaker verification is performed (out of scope for a clinical prototype). |
| **Tampering** | Crafted or garbled transcripts from a third-party recognizer cause crashes or unexpected state. | Low | `GuessWhoVoiceEngine` treats all transcripts as untrusted plain text: length-capped normalization, pure Kotlin regex matching, no HTML/URI parsing, no dynamic execution, no persistence. | Recognizer output accuracy can be poor for child/dysarthric speech; UI always allows manual skip/next. |
| **Repudiation** | Disagreement over whether the child or the recognizer caused a failed turn. | Low | Prototype exposes raw transcript, n-best alternatives, normalized text, and extracted traits directly on screen in real time so a parent/clinician can inspect what was understood. | No persistent audit log is kept (intentional for privacy minimization). |
| **Information Disclosure** | Child voice audio leaves the device to a cloud ASR service, or transcripts leak via logcat, backups, or disk cache. | **High** | **1.** Prefer `SpeechRecognizer.createOnDeviceSpeechRecognizer(context)` on API 31+ when available.<br>**2.** Pass `RecognizerIntent.EXTRA_PREFER_OFFLINE = true` on fallback.<br>**3.** Explicitly display the active engine mode (`Sur l’appareil` vs `Système (hors ligne préféré)`) in the UI/debug panel so adults know the privacy posture.<br>**4.** Zero `Log.*` calls with speech text; zero disk storage; zero backup exposure; cancel/destroy recognizer in `DisposableEffect`.<br>**5.** Explicit runtime `RECORD_AUDIO` permission request only when the user taps the microphone button. | On API 24–30 or API 31+ devices without an installed offline French model, the Android system recognizer may fall back to network processing. Future release gating should evaluate blocking non-on-device mode by default or bundling a verified offline ASR model. |
| **Denial of Service** | Repeated mic taps, missing recognizer service, denied permission, or hung listening session drains battery or locks UI. | Medium | Explicit state transitions (`IDLE` -> `LISTENING` -> `PROCESSING` -> `IDLE`/`ERROR`), stop/cancel button always reachable, `isRecognitionAvailable` check before binding, graceful handling of all `SpeechRecognizer.ERROR_*` codes and permission denial, and cleanup on `onDispose`. | System recognizer may still impose rate limits or `ERROR_RECOGNIZER_BUSY`; surfaced directly in the debug status panel. |
| **Elevation of Privilege** | Over-broad permissions or unintended exported IPC exposure. | Low | Only `android.permission.RECORD_AUDIO` is requested (no `INTERNET`, no `WRITE_EXTERNAL_STORAGE`, no background/foreground service). `<queries>` declares only `android.speech.RecognitionService`. Recognizer runs solely while the voice screen is active in the foreground. | None identified for this scope. |

## 3. Clinical & Release Gate

Before promoting `target.expressive_voice_description` from `Draft` (`interaction.future_sensor_gated`) to production clinical use:
1. Validate accuracy and non-frustration on real pediatric / Down syndrome speech samples (with adult supervision).
2. Decide policy for devices lacking `isOnDeviceRecognitionAvailable` (e.g., hard opt-in consent dialog vs. requiring an offline model).
3. Review whether the on-screen debug panel should move behind a settings/clinician toggle.
