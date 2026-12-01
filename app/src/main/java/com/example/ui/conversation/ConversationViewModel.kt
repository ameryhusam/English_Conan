package com.example.ui.conversation

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiTutorRepository
import com.example.data.curriculum.BasicsCurriculum
import com.example.data.repository.LearningRepository
import com.example.domain.model.ChatMessage
import com.example.domain.model.ConversationScenario
import com.example.domain.model.PronunciationReport
import com.example.speech.AudioClipRecorder
import com.example.speech.PronunciationEvaluator
import com.example.speech.SpeechListenState
import com.example.speech.VoiceCoachManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

data class ConversationUiState(
    val scenarios: List<ConversationScenario> = BasicsCurriculum.scenarios,
    val selectedScenario: ConversationScenario = BasicsCurriculum.scenarios.first(),
    val currentTurnIndex: Int = 0,
    val isFreeChatMode: Boolean = false,
    val customPracticeWord: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val suggestedReplies: List<String> = emptyList(),
    val latestReport: PronunciationReport? = null,
    val listenState: SpeechListenState = SpeechListenState.Idle,
    val isSpeechAvailable: Boolean = true,
    val autoVoiceFeedback: Boolean = true,
    val isCloudAiActive: Boolean = false,
    val isProcessingAi: Boolean = false,
    val isRecordingAudioClip: Boolean = false,
    val recordingRmsDb: Float = 0f,
    val aiStatusNotice: String? = null
)

private data class AiSessionUiState(
    val isProcessing: Boolean = false,
    val isRecordingClip: Boolean = false,
    val recordingRmsDb: Float = 0f,
    val notice: String? = null
)

