package com.orthophonie.app.data.logging

import com.orthophonie.app.domain.logging.SanitizedCrashReport
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LocalCrashReportStoreTest {
  @get:Rule
  val crashFolder: TemporaryFolder = TemporaryFolder()

  // Construction must not touch the filesystem (StrictMode-safe on Application.onCreate()).
  @Test
  fun `Given app startup, When the crash report store is created, Then its folder is not looked up`() {
    // Arrange
    var folderLookups: Int = 0

    // Act
    LocalCrashReportStore(
      directoryProvider = {
        folderLookups++
        crashFolder.root
      },
    )

    // Assert
    folderLookups shouldBe 0
  }

  @Test
  fun `Given no saved crash report, When the latest report is read, Then there is none`() {
    // Arrange
    val crashReportStore: LocalCrashReportStore = aCrashReportStore()

    // Act
    val latestReport: String? = crashReportStore.readLatest()

    // Assert
    latestReport.shouldBeNull()
  }

  @Test
  fun `Given a saved crash report, When a newer one is saved, Then only the newer one is read back`() {
    // Arrange
    val crashReportStore: LocalCrashReportStore = aCrashReportStore()
    val olderReport: SanitizedCrashReport = aCrashReport(1L, "java.lang.RuntimeException")
    val newerReport: SanitizedCrashReport = aCrashReport(2L, "java.lang.IllegalStateException")
    crashReportStore.save(olderReport)

    // Act
    crashReportStore.save(newerReport)

    // Assert
    val latestReport: String = crashReportStore.readLatest().shouldNotBeNull()
    latestReport shouldContain "timestampMs=2"
    latestReport shouldContain "exception=java.lang.IllegalStateException"
    latestReport shouldNotContain "RuntimeException"
  }

  @Test
  fun `Given a saved crash report, When the store is cleared, Then there is no report`() {
    // Arrange
    val crashReportStore: LocalCrashReportStore = aCrashReportStore()
    crashReportStore.save(aCrashReport(1L, "java.lang.RuntimeException"))

    // Act
    crashReportStore.clear()

    // Assert
    crashReportStore.readLatest().shouldBeNull()
  }

  private fun aCrashReportStore(): LocalCrashReportStore =
    LocalCrashReportStore(directoryProvider = { crashFolder.root })

  private fun aCrashReport(
    timestampMs: Long,
    exceptionType: String,
  ): SanitizedCrashReport =
    SanitizedCrashReport(
      timestampMs = timestampMs,
      appVersion = "1.0.0",
      threadName = "main",
      exceptionType = exceptionType,
      causeTypes = emptyList(),
      stackFrames = listOf("com.orthophonie.app.A.b(A.kt:10)"),
    )
}
