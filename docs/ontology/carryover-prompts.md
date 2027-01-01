# Hybrid Caregiver / *Orthophoniste* Carryover Prompts (`prompt.*` — `Draft`)

This document turns [`calibration.ds_partner_generalization_bridge`](concepts.md#101-calibration-matrix) and `ExerciseMetadata.generalizationPromptId` ([`concepts.md`](concepts.md#94-minimum-exercise-metadata-contract-cq-prog-03)) into concrete, low-burden [`interaction.hybrid_partner_assisted`](concepts.md#2-interaction--autonomy-tiers-interaction) routine prompts linked to the **active therapeutic targets** in [`concepts.md`](concepts.md#8-seeded-therapeutic-targets-target).

It directly operationalizes [`CQ-INT-01`](competency-questions.md#2-autonomy--interaction-capabilities), [`CQ-MOD-03`](competency-questions.md#3-multimodal--aac-scaffolding), [`CQ-DES-07`](competency-questions.md#5-exercise-design-engagement--lasting-learning), and [`CQ-CAL-05`](competency-questions.md#6-down-syndrome-trisomie-21-exercise-design-calibrations).

> [!IMPORTANT]
> **Lifecycle & Clinical Review Boundary**
> - Status is **`Draft`**: the underlying caregiver-mediated strategies are grounded in peer-reviewed sources already registered in [`sources.md`](sources.md), while the exact French caregiver scripts, prompt selection rules, and optional check-in labels must be reviewed by a qualified *orthophoniste* and family-playtested before driving production UI copy.
> - **Offline-first & zero new trust boundary:** prompts are static, local text/visual cards shown optionally after a session. They collect zero PII and use no microphone, camera, network, or export channel (see [Section 5](#5-optional-local-check-in-privacy--anti-patterns)).
> - **No invented thresholds:** never hardcode mandatory repetitions, countdown timers, daily quotas, or fixed pause durations in seconds as clinical rules ([`concepts.md`](concepts.md#102-implementation-boundaries-for-ai-agents--engineers), [`SRC-WARREN-2007`](sources.md#src-warren-2007)).

---

## 1. Low-Burden Interaction Anatomy

Every `prompt.*` card follows the same 4-step naturalistic micro-cycle adapted from Enhanced Milieu Teaching (EMT), parent-implemented language intervention evidence, and Down syndrome communication-partner standards ([`SRC-KAISER-2013`](sources.md#src-kaiser-2013), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011), [`SRC-WRIGHT-2013`](sources.md#src-wright-2013), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen)):

```mermaid
flowchart LR
    Anchor["1. Routine Anchor\nUse an existing moment\n(no homework setup)"] --> Model["2. Model + Visual/Sign Cue\nFace child · quiet setting\nshort phrase + object/sign/print"]
    Model --> Pause["3. Expectant Pause\nWarm silent wait\nno timer · no quizzing"]
    Pause --> Recast["4. Accept & Recast\nHonor any modality\nrepeat back + add 1 cue"]
```

### Design Guardrails for Low Caregiver Burden
- **One optional card per session:** Offer at most one prompt tied to the completed exercise's theme/target; always allow skipping in a single tap with neutral tone.
- **Routine-embedded, never extra homework:** Every prompt attaches to a moment that already happens (bath, toothbrushing, dressing, tidy-up, shared book, family photos).
- **Plain French (*fr*) caregiver copy:** Avoid clinical jargon (*ICW*, *MLU*, *recasting*, *morphosyntax*) on caregiver-facing cards; reserve clinical framing for the optional *Pour l'orthophoniste* note.
- **Acoustic & visual readiness:** Remind partners briefly to face the child, reduce background TV/music, and anchor speech with the real object, photo, pictogram, written label, or key-word sign (*Makaton* / *Français Signé*) to protect comprehension during fluctuating conductive hearing (otitis media risk) and verbal short-term memory load ([`SRC-AAP-BULL-2022`](sources.md#src-aap-bull-2022), [`SRC-LAWS-2014`](sources.md#src-laws-2014), [`SRC-BADDELEY-2007`](sources.md#src-baddeley-2007), [`SRC-WRIGHT-2013`](sources.md#src-wright-2013)).
- **Accept every communicative channel:** Because receptive comprehension typically outpaces spoken output ([`profile.expressive_receptive_gap`](concepts.md#4-pediatric-down-syndrome-phenotypic-anchors-profile)), gaze, pointing, real-object reaching, key-word signs, AAC pictograms, word approximations, and spoken words all count as successful turns.

---

## 2. Prompt Specification Schema (`prompt.*`)

IDs use immutable dot-namespaced `snake_case` matching the existing convention in `ClinicalMetadataTest.kt` (`prompt.daily_hygiene_naming`).

| Field | Contract & Alignment |
| :--- | :--- |
| `generalizationPromptId` | Stable ID: `prompt.<snake_case>` (non-blank string in `ExerciseMetadata.generalizationPromptId`). |
| `fr` label | Canonical French title ready for future `res/values/strings.xml` mapping. |
| `linkedTargetIds` | One or more active `target.*` IDs from [`concepts.md`](concepts.md#8-seeded-therapeutic-targets-target) (`TargetId`). |
| `pillarId` & `icfDimensions` | Matches linked target's pillar; always includes `icf.activities_participation` and `icf.environmental_factors`. |
| `interactionTier` & `primitiveId` | Always `interaction.hybrid_partner_assisted` with `primitive.partner_prompt_recast`. |
| `modalityIds` | Multimodal supports available to the partner (`spoken_audio`, `aac_pictogram`, `orthographic_print`, `sign_supported_speech`). |
| `learningPhase` | `design.phase_generalization` (paired with `design.transfer_co_engagement` and `calibration.ds_partner_generalization_bridge`). |
| `routineContext` | Natural everyday French routine and concrete items matching built-in app vocabulary/traits. |
| `caregiverCard` (`fr`) | Short, plain-language 4-step script (*Quand*, *Montrer et dire*, *Attendre*, *Répondre*). |
| `clinicianExtension` | Optional concise note for the *orthophoniste* (cue calibration, acoustic check, family goal alignment). |
| `sourceRefs` & `status` | Valid `SRC-*` keys in [`sources.md`](sources.md); `Draft` until *orthophoniste* review. |

> [!NOTE]
> `ExerciseMetadata` already enforces that setting `generalizationPromptId` requires `DesignPrincipleId.TRANSFER_CO_ENGAGEMENT` (`ClinicalMetadata.kt`). When a prompt is later wired into a live engine, also include `CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE`.

---

## 3. Target-to-Prompt Coverage Matrix

Covers all active `Clinically Verified` targets in [`concepts.md`](concepts.md#8-seeded-therapeutic-targets-target) across both built-in `LexiconThemeId` themes (`HYGIENE`, `ANIMALS`) and *Qui est-ce ?* morphosyntax modes, plus a safe non-microphone bridge alongside the gated voice prototype.

| Existing `TargetId` (`concepts.md` §8) | Built-in App Scope | Linked `generalizationPromptId` | French Title (`fr`) | Status |
| :--- | :--- | :--- | :--- | :--- |
| `target.lexical_matching` | `theme.hygiene` | [`prompt.daily_hygiene_naming`](#promptdaily_hygiene_naming) | Nommer en geste pendant la toilette | `Draft` |
| `target.receptive_word_selection` | `theme.hygiene` | [`prompt.daily_hygiene_choice_and_print`](#promptdaily_hygiene_choice_and_print) | Choisir avec l'objet ou le mot écrit | `Draft` |
| `target.lexical_matching`, `target.receptive_word_selection` | `theme.animals` | [`prompt.animals_shared_looking`](#promptanimals_shared_looking) | Regarder et commenter les animaux ensemble | `Draft` |
| `target.vwm_visual_anchored_span` | Serial recall (all steps) | [`prompt.memory_two_things_errand`](#promptmemory_two_things_errand) | Aller chercher deux choses | `Draft` |
| `target.receptive_attribute_identification` | *Qui est-ce ?* (`ONE_TRAIT`, `TWO_TRAITS`) | [`prompt.guess_who_one_clue_routine`](#promptguess_who_one_clue_routine) | Trouver avec 1 ou 2 indices au quotidien | `Draft` |
| `target.receptive_attribute_identification`, `target.expressive_attribute_description` | *Qui est-ce ?* (`THREE_TRAITS_WITH_NEGATION`, `COMPOUND_OR_NEGATION`) | [`prompt.guess_who_negation_play`](#promptguess_who_negation_play) | Jouer avec « avec » et « sans » | `Draft` |
| `target.expressive_attribute_description` *(+ non-sensor-gated companion to `target.expressive_voice_description`)* | *Qui est-ce ?* (`SIMPLE_CLAUSE`, `COMPOUND_OR_NEGATION`) | [`prompt.guess_who_partner_describe_turn`](#promptguess_who_partner_describe_turn) | Donner un indice à tour de rôle | `Draft` |

> [!TIP]
> **Gated voice target (`target.expressive_voice_description`):** While on-device speech capture stays blocked under `interaction.future_sensor_gated` ([`voice-recognition-stride.md`](../security/voice-recognition-stride.md)), [`prompt.guess_who_partner_describe_turn`](#promptguess_who_partner_describe_turn) lets families practice expressive spoken description naturally with a human listener—no microphone needed.

---

## 4. Actionable Routine Prompt Cards (`prompt.*`)

### `prompt.daily_hygiene_naming`
- **French title (`fr`):** Nommer en geste pendant la toilette
- **Links:** `target.lexical_matching`, `target.receptive_word_selection` (`pillar.lexicon`, `theme.hygiene`: *brosse à dents, savon, serviette, eau, bain, peigne*)
- **ICF:** `icf.activities_participation`, `icf.environmental_factors`
- **Tier / Primitive:** `interaction.hybrid_partner_assisted` / `primitive.partner_prompt_recast`
- **Modalities:** `modality.spoken_audio`, `modality.sign_supported_speech`, `modality.aac_pictogram`
- **Phase / Principles / Calibration:** `design.phase_generalization` · `design.transfer_co_engagement`, `design.scaffolding_fading` · `calibration.ds_partner_generalization_bridge`
- **Caregiver card (`fr` — *Draft*):**
  1. **Quand :** Pendant le bain, le lavage des mains ou le brossage des dents.
  2. **Montrer et dire :** Montrez l'objet réel (et le signe *Makaton* / *Français Signé* si vous l'utilisez). Dites simplement un mot ou une courte phrase : *« Le savon ! »* ou *« On prend la serviette. »*
  3. **Attendre :** Faites une pause calme en regardant l'enfant et l'objet, sans demander *« Dis-le ! »*.
  4. **Répondre :** Accueillez tout geste, regard, signe, son ou mot. Reformulez doucement avec le mot clair : *« Oui, la serviette douce ! »*
- **Optional *orthophoniste* extension:** Agree with the family on a small subset of priority hygiene words matching current therapy goals; confirm hearing/positioning cues (face-to-face, mirror height, fan/water noise paused briefly if helpful).
- **Sources:** [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011), [`SRC-KAISER-2013`](sources.md#src-kaiser-2013), [`SRC-WRIGHT-2013`](sources.md#src-wright-2013), [`SRC-AAP-BULL-2022`](sources.md#src-aap-bull-2022)
- **Status:** `Draft`

---

### `prompt.daily_hygiene_choice_and_print`
- **French title (`fr`):** Choisir avec l'objet ou le mot écrit
- **Links:** `target.lexical_matching`, `target.receptive_word_selection` (`pillar.lexicon`, `theme.hygiene`: *brosse à dents, savon, serviette, eau, bain, peigne*)
- **ICF:** `icf.activities_participation`, `icf.environmental_factors`
- **Tier / Primitive:** `interaction.hybrid_partner_assisted` / `primitive.partner_prompt_recast`
- **Modalities:** `modality.spoken_audio`, `modality.orthographic_print`, `modality.aac_pictogram`
- **Phase / Principles / Calibration:** `design.phase_generalization` · `design.transfer_co_engagement`, `design.intrinsic_motivation` · `calibration.ds_partner_generalization_bridge`, `calibration.ds_visual_orthographic_scaffolding`
- **Caregiver card (`fr` — *Draft*):**
  1. **Quand :** En préparant les affaires de toilette (une vraie préférence = motivation naturelle).
  2. **Montrer et dire :** Tendez deux objets (ou deux étiquettes *image + mot écrit* collées près du panier/miroir) et demandez : *« Tu veux la brosse à dents ou le peigne ? »*
  3. **Attendre :** Laissez l'enfant montrer, tendre la main, signer ou dire son choix à son rythme.
  4. **Répondre :** Donnez l'objet choisi aussitôt en nommant et en montrant brièvement le mot écrit si présent : *« Tu as choisi le peigne ! »*
- **Optional *orthophoniste* extension:** Fade the picture from the label only when the child already matches print reliably in-app (`target.receptive_word_selection`, `SELECT_WORD_FROM_PICTURE`); otherwise keep picture + written word paired (`modality.orthographic_print`).
- **Sources:** [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-MENGONI-2013`](sources.md#src-mengoni-2013), [`SRC-KAISER-2013`](sources.md#src-kaiser-2013), [`SRC-RYAN-2020`](sources.md#src-ryan-2020)
- **Status:** `Draft`

---

### `prompt.animals_shared_looking`
- **French title (`fr`):** Regarder et commenter les animaux ensemble
- **Links:** `target.lexical_matching`, `target.receptive_word_selection` (`pillar.lexicon`, `theme.animals`: *chat, chien, oiseau, poisson, vache, lapin*)
- **ICF:** `icf.activities_participation`, `icf.environmental_factors`
- **Tier / Primitive:** `interaction.hybrid_partner_assisted` / `primitive.partner_prompt_recast`
- **Modalities:** `modality.spoken_audio`, `modality.aac_pictogram`, `modality.sign_supported_speech`, `modality.orthographic_print`
- **Phase / Principles / Calibration:** `design.phase_generalization` · `design.transfer_co_engagement`, `design.variability_interleaving` · `calibration.ds_partner_generalization_bridge`, `calibration.ds_graduated_variability`
- **Caregiver card (`fr` — *Draft*):**
  1. **Quand :** En lisant un livre d'images, en jouant avec des figurines ou en regardant dehors (différents visuels du même animal).
  2. **Montrer et dire :** Suivez le regard de l'enfant. Pointez l'animal et commentez (plutôt que de poser une question-test) : *« Oh, un chat ! »* (ajoutez le signe ou le bruit si l'enfant aime).
  3. **Attendre :** Restez silencieux quelques instants pour laisser place à une réaction, un pointage ou un essai vocal.
  4. **Répondre :** Reprenez son intérêt en ajoutant une petite idée : *« Oui, le chat dort ! »*
- **Optional *orthophoniste* extension:** Use varied real photos, figurines, or storybook styles so the child generalizes beyond the single app illustration (`design.variability_interleaving`) while keeping familiar words before introducing new animals.
- **Sources:** [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011), [`SRC-KAISER-2013`](sources.md#src-kaiser-2013), [`SRC-WRIGHT-2013`](sources.md#src-wright-2013)
- **Status:** `Draft`

---

### `prompt.guess_who_one_clue_routine`
- **French title (`fr`):** Trouver avec 1 ou 2 indices au quotidien
- **Links:** `target.receptive_attribute_identification` (`pillar.morphosyntax`, `ONE_TRAIT` / `TWO_TRAITS`: *cheveux blonds/bruns, lunettes, chapeau, il/elle*)
- **ICF:** `icf.activities_participation`, `icf.environmental_factors`
- **Tier / Primitive:** `interaction.hybrid_partner_assisted` / `primitive.partner_prompt_recast`
- **Modalities:** `modality.spoken_audio`, `modality.aac_pictogram`, `modality.orthographic_print`
- **Phase / Principles / Calibration:** `design.phase_generalization` · `design.transfer_co_engagement`, `design.scaffolding_fading` · `calibration.ds_partner_generalization_bridge`, `calibration.ds_clear_audio_visual_feedback`
- **Caregiver card (`fr` — *Draft*):**
  1. **Quand :** En regardant des photos de famille, un album ou en choisissant des accessoires avant de sortir.
  2. **Montrer et dire :** Placez 2 ou 3 photos/personnages bien visibles dans un endroit calme. Donnez un indice court et clair (ex. : *« Qui porte un chapeau ? »* ou *« Elle a les cheveux bruns. »*).
  3. **Attendre :** Laissez l'enfant observer et pointer. Si besoin, répétez exactement le même indice plus lentement en pointant le geste *chapeau* / *lunettes*.
  4. **Répondre :** Validez avec un retour clair et visuel : *« Bravo, elle porte un chapeau ! »* (sans presser ni compter le temps).
- **Optional *orthophoniste* extension:** Adjust information-carrying words (1 cue vs. 2 cues) and foil similarity to match the child's current `GuessWhoStepType`; keep real-world referents familiar so verbal working memory focuses on the grammatical/descriptive clue rather than unknown names.
- **Sources:** [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen), [`SRC-AAP-BULL-2022`](sources.md#src-aap-bull-2022)
- **Status:** `Draft`

---

### `prompt.guess_who_negation_play`
- **French title (`fr`):** Jouer avec « avec » et « sans »
- **Links:** `target.receptive_attribute_identification` (`THREE_TRAITS_WITH_NEGATION`), `target.expressive_attribute_description` (`COMPOUND_OR_NEGATION`) (`pillar.morphosyntax`)
- **ICF:** `icf.activities_participation`, `icf.environmental_factors`
- **Tier / Primitive:** `interaction.hybrid_partner_assisted` / `primitive.partner_prompt_recast`
- **Modalities:** `modality.spoken_audio`, `modality.orthographic_print`, `modality.aac_pictogram`
- **Phase / Principles / Calibration:** `design.phase_generalization` · `design.transfer_co_engagement`, `design.variability_interleaving` · `calibration.ds_partner_generalization_bridge`, `calibration.ds_graduated_variability`
- **Caregiver card (`fr` — *Draft*):**
  1. **Quand :** Pendant un petit jeu d'accessoires (peluches, chapeau, lunettes de soleil) ou en rangeant.
  2. **Montrer et dire :** Montrez un vrai contraste visuel : un personnage **avec** chapeau, un **sans** chapeau. Dites calmement : *« Donne-moi celui sans chapeau »* ou *« Elle a des lunettes, sans chapeau. »* (insistez légèrement sur *sans*).
  3. **Attendre :** Patientez sans corriger tout de suite. Si l'enfant hésite ou se trompe, montrez les deux objets côte à côte (*« Ici : avec chapeau. Ici : sans chapeau. »*).
  4. **Répondre :** Confirmez en reformulant : *« Oui, lui, il n'a pas de chapeau ! »*
- **Optional *orthophoniste* extension:** Avoid mixing unfamiliar vocabulary with negation in the same turn (`calibration.ds_graduated_variability`). Where orthographic print helps notice closed-class words (*sans*, *ni… ni…*), pair short written cue strips with the props ([`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013)).
- **Sources:** [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-BUCKLEY`](sources.md#src-buckley), [`SRC-KAISER-2013`](sources.md#src-kaiser-2013), [`SRC-WISHART-1993`](sources.md#src-wishart-1993)
- **Status:** `Draft`

---

### `prompt.guess_who_partner_describe_turn`
- **French title (`fr`):** Donner un indice à tour de rôle
- **Links:** `target.expressive_attribute_description` (`pillar.morphosyntax`, `SIMPLE_CLAUSE` / `COMPOUND_OR_NEGATION`) — also acts as the **offline, non-sensor-gated partner alternative** alongside `target.expressive_voice_description` (`Draft`, STRIDE-gated).
- **ICF:** `icf.activities_participation`, `icf.environmental_factors`
- **Tier / Primitive:** `interaction.hybrid_partner_assisted` / `primitive.partner_prompt_recast`
- **Modalities:** `modality.spoken_audio`, `modality.orthographic_print`, `modality.aac_pictogram`, `modality.sign_supported_speech`
- **Phase / Principles / Calibration:** `design.phase_generalization` · `design.transfer_co_engagement`, `design.intrinsic_motivation`, `design.informative_feedback` · `calibration.ds_partner_generalization_bridge`, `calibration.ds_social_competence_motivation`
- **Caregiver card (`fr` — *Draft*):**
  1. **Quand :** En jeu « chacun son tour » avec 3 ou 4 photos, figurines ou personnages sur l'écran.
  2. **Montrer et dire :** Montrez d'abord votre tour une fois : cachez votre choix et donnez un petit indice (*« J'ai choisi… cheveux blonds et lunettes ! »*). Puis inversez : *« À toi ! Fais-moi deviner. »*
  3. **Attendre :** Laissez l'enfant donner son indice comme il peut (montrer une tuile, signer *lunettes*, dire un mot ou une courte phrase) — ne devinez pas trop vite à sa place.
  4. **Répondre :** Jouez vraiment le jeu en devinant, puis reformulez en une phrase naturelle : *« Tu as dit lunettes… Oh, je crois que c'est Emma : elle porte des lunettes ! »*
- **Optional *orthophoniste* extension:** Target gentle morphosyntactic expansion (pronoun *il/elle*, article, negation) via conversational recasting rather than elicited repetition; keep tile/pictogram boards visible so motor-speech effort never blocks communicative success (`profile.oromotor_and_hearing_factors`).
- **Sources:** [`SRC-DERBYSHIRE`](sources.md#src-derbyshire), [`SRC-RONDAL-2013`](sources.md#src-rondal-2013), [`SRC-KAISER-2013`](sources.md#src-kaiser-2013), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011), [`SRC-RYAN-2020`](sources.md#src-ryan-2020)
- **Status:** `Draft`

---

### `prompt.memory_two_things_errand`
- **French title (`fr`):** Aller chercher deux choses
- **Links:** `target.vwm_visual_anchored_span` (`pillar.verbal_working_memory`)
- **ICF:** `icf.activities_participation`, `icf.environmental_factors`
- **Tier / Primitive:** `interaction.hybrid_partner_assisted` / `primitive.partner_prompt_recast`
- **Modalities:** `modality.spoken_audio`, `modality.aac_pictogram`
- **Phase / Principles / Calibration:** `design.phase_generalization` · `design.transfer_co_engagement` · `calibration.ds_partner_generalization_bridge`
- **Caregiver card (`fr` — *Draft*):**
  1. **Quand :** Au moment du bain, de mettre la table ou de ranger.
  2. **Montrer et dire :** Face à l’enfant, nommez calmement deux objets en les montrant ou avec une image : *« Le savon, et la serviette. »*
  3. **Attendre :** Laissez-lui le temps. Redites les deux mots si besoin, sans presser.
  4. **Répondre :** Accueillez chaque essai et redites : *« Oui, le savon et la serviette ! »*
- **Sources:** [`SRC-GATHERCOLE-2008`](sources.md#src-gathercole-2008), [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen), [`SRC-ROBERTS-2011`](sources.md#src-roberts-2011)
- **Status:** `Draft`

---

## 5. Optional Local Check-In, Privacy & Anti-Patterns

### Optional Zero-PII Check-In (Future UI Contract — `Draft`)
If a future screen offers a reflection button after a prompt card, keep it strictly **optional, local-only, and non-evaluative** (never a score or streak):
- **Neutral 3-state reflection (`fr`):** *Essayé ensemble* · *Un autre jour* · *Passer*
- **Optional non-PII modality tag** *(only if clinically requested)*: *Pointage / regard* · *Signe / CAA* · *Mot ou phrase orale*
- **Forbidden fields:** free-text notes that could contain child names/health details, photos, microphone recordings, cloud sync, or guilt-inducing counters (*« 3 jours sans pratiquer »*).

### Avoidance & Over-Rescue Guardrails
Grounded in [`SRC-WISHART-1993`](sources.md#src-wishart-1993), [`SRC-FIDLER-2006`](sources.md#src-fidler-2006), [`SRC-GILMORE-2009`](sources.md#src-gilmore-2009), and [`SRC-DUFFY-1994`](sources.md#src-duffy-1994):
- **No quiz loop:** Commenting and real choices beat *« C'est quoi ça ? Dis-le encore ! »*.
- **No instant rescue:** Give the expectant pause before stepping in with a cue or answering for the child.
- **No speech-only gate:** Never withhold an object or positive turn until the child says a word clearly aloud.
- **No double novelty:** Do not combine brand-new vocabulary *and* complex negation in the same routine turn (`calibration.ds_graduated_variability`).
- **No permanent prompt dependency:** Once the child anticipates a routine cue easily, step back to just the object/expectant pause before offering a spoken model (`design.scaffolding_fading`).

### Privacy & STRIDE Gate
- Pure offline display of static `prompt.*` cards introduces **no new trust boundary** (zero sensors, network, IPC, external storage, or PII).
- Any future feature adding **recorded audio**, **family photos**, or **export/sharing** between caregiver and *orthophoniste* crosses a trust boundary and requires a dedicated STRIDE threat model in `docs/security/` before implementation (see [`AGENTS.md`](../../AGENTS.md)).

---

## 6. Backlog Alignment & Future Implementation Checklist

### Planned Targets in [`target-catalog.md`](target-catalog.md) (`Draft`)
When these planned hybrid targets are promoted into [`concepts.md`](concepts.md) §8 and `TargetId`, author their `prompt.*` cards using the exact same schema above:
- `target.vwm_partner_daily_instructions` → future `prompt.vwm_*` (concise visually anchored 2-step daily requests)
- `target.literacy_partner_shared_reading` → future `prompt.literacy_*` (dialogic shared book reading & guided oral blending)
- `target.morph_partner_recast_expansion` → future `prompt.morph_*` (naturalistic recasting & MLU expansion beyond *Qui est-ce ?*)

### Checklist Before Wiring Into `domain/` & `ui/`
- [ ] Have a qualified *orthophoniste* review and approve the French caregiver scripts and modality pairings, then flip individual prompts from `Draft` to `Clinically Verified`.
- [ ] Confirm `DesignPrincipleId.TRANSFER_CO_ENGAGEMENT` and `CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE` are declared alongside `generalizationPromptId` in the relevant session engine (`LexiconSessionEngine`, `GuessWhoSessionEngine`, `GuessWhoDescribeEngine`).
- [ ] Remove `DesignIssue.NO_TRANSFER_BRIDGE` **only** once the prompt card is visibly rendered (optional, skippable, accessible `>= 48.dp` targets, TalkBack semantics) in the post-session UI—never prematurely.
- [ ] Move caregiver strings to `res/values/strings.xml` (`tools:locale="fr"`) with zero hardcoded Kotlin copy and verify `LocalizationCompletenessTest` + `testDebugUnitTest lintDebug`.
