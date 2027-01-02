package com.orthophonie.app.domain.model

/**
 * Immutable ontology pillar identifiers mapped 1:1 to `docs/ontology/concepts.md`.
 */
enum class PillarId(
  val ontologyId: String,
) {
  LEXICON("pillar.lexicon"),
  VERBAL_WORKING_MEMORY("pillar.verbal_working_memory"),
  METAPHONOLOGY_LITERACY("pillar.metaphonology_literacy"),
  MORPHOSYNTAX("pillar.morphosyntax"),
  PHONOLOGY_INTELLIGIBILITY("pillar.phonology_intelligibility"),
  PRAGMATICS_PARTICIPATION("pillar.pragmatics_participation"),
}

/**
 * WHO ICF (CIF) dimensions tracked for each clinical target.
 */
enum class IcfDimension(
  val ontologyId: String,
) {
  BODY_FUNCTIONS_STRUCTURES("icf.body_functions_structures"),
  ACTIVITIES_PARTICIPATION("icf.activities_participation"),
  ENVIRONMENTAL_FACTORS("icf.environmental_factors"),
  PERSONAL_FACTORS("icf.personal_factors"),
}

/**
 * Immutable therapeutic target identifiers mapped 1:1 to the built targets in `docs/ontology/target-catalog.md`.
 */
enum class TargetId(
  val ontologyId: String,
  val pillarId: PillarId,
) {
  LEXICAL_MATCHING("target.lexical_matching", PillarId.LEXICON),
  RECEPTIVE_WORD_SELECTION("target.receptive_word_selection", PillarId.LEXICON),
  VWM_VISUAL_ANCHORED_SPAN("target.vwm_visual_anchored_span", PillarId.VERBAL_WORKING_MEMORY),
  RECEPTIVE_ATTRIBUTE_IDENTIFICATION("target.receptive_attribute_identification", PillarId.MORPHOSYNTAX),
  EXPRESSIVE_ATTRIBUTE_DESCRIPTION("target.expressive_attribute_description", PillarId.MORPHOSYNTAX),
  EXPRESSIVE_VOICE_DESCRIPTION("target.expressive_voice_description", PillarId.MORPHOSYNTAX),
}

/**
 * Autonomy classification determining whether an activity can be verified on-device.
 */
enum class InteractionTier(
  val ontologyId: String,
) {
  INDEPENDENT_APP_VERIFIABLE("interaction.independent_app_verifiable"),
  HYBRID_PARTNER_ASSISTED("interaction.hybrid_partner_assisted"),
  FUTURE_SENSOR_GATED("interaction.future_sensor_gated"),
}

/**
 * Reusable interaction primitives mapped 1:1 to `docs/ontology/concepts.md` §7.
 */
enum class InteractionPrimitive(
  val ontologyId: String,
  val interactionTier: InteractionTier,
) {
  RECEPTIVE_CHOICE("primitive.receptive_choice", InteractionTier.INDEPENDENT_APP_VERIFIABLE),
  SEQUENCE_ORDERING("primitive.sequence_ordering", InteractionTier.INDEPENDENT_APP_VERIFIABLE),
  AUDITORY_DISCRIMINATION("primitive.auditory_discrimination", InteractionTier.INDEPENDENT_APP_VERIFIABLE),
  PARTNER_PROMPT_RECAST("primitive.partner_prompt_recast", InteractionTier.HYBRID_PARTNER_ASSISTED),
}

/**
 * Multimodal supports paired with clinical exercises to reduce working-memory load.
 */
enum class SupportModality(
  val ontologyId: String,
) {
  SPOKEN_AUDIO("modality.spoken_audio"),
  AAC_PICTOGRAM("modality.aac_pictogram"),
  ORTHOGRAPHIC_PRINT("modality.orthographic_print"),
  SIGN_SUPPORTED_SPEECH("modality.sign_supported_speech"),
  TACTILE_KINESTHETIC_CUE("modality.tactile_kinesthetic_cue"),
}

/**
 * Learning phase progression mapped 1:1 to `docs/ontology/concepts.md` §9.1.
 */
enum class LearningPhase(
  val ontologyId: String,
) {
  ACQUISITION("design.phase_acquisition"),
  CONSOLIDATION("design.phase_consolidation"),
  GENERALIZATION("design.phase_generalization"),
}

/**
 * General evidence-based exercise design principles mapped 1:1 to `docs/ontology/concepts.md` §9.2.
 */
enum class DesignPrincipleId(
  val ontologyId: String,
) {
  SPACED_RETRIEVAL("design.spaced_retrieval"),
  VARIABILITY_INTERLEAVING("design.variability_interleaving"),
  SCAFFOLDING_FADING("design.scaffolding_fading"),
  INFORMATIVE_FEEDBACK("design.informative_feedback"),
  INTRINSIC_MOTIVATION("design.intrinsic_motivation"),
  ACTIVE_DOSAGE("design.active_dosage"),
  TRANSFER_CO_ENGAGEMENT("design.transfer_co_engagement"),
}

/**
 * Pediatric Down syndrome (*trisomie 21*) calibrations mapped 1:1 to `docs/ontology/concepts.md` §10.1.
 */
