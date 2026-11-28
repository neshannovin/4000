package com.alisohrabi.essential4000.tts

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Wrapper around Android TextToSpeech.
 * All state changes are posted to the main thread so Compose can observe them safely.
 */
class Speaker(context: Context) : TextToSpeech.OnInitListener {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null

    var isReady by mutableStateOf(false)
        private set
    var problem by mutableStateOf<String?>(null)
        private set
    var speakingId by mutableStateOf<String?>(null)
        private set

    var rate: Float = 0.9f

    var accentUk: Boolean = false
        set(value) {
            field = value
            if (isReady) applyLanguage()
        }

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        mainHandler.post {
            val engine = tts
            if (status == TextToSpeech.SUCCESS && engine != null) {
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        mainHandler.post { speakingId = utteranceId }
                    }

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post { if (speakingId == utteranceId) speakingId = null }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post { if (speakingId == utteranceId) speakingId = null }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        mainHandler.post { if (speakingId == utteranceId) speakingId = null }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        mainHandler.post { if (speakingId == utteranceId) speakingId = null }
                    }
                })
                isReady = true
                applyLanguage()
            } else {
                problem = "موتور تبدیل متن به گفتار پیدا نشد. لطفاً «Speech Services by Google» را از گوگل‌پلی نصب یا فعال کنید."
            }
        }
    }

    private fun applyLanguage() {
        val engine = tts ?: return
        val locale = if (accentUk) Locale.UK else Locale.US
        val result = engine.setLanguage(locale)
        problem = if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            "دادهٔ صوتی زبان انگلیسی روی گوشی نصب نیست. روی «نصب دادهٔ صوتی» بزنید."
        } else {
            null
        }
    }

    fun speak(text: String, id: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (!isReady) return
        engine.setSpeechRate(if (slow) (rate * 0.55f).coerceAtLeast(0.3f) else rate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), id)
    }

    fun stop() {
        tts?.stop()
        speakingId = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
