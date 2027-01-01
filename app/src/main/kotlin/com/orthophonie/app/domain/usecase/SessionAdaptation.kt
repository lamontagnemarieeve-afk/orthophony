package com.orthophonie.app.domain.usecase

import com.orthophonie.app.domain.model.LearningPhase

/**
 * Default number of active trials per session micro-set (`calibration.ds_short_predictable_dosage`).
 */
const val DEFAULT_ROUND_COUNT = 6

/**
 * Preset micro-set lengths exposed to caregivers and clinicians.
 */
val AVAILABLE_ROUND_COUNTS = listOf(3, 4, 6)

/**
 * Default number of incorrect attempts in a round before temporary step-down activates.
 */
const val DEFAULT_STEP_DOWN_ERROR_THRESHOLD = 2

/**
 * Configurable session dosage and temporary step-down settings.
 *
 * Defaults are editable presets rather than hardcoded clinical cutoffs
 * (`docs/ontology/concepts.md` §10.2).
 *
 * A null [learningPhase] lets each round's own metadata phase pick its scaffolding. Setting it
 * changes scaffolding only, never the step progression or recorded metadata.
 */
data class SessionConfig(
  val roundCount: Int = DEFAULT_ROUND_COUNT,
  val stepDownErrorThreshold: Int = DEFAULT_STEP_DOWN_ERROR_THRESHOLD,
  val learningPhase: LearningPhase? = null,
) {
  init {
    require(roundCount >= 1) { "roundCount must be >= 1, found $roundCount." }
    require(stepDownErrorThreshold >= 1) {
      "stepDownErrorThreshold must be >= 1, found $stepDownErrorThreshold."
    }
  }
}

/**
 * Instructional scaffolds that differ by learning phase (`docs/ontology/concepts.md` §10.3, Draft).
 *
 * Accessibility accommodations, temporary step-down and errorless elimination stay on in every
 * phase, so they are deliberately not configurable here.
 */
data class ScaffoldingPolicy(
  val showStarterModelOnArrival: Boolean,
)

object LearningPhasePolicy {
  fun forPhase(phase: LearningPhase): ScaffoldingPolicy =
    when (phase) {
      LearningPhase.ACQUISITION -> ScaffoldingPolicy(showStarterModelOnArrival = true)

      LearningPhase.CONSOLIDATION,
      LearningPhase.GENERALIZATION,
      -> ScaffoldingPolicy(showStarterModelOnArrival = false)
    }
}

/**
 * Pure, immutable state tracker for avoidance-aware temporary step-down fallback
 * (`docs/ontology/concepts.md` §10.2).
 */
data class StepDownState(
  val errorThreshold: Int = DEFAULT_STEP_DOWN_ERROR_THRESHOLD,
  val isStepDownActive: Boolean = false,
) {
  init {
    require(errorThreshold >= 1) { "errorThreshold must be >= 1, found $errorThreshold." }
  }

  fun onError(roundErrorCount: Int): StepDownState =
    if (roundErrorCount >= errorThreshold && !isStepDownActive) {
      copy(isStepDownActive = true)
    } else {
      this
    }

  fun onSuccess(firstTry: Boolean): StepDownState =
    if (firstTry && isStepDownActive) {
      copy(isStepDownActive = false)
    } else {
      this
    }
}

/**
 * Scales a default step progression to [roundCount] rounds while preserving its pedagogical ramp.
 */
fun <T> scaleStepProgression(
  defaultSteps: List<T>,
  roundCount: Int,
): List<T> {
  require(defaultSteps.isNotEmpty()) { "defaultSteps must not be empty." }
  require(roundCount >= 1) { "roundCount must be >= 1, found $roundCount." }

  return when (roundCount) {
    defaultSteps.size -> {
      defaultSteps
    }

    1 -> {
      listOf(defaultSteps.first())
    }

    else -> {
      val lastIndex = defaultSteps.size - 1
      val divisor = roundCount - 1
      List(roundCount) { index ->
        defaultSteps[(index * lastIndex) / divisor]
      }
    }
  }
}
