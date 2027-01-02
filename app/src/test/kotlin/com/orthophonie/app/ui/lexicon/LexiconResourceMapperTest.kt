package com.orthophonie.app.ui.lexicon

import com.orthophonie.app.domain.model.LexiconWordId
import io.kotest.matchers.collections.shouldBeUnique
import org.junit.Test

class LexiconResourceMapperTest {
  @Test
  fun `Given every lexicon word, When its resources are looked up, Then each has its own label and two drawings`() {
    // Arrange
    val wordIds: List<LexiconWordId> = LexiconWordId.entries

    // Act
    val resources: List<LexiconWordResources> = wordIds.map(LexiconResourceMapper::wordResources)

    // Assert
    resources.map { it.labelRes }.shouldBeUnique()
    resources.flatMap { listOf(it.illustrationRes, it.alternateIllustrationRes) }.shouldBeUnique()
  }
}
