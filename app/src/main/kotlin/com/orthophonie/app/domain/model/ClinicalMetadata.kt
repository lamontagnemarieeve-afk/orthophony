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
 * Clinical verification status mirroring `docs/ontology/README.md`.
 */
enum class VerificationStatus {
  DRAFT,
  CLINICALLY_VERIFIED,
}

/**
 * Minimum clinical provenance metadata attached to an exercise step (CQ-PROG-03).
 */
data class ExerciseMetadata(
  val pillarId: PillarId,
  val targetId: String,
  val icfDimensions: Set<IcfDimension>,
  val interactionTier: InteractionTier,
  val modalityIds: Set<SupportModality>,
  val sourceRefs: List<String>,
  val verificationStatus: VerificationStatus,
)
