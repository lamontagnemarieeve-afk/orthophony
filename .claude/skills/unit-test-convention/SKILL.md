---
name: unit-test-convention
description: How unit tests are written in this repository (BDD Given/When/Then names, Arrange-Act-Assert bodies, MockK, fluent assertions). Use this whenever you write, edit, review or refactor a test under app/src/test/, including tests that come with a feature or bug fix, even if nobody mentions conventions.
---

# Unit test convention

A reader should understand a test without opening the code it tests. Every rule here serves that: less to hold in your head.

Applies to tests you add or edit under `app/src/test/`. Leave other existing tests as they are; migrating them is a separate task.

## Rules

1. **Name the test as a Gherkin sentence** in backticks: `Given <context>, When <action>, Then <outcome>`. Use domain words, not method names. If the line passes 120 characters, tighten the wording.
2. **One behaviour per test.** A second When, or an unrelated Then, is a second test.
3. **Mark the body** with `// Arrange`, `// Act`, `// Assert`.
4. **Name things for what they are in the domain:** `roundResultsRepository`, not `repository` or `repo`. This covers variables, helpers and fixtures.
5. **Write the type of every local and property:** `val savedRound: EvaluationRecord = ...`, so nobody has to infer it.
6. **Arrange through behaviour-named helpers** (`givenStoreContaining(savedRound)`), so Arrange says what is true and hides how mocks are wired. Keep inputs and expected values that matter visible in the test.
7. **Keep helpers easy to find.** A helper used by one class is private, at the bottom of it. When a second class needs it, move it to `<Subject>Fixtures` in `app/src/test/kotlin/com/orthophonie/app/fixtures/`. Look there before writing a new one.
8. **Use MockK mocks by default.** Use a fake only when the mock setup becomes harder to read than the fake. When the behaviour under test is persistence itself, use the real store on a `TemporaryFolder`: a mock cannot show that data survives.
9. **Assert with Kotest assertions** (`shouldBe`, `shouldContainExactly`), which read as sentences.

If MockK or Kotest is missing from `gradle/libs.versions.toml`, ask before adding it (see `AGENTS.md`).

## Example

```kotlin
class LocalEvaluationRepositoryTest {
  @Test
  fun `Given a saved round, When a new round is recorded, Then both are in the history`(): Unit =
    runBlocking {
      // Arrange
      val savedRound: EvaluationRecord = aRoundResult(PillarId.LEXICON)
      val roundResultsStore: LocalEvaluationStore = givenStoreContaining(savedRound)
      val roundResultsRepository: LocalEvaluationRepository = aRoundResultsRepository(roundResultsStore)

      // Act
      roundResultsRepository.recordRound(PillarId.MORPHOSYNTAX, firstTrySuccess = false)

      // Assert
      roundResultsRepository.recordedPillars().shouldContainExactly(PillarId.LEXICON, PillarId.MORPHOSYNTAX)
    }

  private fun aRoundResult(pillarId: PillarId): EvaluationRecord =
    EvaluationRecord(pillarId, firstTrySuccess = true, timestampMs = 1L)

  private fun givenStoreContaining(vararg savedRounds: EvaluationRecord): LocalEvaluationStore =
    mockk {
      every { loadAll() } returns savedRounds.toList()
      justRun { append(any()) }
    }

  private fun aRoundResultsRepository(roundResultsStore: LocalEvaluationStore): LocalEvaluationRepository =
    LocalEvaluationRepository(store = roundResultsStore, ioDispatcher = Dispatchers.Unconfined)

  private fun LocalEvaluationRepository.recordedPillars(): List<PillarId> = records.value.map { it.pillarId }
}
```
