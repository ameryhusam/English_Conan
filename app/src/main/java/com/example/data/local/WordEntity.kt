package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "saved_words",
    indices = [Index(value = ["englishWord"], unique = true)]
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val englishWord: String,
    val arabicTranslation: String,
    val phonetic: String,
    val partOfSpeech: String,
    val exampleEnglish: String,
    val exampleArabic: String,
    val source: String,
    val mastered: Boolean = false,
    val practiceCount: Int = 0,
    val bestScore: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val completedPhrases: Int,
    val totalPhrases: Int,
    val bestScore: Int,
    val lastPracticedAt: Long = System.currentTimeMillis()
)
