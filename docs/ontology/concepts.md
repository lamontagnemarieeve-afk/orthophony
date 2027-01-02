# Core Domain Concepts & Taxonomy

This document is the canonical conceptual map for OrthophonApp (`Draft` and `Clinically Verified` concepts). Every concept has an immutable ID, a canonical **French (`fr`)** term, and explicit links to WHO ICF (*CIF*), interaction autonomy tiers, multimodal supports, and evidence sources in [`sources.md`](sources.md).

---

Who the app serves (`persona.*`) is defined in [`personas.md`](personas.md).

## 1. Conceptual Relationship Overview

```mermaid
flowchart LR
    Pillar["ClinicalPillar (pillar.*)"] -->|targets| Target["TherapeuticTarget (target.*)"]
    Pillar -->|maps to| ICF["ICFDimension (icf.*)"]
    Target -->|delivered via| Interaction["InteractionTier (interaction.*)"]
    Interaction -->|uses| Primitive["InteractionPrimitive (primitive.*)"]
    Target -->|scaffolded by| Modality["SupportModality (modality.*)"]
    Pillar -->|grounded in| Source["EvidenceSource (SRC-*)"]
    Profile["PhenotypicProfile (profile.*)"] -->|informs scaffolding of| Modality
    Profile -->|guides pacing of| Pillar
    Design["ExerciseDesign (design.*)"] -->|shapes delivery of| Target
    Design -->|grounded in| Source
    Calibration["DSCalibration (calibration.ds_*)"] -->|calibrates| Design
    Calibration -->|operationalizes| Profile
```

---

## 2. Interaction & Autonomy Tiers (`interaction.*`)

Differentiating autonomy tiers clarifies what the app can verify on its own versus what requires human partnership or future security/privacy review.

