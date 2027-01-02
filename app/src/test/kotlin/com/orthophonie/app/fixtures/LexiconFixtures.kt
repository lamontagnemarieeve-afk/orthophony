package com.orthophonie.app.fixtures

import com.orthophonie.app.data.lexicon.BuiltInLexiconCatalog
import com.orthophonie.app.domain.model.LexiconOption
import com.orthophonie.app.domain.model.LexiconRound
import com.orthophonie.app.domain.model.LexiconSessionState
import com.orthophonie.app.domain.model.LexiconTheme
import com.orthophonie.app.domain.model.LexiconThemeId
import com.orthophonie.app.domain.usecase.LexiconSessionEngine

internal fun aLexiconTheme(themeId: LexiconThemeId): LexiconTheme = BuiltInLexiconCatalog.getTheme(themeId)!!

internal fun completeCurrentRound(session: LexiconSessionState): LexiconSessionState =
  LexiconSessionEngine.submitAnswer(session, session.currentRound!!.prompt.targetWordId).state

internal fun answerCurrentRoundWrongly(session: LexiconSessionState): LexiconSessionState {
  val round: LexiconRound = session.currentRound!!
  val wrongOption: LexiconOption =
    round.options.first { it.wordId != round.prompt.targetWordId && it.wordId !in round.eliminatedOptionIds }
  return LexiconSessionEngine.submitAnswer(session, wrongOption.wordId).state
}
