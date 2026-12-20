# Core Domain Concepts & Taxonomy

This document is the canonical conceptual map for OrthophonApp (`Draft` and `Clinically Verified` concepts). Every concept has an immutable ID, a canonical **French (`fr`)** term, and explicit links to WHO ICF (*CIF*), interaction autonomy tiers, multimodal supports, and evidence sources in [`sources.md`](sources.md).

---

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
| `target.receptive_attribute_identification` | Identification réceptive par indices descriptifs (*Qui est-ce ?*) | `pillar.morphosyntax` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `orthographic_print`, `aac_pictogram` | `Clinically Verified` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `target.expressive_attribute_description` | Description expressive par tuiles (*Qui est-ce ?*) | `pillar.morphosyntax` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `orthographic_print`, `aac_pictogram`, `spoken_audio` | `Clinically Verified` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `target.expressive_voice_description` | Description expressive à la voix — prototype (*Qui est-ce ?*) | `pillar.morphosyntax` | `future_sensor_gated` (capture vocale + vérification d'unicité; voir [`voice-recognition-stride.md`](../security/voice-recognition-stride.md)) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `Draft` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