| Concept ID | French Term (`fr`) | Capability & Verification Boundary | Privacy / STRIDE Gate | Status |
| :--- | :--- | :--- | :--- | :--- |
| `interaction.independent_app_verifiable` | Autonome (vérifiable par l'application) | Child interacts via touch/visual/audio prompts; correctness is deterministically verifiable on-device (selection, matching, ordering, discrimination). | Offline-first, zero PII, no microphone/sensors. | `Draft` |
| `interaction.hybrid_partner_assisted` | Hybride (accompagné par un proche ou orthophoniste) | Requires a communication partner (parent, caregiver, or *orthophoniste*) to model, recast utterances, cue oral-motor placement, or score spoken/communicative responses. | Offline-first; optional local session feedback only (no unnecessary PII). | `Draft` |
| `interaction.future_sensor_gated` | Futur (capture audio/capteur soumise à analyse) | Involves microphone recording or speech-signal processing for automated or recorded expressive feedback. **Out of scope until gated.** | **Blocked** until STRIDE threat model is documented in `docs/security/` (see [`AGENTS.md`](../../AGENTS.md)). | `Draft` |

---

## 3. WHO ICF (*CIF*) Dimensions (`icf.*`)

Grounded in [`SRC-ICF`](sources.md#src-icf) and [`SRC-ASHA`](sources.md#src-asha), therapy targets both underlying capacities and real-world communicative participation.

| Concept ID | French Term (`fr`) | Meaning in Pediatric Down Syndrome | Status | Source |
| :--- | :--- | :--- | :--- | :--- |
| `icf.body_functions_structures` | Fonctions organiques et structures anatomiques | Oral-motor tone/hypotonia, articulatory/phonatory control, auditory sensitivity, phonological processing, verbal short-term memory. | `Clinically Verified` | [`SRC-ICF`](sources.md#src-icf), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `icf.activities_participation` | Activités et participation | Understanding and producing words/sentences, conversational intelligibility, classroom/family participation, early reading. | `Clinically Verified` | [`SRC-ICF`](sources.md#src-icf), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `icf.environmental_factors` | Facteurs environnementaux | Communication partner adaptations (expectant pause, simplified input, recasting), visual schedules, AAC availability, reduced background noise. | `Clinically Verified` | [`SRC-ICF`](sources.md#src-icf), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `icf.personal_factors` | Facteurs personnels | Age, communicative motivation/social intent, fatigue, individual interests, and frustration tolerance. | `Clinically Verified` | [`SRC-ICF`](sources.md#src-icf) |

---

## 4. Pediatric Down Syndrome Phenotypic Anchors (`profile.*`)

These evidence-based profile characteristics explain *why* OrthophonApp prioritizes visual scaffolding, short working-memory chunks, and multimodal options.

| Concept ID | French Term (`fr`) | Clinical Pattern | Design Implication for App & Hybrid Use | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `profile.visual_strength` | Force du traitement visuel | Visuospatial processing and visual short-term memory are relative strengths compared to auditory-verbal processing. | Pair spoken prompts with clear imagery, pictograms, and written words. | `Clinically Verified` | [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-ASHA`](sources.md#src-asha) |
| `profile.social_pragmatic_intent` | Appétence communicationnelle et force pragmatique | High social engagement and communicative intent despite expressive speech barriers. | Reward communicative attempts; avoid punitive error loops. | `Clinically Verified` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `profile.expressive_receptive_gap` | Décalage compréhension / expression | Receptive vocabulary and comprehension typically exceed expressive spoken output. | Build strong independent receptive tasks while offering AAC/hybrid bridges for expression. | `Clinically Verified` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-ASHA`](sources.md#src-asha) |
| `profile.verbal_stm_bottleneck` | Limite de la mémoire verbale à court terme | Auditory-verbal sequential memory and phonological loop are key bottlenecks. | Keep spoken instructions concise, allow replay, and anchor sequences visually. | `Clinically Verified` | [`SRC-ASHA`](sources.md#src-asha), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `profile.morphosyntax_vulnerability` | Fragilité morphosyntaxique persistante | Closed-class morphemes (articles, pronouns, prepositions, verb inflections) lag behind lexical growth. | Target grammar explicitly with visual/orthographic pairing rather than relying only on passive exposure. | `Clinically Verified` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `profile.oromotor_and_hearing_factors` | Hypotonie oro-faciale et vulnérabilité auditive | Orofacial hypotonia affects articulation/intelligibility; frequent conductive hearing issues (otitis media) degrade auditory input. | Ensure clear, paced audio, visual redundancy, and keep articulatory production in hybrid/clinician-guided scope. | `Clinically Verified` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `profile.executive_attention_profile` | Profil attentionnel et exécutif | Relative to mental age, pronounced difficulties in cognitive shifting, auditory sustained attention, and visual selective attention alongside relatively preserved visual sustained attention and less impaired inhibition (`icf.body_functions_structures`; distinct from `profile.verbal_stm_bottleneck`). | Keep task rules and layout predictable during acquisition, reduce simultaneous visual distractors, and avoid rapid set-shifting or long auditory-only monitoring. | `Clinically Verified` | [`SRC-TUNGATE-2021`](sources.md#src-tungate-2021), [`SRC-COSTANZO-2013`](sources.md#src-costanzo-2013) |
| `profile.avoidance_mastery_motivation` | Motivation de maîtrise et vulnérabilité à l'évitement | Lower persistence on challenging or novel items, risk of task avoidance / learned helplessness, and over-reliance on social strategies to deflect difficulty or solicit adult rescue (`icf.personal_factors`; counterbalance to `profile.social_pragmatic_intent`). | Prefer right-sized challenge, short bounded sets, non-punitive step-down fallback on repeated errors, and warm feedback focused on attempting the target. | `Clinically Verified` | [`SRC-WISHART-1993`](sources.md#src-wishart-1993), [`SRC-FIDLER-2006`](sources.md#src-fidler-2006), [`SRC-GILMORE-2009`](sources.md#src-gilmore-2009) |

---

## 5. Multimodal & AAC Support Modalities (`modality.*`)

Modalities are orthogonal to clinical pillars: an exercise trains a *pillar* using one or more *support modalities* to scaffold comprehension and reduce working-memory load.

| Concept ID | French Term (`fr`) | Description & Role | Independent vs. Hybrid | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `modality.spoken_audio` | Audio parlé (modèle oral) | Clear, paced French spoken prompt with on-demand replay. | Both | `Draft` | [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `modality.aac_pictogram` | Pictogramme / symbole CAA | Standardized or clear graphic symbols supporting word/concept meaning and expressive choice boards. | Both | `Clinically Verified` | [`SRC-ASHA`](sources.md#src-asha), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `modality.orthographic_print` | Support écrit (mot / phrase) | Written French words/phrases paired with audio and images to leverage visual reading pathways for vocabulary and grammar. | Both | `Clinically Verified` | [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `modality.sign_supported_speech` | Communication signée (*Makaton* / *Français Signé*) | Key-word signing paired with spoken words (visual video/illustration cue in-app, or live partner signing in hybrid mode). | Both (display in-app; live modeling in hybrid) | `Clinically Verified` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-ASHA`](sources.md#src-asha) |
| `modality.tactile_kinesthetic_cue` | Indiçage tactile / gestuel phonétique | Physical placement cues or phonetic gestures (e.g., *Borel-Maisonny* / PROMPT-style partner cues) supporting articulatory placement. | Primarily `hybrid_partner_assisted` (visual gesture demo in-app; physical cue by partner) | `Draft` | [`SRC-ASHA`](sources.md#src-asha) |

---

## 6. Clinical Pillars (`pillar.*`) — Ordered by Ease of Independent Practice

Pillars are ordered from **easiest to implement and verify independently on-device (1)** to **most reliant on hybrid human interaction (6)**.

| Order | Concept ID | French Term (`fr`) | ICF Dimension(s) | Independent App-Verifiable Scope | Hybrid Partner-Assisted Scope | Key Modalities | Status | Source |
| :---: | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | `pillar.lexicon` | Lexique (réceptif et expressif) | `icf.activities_participation`, `icf.body_functions_structures` | Receptive picture/pictogram/word selection, semantic categorization, auditory-visual matching. | Expressive naming, communicative word use in daily routines, partner expansion. | `aac_pictogram`, `spoken_audio`, `orthographic_print`, `sign_supported_speech` | `Clinically Verified` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| 2 | `pillar.verbal_working_memory` | Mémoire verbale à court terme et mémoire de travail | `icf.body_functions_structures` | Visual-supported span tasks: tapping sequences of pictured/written items after paced spoken prompts, incremental span length. | Partner-paced repetition and real-world multi-step instruction follow-through. | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `Clinically Verified` | [`SRC-ASHA`](sources.md#src-asha), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| 3 | `pillar.metaphonology_literacy` | Conscience phonologique et entrée dans l'écrit | `icf.activities_participation`, `icf.body_functions_structures` | Syllable counting/tapping, rhyme matching, initial/final phoneme identification, grapheme–phoneme and sight-word matching. | Guided oral blending, reading aloud, and shared book reading. | `orthographic_print`, `spoken_audio`, `aac_pictogram` | `Clinically Verified` | [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-ASHA`](sources.md#src-asha) |
| 4 | `pillar.morphosyntax` | Morphosyntaxe | `icf.activities_participation`, `icf.body_functions_structures` | Receptive sentence-to-scene matching (singular/plural, prepositions, pronouns, tense), drag/tap clause and word-tile construction with written support. | Expressive spoken sentence production, conversational recasting, and MLU expansion. | `orthographic_print`, `aac_pictogram`, `spoken_audio` | `Clinically Verified` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| 5 | `pillar.phonology_intelligibility` | Phonologie et intelligibilité de la parole | `icf.body_functions_structures`, `icf.activities_participation` | Auditory discrimination (minimal pairs, same/different sound detection, phonological pattern recognition). | Speech sound production, phonetic placement, oral-motor tone work, intelligibility coaching (*future microphone features gated by STRIDE*). | `spoken_audio`, `orthographic_print`, `tactile_kinesthetic_cue` | `Clinically Verified` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-ASHA`](sources.md#src-asha) |
| 6 | `pillar.pragmatics_participation` | Pragmatique et participation fonctionnelle | `icf.activities_participation`, `icf.environmental_factors` | Receptive social-scenario choices (greetings, requesting, turn-taking rules, emotion/intent recognition). | Live conversational turn-taking, AAC use in real environments, communication-partner training. | `aac_pictogram`, `sign_supported_speech`, `spoken_audio` | `Clinically Verified` | [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen), [`SRC-ICF`](sources.md#src-icf) |

---

## 7. Seeded Interaction Primitives (`primitive.*`)

Interaction primitives bridge clinical targets to accessible Jetpack Compose patterns (`>= 48.dp` touch targets, TalkBack semantics, phone/tablet adaptive layouts).

| Concept ID | French Term (`fr`) | Interaction Tier | Description | Typical Pillars | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `primitive.receptive_choice` | Sélection réceptive | `independent_app_verifiable` | Audio/visual prompt followed by selecting 1 of N large visual/written cards. | `lexicon`, `morphosyntax`, `phonology_intelligibility`, `pragmatics_participation` | `Draft` |
| `primitive.sequence_ordering` | Mise en ordre séquentielle | `independent_app_verifiable` | Ordering pictured/written tiles (syllables, words in a sentence, recalled items). | `verbal_working_memory`, `morphosyntax`, `metaphonology_literacy` | `Draft` |
| `primitive.auditory_discrimination` | Discrimination auditive | `independent_app_verifiable` | Comparing two spoken stimuli (e.g., minimal pairs) and tapping match/mismatch or target picture. | `phonology_intelligibility`, `metaphonology_literacy` | `Draft` |
| `primitive.partner_prompt_recast` | Étayage et reformulation par le partenaire | `hybrid_partner_assisted` | Displays target visual/written card + concise guidance for a parent/clinician to model, wait (expectant pause), and log qualitative observation. | `lexicon`, `morphosyntax`, `phonology_intelligibility`, `pragmatics_participation` | `Draft` |

---

## 8. Seeded Therapeutic Targets (`target.*`)

| Concept ID | French Term (`fr`) | Pillar | Interaction Tier & Primitive | Modalities | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `target.lexical_matching` | Appariement lexical (image et mot) | `pillar.lexicon` | `independent_app_verifiable` (`primitive.receptive_choice`) | `aac_pictogram`, `orthographic_print`, `spoken_audio` | `Clinically Verified` | [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `target.receptive_word_selection` | Sélection réceptive de mots | `pillar.lexicon` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `Clinically Verified` | [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `target.vwm_visual_anchored_span` | Empan sériel avec ancrage visuel | `pillar.verbal_working_memory` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `Draft` | [`SRC-BADDELEY-2007`](sources.md#src-baddeley-2007), [`SRC-LANFRANCHI-2004`](sources.md#src-lanfranchi-2004), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `target.receptive_attribute_identification` | Identification réceptive par indices descriptifs (*Qui est-ce ?*) | `pillar.morphosyntax` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `orthographic_print`, `aac_pictogram` | `Clinically Verified` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `target.expressive_attribute_description` | Description expressive par tuiles (*Qui est-ce ?*) | `pillar.morphosyntax` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `orthographic_print`, `aac_pictogram`, `spoken_audio` | `Clinically Verified` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `target.expressive_voice_description` | Description expressive à la voix — prototype (*Qui est-ce ?*) | `pillar.morphosyntax` | `future_sensor_gated` (capture vocale + vérification d'unicité; voir [`voice-recognition-stride.md`](../security/voice-recognition-stride.md)) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `Draft` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |

> Planned, unimplemented exercise ideas (`Draft`) live in [`target-catalog.md`](target-catalog.md) and are promoted here (and into `TargetId`) only when built.

---

## 9. Exercise Design & Lasting Learning (`design.*`)

General evidence-based design principles governing **how** exercises are structured for lasting retention, transfer, and healthy engagement (orthogonal to *what* clinical pillar is trained). Down-syndrome-specific calibrations live in [Section 10 (`calibration.ds_*`)](#10-down-syndrome-trisomie-21-calibrations-calibrationds_).

### 9.1 Learning Phase Progression (`design.phase_*`)

Conditions that maximize immediate **performance** differ from conditions that build durable **learning** ([`SRC-SODERSTROM-2015`](sources.md#src-soderstrom-2015), [`SRC-MAAS-2008`](sources.md#src-maas-2008)). Apply design principles along a sliding scale across three phases:

```mermaid
flowchart LR
    Acq["design.phase_acquisition\nHigh support · Clear model · Frequent feedback"] --> Cons["design.phase_consolidation\nSpaced retrieval · Variability · Faded cues"]
    Cons --> Gen["design.phase_generalization\nNovel contexts · Daily routines · Partner transfer"]
```

| Concept ID | French Term (`fr`) | Goal & Design Rules | Status | Source |
| :--- | :--- | :--- | :--- | :--- |
| `design.phase_acquisition` | Phase d'acquisition | Introduce a new target clearly: high scaffolding, errorless or low-frustration entry, predictable/blocked trials, and frequent immediate informative feedback. | `Clinically Verified` | [`SRC-MAAS-2008`](sources.md#src-maas-2008), [`SRC-WOOD-1976`](sources.md#src-wood-1976) |
| `design.phase_consolidation` | Phase de consolidation | Stabilize durable memory beyond immediate performance: introduce spaced active retrieval, mixed/variable stimuli, and gradually faded cues and feedback. | `Clinically Verified` | [`SRC-SODERSTROM-2015`](sources.md#src-soderstrom-2015), [`SRC-MAAS-2008`](sources.md#src-maas-2008) |
| `design.phase_generalization` | Phase de généralisation | Transfer the skill outside the initial drill: novel exemplars/distractors, varied contexts, and optional caregiver-assisted daily routine prompts. | `Clinically Verified` | [`SRC-SODERSTROM-2015`](sources.md#src-soderstrom-2015), [`SRC-DUFFY-1994`](sources.md#src-duffy-1994), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011) |

### 9.2 Core Design Principles (`design.*`)

| Concept ID | French Term (`fr`) | Definition & Actionable Rule | Primary Phase(s) | Anti-Pattern to Avoid | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `design.spaced_retrieval` | Récupération espacée | Prompt active recall/selection of items across spaced intervals (within and across sessions) rather than passive restudy or immediate back-to-back repetition. | `consolidation`, `generalization` | Passive tap-through exposure only, or drilling one item repeatedly until short-term fluency is mistaken for mastery. | `Clinically Verified` | [`SRC-LEONARD-2019`](sources.md#src-leonard-2019), [`SRC-BOUNDY-2025`](sources.md#src-boundy-2025), [`SRC-SODERSTROM-2015`](sources.md#src-soderstrom-2015) |
| `design.variability_interleaving` | Pratique variable et entrelacée | Vary surface features (illustrations, phrasing, distractors, voices) and interleave targets once initial accuracy is established so learners build flexible schemas. | `consolidation`, `generalization` | Permanent identical-stimulus drills where the child memorizes card position or one picture instead of the concept. | `Clinically Verified` | [`SRC-MAAS-2008`](sources.md#src-maas-2008), [`SRC-SODERSTROM-2015`](sources.md#src-soderstrom-2015) |
| `design.scaffolding_fading` | Étayage progressif et estompage | Provide calibrated support early (models, visual cues, errorless entry) to protect confidence and accuracy, then systematically fade cues as competence rises. | `acquisition` → `consolidation` | Leaving full scaffolding active permanently (creates prompt dependency and limits transfer) or removing all cues before readiness. | `Clinically Verified` | [`SRC-WOOD-1976`](sources.md#src-wood-1976), [`SRC-DUFFY-1994`](sources.md#src-duffy-1994) |
| `design.informative_feedback` | Rétroaction informative et estompée | Distinguish **Knowledge of Results (KR)** (*correct/try again*) from **Knowledge of Performance (KP)** (*what cue/attribute to notice*). Give frequent, immediate, non-punitive feedback in acquisition; gradually fade or delay feedback as accuracy stabilizes to foster self-monitoring. | All (scaled) | Punitive buzzers/loss states, generic praise divorced from the target, or withholding all feedback from beginners. | `Clinically Verified` | [`SRC-MAAS-2008`](sources.md#src-maas-2008) |
| `design.intrinsic_motivation` | Motivation intrinsèque (autodétermination) | Support Self-Determination Theory needs: **autonomy** (small meaningful choices like theme/set), **competence** (right-sized challenge, personal progress markers), and **relatedness** (warm tone, narrative context, or shared play). | All | *Pointsification* (coins/badges/streaks driving clicking over learning), competitive leaderboards, or controlling reward gates. | `Clinically Verified` | [`SRC-RYAN-2020`](sources.md#src-ryan-2020), [`SRC-SAILER-2020`](sources.md#src-sailer-2020) |
| `design.active_dosage` | Dosage actif et fréquence | Track and design around distinct intensity components: **active response trials** per session, **session duration**, **frequency** (prefer short, frequent practice over rare marathons), and **cumulative dose**. Do not hardcode unverified clinical thresholds. | All | Measuring success by passive screen time or marathon sessions that trigger fatigue. | `Clinically Verified` | [`SRC-WARREN-2007`](sources.md#src-warren-2007) |
| `design.transfer_co_engagement` | Transfert écologique et co-engagement du proche | Pair independent in-app practice with novel contexts and concise, optional `interaction.hybrid_partner_assisted` carryover prompts for caregivers during everyday routines. | `generalization` | Treating in-app completion as real-world communicative mastery with zero transfer bridge. | `Clinically Verified` | [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011), [`SRC-DUFFY-1994`](sources.md#src-duffy-1994), [`SRC-MAAS-2008`](sources.md#src-maas-2008) |

### 9.3 Exercise Design Anti-Patterns (Quick Review Checklist)

Before implementing or approving an exercise in `domain/` or `ui/`, flag any of the following:
- **Short-term fluency trap:** Advancing immediately after consecutive identical trials without spaced/varied re-checking (`design.spaced_retrieval`, `design.variability_interleaving`).
- **Permanent crutch:** Keeping maximum cues/errorless constraints active after mastery (`design.scaffolding_fading`).
- **Punitive or uninformative feedback:** Red X/failure loops or generic confetti that hides the learning cue (`design.informative_feedback`).
- **Extrinsic reward trap / social comparison:** Leaderboards, losing streaks, or token economies replacing autonomy and competence (`design.intrinsic_motivation`).
- **Passive dosage:** Screens that maximize time-on-app instead of short, frequent, active response opportunities (`design.active_dosage`).

### 9.4 Minimum Exercise Metadata Contract (`CQ-PROG-03`)

Every future exercise specification introduced in `domain/` should explicitly map to:
- **Clinical grounding:** `pillarId`, `targetId`, `icfDimension`, `sourceRef`, `verificationStatus`
- **Delivery & accessibility:** `interactionTier`, `primitiveId`, `modalityIds`
- **Design & learning intent:** `learningPhase` (`design.phase_*`), `designPrincipleIds` (`design.*`), `calibrationIds` (`calibration.ds_*`, when calibrated for pediatric Down syndrome), and optional `generalizationPromptId` (when paired with `interaction.hybrid_partner_assisted`)

---

## 10. Down Syndrome (*Trisomie 21*) Calibrations (`calibration.ds_*`)

Population-specific calibrations layered on top of general `design.*` principles (Section 9) and existing `profile.*` / `icf.*` anchors (Sections 3–4). They do **not** duplicate Iteration 1 definitions or invent hardcoded numeric cutoffs.

### 10.1 Calibration Matrix

| Concept ID | French Term (`fr`) | Calibrates (`design.*`) | Anchor(s) (`profile.*` / `icf.*`) | Actionable Calibration Rule | Guardrail / Anti-Pattern | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `calibration.ds_paced_spaced_retrieval` | Récupération espacée cadencée et soutenue | `design.spaced_retrieval` | `profile.verbal_stm_bottleneck`, `profile.avoidance_mastery_motivation` | Start with brief, visually anchored retrieval lags (same-session re-checks before cross-session gaps) and allow replay before scoring. Expand intervals only after stable, low-stress accuracy. | Auditory-only recall or sudden long-lag failure that provokes frustration, task avoidance, or learned helplessness. | `Clinically Verified` | [`SRC-BOUNDY-2025`](sources.md#src-boundy-2025), [`SRC-BADDELEY-2007`](sources.md#src-baddeley-2007), [`SRC-WISHART-1993`](sources.md#src-wishart-1993), [`SRC-GILMORE-2009`](sources.md#src-gilmore-2009) |
| `calibration.ds_graduated_variability` | Variabilité graduée et entrelacement progressif | `design.variability_interleaving` | `profile.verbal_stm_bottleneck`, `profile.executive_attention_profile`, `profile.avoidance_mastery_motivation` | Keep the task **rule and UI format** predictable during acquisition; vary surface exemplars/distractors first, then gradually interleave familiar and emerging targets to limit cognitive-shifting load. | Unexpected rule switching or high-novelty interleaving before baseline mastery, triggering refusal or avoidance. | `Clinically Verified` | [`SRC-TUNGATE-2021`](sources.md#src-tungate-2021), [`SRC-WISHART-1993`](sources.md#src-wishart-1993), [`SRC-FIDLER-2006`](sources.md#src-fidler-2006), [`SRC-DUFFY-1994`](sources.md#src-duffy-1994) |
| `calibration.ds_visual_orthographic_scaffolding` | Étayage visuel et orthographique à estompage ciblé | `design.scaffolding_fading` | `profile.visual_strength`, `profile.morphosyntax_vulnerability`, `profile.oromotor_and_hearing_factors` | Anchor transient speech with persistent visual modalities (`aac_pictogram`, `orthographic_print`, `sign_supported_speech`). Fade **instructional prompts** (errorless lock, foil simplification, auto-model) as readiness grows. | Leaving errorless constraints on forever, or stripping written/visual cues as if they were temporary crutches rather than language/access supports. | `Clinically Verified` | [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-MENGONI-2013`](sources.md#src-mengoni-2013), [`SRC-BADDELEY-2007`](sources.md#src-baddeley-2007), [`SRC-LAWS-2014`](sources.md#src-laws-2014) |
| `calibration.ds_clear_audio_visual_feedback` | Rétroaction audiovisuelle claire et redondante | `design.informative_feedback` | `profile.oromotor_and_hearing_factors`, `profile.visual_strength`, `profile.verbal_stm_bottleneck` | Pair concise, calm visual feedback with clearly articulated, paced spoken KR/KP and on-demand replay — never audio-only feedback — to absorb fluctuating conductive hearing (high OME risk) and short auditory retention. | Relying on subtle spoken corrections, background sound effects over speech, or harsh error cues that heighten avoidance. | `Clinically Verified` | [`SRC-AAP-BULL-2022`](sources.md#src-aap-bull-2022), [`SRC-LAWS-2014`](sources.md#src-laws-2014), [`SRC-BADDELEY-2007`](sources.md#src-baddeley-2007), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `calibration.ds_short_predictable_dosage` | Dosage court, prévisible et borné visuellement | `design.active_dosage` | `profile.verbal_stm_bottleneck`, `profile.executive_attention_profile`, `icf.personal_factors` | Structure practice as brief, repeatable micro-sets with an explicit visual beginning, progress trail, and calm ending; make set length caregiver/clinician-configurable rather than enforcing unverified fixed minute or trial cutoffs. | Open-ended or marathon sessions that exhaust auditory sustained attention and invite end-of-session withdrawal. | `Clinically Verified` | [`SRC-COSTANZO-2013`](sources.md#src-costanzo-2013), [`SRC-TUNGATE-2021`](sources.md#src-tungate-2021), [`SRC-WARREN-2007`](sources.md#src-warren-2007) |
| `calibration.ds_sensory_cognitive_pacing` | Rythme sensoriel et charge visuelle apaisés | `design.active_dosage`, `design.scaffolding_fading` | `profile.visual_strength`, `profile.oromotor_and_hearing_factors`, `profile.executive_attention_profile` | Reduce visual clutter (few simultaneous high-contrast choices, stable layout), omit competing background music during verbal prompts, and use learner-paced controls (replay button, no forced countdown timers or rapid auto-advance). | Busy decorative animations, crowded grids that tax visual selective attention, or timers that outrun auditory processing speed. | `Clinically Verified` | [`SRC-COSTANZO-2013`](sources.md#src-costanzo-2013), [`SRC-AAP-BULL-2022`](sources.md#src-aap-bull-2022), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `calibration.ds_social_competence_motivation` | Motivation sociale et préservation du sentiment de compétence | `design.intrinsic_motivation` | `profile.social_pragmatic_intent`, `profile.expressive_receptive_gap`, `profile.avoidance_mastery_motivation` | Channel social-pragmatic strengths through warm, responsive, non-judgmental cues, relatable characters/themes, and small autonomous choices — while gently keeping focus on the target attempt to build mastery persistence. | Reinforcing social charm/off-task diversion as a way to bypass hard items, or designing prompts that invite constant adult rescue. | `Clinically Verified` | [`SRC-FIDLER-2006`](sources.md#src-fidler-2006), [`SRC-WISHART-1993`](sources.md#src-wishart-1993), [`SRC-GILMORE-2009`](sources.md#src-gilmore-2009), [`SRC-RYAN-2020`](sources.md#src-ryan-2020) |
| `calibration.ds_partner_generalization_bridge` | Pont de généralisation co-engagé avec le proche | `design.transfer_co_engagement` | `profile.social_pragmatic_intent`, `profile.expressive_receptive_gap`, `profile.oromotor_and_hearing_factors` | Follow independent receptive mastery with concise, optional `interaction.hybrid_partner_assisted` routine prompts for caregivers (expectant pause, simplified model, conversational recasting, and key-word signing/AAC pairings). See [`carryover-prompts.md`](carryover-prompts.md) for `Draft` target-linked `prompt.*` specs. | Assuming touch-screen selection alone generalizes to spoken/signed expression, or overloading parents with scripted clinician-only drills. | `Clinically Verified` | [`SRC-KAISER-2013`](sources.md#src-kaiser-2013), [`SRC-WRIGHT-2013`](sources.md#src-wright-2013), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |

### 10.2 Implementation Boundaries for AI Agents & Engineers

- **Fade prompts, keep accommodations:** Systematically fade *instructional scaffolds* (`calibration.ds_visual_orthographic_scaffolding`), such as errorless choice locks or automatic modeling, once mastery stabilizes. Never strip *accessibility/sensory accommodations* (clear paced audio, replay, print/pictogram option, low clutter, no background noise) unless a clinician intentionally configures a specific target condition.
- **No invented thresholds:** Numeric parameters (exact spacing intervals, trial counts, set duration, accuracy gates for fading) must remain **configurable or clinician-guided** until backed by target-specific evidence — never hardcode arbitrary constants as clinical rules.
- **Avoidance-aware fallback (not punishment):** When repeated errors or inactivity occur, step down *temporarily* to a higher-support cue or familiar anchor item rather than locking progress, displaying red failure states, or letting the child practice guessing.

### 10.3 Per-Phase Scaffolding Defaults (`Draft`)

Engineering defaults implementing §9.1 and §10.2, **to be validated by a qualified *orthophoniste***. The sources support fading scaffolds as competence rises; they do not prescribe this per-phase mapping.

| Scaffold | `design.phase_acquisition` | `design.phase_consolidation` | `design.phase_generalization` |
| :--- | :--- | :--- | :--- |
| Starter model (expressive *Qui est-ce ?*) | Shown on arrival | On request | On request |
| Temporary step-down after repeated errors | On | On | On |
| Errorless elimination of wrong choices | On | On | On |
| Accessibility and sensory accommodations | On | On | On |

Serial recall (`target.vwm_visual_anchored_span`) tags its two-item rounds without a distractor as acquisition and the others as consolidation. Its 2 to 3 item ladder is a `Draft` engineering preset, not a clinical threshold; word length is not controlled. So is the 1 s of silence the screen leaves around each spoken word. The exercise needs a French voice and does not open without one. Its feedback (the position to listen for, or the order once found) is shown, spoken and replayable (`calibration.ds_clear_audio_visual_feedback`). Evidence shows small proximal gains and limited transfer ([`SRC-DANIELSSON-2015`](target-catalog.md#src-danielsson-2015)), so present it as memory practice paired with its caregiver card, not as a general cognitive treatment.

No prompt fading applies yet. A session may override the phase; otherwise each round's tagged `learningPhase` decides.

### 10.4 Lexicon Selection Feedback (`Draft`)

Engineering wording implementing `design.informative_feedback` and `calibration.ds_clear_audio_visual_feedback` in `pillar.lexicon`, **to be validated by a qualified *orthophoniste***. The sources support informative, redundant audiovisual feedback; they do not prescribe this sentence.

- A miss names the picked word and the word to find ("Ça, c’est : savon. Cherche : serviette."), on screen and aloud, with replay.
- So the target appears in writing after the first miss, including on audio-only rounds.
- The same detail applies in every phase: a miss shows accuracy is not yet stable, so nothing fades.
