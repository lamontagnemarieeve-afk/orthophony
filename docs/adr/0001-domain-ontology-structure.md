# 0001. Domain Ontology Structure and Clinical Grounding

Date: 2026-12-13

## Status

Accepted

## Context

OrthophonApp targets evidence-based speech-language therapy (*orthophonie*), initially focused on pediatric care for children with Down syndrome (*trisomie 21*), with an emphasis on independent child practice while remaining open to hybrid caregiver- or clinician-assisted workflows.

Without a shared, version-controlled conceptual model:
- Developers, clinicians, and AI agents risk introducing inconsistent terminology across documentation, `domain/` models, and localized `fr` UI copy.
- Exercise concepts could drift away from peer-reviewed clinical grounding or conflate what an app can verify autonomously (receptive/visual-auditory tasks) with what requires human facilitation or gated local audio capture (expressive speech production).
- Future translation from documentation into pure Kotlin `domain` types and localized resources would require costly rework if concept identifiers were coupled to display strings.

We also need a format that stays readable for human and AI collaboration right now, without introducing heavy semantic-web runtime tooling (such as OWL/RDF triple stores) before the `domain/` layer even exists.

## Decision

> We will maintain a documentation-first, Competency-Question-driven domain ontology in `docs/ontology/` written in English, pairing immutable language-neutral concept identifiers with mandatory canonical French (`fr`) clinical terms, WHO ICF (*CIF*) alignment, explicit autonomy/interaction tiers, and verifiable clinical source citations.

Key structural rules:
1. **Lean Documentation-First Layout:** Start with four focused files (`README.md`, `competency-questions.md`, `concepts.md`, and `sources.md`) and grow the taxonomy incrementally alongside features.
2. **Stable IDs Decoupled from Labels:** Every concept receives an immutable, dot-namespaced identifier (e.g., `pillar.lexicon`, `modality.aac_pictogram`) independent of French or future localized strings.
3. **ICF (*CIF*) & Evidence Grounding:** Clinical constructs map to WHO ICF dimensions (*Body Functions/Structures*, *Activities & Participation*, *Environmental/Personal Factors*) and carry a verification status (`Draft` or `Clinically Verified`) plus source references in `sources.md`.
4. **Explicit Interaction & Autonomy Classification:** Tasks and targets explicitly distinguish `interaction.independent_app_verifiable` from `interaction.hybrid_partner_assisted` and `interaction.future_sensor_gated` (which requires a STRIDE threat model before implementation).
5. **Code-Ready Discipline:** Relationships and attributes stay structured enough to map 1:1 into future `domain/` Kotlin sealed hierarchies or catalog schemas without renaming core concepts.

## Consequences

- **Positive:**
  - Establishes a single *Ubiquitous Language* for clinicians, engineers, and AI agents.
  - Prevents unverified clinical heuristics and makes independent vs. hybrid capability boundaries explicit from day one.
  - Keeps identifiers stable across localization (`fr` primary, future languages) and rebranding.
  - Requires zero new build/runtime dependencies or heavy ontology tooling.
- **Negative / Trade-offs:**
  - Manual discipline is required to keep `docs/ontology/` synchronized with future `domain/` code and `strings.xml` until automated checks are introduced.
  - Markdown tables do not provide automated formal consistency reasoning (acceptable at this stage; schema/unit validation can be added when machine-readable catalogs are introduced).
- **Neutral:**
  - `AGENTS.md` will direct contributors and AI agents to consult and update `docs/ontology/` whenever introducing clinical or domain concepts.
