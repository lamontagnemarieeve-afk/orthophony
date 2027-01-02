package com.orthophonie.app.domain.model

import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import org.junit.Test

class CarryoverPromptCatalogTest {
  @Test
  fun `Given the carryover prompts, When they are counted, Then there are seven`() {
    // Arrange
    val prompts: List<CarryoverPromptId> = CarryoverPromptId.entries

    // Act
    val promptCount: Int = prompts.size

    // Assert
    promptCount shouldBe 7
  }

  @Test
  fun `Given the carryover prompts, When their ids are read, Then no two are the same`() {
    // Arrange
    val prompts: List<CarryoverPromptId> = CarryoverPromptId.entries

    // Act
    val distinctIds: List<String> = prompts.map { it.ontologyId }.distinct()

    // Assert
    distinctIds.size shouldBe prompts.size
  }

  @Test
  fun `Given the carryover prompts, When their ids are read, Then each is in the prompt namespace`() {
    // Arrange
    val prompts: List<CarryoverPromptId> = CarryoverPromptId.entries

    // Act
    val ids: List<String> = prompts.map { it.ontologyId }

    // Assert
    ids.forEach { it shouldStartWith "prompt." }
  }

  @Test
  fun `Given the carryover prompts, When their targets are read, Then each is linked to at least one`() {
    // Arrange
    val prompts: List<CarryoverPromptId> = CarryoverPromptId.entries

    // Act and Assert
    prompts.forEach { prompt ->
      withClue(prompt) { prompt.targetIds.shouldNotBeEmpty() }
    }
  }

  @Test
  fun `Given each carryover prompt id, When it is looked up in the catalog, Then that prompt is found`() {
    // Arrange
    val prompts: List<CarryoverPromptId> = CarryoverPromptId.entries

    // Act
    val foundPrompts: List<CarryoverPromptId?> = prompts.map { CarryoverPromptCatalog.findById(it.ontologyId) }

    // Assert
    foundPrompts shouldBe prompts
  }

  @Test
  fun `Given no prompt id, When it is looked up in the catalog, Then nothing is found`() {
    // Arrange
    val noPromptId: String? = null

    // Act
    val foundPrompt: CarryoverPromptId? = CarryoverPromptCatalog.findById(noPromptId)

    // Assert
    foundPrompt.shouldBeNull()
  }

  @Test
  fun `Given an unknown prompt id, When it is looked up in the catalog, Then nothing is found`() {
    // Arrange
    val unknownPromptId: String = "prompt.unknown"

    // Act
    val foundPrompt: CarryoverPromptId? = CarryoverPromptCatalog.findById(unknownPromptId)

    // Assert
    foundPrompt.shouldBeNull()
  }

  @Test
  fun `Given hygiene lexical matching, When its carryover prompt is chosen, Then it is daily hygiene naming`() {
    // Arrange
    val theme: LexiconThemeId = LexiconThemeId.HYGIENE
    val target: TargetId = TargetId.LEXICAL_MATCHING

    // Act
    val prompt: CarryoverPromptId = CarryoverPromptCatalog.forLexicon(theme, target)

    // Assert
    prompt shouldBe CarryoverPromptId.DAILY_HYGIENE_NAMING
  }

  @Test
  fun `Given hygiene word selection, When its carryover prompt is chosen, Then it is choice and print`() {
    // Arrange
    val theme: LexiconThemeId = LexiconThemeId.HYGIENE
    val target: TargetId = TargetId.RECEPTIVE_WORD_SELECTION

    // Act
    val prompt: CarryoverPromptId = CarryoverPromptCatalog.forLexicon(theme, target)

    // Assert
    prompt shouldBe CarryoverPromptId.DAILY_HYGIENE_CHOICE_AND_PRINT
  }

  @Test
  fun `Given animals lexical matching, When its carryover prompt is chosen, Then it is shared looking`() {
    // Arrange
    val theme: LexiconThemeId = LexiconThemeId.ANIMALS
    val target: TargetId = TargetId.LEXICAL_MATCHING

    // Act
    val prompt: CarryoverPromptId = CarryoverPromptCatalog.forLexicon(theme, target)

    // Assert
    prompt shouldBe CarryoverPromptId.ANIMALS_SHARED_LOOKING
  }

  @Test
  fun `Given animals word selection, When its carryover prompt is chosen, Then it is shared looking`() {
    // Arrange
    val theme: LexiconThemeId = LexiconThemeId.ANIMALS
    val target: TargetId = TargetId.RECEPTIVE_WORD_SELECTION

    // Act
    val prompt: CarryoverPromptId = CarryoverPromptCatalog.forLexicon(theme, target)

    // Assert
    prompt shouldBe CarryoverPromptId.ANIMALS_SHARED_LOOKING
  }

  @Test
  fun `Given a one-trait Guess Who step, When its receptive carryover prompt is chosen, Then there is one`() {
    // Arrange
    val step: GuessWhoStepType = GuessWhoStepType.ONE_TRAIT

    // Act
    val prompt: CarryoverPromptId? = CarryoverPromptCatalog.forGuessWhoReceptive(step)

    // Assert
    prompt.shouldNotBeNull()
  }

  @Test
  fun `Given a three-trait step with negation, When its receptive prompt is chosen, Then it is negation play`() {
    // Arrange
    val step: GuessWhoStepType = GuessWhoStepType.THREE_TRAITS_WITH_NEGATION

    // Act
    val prompt: CarryoverPromptId? = CarryoverPromptCatalog.forGuessWhoReceptive(step)

    // Assert
    prompt shouldBe CarryoverPromptId.GUESS_WHO_NEGATION_PLAY
  }

  @Test
  fun `Given a simple clause description step, When its prompt is chosen, Then the partner takes a turn`() {
    // Arrange
    val step: GuessWhoDescribeStepType = GuessWhoDescribeStepType.SIMPLE_CLAUSE

    // Act
    val prompt: CarryoverPromptId? = CarryoverPromptCatalog.forGuessWhoDescribe(step)

    // Assert
    prompt shouldBe CarryoverPromptId.GUESS_WHO_PARTNER_DESCRIBE_TURN
  }

  @Test
  fun `Given a compound or negation description step, When its prompt is chosen, Then it is negation play`() {
    // Arrange
    val step: GuessWhoDescribeStepType = GuessWhoDescribeStepType.COMPOUND_OR_NEGATION

    // Act
    val prompt: CarryoverPromptId? = CarryoverPromptCatalog.forGuessWhoDescribe(step)

    // Assert
    prompt shouldBe CarryoverPromptId.GUESS_WHO_NEGATION_PLAY
  }
}
