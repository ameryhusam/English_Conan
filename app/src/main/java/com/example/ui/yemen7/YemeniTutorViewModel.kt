package com.example.ui.yemen7

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.books.PdfBookPageRenderer
import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.data.local.LessonProgressEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.PronunciationReport
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniPageGuide
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem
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

enum class YemeniTutorTab(val labelArabic: String) {
    LESSONS("الشرح والحوار"),
    BOOK("تصفح الكتاب"),
    WORKBOOK("تمارين النشاط"),
    VOCABULARY("المفردات")
}

data class YemeniTutorUiState(
    val units: List<YemeniUnit> = YemeniCurriculumCatalog.units,
    val selectedUnit: YemeniUnit = YemeniCurriculumCatalog.units.first(),
    val activeTab: YemeniTutorTab = YemeniTutorTab.LESSONS,
    val selectedBookType: YemeniBookType = YemeniBookType.PUPIL_BOOK,
    val currentPdfPage: Int = 3,
    val totalPdfPages: Int = 65,
    val pageBitmap: Bitmap? = null,
    val isLoadingPage: Boolean = false,
    val pageError: String? = null,
    val currentPageGuide: YemeniPageGuide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, 3),
    val selectedAnswers: Map<String, String> = emptyMap(),
    val checkedExerciseIds: Set<String> = emptySet(),
    val progressByUnit: Map<String, LessonProgressEntity> = emptyMap(),
    val savedWordSet: Set<String> = emptySet(),
    val practicingText: String? = null,
    val latestReport: PronunciationReport? = null,
    val listenState: SpeechListenState = SpeechListenState.Idle,
    val isSpeechAvailable: Boolean = true,
    val noticeMessage: String? = null
)

