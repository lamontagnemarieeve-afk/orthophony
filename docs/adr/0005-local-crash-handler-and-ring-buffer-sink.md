# 0005. Local Privacy-Safe Crash Handler and Debug Ring Buffer Sink

Date: 2026-12-26

## Status

Accepted

## Context

[ADR-0004](0004-open-closed-logging-infrastructure.md) introduced the pure-Kotlin `AppLog` / `LogSink` contract and `AndroidLogSink` for Logcat output, keeping OrthophonApp offline-first with zero third-party telemetry or crash SDKs.

Two diagnostics gaps remained:
- No in-app, bounded, in-memory `LogSink` existed for inspecting recent debug logs locally without adb/Logcat.
- No `Thread.UncaughtExceptionHandler` existed to capture minimal crash diagnostics locally without transmitting data or risking PII leakage from exception messages (e.g., speech transcripts, file paths, or user input).

## Decision

> We will extend the existing logging package with a pure-Kotlin `RingBufferLogSink`, a pure-Kotlin `PrivacySafeCrashHandler` + `SanitizedCrashReport`, and a lazy `LocalCrashReportStore` backed by `Context.noBackupFilesDir`, wired in `OrthophonApplication.onCreate()` without adding any dependencies.

Key properties:
- **In-memory debug ring buffer (`RingBufferLogSink`):** Thread-safe, bounded `ArrayDeque` (default 200 entries), installed via `AppLog.install(...)` in debug builds only. Stores only `throwable?.javaClass?.name` (never the raw `Throwable` or its message) and is cleared on `clear()` or process exit.
- **Privacy-safe crash capture (`PrivacySafeCrashHandler` + `SanitizedCrashReport`):** Captures timestamp, app version, control-char-sanitized and length-capped thread name, exception type, bounded cycle-safe cause types (max 5), and bounded stack frames (max 32). All exception, cause, and suppressed messages are dropped. An `AtomicBoolean` guarantees at-most-once recording per crash while always delegating to `previousHandler` in `finally`.
- **Backup-excluded local persistence (`LocalCrashReportStore`):** Overwrites a single `last_crash.txt` file inside `Context.noBackupFilesDir` via atomic temp-file write + rename. The directory provider is evaluated lazily so `Application.onCreate()` triggers no `StrictMode` disk I/O violations.
- **Sanitized `AppLog` event on crash:** Logs only `"Uncaught exception: <type> on thread <name>"` without attaching the raw `Throwable`.

## STRIDE Threat Analysis

Scope: Local in-memory log buffer and single-file crash report stored in app-private `noBackupFilesDir`.

| Threat | Scenario | Severity | Mitigation |
| :--- | :--- | :--- | :--- |
| **Spoofing** | Forged crash report content via control characters in thread names. | Low | Thread names strip ISO control characters and are capped at 64 characters. |
| **Tampering** | Partial/corrupt crash file on sudden process termination or concurrent crashes. | Low | Atomic temp-file write + rename; `AtomicBoolean` prevents concurrent writes. |
| **Repudiation** | Unable to determine which app version/frame crashed without a remote SDK. | Low | Retains local timestamp, `appVersion`, exception/cause types, and top 32 stack frames. |
| **Information Disclosure** | PII, file paths, or speech transcripts leak via exception messages, Logcat, or cloud backups. | **High** | Drops all exception/cause/suppressed messages; ring buffer stores only `throwable.javaClass.name` in memory and is disabled in release; crash file lives in `noBackupFilesDir` (excluded from Auto Backup and cloud sync); zero network transmission. |
| **Denial of Service** | Unbounded log/crash growth, recursive crash loops, or `StrictMode` violations on startup. | Medium | Fixed ring buffer capacity (200), single overwritten crash file (max 32 frames / 5 causes), at-most-once guard, `try/catch/finally` around reporting, and lazy `noBackupFilesDir` lookup. |
| **Elevation of Privilege** | Added permissions or exported IPC for diagnostics. | Low | Zero new permissions, zero exported components, zero external storage access. |

## Consequences

- **Positive:**
  - Offline-first crash diagnostics and debug log buffering with zero new dependencies and zero third-party SDKs.
  - Pure-Kotlin `RingBufferLogSink` and `PrivacySafeCrashHandler` stay JVM-testable and respect `domain` layer boundaries.
  - Reuses `AppLog.install(...)` without modifying existing feature call sites.
- **Negative / Trade-offs:**
  - Dropping exception messages makes some root-cause investigations rely more heavily on line numbers and cause chains.
  - Only the single most recent crash report is retained locally.
  - Future in-app debug/export UI (if added later) must be gated carefully and undergo its own STRIDE review before crossing an export/share boundary.
- **Neutral:**
  - `debugLogBuffer` and `crashReportStore` are exposed on `OrthophonApplication` ready for a future debug-only viewer or clinician screen.
