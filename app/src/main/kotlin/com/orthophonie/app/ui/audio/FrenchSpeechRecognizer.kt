package com.orthophonie.app.ui.audio

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.ModelDownloadListener
import android.speech.RecognitionListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.orthophonie.app.R
import com.orthophonie.app.domain.logging.AppLog
import com.orthophonie.app.domain.logging.d
import com.orthophonie.app.domain.logging.w
import com.orthophonie.app.domain.morphosyntax.normalizeLanguageTag
import java.util.Locale

enum class SpeechEngineMode {
  ON_DEVICE,
  SYSTEM_OFFLINE_PREFERRED,
  UNAVAILABLE,
}

enum class SpeechRecognitionStatus {
  IDLE,
  LISTENING,
  PROCESSING,
  ERROR,
  PERMISSION_DENIED,
  UNAVAILABLE,
}

data class SpeechHypothesis(
  val text: String,
  val confidence: Float? = null,
)

/**
 * Ephemeral, in-memory snapshot of the latest speech recognition interaction.
 * Never persisted to disk or written to Android logs.
 */
data class SpeechRecognitionState(
  val engineMode: SpeechEngineMode = SpeechEngineMode.UNAVAILABLE,
  val status: SpeechRecognitionStatus = SpeechRecognitionStatus.IDLE,
  val requestedLocale: String = DEFAULT_LOCALE,
  val installedLocales: List<String> = emptyList(),
  val downloadableLocale: String? = null,
  val isModelDownloadPending: Boolean = false,
  val isLanguageSupportChecked: Boolean = false,
  val partialText: String = "",
  val hypotheses: List<SpeechHypothesis> = emptyList(),
  val rmsDb: Float = 0f,
  val lastErrorCode: Int? = null,
  val events: List<String> = emptyList(),
) {
  val isListening: Boolean
    get() = status == SpeechRecognitionStatus.LISTENING || status == SpeechRecognitionStatus.PROCESSING

  val bestTranscript: String?
    get() = hypotheses.firstOrNull()?.text?.takeIf { it.isNotBlank() }

  companion object {
    const val DEFAULT_LANGUAGE_CODE = "fr"
    const val DEFAULT_LOCALE = "fr-FR"
    const val MAX_EVENTS = 8
  }
}

@Stable
interface SpeechRecognizerClient {
  val state: SpeechRecognitionState

  fun startListening(onFinalResult: (String) -> Unit)

  fun stopListening()

  fun markPermissionDenied()

  fun clearSessionData()

  fun checkLanguageSupport() = Unit

  fun downloadModel() = Unit
}

/**
 * No-op client used in Compose previews and default test setups.
 */
object NoOpSpeechRecognizerClient : SpeechRecognizerClient {
  override val state: SpeechRecognitionState =
    SpeechRecognitionState(
      engineMode = SpeechEngineMode.ON_DEVICE,
      status = SpeechRecognitionStatus.IDLE,
    )

  override fun startListening(onFinalResult: (String) -> Unit) = Unit

  override fun stopListening() = Unit

  override fun markPermissionDenied() = Unit

  override fun clearSessionData() = Unit
}

/**
 * Thin wrapper around Android's built-in [SpeechRecognizer].
 * Prefers true on-device recognition on API 31+ when available; otherwise uses the system
 * recognizer with [RecognizerIntent.EXTRA_PREFER_OFFLINE] = true and surfaces the mode in state.
 *
 * Privacy invariant: no transcripts or audio are logged, cached, or persisted.
 */