enum class CalibrationId(
  val ontologyId: String,
  val calibrates: Set<DesignPrincipleId>,
) {
  DS_PACED_SPACED_RETRIEVAL(
    ontologyId = "calibration.ds_paced_spaced_retrieval",
    calibrates = setOf(DesignPrincipleId.SPACED_RETRIEVAL),
  ),
  DS_GRADUATED_VARIABILITY(
    ontologyId = "calibration.ds_graduated_variability",
    calibrates = setOf(DesignPrincipleId.VARIABILITY_INTERLEAVING),
  ),
  DS_VISUAL_ORTHOGRAPHIC_SCAFFOLDING(
    ontologyId = "calibration.ds_visual_orthographic_scaffolding",
    calibrates = setOf(DesignPrincipleId.SCAFFOLDING_FADING),
  ),
  DS_CLEAR_AUDIO_VISUAL_FEEDBACK(
    ontologyId = "calibration.ds_clear_audio_visual_feedback",
    calibrates = setOf(DesignPrincipleId.INFORMATIVE_FEEDBACK),
  ),
  DS_SHORT_PREDICTABLE_DOSAGE(
    ontologyId = "calibration.ds_short_predictable_dosage",
    calibrates = setOf(DesignPrincipleId.ACTIVE_DOSAGE),
  ),
  DS_SENSORY_COGNITIVE_PACING(
    ontologyId = "calibration.ds_sensory_cognitive_pacing",
    calibrates = setOf(DesignPrincipleId.ACTIVE_DOSAGE, DesignPrincipleId.SCAFFOLDING_FADING),
  ),
  DS_SOCIAL_COMPETENCE_MOTIVATION(
    ontologyId = "calibration.ds_social_competence_motivation",
    calibrates = setOf(DesignPrincipleId.INTRINSIC_MOTIVATION),
  ),
  DS_PARTNER_GENERALIZATION_BRIDGE(
    ontologyId = "calibration.ds_partner_generalization_bridge",
    calibrates = setOf(DesignPrincipleId.TRANSFER_CO_ENGAGEMENT),
  ),
}

/**
 * Known gaps against `docs/ontology/concepts.md` §9.2–9.3 and §10.1–10.2 flagged during audit.
 */
enum class DesignIssue {
  SHORT_TERM_FLUENCY_TRAP,
  FIXED_STIMULI_NO_VARIABILITY,
  AUDIO_ONLY_PROMPT_RISK,
  UNINFORMATIVE_FEEDBACK,
  NO_STEP_DOWN_FALLBACK,
  HARDCODED_DOSAGE,
  NO_TRANSFER_BRIDGE,
  SENSORY_CLUTTER,
  MISSING_DECLARED_MODALITY,
  MISSING_SCAFFOLDING_MODEL,
}

/**
 * Clinical verification status mirroring `docs/ontology/README.md`.
 */
enum class VerificationStatus {
  DRAFT,
  CLINICALLY_VERIFIED,
}

/**
 * Minimum clinical provenance, delivery, and learning-design metadata contract (§9.4 / CQ-PROG-03).
 */
data class ExerciseMetadata(
  val pillarId: PillarId,
  val targetId: TargetId,
  val icfDimensions: Set<IcfDimension>,
  val interactionTier: InteractionTier,
  val primitiveId: InteractionPrimitive?,
  val modalityIds: Set<SupportModality>,
  val learningPhase: LearningPhase,
  val designPrincipleIds: Set<DesignPrincipleId>,
  val calibrationIds: Set<CalibrationId>,
  val sourceRefs: List<String>,
  val verificationStatus: VerificationStatus,
  val generalizationPromptId: String? = null,
  val knownDesignIssues: Set<DesignIssue> = emptySet(),
) {
  init {
    require(targetId.pillarId == pillarId) {
      "targetId ${targetId.ontologyId} belongs to ${targetId.pillarId.ontologyId}, not ${pillarId.ontologyId}."
    }
    require(icfDimensions.isNotEmpty()) { "icfDimensions must not be empty." }
    if (interactionTier != InteractionTier.FUTURE_SENSOR_GATED) {
      requireNotNull(primitiveId) {
        "primitiveId is required for interactionTier ${interactionTier.ontologyId}."
      }
    }
    if (primitiveId != null) {
      require(primitiveId.interactionTier == interactionTier) {
        "primitiveId ${primitiveId.ontologyId} requires ${primitiveId.interactionTier.ontologyId}, " +
          "not ${interactionTier.ontologyId}."
      }
    }
    require(modalityIds.isNotEmpty()) { "modalityIds must not be empty." }
    require(designPrincipleIds.isNotEmpty()) { "designPrincipleIds must not be empty." }
    calibrationIds.forEach { calibration ->
      val missing = calibration.calibrates - designPrincipleIds
      require(missing.isEmpty()) {
        "calibrationId ${calibration.ontologyId} requires designPrincipleIds " +
          "${missing.joinToString { it.ontologyId }}."
      }
    }
    require(sourceRefs.isNotEmpty()) { "sourceRefs must not be empty." }
    require(sourceRefs.all { it.startsWith(SOURCE_REF_PREFIX) }) {
      "Every sourceRef must start with '$SOURCE_REF_PREFIX'."
    }
    if (generalizationPromptId != null) {
      require(generalizationPromptId.isNotBlank()) { "generalizationPromptId must not be blank." }
      require(DesignPrincipleId.TRANSFER_CO_ENGAGEMENT in designPrincipleIds) {
        "generalizationPromptId requires ${DesignPrincipleId.TRANSFER_CO_ENGAGEMENT.ontologyId}."
      }
    }
  }

  private companion object {
    const val SOURCE_REF_PREFIX = "SRC-"
  }
}
