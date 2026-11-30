package com.example

import com.example.domain.model.WordMatchStatus
import com.example.speech.PronunciationEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PronunciationEvaluatorTest {

    @Test
    fun `exact spoken match yields 100 percent`() {
        val report = PronunciationEvaluator.evaluate(
            targetPhrase = "Hello, my name is Conan.",
            hypotheses = listOf("hello my name is conan")
        )
        assertEquals(100, report.scorePercent)
        assertTrue(report.wordEvaluations.all { it.status == WordMatchStatus.EXACT })
    }

    @Test
    fun `contraction expansion matches full form`() {
        val report = PronunciationEvaluator.evaluate(
            targetPhrase = "I am fine, thank you.",
            hypotheses = listOf("I'm fine thank you")
        )
        assertEquals(100, report.scorePercent)
    }

    @Test
    fun `detects close consonant substitution and provides Arabic tip`() {
        val report = PronunciationEvaluator.evaluate(
            targetPhrase = "Please open the pen",
            hypotheses = listOf("blease open the ben")
        )
        assertTrue(report.scorePercent in 50..95)
        assertTrue(report.tipsArabic.isNotEmpty())
        assertTrue(report.spokenCorrectionScript.isNotBlank())
    }

    @Test
    fun `empty hypothesis returns zero score and helpful feedback`() {
        val report = PronunciationEvaluator.evaluate(
            targetPhrase = "Where is the library?",
            hypotheses = emptyList()
        )
        assertEquals(0, report.scorePercent)
        assertTrue(report.wordEvaluations.all { it.status == WordMatchStatus.MISSED })
        assertTrue(report.conanFeedbackArabic.isNotBlank())
    }
}
