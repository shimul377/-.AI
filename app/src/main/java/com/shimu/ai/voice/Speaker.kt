package com.shimu.ai.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

class Speaker(private val ctx: Context) {
    private var ready = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(ctx) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val r = tts?.setLanguage(Locale("bn", "BD"))
                ready = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                tts?.setSpeechRate(0.95f)
                tts?.setPitch(1.3f)
                val vs = tts?.voices?.filter { it.locale.language == "bn" }.orEmpty()
                val pick = vs.firstOrNull { it.name.contains("female", true) || it.name.contains("-bnc-", true) || it.name.contains("-bnd-", true) || it.name.endsWith("-network") }
                    ?: vs.firstOrNull { it.name.contains("bnd", true) || it.name.contains("bng-x-ban", true) }
                    ?: vs.firstOrNull()
                if (pick != null) tts?.setVoice(pick)
                if (!ready) {
                    Toast.makeText(ctx, "বাংলা ভয়েস পাওয়া যায়নি। Google Text-to-speech-এ বাংলা ভয়েস ডাউনলোড করুন।", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun speak(text: String) {
        if (ready) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shimu")
    }

    fun stop() { tts?.stop() }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
