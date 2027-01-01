# OrthophonApp Domain Ontology

This directory defines the **Ubiquitous Language** and conceptual model for OrthophonApp's speech-language therapy (*orthophonie*) domain. Its primary goal is **human and AI alignment**: ensuring clinicians, developers, and AI agents share exact terminology, clinical grounding, and interaction boundaries before writing `domain/` code or `fr` UI copy.

For the architectural rationale, see [ADR-0001: Domain Ontology Structure and Clinical Grounding](../adr/0001-domain-ontology-structure.md).

## Files in This Ontology

- [`competency-questions.md`](competency-questions.md) — Concrete questions the ontology must answer; drives scope and prevents over-modeling.
- [`personas.md`](personas.md) — `Draft` definition of the three main personas (`persona.*`), the value each gets from the offline app, and current gaps.
- [`concepts.md`](concepts.md) — Core entity model, interaction tiers, WHO ICF (*CIF*) mapping, multimodal/AAC supports, clinical pillars, active therapeutic targets (`target.*`, synced 1:1 with `domain/`), general exercise design principles (`design.*`), and pediatric Down syndrome calibrations (`calibration.ds_*`).
- [`sources.md`](sources.md) — Peer-reviewed literature and clinical body guidelines backing every active clinical and learning-science construct.
- [`target-catalog.md`](target-catalog.md) — Optional `Draft` backlog of planned `target.*` exercise ideas and supporting references (kept separate from `concepts.md` until promoted into code).
- [`carryover-prompts.md`](carryover-prompts.md) — `Draft` low-burden `interaction.hybrid_partner_assisted` routine prompt specs (`prompt.*` / `generalizationPromptId`) linked to active targets for `calibration.ds_partner_generalization_bridge`.

## Current Clinical Scope

- **Primary Focus:** Broad pediatric population with **Down syndrome (*trisomie 21*)**, spanning early communication through school-age language and literacy.
- **Usage Goal:** Prioritize **independent child practice** where the app can reliably verify responses, while explicitly modeling **hybrid partner-assisted** workflows (caregiver or *orthophoniste*) where human interaction or clinical judgment is required.

## Modeling Conventions

### 1. Stable Identifiers
Every concept has an immutable, dot-namespaced ID using `snake_case`:
- Format: `<namespace>.<concept_name>` (e.g., `pillar.lexicon`, `modality.aac_pictogram`, `interaction.independent_app_verifiable`).
- **Never** rename an ID because display copy or rebranding changes. If a concept is retired, mark it `Deprecated` and link its replacement.

### 2. Language Policy
- **Authoring language:** English (`en`) for definitions, structural notes, and technical keys.
- **Canonical clinical & app terms:** Mandatory **French (`fr`)** term for every concept (`fr` label), ready to map to Android string resources (`res/values/strings.xml`, `values-fr/`).

### 3. Clinical Verification Status
Every clinical concept or rule carries a status tag:
- **`Draft`** — Scaffolded structure or working concept; must be reviewed against clinical sources before driving live therapeutic logic.
- **`Clinically Verified`** — Grounded in cited sources in [`sources.md`](sources.md) and/or validated by a qualified *orthophoniste*.

### 4. Privacy & Capability Boundaries
- Any interaction mode involving microphone/audio capture, external file import/export, or data sharing beyond local offline state must be tagged with its security/privacy gate and requires a STRIDE analysis in `docs/security/` before implementation (see [`AGENTS.md`](../../AGENTS.md)).

## How to Extend Incrementally

1. **Start with a Competency Question:** Add or update a question in [`competency-questions.md`](competency-questions.md) describing what the new feature or clinical target needs to answer.
2. **Verify Clinical Evidence:** Record the supporting guideline or peer-reviewed reference in [`sources.md`](sources.md).
3. **Add or Refine Concepts:** Add the concept ID, `fr` label, definition, ICF link, interaction tier, and source key in [`concepts.md`](concepts.md).
4. **Sync to Code (when implementing):** Map stable concept IDs 1:1 into `domain/` models and `strings.xml` without inventing unverified clinical heuristics.
