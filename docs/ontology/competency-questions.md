# Competency Questions (CQs)

Competency Questions define the functional scope of the OrthophonApp ontology. Every concept added to [`concepts.md`](concepts.md) should help answer at least one question below. As features mature, these questions can later become automated unit/schema tests for `domain/` catalogs.

---

## 1. Clinical Scope & WHO ICF (*CIF*) Grounding

- **CQ-CLIN-01:** Which clinical pillars of *orthophonie* are relevant to pediatric Down syndrome (*trisomie 21*), and what are their canonical French (`fr`) terms?
- **CQ-CLIN-02:** For a given clinical pillar or therapeutic target, which **WHO ICF (*CIF*)** dimension(s) does it address (*Body Functions/Structures*, *Activities & Participation*, *Environmental Factors*, *Personal Factors*)?
- **CQ-CLIN-03:** Which cognitive-linguistic profile traits in Down syndrome (e.g., visual processing strengths vs. auditory-verbal short-term memory bottlenecks, expressive-receptive gap, oral-motor hypotonia) justify a target's scaffolding or presentation?
- **CQ-CLIN-04:** Which peer-reviewed study or recognized clinical guideline in [`sources.md`](sources.md) supports each concept or progression rule, and is its status `Draft` or `Clinically Verified`?

---

## 2. Autonomy & Interaction Capabilities

- **CQ-INT-01:** Can a given therapeutic target or exercise mechanic be practiced and verified **independently by the child** (`interaction.independent_app_verifiable`), or does it require a **hybrid caregiver/clinician partner** (`interaction.hybrid_partner_assisted`)?
- **CQ-INT-02:** Within a single clinical pillar (e.g., Morphosyntax or Phonology), which sub-tasks are receptive/app-verifiable (independent) versus expressive/production-based (hybrid or future sensor-gated)?
- **CQ-INT-03:** What UI/accessibility interaction primitives (e.g., large tap target selection, drag/sequence ordering, paced audio replay) map cleanly to an `independent_app_verifiable` task without requiring microphone input?
- **CQ-INT-04:** Which planned capabilities cross a trust boundary (such as microphone capture for speech production) and are therefore blocked behind `interaction.future_sensor_gated` until a STRIDE threat model is documented?

---

## 3. Multimodal & AAC Scaffolding

- **CQ-MOD-01:** Which multimodal supports (pictograms, sign-supported speech such as *Makaton* / *Français Signé*, written/orthographic word pairing, spoken audio) can accompany a given target to reduce auditory-verbal working memory load?
- **CQ-MOD-02:** How does the ontology separate **target skill** (what is being trained, e.g., lexical comprehension) from **support modality** (how it is scaffolded, e.g., pictogram + written word)?
- **CQ-MOD-03:** What partner-mediated environmental strategies (e.g., expectant pause, conversational recasting, simplified input) apply when an activity runs in hybrid mode?

---

## 4. Ordering, Prerequisites & Future Code Mapping

- **CQ-PROG-01:** Among the clinical pillars, what is the priority order from easiest to practice/verify independently to most dependent on hybrid human interaction?
- **CQ-PROG-02:** What immutable concept IDs will future `domain/` Kotlin models reference, and how do those IDs stay decoupled from localized `fr` UI labels?
- **CQ-PROG-03:** What minimum metadata must a future exercise definition carry (e.g., `pillarId`, `icfDimension`, `interactionTier`, `modalityIds`, `sourceRef`, `verificationStatus`) before it can be implemented in code?
