package com.orthophonie.app.domain.logging

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import org.junit.Test

class PrivacySafeCrashHandlerTest {
  @Test
  fun `Given private text in a crash and its causes, When it is reported, Then the text is omitted`() {
    // Arrange
    val crash: Throwable = aCrashCarryingPrivateText()

    // Act
    val reportText: String = aReportOf(crash).format()

    // Assert
    reportText shouldNotContain "root-secret-pii"
    reportText shouldNotContain "wrapper-secret-pii"
    reportText shouldNotContain "suppressed-secret-pii"
  }

  @Test
  fun `Given a crash with a cause, When it is reported, Then both exception types are named`() {
    // Arrange
    val crash: Throwable = aCrashCarryingPrivateText()

    // Act
    val report: SanitizedCrashReport = aReportOf(crash)

    // Assert
    report.exceptionType shouldBe "java.lang.RuntimeException"
    report.causeTypes.shouldContainExactly("java.lang.IllegalStateException")
    report.format() shouldContain "exception=java.lang.RuntimeException"
    report.format() shouldContain "causes=java.lang.IllegalStateException"
  }

  @Test
  fun `Given a very long stack trace, When the crash is reported, Then only the first frames are kept`() {
    // Arrange
    val crash: Throwable = aCrashCarryingPrivateText()
    crash.stackTrace =
      Array(SanitizedCrashReport.MAX_FRAMES + 10) { frameIndex: Int ->
        StackTraceElement("com.orthophonie.app.Sample", "step$frameIndex", "Sample.kt", frameIndex + 1)
      }

    // Act
    val report: SanitizedCrashReport = aReportOf(crash)

    // Assert
    report.stackFrames.size shouldBe SanitizedCrashReport.MAX_FRAMES
    report.format() shouldContain "at com.orthophonie.app.Sample.step0(Sample.kt:1)"
  }

  @Test
  fun `Given a long thread name with control characters, When reported, Then it is cut and cleaned`() {
    // Arrange
    val hostileThreadName: String = "main\nINJECTED\t" + "x".repeat(80)

    // Act
    val report: SanitizedCrashReport = aReportOf(aCrashCarryingPrivateText(), hostileThreadName)

    // Assert
    report.threadName.length shouldBe SanitizedCrashReport.MAX_THREAD_NAME_LENGTH
    report.threadName shouldNotContain "\n"
    report.threadName shouldNotContain "\t"
  }

  @Test
  fun `Given a deep cause chain, When the crash is reported, Then the causes are capped`() {
    // Arrange
    val deepCrash: Throwable =
      (1..6).fold(IllegalStateException("d1") as Throwable) { cause: Throwable, depth: Int ->
        RuntimeException("c$depth", cause)
      }

    // Act
    val report: SanitizedCrashReport = aReportOf(deepCrash, "worker")

    // Assert
    report.causeTypes.size shouldBe SanitizedCrashReport.MAX_CAUSE_DEPTH
  }

  @Test
  fun `Given causes that loop back, When the crash is reported, Then each cause is named once`() {
    // Arrange
    val crash: RuntimeException = RuntimeException("outer")
    crash.initCause(IllegalStateException("inner", crash))

    // Act
    val report: SanitizedCrashReport = aReportOf(crash)

    // Assert
    report.causeTypes.shouldContainExactly("java.lang.IllegalStateException")
  }

  @Test
  fun `Given a first crash already handled, When a second occurs, Then only one report is saved`() {
    // Arrange
    val savedReports: MutableList<SanitizedCrashReport> = mutableListOf()
    val crashHandler: PrivacySafeCrashHandler = aCrashHandler(savedReports = savedReports)
    val audioThread: Thread = Thread("audio-worker")
    crashHandler.uncaughtException(audioThread, IllegalArgumentException("secret-voice-text"))

    // Act
    crashHandler.uncaughtException(audioThread, IllegalStateException("second-crash"))

    // Assert
    savedReports.size shouldBe 1
    savedReports.single().timestampMs shouldBe 999L
  }

