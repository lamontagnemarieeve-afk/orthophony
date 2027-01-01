# Competency Questions (CQs)

Competency Questions define the functional scope of the OrthophonApp ontology. Every concept added to [`concepts.md`](concepts.md) should help answer at least one question below. As features mature, these questions can later become automated unit/schema tests for `domain/` catalogs.

---

## 0. Personas & Value

- **CQ-PER-01:** Which `persona.*` in [`personas.md`](personas.md) does a feature serve, and what value does it add for them?
- **CQ-PER-02:** Can that value be delivered offline on one device, or does it need a trust boundary (export, sync) and a STRIDE analysis?
- **CQ-PER-03:** What can a caregiver or *orthophoniste* see about current status and progress without collecting PII or presenting descriptive counts as clinical measures?
- **CQ-PER-04:** Can a caregiver or *orthophoniste* see which reference in [`sources.md`](sources.md) supports an activity, in wording suited to them and with its `Draft` or `Clinically Verified` status?

---

## 1. Clinical Scope & WHO ICF (*CIF*) Grounding

- **CQ-CLIN-01:** Which clinical pillars of *orthophonie* are relevant to pediatric Down syndrome (*trisomie 21*), and what are their canonical French (`fr`) terms?
- **CQ-CLIN-02:** For a given clinical pillar or therapeutic target, which **WHO ICF (*CIF*)** dimension(s) does it address (*Body Functions/Structures*, *Activities & Participation*, *Environmental Factors*, *Personal Factors*)?
- **CQ-CLIN-03:** Which cognitive-linguistic profile traits in Down syndrome (e.g., visual processing strengths vs. auditory-verbal short-term memory bottlenecks, expressive-receptive gap, oral-motor hypotonia, executive/attention profile, mastery motivation vs. task avoidance) justify a target's scaffolding or presentation?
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
- **CQ-PROG-03:** What minimum metadata must a future exercise definition carry (e.g., `pillarId`, `icfDimension`, `interactionTier`, `modalityIds`, `learningPhase`, `designPrincipleIds`, `calibrationIds`, `sourceRef`, `verificationStatus`) before it can be implemented in code?

---

## 5. Exercise Design, Engagement & Lasting Learning

- **CQ-DES-01:** Which learning phase (`design.phase_acquisition`, `design.phase_consolidation`, or `design.phase_generalization`) is an exercise targeting, and how does that phase govern scaffolding, variability, and feedback?
- **CQ-DES-02:** How does the exercise promote durable long-term **learning and retention** (e.g., active spaced retrieval, variable/interleaved stimuli) rather than short-term in-session **performance** alone?
- **CQ-DES-03:** How does the exercise balance high initial support (**scaffolding / errorless entry**) with **systematic fading** so the child does not remain prompt-dependent or fail to transfer?
- **CQ-DES-04:** What feedback type (**Knowledge of Results** vs. **Knowledge of Performance**) and schedule (frequent/immediate vs. faded/delayed) match the exercise's learning phase?
- **CQ-DES-05:** How does the exercise foster **intrinsic motivation** (autonomy, competence, relatedness) while avoiding extrinsic traps (pointsification, competitive leaderboards, punitive error or streak loops)?
- **CQ-DES-06:** How are **active dosage** dimensions (active response trials, session duration, frequency, cumulative dose) framed without inventing unverified numeric cutoffs?
- **CQ-DES-07:** How does the exercise bridge in-app success to **real-world generalization** (varied stimuli/contexts and optional `interaction.hybrid_partner_assisted` caregiver co-engagement)?

---

## 6. Down Syndrome (*Trisomie 21*) Exercise Design Calibrations

- **CQ-CAL-01:** How are `design.spaced_retrieval` and `design.variability_interleaving` calibrated against `profile.verbal_stm_bottleneck`, cognitive-shifting costs, frustration, and task avoidance / learned helplessness?
- **CQ-CAL-02:** How are `design.scaffolding_fading` and `design.informative_feedback` calibrated using `profile.visual_strength`, orthographic pairing (`modality.orthographic_print`), paced audio, and fluctuating conductive hearing / otitis media (`profile.oromotor_and_hearing_factors`)?
- **CQ-CAL-03:** Which supports should be **faded** to prevent prompt dependency versus **retained** as accessibility accommodations (e.g., clear audio replay, print pairing, visual redundancy during hearing variability)?
- **CQ-CAL-04:** How are `design.active_dosage` and UI/sensory pacing calibrated for attention profile differences (auditory sustained and visual selective attention vs. visual sustained attention), fatigue, and predictability without inventing unverified numeric cutoffs?
- **CQ-CAL-05:** How are `design.intrinsic_motivation` and `design.transfer_co_engagement` calibrated to leverage `profile.social_pragmatic_intent` while guarding against social-distraction avoidance or adult over-rescue on hard items?
