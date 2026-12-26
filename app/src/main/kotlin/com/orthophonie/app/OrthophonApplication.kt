package com.orthophonie.app

import android.app.Application
import android.os.StrictMode
import com.orthophonie.app.data.logging.AndroidLogSink
import com.orthophonie.app.data.logging.LocalCrashReportStore
import com.orthophonie.app.domain.logging.AppLog
import com.orthophonie.app.domain.logging.LogLevel
import com.orthophonie.app.domain.logging.PrivacySafeCrashHandler
import com.orthophonie.app.domain.logging.RingBufferLogSink
import com.orthophonie.app.domain.logging.i

class OrthophonApplication : Application() {
  private val log = AppLog.logger<OrthophonApplication>()

  /** In-memory log ring buffer installed in debug builds only; null in release builds. */
  var debugLogBuffer: RingBufferLogSink? = null
    private set

  /** Local sanitized crash report store backed lazily by [getNoBackupFilesDir]. */
  val crashReportStore: LocalCrashReportStore =
    LocalCrashReportStore(directoryProvider = { noBackupFilesDir })

  /** Process-wide manual DI container created lazily with application context only. */
  val appContainer: AppContainer by lazy { createAppContainer(this) }

  override fun onCreate() {
    super.onCreate()
    if (BuildConfig.DEBUG) {
      StrictMode.setThreadPolicy(
        StrictMode.ThreadPolicy
          .Builder()
          .detectDiskReads()
          .detectDiskWrites()
          .detectNetwork()
          .penaltyLog()
          .build(),
      )
    }
    val minLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
    AppLog.install(AndroidLogSink(minLevel = minLevel))
    if (BuildConfig.DEBUG) {
      val buffer = RingBufferLogSink(minLevel = LogLevel.DEBUG)
      debugLogBuffer = buffer
      AppLog.install(buffer)
    }
    installCrashHandler()
    log.i { "Application started (debug=${BuildConfig.DEBUG}, version=${BuildConfig.VERSION_NAME})" }
  }

  private fun installCrashHandler() {
    val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
    if (previousHandler is PrivacySafeCrashHandler) return
    Thread.setDefaultUncaughtExceptionHandler(
      PrivacySafeCrashHandler(
        previousHandler = previousHandler,
        appVersion = BuildConfig.VERSION_NAME,
        onReport = crashReportStore::save,
      ),
    )
  }
}
