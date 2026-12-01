package com.example

import com.example.data.ai.LocalFallbackAiTutorRepository
import com.example.data.curriculum.BasicsCurriculum
import com.example.domain.model.CefrLevel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumAndTutorTest {

    @Test
    fun `curriculum spans all five CEFR levels A1 through C`() {
        val levels = BasicsCurriculum.lessons.map { it.cefrLevel }.toSet()
        assertEquals(
            setOf(CefrLevel.A1, CefrLevel.A2, CefrLevel.B1, CefrLevel.B2, CefrLevel.C),
            levels
        )
        assertTrue(BasicsCurriculum.lessons.all { it.phrases.isNotEmpty() })
    }

    @Test
    fun `local instant tutor corrects common beginner grammar errors and provides replies`() = runTest {
        val tutor = LocalFallbackAiTutorRepository()

        val reply = tutor.respondToFreeChat("I am go to school")
        assertNotNull(reply.correctedEnglish)
        assertTrue(reply.arabicExplanation.contains("تصحيح نحوي"))
        assertTrue(reply.suggestedReplies.isNotEmpty())
    }
}
