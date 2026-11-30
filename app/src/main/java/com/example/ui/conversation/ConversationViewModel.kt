package com.example.ui.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiTutorRepository
import com.example.data.curriculum.BasicsCurriculum
import com.example.data.repository.LearningRepository
import com.example.domain.model.ChatMessage
import com.example.domain.model.ConversationScenario
import com.example.domain.model.PronunciationReport
import com.example.speech.PronunciationEvaluator
import com.example.speech.SpeechListenState
import com.example.speech.VoiceCoachManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ConversationUiState(
    val scenarios: List<ConversationScenario> = BasicsCurriculum.scenarios,
    val selectedScenario: ConversationScenario = BasicsCurriculum.scenarios.first(),
    val currentTurnIndex: Int = 0,
    val isFreeChatMode: Boolean = false,
    val customPracticeWord: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val latestReport: PronunciationReport? = null,
    val listenState: SpeechListenState = SpeechListenState.Idle,
    val isSpeechAvailable: Boolean = true,
    val autoVoiceFeedback: Boolean = true
)

class ConversationViewModel(
    private val repository: LearningRepository,
    private val aiTutorRepository: AiTutorRepository,
    private val voiceCoach: VoiceCoachManager
) : ViewModel() {

    private val _selectedScenario = MutableStateFlow(BasicsCurriculum.scenarios.first())
    private val _turnIndex = MutableStateFlow(0)
    private val _isFreeChat = MutableStateFlow(false)
    private val _customWord = MutableStateFlow<String?>(null)
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    private val _latestReport = MutableStateFlow<PronunciationReport?>(null)
    private val _autoVoice = MutableStateFlow(true)

    val uiState: StateFlow<ConversationUiState> = combine(
        _selectedScenario,
        _turnIndex,
        _isFreeChat,
        _customWord,
        _messages,
        _latestReport,
        voiceCoach.listenState,
        voiceCoach.isSpeechRecognitionAvailable,
        _autoVoice
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        ConversationUiState(
            scenarios = BasicsCurriculum.scenarios,
            selectedScenario = values[0] as ConversationScenario,
            currentTurnIndex = values[1] as Int,
            isFreeChatMode = values[2] as Boolean,
            customPracticeWord = values[3] as String?,
            messages = values[4] as List<ChatMessage>,
            latestReport = values[5] as PronunciationReport?,
            listenState = values[6] as SpeechListenState,
            isSpeechAvailable = values[7] as Boolean,
            autoVoiceFeedback = values[8] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ConversationUiState()
    )

    init {
        startScenario(BasicsCurriculum.scenarios.first(), speakPrompt = false)
        viewModelScope.launch {
            voiceCoach.listenState.collect { state ->
                if (state is SpeechListenState.Result) {
                    processUserSpeech(state.hypotheses)
                    voiceCoach.resetListenState()
                }
            }
        }
    }

    fun selectScenario(scenario: ConversationScenario) {
        _isFreeChat.value = false
        _customWord.value = null
        startScenario(scenario, speakPrompt = true)
    }

    fun enableFreeChatMode() {
        _isFreeChat.value = true
        _customWord.value = null
        _latestReport.value = null
        val greeting = ChatMessage(
            id = "free_${System.currentTimeMillis()}",
            isFromConan = true,
            englishText = "Hello! Say any basic English sentence and I will respond and help you practice.",
            arabicText = "مرحباً! قل أي جملة إنجليزية بسيطة وسأرد عليك وأساعدك في التدريب.",
            isSampleAiNotice = true
        )
        _messages.value = listOf(greeting)
        if (_autoVoice.value) {
            voiceCoach.speakEnglish(greeting.englishText)
        }
    }

    fun startWordPractice(word: String) {
        if (word.isBlank()) return
        _isFreeChat.value = false
        _customWord.value = word.trim()
        _latestReport.value = null
        val prompt = ChatMessage(
            id = "word_${System.currentTimeMillis()}",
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
        val firstTurn = scenario.turns.first()
        val msg = ChatMessage(
            id = "conan_${firstTurn.id}_${System.currentTimeMillis()}",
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
        if (voiceCoach.listenState.value is SpeechListenState.Listening) {
            voiceCoach.stopListening()
        } else {
            voiceCoach.startListening()
        }
    }

    fun submitTextAttempt(text: String) {
        if (text.isBlank()) return
        processUserSpeech(listOf(text.trim()))
    }

    fun speakText(text: String, slow: Boolean = false) {
        voiceCoach.speakEnglish(text, slow = slow)
    }

    fun nextTurn() {
        val scenario = _selectedScenario.value
        val nextIdx = _turnIndex.value + 1
        if (nextIdx < scenario.turns.size) {
            _turnIndex.value = nextIdx
            _latestReport.value = null
            val turn = scenario.turns[nextIdx]
            val msg = ChatMessage(
                id = "conan_${turn.id}_${System.currentTimeMillis()}",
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
                id = "done_${System.currentTimeMillis()}",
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

    private fun processUserSpeech(hypotheses: List<String>) {
        val customWord = _customWord.value
        if (customWord != null) {
            val report = PronunciationEvaluator.evaluate(customWord, hypotheses)
            _latestReport.value = report
            val userMsg = ChatMessage(
                id = "user_${System.currentTimeMillis()}",
                isFromConan = false,
                englishText = report.recognizedText.ifBlank { hypotheses.firstOrNull().orEmpty() },
                report = report
            )
            _messages.value = _messages.value + userMsg
            viewModelScope.launch {
                repository.recordWordPractice(customWord, report.scorePercent)
            }
            if (_autoVoice.value && report.spokenCorrectionScript.isNotBlank()) {
                voiceCoach.speakEnglish(report.spokenCorrectionScript)
            }
            return
        }

        if (_isFreeChat.value) {
            val spoken = hypotheses.firstOrNull().orEmpty()
            val userMsg = ChatMessage(
                id = "user_${System.currentTimeMillis()}",
                isFromConan = false,
                englishText = spoken
            )
            _messages.value = _messages.value + userMsg

            viewModelScope.launch {
                try {
                    val reply = aiTutorRepository.respondToFreeChat(spoken)
                    val conanMsg = ChatMessage(
                        id = "conan_free_${System.currentTimeMillis()}",
                        isFromConan = true,
                        englishText = reply.englishReply,
                        arabicText = reply.arabicExplanation,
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
                        id = "err_${System.currentTimeMillis()}",
                        isFromConan = true,
                        englishText = "Let's try again slowly!",
                        arabicText = e.localizedMessage ?: "تعذّر توليد الرد المحلي."
                    )
                    _messages.value = _messages.value + errMsg
                }
            }
            return
        }

        // Guided Detective Scenario Mode
        val scenario = _selectedScenario.value
        val turn = scenario.turns.getOrNull(_turnIndex.value) ?: return
        val report = PronunciationEvaluator.evaluate(turn.expectedReplyEnglish, hypotheses)
        _latestReport.value = report

        val userMsg = ChatMessage(
            id = "user_${System.currentTimeMillis()}",
            isFromConan = false,
            englishText = report.recognizedText.ifBlank { hypotheses.firstOrNull().orEmpty() },
            report = report
        )
        _messages.value = _messages.value + userMsg

        if (_autoVoice.value && report.spokenCorrectionScript.isNotBlank()) {
            voiceCoach.speakEnglish(report.spokenCorrectionScript)
        }
    }

    class Factory(
        private val repository: LearningRepository,
        private val aiTutorRepository: AiTutorRepository,
        private val voiceCoach: VoiceCoachManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ConversationViewModel(repository, aiTutorRepository, voiceCoach) as T
        }
    }
}
