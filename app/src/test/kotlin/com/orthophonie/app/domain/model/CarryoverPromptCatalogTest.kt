package com.orthophonie.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CarryoverPromptCatalogTest {
  @Test
  fun promptIds_areUniqueDotNamespacedAndLinkedToTargets() {
    val entries = CarryoverPromptId.entries
    assertEquals(6, entries.size)
    assertEquals(entries.size, entries.map { it.ontologyId }.distinct().size)
    entries.forEach { prompt ->
      assertTrue(prompt.ontologyId.startsWith("prompt."))
      assertTrue(prompt.targetIds.isNotEmpty())
      assertEquals(prompt, CarryoverPromptCatalog.findById(prompt.ontologyId))
    }
    assertNull(CarryoverPromptCatalog.findById(null))
    assertNull(CarryoverPromptCatalog.findById("prompt.unknown"))
  }

  @Test
  fun catalogLookups_coverBothLexiconThemesAndGuessWhoSteps() {
    assertEquals(
      CarryoverPromptId.DAILY_HYGIENE_NAMING,
      CarryoverPromptCatalog.forLexicon(LexiconThemeId.HYGIENE, TargetId.LEXICAL_MATCHING),
    )
    assertEquals(
      CarryoverPromptId.DAILY_HYGIENE_CHOICE_AND_PRINT,
      CarryoverPromptCatalog.forLexicon(LexiconThemeId.HYGIENE, TargetId.RECEPTIVE_WORD_SELECTION),
    )
    assertEquals(
      CarryoverPromptId.ANIMALS_SHARED_LOOKING,
      CarryoverPromptCatalog.forLexicon(LexiconThemeId.ANIMALS, TargetId.LEXICAL_MATCHING),
    )
    assertEquals(
      CarryoverPromptId.ANIMALS_SHARED_LOOKING,
      CarryoverPromptCatalog.forLexicon(LexiconThemeId.ANIMALS, TargetId.RECEPTIVE_WORD_SELECTION),
    )
    assertNotNull(CarryoverPromptCatalog.forGuessWhoReceptive(GuessWhoStepType.ONE_TRAIT))
    assertEquals(
      CarryoverPromptId.GUESS_WHO_NEGATION_PLAY,
      CarryoverPromptCatalog.forGuessWhoReceptive(GuessWhoStepType.THREE_TRAITS_WITH_NEGATION),
    )
    assertEquals(
      CarryoverPromptId.GUESS_WHO_PARTNER_DESCRIBE_TURN,
      CarryoverPromptCatalog.forGuessWhoDescribe(GuessWhoDescribeStepType.SIMPLE_CLAUSE),
    )
    assertEquals(
      CarryoverPromptId.GUESS_WHO_NEGATION_PLAY,
      CarryoverPromptCatalog.forGuessWhoDescribe(GuessWhoDescribeStepType.COMPOUND_OR_NEGATION),
    )
  }
}
