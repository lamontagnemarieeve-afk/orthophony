# Clinical & Reference Sources

Every clinical profile claim, ICF mapping, and therapeutic construct in [`concepts.md`](concepts.md) must trace back to an entry in this registry. Per [`AGENTS.md`](../../AGENTS.md), do not invent clinical claims or unverified therapeutic heuristics.

---

## Primary References

### `SRC-ICF`
- **Source:** World Health Organization (WHO) — *International Classification of Functioning, Disability and Health (ICF)* (French: *Classification internationale du fonctionnement, du handicap et de la santé — CIF*).
- **Role in Ontology:** Biopsychosocial structure separating *Body Functions & Structures*, *Activities & Participation*, *Environmental Factors*, and *Personal Factors*.
- **Used by:** `icf.*`, `pillar.*`.

### `SRC-RONDAL-2013`
- **Source:** Jean-Adolphe Rondal — *La réhabilitation du langage dans la trisomie 21 : théorie et praxis* (Orthoédition, 2013); foundational companion work: *Le développement du langage chez l'enfant trisomique 21 : Manuel pratique d'aide et d'intervention* (Mardaga).
- **Role in Ontology:** Primary francophone *orthophonie* and psycholinguistic reference for Down syndrome (*trisomie 21*): documents the expressive-receptive gap, persistent morphosyntactic vulnerability, phonological/oromotor hypotonia factors, developmental sequencing, concrete functional lexicon with varied visual referents, parental guidance, and multimodal/sign-supported communication.
- **Used by:** `profile.*`, `modality.aac_pictogram`, `modality.sign_supported_speech`, `pillar.lexicon`, `pillar.morphosyntax`, `pillar.phonology_intelligibility`, `target.lexical_matching`, `target.receptive_word_selection`, `target.receptive_attribute_identification`, `target.expressive_attribute_description`.

### `SRC-RCSLT-DSCEN`
- **Source:** Royal College of Speech and Language Therapists (RCSLT) & Down Syndrome Clinical Excellence Network (DS CEN) — *Key Information for SaLTs: Addressing SLCN in Down Syndrome* and RCSLT *Inclusive Communication / 5 Good Communication Standards*.
- **Role in Ontology:** Clinical service standards emphasizing personalized lifelong goals, auditory-verbal working memory constraints, conductive hearing sensitivity, and communication-partner / environmental adaptations.
- **Used by:** `icf.activities_participation`, `icf.environmental_factors`, `profile.*`, `modality.spoken_audio`, `pillar.verbal_working_memory`, `pillar.pragmatics_participation`.

### `SRC-ASHA`
- **Source:** American Speech-Language-Hearing Association (ASHA) — Practice guidelines and evidence-based frameworks for ICF-aligned speech-language pathology, pediatric AAC, and Down syndrome speech-language intervention.
- **Role in Ontology:** Grounds ICF-aligned functional goal framing, early multimodal/AAC integration, visual-vs-auditory working memory considerations, phonological/metaphonological targeting, and tactile/visual cueing supports.
- **Used by:** `icf.*`, `profile.*`, `modality.*`, `pillar.verbal_working_memory`, `pillar.metaphonology_literacy`, `pillar.phonology_intelligibility`.

### `SRC-BUCKLEY`
- **Source:** Sue Buckley / Down Syndrome Education International (DSEI) — Clinical and educational research on language, working memory, and literacy development in Down syndrome (including the *See and Learn* *Match–Select–Name* hierarchy and Burgoyne, Duff, Clarke, Buckley, Snowling & Hulme, *J. Child Psychol. Psychiatry*, 2012 RCT).
- **Role in Ontology:** Grounds the use of relative visual-spatial strengths, errorless visual matching before selection, and early **orthographic/written word supports** (*support écrit*) paired with spoken words to scaffold vocabulary, phonological awareness, and morphosyntax.
- **Used by:** `profile.visual_strength`, `profile.morphosyntax_vulnerability`, `modality.orthographic_print`, `pillar.lexicon`, `pillar.metaphonology_literacy`, `pillar.morphosyntax`, `target.lexical_matching`, `target.receptive_word_selection`, `target.receptive_attribute_identification`, `target.expressive_attribute_description`.

### `SRC-DERBYSHIRE`
- **Source:** Wendy Knowles & Mark Masidlover — *Derbyshire Language Scheme (DLS)* and the Information-Carrying Words (ICW) receptive comprehension progression; applied to Down syndrome language intervention alongside [`SRC-RCSLT-DSCEN`](sources.md#src-rcslt-dscen) and [`SRC-BUCKLEY`](sources.md#src-buckley).
- **Role in Ontology:** Grounds controlled-context receptive selection where distractors systematically prevent guessing so the child must process 1, 2, or 3+ information-carrying words (attributes, pronouns, negation) within auditory-verbal working memory limits.
- **Used by:** `pillar.morphosyntax`, `pillar.verbal_working_memory`, `target.receptive_attribute_identification`, `target.expressive_attribute_description`.

---

## Adding New Sources

When introducing a new exercise mechanic, progression rule, or target hierarchy:
1. Prefer peer-reviewed meta-analyses, randomized/controlled intervention studies, or recognized national *orthophonie* / SLP clinical guidelines (WHO, ASHA, RCSLT, HAS/FNO, or peer-reviewed French/international literature).
2. Add a stable `SRC-*` key above with exact author/body, title, and scope.
3. Reference the `SRC-*` key from the relevant concept row in [`concepts.md`](concepts.md) and update status from `Draft` to `Clinically Verified` once checked.
