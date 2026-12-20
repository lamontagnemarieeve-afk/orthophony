package com.orthophonie.app.ui.audio

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.orthophonie.app.R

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
) : SpeechRecognizerClient {
  private val appContext = context.applicationContext
  private var recognizer: SpeechRecognizer? = null
  private var activeCallback: ((String) -> Unit)? = null

  private val detectedMode: SpeechEngineMode = detectEngineMode(appContext)

  override var state: SpeechRecognitionState by mutableStateOf(
    SpeechRecognitionState(
      engineMode = detectedMode,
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
        updateState {
          it.copy(events = appendEvent(it.events, "onBeginningOfSpeech"))
        }
      }

      override fun onRmsChanged(rmsdB: Float) {
        updateState { it.copy(rmsDb = rmsdB) }
      }

      override fun onBufferReceived(buffer: ByteArray?) = Unit

      override fun onEndOfSpeech() {
        updateState {
          it.copy(
            status = SpeechRecognitionStatus.PROCESSING,
            events = appendEvent(it.events, "onEndOfSpeech"),
          )
        }
      }

      override fun onError(error: Int) {
        activeCallback = null
        val shouldRecreate =
          error == SpeechRecognizer.ERROR_CLIENT ||
            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY
        if (shouldRecreate) {
          destroyRecognizer()
        }
        updateState {
          it.copy(
            status = SpeechRecognitionStatus.ERROR,
            lastErrorCode = error,
            events = appendEvent(it.events, "onError($error)"),
          )
        }
      }

      override fun onResults(results: Bundle?) {
        val callback = activeCallback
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
        if (best != null && callback != null) {
          callback(best)
        }
      }

      override fun onPartialResults(partialResults: Bundle?) {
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

    val instance = ensureRecognizer() ?: run {
      updateState {
        it.copy(
          status = SpeechRecognitionStatus.UNAVAILABLE,
          events = appendEvent(it.events, "createFailed"),
        )
      }
      return
    }

    activeCallback = onFinalResult
    val intent =
      Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, SpeechRecognitionState.DEFAULT_LOCALE)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, SpeechRecognitionState.DEFAULT_LOCALE)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, MAX_HYPOTHESES)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
      }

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
    } catch (_: SecurityException) {
      activeCallback = null
      markPermissionDenied()
    } catch (_: Exception) {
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
    activeCallback = null
    try {
      recognizer?.stopListening()
    } catch (_: Exception) {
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

  fun destroy() {
    activeCallback = null
    destroyRecognizer()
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
      } catch (_: Exception) {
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
    } catch (_: Exception) {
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
          SpeechRecognizer.isOnDeviceRecognitionAvailable(context) ->
          SpeechEngineMode.ON_DEVICE
        SpeechRecognizer.isRecognitionAvailable(context) ->
          SpeechEngineMode.SYSTEM_OFFLINE_PREFERRED
        else -> SpeechEngineMode.UNAVAILABLE
      }
  }
}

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
fun rememberFrenchSpeechRecognizer(): SpeechRecognizerClient {
  val context = LocalContext.current
  val client = remember(context) { AndroidFrenchSpeechRecognizer(context) }
  DisposableEffect(client) {
    onDispose { client.destroy() }
  }
  return client
}