  @Test
  fun `Given a first crash already logged, When a second occurs, Then nothing more is logged`() {
    // Arrange
    val crashLogger: AppLogger = givenLoggerRecording()
    val crashHandler: PrivacySafeCrashHandler = aCrashHandler(crashLogger = crashLogger)
    val audioThread: Thread = Thread("audio-worker")
    crashHandler.uncaughtException(audioThread, IllegalArgumentException("secret-voice-text"))

    // Act
    crashHandler.uncaughtException(audioThread, IllegalStateException("second-crash"))

    // Assert
    verify(exactly = 1) { crashLogger.log(any(), any(), any()) }
  }

  @Test
  fun `Given a crash carrying private text, When it is handled, Then the log omits text and throwable`() {
    // Arrange
    val loggedThrowables: MutableList<Throwable?> = mutableListOf()
    val loggedMessages: MutableList<String> = mutableListOf()
    val crashHandler: PrivacySafeCrashHandler =
      aCrashHandler(crashLogger = givenLoggerRecording(loggedThrowables, loggedMessages))

    // Act
    crashHandler.uncaughtException(Thread("audio-worker"), IllegalArgumentException("secret-voice-text"))

    // Assert
    loggedThrowables.shouldContainExactly(listOf(null))
    loggedMessages.single() shouldNotContain "secret-voice-text"
  }

  @Test
  fun `Given report saving fails, When two crashes occur, Then both reach the previous handler`() {
    // Arrange
    val previousHandler: Thread.UncaughtExceptionHandler = givenPreviousHandler()
    val crashHandler: PrivacySafeCrashHandler = aCrashHandler(previousHandler = previousHandler)
    val audioThread: Thread = Thread("audio-worker")
    val firstCrash: IllegalArgumentException = IllegalArgumentException("secret-voice-text")
    val secondCrash: IllegalStateException = IllegalStateException("second-crash")

    // Act
    crashHandler.uncaughtException(audioThread, firstCrash)
    crashHandler.uncaughtException(audioThread, secondCrash)

    // Assert
    verify(exactly = 2) { previousHandler.uncaughtException(any(), any()) }
    verifyOrder {
      previousHandler.uncaughtException(audioThread, firstCrash)
      previousHandler.uncaughtException(audioThread, secondCrash)
    }
  }

  private fun aCrashCarryingPrivateText(): Throwable {
    val rootCause: IllegalStateException = IllegalStateException("root-secret-pii")
    val crash: RuntimeException = RuntimeException("wrapper-secret-pii", rootCause)
    crash.addSuppressed(IllegalArgumentException("suppressed-secret-pii"))
    return crash
  }

  private fun aReportOf(
    crash: Throwable,
    threadName: String = "main",
  ): SanitizedCrashReport =
    SanitizedCrashReport.fromThrowable(
      throwable = crash,
      threadName = threadName,
      timestampMs = 1_700_000_000_000L,
      appVersion = "1.0.0",
    )

  private fun givenPreviousHandler(): Thread.UncaughtExceptionHandler =
    mockk {
      justRun { uncaughtException(any(), any()) }
    }

  private fun givenLoggerRecording(
    loggedThrowables: MutableList<Throwable?> = mutableListOf(),
    loggedMessages: MutableList<String> = mutableListOf(),
  ): AppLogger =
    mockk {
      every { isLoggable(any()) } returns true
      justRun { log(any(), captureNullable(loggedThrowables), capture(loggedMessages)) }
    }

  // Saving always fails after recording, so every handler test also covers a broken store.
  private fun aCrashHandler(
    previousHandler: Thread.UncaughtExceptionHandler = givenPreviousHandler(),
    savedReports: MutableList<SanitizedCrashReport> = mutableListOf(),
    crashLogger: AppLogger = givenLoggerRecording(),
  ): PrivacySafeCrashHandler =
    PrivacySafeCrashHandler(
      previousHandler = previousHandler,
      appVersion = "1.0.0",
      onReport = { report: SanitizedCrashReport ->
        savedReports += report
        throw IllegalStateException("disk full")
      },
      logger = crashLogger,
      clockMs = { 999L },
    )
}
