package com.hangtimer.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class SoundManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.let { engine ->
                val result = engine.setLanguage(Locale.KOREAN)
                isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                if (isReady) {
                    engine.setSpeechRate(1.2f)
                }
            }
        }
    }

    fun speakCountdown(seconds: Int) {
        speakQueued("$seconds")
    }

    fun speakHangStart() {
        speak("시작")
    }

    fun speakRest() {
        speak("휴식")
    }

    fun speakSetRest() {
        speak("세트 휴식")
    }

    fun speakPrepare() {
        speak("준비")
    }

    suspend fun speakComplete() {
        speakAndWait("완료! 수고하셨습니다")
    }

    private fun speak(text: String) {
        if (!isReady) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ut_${System.nanoTime()}")
    }

    private fun speakQueued(text: String) {
        if (!isReady) return
        tts?.speak(text, TextToSpeech.QUEUE_ADD, null, "ut_${System.nanoTime()}")
    }

    private suspend fun speakAndWait(text: String) {
        if (!isReady) return
        val engine = tts ?: return
        val utteranceId = "ut_${System.nanoTime()}"

        suspendCancellableCoroutine { cont ->
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) {
                    if (id == utteranceId && cont.isActive) cont.resume(Unit)
                }
                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) {
                    if (id == utteranceId && cont.isActive) cont.resume(Unit)
                }
            })
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)

            cont.invokeOnCancellation {
                engine.stop()
            }
        }
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
