---
name: new-exercise
description: Use before designing or building a new exercise, target.* or exercise mode in OrthophonApp, or before changing how one sequences rounds, gives feedback or scaffolds. Produces a design review against docs/ontology/concepts.md that the user approves before any code.
---

# Designing a new exercise

**No code until the user has approved the design table.** The rules live in
`docs/ontology/concepts.md`; this skill makes you apply them. Do not restate them elsewhere.

## 1. Read

- `docs/ontology/concepts.md` §9 and §10, in full. Searching it for keywords is how rules get missed.
- The target's row in `docs/ontology/target-catalog.md` (add it as `Planned` if new), and
  `docs/ontology/personas.md`.

**`concepts.md` holds no target.** No target row and no rule for one exercise goes in it. Every
target stays in `target-catalog.md`, which gives its status; exercise-specific decisions go there too.
The catalog may reference any concept that applies.

## 2. Design table

Give it to the user with every row filled. Each answer says what the child sees or hears, and in
which round. A principle ID or "supported" is not an answer.

| Question | Must answer |
| :--- | :--- |
| Who and why | Which `persona.*`, and what they gain |
| Evidence | Which source in `sources.md` or the catalog references. No source: stop and ask. Never invent a claim |
| Fluency trap | When is an item met again after other items? Within the session, and across sessions |
| Variability | What changes on a re-check? Missed items stay familiar |
| Fading | Which instructional prompts fade, and which accommodations stay |
| Feedback on a miss | Which cue it names. Shown, spoken and replayable |
| Step-down | What gets easier after repeated errors, and how it recovers |
| Motivation | What the child chooses. No points, streaks or failure states |
| Dosage | Session length from Paramètres. Visible start, progress and end |
| Transfer | Which caregiver `prompt.*` |
| Calm screen | Choices do not move while answering, no timer, no auto-advance |
| Access | TalkBack does not talk over speech. What happens with no French voice |
| Numbers | Every count, delay or threshold: cited, or labelled `Draft` preset |

## 3. Gaps

A row you cannot satisfy is a question for the user, asked before coding: say what the child loses.
`knownDesignIssues` records a gap the user accepted. It is not a way to accept one yourself.
Declare a `designPrincipleId` or `calibrationId` only if a row above implements it.

## 4. Build

Reuse before writing:

- Re-checks: `LexiconSessionEngine`
- Dosage and step-down: `SessionAdaptation.kt`
- Speech: `speakInTurn`; feedback banner as in the memory span screen
- Caregiver card: `CarryoverPromptCard`

Easy to forget:

- Add the engine to `ExerciseEngineConformanceTest`
- Record first-try results with `evaluationRepository.recordRound`
- Add the pillar to `AvailablePillars`
- Set the target to `Implemented` in `target-catalog.md` and promote its references into `sources.md`

`AGENTS.md` still applies (strings, layouts, privacy, STRIDE, tests).

## 5. Before the PR

Go back through the table and point each row to the code or test that does it. List accepted gaps
in the PR description.
