package com.example.ui.yemen7

import android.content.Intent
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.books.PdfBookPageRenderer
import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.data.local.LessonProgressEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.LessonSkillRecord
import com.example.domain.model.PronunciationReport
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniExerciseEvaluator
import com.example.domain.model.YemeniExerciseType
import com.example.domain.model.YemeniPageGuide
import com.example.domain.model.YemeniSemester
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
    LESSONS("الدروس والحوار"),
    BOOK("تصفح الكتاب"),
    WORKBOOK("تمارين الدرس والنشاط"),
    VOCABULARY("المفردات")
}

data class YemeniTutorUiState(
    val units: List<YemeniUnit> = YemeniCurriculumCatalog.units,
    val selectedSemester: YemeniSemester = YemeniSemester.FIRST,
    val selectedUnit: YemeniUnit = YemeniCurriculumCatalog.units.first(),
    val activeTab: YemeniTutorTab = YemeniTutorTab.LESSONS,
    val selectedBookType: YemeniBookType = YemeniBookType.PUPIL_BOOK,
    val currentPdfPage: Int = 4,
    val totalPdfPages: Int = 65,
    val pageBitmap: Bitmap? = null,
    val isLoadingPage: Boolean = false,
    val pageError: String? = null,
    val currentPageGuide: YemeniPageGuide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, 4),
    val selectedAnswers: Map<String, String> = emptyMap(),
    val typedMissingAnswers: Map<String, String> = emptyMap(),
    val checkedExerciseIds: Set<String> = emptySet(),
    val selectedExamLessonId: String? = null,
    val selectedExerciseTypeFilter: YemeniExerciseType? = null,
    val vocabSearchQuery: String = "",
    val progressByUnit: Map<String, LessonProgressEntity> = emptyMap(),
    val learningPathSkills: Map<String, LessonSkillRecord> = emptyMap(),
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
        val page: Int = 4,
        val totalPages: Int = 65,
        val bitmap: Bitmap? = null,
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private data class ExamFilterState(
        val lessonId: String? = null,
        val exerciseType: YemeniExerciseType? = null,
        val vocabQuery: String = ""
    )

    private data class PracticeState(
        val practicingText: String? = null,
        val latestReport: PronunciationReport? = null,
        val notice: String? = null
    )

    private val _unitNumber = MutableStateFlow(1)
    private val _activeTab = MutableStateFlow(YemeniTutorTab.LESSONS)
    private val _bookState = MutableStateFlow(BookRenderState())
    private val _selectedAnswers = MutableStateFlow<Map<String, String>>(emptyMap())
    private val _typedMissingAnswers = MutableStateFlow<Map<String, String>>(emptyMap())
    private val _checkedExercises = MutableStateFlow<Set<String>>(emptySet())
    private val _examFilter = MutableStateFlow(ExamFilterState())
    private val _practiceState = MutableStateFlow(PracticeState())

    val uiState: StateFlow<YemeniTutorUiState> = combine(
        _unitNumber,
        _activeTab,
        _bookState,
        _selectedAnswers,
        _typedMissingAnswers,
        _checkedExercises,
        _examFilter,
        repository.lessonProgress,
        repository.savedWords,
        _practiceState,
        voiceCoach.listenState,
        voiceCoach.isSpeechRecognitionAvailable,
        repository.learningPathSkills
    ) { values ->
        val unitNum = values[0] as Int
        val tab = values[1] as YemeniTutorTab
        val book = values[2] as BookRenderState
        @Suppress("UNCHECKED_CAST")
        val answers = values[3] as Map<String, String>
        @Suppress("UNCHECKED_CAST")
        val typedMissing = values[4] as Map<String, String>
        @Suppress("UNCHECKED_CAST")
        val checked = values[5] as Set<String>
        val examFilter = values[6] as ExamFilterState
        @Suppress("UNCHECKED_CAST")
        val progressList = values[7] as List<LessonProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val savedWords = values[8] as List<com.example.data.local.WordEntity>
        val practice = values[9] as PracticeState
        val rawListen = values[10] as SpeechListenState
        val listenState = when (rawListen) {
            is SpeechListenState.Listening -> if (rawListen.owner == VOICE_OWNER) rawListen else SpeechListenState.Idle
            is SpeechListenState.Error -> if (rawListen.owner == VOICE_OWNER) rawListen else SpeechListenState.Idle
            is SpeechListenState.Result -> if (rawListen.owner == VOICE_OWNER) rawListen else SpeechListenState.Idle
            SpeechListenState.Idle -> SpeechListenState.Idle
        }
        val speechAvail = values[11] as Boolean
        @Suppress("UNCHECKED_CAST")
        val skillRecords = values[12] as Map<String, LessonSkillRecord>

        val unit = YemeniCurriculumCatalog.getUnit(unitNum)
        YemeniTutorUiState(
            units = YemeniCurriculumCatalog.unitsForSemester(unit.semester),
            selectedSemester = unit.semester,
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
            typedMissingAnswers = typedMissing,
            checkedExerciseIds = checked,
            selectedExamLessonId = examFilter.lessonId,
            selectedExerciseTypeFilter = examFilter.exerciseType,
            vocabSearchQuery = examFilter.vocabQuery,
            progressByUnit = progressList.associateBy { it.lessonId },
            learningPathSkills = skillRecords,
            savedWordSet = savedWords.map { it.englishWord.lowercase() }.toSet(),
            practicingText = practice.practicingText,
            latestReport = practice.latestReport,
            listenState = listenState,
            isSpeechAvailable = speechAvail,
            noticeMessage = practice.notice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = YemeniTutorUiState()
    )

    init {
        loadBookPage(YemeniBookType.PUPIL_BOOK, 4)
        viewModelScope.launch {
            voiceCoach.listenState.collect { state ->
                if (state is SpeechListenState.Result && state.owner == VOICE_OWNER) {
                    val target = _practiceState.value.practicingText ?: return@collect
                    evaluateAttempt(target, state.hypotheses)
                    voiceCoach.resetListenState(VOICE_OWNER)
                }
            }
        }
    }

    fun selectSemester(semester: YemeniSemester) {
        val current = YemeniCurriculumCatalog.getUnit(_unitNumber.value)
        if (current.semester != semester) {
            val targetUnit = YemeniCurriculumCatalog.unitsForSemester(semester).first().unitNumber
            selectUnit(targetUnit)
        }
    }

    fun selectUnit(unitNumber: Int) {
        _unitNumber.value = unitNumber
        _examFilter.value = ExamFilterState()
        val unit = YemeniCurriculumCatalog.getUnit(unitNumber)
        val book = _bookState.value.bookType
        val startPage = if (book == YemeniBookType.PUPIL_BOOK) unit.pupilStartPdfPage else unit.workbookStartPdfPage
        loadBookPage(book, startPage)
    }

    fun selectTab(tab: YemeniTutorTab) {
        _activeTab.value = tab
    }

    fun openExamForLesson(lessonId: String) {
        _examFilter.value = _examFilter.value.copy(lessonId = lessonId, exerciseType = null)
        _activeTab.value = YemeniTutorTab.WORKBOOK
    }

    fun openFullUnitExercises() {
        _examFilter.value = _examFilter.value.copy(lessonId = null, exerciseType = null)
        _activeTab.value = YemeniTutorTab.WORKBOOK
    }

    fun openUnitVocab() {
        _activeTab.value = YemeniTutorTab.VOCABULARY
    }

    fun selectExamLessonFilter(lessonId: String?) {
        _examFilter.value = _examFilter.value.copy(lessonId = lessonId)
    }

    fun selectExerciseTypeFilter(type: YemeniExerciseType?) {
        _examFilter.value = _examFilter.value.copy(exerciseType = type)
    }

    fun updateVocabSearchQuery(query: String) {
        _examFilter.value = _examFilter.value.copy(vocabQuery = query)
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
        val clamped = page.coerceIn(1, current.totalPages)
        val guide = YemeniCurriculumCatalog.explainBookPage(current.bookType, clamped)
        if (guide.unitNumber in 1..8) {
            _unitNumber.value = guide.unitNumber
        }
        loadBookPage(current.bookType, clamped)
    }

    private var loadPageJob: kotlinx.coroutines.Job? = null

    private fun loadBookPage(bookType: YemeniBookType, page: Int) {
        loadPageJob?.cancel()
        loadPageJob = viewModelScope.launch {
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
                if (rendered.pageNumber1Based < rendered.totalPages) {
                    launch {
                        pdfRenderer.prefetchPage(bookType, rendered.pageNumber1Based + 1)
                    }
                }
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
        _typedMissingAnswers.value = _typedMissingAnswers.value + (exerciseId to option)
    }

    fun updateMissingLettersInput(exerciseId: String, value: String) {
        _typedMissingAnswers.value = _typedMissingAnswers.value + (exerciseId to value)
    }

    fun checkExercise(exercise: YemeniExercise) {
        val selected = _selectedAnswers.value[exercise.id]
        val typed = _typedMissingAnswers.value[exercise.id]
        if (!YemeniExerciseEvaluator.hasAttempt(exercise, selected, typed)) return

        _checkedExercises.value = _checkedExercises.value + exercise.id
        persistUnitExamProgress()

        if (YemeniExerciseEvaluator.isAnswerCorrect(exercise, selected, typed)) {
            voiceCoach.speakEnglish(exercise.correctAnswer, slow = false)
        }
    }

    fun gradeAllVisibleExercises(visibleExercises: List<YemeniExercise>) {
        val attemptedIds = visibleExercises.filter { ex ->
            YemeniExerciseEvaluator.hasAttempt(
                ex,
                _selectedAnswers.value[ex.id],
                _typedMissingAnswers.value[ex.id]
            )
        }.map { it.id }

        if (attemptedIds.isEmpty()) {
            _practiceState.value = _practiceState.value.copy(
                notice = "أجب عن سؤال واحد على الأقل قبل التصحيح الجماعي!"
            )
            return
        }
        _checkedExercises.value = _checkedExercises.value + attemptedIds
        persistUnitExamProgress()
    }

    fun resetCurrentExam(visibleExercises: List<YemeniExercise>) {
        val ids = visibleExercises.map { it.id }.toSet()
        _checkedExercises.value = _checkedExercises.value - ids
        _selectedAnswers.value = _selectedAnswers.value - ids
        _typedMissingAnswers.value = _typedMissingAnswers.value - ids
    }

    private fun persistUnitExamProgress() {
        val unit = YemeniCurriculumCatalog.getUnit(_unitNumber.value)
        val correctCount = unit.workbookExercises.count { ex ->
            ex.id in _checkedExercises.value && YemeniExerciseEvaluator.isAnswerCorrect(
                ex,
                _selectedAnswers.value[ex.id],
                _typedMissingAnswers.value[ex.id]
            )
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
            _practiceState.value = _practiceState.value.copy(
                notice = "تم حفظ \"${item.english}\" في قاموسك الشخصي!"
            )
        }
    }

    fun saveAllUnitVocabToWordbook(unit: YemeniUnit) {
        viewModelScope.launch {
            unit.vocabulary.forEach { item ->
                repository.saveYemenVocabWord(
                    englishWord = item.english,
                    arabicTranslation = item.arabic,
                    phonetic = item.phonetic,
                    exampleEnglish = item.exampleEnglish,
                    exampleArabic = item.exampleArabic
                )
            }
            _practiceState.value = _practiceState.value.copy(
                notice = "تم حفظ جميع مفردات الوحدة ${unit.unitNumber} (${unit.vocabulary.size} مفردة) في قاموسك!"
            )
        }
    }

    fun clearNotice() {
        _practiceState.value = _practiceState.value.copy(notice = null)
    }

    fun speakEnglish(text: String, slow: Boolean = false) {
        voiceCoach.speakEnglish(text, slow = slow)
    }

    fun startPractice(text: String) {
        _practiceState.value = _practiceState.value.copy(
            practicingText = text,
            latestReport = null
        )
        voiceCoach.resetListenState(VOICE_OWNER)
    }

    fun dismissPractice() {
        _practiceState.value = _practiceState.value.copy(
            practicingText = null,
            latestReport = null
        )
        voiceCoach.stopListening()
        voiceCoach.resetListenState(VOICE_OWNER)
    }

    fun toggleMicListening() {
        val current = voiceCoach.listenState.value
        if (current is SpeechListenState.Listening && current.owner == VOICE_OWNER) {
            voiceCoach.stopListening()
        } else {
            _practiceState.value = _practiceState.value.copy(latestReport = null)
            voiceCoach.startListening(VOICE_OWNER)
        }
    }

    fun createSystemSpeechIntent(): Intent {
        val target = _practiceState.value.practicingText.orEmpty()
        return voiceCoach.createSystemSpeechIntent(
            if (target.isNotBlank()) "Say: $target" else "Speak in English"
        )
    }

    fun submitSystemSpeechResults(hypotheses: List<String>) {
        val target = _practiceState.value.practicingText ?: return
        val clean = hypotheses.map { it.trim() }.filter { it.isNotBlank() }
        if (clean.isNotEmpty()) {
            voiceCoach.resetListenState(VOICE_OWNER)
            evaluateAttempt(target, clean)
        }
    }

    fun evaluateTypedAttempt(text: String) {
        val target = _practiceState.value.practicingText ?: return
        evaluateAttempt(target, listOf(text))
    }

    private fun evaluateAttempt(target: String, hypotheses: List<String>) {
        val report = PronunciationEvaluator.evaluate(target, hypotheses)
        _practiceState.value = _practiceState.value.copy(latestReport = report)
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