class YemeniTutorViewModel(
    private val pdfRenderer: PdfBookPageRenderer,
    private val repository: LearningRepository,
    private val voiceCoach: VoiceCoachManager
) : ViewModel() {

    companion object {
        const val VOICE_OWNER = "yemeni_tutor"
    }

    private data class BookRenderState(
        val bookType: YemeniBookType = YemeniBookType.PUPIL_BOOK,
        val page: Int = 3,
        val totalPages: Int = 65,
        val bitmap: Bitmap? = null,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private val _unitNumber = MutableStateFlow(1)
    private val _activeTab = MutableStateFlow(YemeniTutorTab.LESSONS)
    private val _bookState = MutableStateFlow(BookRenderState())
    private val _selectedAnswers = MutableStateFlow<Map<String, String>>(emptyMap())
    private val _checkedExercises = MutableStateFlow<Set<String>>(emptySet())
    private val _practicingText = MutableStateFlow<String?>(null)
    private val _latestReport = MutableStateFlow<PronunciationReport?>(null)
    private val _notice = MutableStateFlow<String?>(null)

    val uiState: StateFlow<YemeniTutorUiState> = combine(
        _unitNumber,
        _activeTab,
        _bookState,
        _selectedAnswers,
        _checkedExercises,
        repository.lessonProgress,
        repository.savedWords,
        _practicingText,
        _latestReport,
        voiceCoach.listenState,
        voiceCoach.isSpeechRecognitionAvailable,
        _notice
    ) { values ->
        val unitNum = values[0] as Int
        val tab = values[1] as YemeniTutorTab
        val book = values[2] as BookRenderState
        @Suppress("UNCHECKED_CAST")
        val answers = values[3] as Map<String, String>
        @Suppress("UNCHECKED_CAST")
        val checked = values[4] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val progressList = values[5] as List<LessonProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val savedWords = values[6] as List<com.example.data.local.WordEntity>
        val practicing = values[7] as String?
        val report = values[8] as PronunciationReport?
        val rawListen = values[9] as SpeechListenState
        val listenState = when (rawListen) {
            is SpeechListenState.Listening -> if (rawListen.owner == VOICE_OWNER) rawListen else SpeechListenState.Idle
            is SpeechListenState.Error -> if (rawListen.owner == VOICE_OWNER) rawListen else SpeechListenState.Idle
            is SpeechListenState.Result -> if (rawListen.owner == VOICE_OWNER) rawListen else SpeechListenState.Idle
            SpeechListenState.Idle -> SpeechListenState.Idle
        }
        val speechAvail = values[10] as Boolean
        val notice = values[11] as String?

        val unit = YemeniCurriculumCatalog.getUnit(unitNum)
        YemeniTutorUiState(
            units = YemeniCurriculumCatalog.units,
            selectedUnit = unit,
            activeTab = tab,
            selectedBookType = book.bookType,
            currentPdfPage = book.page,
            totalPdfPages = book.totalPages,
            pageBitmap = book.bitmap,
            isLoadingPage = book.isLoading,
            pageError = book.error,
            currentPageGuide = YemeniCurriculumCatalog.explainBookPage(book.bookType, book.page),
            selectedAnswers = answers,
            checkedExerciseIds = checked,
            progressByUnit = progressList.associateBy { it.lessonId },
            savedWordSet = savedWords.map { it.englishWord.lowercase() }.toSet(),
            practicingText = practicing,
            latestReport = report,
            listenState = listenState,
            isSpeechAvailable = speechAvail,
            noticeMessage = notice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = YemeniTutorUiState()
    )

    init {
        loadBookPage(YemeniBookType.PUPIL_BOOK, 3)
        viewModelScope.launch {
            voiceCoach.listenState.collect { state ->
                if (state is SpeechListenState.Result && state.owner == VOICE_OWNER) {
                    val target = _practicingText.value ?: return@collect
                    evaluateAttempt(target, state.hypotheses)
                    voiceCoach.resetListenState(VOICE_OWNER)
                }
            }
        }
    }

    fun selectUnit(unitNumber: Int) {
        _unitNumber.value = unitNumber
        val unit = YemeniCurriculumCatalog.getUnit(unitNumber)
        val book = _bookState.value.bookType
        val startPage = if (book == YemeniBookType.PUPIL_BOOK) unit.pupilStartPdfPage else unit.workbookStartPdfPage
        loadBookPage(book, startPage)
    }

    fun selectTab(tab: YemeniTutorTab) {
        _activeTab.value = tab
    }

    fun openBookAtCurrentUnit(bookType: YemeniBookType) {
        val unit = YemeniCurriculumCatalog.getUnit(_unitNumber.value)
        val startPage = if (bookType == YemeniBookType.PUPIL_BOOK) unit.pupilStartPdfPage else unit.workbookStartPdfPage
        _activeTab.value = YemeniTutorTab.BOOK
        loadBookPage(bookType, startPage)
    }

    fun switchBookType(bookType: YemeniBookType) {
        val unit = YemeniCurriculumCatalog.getUnit(_unitNumber.value)
        val startPage = if (bookType == YemeniBookType.PUPIL_BOOK) unit.pupilStartPdfPage else unit.workbookStartPdfPage
        loadBookPage(bookType, startPage)
    }

    fun goToNextPage() {
        val current = _bookState.value
        if (current.page < current.totalPages) {
            loadBookPage(current.bookType, current.page + 1)
        }
    }

    fun goToPreviousPage() {
        val current = _bookState.value
        if (current.page > 1) {
            loadBookPage(current.bookType, current.page - 1)
        }
    }

    fun jumpToPage(page: Int) {
        val current = _bookState.value
        loadBookPage(current.bookType, page.coerceIn(1, current.totalPages))
    }

    private fun loadBookPage(bookType: YemeniBookType, page: Int) {
        viewModelScope.launch {
            _bookState.value = _bookState.value.copy(
                bookType = bookType,
                page = page,
                isLoading = true,
                error = null
            )
            try {
                val rendered = pdfRenderer.renderPage(bookType, page)
                _bookState.value = BookRenderState(
                    bookType = bookType,
                    page = rendered.pageNumber1Based,
                    totalPages = rendered.totalPages,
                    bitmap = rendered.bitmap,
                    isLoading = false,
                    error = null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _bookState.value = _bookState.value.copy(
                    isLoading = false,
                    error = "تعذّر فتح صفحة الكتاب: ${e.localizedMessage ?: "خطأ في قراءة PDF"}"
                )
            }
        }
    }

    fun selectExerciseOption(exerciseId: String, option: String) {
        _selectedAnswers.value = _selectedAnswers.value + (exerciseId to option)
    }

    fun checkExercise(exercise: YemeniExercise) {
        val selected = _selectedAnswers.value[exercise.id] ?: return
        _checkedExercises.value = _checkedExercises.value + exercise.id
        val unit = YemeniCurriculumCatalog.getUnit(_unitNumber.value)
        val correctCount = unit.workbookExercises.count { ex ->
            ex.id in _checkedExercises.value && _selectedAnswers.value[ex.id] == ex.correctAnswer
        }
        val total = unit.workbookExercises.size.coerceAtLeast(1)
        val pct = (correctCount * 100) / total
        viewModelScope.launch {
            val prev = uiState.value.progressByUnit[unit.id]
            repository.updateLessonProgress(
                lessonId = unit.id,
                completedPhrases = maxOf(prev?.completedPhrases ?: 0, correctCount),
                totalPhrases = total,
                bestScore = maxOf(prev?.bestScore ?: 0, pct)
            )
        }
        if (selected == exercise.correctAnswer) {
            voiceCoach.speakEnglish(exercise.correctAnswer, slow = false)
        }
    }

    fun saveVocabToWordbook(item: YemeniVocabItem) {
        viewModelScope.launch {
            repository.saveYemenVocabWord(
                englishWord = item.english,
                arabicTranslation = item.arabic,
                phonetic = item.phonetic,
                exampleEnglish = item.exampleEnglish,
                exampleArabic = item.exampleArabic
            )
            _notice.value = "تم حفظ \"${item.english}\" في قاموسك الشخصي!"
        }
    }

    fun clearNotice() {
        _notice.value = null
    }

    fun speakEnglish(text: String, slow: Boolean = false) {
        voiceCoach.speakEnglish(text, slow = slow)
    }

    fun startPractice(text: String) {
        _practicingText.value = text
        _latestReport.value = null
        voiceCoach.resetListenState(VOICE_OWNER)
    }

    fun dismissPractice() {
        _practicingText.value = null
        _latestReport.value = null
        voiceCoach.stopListening()
        voiceCoach.resetListenState(VOICE_OWNER)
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

    fun evaluateTypedAttempt(text: String) {
        val target = _practicingText.value ?: return
        evaluateAttempt(target, listOf(text))
    }

    private fun evaluateAttempt(target: String, hypotheses: List<String>) {
        val report = PronunciationEvaluator.evaluate(target, hypotheses)
        _latestReport.value = report
        if (report.spokenCorrectionScript.isNotBlank()) {
            voiceCoach.speakEnglish(report.spokenCorrectionScript, slow = false)
        }
    }

    class Factory(
        private val pdfRenderer: PdfBookPageRenderer,
        private val repository: LearningRepository,
        private val voiceCoach: VoiceCoachManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return YemeniTutorViewModel(pdfRenderer, repository, voiceCoach) as T
        }
    }
}
