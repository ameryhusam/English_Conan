package com.example

import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniExerciseEvaluator
import com.example.domain.model.YemeniExerciseType
import com.example.ui.navigation.ConanRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YemeniCurriculumTest {

    @Test
    fun `yemeni 7th grade curriculum contains all 8 complete units with rich vocab and lessons`() {
        val units = YemeniCurriculumCatalog.units
        assertEquals(8, units.size)
        assertEquals((1..8).toList(), units.map { it.unitNumber })

        val totalVocab = units.sumOf { it.vocabulary.size }
        assertTrue("Expected rich Word List vocab >= 160, got $totalVocab", totalVocab >= 160)

        units.forEach { unit ->
            assertTrue("Unit ${unit.unitNumber} vocab missing", unit.vocabulary.size >= 14)
            assertTrue("Unit ${unit.unitNumber} sections missing", unit.sections.size >= 2)
            assertTrue("Unit ${unit.unitNumber} exercises missing", unit.workbookExercises.size >= 6)

            val sectionIds = unit.sections.map { it.id }.toSet()
            val typesPresent = unit.workbookExercises.map { it.type }.toSet()

            assertTrue(
                "Unit ${unit.unitNumber} missing MISSING_LETTERS exercises",
                YemeniExerciseType.MISSING_LETTERS in typesPresent
            )
            assertTrue(
                "Unit ${unit.unitNumber} missing COMPLETE_DIALOGUE exercises",
                YemeniExerciseType.COMPLETE_DIALOGUE in typesPresent
            )
            assertTrue(
                "Unit ${unit.unitNumber} missing GRAMMAR_MCQ exercises",
                YemeniExerciseType.GRAMMAR_MCQ in typesPresent
            )

            unit.workbookExercises.forEach { ex ->
                assertTrue(
                    "Exercise ${ex.id} answer '${ex.correctAnswer}' not in options ${ex.options}",
                    ex.correctAnswer in ex.options
                )
                assertTrue(
                    "Exercise ${ex.id} lessonId '${ex.lessonId}' not in unit sections $sectionIds",
                    ex.lessonId in sectionIds
                )
                if (ex.type == YemeniExerciseType.MISSING_LETTERS) {
                    assertTrue("Missing letters mask blank in ${ex.id}", ex.letterMask.contains("_"))
                }
                if (ex.type == YemeniExerciseType.COMPLETE_DIALOGUE) {
                    assertTrue("Dialogue lines missing in ${ex.id}", ex.dialogueLines.size >= 2)
                }
            }
        }
    }

    @Test
    fun `missing letters evaluator accepts full word or missing letters cleanly`() {
        val u2 = YemeniCurriculumCatalog.getUnit(2)
        val bikeEx = u2.workbookExercises.first { it.type == YemeniExerciseType.MISSING_LETTERS && it.correctAnswer == "bicycle" }

        assertTrue(YemeniExerciseEvaluator.isAnswerCorrect(bikeEx, null, "bicycle"))
        assertTrue(YemeniExerciseEvaluator.isAnswerCorrect(bikeEx, null, "BICYCLE"))
        assertTrue(YemeniExerciseEvaluator.isAnswerCorrect(bikeEx, null, "iy"))
        assertTrue(YemeniExerciseEvaluator.isAnswerCorrect(bikeEx, null, "i, y"))
        assertTrue(YemeniExerciseEvaluator.isAnswerCorrect(bikeEx, "bicycle", null))
        assertFalse(YemeniExerciseEvaluator.isAnswerCorrect(bikeEx, null, "bycicle"))
        assertFalse(YemeniExerciseEvaluator.isAnswerCorrect(bikeEx, null, ""))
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
