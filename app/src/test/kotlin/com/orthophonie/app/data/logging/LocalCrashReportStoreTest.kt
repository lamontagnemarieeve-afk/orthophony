package com.orthophonie.app.data.logging

import com.orthophonie.app.domain.logging.SanitizedCrashReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LocalCrashReportStoreTest {
  @get:Rule
  val tempFolder = TemporaryFolder()

  @Test
  fun saveReadOverwriteAndClear_workLazily() {
    var providerCalls = 0
    val store =
      LocalCrashReportStore(
        directoryProvider = {
          providerCalls++
          tempFolder.root
        },
      )

    // Construction must not touch the filesystem (StrictMode-safe on Application.onCreate()).
    assertEquals(0, providerCalls)
    assertNull(store.readLatest())

    val first =
      SanitizedCrashReport(
        timestampMs = 1L,
        appVersion = "1.0.0",
        threadName = "main",
        exceptionType = "java.lang.RuntimeException",
        causeTypes = emptyList(),
        stackFrames = listOf("com.orthophonie.app.A.b(A.kt:10)"),
      )
    val second = first.copy(timestampMs = 2L, exceptionType = "java.lang.IllegalStateException")

    store.save(first)
    store.save(second)

    val saved = store.readLatest()
    assertNotNull(saved)
    assertTrue(saved!!.contains("timestampMs=2"))
    assertTrue(saved.contains("exception=java.lang.IllegalStateException"))
    assertFalse(saved.contains("RuntimeException"))

    store.clear()
    assertNull(store.readLatest())
  }
}
