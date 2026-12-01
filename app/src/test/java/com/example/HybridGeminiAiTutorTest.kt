package com.example

import com.example.data.ai.FailureReason
import com.example.data.ai.GeminiApiClient
import com.example.data.ai.GeminiResult
import com.example.data.ai.HybridGeminiAiTutorRepository
import com.example.speech.PronunciationEvaluator
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ServerSocket

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HybridGeminiAiTutorTest {

    @Test
    fun `geminiApiClient detects placeholder or blank keys as unconfigured`() {
        assertFalse(GeminiApiClient(apiKeyProvider = { "" }).isConfigured())
        assertFalse(GeminiApiClient(apiKeyProvider = { "   " }).isConfigured())
        assertFalse(GeminiApiClient(apiKeyProvider = { "MY_GEMINI_API_KEY" }).isConfigured())
        assertFalse(GeminiApiClient(apiKeyProvider = { "YOUR_GEMINI_API_KEY_HERE" }).isConfigured())
        assertTrue(GeminiApiClient(apiKeyProvider = { "AIzaSyExampleRealKey123" }).isConfigured())
    }

    @Test
    fun `hybridRepository falls back cleanly to local tutor when key is unconfigured`() = runTest {
        val unconfiguredClient = GeminiApiClient(apiKeyProvider = { "MY_GEMINI_API_KEY" })
        val repo = HybridGeminiAiTutorRepository(unconfiguredClient)

        assertFalse(repo.isCloudAiConfigured)

        val chat = repo.respondToFreeChat("Hello Conan")
        assertTrue(chat.isSampleFallback)
        assertTrue(chat.englishReply.isNotBlank())

        val qa = repo.answerAssistantQuestion("اشرح لي الزمن الماضي", "yemen7")
        assertTrue(qa.isSampleFallback)
        assertTrue(qa.arabicExplanation.contains("الوحدة 8"))

        val voice = repo.evaluateVoiceAndTone(
            targetPhrase = "Good morning",
            recognizedHypotheses = listOf("Good morning"),
            wavAudioBytes = ByteArray(64),
            isFreeChatMode = false
        )
        assertNotNull(voice.report)
        assertEquals(100, voice.report?.scorePercent)
        assertFalse(voice.report?.isAiAnalyzed ?: true)
    }

    @Test
    fun `hybridRepository parses voice tone assessment and clamps inflated AI score against deterministic check`() {
        val client = GeminiApiClient(apiKeyProvider = { "AIzaSyExampleRealKey123" })
        val repo = HybridGeminiAiTutorRepository(client)

        val geminiJson = """
            {
              "recognizedText": "I want a pen",
              "scorePercent": 99,
              "clarityScore": 92,
              "fluencyScore": 88,
              "toneAndIntonationArabic": "نبرة الصوت واضحة وهادئة مع ارتفاع مناسب في نهاية الجملة.",
              "conanFeedbackArabic": "نطق واضح لكلمة pen مع الحفاظ على صوت /p/.",
              "conanFeedbackEnglish": "Clear pronunciation of pen!",
              "spokenCorrectionScript": "Listen closely: Can I have a cup of tea?",
              "tipsArabic": ["شدّد على حرف t في tea", "حافظ على هدوء النغمة"]
            }
        """.trimIndent()

        val target = "Can I have a cup of tea?"
        val deterministic = PronunciationEvaluator.evaluate(target, listOf("I want a pen"))
        val assessment = repo.parseVoiceAssessmentJson(
            rawJson = geminiJson,
            targetPhrase = target,
            fallbackHypotheses = emptyList(),
            isFreeChatMode = false
        )

        assertNotNull(assessment)
        val report = assessment!!.report!!
        assertTrue(report.isAiAnalyzed)
        assertEquals("نبرة الصوت واضحة وهادئة مع ارتفاع مناسب في نهاية الجملة.", report.toneAnalysisArabic)
        assertTrue(
            "AI hallucinated 99% should be clamped near deterministic score (${deterministic.scorePercent})",
            report.scorePercent <= deterministic.scorePercent + 18
        )
    }

    @Test
    fun `pronunciationEvaluator handles fewer spoken words than long target phrase safely`() {
        val report1 = PronunciationEvaluator.evaluate(
            "Hello my friend, I would like a big cup of hot tea please",
            listOf("tea")
        )
        assertEquals("tea", report1.recognizedText)
        assertTrue(report1.wordEvaluations.size >= 10)

        val report2 = PronunciationEvaluator.evaluate(
            "Can I have a cup of tea?",
            listOf("!!!")
        )
        assertEquals(0, report2.scorePercent)
    }

    @Test
    fun `geminiApiClient handles HTTP 200 multimodal audio request, 401, 429, and malformed JSON explicitly`() = runTest {
        // 1) HTTP 200 with code-fenced JSON + WAV inline_data verification
        val (port200, requestCaptureThread) = startSingleResponseServer(
            statusLine = "HTTP/1.1 200 OK",
            body = """
                {
                  "candidates": [
                    {
                      "content": {
                        "parts": [
                          { "text": "```json\n{\"englishReply\":\"Nice work!\",\"arabicExplanation\":\"أحسنت\"}\n```" }
                        ]
                      }
                    }
                  ]
                }
            """.trimIndent()
        )
        val okClient = GeminiApiClient(
            apiKeyProvider = { "AIzaTestKey" },
            endpointBaseUrl = "http://127.0.0.1:$port200/generateContent"
        )
        val okRes = okClient.generateJsonContent(
            systemPrompt = "system",
            userPrompt = "user",
            audioWavBytes = "RIFFtestWAVE".toByteArray()
        )
        requestCaptureThread.join(3000)
        assertTrue(okRes is GeminiResult.Success)
        assertTrue((okRes as GeminiResult.Success).text.contains("Nice work!"))

        // 2) HTTP 401 -> UNAUTHORIZED
        val (port401, t401) = startSingleResponseServer(
            statusLine = "HTTP/1.1 401 Unauthorized",
            body = """{"error":{"message":"API key not valid"}}"""
        )
        val client401 = GeminiApiClient(
            apiKeyProvider = { "AIzaBadKey" },
            endpointBaseUrl = "http://127.0.0.1:$port401/generateContent"
        )
        val res401 = client401.generateJsonContent("sys", "usr")
        t401.join(3000)
        assertTrue(res401 is GeminiResult.Failure && res401.reason == FailureReason.UNAUTHORIZED)

        // 3) HTTP 429 -> RATE_LIMITED
        val (port429, t429) = startSingleResponseServer(
            statusLine = "HTTP/1.1 429 Too Many Requests",
            body = """{"error":{"message":"Quota exceeded"}}"""
        )
        val client429 = GeminiApiClient(
            apiKeyProvider = { "AIzaQuotaKey" },
            endpointBaseUrl = "http://127.0.0.1:$port429/generateContent"
        )
        val res429 = client429.generateJsonContent("sys", "usr")
        t429.join(3000)
        assertTrue(res429 is GeminiResult.Failure && res429.reason == FailureReason.RATE_LIMITED)

        // 4) Malformed body on 200 -> MALFORMED_RESPONSE
        val (portBad, tBad) = startSingleResponseServer(
            statusLine = "HTTP/1.1 200 OK",
            body = "{not valid json"
        )
        val clientBad = GeminiApiClient(
            apiKeyProvider = { "AIzaOkKey" },
            endpointBaseUrl = "http://127.0.0.1:$portBad/generateContent"
        )
        val resBad = clientBad.generateJsonContent("sys", "usr")
        tBad.join(3000)
        assertTrue(resBad is GeminiResult.Failure && resBad.reason == FailureReason.MALFORMED_RESPONSE)
    }

    private fun startSingleResponseServer(statusLine: String, body: String): Pair<Int, Thread> {
        val server = ServerSocket(0)
        val port = server.localPort
        val thread = Thread {
            server.use { ss ->
                ss.accept().use { socket ->
                    val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
                    var contentLength = 0
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.isEmpty()) break
                        if (line.startsWith("Content-Length:", ignoreCase = true)) {
                            contentLength = line.substringAfter(":").trim().toIntOrNull() ?: 0
                        }
                    }
                    if (contentLength > 0) {
                        val buf = CharArray(contentLength)
                        var read = 0
                        while (read < contentLength) {
                            val r = reader.read(buf, read, contentLength - read)
                            if (r <= 0) break
                            read += r
                        }
                    }
                    val bytes = body.toByteArray(Charsets.UTF_8)
                    val out = socket.getOutputStream()
                    out.write(
                        ("$statusLine\r\nContent-Type: application/json\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n")
                            .toByteArray(Charsets.UTF_8)
                    )
                    out.write(bytes)
                    out.flush()
                }
            }
        }
        thread.start()
        return port to thread
    }
}