class AndroidFrenchSpeechRecognizer(
  context: Context,
  private val languageCode: String = SpeechRecognitionState.DEFAULT_LANGUAGE_CODE,
  private val defaultLocale: String = SpeechRecognitionState.DEFAULT_LOCALE,
) : SpeechRecognizerClient {
  private val log = AppLog.logger<AndroidFrenchSpeechRecognizer>()
  private val appContext = context.applicationContext
  private var recognizer: SpeechRecognizer? = null
  private var activeCallback: ((String) -> Unit)? = null
  private var destroyed = false
  private var checkingSupport = false

  private val detectedMode: SpeechEngineMode =
    detectEngineMode(appContext).also { mode ->
      log.d { "Speech engine mode detected: $mode" }
    }

  override var state: SpeechRecognitionState by mutableStateOf(
    SpeechRecognitionState(
      engineMode = detectedMode,
      requestedLocale = defaultLocale,
      status =
        if (detectedMode == SpeechEngineMode.UNAVAILABLE) {
          SpeechRecognitionStatus.UNAVAILABLE
        } else {
          SpeechRecognitionStatus.IDLE
        },
    ),
  )
    private set

  private val listener =
    object : RecognitionListener {
      override fun onReadyForSpeech(params: Bundle?) {
        // Ignore late callbacks emitted after an error or stop so they cannot mask the failure.
        if (activeCallback == null) {
          updateState { it.copy(events = appendEvent(it.events, "onReadyForSpeech(ignored)")) }
          return
        }
        updateState {
          it.copy(
            status = SpeechRecognitionStatus.LISTENING,
            partialText = "",
            lastErrorCode = null,
            events = appendEvent(it.events, "onReadyForSpeech"),
          )
        }
      }

      override fun onBeginningOfSpeech() {
        if (activeCallback == null) return
        updateState {
          it.copy(events = appendEvent(it.events, "onBeginningOfSpeech"))
        }
      }

      override fun onRmsChanged(rmsdB: Float) {
        if (activeCallback == null) return
        updateState { it.copy(rmsDb = rmsdB) }
      }

      override fun onBufferReceived(buffer: ByteArray?) = Unit

      override fun onEndOfSpeech() {
        if (activeCallback == null) return
        updateState {
          it.copy(
            status = SpeechRecognitionStatus.PROCESSING,
            events = appendEvent(it.events, "onEndOfSpeech"),
          )
        }
      }

      override fun onError(error: Int) {
        log.w { "Recognition error (code=$error, active=${activeCallback != null})" }
        val hadActiveSession = activeCallback != null
        activeCallback = null
        if (shouldRecreateAfterError(error)) {
          destroyRecognizer()
        }
        if (!hadActiveSession) {
          updateState { it.copy(events = appendEvent(it.events, "onError($error)")) }
          return
        }
        updateState {
          it.copy(
            status = SpeechRecognitionStatus.ERROR,
            lastErrorCode = error,
            events = appendEvent(it.events, "onError($error)"),
          )
        }
        if (
          Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
          error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE &&
          !state.isLanguageSupportChecked
        ) {
          checkLanguageSupport()
        }
      }

      override fun onResults(results: Bundle?) {
        val callback = activeCallback ?: return
        activeCallback = null
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
        val scores = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
        val hypotheses =
          matches.mapIndexedNotNull { index, text ->
            val cleaned = text.trim()
            if (cleaned.isEmpty()) {
              null
            } else {
              val rawScore = scores?.getOrNull(index)
              val validScore = rawScore?.takeIf { it in 0f..1f }
              SpeechHypothesis(text = cleaned, confidence = validScore)
            }
          }

        updateState {
          it.copy(
            status = SpeechRecognitionStatus.IDLE,
            partialText = "",
            hypotheses = hypotheses,
            lastErrorCode = null,
            events = appendEvent(it.events, "onResults(count=${hypotheses.size})"),
          )
        }

        val best = hypotheses.firstOrNull()?.text
        if (best != null) {
          callback(best)
        }
      }

      override fun onPartialResults(partialResults: Bundle?) {
        if (activeCallback == null) return
        val partial =
          partialResults
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
        if (partial.isNotEmpty()) {
          updateState {
            it.copy(
              partialText = partial,
              events = appendEvent(it.events, "onPartialResults"),
            )
          }
        }
      }

      override fun onEvent(
        eventType: Int,
        params: Bundle?,
      ) {
        updateState {
          it.copy(events = appendEvent(it.events, "onEvent($eventType)"))
        }
      }
    }

  override fun startListening(onFinalResult: (String) -> Unit) {
    if (detectedMode == SpeechEngineMode.UNAVAILABLE) {
      updateState {
        it.copy(
          status = SpeechRecognitionStatus.UNAVAILABLE,
          events = appendEvent(it.events, "unavailable"),
        )
      }
      return
    }

    val instance =
      ensureRecognizer() ?: run {
        updateState {
          it.copy(
            status = SpeechRecognitionStatus.UNAVAILABLE,
            events = appendEvent(it.events, "createFailed"),
          )
        }
        return
      }

    activeCallback = onFinalResult
    val intent = createRecognizerIntent(state.requestedLocale)

    updateState {
      it.copy(
        status = SpeechRecognitionStatus.LISTENING,
        partialText = "",
        lastErrorCode = null,
        events = appendEvent(it.events, "startListening"),
      )
    }
    try {
      instance.startListening(intent)
    } catch (e: SecurityException) {
      log.w(e) { "RECORD_AUDIO permission denied while starting recognizer" }
      activeCallback = null
      markPermissionDenied()
    } catch (e: Exception) {
      log.w(e) { "Failed to start speech recognizer" }
      activeCallback = null
      destroyRecognizer()
      updateState {
        it.copy(
          status = SpeechRecognitionStatus.ERROR,
          lastErrorCode = SpeechRecognizer.ERROR_CLIENT,
          events = appendEvent(it.events, "startException"),
        )
      }
    }
  }

  override fun stopListening() {
    if (activeCallback == null && !state.isListening) return
    activeCallback = null
    try {
      recognizer?.stopListening()
    } catch (e: Exception) {
      log.w(e) { "Failed to stop speech recognizer cleanly" }
      // Safe to ignore if service already disconnected.
    }
    updateState {
      it.copy(
        status =
          if (detectedMode == SpeechEngineMode.UNAVAILABLE) {
            SpeechRecognitionStatus.UNAVAILABLE
          } else {
            SpeechRecognitionStatus.IDLE
          },
        events = appendEvent(it.events, "stopListening"),
      )
    }
  }

  override fun markPermissionDenied() {
    activeCallback = null
    updateState {
      it.copy(
        status = SpeechRecognitionStatus.PERMISSION_DENIED,
        events = appendEvent(it.events, "permissionDenied"),
      )
    }
  }

  override fun clearSessionData() {
    updateState {
      it.copy(
        partialText = "",
        hypotheses = emptyList(),
        rmsDb = 0f,
        lastErrorCode = null,
        events = emptyList(),
        status =
          if (it.engineMode == SpeechEngineMode.UNAVAILABLE) {
            SpeechRecognitionStatus.UNAVAILABLE
          } else if (it.isListening) {
            it.status
          } else {
            SpeechRecognitionStatus.IDLE
          },
      )
    }
  }

  override fun checkLanguageSupport() {
    if (
      destroyed ||
      checkingSupport ||
      detectedMode != SpeechEngineMode.ON_DEVICE ||
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    ) {
      return
    }
    val instance = ensureRecognizer() ?: return
    checkingSupport = true
    checkRecognitionSupportApi33(instance)
  }

  override fun downloadModel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val ready = !destroyed && !state.isModelDownloadPending && detectedMode == SpeechEngineMode.ON_DEVICE
      val locale = if (ready) state.downloadableLocale else null
      val instance = if (locale != null) ensureRecognizer() else null
      if (locale != null && instance != null) {
        triggerModelDownloadApi33(instance, locale)
      }
    }
  }

  fun destroy() {
    destroyed = true
    activeCallback = null
    destroyRecognizer()
  }

  @RequiresApi(Build.VERSION_CODES.TIRAMISU)
  private fun checkRecognitionSupportApi33(instance: SpeechRecognizer) {
    val intent = createRecognizerIntent(state.requestedLocale)
    try {
      instance.checkRecognitionSupport(
        intent,
        ContextCompat.getMainExecutor(appContext),
        object : RecognitionSupportCallback {
          override fun onSupportResult(support: RecognitionSupport) {
            checkingSupport = false
            if (destroyed) return
            val deviceTag = Locale.getDefault().toLanguageTag()
            val installed = filterLocalesForLanguage(support.installedOnDeviceLanguages, languageCode)
            val pending = filterLocalesForLanguage(support.pendingOnDeviceLanguages, languageCode)
            val supported = filterLocalesForLanguage(support.supportedOnDeviceLanguages, languageCode)
            val chosenInstalled = selectLocaleForLanguage(installed, languageCode, defaultLocale, deviceTag)
            val chosenPending = selectLocaleForLanguage(pending, languageCode, defaultLocale, deviceTag)
            val chosenDownloadable =
              if (chosenInstalled == null) {
                chosenPending ?: selectLocaleForLanguage(supported, languageCode, defaultLocale, deviceTag)
              } else {
                null
              }
            updateState {
              it.copy(
                requestedLocale = chosenInstalled ?: chosenDownloadable ?: defaultLocale,
                installedLocales = installed,
                downloadableLocale = chosenDownloadable,
                isModelDownloadPending = chosenInstalled == null && chosenPending != null,
                isLanguageSupportChecked = true,
                events =
                  appendEvent(
                    it.events,
                    "support($languageCode=${installed.size},dl=${chosenDownloadable ?: "none"})",
                  ),
              )
            }
          }

          override fun onError(error: Int) {
            checkingSupport = false
            if (destroyed) return
            updateState {
              it.copy(
                isLanguageSupportChecked = true,
                events = appendEvent(it.events, "supportError($error)"),
              )
            }
          }
        },
      )
    } catch (e: Exception) {
      log.w(e) { "Failed to check speech recognition language support" }
      checkingSupport = false
    }
  }

  @RequiresApi(Build.VERSION_CODES.TIRAMISU)
  private fun triggerModelDownloadApi33(
    instance: SpeechRecognizer,
    locale: String,
  ) {
    val intent = createRecognizerIntent(locale)
    updateState {
      it.copy(
        isModelDownloadPending = true,
        events = appendEvent(it.events, "downloadModel($locale)"),
      )
    }
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        instance.triggerModelDownload(
          intent,
          ContextCompat.getMainExecutor(appContext),
          object : ModelDownloadListener {
            override fun onProgress(completedPercent: Int) = Unit

            override fun onSuccess() {
              if (destroyed) return
              updateState {
                it.copy(
                  isModelDownloadPending = false,
                  isLanguageSupportChecked = false,
                  events = appendEvent(it.events, "downloadSuccess($locale)"),
                )
              }
              checkLanguageSupport()
            }

            override fun onScheduled() {
              if (destroyed) return
              updateState {
                it.copy(events = appendEvent(it.events, "downloadScheduled($locale)"))
              }
            }

            override fun onError(error: Int) {
              if (destroyed) return
              updateState {
                it.copy(
                  isModelDownloadPending = false,
                  status = SpeechRecognitionStatus.ERROR,
                  lastErrorCode = error,
                  events = appendEvent(it.events, "downloadError($error)"),
                )
              }
            }
          },
        )
      } else {
        instance.triggerModelDownload(intent)
      }
    } catch (e: Exception) {
      log.w(e) { "Failed to trigger speech model download (locale=$locale)" }
      updateState {
        it.copy(
          isModelDownloadPending = false,
          events = appendEvent(it.events, "downloadException"),
        )
      }
    }
  }

  private fun createRecognizerIntent(locale: String): Intent =
    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale)
      putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
      putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, MAX_HYPOTHESES)
      putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
    }

  private fun ensureRecognizer(): SpeechRecognizer? {
    recognizer?.let { return it }
    val created =
      try {
        if (detectedMode == SpeechEngineMode.ON_DEVICE && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
        } else {
          SpeechRecognizer.createSpeechRecognizer(appContext)
        }
      } catch (e: Exception) {
        log.w(e) { "Failed to create speech recognizer instance (mode=$detectedMode)" }
        null
      } ?: return null
    created.setRecognitionListener(listener)
    recognizer = created
    return created
  }

  private fun destroyRecognizer() {
    try {
      recognizer?.cancel()
      recognizer?.destroy()
    } catch (e: Exception) {
      log.w(e) { "Failed to destroy speech recognizer cleanly" }
      // Safe cleanup if service already detached.
    }
    recognizer = null
  }

  private fun updateState(transform: (SpeechRecognitionState) -> SpeechRecognitionState) {
    state = transform(state)
  }

  private fun appendEvent(
    events: List<String>,
    event: String,
  ): List<String> = (events + event).takeLast(SpeechRecognitionState.MAX_EVENTS)

  private companion object {
    const val MAX_HYPOTHESES = 5

    fun detectEngineMode(context: Context): SpeechEngineMode =
      when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
          SpeechRecognizer.isOnDeviceRecognitionAvailable(context) -> {
          SpeechEngineMode.ON_DEVICE
        }

        SpeechRecognizer.isRecognitionAvailable(context) -> {
          SpeechEngineMode.SYSTEM_OFFLINE_PREFERRED
        }

        else -> {
          SpeechEngineMode.UNAVAILABLE
        }
      }

    fun shouldRecreateAfterError(error: Int): Boolean {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (
          error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
          error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE
        ) {
          return true
        }
      }
      return error == SpeechRecognizer.ERROR_CLIENT ||
        error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
    }
  }
}

