package es.enylrad.argus.trial

import android.content.Context
import android.speech.tts.TextToSpeech

/** Says what to do: with the eyes closed nobody can read it. */
class Voice(context: Context) {
    private val speech = TextToSpeech(context) { isReady = it == TextToSpeech.SUCCESS }

    @Volatile
    private var isReady = false

    fun say(text: String) {
        if (isReady) speech.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
    }
}
