package com.example.ui.basics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.BasicsCurriculum
import com.example.data.local.LessonProgressEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.BasicsLesson
import com.example.domain.model.CefrLevel
import com.example.domain.model.LessonPhrase
import com.example.domain.model.PronunciationReport
import com.example.domain.model.WordSource
import com.example.speech.PronunciationEvaluator
import com.example.speech.SpeechListenState
import com.example.speech.VoiceCoachManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BasicsUiState(
    val selectedLevel: CefrLevel = CefrLevel.A1,
    val lessons: List<BasicsLesson> = BasicsCurriculum.lessons,
    val levelLessons: List<BasicsLesson> = BasicsCurriculum.lessons.filter { it.cefrLevel == CefrLevel.A1 },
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

    companion object {
        const val VOICE_OWNER = "basics"
    }

    private val _selectedLevel = MutableStateFlow(CefrLevel.A1)
    private val _selectedLesson = MutableStateFlow<BasicsLesson?>(null)
    private val _practicingPhrase = MutableStateFlow<LessonPhrase?>(null)
    private val _latestReport = MutableStateFlow<PronunciationReport?>(null)
    private val _savedNotice = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BasicsUiState> = combine(
        _selectedLevel,
        repository.lessonProgress,
        repository.savedWords,
        _selectedLesson,
        _practicingPhrase,
        _latestReport,
        voiceCoach.listenState,
        voiceCoach.isSpeechRecognitionAvailable,
        _savedNotice
    ) { values ->
        val selectedLevel = values[0] as CefrLevel
        @Suppress("UNCHECKED_CAST")
        val progressList = values[1] as List<LessonProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val words = values[2] as List<*>
        val selectedLesson = values[3] as BasicsLesson?
        val practicingPhrase = values[4] as LessonPhrase?
        val latestReport = values[5] as PronunciationReport?
        val rawListenState = values[6] as SpeechListenState
        val listenState = when (rawListenState) {
            is SpeechListenState.Listening ->
                if (rawListenState.owner == VOICE_OWNER) rawListenState else SpeechListenState.Idle
            is SpeechListenState.Error ->
                if (rawListenState.owner == VOICE_OWNER) rawListenState else SpeechListenState.Idle
            is SpeechListenState.Result ->
                if (rawListenState.owner == VOICE_OWNER) rawListenState else SpeechListenState.Idle
            SpeechListenState.Idle -> SpeechListenState.Idle
        }
        val isSpeechAvail = values[7] as Boolean
        val savedNotice = values[8] as String?

        BasicsUiState(
            selectedLevel = selectedLevel,
            lessons = BasicsCurriculum.lessons,
            levelLessons = BasicsCurriculum.lessons.filter { it.cefrLevel == selectedLevel },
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
                if (state is SpeechListenState.Result && state.owner == VOICE_OWNER) {
                    val phrase = _practicingPhrase.value ?: return@collect
                    evaluateSpokenHypotheses(phrase, state.hypotheses)
                    voiceCoach.resetListenState(VOICE_OWNER)
                }
            }
        }
    }

    fun selectLevel(level: CefrLevel) {
        _selectedLevel.value = level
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
        voiceCoach.resetListenState(VOICE_OWNER)
    }

    fun selectPhraseForPractice(phrase: LessonPhrase) {
        _practicingPhrase.value = phrase
        _latestReport.value = null
        voiceCoach.resetListenState(VOICE_OWNER)
    }

    fun dismissPracticeSheet() {
        _practicingPhrase.value = null
        _latestReport.value = null
        voiceCoach.stopListening()
        voiceCoach.resetListenState(VOICE_OWNER)
    }

    fun speakPhrase(text: String, slow: Boolean) {
        voiceCoach.speakEnglish(text, slow = slow)
    }

    fun toggleMicListening() {
        val current = voiceCoach.listenState.value
        if (current is SpeechListenState.Listening && current.owner == VOICE_OWNER) {
            voiceCoach.stopListening()
        } else {
            _latestReport.value = null
            voiceCoach.startListening(VOICE_OWNER)
        }
    }

    fun evaluateTypedAttempt(typedText: String) {
        val phrase = _practicingPhrase.value ?: return
        evaluateSpokenHypotheses(phrase, listOf(typedText))
    }

    fun saveKeyWord(englishWord: String) {
        viewModelScope.launch {
            repository.saveLessonWord(englishWord, WordSource.LESSON)
            _savedNotice.value = "تم حفظ \"$englishWord\" في قاموسك الشخصي!"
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
            repository.recordLessonPhraseProgress(
                lessonId = lesson.id,
                phraseId = phrase.id,
                totalPhrases = lesson.phrases.size,
                score = report.scorePercent,
                previousBestScore = currentProgress?.bestScore ?: 0,
                previousCompletedCount = currentProgress?.completedPhrases ?: 0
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
