package com.orthophonie.app

import android.app.Application
import com.orthophonie.app.data.logging.AndroidLogSink
import com.orthophonie.app.domain.logging.AppLog
import com.orthophonie.app.domain.logging.LogLevel
import com.orthophonie.app.domain.logging.i

class OrthophonApplication : Application() {
  private val log = AppLog.logger<OrthophonApplication>()

  override fun onCreate() {
    super.onCreate()
    val minLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
    AppLog.install(AndroidLogSink(minLevel = minLevel))
    log.i { "Application started (debug=${BuildConfig.DEBUG}, version=${BuildConfig.VERSION_NAME})" }
  }
}
