package com.gujaratexam.quiz.audio

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class TtsStatus {
    INITIALIZING,
    READY,
    MISSING_LANGUAGE,
    UNAVAILABLE
}

/**
 * Built-in Android TextToSpeech helper for reading Gujarati (gu-IN) or English (en-IN)
 * questions aloud. Free and offline-capable when voice data is installed.
 */
class GujaratiTtsHelper(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var currentLocale: Locale = Locale.forLanguageTag("gu-IN")

    private val _status = MutableStateFlow(TtsStatus.INITIALIZING)
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { initCode ->
            if (initCode != TextToSpeech.SUCCESS) {
                _status.value = TtsStatus.UNAVAILABLE
                return@TextToSpeech
            }
            applyLocale(currentLocale)
            tts?.setSpeechRate(0.95f)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }
            })
        }
    }

    fun setLanguageTag(tag: String) {
        val next = if (tag == "en") Locale.forLanguageTag("en-IN") else Locale.forLanguageTag("gu-IN")
        currentLocale = next
        if (tts != null) {
            applyLocale(next)
        }
    }

    private fun applyLocale(locale: Locale) {
        val engine = tts ?: return
        val langResult = engine.setLanguage(locale)
        _status.value = when (langResult) {
            TextToSpeech.LANG_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> TtsStatus.READY
            TextToSpeech.LANG_MISSING_DATA,
            TextToSpeech.LANG_NOT_SUPPORTED -> TtsStatus.MISSING_LANGUAGE
            else -> TtsStatus.UNAVAILABLE
        }
    }

    fun speak(text: String) {
        val engine = tts ?: return
        if (_status.value == TtsStatus.UNAVAILABLE || text.isBlank()) return
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "quiz_tts_${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    companion object {
        fun openVoiceSettings(context: Context) {
            runCatching {
                val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }
}
