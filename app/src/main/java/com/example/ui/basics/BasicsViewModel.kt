package com.example.ui.basics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.BasicsCurriculum
import com.example.data.local.LessonProgressEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.BasicsLesson
import com.example.domain.model.LessonPhrase
import com.example.domain.model.PronunciationReport
import com.example.domain.model.WordSource
import com.example.speech.PronunciationEvaluator
import com.example.speech.SpeechListenState
import com.example.speech.VoiceCoachManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BasicsUiState(
    val lessons: List<BasicsLesson> = BasicsCurriculum.lessons,
    val progressByLesson: Map<String, LessonProgressEntity> = emptyMap(),
    val wordsSavedCount: Int = 0,
    val selectedLesson: BasicsLesson? = null,
    val practicingPhrase: LessonPhrase? = null,
    val latestReport: PronunciationReport? = null,
    val listenState: SpeechListenState = SpeechListenState.Idle,
    val isSpeechAvailable: Boolean = true,
    val savedPhraseNotice: String? = null
)

class BasicsViewModel(
    private val repository: LearningRepository,
    private val voiceCoach: VoiceCoachManager
) : ViewModel() {

    private val _selectedLesson = MutableStateFlow<BasicsLesson?>(null)
    private val _practicingPhrase = MutableStateFlow<LessonPhrase?>(null)
    private val _latestReport = MutableStateFlow<PronunciationReport?>(null)
    private val _savedNotice = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BasicsUiState> = combine(
        repository.lessonProgress,
        repository.savedWords,
        _selectedLesson,
        _practicingPhrase,
        _latestReport,
        voiceCoach.listenState,
        voiceCoach.isSpeechRecognitionAvailable,
        _savedNotice
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val progressList = values[0] as List<LessonProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val words = values[1] as List<*>
        val selectedLesson = values[2] as BasicsLesson?
        val practicingPhrase = values[3] as LessonPhrase?
        val latestReport = values[4] as PronunciationReport?
        val listenState = values[5] as SpeechListenState
        val isSpeechAvail = values[6] as Boolean
        val savedNotice = values[7] as String?

        BasicsUiState(
            lessons = BasicsCurriculum.lessons,
            progressByLesson = progressList.associateBy { it.lessonId },
            wordsSavedCount = words.size,
            selectedLesson = selectedLesson,
            practicingPhrase = practicingPhrase,
            latestReport = latestReport,
            listenState = listenState,
            isSpeechAvailable = isSpeechAvail,
            savedPhraseNotice = savedNotice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = BasicsUiState()
    )

    init {
        viewModelScope.launch {
            voiceCoach.listenState.collect { state ->
                val phrase = _practicingPhrase.value ?: return@collect
                if (state is SpeechListenState.Result) {
                    evaluateSpokenHypotheses(phrase, state.hypotheses)
                    voiceCoach.resetListenState()
                }
            }
        }
    }

    fun openLesson(lesson: BasicsLesson) {
        _selectedLesson.value = lesson
        _practicingPhrase.value = null
        _latestReport.value = null
    }

    fun closeLesson() {
        _selectedLesson.value = null
        _practicingPhrase.value = null
        _latestReport.value = null
        voiceCoach.stopListening()
        voiceCoach.resetListenState()
    }

    fun selectPhraseForPractice(phrase: LessonPhrase) {
        _practicingPhrase.value = phrase
        _latestReport.value = null
        voiceCoach.resetListenState()
    }

    fun dismissPracticeSheet() {
        _practicingPhrase.value = null
        _latestReport.value = null
        voiceCoach.stopListening()
        voiceCoach.resetListenState()
    }

    fun speakPhrase(text: String, slow: Boolean) {
        voiceCoach.speakEnglish(text, slow = slow)
    }

    fun toggleMicListening() {
        if (voiceCoach.listenState.value is SpeechListenState.Listening) {
            voiceCoach.stopListening()
        } else {
            _latestReport.value = null
            voiceCoach.startListening()
        }
    }

    fun evaluateTypedAttempt(typedText: String) {
        val phrase = _practicingPhrase.value ?: return
        evaluateSpokenHypotheses(phrase, listOf(typedText))
    }

    fun saveKeyWord(englishWord: String) {
        viewModelScope.launch {
            repository.saveLessonWord(englishWord, WordSource.LESSON)
            _savedNotice.value = "تم حفظ \"$englishWord\" في مفكرة الكلمات!"
        }
    }

    fun clearSavedNotice() {
        _savedNotice.value = null
    }

    private fun evaluateSpokenHypotheses(phrase: LessonPhrase, hypotheses: List<String>) {
        val report = PronunciationEvaluator.evaluate(phrase.english, hypotheses)
        _latestReport.value = report
        if (report.spokenCorrectionScript.isNotBlank()) {
            voiceCoach.speakEnglish(report.spokenCorrectionScript, slow = false)
        }

        val lesson = _selectedLesson.value ?: return
        viewModelScope.launch {
            val currentProgress = uiState.value.progressByLesson[lesson.id]
            val phraseIndex = lesson.phrases.indexOfFirst { it.id == phrase.id } + 1
            val newCompleted = maxOf(currentProgress?.completedPhrases ?: 0, if (report.scorePercent >= 60) phraseIndex else 0)
            val newBest = maxOf(currentProgress?.bestScore ?: 0, report.scorePercent)
            repository.updateLessonProgress(
                lessonId = lesson.id,
                completedPhrases = newCompleted.coerceAtMost(lesson.phrases.size),
                totalPhrases = lesson.phrases.size,
                bestScore = newBest
            )
        }
    }

    class Factory(
        private val repository: LearningRepository,
        private val voiceCoach: VoiceCoachManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BasicsViewModel(repository, voiceCoach) as T
        }
    }
}