internal fun filterLocalesForLanguage(
  languages: List<String>,
  languageCode: String,
): List<String> {
  val primary = normalizeLanguageTag(languageCode).substringBefore('-')
  if (primary.isEmpty()) return emptyList()
  return languages.filter { tag ->
    val normalized = normalizeLanguageTag(tag)
    normalized == primary || normalized.startsWith("$primary-")
  }
}

internal fun selectLocaleForLanguage(
  languages: List<String>,
  languageCode: String,
  preferredLocaleTag: String? = null,
  deviceLocaleTag: String? = null,
): String? {
  val primary = normalizeLanguageTag(languageCode).substringBefore('-')
  val matching = filterLocalesForLanguage(languages, primary)
  val normalizedDevice = deviceLocaleTag?.let(::normalizeLanguageTag)
  val deviceMatch =
    normalizedDevice
      ?.takeIf { it == primary || it.startsWith("$primary-") }
      ?.let { target -> matching.firstOrNull { normalizeLanguageTag(it) == target } }
  val preferredMatch =
    preferredLocaleTag
      ?.let(::normalizeLanguageTag)
      ?.let { target -> matching.firstOrNull { normalizeLanguageTag(it) == target } }
  return deviceMatch ?: preferredMatch ?: matching.firstOrNull()
}

