package com.orthophonie.app

import android.app.Application
import android.os.StrictMode
import com.orthophonie.app.data.logging.AndroidLogSink
import com.orthophonie.app.domain.logging.AppLog
import com.orthophonie.app.domain.logging.LogLevel
import com.orthophonie.app.domain.logging.i

class OrthophonApplication : Application() {
  private val log = AppLog.logger<OrthophonApplication>()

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
    log.i { "Application started (debug=${BuildConfig.DEBUG}, version=${BuildConfig.VERSION_NAME})" }
  }
}
