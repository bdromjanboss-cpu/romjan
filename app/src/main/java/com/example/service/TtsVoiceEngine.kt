package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "TtsVoiceEngine"

class TtsVoiceEngine(
    context: Context,
    private val onUtteranceFinished: (utteranceId: String) -> Unit,
    private val onUtteranceError: (utteranceId: String, errorMsg: String) -> Unit
) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var tts: TextToSpeech? = null
    private var focusRequest: AudioFocusRequest? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isBengaliVoiceAvailable = MutableStateFlow(true)
    val isBengaliVoiceAvailable: StateFlow<Boolean> = _isBengaliVoiceAvailable.asStateFlow()

    init {
        initializeEngine()
    }

    private fun initializeEngine() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                engine.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                val bnSupport = engine.isLanguageAvailable(Locale.forLanguageTag("bn-BD"))
                val bnInSupport = engine.isLanguageAvailable(Locale.forLanguageTag("bn-IN"))
                _isBengaliVoiceAvailable.value =
                    bnSupport >= TextToSpeech.LANG_AVAILABLE || bnInSupport >= TextToSpeech.LANG_AVAILABLE

                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        abandonAudioFocus()
                        utteranceId?.let(onUtteranceFinished)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        abandonAudioFocus()
                        utteranceId?.let { onUtteranceError(it, "TTS playback error") }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        abandonAudioFocus()
                        utteranceId?.let { onUtteranceError(it, "TTS error code $errorCode") }
                    }
                })
                _isReady.value = true
            } else {
                Log.e(TAG, "TextToSpeech initialization failed with status $status")
                _isReady.value = false
            }
        }
    }

    fun speak(
        utteranceId: String,
        text: String,
        localeTag: String,
        speechRate: Float,
        pitch: Float,
        volume: Float
    ): Boolean {
        val engine = tts
        if (engine == null || !_isReady.value) {
            onUtteranceError(utteranceId, "ভয়েস ইঞ্জিন এখনো প্রস্তুত নয়")
            return false
        }

        requestAudioFocus()
        val locale = resolveLocale(engine, localeTag)
        engine.language = locale
        engine.setSpeechRate(speechRate.coerceIn(0.4f, 2.0f))
        engine.setPitch(pitch.coerceIn(0.5f, 2.0f))

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0.0f, 1.0f))
        }
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (result == TextToSpeech.ERROR) {
            abandonAudioFocus()
            onUtteranceError(utteranceId, "ভয়েস প্লেব্যাক শুরু করা যায়নি")
            return false
        }
        return true
    }

    private fun resolveLocale(engine: TextToSpeech, localeTag: String): Locale {
        val requested = Locale.forLanguageTag(localeTag)
        val avail = engine.isLanguageAvailable(requested)
        if (avail >= TextToSpeech.LANG_AVAILABLE) return requested

        if (localeTag.startsWith("bn")) {
            val bnIn = Locale.forLanguageTag("bn-IN")
            if (engine.isLanguageAvailable(bnIn) >= TextToSpeech.LANG_AVAILABLE) {
                return bnIn
            }
        }
        return Locale.getDefault()
    }

    fun stop() {
        tts?.stop()
        abandonAudioFocus()
    }

    fun shutdown() {
        abandonAudioFocus()
        tts?.stop()
        tts?.shutdown()
        tts = null
        _isReady.value = false
    }

    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = focusRequest ?: AudioFocusRequest.Builder(
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            )
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { }
                .build()
                .also { focusRequest = it }
            audioManager.requestAudioFocus(req)
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        }
    }
}