internal fun filterFrenchLocales(languages: List<String>): List<String> =
  filterLocalesForLanguage(languages, SpeechRecognitionState.DEFAULT_LANGUAGE_CODE)

internal fun selectFrenchLocale(
  languages: List<String>,
  deviceLocaleTag: String? = null,
): String? =
  selectLocaleForLanguage(
    languages = languages,
    languageCode = SpeechRecognitionState.DEFAULT_LANGUAGE_CODE,
    preferredLocaleTag = SpeechRecognitionState.DEFAULT_LOCALE,
    deviceLocaleTag = deviceLocaleTag,
  )

@StringRes
fun speechErrorMessageRes(errorCode: Int): Int {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    when (errorCode) {
      SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED -> return R.string.guess_who_voice_error_language_not_supported
      SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> return R.string.guess_who_voice_error_language_unavailable
    }
  }
  return when (errorCode) {
    SpeechRecognizer.ERROR_AUDIO -> R.string.guess_who_voice_error_audio
    SpeechRecognizer.ERROR_CLIENT -> R.string.guess_who_voice_error_client
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> R.string.guess_who_voice_error_insufficient_permissions
    SpeechRecognizer.ERROR_NETWORK -> R.string.guess_who_voice_error_network
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> R.string.guess_who_voice_error_network_timeout
    SpeechRecognizer.ERROR_NO_MATCH -> R.string.guess_who_voice_error_no_match
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> R.string.guess_who_voice_error_recognizer_busy
    SpeechRecognizer.ERROR_SERVER -> R.string.guess_who_voice_error_server
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> R.string.guess_who_voice_error_speech_timeout
    else -> R.string.guess_who_voice_error_unknown
  }
}

@Composable
fun rememberSpeechRecognizer(
  languageCode: String,
  defaultLocale: String,
): SpeechRecognizerClient {
  val context = LocalContext.current
  val client =
    remember(context, languageCode, defaultLocale) {
      AndroidFrenchSpeechRecognizer(
        context = context,
        languageCode = languageCode,
        defaultLocale = defaultLocale,
      )
    }
  DisposableEffect(client) {
    onDispose { client.destroy() }
  }
  return client
}

@Composable
fun rememberFrenchSpeechRecognizer(): SpeechRecognizerClient =
  rememberSpeechRecognizer(
    languageCode = SpeechRecognitionState.DEFAULT_LANGUAGE_CODE,
    defaultLocale = SpeechRecognitionState.DEFAULT_LOCALE,
  )
