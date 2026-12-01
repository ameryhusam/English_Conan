package com.example.speech

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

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
        val messageArabic: String,
        val needsSystemFallback: Boolean = false
    ) : SpeechListenState
}

class VoiceCoachManager(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val utteranceCounter = AtomicLong(0L)

    private var tts: TextToSpeech? = runCatching { TextToSpeech(appContext, this) }.getOrNull()
    private var ttsReady = false
    private var pendingTtsText: String? = null
    private var pendingTtsSlow: Boolean = false

    private var speechRecognizer: SpeechRecognizer? = null
    private var activeOwner: String = ""

    private val _isAvailable = MutableStateFlow(checkRecognitionAvailableSafely())
    val isSpeechRecognitionAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    private val _listenState = MutableStateFlow<SpeechListenState>(SpeechListenState.Idle)
    val listenState: StateFlow<SpeechListenState> = _listenState.asStateFlow()

    private val _isSpeakingTts = MutableStateFlow(false)
    val isSpeakingTts: StateFlow<Boolean> = _isSpeakingTts.asStateFlow()

    private fun checkRecognitionAvailableSafely(): Boolean {
        return try {
            SpeechRecognizer.isRecognitionAvailable(appContext)
        } catch (_: Exception) {
            false
        }
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    fun createSystemSpeechIntent(prompt: String = "Speak in English now"): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            try {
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

                if (ttsReady) {
                    selectOptimalConanVoiceSafely()
                }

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
            } catch (_: Throwable) {
                ttsReady = false
                pendingTtsText = null
            }
        } else {
            ttsReady = false
            pendingTtsText = null
        }
    }

    private fun selectOptimalConanVoiceSafely() {
        runCatching {
            val engine = tts ?: return
            val availableVoices = engine.voices ?: return
            val usVoices = availableVoices.filter { voice ->
                voice.locale.language.equals("en", ignoreCase = true) &&
                    !voice.isNetworkConnectionRequired
            }
            val preferred = usVoices.firstOrNull { voice ->
                voice.locale.country.equals("US", ignoreCase = true) &&
                    voice.quality >= android.speech.tts.Voice.QUALITY_HIGH
            } ?: usVoices.firstOrNull { voice ->
                voice.locale.country.equals("US", ignoreCase = true)
            } ?: usVoices.firstOrNull()

            if (preferred != null) {
                engine.voice = preferred
            }
        }
    }

    fun speakEnglish(text: String, slow: Boolean = false) {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return
        val maxLen = runCatching { TextToSpeech.getMaxSpeechInputLength() }
            .getOrDefault(3800)
            .coerceAtMost(3800)
        val safeText = if (cleanText.length > maxLen) cleanText.take(maxLen) else cleanText

        if (!ttsReady || tts == null) {
            pendingTtsText = safeText
            pendingTtsSlow = slow
            return
        }
        try {
            tts?.setSpeechRate(if (slow) 0.72f else 0.98f)
            // Slightly brighter pitch for an energetic, clear Conan-style tutor voice
            tts?.setPitch(1.12f)
            _isSpeakingTts.value = true
            val status = tts?.speak(
                safeText,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "conan_tts_${utteranceCounter.incrementAndGet()}"
            )
            if (status != TextToSpeech.SUCCESS) {
                _isSpeakingTts.value = false
            }
        } catch (_: Throwable) {
            _isSpeakingTts.value = false
        }
    }

    fun stopSpeaking() {
        pendingTtsText = null
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // Ignore TTS binder errors during cleanup or OEM engine switches
        } finally {
            _isSpeakingTts.value = false
        }
    }

    fun startListening(owner: String = "default") {
        val hasPermission = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            _listenState.value = SpeechListenState.Error(
                owner = owner,
                messageArabic = "يرجى منح إذن الميكروفون أولاً لتشغيل التعرّف الصوتي.",
                needsSystemFallback = false
            )
            return
        }

        runOnMain {
            startListeningOnMain(owner)
        }
    }

    private fun startListeningOnMain(owner: String) {
        val available = checkRecognitionAvailableSafely()
        _isAvailable.value = available
        if (!available) {
            _listenState.value = SpeechListenState.Error(
                owner = owner,
                messageArabic = "التعرف الصوتي المباشر غير متاح على هذا النظام، يمكنك استخدام زر (صوت النظام) أو الكتابة بالأسفل.",
                needsSystemFallback = true
            )
            return
        }

        stopSpeaking()
        stopListeningInternal()
        activeOwner = owner

        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (activeOwner == owner) {
                        _listenState.value = SpeechListenState.Listening(owner = owner)
                    }
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    val current = _listenState.value
                    if (current is SpeechListenState.Listening && current.owner == owner) {
                        val safeRms = if (rmsdB.isNaN()) 0f else rmsdB.coerceIn(0f, 12f)
                        _listenState.value = current.copy(rmsDb = safeRms)
                    }
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {}

                override fun onError(error: Int) {
                    if (activeOwner != owner) return
                    var needsFallback = false
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "مشكلة في تسجيل الصوت من الميكروفون."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "يرجى منح إذن الميكروفون أولاً."
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> {
                            needsFallback = true
                            "تعذّر الاتصال بخدمة التعرف الصوتي؛ يمكنك استخدام (صوت النظام) أو كتابة الجملة."
                        }
                        SpeechRecognizer.ERROR_NO_MATCH -> "لم أتمكن من تمييز الكلام، حاول التحدث بوضوح أكبر."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "انتهى وقت الاستماع قبل سماع صوتك، اضغط وحاول مجدداً."
                        SpeechRecognizer.ERROR_CLIENT,
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                        SpeechRecognizer.ERROR_SERVER -> {
                            needsFallback = true
                            "حدث تعارض في خدمة الصوت على الجهاز (رمز $error)؛ جرّب زر (صوت النظام) أو أعد المحاولة."
                        }
                        else -> {
                            needsFallback = true
                            "تعذّر الاستماع المدمج (رمز $error)؛ يمكنك استخدام (صوت النظام) أو كتابة النطق."
                        }
                    }
                    _listenState.value = SpeechListenState.Error(
                        owner = owner,
                        messageArabic = msg,
                        needsSystemFallback = needsFallback
                    )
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
        } catch (_: Throwable) {
            activeOwner = ""
            stopListeningInternal()
            _listenState.value = SpeechListenState.Error(
                owner = owner,
                messageArabic = "تعذّر تشغيل الميكروفون المدمج على هذا الجهاز؛ اضغط (صوت النظام) أو اكتب الجملة.",
                needsSystemFallback = true
            )
        }
    }

    fun stopListening() {
        runOnMain {
            val recognizer = speechRecognizer
            if (recognizer == null) {
                _listenState.value = SpeechListenState.Idle
            } else {
                try {
                    recognizer.stopListening()
                } catch (_: Throwable) {
                    stopListeningInternal()
                    _listenState.value = SpeechListenState.Idle
                }
            }
        }
    }

    fun cancelListening() {
        activeOwner = ""
        runOnMain {
            stopListeningInternal()
            _listenState.value = SpeechListenState.Idle
        }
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
        val recognizer = speechRecognizer
        speechRecognizer = null
        if (recognizer != null) {
            try {
                recognizer.cancel()
            } catch (_: Throwable) {
                // Prevent DeadObjectException / IllegalStateException on OEM devices
            }
            try {
                recognizer.destroy()
            } catch (_: Throwable) {
                // Prevent binder exceptions on destroy
            }
        }
    }

    fun release() {
        pendingTtsText = null
        activeOwner = ""
        runOnMain {
            stopListeningInternal()
        }
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
        ttsReady = false
    }
}
