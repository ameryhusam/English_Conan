package com.example.data.repository

import android.content.Context
import com.example.data.lexicon.OfflineLexicon
import com.example.data.local.LessonProgressDao
import com.example.data.local.LessonProgressEntity
import com.example.data.local.WordDao
import com.example.data.local.WordEntity
import com.example.domain.model.OcrExtractedWord
import com.example.domain.model.WordSource
import kotlinx.coroutines.flow.Flow

interface PracticedPhraseStore {
    fun getCompletedPhraseIds(lessonId: String): Set<String>
    fun markPhraseCompleted(lessonId: String, phraseId: String): Set<String>
}

class InMemoryPracticedPhraseStore : PracticedPhraseStore {
    private val map = mutableMapOf<String, MutableSet<String>>()

    override fun getCompletedPhraseIds(lessonId: String): Set<String> {
        return map[lessonId]?.toSet() ?: emptySet()
    }

    override fun markPhraseCompleted(lessonId: String, phraseId: String): Set<String> {
        val set = map.getOrPut(lessonId) { mutableSetOf() }
        set.add(phraseId)
        return set.toSet()
    }
}

class SharedPreferencesPracticedPhraseStore(context: Context) : PracticedPhraseStore {
    private val prefs = context.applicationContext.getSharedPreferences(
        "conan_phrase_progress",
        Context.MODE_PRIVATE
    )

    override fun getCompletedPhraseIds(lessonId: String): Set<String> {
        return prefs.getStringSet(lessonId, emptySet())?.toSet() ?: emptySet()
    }

    override fun markPhraseCompleted(lessonId: String, phraseId: String): Set<String> {
        val updated = getCompletedPhraseIds(lessonId).toMutableSet().apply { add(phraseId) }
        prefs.edit().putStringSet(lessonId, updated).apply()
        return updated
    }
}

