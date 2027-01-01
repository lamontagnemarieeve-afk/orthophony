# 0009. Learning Phase Scaffolding Defaults

Date: 2027-01-01

## Status

Accepted

## Context

[ADR 0008](0008-exercise-session-adaptation-contract.md) deferred per-`LearningPhase` scaffolding defaults until the concrete levers existed. Dosage, step-down, written fallback and the starter model now exist. [`concepts.md`](../ontology/concepts.md) §10.2 asks to fade instructional scaffolds, keep accommodations, and invent no numeric thresholds.

## Decision

> `LearningPhasePolicy.forPhase` returns a `ScaffoldingPolicy`. Only the starter model differs: it shows on arrival in acquisition and on request otherwise (`concepts.md` §10.3, `Draft`).

`SessionConfig.learningPhase` is optional. When null, each round's metadata phase applies. It changes scaffolding only, not step progression or metadata. Step-down, errorless elimination, dosage and accessibility accommodations do not vary by phase.

## Consequences

- Default sessions behave as before: expressive rounds are tagged consolidation.
- Lexicon and receptive *Qui est-ce ?* have no phase-dependent lever, so their engines do not call the policy; the conformance suite checks they behave the same in all three phases.
- No screen sets `learningPhase` yet.
- A first-try success with the model shown on arrival counts like an unassisted one in evaluation and step-down recovery. Revisit before a screen exposes acquisition.
