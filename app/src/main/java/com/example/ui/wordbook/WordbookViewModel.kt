package com.example.ui.wordbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.lexicon.LexiconEntry
import com.example.data.lexicon.OfflineLexicon
import com.example.data.local.WordEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.WordSource
import com.example.speech.VoiceCoachManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class WordbookFilter {
    ALL,
    PERSONAL,
    CAMERA_AND_GALLERY,
    LESSON,
    MASTERED
}

data class WordbookUiState(
    val words: List<WordEntity> = emptyList(),
    val totalWordsCount: Int = 0,
    val masteredCount: Int = 0,
    val personalCount: Int = 0,
    val searchQuery: String = "",
    val activeFilter: WordbookFilter = WordbookFilter.ALL
)

class WordbookViewModel(
    private val repository: LearningRepository,
    private val voiceCoach: VoiceCoachManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _activeFilter = MutableStateFlow(WordbookFilter.ALL)

    val uiState: StateFlow<WordbookUiState> = combine(
        repository.savedWords,
        _searchQuery,
        _activeFilter
    ) { allWords, query, filter ->
        val filtered = allWords.filter { word ->
            val matchesFilter = when (filter) {
                WordbookFilter.ALL -> true
                WordbookFilter.PERSONAL -> word.source == WordSource.PERSONAL.name
                WordbookFilter.CAMERA_AND_GALLERY ->
                    word.source == WordSource.CAMERA.name || word.source == WordSource.GALLERY.name
                WordbookFilter.LESSON -> word.source == WordSource.LESSON.name
                WordbookFilter.MASTERED -> word.mastered
            }
            val matchesQuery = query.isBlank() ||
                word.englishWord.contains(query, ignoreCase = true) ||
                word.arabicTranslation.contains(query, ignoreCase = true) ||
                word.exampleEnglish.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        WordbookUiState(
            words = filtered,
            totalWordsCount = allWords.size,
            masteredCount = allWords.count { it.mastered },
            personalCount = allWords.count { it.source == WordSource.PERSONAL.name },
            searchQuery = query,
            activeFilter = filter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = WordbookUiState()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectFilter(filter: WordbookFilter) {
        _activeFilter.value = filter
    }

    fun lookupLexiconSuggestion(englishWord: String): LexiconEntry? {
        return OfflineLexicon.lookup(englishWord)
    }

    fun addCustomWord(
        englishWord: String,
        arabicTranslation: String,
        phonetic: String,
        partOfSpeech: String,
        exampleEnglish: String,
        exampleArabic: String
    ) {
        viewModelScope.launch {
            repository.saveCustomWord(
                englishWord = englishWord,
                arabicTranslation = arabicTranslation,
                phonetic = phonetic,
                partOfSpeech = partOfSpeech,
                exampleEnglish = exampleEnglish,
                exampleArabic = exampleArabic
            )
        }
    }

    fun updateCustomWord(
        id: Long,
        englishWord: String,
        arabicTranslation: String,
        phonetic: String,
        partOfSpeech: String,
        exampleEnglish: String,
        exampleArabic: String
    ) {
        viewModelScope.launch {
            repository.updateCustomWord(
                id = id,
                englishWord = englishWord,
                arabicTranslation = arabicTranslation,
                phonetic = phonetic,
                partOfSpeech = partOfSpeech,
                exampleEnglish = exampleEnglish,
                exampleArabic = exampleArabic
            )
        }
    }

    fun toggleMastered(word: WordEntity) {
        viewModelScope.launch {
            repository.toggleMastered(word.id, !word.mastered)
        }
    }

    fun deleteWord(word: WordEntity) {
        viewModelScope.launch {
            repository.deleteWord(word.id)
        }
    }

    fun speakWord(text: String, slow: Boolean = false) {
        voiceCoach.speakEnglish(text, slow = slow)
    }

    class Factory(
        private val repository: LearningRepository,
        private val voiceCoach: VoiceCoachManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WordbookViewModel(repository, voiceCoach) as T
        }
    }
}