class LearningRepository(
    private val wordDao: WordDao,
    private val lessonProgressDao: LessonProgressDao,
    private val practicedPhraseStore: PracticedPhraseStore = InMemoryPracticedPhraseStore()
) {
    val savedWords: Flow<List<WordEntity>> = wordDao.observeAllWords()
    val lessonProgress: Flow<List<LessonProgressEntity>> = lessonProgressDao.observeAllProgress()

    private suspend fun saveWordPreservingStats(candidate: WordEntity) {
        val cleanEnglish = candidate.englishWord.trim()
        if (cleanEnglish.isBlank()) return
        val normalizedCandidate = candidate.copy(englishWord = cleanEnglish)
        val existing = wordDao.findByEnglishIgnoreCase(cleanEnglish)
        if (existing == null) {
            wordDao.upsertWord(normalizedCandidate)
        } else {
            wordDao.updateWord(
                existing.copy(
                    arabicTranslation = normalizedCandidate.arabicTranslation.ifBlank { existing.arabicTranslation },
                    phonetic = normalizedCandidate.phonetic.ifBlank { existing.phonetic },
                    partOfSpeech = normalizedCandidate.partOfSpeech.ifBlank { existing.partOfSpeech },
                    exampleEnglish = normalizedCandidate.exampleEnglish.ifBlank { existing.exampleEnglish },
                    exampleArabic = normalizedCandidate.exampleArabic.ifBlank { existing.exampleArabic }
                )
            )
        }
    }

    suspend fun saveOcrWord(word: OcrExtractedWord, source: WordSource) {
        saveWordPreservingStats(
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
        val clean = englishWord.trim()
        if (clean.isBlank()) return
        val entry = OfflineLexicon.lookup(clean)
        saveWordPreservingStats(
            WordEntity(
                englishWord = entry?.word ?: clean.replaceFirstChar { it.uppercase() },
                arabicTranslation = entry?.arabic ?: "كلمة من الدرس",
                phonetic = entry?.phonetic ?: "/${clean.lowercase()}/",
                partOfSpeech = entry?.partOfSpeech ?: "عبارة",
                exampleEnglish = entry?.exampleEnglish ?: clean,
                exampleArabic = entry?.exampleArabic ?: "",
                source = source.name
            )
        )
    }

    suspend fun saveYemenVocabWord(
        englishWord: String,
        arabicTranslation: String,
        phonetic: String,
        exampleEnglish: String,
        exampleArabic: String
    ) {
        val clean = englishWord.trim()
        if (clean.isBlank()) return
        saveWordPreservingStats(
            WordEntity(
                englishWord = clean.replaceFirstChar { it.uppercase() },
                arabicTranslation = arabicTranslation,
                phonetic = phonetic,
                partOfSpeech = "منهج الصف السابع",
                exampleEnglish = exampleEnglish,
                exampleArabic = exampleArabic,
                source = WordSource.LESSON.name
            )
        )
    }

    suspend fun saveCustomWord(
        englishWord: String,
        arabicTranslation: String,
        phonetic: String = "",
        partOfSpeech: String = "مفردة خاصة",
        exampleEnglish: String = "",
        exampleArabic: String = ""
    ) {
        val cleanEnglish = englishWord.trim()
        if (cleanEnglish.isBlank()) return
        val lexiconEntry = OfflineLexicon.lookup(cleanEnglish)
        saveWordPreservingStats(
            WordEntity(
                englishWord = cleanEnglish.replaceFirstChar { it.uppercase() },
                arabicTranslation = arabicTranslation.trim().ifBlank {
                    lexiconEntry?.arabic ?: "ترجمة مخصصة"
                },
                phonetic = phonetic.trim().ifBlank {
                    lexiconEntry?.phonetic ?: "/${cleanEnglish.lowercase()}/"
                },
                partOfSpeech = partOfSpeech.trim().ifBlank {
                    lexiconEntry?.partOfSpeech ?: "مفردة"
                },
                exampleEnglish = exampleEnglish.trim().ifBlank {
                    lexiconEntry?.exampleEnglish ?: ""
                },
                exampleArabic = exampleArabic.trim().ifBlank {
                    lexiconEntry?.exampleArabic ?: ""
                },
                source = WordSource.PERSONAL.name
            )
        )
    }

    suspend fun updateCustomWord(
        id: Long,
        englishWord: String,
        arabicTranslation: String,
        phonetic: String,
        partOfSpeech: String,
        exampleEnglish: String,
        exampleArabic: String
    ) {
        val cleanEnglish = englishWord.trim()
        if (cleanEnglish.isBlank()) return
        wordDao.updateWordDetails(
            id = id,
            englishWord = cleanEnglish.replaceFirstChar { it.uppercase() },
            arabicTranslation = arabicTranslation.trim(),
            phonetic = phonetic.trim(),
            partOfSpeech = partOfSpeech.trim().ifBlank { "مفردة" },
            exampleEnglish = exampleEnglish.trim(),
            exampleArabic = exampleArabic.trim()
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
        wordDao.recordWordPractice(englishWord.trim(), score)
    }

    suspend fun recordLessonPhraseProgress(
        lessonId: String,
        phraseId: String,
        totalPhrases: Int,
        score: Int,
        previousBestScore: Int,
        previousCompletedCount: Int
    ) {
        val completedIds = if (score >= 60) {
            practicedPhraseStore.markPhraseCompleted(lessonId, phraseId)
        } else {
            practicedPhraseStore.getCompletedPhraseIds(lessonId)
        }
        val completedCount = maxOf(
            if (completedIds.isNotEmpty()) completedIds.size else previousCompletedCount,
            0
        ).coerceAtMost(totalPhrases)
        val bestScore = maxOf(previousBestScore, score)
        updateLessonProgress(
            lessonId = lessonId,
            completedPhrases = completedCount,
            totalPhrases = totalPhrases,
            bestScore = bestScore
        )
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
