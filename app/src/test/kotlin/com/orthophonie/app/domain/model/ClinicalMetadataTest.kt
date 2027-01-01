package com.orthophonie.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicalMetadataTest {
  @Test
  fun ontologyEnums_useStableDotNamespacedIds() {
    assertEquals(6, PillarId.entries.size)
    assertTrue(PillarId.entries.all { it.ontologyId.startsWith("pillar.") })

    assertEquals(6, TargetId.entries.size)
    assertTrue(TargetId.entries.all { it.ontologyId.startsWith("target.") })

    assertEquals(4, IcfDimension.entries.size)
    assertTrue(IcfDimension.entries.all { it.ontologyId.startsWith("icf.") })

    assertEquals(3, InteractionTier.entries.size)
    assertTrue(InteractionTier.entries.all { it.ontologyId.startsWith("interaction.") })

    assertEquals(4, InteractionPrimitive.entries.size)
    assertTrue(InteractionPrimitive.entries.all { it.ontologyId.startsWith("primitive.") })

    assertEquals(5, SupportModality.entries.size)
    assertTrue(SupportModality.entries.all { it.ontologyId.startsWith("modality.") })

    assertEquals(3, LearningPhase.entries.size)
    assertTrue(LearningPhase.entries.all { it.ontologyId.startsWith("design.phase_") })

    assertEquals(7, DesignPrincipleId.entries.size)
    assertTrue(DesignPrincipleId.entries.all { it.ontologyId.startsWith("design.") })

    assertEquals(8, CalibrationId.entries.size)
    assertTrue(CalibrationId.entries.all { it.ontologyId.startsWith("calibration.ds_") })
    assertTrue(CalibrationId.entries.all { it.calibrates.isNotEmpty() })
  }

  @Test
  fun validMetadata_acceptsOptionalGeneralizationPromptWhenTransferDeclared() {
    val metadata =
      validMetadata(
        designPrincipleIds =
          setOf(
            DesignPrincipleId.SCAFFOLDING_FADING,
            DesignPrincipleId.TRANSFER_CO_ENGAGEMENT,
          ),
        calibrationIds = setOf(CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE),
        generalizationPromptId = "prompt.daily_hygiene_naming",
      )
    assertEquals("prompt.daily_hygiene_naming", metadata.generalizationPromptId)
  }

  @Test
  fun sensorGatedMetadata_allowsNullPrimitiveId() {
    val metadata =
      validMetadata(
        pillarId = PillarId.MORPHOSYNTAX,
        targetId = TargetId.EXPRESSIVE_VOICE_DESCRIPTION,
        interactionTier = InteractionTier.FUTURE_SENSOR_GATED,
        primitiveId = null,
        verificationStatus = VerificationStatus.DRAFT,
      )
    assertEquals(null, metadata.primitiveId)
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsTargetFromDifferentPillar() {
    validMetadata(
      pillarId = PillarId.LEXICON,
      targetId = TargetId.RECEPTIVE_ATTRIBUTE_IDENTIFICATION,
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsEmptyIcfDimensions() {
    validMetadata(icfDimensions = emptySet())
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsMissingPrimitiveForIndependentTier() {
    validMetadata(
      interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
      primitiveId = null,
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsPrimitiveTierMismatch() {
    validMetadata(
      interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
      primitiveId = InteractionPrimitive.PARTNER_PROMPT_RECAST,
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsEmptyModalities() {
    validMetadata(modalityIds = emptySet())
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsEmptyDesignPrinciples() {
    validMetadata(
      designPrincipleIds = emptySet(),
      calibrationIds = emptySet(),
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsCalibrationWithoutCalibratedPrinciple() {
    validMetadata(
      designPrincipleIds = setOf(DesignPrincipleId.SCAFFOLDING_FADING),
      calibrationIds = setOf(CalibrationId.DS_SENSORY_COGNITIVE_PACING),
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsEmptyOrInvalidSourceRefs() {
    validMetadata(sourceRefs = listOf("BUCKLEY-2012"))
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsBlankGeneralizationPromptId() {
    validMetadata(
      designPrincipleIds =
        setOf(
          DesignPrincipleId.SCAFFOLDING_FADING,
          DesignPrincipleId.TRANSFER_CO_ENGAGEMENT,
        ),
      generalizationPromptId = "   ",
    )
  }

  @Test(expected = IllegalArgumentException::class)
  fun metadata_rejectsGeneralizationPromptWithoutTransferPrinciple() {
    validMetadata(
      designPrincipleIds = setOf(DesignPrincipleId.SCAFFOLDING_FADING),
      generalizationPromptId = "prompt.daily_hygiene_naming",
    )
  }

  private fun validMetadata(
    pillarId: PillarId = PillarId.LEXICON,
    targetId: TargetId = TargetId.LEXICAL_MATCHING,
    icfDimensions: Set<IcfDimension> = setOf(IcfDimension.ACTIVITIES_PARTICIPATION),
    interactionTier: InteractionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE,
    primitiveId: InteractionPrimitive? = InteractionPrimitive.RECEPTIVE_CHOICE,
    modalityIds: Set<SupportModality> = setOf(SupportModality.AAC_PICTOGRAM),
    learningPhase: LearningPhase = LearningPhase.ACQUISITION,
    designPrincipleIds: Set<DesignPrincipleId> = setOf(DesignPrincipleId.SCAFFOLDING_FADING),
    calibrationIds: Set<CalibrationId> = emptySet(),
    sourceRefs: List<String> = listOf("SRC-BUCKLEY"),
    verificationStatus: VerificationStatus = VerificationStatus.CLINICALLY_VERIFIED,
    generalizationPromptId: String? = null,
    knownDesignIssues: Set<DesignIssue> = emptySet(),
  ): ExerciseMetadata =
    ExerciseMetadata(
      pillarId = pillarId,
      targetId = targetId,
      icfDimensions = icfDimensions,
      interactionTier = interactionTier,
      primitiveId = primitiveId,
      modalityIds = modalityIds,
      learningPhase = learningPhase,
      designPrincipleIds = designPrincipleIds,
      calibrationIds = calibrationIds,
      sourceRefs = sourceRefs,
      verificationStatus = verificationStatus,
      generalizationPromptId = generalizationPromptId,
      knownDesignIssues = knownDesignIssues,
    )
}
