package com.example.data.repository

import com.example.data.lexicon.OfflineLexicon
import com.example.data.local.LessonProgressDao
import com.example.data.local.LessonProgressEntity
import com.example.data.local.WordDao
import com.example.data.local.WordEntity
import com.example.domain.model.OcrExtractedWord
import com.example.domain.model.WordSource
import kotlinx.coroutines.flow.Flow

class LearningRepository(
    private val wordDao: WordDao,
    private val lessonProgressDao: LessonProgressDao
) {
    val savedWords: Flow<List<WordEntity>> = wordDao.observeAllWords()
    val lessonProgress: Flow<List<LessonProgressEntity>> = lessonProgressDao.observeAllProgress()

    suspend fun saveOcrWord(word: OcrExtractedWord, source: WordSource) {
        wordDao.upsertWord(
            WordEntity(
                englishWord = word.englishWord.trim(),
                arabicTranslation = word.arabicTranslation,
                phonetic = word.phonetic,
                partOfSpeech = word.partOfSpeech,
                exampleEnglish = word.exampleEnglish,
                exampleArabic = word.exampleArabic,
                source = source.name
            )
        )
    }

    suspend fun saveLessonWord(englishWord: String, source: WordSource = WordSource.LESSON) {
        val entry = OfflineLexicon.lookup(englishWord)
        wordDao.upsertWord(
            WordEntity(
                englishWord = entry?.word ?: englishWord,
                arabicTranslation = entry?.arabic ?: "كلمة من الدرس",
                phonetic = entry?.phonetic ?: "",
                partOfSpeech = entry?.partOfSpeech ?: "عبارة",
                exampleEnglish = entry?.exampleEnglish ?: englishWord,
                exampleArabic = entry?.exampleArabic ?: "",
                source = source.name
            )
        )
    }

    suspend fun toggleMastered(id: Long, mastered: Boolean) {
        wordDao.setMastered(id, mastered)
    }

    suspend fun deleteWord(id: Long) {
        wordDao.deleteWordById(id)
    }

    suspend fun removeSavedWordByEnglish(englishWord: String) {
        wordDao.deleteByEnglishWord(englishWord.trim())
    }

    suspend fun recordWordPractice(englishWord: String, score: Int) {
        wordDao.recordWordPractice(englishWord, score)
    }

    suspend fun updateLessonProgress(
        lessonId: String,
        completedPhrases: Int,
        totalPhrases: Int,
        bestScore: Int
    ) {
        lessonProgressDao.upsertProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                completedPhrases = completedPhrases,
                totalPhrases = totalPhrases,
                bestScore = bestScore
            )
        )
    }
}
