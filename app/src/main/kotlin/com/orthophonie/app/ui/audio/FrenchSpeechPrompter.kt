package com.orthophonie.app.ui.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.orthophonie.app.domain.logging.AppLog
import com.orthophonie.app.domain.logging.d
import com.orthophonie.app.domain.logging.w
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume

/** Gives up on an engine that never reports back, so a screen waiting on speech cannot stay stuck. */
private const val SPEECH_TIMEOUT_MS = 10_000L

/**
 * Abstraction for local spoken-word prompts (`modality.spoken_audio`).
 */
@Stable
interface SpeechPrompter {
  val isAvailable: Boolean

  fun speak(text: String)

  /** Speaks [text], then reports on [onFinished] whether it was said to the end. */
  fun speak(
    text: String,
    onFinished: (Boolean) -> Unit,
  ) {
    speak(text)
    onFinished(true)
  }

  fun release() = Unit
}

/**
 * Says [texts] one at a time, pausing [pauseMs] before the first and after each one.
 *
 * Returns false as soon as one is not said to the end within [timeoutMs].
 */
suspend fun SpeechPrompter.speakInTurn(
  texts: List<String>,
  pauseMs: Long,
  timeoutMs: Long = SPEECH_TIMEOUT_MS,
  onSpeak: (index: Int) -> Unit,
): Boolean {
  delay(pauseMs)
  return texts.indices.all { index ->
    onSpeak(index)
    val heard = withTimeoutOrNull(timeoutMs) { speakAndAwait(texts[index]) } == true
    if (heard) delay(pauseMs)
    heard
  }
}

private suspend fun SpeechPrompter.speakAndAwait(text: String): Boolean =
  suspendCancellableCoroutine { continuation ->
    speak(text) { heard -> if (continuation.isActive) continuation.resume(heard) }
  }

/**
 * Fallback no-op prompter for Compose previews and deterministic UI tests.
 */
object NoOpSpeechPrompter : SpeechPrompter {
  override val isAvailable: Boolean = true

  override fun speak(text: String) = Unit
}

/**
 * Built-in Android [TextToSpeech] wrapper configured for paced output in [locale].
 */
class AndroidFrenchTtsPrompter(
  context: Context,
  private val locale: Locale = Locale.FRENCH,
) : SpeechPrompter {
  private val log = AppLog.logger<AndroidFrenchTtsPrompter>()

  override var isAvailable: Boolean by mutableStateOf(false)
    private set

  private var isReady: Boolean = false
  private var pendingText: String? = null
  private var tts: TextToSpeech? = null
  private val awaiting = ConcurrentHashMap<String, (Boolean) -> Unit>()
  private val utteranceCount = AtomicInteger()

  private val progressListener =
    object : UtteranceProgressListener() {
      override fun onStart(utteranceId: String?) = Unit

      override fun onDone(utteranceId: String?) = finish(utteranceId, heard = true)

      @Deprecated("Deprecated in Java")
      override fun onError(utteranceId: String?) = finish(utteranceId, heard = false)

      override fun onStop(
        utteranceId: String?,
        interrupted: Boolean,
      ) = finish(utteranceId, heard = false)
    }

  init {
    tts =
      TextToSpeech(context.applicationContext) { status ->
        val engine = tts
        if (status != TextToSpeech.SUCCESS || engine == null) {
          log.w { "TTS initialization failed (status=$status)" }
          isReady = false
          isAvailable = false
          return@TextToSpeech
        }

        val langStatus = engine.setLanguage(locale)
        val supported =
          langStatus != TextToSpeech.LANG_MISSING_DATA &&
            langStatus != TextToSpeech.LANG_NOT_SUPPORTED
        isReady = supported
        isAvailable = supported
        if (supported) {
          log.d { "TTS ready for locale=${locale.toLanguageTag()}" }
          engine.setSpeechRate(PACED_SPEECH_RATE)
          engine.setOnUtteranceProgressListener(progressListener)
          pendingText?.let { queued ->
            pendingText = null
            speakNow(engine, queued)
          }
        } else {
          log.w { "TTS language unavailable (locale=${locale.toLanguageTag()}, langStatus=$langStatus)" }
        }
      }
  }

  override fun speak(text: String) {
    val engine = tts ?: return
    if (!isReady) {
      pendingText = text
      return
    }
    if (!isAvailable) return
    speakNow(engine, text)
  }

  override fun speak(
    text: String,
    onFinished: (Boolean) -> Unit,
  ) {
    val engine = tts
    if (engine == null || !isAvailable) {
      onFinished(false)
      return
    }
    val utteranceId = "$UTTERANCE_ID-${utteranceCount.incrementAndGet()}"
    awaiting[utteranceId] = onFinished
    if (engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId) != TextToSpeech.SUCCESS) {
      finish(utteranceId, heard = false)
    }
  }

  override fun release() = shutdown()

  fun shutdown() {
    pendingText = null
    isReady = false
    isAvailable = false
    tts?.stop()
    tts?.shutdown()
    tts = null
    awaiting.clear()
  }

  private fun finish(
    utteranceId: String?,
    heard: Boolean,
  ) {
    utteranceId?.let { awaiting.remove(it) }?.invoke(heard)
  }

  private fun speakNow(
    engine: TextToSpeech,
    text: String,
  ) {
    engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
  }

  private companion object {
    const val PACED_SPEECH_RATE = 0.9f
    const val UTTERANCE_ID = "lexicon_prompt"
  }
}

@Composable
fun rememberSpeechPrompter(
  localeTag: String,
  factory: (localeTag: String) -> SpeechPrompter,
): SpeechPrompter {
  val prompter = remember(localeTag, factory) { factory(localeTag) }
  DisposableEffect(prompter) {
    onDispose { prompter.release() }
  }
  return prompter
}
