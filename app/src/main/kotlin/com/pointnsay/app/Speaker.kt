package com.pointnsay.app

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pointnsay.core.Direction
import java.util.Locale

/**
 * Speaks words with the phone's built-in text-to-speech. Prototype only: PRD section 5 calls for
 * recorded native audio before release. Whether an Urdu voice exists depends on the phone.
 */
class Speaker(context: Context) {
    private var ready by mutableStateOf(false)
    private val tts: TextToSpeech =
        TextToSpeech(context.applicationContext) { status -> ready = status == TextToSpeech.SUCCESS }

    fun canSpeak(direction: Direction): Boolean =
        ready && tts.isLanguageAvailable(localeFor(direction)) >= TextToSpeech.LANG_AVAILABLE

    /** Speaks [text] in the language being learned. Returns false when the phone has no voice for it. */
    fun speak(
        text: String,
        direction: Direction,
    ): Boolean {
        if (!canSpeak(direction)) return false
        tts.language = localeFor(direction)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "word")
        return true
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }

    private fun localeFor(direction: Direction): Locale =
        if (direction == Direction.LEARN_URDU) Locale.forLanguageTag("ur") else Locale.ENGLISH
}
