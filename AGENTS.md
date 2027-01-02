# OrthophonApp — Agent Guidelines

Android speech-therapy (*orthophonie*) app providing evidence-based exercises for patients and children. Built with Kotlin, Jetpack Compose, and Material 3.

## Commands (Verification Bar)
Run on Windows (`.\gradlew.bat`) or Linux/macOS/CI (`./gradlew`; ensure `JAVA_HOME` is set):

- **Unit tests & Lint (required before finishing):**
  `.\gradlew.bat testDebugUnitTest lintDebug`
- **Formatting & static analysis:**
  `.\gradlew.bat spotlessCheck detekt` (auto-format with `.\gradlew.bat spotlessApply`)
- **Debug APK build:**
  `.\gradlew.bat assembleDebug`
- **Instrumented UI tests (when UI changes and an emulator/device is available):**
  `.\gradlew.bat connectedDebugAndroidTest`

All tests and Android Lint warnings/errors must pass cleanly (CI-ready). Never silence lint checks or weaken test assertions to make a build green.

- **Lint baseline (`config/lint/baseline.xml`):** `warningsAsErrors = true` is enabled. If `GradleDependency` or `NewerVersionAvailable` fails after a new upstream release, either bump the dependency or run `updateLintBaselineDebug`—never suppress checks. After regenerating the baseline, replace any `$HOME/.../gradle/libs.versions.toml` paths with `../gradle/libs.versions.toml` so it remains portable across machines and CI.

## Architecture & Conventions
- **Clean Architecture (as features grow):** Keep strict layer boundaries:
  - `domain` — pure Kotlin models, exercise logic, use cases, and repository interfaces (no `android.*` imports).
  - `data` — repository implementations, local storage, and asset/audio data sources.
  - `ui` — Jetpack Compose screens, Material 3 components, and `ViewModel`s exposing immutable UI state via unidirectional data flow (UDF).
- **Architecture Decision Records (ADRs):** Document significant architectural decisions in `docs/adr/` (e.g., `0001-short-title.md`) using `docs/adr/template.md` (Michael Nygard's format: `Status`, `Context`, `Decision`, `Consequences`). Never edit or delete an accepted ADR when reversing a decision—mark it `Superseded` and create a new ADR.
- **Domain Ontology:** Consult `docs/ontology/` (`README.md`, `competency-questions.md`, `concepts.md`, `target-catalog.md`, `sources.md`) before introducing clinical terms, exercise concepts, or `domain` models, and keep it updated with stable IDs, canonical French (`fr`) terms, and cited evidence as features evolve.
- **Rebranding Separation:** Keep the internal Kotlin namespace `com.orthophonie.app` decoupled from `APP_APPLICATION_ID` in `gradle.properties` (see `README.md`).
- **Code Style:** Follow `.editorconfig` (2-space indentation for `.kt`/`.kts`, 4-space for `.xml`, `max_line_length = 120`, UTF-8, LF) and `.gitattributes` (LF default, CRLF for `.bat`/`.cmd`). Also matches `kotlin.code.style=official` naming/layout conventions and `.idea/codeStyles/Project.xml`.
- **Localization:** Primary target language is **French (`fr`)** as the unqualified default in `res/values/strings.xml` (`tools:locale="fr"` paired with `unqualifiedResLocale=fr` in `res/resources.properties` and `generateLocaleConfig = true`). Never hardcode display strings in Kotlin/Compose. Add new languages via `res/values-<lang>/strings.xml`—`LocalizationCompletenessTest` and Android Lint enforce completeness, placeholder parity, plurals, and accessibility checks.

- **Personas:** Before designing a user-facing feature, check `docs/ontology/personas.md` and state which `persona.*` it serves (person in care, caregiver, orthophonist) and what value it adds.
- **New exercises:** Follow `.claude/skills/new-exercise/SKILL.md` before designing or building one.

## Dependency Governance
- Manage all dependencies and plugin versions centrally in `gradle/libs.versions.toml`.
- **Ask before adding any new dependency.** Before requesting approval, provide a short evaluation:
  - Purpose and lighter/built-in alternatives
  - License, maintainer/contributor activity, and latest release date
  - Security track record, transitive weight, and privacy/network implications

## Non-Negotiable Guardrails
- **Privacy & PII:** Treat patient and child privacy as strict. Collect, store, or log zero unnecessary PII; default to offline-first behavior with no analytics, tracking SDKs, or network transmission of patient data.
- **Threat Modeling (STRIDE):** Any feature crossing trust boundaries (e.g., network/APIs, IPC/deep links, external file import/export, backups, authentication, or microphone/sensor capture) must include a STRIDE threat model analysis (Spoofing, Tampering, Repudiation, Information Disclosure, Denial of Service, Elevation of Privilege) documented in `docs/security/` (or alongside the relevant ADR).
- **Evidence-Based Clinical Grounding:** Speech-therapy exercises, progression rules, and feedback must be grounded in peer-reviewed research or recognized clinical/orthophonie sources. Never invent clinical claims or unverified therapeutic heuristics; cite sources or ask the user when designing exercise logic.
- **Phone & Tablet Support:** Support both compact (`< 600dp`) and medium/expanded (`>= 600dp`) adaptive layouts using `WindowLayout.kt` breakpoints, with no orientation lock (`resizeableActivity="true"`).
- **Accessibility:** Treat accessibility as mandatory for our clientele—provide meaningful `contentDescription`s / Compose semantics for TalkBack, >= `48.dp` touch targets, legible contrast, and support for system font scaling.
- **Testing:** Add or update unit tests in `app/src/test/` for domain/state logic and Compose UI tests in `app/src/androidTest/` for screen and adaptive layout changes. Write unit tests following `.claude/skills/unit-test-convention/SKILL.md`.
