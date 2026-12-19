package es.enylrad.argus.trial

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech

/** Says what to do: with the eyes closed nobody can read it. */
class Voice(private val context: Context) {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val tones = ToneGenerator(AudioManager.STREAM_MUSIC, ToneGenerator.MAX_VOLUME)
    private val speech = TextToSpeech(context) { isReady = it == TextToSpeech.SUCCESS }

    @Volatile
    private var isReady = false

    val isSilent: Boolean get() = audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0

    fun say(text: String) {
        if (!isReady) return
        // The engine speaks the language of the phone, and the app can be in another one.
        speech.language = context.resources.configuration.locales[0]
        speech.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
    }

    /** Sooner and clearer than a word. */
    fun beepTwice() {
        tones.startTone(ToneGenerator.TONE_PROP_BEEP2)
    }
}
