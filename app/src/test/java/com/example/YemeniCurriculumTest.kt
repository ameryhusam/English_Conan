package com.example

import com.example.data.curriculum.DuolingoLessonGenerator
import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.domain.model.DuolingoQuestionType
import com.example.domain.model.LearningNodeStatus
import com.example.domain.model.LearningPathCalculator
import com.example.domain.model.LessonSkillRecord
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniExerciseEvaluator
import com.example.domain.model.YemeniExerciseType
import com.example.domain.model.YemeniSemester
import com.example.speech.PronunciationEvaluator
import com.example.ui.navigation.ConanRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YemeniCurriculumTest {

    @Test
    fun `yemeni 7th grade curriculum contains all 8 complete units with comprehensive exercises and vocab`() {
        val units = YemeniCurriculumCatalog.units
        assertEquals(8, units.size)
        assertEquals((1..8).toList(), units.map { it.unitNumber })
        assertEquals(listOf(4, 6, 13, 23, 32, 39, 47, 56), units.map { it.pupilStartPdfPage })

        val totalVocab = units.sumOf { it.vocabulary.size }
        assertTrue("Expected rich Word List vocab >= 160, got $totalVocab", totalVocab >= 160)

        units.forEach { unit ->
            assertTrue("Unit ${unit.unitNumber} vocab missing", unit.vocabulary.size >= 14)
            assertTrue("Unit ${unit.unitNumber} sections missing", unit.sections.size >= 2)
            assertTrue(
                "Unit ${unit.unitNumber} expected intensive exercises >= 14, got ${unit.workbookExercises.size}",
                unit.workbookExercises.size >= 14
            )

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

            // Every lesson section must have at least 2 dedicated workbook/book exercises
            unit.sections.forEach { section ->
                val count = unit.workbookExercises.count { it.lessonId == section.id }
                assertTrue(
                    "Section ${section.id} in Unit ${unit.unitNumber} expected >= 2 exercises, got $count",
                    count >= 2
                )
            }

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
    fun `book page guide separates front matter and TOC from Unit 1 and maps all 65 pupil and 98 workbook pages`() {
        // Pupil Book PDF pages 1..3 are Cover, Title/Copyright, and Table of Contents — must not bind to Unit 1 lesson 1
        for (frontPage in 1..3) {
            val frontGuide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, frontPage)
            assertEquals(frontPage, frontGuide.pdfPageNumber)
            assertEquals("Front matter PB page $frontPage must have unitNumber 0", 0, frontGuide.unitNumber)
            assertNull("Front matter PB page $frontPage must have null lessonId", frontGuide.lessonId)
        }
        val tocGuide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, 3)
        assertTrue("PB page 3 should describe Table of Contents", tocGuide.pageTitleArabic.contains("فهرس"))

        // PB page 4 is the actual Book p.1 (Unit 1 Lesson 1)
        val u1Lesson1Guide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, 4)
        assertEquals(1, u1Lesson1Guide.unitNumber)
        assertEquals("u1_s1", u1Lesson1Guide.lessonId)

        // PB page 65 is the actual Book p.62 (Unit 8 grammar summary)
        val pbLastGuide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, 65)
        assertEquals(8, pbLastGuide.unitNumber)
        assertTrue(pbLastGuide.pageTitleArabic.contains("ملخص قواعد الوحدة الثامنة"))

        val pupilTitles = mutableSetOf<String>()
        for (page in 1..65) {
            val guide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.PUPIL_BOOK, page)
            assertEquals(page, guide.pdfPageNumber)
            if (page >= 4) {
                assertTrue("Pupil page $page unitNumber invalid (${guide.unitNumber})", guide.unitNumber in 1..8)
            }
            assertTrue("Pupil page $page missing titleArabic", guide.pageTitleArabic.isNotBlank())
            assertTrue("Pupil page $page missing tutorExplanationArabic", guide.tutorExplanationArabic.length >= 20)
            assertTrue("Pupil page $page missing spokenExamples", guide.spokenExamples.isNotEmpty())
            pupilTitles.add(guide.pageTitleArabic)
        }
        assertTrue("Expected distinct page titles across all 65 Pupil Book pages, got ${pupilTitles.size}", pupilTitles.size >= 60)

        // Workbook PDF pages 1..2 are Cover and Handwriting Rules (unitNumber == 0); pages 3..98 belong to Units 1..8
        for (wbFront in 1..2) {
            val wbGuide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.WORKBOOK, wbFront)
            assertEquals(0, wbGuide.unitNumber)
            assertNull(wbGuide.lessonId)
        }

        val workbookTitles = mutableSetOf<String>()
        for (page in 1..98) {
            val guide = YemeniCurriculumCatalog.explainBookPage(YemeniBookType.WORKBOOK, page)
            assertEquals(page, guide.pdfPageNumber)
            if (page >= 3) {
                assertTrue("Workbook page $page unitNumber invalid (${guide.unitNumber})", guide.unitNumber in 1..8)
            }
            assertTrue("Workbook page $page missing titleArabic", guide.pageTitleArabic.isNotBlank())
            assertTrue("Workbook page $page missing tutorExplanationArabic", guide.tutorExplanationArabic.length >= 20)
            assertTrue("Workbook page $page missing spokenExamples", guide.spokenExamples.isNotEmpty())
            workbookTitles.add(guide.pageTitleArabic)
        }
        assertTrue("Expected distinct page titles across all 98 Workbook pages, got ${workbookTitles.size}", workbookTitles.size >= 90)
    }

    @Test
    fun `duolingo lesson generator teaches concept first and includes interactive drills from workbook`() {
        val unit3 = YemeniCurriculumCatalog.getUnit(3)
        val firstSection = unit3.sections.first()

        val sectionSession = DuolingoLessonGenerator.generateForYemeniSection(
            section = firstSection,
            unitNumber = 3,
            unitExercises = unit3.workbookExercises,
            unitVocab = unit3.vocabulary
        )
        assertTrue("Expected non-empty Duolingo lesson items", sectionSession.exercises.size >= 5)
        assertEquals(DuolingoQuestionType.CONCEPT_CARD, sectionSession.exercises.first().type)
        assertTrue(sectionSession.exercises.first().examples.isNotEmpty())

        val unitReview = DuolingoLessonGenerator.generateForYemeniUnitReview(unit3)
        assertEquals(DuolingoQuestionType.CONCEPT_CARD, unitReview.exercises.first().type)
        assertTrue(
            "Expected multiple question types in unit review",
            unitReview.exercises.map { it.type }.toSet().size >= 3
        )
    }

    @Test
    fun `conan smart assistant answers curriculum questions accurately`() {
        val pastReply = YemeniCurriculumCatalog.answerStudentQuestion("اشرح لي الزمن الماضي", ConanRoutes.CURRICULUM)
        assertTrue(pastReply.contains("الوحدة 8"))

        val articleReply = YemeniCurriculumCatalog.answerStudentQuestion("الفرق بين a و an", ConanRoutes.CURRICULUM)
        assertTrue(articleReply.contains("الوحدة 4"))
    }

    @Test
    fun `curriculum separates cleanly into first and second semesters`() {
        val first = YemeniCurriculumCatalog.unitsForSemester(YemeniSemester.FIRST)
        val second = YemeniCurriculumCatalog.unitsForSemester(YemeniSemester.SECOND)

        assertEquals(listOf(1, 2, 3, 4), first.map { it.unitNumber })
        assertEquals(listOf(5, 6, 7, 8), second.map { it.unitNumber })
        assertTrue(first.all { it.semester == YemeniSemester.FIRST })
        assertTrue(second.all { it.semester == YemeniSemester.SECOND })
    }

    @Test
    fun `lesson sections isolate vocabulary and include spelling and speaking without cross-lesson leakage`() {
        val unit2 = YemeniCurriculumCatalog.getUnit(2)
        val coloursSection = unit2.sections.first { it.id == "u2_s3" }
        val bodySection = unit2.sections.first { it.id == "u2_s5" }

        val coloursVocab = YemeniCurriculumCatalog.vocabularyForSection(unit2, coloursSection).map { it.english }
        val bodyVocab = YemeniCurriculumCatalog.vocabularyForSection(unit2, bodySection).map { it.english }

        assertTrue("Colours section should contain Red", coloursVocab.any { it.equals("Red", ignoreCase = true) })
        assertFalse("Colours section should not mix Body words like Head", coloursVocab.any { it.equals("Head", ignoreCase = true) })
        assertTrue("Body section should contain Head", bodyVocab.any { it.equals("Head", ignoreCase = true) })

        val session = DuolingoLessonGenerator.generateForYemeniSection(
            section = coloursSection,
            unitNumber = 2,
            unitExercises = unit2.workbookExercises,
            unitVocab = unit2.vocabulary
        )
        assertEquals(YemeniSemester.FIRST.termNumber, session.semesterTerm)
        val spellingItems = session.exercises.filter { it.type == DuolingoQuestionType.SPELLING_WRITE }
        assertTrue("Expected at least one SPELLING_WRITE item", spellingItems.isNotEmpty())
        spellingItems.forEach { item ->
            assertTrue("Spelling item missing visualCueEmoji", item.visualCueEmoji.isNotBlank())
            assertTrue("Spelling item missing arabicTargetHint", item.arabicTargetHint.isNotBlank())
            assertFalse(
                "Spelling promptEnglish must not leak answer '${item.correctAnswer}'",
                item.promptEnglish.equals(item.correctAnswer, ignoreCase = true)
            )
        }
        assertTrue(
            "Expected SPEAK_CHECK item in section session",
            session.exercises.any { it.type == DuolingoQuestionType.SPEAK_CHECK }
        )

        val vocabQuiz = DuolingoLessonGenerator.generateForVocabMasteryQuiz(unit2)
        val quizTypes = vocabQuiz.exercises.map { it.type }.toSet()
        assertTrue(DuolingoQuestionType.SPELLING_WRITE in quizTypes)
        assertTrue(DuolingoQuestionType.SPEAK_CHECK in quizTypes)
        assertTrue(DuolingoQuestionType.TRANSLATE_SELECT in quizTypes)
    }

    @Test
    fun `learning path enforces sequential locks and unlocks next lesson upon completion`() {
        val emptyFirst = LearningPathCalculator.buildSemesterPath(
            semester = YemeniSemester.FIRST,
            skillMap = emptyMap()
        )
        assertEquals(LearningNodeStatus.ACTIVE, emptyFirst.nodes[0].status)
        assertEquals("u1_s1", emptyFirst.nodes[0].section.id)
        assertTrue(emptyFirst.nodes.drop(1).all { it.status == LearningNodeStatus.LOCKED })
        assertEquals(0, emptyFirst.completedCount)

        // Second semester starts unlocked independently on u5_s1
        val emptySecond = LearningPathCalculator.buildSemesterPath(
            semester = YemeniSemester.SECOND,
            skillMap = emptyMap()
        )
        assertEquals(LearningNodeStatus.ACTIVE, emptySecond.nodes[0].status)
        assertEquals("u5_s1", emptySecond.nodes[0].section.id)

        // Completing u1_s1 unlocks u1_s2 while keeping u1_s3+ locked
        val skillMap = mapOf(
            "u1_s1" to LessonSkillRecord(
                lessonId = "u1_s1",
                completed = true,
                bestScore = 88,
                earnedXp = 90,
                comprehensionScore = 90,
                grammarScore = 85,
                spellingScore = 80,
                pronunciationScore = 95,
                attempts = 1
            )
        )
        val updatedFirst = LearningPathCalculator.buildSemesterPath(
            semester = YemeniSemester.FIRST,
            skillMap = skillMap
        )
        assertEquals(1, updatedFirst.completedCount)
        assertEquals(LearningNodeStatus.COMPLETED, updatedFirst.nodes[0].status)
        assertEquals(LearningNodeStatus.ACTIVE, updatedFirst.nodes[1].status)
        assertEquals("u1_s2", updatedFirst.nodes[1].section.id)
        assertTrue(updatedFirst.nodes.drop(2).all { it.status == LearningNodeStatus.LOCKED })
    }

    @Test
    fun `pronunciation evaluator fails silent or mismatched speech and passes accurate attempts`() {
        val silent = PronunciationEvaluator.evaluate("Red", emptyList())
        assertEquals(0, silent.scorePercent)

        val mismatched = PronunciationEvaluator.evaluate("Hello my name is Ali", listOf("blue car"))
        assertTrue("Expected low score for mismatched speech, got ${mismatched.scorePercent}", mismatched.scorePercent < 65)

        val accurate = PronunciationEvaluator.evaluate("Hello my name is Ali", listOf("Hello my name is Ali"))
        assertTrue("Expected passing score >= 65, got ${accurate.scorePercent}", accurate.scorePercent >= 65)
    }
}
