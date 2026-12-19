package es.enylrad.argus.trial

import android.content.Context
import android.speech.tts.TextToSpeech

/** Says what to do: with the eyes closed nobody can read it. */
class Voice(private val context: Context) {
    private val speech = TextToSpeech(context) { isReady = it == TextToSpeech.SUCCESS }

    @Volatile
    private var isReady = false

    fun say(text: String) {
        if (!isReady) return
        // The engine speaks the language of the phone, and the app can be in another one.
        speech.language = context.resources.configuration.locales[0]
        speech.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
    }
}
