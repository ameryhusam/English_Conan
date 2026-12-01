package com.example

import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.domain.model.YemeniBookType
import com.example.ui.navigation.ConanRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YemeniCurriculumTest {

    @Test
    fun `yemeni 7th grade curriculum contains all 8 complete units`() {
        val units = YemeniCurriculumCatalog.units
        assertEquals(8, units.size)
        assertEquals((1..8).toList(), units.map { it.unitNumber })
        units.forEach { unit ->
            assertTrue("Unit ${unit.unitNumber} vocab missing", unit.vocabulary.isNotEmpty())
            assertTrue("Unit ${unit.unitNumber} sections missing", unit.sections.isNotEmpty())
            assertTrue("Unit ${unit.unitNumber} exercises missing", unit.workbookExercises.isNotEmpty())
            unit.workbookExercises.forEach { ex ->
                assertTrue(
                    "Exercise ${ex.id} answer not in options",
                    ex.correctAnswer in ex.options
                )
            }
        }
    }

    @Test
    fun `book page guide maps pupil book and workbook pages to units`() {
        val coverGuide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, 1)
        assertEquals(1, coverGuide.unitNumber)

        val unit5Guide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, 33)
        assertEquals(5, unit5Guide.unitNumber)
        assertTrue(unit5Guide.tutorExplanationArabic.isNotBlank())

        val wordListGuide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.WORKBOOK, 88)
        assertEquals(8, wordListGuide.unitNumber)
    }

    @Test
    fun `conan smart assistant answers curriculum questions accurately`() {
        val pastReply = YemeniCurriculumCatalog.answerStudentQuestion("اشرح لي الزمن الماضي", ConanRoutes.YEMEN_7TH)
        assertTrue(pastReply.contains("الوحدة 8"))

        val articleReply = YemeniCurriculumCatalog.answerStudentQuestion("الفرق بين a و an", ConanRoutes.BASICS)
        assertTrue(articleReply.contains("الوحدة 4"))
    }
}
