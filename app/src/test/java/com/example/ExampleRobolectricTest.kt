package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.WordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
        } finally {
            db.close()
        }
    }
}
