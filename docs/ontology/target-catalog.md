# Target Catalog (`target.*`)

Every therapeutic target, built or planned, with its status. Rows draw on the concepts defined in [`concepts.md`](concepts.md), which itself holds no target: [interaction tiers](concepts.md#2-interaction--autonomy-tiers-interaction), [ICF dimensions](concepts.md#3-who-icf-cif-dimensions-icf), [modalities](concepts.md#5-multimodal--aac-support-modalities-modality), [pillars](concepts.md#6-clinical-pillars-pillar--ordered-by-ease-of-independent-practice), [primitives](concepts.md#7-seeded-interaction-primitives-primitive), [design principles](concepts.md#9-exercise-design--lasting-learning-design) and [Down syndrome calibrations](concepts.md#10-down-syndrome-trisomie-21-calibrations-calibrationds_).

| Column | Values |
| :--- | :--- |
| **Implementation** | `Implemented` (in `TargetId`, playable) · `Prototype` (in `TargetId`, experimental) · `Planned` (not in code) |
| **Status** | Clinical verification, as defined in [`README.md`](README.md#3-clinical-verification-status): `Draft` · `Clinically Verified` |

> [!IMPORTANT]
> **Lifecycle**
> - A target keeps its row here for its whole life; building it changes **Implementation**, not the file it lives in.
> - `Planned` entries are roadmap specifications: their clinical *constructs* are backed by literature below, but their task designs, French stimuli and difficulty steps have **not** been reviewed by a qualified *orthophoniste* or playtested. Their IDs are not locked and may be merged, split or dropped.
> - **When building a target:** set it to `Implemented`, add it to `TargetId` in `ClinicalMetadata.kt`, and promote its supporting reference(s) into [`sources.md`](sources.md). **Status** changes only after clinical review.

---

## 1. `pillar.lexicon`

| Concept ID | French Term (`fr`) | ICF Dimension(s) | Interaction Tier & Primitive | Modalities | Prerequisite(s) | Scope & Rationale | Implementation | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `target.lexical_matching` | Appariement lexical (image et mot) | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `aac_pictogram`, `orthographic_print`, `spoken_audio` | — | Match an identical picture and written word, with the spoken word. | `Implemented` | `Clinically Verified` | [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `target.receptive_word_selection` | Sélection réceptive de mots | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | — | Select the picture or written word for a spoken word or a picture. | `Implemented` | `Clinically Verified` | [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |

### Selection Feedback (`Draft`)

Engineering wording implementing `design.informative_feedback` and `calibration.ds_clear_audio_visual_feedback` in `pillar.lexicon`, **to be validated by a qualified *orthophoniste***. The sources support informative, redundant audiovisual feedback; they do not prescribe this sentence.

- A miss names the picked word and the word to find ("Ça, c’est : savon. Cherche : serviette."), on screen and aloud, with replay.
- So the target appears in writing after the first miss, including on audio-only rounds.
- The same detail applies in every phase: a miss shows accuracy is not yet stable, so nothing fades.

---

## 2. `pillar.verbal_working_memory` — Hierarchy

Ordered from low-control visual-anchored short-term retention to strategy-scaffolded rehearsal, active working-memory manipulation, functional multi-step comprehension, and caregiver carryover.

```mermaid
flowchart LR
    Span["vwm_visual_anchored_span"] --> Rehearsal["vwm_rehearsal_strategy_scaffold"]
    Rehearsal --> Backward["vwm_backward_serial_ordering"]
    Span --> Updating["vwm_selective_updating"]
    Span --> Multi["vwm_multistep_instruction_following"]
    Multi --> Partner["vwm_partner_daily_instructions"]
```

| Concept ID | French Term (`fr`) | ICF Dimension(s) | Interaction Tier & Primitive | Modalities | Prerequisite(s) | Scope & Rationale | Implementation | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `target.vwm_visual_anchored_span` | Empan sériel avec ancrage visuel | `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | — | Recall a short spoken and pictured word sequence by tapping the cards in order. | `Implemented` | `Draft` | [`SRC-BADDELEY-2007`](sources.md#src-baddeley-2007), [`SRC-LANFRANCHI-2004`](sources.md#src-lanfranchi-2004), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `target.vwm_rehearsal_strategy_scaffold` | Répétition cumulée étayée (stratégie de récapitulation) | `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.vwm_visual_anchored_span` | Explicitly cues cumulative verbal rehearsal (visual grouping and highlighted paced replay) before ordered selection; aligns with mixed strategy-based training evidence. | `Planned` | `Draft` | [`SRC-BROADLEY-1993`](#src-broadley-1993), [`SRC-COMBLAIN-1994`](#src-comblain-1994), [`SRC-CONNERS-2008`](#src-conners-2008), [`SRC-DANIELSSON-2015`](#src-danielsson-2015) |
| `target.vwm_backward_serial_ordering` | Rappel sériel inversé (manipulation active) | `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.vwm_rehearsal_strategy_scaffold` | High-control active working memory: reorder a short visually anchored spoken sequence in reverse order (distinct control demand from passive forward recall). | `Planned` | `Draft` | [`SRC-LANFRANCHI-2004`](sources.md#src-lanfranchi-2004), [`SRC-TUNGATE-2021`](sources.md#src-tungate-2021) |
| `target.vwm_selective_updating` | Mise à jour sélective en mémoire de travail | `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.vwm_visual_anchored_span` | Active updating/filtering: retain a target category or most-recent item(s) across a brief paced audio-visual stream and select matching card(s), keeping distractors visually calm. | `Planned` | `Draft` | [`SRC-LANFRANCHI-2004`](sources.md#src-lanfranchi-2004), [`SRC-COSTANZO-2013`](sources.md#src-costanzo-2013), [`SRC-TUNGATE-2021`](sources.md#src-tungate-2021) |
| `target.vwm_multistep_instruction_following` | Compréhension de consignes à plusieurs étapes | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.vwm_visual_anchored_span` | Functional language bridge: follow chained visual-action prompts combining 2+ Information-Carrying Words (ICW) in sequence. | `Planned` | `Draft` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-GATHERCOLE-2008`](sources.md#src-gathercole-2008), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) |
| `target.vwm_partner_daily_instructions` | Consignes séquentielles au quotidien (partenaire) | `icf.activities_participation`, `icf.environmental_factors` | `hybrid_partner_assisted` (`primitive.partner_prompt_recast`) | `spoken_audio`, `aac_pictogram`, `sign_supported_speech` | `target.vwm_multistep_instruction_following` | Ecological transfer bridge: caregiver gives concise, visually supported multi-step requests during daily routines with expectant pause and gentle chunking. | `Planned` | `Draft` | [`SRC-GATHERCOLE-2008`](sources.md#src-gathercole-2008), [`SRC-PULINA-2015`](#src-pulina-2015), [`SRC-CONNERS-2008`](#src-conners-2008), [`SRC-DANIELSSON-2015`](#src-danielsson-2015) |

> [!NOTE]
> **Evidence Boundary (`pillar.verbal_working_memory`):** Meta-analytic and controlled-trial evidence ([`SRC-DANIELSSON-2015`](#src-danielsson-2015), [`SRC-CONNERS-2008`](#src-conners-2008)) shows small proximal gains — strongest when integrating explicit strategies with mixed verbal + visuospatial supports (near-zero for isolated visuospatial drills) — and limited evidence for broad far transfer to everyday cognition or sentence memory. Keep span lengths clinician-/caregiver-configurable, avoid framing abstract span drills as general cognitive cures, and always pair them with functional comprehension and caregiver transfer targets.

### Serial Recall Engineering Presets (`Draft`)

Serial recall (`target.vwm_visual_anchored_span`) tags its two-item rounds without a distractor as acquisition and the others as consolidation. Its 2 to 3 item ladder is a `Draft` engineering preset, not a clinical threshold; word length is not controlled. So is the 1 s of silence the screen leaves around each spoken word. The exercise needs a French voice and does not open without one. Its feedback (the position to listen for, or the order once found) is shown, spoken and replayable (`calibration.ds_clear_audio_visual_feedback`). Evidence shows small proximal gains and limited transfer ([`SRC-DANIELSSON-2015`](#src-danielsson-2015)), so present it as memory practice paired with its caregiver card, not as a general cognitive treatment.

---

## 3. `pillar.metaphonology_literacy` — Hierarchy

Follows the cross-linguistic large-to-small grain-size progression suited to French (`syllables → onset–rime → phonemes`, [`SRC-ZIEGLER-2005`](#src-ziegler-2005)) alongside the parallel orthographic/sight-word comprehension track leveraging Down syndrome visual strengths (`target.lexical_matching` serves as the existing `pillar.lexicon` entry bridge).

```mermaid
flowchart LR
    Lex["lexical_matching"] --> Syl["literacy_syllable_segmentation"]
    Syl --> Rhyme["literacy_rhyme_detection"]
    Rhyme --> Phon["literacy_initial_final_phoneme_id"]
    Phon --> Gpm["literacy_grapheme_phoneme_mapping"]
    Gpm --> Blend["literacy_syllable_word_blending"]
    Lex --> Sight["literacy_sight_word_sentence_comprehension"]
    Blend --> Read["literacy_partner_shared_reading"]
    Sight --> Read
```

| Concept ID | French Term (`fr`) | ICF Dimension(s) | Interaction Tier & Primitive | Modalities | Prerequisite(s) | Scope & Rationale | Implementation | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `target.literacy_syllable_segmentation` | Segmentation et dénombrement syllabique | `icf.body_functions_structures`, `icf.activities_participation` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.lexical_matching` | Large-grain phonological awareness: select the visual beat/arc count matching a spoken French word paired with picture/print cues. | `Planned` | `Draft` | [`SRC-ZIEGLER-2005`](#src-ziegler-2005), [`SRC-LEMONS-2010`](#src-lemons-2010), [`SRC-ASHA`](sources.md#src-asha) |
| `target.literacy_rhyme_detection` | Détection et appariement de rimes | `icf.body_functions_structures`, `icf.activities_participation` | `independent_app_verifiable` (`primitive.auditory_discrimination`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.literacy_syllable_segmentation` | Onset–rime grain size: discriminate whether two pictured spoken French words share the same ending rime or match the rhyming pair. | `Planned` | `Draft` | [`SRC-ZIEGLER-2005`](#src-ziegler-2005), [`SRC-LEMONS-2010`](#src-lemons-2010), [`SRC-ASHA`](sources.md#src-asha) |
| `target.literacy_initial_final_phoneme_id` | Identification du phonème initial ou final | `icf.body_functions_structures`, `icf.activities_participation` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.literacy_rhyme_detection` | Small-grain phonemic awareness: select the pictured/written word starting (then ending) with a target spoken sound, anchored visually against auditory bottlenecks. | `Planned` | `Draft` | [`SRC-ZIEGLER-2005`](#src-ziegler-2005), [`SRC-LEMONS-2010`](#src-lemons-2010), [`SRC-HULME-2012`](#src-hulme-2012) |
| `target.literacy_grapheme_phoneme_mapping` | Correspondance graphème–phonème | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `orthographic_print`, `spoken_audio`, `aac_pictogram` | `target.literacy_initial_final_phoneme_id` | Select the letter/grapheme matching a paced spoken French sound (transparent single-letter correspondences before complex digraphs). | `Planned` | `Draft` | [`SRC-BURGOYNE-2012`](#src-burgoyne-2012), [`SRC-HULME-2012`](#src-hulme-2012), [`SRC-LEMONS-2010`](#src-lemons-2010) |
| `target.literacy_syllable_word_blending` | Fusion syllabique et phonémique (décodage) | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `orthographic_print`, `spoken_audio`, `aac_pictogram` | `target.literacy_grapheme_phoneme_mapping` | Order grapheme/syllable tiles to assemble regular French words from paced spoken/visual cues; bridges orthographic strength to analytic decoding. | `Planned` | `Draft` | [`SRC-BURGOYNE-2012`](#src-burgoyne-2012), [`SRC-NAESS-2012`](#src-naess-2012), [`SRC-ZIEGLER-2005`](#src-ziegler-2005) |
| `target.literacy_sight_word_sentence_comprehension` | Compréhension de mots écrits et courtes phrases | `icf.activities_participation` | `independent_app_verifiable` (`primitive.receptive_choice`) | `orthographic_print`, `aac_pictogram`, `spoken_audio` | `target.lexical_matching` | Parallel comprehension track: match high-frequency written words and short functional French sentences to the corresponding scene/picture. | `Planned` | `Draft` | [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-BURGOYNE-2012`](#src-burgoyne-2012), [`SRC-NAESS-2012`](#src-naess-2012) |
| `target.literacy_partner_shared_reading` | Lecture partagée et fusion orale accompagnée | `icf.activities_participation`, `icf.environmental_factors` | `hybrid_partner_assisted` (`primitive.partner_prompt_recast`) | `orthographic_print`, `spoken_audio`, `aac_pictogram` | `target.literacy_sight_word_sentence_comprehension`, `target.literacy_syllable_word_blending` | Caregiver-led shared book reading, guided oral blending, and dialogic comprehension prompts linking print to everyday communication. | `Planned` | `Draft` | [`SRC-BURGOYNE-2012`](#src-burgoyne-2012), [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011) |

---

## 4. `pillar.morphosyntax` — Hierarchy

Extends the *Qui est-ce ?* attribute targets to address persistent French closed-class morphology and syntactic complexity grounded in Romance-language Down syndrome evidence and *É.CO.S.SE.* receptive comprehension progression.

```mermaid
flowchart LR
    Word["receptive_word_selection"] --> Agree["morph_number_gender_agreement"]
    Word --> Prep["morph_spatial_prepositions"]
    Attr["receptive_attribute_identification"] --> Neg["morph_negation_comprehension"]
    Agree --> Pron["morph_pronoun_reference"]
    Agree --> Tense["morph_verb_tense_inflection"]
    Desc["expressive_attribute_description"] --> Clause["morph_clause_construction"]
    Prep --> Clause
    Pron --> Complex["morph_complex_syntax_comprehension"]
    Clause --> Complex
    Clause --> Recast["morph_partner_recast_expansion"]
```

| Concept ID | French Term (`fr`) | ICF Dimension(s) | Interaction Tier & Primitive | Modalities | Prerequisite(s) | Scope & Rationale | Implementation | Status | Source |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `target.receptive_attribute_identification` | Identification réceptive par indices descriptifs (*Qui est-ce ?*) | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `orthographic_print`, `aac_pictogram` | — | Find the *Qui est-ce ?* character from spoken and written clues. | `Implemented` | `Clinically Verified` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `target.expressive_attribute_description` | Description expressive par tuiles (*Qui est-ce ?*) | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `orthographic_print`, `aac_pictogram`, `spoken_audio` | — | Build a sentence from tiles that describes one *Qui est-ce ?* character. | `Implemented` | `Clinically Verified` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `target.expressive_voice_description` | Description expressive à la voix — prototype (*Qui est-ce ?*) | `icf.activities_participation`, `icf.body_functions_structures` | `future_sensor_gated` (capture vocale + vérification d'unicité; voir [`voice-recognition-stride.md`](../security/voice-recognition-stride.md)) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | — | Describe a *Qui est-ce ?* character aloud. | `Prototype` | `Draft` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `target.morph_number_gender_agreement` | Accords de nombre et de genre (déterminants et noms) | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `orthographic_print`, `aac_pictogram` | `target.receptive_word_selection` | Receptive contrast of singular/plural and masculine/feminine determiners and nouns (*le/la/les*, *un/une/des*) with minimal visual scene pairs and orthographic highlight. | `Planned` | `Draft` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-CASELLI-2008`](#src-caselli-2008), [`SRC-LECOCQ-1996`](#src-lecocq-1996), [`SRC-BUCKLEY`](sources.md#src-buckley) |
| `target.morph_spatial_prepositions` | Prépositions spatiales (compréhension en contexte) | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.receptive_word_selection` | Receptive selection of scenes contrasting closed-class spatial locatives (*sur, sous, dans, devant, derrière, entre*) with controlled ICW distractors. | `Planned` | `Draft` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-LECOCQ-1996`](#src-lecocq-1996), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `target.morph_negation_comprehension` | Compréhension de la négation | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `orthographic_print`, `aac_pictogram` | `target.receptive_attribute_identification` | Receptive distinction between affirmative and negated clauses (*ne… pas*, *sans*) preventing lexical keyword guessing. | `Planned` | `Draft` | [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-LECOCQ-1996`](#src-lecocq-1996), [`SRC-WITECY-2017`](#src-witecy-2017) |
| `target.morph_pronoun_reference` | Pronoms personnels et référence anaphorique | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `orthographic_print`, `aac_pictogram` | `target.morph_number_gender_agreement` | Receptive resolution of French subject and object clitic pronouns (*il/elle/ils/elles*, *le/la/les*, *lui/leur*) in pictured actions. | `Planned` | `Draft` | [`SRC-LAWS-2003`](#src-laws-2003), [`SRC-CASELLI-2008`](#src-caselli-2008), [`SRC-LECOCQ-1996`](#src-lecocq-1996), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `target.morph_verb_tense_inflection` | Morphologie verbale et repères temporels | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `orthographic_print`, `aac_pictogram` | `target.morph_number_gender_agreement` | Receptive discrimination of tense/aspect markers (present, *passé composé*, *futur proche*) paired with visual time anchors and written verb forms. | `Planned` | `Draft` | [`SRC-LAWS-2003`](#src-laws-2003), [`SRC-CASELLI-2008`](#src-caselli-2008), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `target.morph_clause_construction` | Construction de phrases simples par tuiles | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.sequence_ordering`) | `orthographic_print`, `aac_pictogram`, `spoken_audio` | `target.expressive_attribute_description`, `target.morph_spatial_prepositions` | Generalizes beyond *Qui est-ce ?* attributes: arrange Subject–Verb–Object / Locative / Determiner word+pictogram tiles to build grammatical French sentences with visual word-order scaffolding. | `Planned` | `Draft` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-DERBYSHIRE`](sources.md#src-derbyshire) |
| `target.morph_complex_syntax_comprehension` | Structures syntaxiques complexes (passives et relatives) | `icf.activities_participation`, `icf.body_functions_structures` | `independent_app_verifiable` (`primitive.receptive_choice`) | `spoken_audio`, `orthographic_print`, `aac_pictogram` | `target.morph_pronoun_reference`, `target.morph_clause_construction` | Receptive processing of non-canonical/embedded sentences (reversible passives, coordinated/relative clauses) heavily taxing verbal STM; always paired with written/visual anchors. | `Planned` | `Draft` | [`SRC-WITECY-2017`](#src-witecy-2017), [`SRC-LECOCQ-1996`](#src-lecocq-1996), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013) |
| `target.morph_partner_recast_expansion` | Reformulation et expansion morphosyntaxique (partenaire) | `icf.activities_participation`, `icf.environmental_factors` | `hybrid_partner_assisted` (`primitive.partner_prompt_recast`) | `spoken_audio`, `aac_pictogram`, `orthographic_print` | `target.morph_clause_construction` | Expressive transfer bridge: caregiver uses expectant pause, simplified grammatical modeling, and conversational recasting to expand utterance length (MLU) in shared play/routines. | `Planned` | `Draft` | [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011), [`SRC-KAISER-2013`](sources.md#src-kaiser-2013) |

---

## 5. Supporting References (Backlog-Only)

Core references shared with active concepts stay in [`sources.md`](sources.md). The entries below back planned targets above and should be promoted into [`sources.md`](sources.md) when the corresponding target is implemented.

### Verbal Working Memory (`pillar.verbal_working_memory`)

### `SRC-BROADLEY-1993`
- **Source:** Irene Broadley & John MacDonald (1993) — *Teaching short term memory skills to children with Down syndrome*. *Down Syndrome Research and Practice*, 1(2), 56–62 (DOI: `10.3104/reports.11`).
- **Role:** Foundational controlled study showing that explicit rehearsal and memory-strategy instruction can improve short-term memory task performance in children with Down syndrome.
- **Used by:** `target.vwm_rehearsal_strategy_scaffold`.

### `SRC-COMBLAIN-1994`
- **Source:** Annick Comblain (1994) — *Working memory in Down's syndrome: Training the rehearsal strategy*. *Down Syndrome Research and Practice*, 2(3), 123–126 (DOI: `10.3104/reports.42`).
- **Role:** Francophone intervention evidence evaluating overt cumulative rehearsal training to support phonological-loop retention in children with Down syndrome.
- **Used by:** `target.vwm_rehearsal_strategy_scaffold`.

### `SRC-CONNERS-2008`
- **Source:** Frances A. Conners, Celia J. Rosenquist, Lori Arnett, Melissa S. Moore, & Laura E. Hume (2008) — *Improving memory span in children with Down syndrome*. *Journal of Intellectual Disability Research*, 52(3), 244–255 (DOI: `10.1111/j.1365-2788.2007.01015.x`).
- **Role:** Home-based parent-implemented rehearsal training showing small proximal gains in digit span and phonological coding, without significant distal gains on sentence memory.
- **Used by:** `target.vwm_rehearsal_strategy_scaffold`, `target.vwm_partner_daily_instructions`.

### `SRC-DANIELSSON-2015`
- **Source:** Henrik Danielsson, Valentina Zottarel, Lisa Palmqvist, & Silvia Lanfranchi (2015) — *The effectiveness of working memory training with individuals with intellectual disabilities – a meta-analytic review*. *Frontiers in Psychology*, 6 (DOI: `10.3389/fpsyg.2015.01230`).
- **Role:** Meta-analytic boundary check: small overall effects, medium-sized only for mixed verbal + visuospatial approaches integrating explicit strategies (near-zero for isolated visuospatial drills), and limited broad far transfer.
- **Used by:** `target.vwm_rehearsal_strategy_scaffold`, `target.vwm_partner_daily_instructions`.

### `SRC-PULINA-2015`
- **Source:** Francesca Pulina, Barbara Carretti, Silvia Lanfranchi, & Irene C. Mammarella (2015) — *Improving spatial-simultaneous working memory in Down syndrome: effect of a training program led by parents instead of an expert*. *Frontiers in Psychology*, 6, 1265 (DOI: `10.3389/fpsyg.2015.01265`).
- **Role:** Supports parent-led home implementation of structured working-memory activities for children with Down syndrome.
- **Used by:** `target.vwm_partner_daily_instructions`.

### Metaphonology & Early Literacy (`pillar.metaphonology_literacy`)

### `SRC-ZIEGLER-2005`
- **Source:** Johannes C. Ziegler & Usha Goswami (2005) — *Reading acquisition, developmental dyslexia, and skilled reading across languages: A psycholinguistic grain size theory*. *Psychological Bulletin*, 131(1), 3–29 (DOI: `10.1037/0033-2909.131.1.3`).
- **Role:** Cross-linguistic framework establishing the large-to-small phonological grain-size progression (syllables → onset–rime → phonemes) relevant to French reading acquisition.
- **Used by:** `target.literacy_syllable_segmentation`, `target.literacy_rhyme_detection`, `target.literacy_initial_final_phoneme_id`, `target.literacy_syllable_word_blending`.

### `SRC-LEMONS-2010`
- **Source:** Christopher J. Lemons & Douglas Fuchs (2010) — *Phonological awareness of children with Down syndrome: Its role in learning to read and the effectiveness of related interventions*. *Research in Developmental Disabilities*, 31(2), 316–330 (DOI: `10.1016/j.ridd.2009.11.002`).
- **Role:** Landmark review showing that children with Down syndrome rely on phonological awareness when learning to read and benefit from structured phonics/PA instruction alongside sight-word reading.
- **Used by:** `target.literacy_syllable_segmentation`, `target.literacy_rhyme_detection`, `target.literacy_initial_final_phoneme_id`, `target.literacy_grapheme_phoneme_mapping`.

### `SRC-BURGOYNE-2012`
- **Source:** Kelly Burgoyne, Fiona J. Duff, Paula J. Clarke, Sue Buckley, Margaret J. Snowling, & Charles Hulme (2012) — *Efficacy of a reading and language intervention for children with Down syndrome: a randomized controlled trial*. *Journal of Child Psychology and Psychiatry*, 53(10), 1044–1053 (DOI: `10.1111/j.1469-7610.2012.02557.x`).
- **Role:** RCT demonstrating significant gains in letter–sound knowledge, phoneme blending, single-word reading, and receptive language from a combined reading-and-language intervention tailored to Down syndrome.
- **Used by:** `target.literacy_grapheme_phoneme_mapping`, `target.literacy_syllable_word_blending`, `target.literacy_sight_word_sentence_comprehension`, `target.literacy_partner_shared_reading`.

### `SRC-HULME-2012`
- **Source:** Charles Hulme, Kelly Goetz, Sophie Brigstocke, Hannah M. Nash, Arne Lervåg, & Margaret J. Snowling (2012) — *The growth of reading skills in children with Down syndrome*. *Developmental Science*, 15(3), 320–329 (DOI: `10.1111/j.1467-7687.2011.01129.x`).
- **Role:** Longitudinal evidence connecting letter–sound knowledge and phonemic awareness to word-reading growth in children with Down syndrome.
- **Used by:** `target.literacy_initial_final_phoneme_id`, `target.literacy_grapheme_phoneme_mapping`.

### `SRC-NAESS-2012`
- **Source:** Kari-Anne B. Næss, Monica Melby-Lervåg, Charles Hulme, & Solveig-Alma Halaas Lyster (2012) — *Reading skills in children with Down syndrome: A meta-analytic review*. *Research in Developmental Disabilities*, 33(2), 737–747 (DOI: `10.1016/j.ridd.2011.09.019`).
- **Role:** Meta-analysis characterizing relative word-recognition/orthographic strength paired with weaker decoding/phonological awareness, justifying parallel comprehension and analytic decoding tracks.
- **Used by:** `target.literacy_syllable_word_blending`, `target.literacy_sight_word_sentence_comprehension`.

### Morphosyntax (`pillar.morphosyntax`)

### `SRC-LECOCQ-1996`
- **Source:** Pierre Lecocq (1996) — *L'É.CO.S.SE. (L'Épreuve de COmpréhension Syntaxico-Sémantique)*. Presses Universitaires du Septentrion.
- **Role:** Standard francophone receptive syntax framework organizing French sentence-to-picture comprehension from determiners/agreement, spatial prepositions, and negation through clitic pronouns, passives, and relative clauses.
- **Used by:** `target.morph_number_gender_agreement`, `target.morph_spatial_prepositions`, `target.morph_negation_comprehension`, `target.morph_pronoun_reference`, `target.morph_complex_syntax_comprehension`.

### `SRC-LAWS-2003`
- **Source:** Glynis Laws & Dorothy V. M. Bishop (2003) — *A comparison of language abilities in adolescents with Down syndrome and children with specific language impairment*. *Journal of Speech, Language, and Hearing Research*, 46(6), 1324–1339 (DOI: `10.1044/1092-4388(2003/103)`).
- **Role:** Documents disproportionate grammatical-morphology weaknesses (tense/inflection marking and pronouns) relative to vocabulary in Down syndrome.
- **Used by:** `target.morph_pronoun_reference`, `target.morph_verb_tense_inflection`.

### `SRC-CASELLI-2008`
- **Source:** Maria Cristina Caselli, Laura Monaco, Manuela Trasciani, & Stefano Vicari (2008) — *Language in Italian children with Down syndrome and with specific language impairment*. *Neuropsychology*, 22(1), 27–35 (DOI: `10.1037/0894-4105.22.1.27`).
- **Role:** Cross-linguistic Romance-language evidence showing marked morphosyntactic vulnerability (closed-class agreement, clitics, verb morphology) linked to verbal memory demands.
- **Used by:** `target.morph_number_gender_agreement`, `target.morph_pronoun_reference`, `target.morph_verb_tense_inflection`.

### `SRC-WITECY-2017`
- **Source:** Bernadette Witecy & Martina Penke (2017) — *Language comprehension in children, adolescents, and adults with Down syndrome*. *Research in Developmental Disabilities*, 62, 184–196 (DOI: `10.1016/j.ridd.2017.01.014`).
- **Role:** Demonstrates receptive syntax growth through childhood/adolescence (no early decline) alongside persistent bottlenecks on function words, negation/marked word order, passives, and relative clauses correlated with phonological working memory.
- **Used by:** `target.morph_negation_comprehension`, `target.morph_complex_syntax_comprehension`.
