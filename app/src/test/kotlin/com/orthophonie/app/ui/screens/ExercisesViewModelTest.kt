package com.orthophonie.app.ui.screens

import com.orthophonie.app.data.guesswho.BuiltInGuessWhoCatalog
import com.orthophonie.app.domain.model.GuessWhoDescribeSessionState
import com.orthophonie.app.domain.model.GuessWhoSessionState
import com.orthophonie.app.domain.model.GuessWhoVoiceSessionState
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.usecase.GuessWhoDescribeEngine
import com.orthophonie.app.domain.usecase.GuessWhoSessionEngine
import com.orthophonie.app.domain.usecase.GuessWhoVoiceEngine
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.Test

class ExercisesViewModelTest {
  private val exercisesViewModel: ExercisesViewModel = ExercisesViewModel()

  @Test
  fun `Given a new Exercises tab, When it opens, Then it shows the overview with no session`() {
    // Arrange
    val freshState: ExercisesUiState = ExercisesUiState(subRoute = ExercisesSubRoute.OVERVIEW)

    // Act
    val openedState: ExercisesUiState = exercisesViewModel.uiState

    // Assert
    openedState shouldBe freshState
  }

  @Test
  fun `Given Guess Who sessions, When going back to the modes, Then they are discarded`() {
    // Arrange
    givenReceptiveSessionOnScreen()
    exercisesViewModel.updateDescribeSession(
      GuessWhoDescribeEngine.createSession(BuiltInGuessWhoCatalog.getCharacters()),
    )
    exercisesViewModel.updateVoiceSession(
      GuessWhoVoiceEngine.createSession(BuiltInGuessWhoCatalog.getCharacters()),
    )

    // Act
    exercisesViewModel.show(ExercisesSubRoute.MORPHOSYNTAX_MODES)

    // Assert
    exercisesViewModel.uiState shouldBe ExercisesUiState(subRoute = ExercisesSubRoute.MORPHOSYNTAX_MODES)
  }

  @Test
  fun `Given a describe session, When it is updated, Then the other sessions are untouched`() {
    // Arrange
    val receptiveSession: GuessWhoSessionState = givenReceptiveSessionOnScreen()
    val describeSession: GuessWhoDescribeSessionState =
      GuessWhoDescribeEngine.createSession(BuiltInGuessWhoCatalog.getCharacters())

    // Act
    exercisesViewModel.updateDescribeSession(describeSession)

    // Assert
    exercisesViewModel.uiState.describeSession shouldBeSameInstanceAs describeSession
    exercisesViewModel.uiState.receptiveSession shouldBeSameInstanceAs receptiveSession
    exercisesViewModel.uiState.voiceSession shouldBe null
  }

  @Test
  fun `Given the theme picker, When a lexicon theme is chosen, Then its session screen shows`() {
    // Arrange
    exercisesViewModel.show(ExercisesSubRoute.LEXICON_THEMES)

    // Act
    exercisesViewModel.openLexiconSession(LexiconThemeId.HYGIENE)

    // Assert
    exercisesViewModel.uiState.subRoute shouldBe ExercisesSubRoute.LEXICON_SESSION
    exercisesViewModel.uiState.lexiconThemeId shouldBe LexiconThemeId.HYGIENE
  }

  @Test
  fun `Given sessions in progress, When the person leaves the tab, Then everything is discarded`() {
    // Arrange
    val voiceSession: GuessWhoVoiceSessionState =
      GuessWhoVoiceEngine.createSession(BuiltInGuessWhoCatalog.getCharacters())
    givenReceptiveSessionOnScreen()
    exercisesViewModel.updateDescribeSession(
      GuessWhoDescribeEngine.createSession(BuiltInGuessWhoCatalog.getCharacters()),
    )
    exercisesViewModel.updateVoiceSession(voiceSession)
    exercisesViewModel.openLexiconSession(LexiconThemeId.HYGIENE)

    // Act
    exercisesViewModel.leaveTab()

    // Assert
    exercisesViewModel.uiState shouldBe ExercisesUiState()
  }

  private fun givenReceptiveSessionOnScreen(): GuessWhoSessionState {
    val receptiveSession: GuessWhoSessionState =
      GuessWhoSessionEngine.createSession(BuiltInGuessWhoCatalog.getCharacters())
    exercisesViewModel.updateReceptiveSession(receptiveSession)
    exercisesViewModel.show(ExercisesSubRoute.MORPHOSYNTAX_SESSION)
    return receptiveSession
  }
}
