package com.shimu.ai.voice

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class Listener(private val ctx: Context, private val onText: (String) -> Unit, private val onError: (String) -> Unit) {
    private var rec: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())

    // (Google সার্ভিস সরাসরি?, ভাষা)
    private val attempts = listOf(
        Pair(false, "bn-BD"),
        Pair(true, "bn-BD"),
        Pair(false, "bn-IN"),
        Pair(false, "bn")
    )

    fun start() {
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            onError("এই ফোনে ভয়েস শোনার সুবিধা নেই")
            return
        }
        run(0)
    }

    private fun run(idx: Int) {
        rec?.destroy()
        rec = null
        val (useGoogle, tag) = attempts[idx]
        val r = if (useGoogle) {
            try {
                SpeechRecognizer.createSpeechRecognizer(
                    ctx,
                    ComponentName(
                        "com.google.android.googlequicksearchbox",
                        "com.google.android.voicesearch.serviceapi.GoogleRecognitionService"
                    )
                )
            } catch (e: Exception) {
                SpeechRecognizer.createSpeechRecognizer(ctx)
            }
        } else {
            SpeechRecognizer.createSpeechRecognizer(ctx)
        }
        rec = r
        r.setRecognitionListener(object : RecognitionListener {
            override fun onResults(b: Bundle?) {
                val t = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (t.isNullOrBlank()) onError("কিছু শুনতে পাইনি") else onText(t)
            }
            override fun onError(e: Int) {
                val retry = (e == 11 || e == 12 || e == 13) && idx + 1 < attempts.size
                if (retry) {
                    handler.post { run(idx + 1) }
                } else {
                    val msg = when (e) {
                        7, 6 -> "কিছু শুনতে পাইনি, আবার বলুন"
                        9 -> "মাইকের অনুমতি দিতে হবে"
                        2, 3 -> "ইন্টারনেট বা মাইকের সমস্যা (কোড $e)"
                        else -> "শুনতে সমস্যা হয়েছে (কোড $e)"
                    }
                    onError(msg)
                }
            }
            override fun onReadyForSpeech(p: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(v: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(p: Bundle?) {}
            override fun onEvent(t: Int, p: Bundle?) {}
        })
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, tag)
        r.startListening(i)
    }

    fun destroy() { rec?.destroy() }
}
