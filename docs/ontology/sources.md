# Clinical & Reference Sources

Every clinical profile claim, ICF mapping, and therapeutic construct in [`concepts.md`](concepts.md) must trace back to an entry in this registry. Per [`AGENTS.md`](../../AGENTS.md), do not invent clinical claims or unverified therapeutic heuristics.

---

## Primary References

### `SRC-ICF`
- **Source:** World Health Organization (WHO) — *International Classification of Functioning, Disability and Health (ICF)* (French: *Classification internationale du fonctionnement, du handicap et de la santé — CIF*).
- **Role in Ontology:** Biopsychosocial structure separating *Body Functions & Structures*, *Activities & Participation*, *Environmental Factors*, and *Personal Factors*.
- **Used by:** `icf.*`, `pillar.*`.

### `SRC-ASHA-SOP`
- **Source:** American Speech-Language-Hearing Association (2016) — [*Scope of Practice in Speech-Language Pathology*](https://www.asha.org/policy/sp2016-00343/).
- **Role in Ontology:** States that the overall objective of services is to optimize the ability to communicate and swallow, thereby improving quality of life; includes counseling and educating families and caregivers.
- **Used by:** `persona.person_in_care`.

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

### `SRC-LANFRANCHI-2004`
- **Source:** Silvia Lanfranchi, Cesare Cornoldi, & Renzo Vianello (2004) — *Verbal and visuospatial working memory deficits in children with Down syndrome*. *American Journal on Mental Retardation*, 109(6), 456–466 (DOI: `10.1352/0895-8017(2004)109<456:VAVWMD>2.0.CO;2`).
- **Role in Ontology:** Distinguishes passive short-term memory (low control) from active working memory (high control/manipulation) and verbal vs. visuospatial processing demands.
- **Used by:** `target.vwm_visual_anchored_span`.

### `SRC-GATHERCOLE-2008`
- **Source:** Susan E. Gathercole & Tracy Packiam Alloway (2008) — *Working Memory and Learning: A Practical Guide for Teachers*. SAGE Publications.
- **Role in Ontology:** Grounds classroom and everyday-routine accommodations for working-memory overload, including breaking down multi-step instructions and pairing verbal sequences with visual memory aids.
- **Used by:** `prompt.memory_two_things_errand`.

---

## Exercise Design & Learning Science References

### `SRC-SODERSTROM-2015`
- **Source:** Nicholas C. Soderstrom & Robert A. Bjork (2015) — *Learning Versus Performance: An Integrative Review*. *Perspectives on Psychological Science*, 10(2), 176–199.
- **Role in Ontology:** Establishes the core distinction between short-term *performance* during practice and durable *learning* (retention and transfer), grounding *desirable difficulties* such as spacing, interleaving, and retrieval practice.
- **Used by:** `design.phase_consolidation`, `design.phase_generalization`, `design.spaced_retrieval`, `design.variability_interleaving`.

### `SRC-LEONARD-2019`
- **Source:** Laurence B. Leonard, Jeffrey D. Karpicke, Patricia Deevy, et al. (2019) — *Retrieval-Based Word Learning in Young Typically Developing Children and Children With Developmental Language Disorder I: The Benefits of Repeated Retrieval*. *Journal of Speech, Language, and Hearing Research*, 62(4), 932–943 (DOI: `10.1044/2018_JSLHR-L-18-0070`).
- **Role in Ontology:** Demonstrates that repeated spaced retrieval improves novel word-form and word-meaning retention over passive restudy in children with and without developmental language disorder (DLD).
- **Used by:** `design.spaced_retrieval`.

### `SRC-BOUNDY-2025`
- **Source:** Laura Boundy, Emily Croft, & Kelly Burgoyne (2025) — *Retrieval practice supports word learning in children with Down syndrome*. *Learning and Instruction*, 95, 102048 (DOI: `10.1016/j.learninstruc.2024.102048`).
- **Role in Ontology:** Extends retrieval-practice evidence directly to children with Down syndrome, confirming benefits for word learning and meaning retention compared to restudy.
- **Used by:** `design.spaced_retrieval`, `calibration.ds_paced_spaced_retrieval`.

### `SRC-MAAS-2008`
- **Source:** Edwin Maas et al. (2008) — *Principles of motor learning in treatment of motor speech disorders*. *American Journal of Speech-Language Pathology*, 17(3), 277–298.
- **Role in Ontology:** Organizes speech intervention around practice conditions (constant vs. variable, blocked vs. random/interleaved) and feedback conditions (Knowledge of Results vs. Knowledge of Performance, high vs. faded frequency) to distinguish acquisition performance from retention/generalization; requires developmental pacing when applied to young children.
- **Used by:** `design.phase_acquisition`, `design.phase_consolidation`, `design.variability_interleaving`, `design.informative_feedback`, `design.transfer_co_engagement`.

### `SRC-WOOD-1976`
- **Source:** Wood, Bruner, & Ross (1976) — *The role of tutoring in problem solving*. *Journal of Child Psychology and Psychiatry*, 17(2), 89–100.
- **Role in Ontology:** Foundational definition of instructional *scaffolding* — structuring a task so a learner can succeed at emerging skills and gradually transferring responsibility as competence grows.
- **Used by:** `design.phase_acquisition`, `design.scaffolding_fading`.

### `SRC-DUFFY-1994`
- **Source:** Louise Duffy & Jennifer G. Wishart (1994) — *The stability and transferability of errorless learning in children with Down syndrome*. *Down Syndrome Research and Practice*, 2(2), 51–58.
- **Role in Ontology:** Shows that errorless learning supports initial acquisition in children with Down syndrome, while cautioning that overly rigid errorless practice limits transfer to novel contexts — justifying systematic fading toward generalization.
- **Used by:** `design.scaffolding_fading`, `design.phase_generalization`, `design.transfer_co_engagement`.

### `SRC-RYAN-2020`
- **Source:** Richard M. Ryan & Edward L. Deci (2020) — *Intrinsic and extrinsic motivation from a self-determination theory perspective: Definitions, theory, practices, and future directions*. *Contemporary Educational Psychology*, 61, 101860.
- **Role in Ontology:** Grounds intrinsic and internalized motivation in three basic psychological needs — *autonomy*, *competence*, and *relatedness* — and warns against controlling reward/punishment models.
- **Used by:** `design.intrinsic_motivation`.

### `SRC-SAILER-2020`
- **Source:** Michael Sailer & Lisa Homner (2020) — *The Gamification of Learning: a Meta-analysis*. *Educational Psychology Review*, 32(1), 77–112 (DOI: `10.1007/s10648-019-09498-w`).
- **Role in Ontology:** Meta-analytic evidence on gamification effects on cognitive, motivational, and behavioral learning outcomes; supports pairing meaningful game design (narrative, competence feedback, collaborative elements) with caution against relying solely on extrinsic rewards or social competition.
- **Used by:** `design.intrinsic_motivation`.

### `SRC-WARREN-2007`
- **Source:** Warren, Fey, & Yoder (2007) — *Differential treatment intensity research: A missing link to creating optimally effective communication interventions*. *Mental Retardation and Developmental Disabilities Research Reviews*, 13(1), 70–77.
- **Role in Ontology:** Provides the treatment-intensity vocabulary separating dose (teaching episodes/active trials), dose form, dose frequency, session duration, and cumulative intervention intensity.
- **Used by:** `design.active_dosage`.

### `SRC-ROBERTS-2011`
- **Source:** Megan Y. Roberts & Ann P. Kaiser (2011) — *The Effectiveness of Parent-Implemented Language Interventions: A Meta-Analysis*. *American Journal of Speech-Language Pathology*, 20(3), 180–199.
- **Role in Ontology:** Meta-analytic evidence supporting caregiver-implemented and co-engaged language strategies to multiply practice opportunities and reinforce functional generalization in natural routines.
- **Used by:** `design.phase_generalization`, `design.transfer_co_engagement`.

---

## Down Syndrome (*Trisomie 21*) Calibration References

### `SRC-WISHART-1993`
- **Source:** Jennifer G. Wishart (1993) — *Learning the hard way: Avoidance strategies in young children with Down syndrome*. *Down Syndrome Research and Practice*, 1(2), 47–55 (DOI: `10.3104/reviews.10`).
- **Role in Ontology:** Documents task avoidance strategies, social distraction, and fragile persistence when young children with Down syndrome encounter difficult or poorly scaffolded learning demands.
- **Used by:** `profile.avoidance_mastery_motivation`, `calibration.ds_paced_spaced_retrieval`, `calibration.ds_graduated_variability`, `calibration.ds_social_competence_motivation`.

### `SRC-FIDLER-2006`
- **Source:** Deborah J. Fidler (2006) — *The emergence of a syndrome-specific personality profile in young children with Down syndrome*. *Down Syndrome Research and Practice*, 10(2), 53–60 (DOI: `10.3104/reprints.305`).
- **Role in Ontology:** Synthesizes the emerging motivational-personality profile in Down syndrome: relative social strengths paired with lower task persistence on challenging items and over-reliance on social behaviors to solicit adult help or deflect difficulty.
- **Used by:** `profile.avoidance_mastery_motivation`, `calibration.ds_graduated_variability`, `calibration.ds_social_competence_motivation`.

### `SRC-GILMORE-2009`
- **Source:** Linda Gilmore & Monica Cuskelly (2009) — *A longitudinal study of motivation and competence in children with Down syndrome: Early childhood to early adolescence*. *Journal of Intellectual Disability Research*, 53(5), 484–492 (DOI: `10.1111/j.1365-2788.2009.01166.x`).
- **Role in Ontology:** Longitudinal evidence linking mastery motivation (persistence and engagement on right-sized challenges) to competence outcomes in children with Down syndrome.
- **Used by:** `profile.avoidance_mastery_motivation`, `calibration.ds_paced_spaced_retrieval`, `calibration.ds_social_competence_motivation`.

### `SRC-BADDELEY-2007`
- **Source:** Alan Baddeley & Christopher Jarrold (2007) — *Working memory and Down syndrome*. *Journal of Intellectual Disability Research*, 51(12), 925–931 (DOI: `10.1111/j.1365-2788.2007.00979.x`).
- **Role in Ontology:** Establishes the dissociation between impaired phonological-loop / verbal short-term memory and relatively stronger visuospatial short-term memory in Down syndrome.
- **Used by:** `calibration.ds_paced_spaced_retrieval`, `calibration.ds_visual_orthographic_scaffolding`, `calibration.ds_clear_audio_visual_feedback`.

### `SRC-MENGONI-2013`
- **Source:** Silvana E. Mengoni, Hannah Nash, & Charles Hulme (2013) — *The benefit of orthographic support for oral vocabulary learning in children with Down syndrome*. *Journal of Child Language*, 40(1), 221–243 (DOI: `10.1017/S0305000912000396`).
- **Role in Ontology:** Shows that pairing written word forms with pictures and spoken input facilitates oral vocabulary learning in children with Down syndrome to the same extent as reading-matched typically developing peers.
- **Used by:** `calibration.ds_visual_orthographic_scaffolding`.

### `SRC-LAWS-2014`
- **Source:** Glynis Laws & Amanda Hall (2014) — *Early hearing loss and language abilities in children with Down syndrome*. *International Journal of Language & Communication Disorders*, 49(3), 333–342 (DOI: `10.1111/1460-6984.12077`).
- **Role in Ontology:** Demonstrates the downstream impact of early and fluctuating hearing loss on spoken language comprehension and expression in children with Down syndrome.
- **Used by:** `calibration.ds_visual_orthographic_scaffolding`, `calibration.ds_clear_audio_visual_feedback`.

### `SRC-AAP-BULL-2022`
- **Source:** Marilyn J. Bull, Tracy Trotter, Stephanie L. Santoro, Celanie Christensen, Randall W. Grout, & AAP Council on Genetics (2022) — *Health Supervision for Children and Adolescents With Down Syndrome*. *Pediatrics*, 149(5), e2022057010 (DOI: `10.1542/peds.2022-057010`).
- **Role in Ontology:** Clinical report documenting a 50–75% risk of otitis media with effusion (OME) and high prevalence of conductive/fluctuating hearing loss in children with Down syndrome, underscoring visual redundancy and clear acoustic conditions.
- **Used by:** `calibration.ds_clear_audio_visual_feedback`, `calibration.ds_sensory_cognitive_pacing`.

### `SRC-COSTANZO-2013`
- **Source:** Floriana Costanzo, Cristiana Varuzza, Deny Menghini, Francesca Addona, Tiziana Gianesini, & Stefano Vicari (2013) — *Executive functions in intellectual disabilities: A comparison between Williams syndrome and Down syndrome*. *Research in Developmental Disabilities*, 34(5), 1770–1780 (DOI: `10.1016/j.ridd.2013.01.024`).
- **Role in Ontology:** Profiles attention and executive strengths/vulnerabilities in Down syndrome: weaknesses in auditory sustained attention, visual selective attention, shifting, and working memory alongside relatively preserved visual sustained attention.
- **Used by:** `profile.executive_attention_profile`, `calibration.ds_short_predictable_dosage`, `calibration.ds_sensory_cognitive_pacing`.

### `SRC-TUNGATE-2021`
- **Source:** Andrew S. Tungate & Frances A. Conners (2021) — *Executive function in Down syndrome: A meta-analysis*. *Research in Developmental Disabilities*, 108, 103802 (DOI: `10.1016/j.ridd.2020.103802`).
- **Role in Ontology:** Meta-analysis (57 studies) showing large impairments in shifting/cognitive flexibility and verbal working memory/STM (very large) versus moderate impairment in inhibition relative to mental age — informing predictability and graduated interleaving.
- **Used by:** `profile.executive_attention_profile`, `calibration.ds_graduated_variability`, `calibration.ds_short_predictable_dosage`.

### `SRC-KAISER-2013`
- **Source:** Ann P. Kaiser & Megan Y. Roberts (2013) — *Parent-implemented enhanced milieu teaching with preschool children who have intellectual disabilities*. *Journal of Speech, Language, and Hearing Research*, 56(1), 295–309 (DOI: `10.1044/1092-4388(2012/11-0231)`).
- **Role in Ontology:** Supports structured caregiver-implemented naturalistic strategies (responsive interaction, modeling, prompting, expansion) to reinforce expressive communication in daily routines.
- **Used by:** `calibration.ds_partner_generalization_bridge`.

### `SRC-WRIGHT-2013`
- **Source:** Courtney A. Wright, Ann P. Kaiser, Dawn I. Reikowsky, & Megan Y. Roberts (2013) — *Effects of a naturalistic sign intervention on expressive language of toddlers with Down syndrome*. *Journal of Speech, Language, and Hearing Research*, 56(3), 994–1008 (DOI: `10.1044/1092-4388(2012/12-0060)`).
- **Role in Ontology:** Demonstrates gains in expressive communication when caregivers pair spoken language with naturalistic key-word signing for young children with Down syndrome.
- **Used by:** `calibration.ds_partner_generalization_bridge`.

---

## Adding New Sources

When introducing a new exercise mechanic, progression rule, or target hierarchy:
1. Prefer peer-reviewed meta-analyses, randomized/controlled intervention studies, or recognized national *orthophonie* / SLP clinical guidelines (WHO, ASHA, RCSLT, HAS/FNO, or peer-reviewed French/international literature).
2. Add a stable `SRC-*` key above with exact author/body, title, and scope.
3. Reference the `SRC-*` key from the relevant concept row in [`concepts.md`](concepts.md) and update status from `Draft` to `Clinically Verified` once checked.
