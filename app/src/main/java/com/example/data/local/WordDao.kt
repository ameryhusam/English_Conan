package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM saved_words ORDER BY createdAt DESC")
    fun observeAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM saved_words WHERE LOWER(TRIM(englishWord)) = LOWER(TRIM(:englishWord)) LIMIT 1")
    suspend fun findByEnglishIgnoreCase(englishWord: String): WordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWord(word: WordEntity)

    @androidx.room.Update
    suspend fun updateWord(word: WordEntity)

    @Query(
        """
        UPDATE saved_words
        SET englishWord = :englishWord,
            arabicTranslation = :arabicTranslation,
            phonetic = :phonetic,
            partOfSpeech = :partOfSpeech,
            exampleEnglish = :exampleEnglish,
            exampleArabic = :exampleArabic
        WHERE id = :id
        """
    )
    suspend fun updateWordDetails(
        id: Long,
        englishWord: String,
        arabicTranslation: String,
        phonetic: String,
        partOfSpeech: String,
        exampleEnglish: String,
        exampleArabic: String
    )

    @Query("DELETE FROM saved_words WHERE id = :id")
    suspend fun deleteWordById(id: Long)

    @Query("DELETE FROM saved_words WHERE LOWER(englishWord) = LOWER(:englishWord)")
    suspend fun deleteByEnglishWord(englishWord: String)

    @Query("UPDATE saved_words SET mastered = :mastered WHERE id = :id")
    suspend fun setMastered(id: Long, mastered: Boolean)

    @Query(
        """
        UPDATE saved_words
        SET practiceCount = practiceCount + 1,
            bestScore = CASE WHEN :score > bestScore THEN :score ELSE bestScore END,
            mastered = CASE WHEN :score >= 85 THEN 1 ELSE mastered END
        WHERE LOWER(englishWord) = LOWER(:englishWord)
        """
    )
    suspend fun recordWordPractice(englishWord: String, score: Int)
}

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeAllProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LessonProgressEntity)
}
