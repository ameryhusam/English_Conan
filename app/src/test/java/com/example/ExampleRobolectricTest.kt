package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.WordEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.OcrExtractedWord
import com.example.domain.model.OcrKind
import com.example.domain.model.WordSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    @Test
    fun `read app_name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Conan English", appName)
    }

    @Test
    fun `bundled yemen 7th grade books exist in assets books folder`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bookFiles = context.assets.list("books")?.toSet() ?: emptySet()
        assertTrue(bookFiles.contains("pupils_book_1.pdf"))
        assertTrue(bookFiles.contains("workbook_1.pdf"))
        context.assets.open("books/pupils_book_1.pdf").use { input ->
            assertTrue(input.readBytes().size > 100_000)
        }
    }

    @Test
    fun `room database preserves study stats when re-saving existing word`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val wordDao = db.wordDao()
            val repo = LearningRepository(wordDao, db.lessonProgressDao())

            repo.saveLessonWord("book", WordSource.LESSON)
            repo.recordWordPractice("book", 92)

            // Re-save same word with different casing via OCR
            repo.saveOcrWord(
                OcrExtractedWord(
                    englishWord = "BOOK",
                    arabicTranslation = "كتاب",
                    phonetic = "/bʊk/",
                    partOfSpeech = "اسم",
                    exampleEnglish = "Open your book.",
                    exampleArabic = "افتح كتابك.",
                    kind = OcrKind.TEXT_OCR,
                    confidence = 0.99f,
                    isDictionaryMatch = true
                ),
                WordSource.CAMERA
            )

            val saved = wordDao.observeAllWords().first()
            assertEquals(1, saved.size)
            assertEquals(1, saved.first().practiceCount)
            assertEquals(92, saved.first().bestScore)
            assertTrue(saved.first().mastered)
        } finally {
            db.close()
        }
    }

    @Test
    fun `practicing only last phrase counts 1 completed phrase instead of full lesson`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LearningRepository(db.wordDao(), db.lessonProgressDao())
            repo.recordLessonPhraseProgress(
                lessonId = "a1_greetings",
                phraseId = "phrase_last",
                totalPhrases = 4,
                score = 90,
                previousBestScore = 0,
                previousCompletedCount = 0
            )
            val progress = db.lessonProgressDao().observeAllProgress().first().first()
            assertEquals(1, progress.completedPhrases)
            assertEquals(4, progress.totalPhrases)
            assertEquals(90, progress.bestScore)
        } finally {
            db.close()
        }
    }

    @Test
    fun `room database saves and retrieves extracted word`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val wordDao = db.wordDao()
            wordDao.upsertWord(
                WordEntity(
                    englishWord = "Book",
                    arabicTranslation = "كتاب",
                    phonetic = "/bʊk/",
                    partOfSpeech = "اسم",
                    exampleEnglish = "I read a book every night.",
                    exampleArabic = "أقرأ كتاباً كل ليلة.",
                    source = "CAMERA"
                )
            )
            val saved = wordDao.observeAllWords().first()
            assertEquals(1, saved.size)
            assertEquals("Book", saved.first().englishWord)
            assertEquals("كتاب", saved.first().arabicTranslation)

            wordDao.upsertWord(
                WordEntity(
                    englishWord = "Notebook",
                    arabicTranslation = "دفتر ملاحظات",
                    phonetic = "/ˈnoʊt.bʊk/",
                    partOfSpeech = "اسم",
                    exampleEnglish = "Write in your notebook.",
                    exampleArabic = "اكتب في دفترك.",
                    source = "PERSONAL"
                )
            )
            val allWords = wordDao.observeAllWords().first()
            assertEquals(2, allWords.size)
        } finally {
            db.close()
        }
    }
}
