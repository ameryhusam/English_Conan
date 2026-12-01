package com.example.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

sealed interface SpeechListenState {
    data object Idle : SpeechListenState
    data class Listening(
        val owner: String = "",
        val partialText: String = "",
        val rmsDb: Float = 0f
    ) : SpeechListenState

    data class Result(
        val owner: String = "",
        val hypotheses: List<String>
    ) : SpeechListenState

    data class Error(
        val owner: String = "",
        val messageArabic: String
    ) : SpeechListenState
}

class VoiceCoachManager(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext

    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ttsReady = false
    private var pendingTtsText: String? = null
    private var pendingTtsSlow: Boolean = false

    private var speechRecognizer: SpeechRecognizer? = null
    private var activeOwner: String = ""

    private val _isAvailable = MutableStateFlow(
        SpeechRecognizer.isRecognitionAvailable(appContext)
    )
    val isSpeechRecognitionAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    private val _listenState = MutableStateFlow<SpeechListenState>(SpeechListenState.Idle)
    val listenState: StateFlow<SpeechListenState> = _listenState.asStateFlow()

    private val _isSpeakingTts = MutableStateFlow(false)
    val isSpeakingTts: StateFlow<Boolean> = _isSpeakingTts.asStateFlow()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val usResult = tts?.setLanguage(Locale.US)
            val fallbackResult = if (
                usResult == TextToSpeech.LANG_MISSING_DATA ||
                usResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                tts?.setLanguage(Locale.ENGLISH) ?: TextToSpeech.LANG_NOT_SUPPORTED
            } else {
                usResult
            }
            ttsReady = fallbackResult != TextToSpeech.LANG_MISSING_DATA &&
                fallbackResult != TextToSpeech.LANG_NOT_SUPPORTED

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeakingTts.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeakingTts.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeakingTts.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeakingTts.value = false
                }
            })

            val queued = pendingTtsText
            val queuedSlow = pendingTtsSlow
            pendingTtsText = null
            if (ttsReady && !queued.isNullOrBlank()) {
                speakEnglish(queued, slow = queuedSlow)
            }
        } else {
            ttsReady = false
            pendingTtsText = null
        }
    }

    fun speakEnglish(text: String, slow: Boolean = false) {
        if (text.isBlank()) return
        if (!ttsReady) {
            pendingTtsText = text
            pendingTtsSlow = slow
            return
        }
        tts?.setSpeechRate(if (slow) 0.70f else 0.98f)
        tts?.setPitch(1.02f)
        _isSpeakingTts.value = true
        val status = tts?.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "conan_tts_${System.currentTimeMillis()}"
        )
        if (status != TextToSpeech.SUCCESS) {
            _isSpeakingTts.value = false
        }
    }

    fun stopSpeaking() {
        pendingTtsText = null
        tts?.stop()
        _isSpeakingTts.value = false
    }

    fun startListening(owner: String = "default") {
        val available = SpeechRecognizer.isRecognitionAvailable(appContext)
        _isAvailable.value = available
        if (!available) {
            _listenState.value = SpeechListenState.Error(
                owner = owner,
                messageArabic = "خدمة التعرف على الصوت غير متاحة على هذا الجهاز، يمكنك استخدام مربع الكتابة بالأسفل للمقارنة."
            )
            return
        }

        stopSpeaking()
        stopListeningInternal()
        activeOwner = owner

        val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _listenState.value = SpeechListenState.Listening(owner = owner)
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                val current = _listenState.value
                if (current is SpeechListenState.Listening && current.owner == owner) {
                    _listenState.value = current.copy(rmsDb = rmsdB.coerceIn(0f, 12f))
                }
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                if (activeOwner != owner) return
                val msg = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "مشكلة في تسجيل الصوت من الميكروفون."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "يرجى منح إذن الميكروفون أولاً."
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "تأكد من الاتصال أو فعّل التعرف الصوتي دون إنترنت في إعدادات الجهاز."
                    SpeechRecognizer.ERROR_NO_MATCH -> "لم أتمكن من تمييز الكلام، حاول التحدث بوضوح أكبر."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "انتهى وقت الاستماع قبل سماع صوتك، اضغط وحاول مجدداً."
                    else -> "تعذّر الاستماع حالياً (رمز $error). يمكنك المحاولة مجدداً أو كتابة النطق."
                }
                _listenState.value = SpeechListenState.Error(owner = owner, messageArabic = msg)
            }

            override fun onResults(results: Bundle?) {
                if (activeOwner != owner) return
                val matches = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.filter { it.isNotBlank() }
                    ?: emptyList()
                if (matches.isEmpty()) {
                    _listenState.value = SpeechListenState.Error(
                        owner = owner,
                        messageArabic = "لم يتم التقاط كلمات إنجليزية واضحة."
                    )
                } else {
                    _listenState.value = SpeechListenState.Result(owner = owner, hypotheses = matches)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                if (activeOwner != owner) return
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                val current = _listenState.value
                if (current is SpeechListenState.Listening && current.owner == owner && partial.isNotBlank()) {
                    _listenState.value = current.copy(partialText = partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }

        _listenState.value = SpeechListenState.Listening(owner = owner)
        recognizer.startListening(intent)
    }

    fun stopListening() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            _listenState.value = SpeechListenState.Idle
        } else {
            recognizer.stopListening()
        }
    }

    fun cancelListening() {
        activeOwner = ""
        stopListeningInternal()
        _listenState.value = SpeechListenState.Idle
    }

    fun resetListenState(owner: String? = null) {
        if (owner == null) {
            _listenState.value = SpeechListenState.Idle
            return
        }
        val stateOwner = when (val s = _listenState.value) {
            is SpeechListenState.Listening -> s.owner
            is SpeechListenState.Result -> s.owner
            is SpeechListenState.Error -> s.owner
            SpeechListenState.Idle -> null
        }
        if (stateOwner == owner) {
            _listenState.value = SpeechListenState.Idle
        }
    }

    private fun stopListeningInternal() {
        speechRecognizer?.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    fun release() {
        pendingTtsText = null
        activeOwner = ""
        stopListeningInternal()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
