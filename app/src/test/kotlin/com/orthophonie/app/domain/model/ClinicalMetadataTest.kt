package com.orthophonie.app.domain.model

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import org.junit.Test

class ClinicalMetadataTest {
  @Test
  fun `Given the pillars, When they are counted, Then there are six`() {
    // Arrange
    val pillars: List<PillarId> = PillarId.entries

    // Act
    val count: Int = pillars.size

    // Assert
    count shouldBe 6
  }

  @Test
  fun `Given the pillars, When their ids are read, Then each is a pillar id`() {
    // Arrange
    val pillars: List<PillarId> = PillarId.entries

    // Act
    val ids: List<String> = pillars.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "pillar." }
  }

  @Test
  fun `Given the targets, When they are counted, Then there are six`() {
    // Arrange
    val targets: List<TargetId> = TargetId.entries

    // Act
    val count: Int = targets.size

    // Assert
    count shouldBe 6
  }

  @Test
  fun `Given the targets, When their ids are read, Then each is a target id`() {
    // Arrange
    val targets: List<TargetId> = TargetId.entries

    // Act
    val ids: List<String> = targets.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "target." }
  }

  @Test
  fun `Given the ICF dimensions, When they are counted, Then there are four`() {
    // Arrange
    val icfDimensions: List<IcfDimension> = IcfDimension.entries

    // Act
    val count: Int = icfDimensions.size

    // Assert
    count shouldBe 4
  }

  @Test
  fun `Given the ICF dimensions, When their ids are read, Then each is an ICF id`() {
    // Arrange
    val icfDimensions: List<IcfDimension> = IcfDimension.entries

    // Act
    val ids: List<String> = icfDimensions.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "icf." }
  }

  @Test
  fun `Given the interaction tiers, When they are counted, Then there are three`() {
    // Arrange
    val interactionTiers: List<InteractionTier> = InteractionTier.entries

    // Act
    val count: Int = interactionTiers.size

    // Assert
    count shouldBe 3
  }

  @Test
  fun `Given the interaction tiers, When their ids are read, Then each is an interaction id`() {
    // Arrange
    val interactionTiers: List<InteractionTier> = InteractionTier.entries

    // Act
    val ids: List<String> = interactionTiers.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "interaction." }
  }

  @Test
  fun `Given the interaction primitives, When they are counted, Then there are four`() {
    // Arrange
    val interactionPrimitives: List<InteractionPrimitive> = InteractionPrimitive.entries

    // Act
    val count: Int = interactionPrimitives.size

    // Assert
    count shouldBe 4
  }

  @Test
  fun `Given the interaction primitives, When their ids are read, Then each is a primitive id`() {
    // Arrange
    val interactionPrimitives: List<InteractionPrimitive> = InteractionPrimitive.entries

    // Act
    val ids: List<String> = interactionPrimitives.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "primitive." }
  }

  @Test
  fun `Given the support modalities, When they are counted, Then there are five`() {
    // Arrange
    val supportModalities: List<SupportModality> = SupportModality.entries

    // Act
    val count: Int = supportModalities.size

    // Assert
    count shouldBe 5
  }

  @Test
  fun `Given the support modalities, When their ids are read, Then each is a modality id`() {
    // Arrange
    val supportModalities: List<SupportModality> = SupportModality.entries

    // Act
    val ids: List<String> = supportModalities.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "modality." }
  }

  @Test
  fun `Given the learning phases, When they are counted, Then there are three`() {
    // Arrange
    val learningPhases: List<LearningPhase> = LearningPhase.entries

    // Act
    val count: Int = learningPhases.size

    // Assert
    count shouldBe 3
  }

  @Test
  fun `Given the learning phases, When their ids are read, Then each is a design phase id`() {
    // Arrange
    val learningPhases: List<LearningPhase> = LearningPhase.entries

    // Act
    val ids: List<String> = learningPhases.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "design.phase_" }
  }

  @Test
  fun `Given the design principles, When they are counted, Then there are seven`() {
    // Arrange
    val designPrinciples: List<DesignPrincipleId> = DesignPrincipleId.entries

    // Act
    val count: Int = designPrinciples.size

    // Assert
    count shouldBe 7
  }

  @Test
  fun `Given the design principles, When their ids are read, Then each is a design principle id`() {
    // Arrange
    val designPrinciples: List<DesignPrincipleId> = DesignPrincipleId.entries

    // Act
    val ids: List<String> = designPrinciples.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "design." }
  }

  @Test
  fun `Given the calibrations, When they are counted, Then there are eight`() {
    // Arrange
    val calibrations: List<CalibrationId> = CalibrationId.entries

    // Act
    val count: Int = calibrations.size

    // Assert
    count shouldBe 8
  }

  @Test
  fun `Given the calibrations, When their ids are read, Then each is a calibration id`() {
    // Arrange
    val calibrations: List<CalibrationId> = CalibrationId.entries

    // Act
    val ids: List<String> = calibrations.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "calibration.ds_" }
  }

  @Test
  fun `Given the calibrations, When what they calibrate is read, Then none is empty`() {
    // Arrange
    val calibrations: List<CalibrationId> = CalibrationId.entries

    // Act and Assert
    calibrations.forEach { calibration ->
      withClue(calibration) { calibration.calibrates.shouldNotBeEmpty() }
    }
  }

  @Test
  fun `Given a transfer design principle, When a generalization prompt is declared, Then it is kept`() {
    // Arrange
    val principlesWithTransfer: Set<DesignPrincipleId> =
      setOf(DesignPrincipleId.SCAFFOLDING_FADING, DesignPrincipleId.TRANSFER_CO_ENGAGEMENT)

    // Act
    val metadata: ExerciseMetadata =
      anExerciseMetadata(
        designPrincipleIds = principlesWithTransfer,
        calibrationIds = setOf(CalibrationId.DS_PARTNER_GENERALIZATION_BRIDGE),
        generalizationPromptId = "prompt.daily_hygiene_naming",
      )

    // Assert
    metadata.generalizationPromptId shouldBe "prompt.daily_hygiene_naming"
  }

  @Test
  fun `Given a sensor-gated exercise, When it has no interaction primitive, Then it is accepted without one`() {
    // Arrange
    val noPrimitive: InteractionPrimitive? = null

    // Act
    val metadata: ExerciseMetadata =
      anExerciseMetadata(
        pillarId = PillarId.MORPHOSYNTAX,
        targetId = TargetId.EXPRESSIVE_VOICE_DESCRIPTION,
        interactionTier = InteractionTier.FUTURE_SENSOR_GATED,
        primitiveId = noPrimitive,
        verificationStatus = VerificationStatus.DRAFT,
      )

    // Assert
    metadata.primitiveId.shouldBeNull()
  }

  @Test
  fun `Given a target from another pillar, When metadata is declared, Then it is rejected`() {
    // Arrange
    val otherPillarTarget: TargetId = TargetId.RECEPTIVE_ATTRIBUTE_IDENTIFICATION

    // Act and Assert
    shouldThrow<IllegalArgumentException> {
      anExerciseMetadata(
        pillarId = PillarId.LEXICON,
        targetId = otherPillarTarget,
      )
    }
  }

  @Test
  fun `Given no ICF dimension, When metadata is declared, Then it is rejected`() {
    // Arrange
    val noDimensions: Set<IcfDimension> = emptySet()

    // Act and Assert
    shouldThrow<IllegalArgumentException> { anExerciseMetadata(icfDimensions = noDimensions) }
  }

  @Test
  fun `Given an independent app tier without a primitive, When metadata is declared, Then it is rejected`() {
    // Arrange
    val noPrimitive: InteractionPrimitive? = null

    // Act and Assert
    shouldThrow<IllegalArgumentException> {
      anExerciseMetadata(interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE, primitiveId = noPrimitive)
    }
  }

  @Test
  fun `Given a partner primitive on an independent app tier, When metadata is declared, Then it is rejected`() {
    // Arrange
    val partnerPrimitive: InteractionPrimitive = InteractionPrimitive.PARTNER_PROMPT_RECAST

    // Act and Assert
    shouldThrow<IllegalArgumentException> {
      anExerciseMetadata(interactionTier = InteractionTier.INDEPENDENT_APP_VERIFIABLE, primitiveId = partnerPrimitive)
    }
  }

  @Test
  fun `Given no support modality, When metadata is declared, Then it is rejected`() {
    // Arrange
    val noModalities: Set<SupportModality> = emptySet()

    // Act and Assert
    shouldThrow<IllegalArgumentException> { anExerciseMetadata(modalityIds = noModalities) }
  }

  @Test
  fun `Given no design principle, When metadata is declared, Then it is rejected`() {
    // Arrange
    val noPrinciples: Set<DesignPrincipleId> = emptySet()

    // Act and Assert
    shouldThrow<IllegalArgumentException> {
      anExerciseMetadata(designPrincipleIds = noPrinciples, calibrationIds = emptySet())
    }
  }

  @Test
  fun `Given a calibration without its calibrated principle, When metadata is declared, Then it is rejected`() {
    // Arrange
    val unrelatedCalibration: CalibrationId = CalibrationId.DS_SENSORY_COGNITIVE_PACING

    // Act and Assert
    shouldThrow<IllegalArgumentException> {
      anExerciseMetadata(
        designPrincipleIds = setOf(DesignPrincipleId.SCAFFOLDING_FADING),
        calibrationIds = setOf(unrelatedCalibration),
      )
    }
  }

  @Test
  fun `Given a source reference without the SRC prefix, When metadata is declared, Then it is rejected`() {
    // Arrange
    val malformedSourceRef: String = "BUCKLEY-2012"

    // Act and Assert
    shouldThrow<IllegalArgumentException> { anExerciseMetadata(sourceRefs = listOf(malformedSourceRef)) }
  }

  @Test
  fun `Given a blank generalization prompt id, When metadata is declared, Then it is rejected`() {
    // Arrange
    val principlesWithTransfer: Set<DesignPrincipleId> =
      setOf(DesignPrincipleId.SCAFFOLDING_FADING, DesignPrincipleId.TRANSFER_CO_ENGAGEMENT)
    val blankPromptId: String = "   "

    // Act and Assert
    shouldThrow<IllegalArgumentException> {
      anExerciseMetadata(
        designPrincipleIds = principlesWithTransfer,
        generalizationPromptId = blankPromptId,
      )
    }
  }

  @Test
  fun `Given no transfer principle, When a generalization prompt is declared, Then it is rejected`() {
    // Arrange
    val principlesWithoutTransfer: Set<DesignPrincipleId> = setOf(DesignPrincipleId.SCAFFOLDING_FADING)

    // Act and Assert
    shouldThrow<IllegalArgumentException> {
      anExerciseMetadata(
        designPrincipleIds = principlesWithoutTransfer,
        generalizationPromptId = "prompt.daily_hygiene_naming",
      )
    }
  }

  private fun anExerciseMetadata(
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
