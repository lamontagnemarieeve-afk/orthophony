package com.orthophonie.app.ui.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Abstraction for local French spoken-word prompts (`modality.spoken_audio`).
 */
@Stable
interface SpeechPrompter {
  val isAvailable: Boolean

  fun speak(text: String)
}

/**
 * Fallback no-op prompter for Compose previews and deterministic UI tests.
 */
object NoOpSpeechPrompter : SpeechPrompter {
  override val isAvailable: Boolean = true

  override fun speak(text: String) = Unit
}

/**
 * Built-in Android [TextToSpeech] wrapper configured for paced French output.
 */
class AndroidFrenchTtsPrompter(
  context: Context,
) : SpeechPrompter {
  override var isAvailable: Boolean by mutableStateOf(false)
    private set

  private var isReady: Boolean = false
  private var pendingText: String? = null
  private var tts: TextToSpeech? = null

  init {
    tts =
      TextToSpeech(context.applicationContext) { status ->
        val engine = tts
        if (status != TextToSpeech.SUCCESS || engine == null) {
          isReady = false
          isAvailable = false
          return@TextToSpeech
        }

        val langStatus = engine.setLanguage(Locale.FRENCH)
        val supported =
          langStatus != TextToSpeech.LANG_MISSING_DATA &&
            langStatus != TextToSpeech.LANG_NOT_SUPPORTED
        isReady = supported
        isAvailable = supported
        if (supported) {
          engine.setSpeechRate(PACED_SPEECH_RATE)
          pendingText?.let { queued ->
            pendingText = null
            speakNow(engine, queued)
          }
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

  fun shutdown() {
    pendingText = null
    isReady = false
    isAvailable = false
    tts?.stop()
    tts?.shutdown()
    tts = null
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
fun rememberFrenchSpeechPrompter(): SpeechPrompter {
  val context = LocalContext.current
  val prompter = remember(context) { AndroidFrenchTtsPrompter(context) }
  DisposableEffect(prompter) {
    onDispose { prompter.shutdown() }
  }
  return prompter
}