class ConversationViewModel(
    private val repository: LearningRepository,
    private val aiTutorRepository: AiTutorRepository,
    private val voiceCoach: VoiceCoachManager,
    private val audioRecorder: AudioClipRecorder? = null
) : ViewModel() {

    companion object {
        const val VOICE_OWNER = "conversation"
    }

    private val messageIdCounter = AtomicLong(0L)
    private fun nextId(prefix: String): String = "${prefix}_${messageIdCounter.incrementAndGet()}"

    private val _selectedScenario = MutableStateFlow(BasicsCurriculum.scenarios.first())
    private val _turnIndex = MutableStateFlow(0)
    private val _isFreeChat = MutableStateFlow(false)
    private val _customWord = MutableStateFlow<String?>(null)
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    private val _suggestedReplies = MutableStateFlow<List<String>>(emptyList())
    private val _latestReport = MutableStateFlow<PronunciationReport?>(null)
    private val _autoVoice = MutableStateFlow(true)
    private val _isProcessingAi = MutableStateFlow(false)
    private val _aiStatusNotice = MutableStateFlow<String?>(null)

    private val aiSessionState = combine(
        _isProcessingAi,
        audioRecorder?.isRecording ?: flowOf(false),
        audioRecorder?.rmsDb ?: flowOf(0f),
        _aiStatusNotice
    ) { processing, recording, rms, notice ->
        AiSessionUiState(
            isProcessing = processing,
            isRecordingClip = recording,
            recordingRmsDb = rms,
            notice = notice
        )
    }

    val uiState: StateFlow<ConversationUiState> = combine(
        _selectedScenario,
        _turnIndex,
        _isFreeChat,
        _customWord,
        _messages,
        _suggestedReplies,
        _latestReport,
        voiceCoach.listenState,
        voiceCoach.isSpeechRecognitionAvailable,
        _autoVoice,
        aiSessionState
    ) { values ->
        val rawListenState = values[7] as SpeechListenState
        val listenState = when (rawListenState) {
            is SpeechListenState.Listening ->
                if (rawListenState.owner == VOICE_OWNER) rawListenState else SpeechListenState.Idle
            is SpeechListenState.Error ->
                if (rawListenState.owner == VOICE_OWNER) rawListenState else SpeechListenState.Idle
            is SpeechListenState.Result ->
                if (rawListenState.owner == VOICE_OWNER) rawListenState else SpeechListenState.Idle
            SpeechListenState.Idle -> SpeechListenState.Idle
        }
        val aiSession = values[10] as AiSessionUiState
        @Suppress("UNCHECKED_CAST")
        ConversationUiState(
            scenarios = BasicsCurriculum.scenarios,
            selectedScenario = values[0] as ConversationScenario,
            currentTurnIndex = values[1] as Int,
            isFreeChatMode = values[2] as Boolean,
            customPracticeWord = values[3] as String?,
            messages = values[4] as List<ChatMessage>,
            suggestedReplies = values[5] as List<String>,
            latestReport = values[6] as PronunciationReport?,
            listenState = listenState,
            isSpeechAvailable = values[8] as Boolean,
            autoVoiceFeedback = values[9] as Boolean,
            isCloudAiActive = aiTutorRepository.isCloudAiConfigured,
            isProcessingAi = aiSession.isProcessing,
            isRecordingAudioClip = aiSession.isRecordingClip,
            recordingRmsDb = aiSession.recordingRmsDb,
            aiStatusNotice = aiSession.notice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ConversationUiState(isCloudAiActive = aiTutorRepository.isCloudAiConfigured)
    )

    init {
        startScenario(BasicsCurriculum.scenarios.first(), speakPrompt = false)
        viewModelScope.launch {
            voiceCoach.listenState.collect { state ->
                if (state is SpeechListenState.Result && state.owner == VOICE_OWNER) {
                    processUserSpeech(state.hypotheses, fromVoice = true)
                    voiceCoach.resetListenState(VOICE_OWNER)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioRecorder?.cancelRecording()
        voiceCoach.cancelListening()
    }

    fun clearAiNotice() {
        _aiStatusNotice.value = null
    }

    fun selectScenario(scenario: ConversationScenario) {
        audioRecorder?.cancelRecording()
        _isFreeChat.value = false
        _customWord.value = null
        _suggestedReplies.value = emptyList()
        _aiStatusNotice.value = null
        startScenario(scenario, speakPrompt = true)
    }

    fun enableFreeChatMode() {
        audioRecorder?.cancelRecording()
        _isFreeChat.value = true
        _customWord.value = null
        _latestReport.value = null
        _aiStatusNotice.value = null
        val greeting = ChatMessage(
            id = nextId("free"),
            isFromConan = true,
            englishText = "Hello! Speak or type anything in English—I will reply immediately, fix grammar, and check your pronunciation and tone.",
            arabicText = if (aiTutorRepository.isCloudAiConfigured) {
                "أهلاً بك في المحادثة الفورية بالذكاء الاصطناعي (Gemini AI)! تحدّث أو اكتب أي جملة وسأحاورك فوراً وأحلل نبرة صوتك ونطقك."
            } else {
                "أهلاً بك في المحادثة الفورية! تحدث أو اكتب أي جملة إنجليزية وسأرد فوراً مع تصحيح القواعد والنطق."
            },
            isSampleAiNotice = !aiTutorRepository.isCloudAiConfigured
        )
        _messages.value = listOf(greeting)
        _suggestedReplies.value = listOf(
            "Hello Conan, how are you?",
            "I want to improve my pronunciation.",
            "I like coffee in the morning."
        )
        if (_autoVoice.value) {
            voiceCoach.speakEnglish(greeting.englishText)
        }
    }

    fun startWordPractice(word: String) {
        if (word.isBlank()) return
        audioRecorder?.cancelRecording()
        _isFreeChat.value = false
        _customWord.value = word.trim()
        _suggestedReplies.value = emptyList()
        _latestReport.value = null
        _aiStatusNotice.value = null
        val prompt = ChatMessage(
            id = nextId("word"),
            isFromConan = true,
            englishText = "Let's practice pronouncing: \"$word\". Listen carefully, then repeat it!",
            arabicText = "لنتدرّب على نطق كلمة \"$word\". استمع جيداً ثم كررها بصوت واضح!"
        )
        _messages.value = listOf(prompt)
        voiceCoach.speakEnglish(word, slow = false)
    }

    private fun startScenario(scenario: ConversationScenario, speakPrompt: Boolean) {
        _selectedScenario.value = scenario
        _turnIndex.value = 0
        _latestReport.value = null
        val firstTurn = scenario.turns.firstOrNull() ?: return
        val msg = ChatMessage(
            id = nextId("conan_${firstTurn.id}"),
            isFromConan = true,
            englishText = firstTurn.conanPromptEnglish,
            arabicText = firstTurn.conanPromptArabic
        )
        _messages.value = listOf(msg)
        if (speakPrompt && _autoVoice.value) {
            voiceCoach.speakEnglish(firstTurn.conanPromptEnglish)
        }
    }

    fun toggleAutoVoice() {
        _autoVoice.value = !_autoVoice.value
    }

    fun toggleMicListening() {
        audioRecorder?.cancelRecording()
        _aiStatusNotice.value = null
        val current = voiceCoach.listenState.value
        if (current is SpeechListenState.Listening && current.owner == VOICE_OWNER) {
            voiceCoach.stopListening()
        } else {
            voiceCoach.startListening(VOICE_OWNER)
        }
    }

    fun toggleAudioClipRecording() {
        val recorder = audioRecorder
        if (recorder == null) {
            _aiStatusNotice.value = "مسجل تحليل النبرة غير متاح في هذه الجلسة."
            return
        }
        if (recorder.isRecording.value) {
            viewModelScope.launch {
                _isProcessingAi.value = true
                try {
                    val wavBytes = recorder.stopAndGetWav()
                    if (wavBytes == null) {
                        _aiStatusNotice.value = "التسجيل قصير جداً أو صامت؛ تحدث لمدة ثانية على الأقل ثم اضغط إيقاف."
                        return@launch
                    }
                    val targetPhrase = resolveActiveTargetPhrase()
                    val assessment = aiTutorRepository.evaluateVoiceAndTone(
                        targetPhrase = targetPhrase,
                        recognizedHypotheses = emptyList(),
                        wavAudioBytes = wavBytes,
                        isFreeChatMode = _isFreeChat.value
                    )
                    handleVoiceAssessmentResult(assessment, fallbackDisplay = "(مقطع صوتي لتحليل النبرة)", targetPhrase = targetPhrase)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _aiStatusNotice.value = "تعذّر تحليل التسجيل الصوتي: ${e.localizedMessage ?: "خطأ غير متوقع"}"
                } finally {
                    _isProcessingAi.value = false
                }
            }
        } else {
            voiceCoach.stopListening()
            voiceCoach.stopSpeaking()
            _aiStatusNotice.value = null
            recorder.startRecording(VOICE_OWNER) { errMsg ->
                _aiStatusNotice.value = errMsg
            }
        }
    }

    fun createSystemSpeechIntent(): Intent {
        return voiceCoach.createSystemSpeechIntent("Speak your English response")
    }

    fun submitSystemSpeechResults(hypotheses: List<String>) {
        val clean = hypotheses.map { it.trim() }.filter { it.isNotBlank() }
        if (clean.isNotEmpty()) {
            voiceCoach.resetListenState(VOICE_OWNER)
            processUserSpeech(clean, fromVoice = true)
        }
    }

    fun submitTextAttempt(text: String) {
        if (text.isBlank()) return
        processUserSpeech(listOf(text.trim()), fromVoice = false)
    }

    fun speakText(text: String, slow: Boolean = false) {
        voiceCoach.speakEnglish(text, slow = slow)
    }

    fun nextTurn() {
        audioRecorder?.cancelRecording()
        val scenario = _selectedScenario.value
        val nextIdx = _turnIndex.value + 1
        if (nextIdx < scenario.turns.size) {
            _turnIndex.value = nextIdx
            _latestReport.value = null
            val turn = scenario.turns[nextIdx]
            val msg = ChatMessage(
                id = nextId("conan_${turn.id}"),
                isFromConan = true,
                englishText = turn.conanPromptEnglish,
                arabicText = turn.conanPromptArabic
            )
            _messages.value = _messages.value + msg
            if (_autoVoice.value) {
                voiceCoach.speakEnglish(turn.conanPromptEnglish)
            }
        } else {
            val finishMsg = ChatMessage(
                id = nextId("done"),
                isFromConan = true,
                englishText = "Case solved! You completed this conversation mission.",
                arabicText = "أُغلقت القضية بنجاح! لقد أكملت حوار هذه المهمة."
            )
            _messages.value = _messages.value + finishMsg
            if (_autoVoice.value) {
                voiceCoach.speakEnglish(finishMsg.englishText)
            }
        }
    }

    private fun resolveActiveTargetPhrase(): String? {
        val customWord = _customWord.value
        if (customWord != null) return customWord
        if (_isFreeChat.value) return null
        return _selectedScenario.value.turns.getOrNull(_turnIndex.value)?.expectedReplyEnglish
    }

    private fun processUserSpeech(hypotheses: List<String>, fromVoice: Boolean) {
        _aiStatusNotice.value = null
        val customWord = _customWord.value
        if (customWord != null) {
            if (fromVoice && aiTutorRepository.isCloudAiConfigured) {
                viewModelScope.launch {
                    _isProcessingAi.value = true
                    try {
                        val assessment = aiTutorRepository.evaluateVoiceAndTone(
                            targetPhrase = customWord,
                            recognizedHypotheses = hypotheses,
                            wavAudioBytes = null,
                            isFreeChatMode = false
                        )
                        handleVoiceAssessmentResult(
                            assessment = assessment,
                            fallbackDisplay = hypotheses.firstOrNull().orEmpty(),
                            targetPhrase = customWord
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        evaluateAndAppendLocal(customWord, hypotheses, recordWord = customWord)
                    } finally {
                        _isProcessingAi.value = false
                    }
                }
            } else {
                evaluateAndAppendLocal(customWord, hypotheses, recordWord = customWord)
            }
            return
        }

        if (_isFreeChat.value) {
            val spoken = hypotheses.firstOrNull().orEmpty()
            val clarityReport = if (spoken.isNotBlank()) {
                PronunciationEvaluator.evaluate(spoken, hypotheses)
            } else {
                null
            }
            val recentHistory = _messages.value.takeLast(8).map { it.isFromConan to it.englishText }
            val userMsg = ChatMessage(
                id = nextId("user"),
                isFromConan = false,
                englishText = spoken,
                report = clarityReport
            )
            _messages.value = _messages.value + userMsg

            viewModelScope.launch {
                _isProcessingAi.value = true
                try {
                    val reply = aiTutorRepository.respondToFreeChat(spoken, recentHistory)
                    _aiStatusNotice.value = reply.statusNoticeArabic
                    if (reply.suggestedReplies.isNotEmpty()) {
                        _suggestedReplies.value = reply.suggestedReplies.distinct()
                    }
                    val conanMsg = ChatMessage(
                        id = nextId("conan_free"),
                        isFromConan = true,
                        englishText = reply.englishReply,
                        arabicText = reply.arabicExplanation,
                        correctedEnglish = reply.correctedEnglish,
                        isSampleAiNotice = reply.isSampleFallback
                    )
                    _messages.value = _messages.value + conanMsg
                    if (_autoVoice.value) {
                        voiceCoach.speakEnglish(reply.englishReply)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val errMsg = ChatMessage(
                        id = nextId("err"),
                        isFromConan = true,
                        englishText = "Let's try again slowly!",
                        arabicText = e.localizedMessage ?: "تعذّر توليد الرد المحلي."
                    )
                    _messages.value = _messages.value + errMsg
                } finally {
                    _isProcessingAi.value = false
                }
            }
            return
        }

        // Guided Detective Scenario Mode
        val scenario = _selectedScenario.value
        val turn = scenario.turns.getOrNull(_turnIndex.value) ?: return
        if (fromVoice && aiTutorRepository.isCloudAiConfigured) {
            viewModelScope.launch {
                _isProcessingAi.value = true
                try {
                    val assessment = aiTutorRepository.evaluateVoiceAndTone(
                        targetPhrase = turn.expectedReplyEnglish,
                        recognizedHypotheses = hypotheses,
                        wavAudioBytes = null,
                        isFreeChatMode = false
                    )
                    handleVoiceAssessmentResult(
                        assessment = assessment,
                        fallbackDisplay = hypotheses.firstOrNull().orEmpty(),
                        targetPhrase = turn.expectedReplyEnglish
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    evaluateAndAppendLocal(turn.expectedReplyEnglish, hypotheses, recordWord = null)
                } finally {
                    _isProcessingAi.value = false
                }
            }
        } else {
            evaluateAndAppendLocal(turn.expectedReplyEnglish, hypotheses, recordWord = null)
        }
    }

    private fun evaluateAndAppendLocal(
        targetPhrase: String,
        hypotheses: List<String>,
        recordWord: String?
    ) {
        val report = PronunciationEvaluator.evaluate(targetPhrase, hypotheses)
        _latestReport.value = report
        val userMsg = ChatMessage(
            id = nextId("user"),
            isFromConan = false,
            englishText = report.recognizedText.ifBlank { hypotheses.firstOrNull().orEmpty() },
            report = report
        )
        _messages.value = _messages.value + userMsg
        if (recordWord != null) {
            viewModelScope.launch {
                repository.recordWordPractice(recordWord, report.scorePercent)
            }
        }
        if (_autoVoice.value && report.spokenCorrectionScript.isNotBlank()) {
            voiceCoach.speakEnglish(report.spokenCorrectionScript)
        }
    }

    private suspend fun handleVoiceAssessmentResult(
        assessment: com.example.data.ai.VoiceToneAiAssessment,
        fallbackDisplay: String,
        targetPhrase: String?
    ) {
        _aiStatusNotice.value = assessment.statusNoticeArabic
        val report = assessment.report
        if (report != null) {
            _latestReport.value = report
        }
        val userText = assessment.recognizedText.ifBlank { fallbackDisplay }
        val userMsg = ChatMessage(
            id = nextId("user"),
            isFromConan = false,
            englishText = userText,
            report = report
        )
        _messages.value = _messages.value + userMsg

        val customWord = _customWord.value
        if (customWord != null && report != null && targetPhrase == customWord) {
            repository.recordWordPractice(customWord, report.scorePercent)
        }

        val reply = assessment.tutorReply
        if (reply != null) {
            if (reply.suggestedReplies.isNotEmpty()) {
                _suggestedReplies.value = reply.suggestedReplies.distinct()
            }
            val conanMsg = ChatMessage(
                id = nextId("conan_ai"),
                isFromConan = true,
                englishText = reply.englishReply,
                arabicText = reply.arabicExplanation,
                correctedEnglish = reply.correctedEnglish,
                isSampleAiNotice = reply.isSampleFallback
            )
            _messages.value = _messages.value + conanMsg
            if (_autoVoice.value) {
                voiceCoach.speakEnglish(reply.englishReply)
            }
        } else if (_autoVoice.value && report != null && report.spokenCorrectionScript.isNotBlank()) {
            voiceCoach.speakEnglish(report.spokenCorrectionScript)
        }
    }

    class Factory(
        private val repository: LearningRepository,
        private val aiTutorRepository: AiTutorRepository,
        private val voiceCoach: VoiceCoachManager,
        private val audioRecorder: AudioClipRecorder? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ConversationViewModel(repository, aiTutorRepository, voiceCoach, audioRecorder) as T
        }
    }
}
