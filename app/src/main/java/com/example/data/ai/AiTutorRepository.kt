package com.example.data.ai

import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.data.lexicon.OfflineLexicon
import com.example.domain.model.PronunciationReport
import com.example.speech.PronunciationEvaluator
import org.json.JSONArray
import org.json.JSONObject

data class AiTutorReply(
    val englishReply: String,
    val arabicExplanation: String,
    val correctedEnglish: String? = null,
    val suggestedReplies: List<String> = emptyList(),
    val isSampleFallback: Boolean = true,
    val statusNoticeArabic: String? = null
)

data class VoiceToneAiAssessment(
    val recognizedText: String,
    val report: PronunciationReport?,
    val tutorReply: AiTutorReply? = null,
    val statusNoticeArabic: String? = null
)

interface AiTutorRepository {
    val isCloudAiConfigured: Boolean

    suspend fun respondToFreeChat(
        userEnglishMessage: String,
        recentHistory: List<Pair<Boolean, String>> = emptyList()
    ): AiTutorReply

    suspend fun answerAssistantQuestion(
        question: String,
        activeScreenRoute: String,
        unitContext: String? = null
    ): AiTutorReply

    suspend fun evaluateVoiceAndTone(
        targetPhrase: String?,
        recognizedHypotheses: List<String>,
        wavAudioBytes: ByteArray?,
        isFreeChatMode: Boolean
    ): VoiceToneAiAssessment

    suspend fun explainUnknownWord(englishWord: String): AiTutorReply
}

/**
 * Local instant conversation and grammar-coaching tutor.
 * Always available 100% offline as the immediate fallback engine.
 */
class LocalFallbackAiTutorRepository : AiTutorRepository {

    companion object {
        private val regexIamVerb = Regex("\\bi am (go|went|work|study|eat|like|want)\\b")
        private val regexThirdDont = Regex("\\b(he|she|it) don't\\b")
        private val regexThirdHave = Regex("\\b(he|she|it) have\\b")
        private val regexAWithVowel = Regex("\\ba ([aeiou][a-z]+)\\b")
        private val regexWhitespace = Regex("\\s+")
    }

    override val isCloudAiConfigured: Boolean = false

    override suspend fun respondToFreeChat(
        userEnglishMessage: String,
        recentHistory: List<Pair<Boolean, String>>
    ): AiTutorReply {
        val raw = userEnglishMessage.trim()
        val cleaned = raw.lowercase()
        val matchedLexicon = OfflineLexicon.translateWordsFromText(cleaned)
            .mapNotNull { it.second }
            .take(3)

        val grammarFix = detectBeginnerGrammarIssue(raw)

        val (reply, tips) = when {
            cleaned.contains("hello") || cleaned.contains("hi") || cleaned.contains("good morning") || cleaned.contains("good evening") ->
                "Hello! Great to talk with you. What did you do today, or what would you like to practice?" to
                    listOf("I studied English today.", "I went to the cafe.", "Can you help me practice?")

            cleaned.contains("name") || cleaned.contains("who are you") ->
                "Nice to meet you! I am Conan, your English coach. Where are you from?" to
                    listOf("I am from Yemen.", "I am a student.", "How are you today?")

            cleaned.contains("how are you") ->
                "I am doing great, thank you for asking! How are you feeling today?" to
                    listOf("I am feeling great today!", "I am a bit tired.", "I am excited to learn.")

            cleaned.contains("coffee") || cleaned.contains("tea") || cleaned.contains("drink") || cleaned.contains("eat") || cleaned.contains("food") ->
                "That sounds delicious! Do you prefer coffee or tea in the morning?" to
                    listOf("I prefer coffee with milk.", "I like tea every morning.", "How much is a cup of coffee?")

            cleaned.contains("study") || cleaned.contains("learn") || cleaned.contains("english") || cleaned.contains("school") || cleaned.contains("book") ->
                "Learning every day makes a huge difference! Which English skill do you want to improve most?" to
                    listOf("I want to improve my pronunciation.", "I want to learn new words.", "Can we practice grammar?")

            cleaned.contains("work") || cleaned.contains("job") || cleaned.contains("office") ->
                "Work conversations are super useful! What do you usually do in your job or daily routine?" to
                    listOf("I work every morning.", "I check my emails at nine.", "I enjoy learning new skills.")

            cleaned.contains("travel") || cleaned.contains("airport") || cleaned.contains("city") || cleaned.contains("where") ->
                "Let's practice directions and travel! Try asking where a place is, or tell me which city you want to visit." to
                    listOf("Where is the train station?", "I want to travel to London.", "Excuse me, how do I get there?")

            cleaned.contains("thank") || cleaned.contains("thanks") ->
                "You are very welcome! Would you like to keep chatting or try a harder sentence?" to
                    listOf("Let's keep chatting!", "Give me a harder sentence.", "See you tomorrow!")

            cleaned.contains("time") ->
                "Good question! You can ask: What time is it now? Do you wake up early?" to
                    listOf("I wake up at seven o'clock.", "What time do you study?", "See you tomorrow morning.")

            cleaned.contains("help") ->
                "Of course! Speak any short sentence, and I will check your grammar, fix tricky sounds, and reply." to
                    listOf("Hello, I want to speak fluently.", "Please correct my sentence.", "How is my pronunciation?")

            cleaned.split(regexWhitespace).size <= 2 ->
                "Nice start with \"$raw\"! Try expanding it into a full sentence—for example: \"I like $cleaned\" or \"This is $cleaned\"." to
                    listOf("I like $cleaned very much.", "This is very interesting.", "Can you ask me a question?")

            else ->
                "Interesting! Tell me a little more about that—what happens next, or why do you like it?" to
                    listOf("Because it helps me every day.", "I do it with my friends.", "What do you think?")
        }

        val vocabHint = if (matchedLexicon.isNotEmpty()) {
            val summary = matchedLexicon.joinToString(" • ") { "${it.word}: ${it.arabic}" }
            "كلمات مفهومة من رسالتك: $summary"
        } else {
            "محادثة فورية محلية: اضغط على أي رد مقترح بالأسفل لسماعه أو نطقه بالميكروفون."
        }

        return AiTutorReply(
            englishReply = reply,
            arabicExplanation = if (grammarFix != null) "${grammarFix.second}\n$vocabHint" else vocabHint,
            correctedEnglish = grammarFix?.first,
            suggestedReplies = tips,
            isSampleFallback = true
        )
    }

    override suspend fun answerAssistantQuestion(
        question: String,
        activeScreenRoute: String,
        unitContext: String?
    ): AiTutorReply {
        val local = YemeniCurriculumCatalog.answerStudentQuestion(question, activeScreenRoute)
        return AiTutorReply(
            englishReply = "Let's review this English tip together!",
            arabicExplanation = local,
            suggestedReplies = listOf(
                "Explain past tense in Unit 8",
                "What is the difference between a and an?",
                "How do I pronounce th clearly?"
            ),
            isSampleFallback = true
        )
    }

    override suspend fun evaluateVoiceAndTone(
        targetPhrase: String?,
        recognizedHypotheses: List<String>,
        wavAudioBytes: ByteArray?,
        isFreeChatMode: Boolean
    ): VoiceToneAiAssessment {
        val cleanHypotheses = recognizedHypotheses.map { it.trim() }.filter { it.isNotBlank() }
        val recognized = cleanHypotheses.firstOrNull().orEmpty()
        val report = when {
            !targetPhrase.isNullOrBlank() && cleanHypotheses.isNotEmpty() ->
                PronunciationEvaluator.evaluate(targetPhrase, cleanHypotheses)
            recognized.isNotBlank() ->
                PronunciationEvaluator.evaluate(recognized, cleanHypotheses)
            else -> null
        }
        val chatReply = if (isFreeChatMode && recognized.isNotBlank()) {
            respondToFreeChat(recognized)
        } else {
            null
        }
        return VoiceToneAiAssessment(
            recognizedText = recognized,
            report = report,
            tutorReply = chatReply
        )
    }

    override suspend fun explainUnknownWord(englishWord: String): AiTutorReply {
        val entry = OfflineLexicon.lookup(englishWord)
        return if (entry != null) {
            AiTutorReply(
                englishReply = entry.exampleEnglish,
                arabicExplanation = "${entry.arabic} (${entry.partOfSpeech}) — ${entry.exampleArabic}",
                isSampleFallback = false
            )
        } else {
            AiTutorReply(
                englishReply = "Word detected: \"$englishWord\". Tap Listen to hear its English sound.",
                arabicExplanation = "[وضع محلي] هذه الكلمة غير موجودة في القاموس المحلي المصغّر؛ يمكنك إضافتها لقاموسك الشخصي بترجمتك.",
                isSampleFallback = true
            )
        }
    }

    private fun detectBeginnerGrammarIssue(raw: String): Pair<String, String>? {
        val lower = raw.trim().lowercase()
        return when {
            regexIamVerb.containsMatchIn(lower) -> {
                val verb = regexIamVerb.find(lower)?.groupValues?.get(1) ?: "go"
                val fixedVerb = if (verb == "went") "go" else verb
                "I $fixedVerb / I am ${fixedVerb}ing" to
                    "تصحيح نحوي: لا نضع (am) قبل الفعل الأساسي؛ قل \"I $fixedVerb\" للعادات أو أضف (-ing) للآن."
            }
            regexThirdDont.containsMatchIn(lower) -> {
                val subj = regexThirdDont.find(lower)?.groupValues?.get(1) ?: "he"
                "${subj.replaceFirstChar { it.uppercase() }} doesn't..." to
                    "تصحيح نحوي: مع الضمائر (he / she / it) نستخدم (doesn't) بدلاً من (don't)."
            }
            regexThirdHave.containsMatchIn(lower) -> {
                val subj = regexThirdHave.find(lower)?.groupValues?.get(1) ?: "he"
                "${subj.replaceFirstChar { it.uppercase() }} has..." to
                    "تصحيح نحوي: مع (he / she / it) نستخدم (has) وليس (have)."
            }
            regexAWithVowel.containsMatchIn(lower) -> {
                val match = regexAWithVowel.find(lower)?.groupValues?.get(1) ?: "apple"
                "an $match" to
                    "تصحيح نحوي: نستخدم (an) قبل الكلمة التي تبدأ بصوت متحرك مثل ($match)."
            }
            lower.contains("how many money") || lower.contains("how many water") || lower.contains("how many time") ->
                "How much..." to
                    "تصحيح نحوي: مع الأسماء غير المعدودة (money / water / time) نستخدم (How much) وليس (How many)."
            lower.contains("i very like") ->
                "I really like... / I like ... very much" to
                    "تصحيح نحوي: في الإنجليزية نقول (I really like...) وليس (I very like)."
            else -> null
        }
    }
}

/**
 * Gemini-powered AI tutor + multimodal voice/tone pronunciation coach,
 * with strict JSON schema validation, zero student PII transmission,
 * application-side pronunciation score sanity checks, and seamless local fallback.
 */
class HybridGeminiAiTutorRepository(
    private val geminiClient: GeminiApiClient,
    private val fallback: LocalFallbackAiTutorRepository = LocalFallbackAiTutorRepository()
) : AiTutorRepository {

    override val isCloudAiConfigured: Boolean
        get() = geminiClient.isConfigured()

    override suspend fun respondToFreeChat(
        userEnglishMessage: String,
        recentHistory: List<Pair<Boolean, String>>
    ): AiTutorReply {
        val cleanMsg = userEnglishMessage.trim()
        if (cleanMsg.isBlank()) return fallback.respondToFreeChat(cleanMsg, recentHistory)
        if (!isCloudAiConfigured) return fallback.respondToFreeChat(cleanMsg, recentHistory)

        val historyText = recentHistory.takeLast(6).joinToString("\n") { (isConan, text) ->
            "${if (isConan) "Conan" else "Student"}: $text"
        }

        val systemPrompt = """
            You are Detective Conan, a friendly, encouraging private English tutor teaching a 7th-grade Arabic-speaking student (Yemen English Course Book 1 & CEFR A1-C).
            Privacy rule: Never ask for or output personal identity details.
            Respond ONLY with valid JSON with these exact keys:
            {
              "englishReply": "natural, friendly conversational English reply (1-2 clear sentences + an engaging follow-up question)",
              "arabicExplanation": "concise Arabic feedback explaining grammar, vocabulary, and natural phrasing",
              "correctedEnglish": "null or corrected version of student's sentence only if there was an error",
              "suggestedReplies": ["3 short natural English responses the student can say next"]
            }
        """.trimIndent()

        val userPrompt = buildString {
            if (historyText.isNotBlank()) {
                appendLine("Recent conversation context:")
                appendLine(historyText)
                appendLine()
            }
            appendLine("Student's new message: \"$cleanMsg\"")
        }

        return when (val result = geminiClient.generateJsonContent(systemPrompt, userPrompt, temperature = 0.55)) {
            is GeminiResult.Success -> parseTutorReplyJson(result.text)
                ?: fallback.respondToFreeChat(cleanMsg, recentHistory).copy(
                    statusNoticeArabic = "استلم التطبيق تنسيقاً غير صالح من Gemini؛ تم التبديل للرد المحلي."
                )
            is GeminiResult.Failure -> fallback.respondToFreeChat(cleanMsg, recentHistory).copy(
                statusNoticeArabic = result.messageArabic
            )
        }
    }

    override suspend fun answerAssistantQuestion(
        question: String,
        activeScreenRoute: String,
        unitContext: String?
    ): AiTutorReply {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank()) {
            return fallback.answerAssistantQuestion(cleanQuestion, activeScreenRoute, unitContext)
        }
        if (!isCloudAiConfigured) {
            return fallback.answerAssistantQuestion(cleanQuestion, activeScreenRoute, unitContext)
        }

        val systemPrompt = """
            You are Detective Conan, the smart English & 7th-Grade Yemeni Curriculum tutor inside the Conan English app.
            You answer ANY open-ended student question clearly in Arabic and English (vocabulary, grammar, reading comprehension, pronunciation tips, homework concepts, dialogue examples, or any unit from Grade 7).
            Never include student names or PII.
            Respond ONLY with valid JSON:
            {
              "englishReply": "1-2 short clear spoken English example sentences answering or demonstrating the concept",
              "arabicExplanation": "clear, structured Arabic explanation tailored for the student (max ~120 words)",
              "correctedEnglish": null,
              "suggestedReplies": ["2-3 short English practice sentences or follow-up prompts"]
            }
        """.trimIndent()

        val userPrompt = buildString {
            appendLine("App section: $activeScreenRoute")
            if (!unitContext.isNullOrBlank()) {
                appendLine("Active curriculum unit/topic: $unitContext")
            }
            appendLine("Student question: $cleanQuestion")
        }

        return when (val result = geminiClient.generateJsonContent(systemPrompt, userPrompt, temperature = 0.45)) {
            is GeminiResult.Success -> parseTutorReplyJson(result.text)
                ?: fallback.answerAssistantQuestion(cleanQuestion, activeScreenRoute, unitContext).copy(
                    statusNoticeArabic = "تعذّرت قراءة رد Gemini؛ تم عرض الإجابة المحلية."
                )
            is GeminiResult.Failure -> fallback.answerAssistantQuestion(cleanQuestion, activeScreenRoute, unitContext).copy(
                statusNoticeArabic = result.messageArabic
            )
        }
    }

    override suspend fun evaluateVoiceAndTone(
        targetPhrase: String?,
        recognizedHypotheses: List<String>,
        wavAudioBytes: ByteArray?,
        isFreeChatMode: Boolean
    ): VoiceToneAiAssessment {
        val cleanHypotheses = recognizedHypotheses.map { it.trim() }.filter { it.isNotBlank() }
        if (wavAudioBytes == null && cleanHypotheses.isEmpty()) {
            return VoiceToneAiAssessment(
                recognizedText = "",
                report = null,
                statusNoticeArabic = "لم يتم التقاط صوت واضح."
            )
        }
        if (!isCloudAiConfigured) {
            return fallback.evaluateVoiceAndTone(targetPhrase, cleanHypotheses, wavAudioBytes, isFreeChatMode)
        }

        val systemPrompt = """
            You are Detective Conan, an ELSA-style English pronunciation, intonation, and tone coach for Arabic learners.
            Analyze the student's spoken audio (if attached) AND/OR speech-to-text transcript carefully.
            Evaluate:
            1) Exact spoken words ("recognizedText").
            2) Phoneme & consonant/vowel errors common to Arabic speakers (/p/ vs /b/, /v/ vs /f/, /θ/ /ð/, silent letters, short vs long vowels).
            3) Vocal tone, stress, pitch rise/fall (intonation), fluency, pacing, and confidence ("toneAndIntonationArabic").
            4) Encouraging corrective script ("spokenCorrectionScript" in natural English) + Arabic tips ("tipsArabic").
            If isFreeChatMode is true, also produce a natural conversational reply ("englishReply", "arabicExplanation", "correctedEnglish", "suggestedReplies").
            Respond ONLY with valid JSON:
            {
              "recognizedText": "transcribed English words heard from the student",
              "scorePercent": 0-100 integer,
              "clarityScore": 0-100 integer,
              "fluencyScore": 0-100 integer,
              "toneAndIntonationArabic": "Arabic evaluation of vocal tone, stress, intonation, rhythm, and confidence",
              "conanFeedbackArabic": "concise Arabic summary of pronunciation strengths & exact errors",
              "conanFeedbackEnglish": "concise encouraging English summary",
              "spokenCorrectionScript": "short English coaching script modeling the right pronunciation slowly and clearly",
              "tipsArabic": ["2-3 specific actionable Arabic pronunciation tips"],
              "englishReply": "conversational reply if free chat, or practice encouragement",
              "arabicExplanation": "Arabic coaching explanation for the chat bubble",
              "correctedEnglish": "null or corrected sentence",
              "suggestedReplies": ["3 short English follow-ups"]
            }
        """.trimIndent()

        val userPrompt = buildString {
            appendLine("Mode: ${if (isFreeChatMode) "Free Instant Conversation" else "Guided Pronunciation Practice"}")
            if (!targetPhrase.isNullOrBlank()) {
                appendLine("Target phrase expected: \"$targetPhrase\"")
            }
            if (cleanHypotheses.isNotEmpty()) {
                appendLine("Speech recognizer transcript candidates: ${cleanHypotheses.joinToString(" | ")}")
            }
            if (wavAudioBytes != null) {
                appendLine("Student speech audio clip (16kHz WAV) is attached. Listen closely to the audio for actual pronunciation accuracy, stress, rhythm, and tone.")
            }
        }

        return when (
            val result = geminiClient.generateJsonContent(
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
                audioWavBytes = wavAudioBytes,
                temperature = 0.35
            )
        ) {
            is GeminiResult.Success -> {
                parseVoiceAssessmentJson(
                    rawJson = result.text,
                    targetPhrase = targetPhrase,
                    fallbackHypotheses = cleanHypotheses,
                    isFreeChatMode = isFreeChatMode
                ) ?: fallback.evaluateVoiceAndTone(targetPhrase, cleanHypotheses, wavAudioBytes, isFreeChatMode).copy(
                    statusNoticeArabic = "استلم التطبيق تقييماً غير مكتمل؛ تم التقييم محلياً."
                )
            }
            is GeminiResult.Failure -> {
                fallback.evaluateVoiceAndTone(targetPhrase, cleanHypotheses, wavAudioBytes, isFreeChatMode).copy(
                    statusNoticeArabic = result.messageArabic
                )
            }
        }
    }

    override suspend fun explainUnknownWord(englishWord: String): AiTutorReply {
        return fallback.explainUnknownWord(englishWord)
    }

    internal fun parseTutorReplyJson(rawJson: String): AiTutorReply? {
        return runCatching {
            val obj = JSONObject(rawJson)
            val englishReply = obj.optString("englishReply").trim()
            val arabicExp = obj.optString("arabicExplanation").trim()
            if (englishReply.isBlank() && arabicExp.isBlank()) return null

            val corrected = obj.opt("correctedEnglish")
                ?.toString()
                ?.takeUnless { it.equals("null", ignoreCase = true) || it.isBlank() }
                ?.trim()

            val suggestions = extractStringList(obj.optJSONArray("suggestedReplies")).take(3)
            AiTutorReply(
                englishReply = englishReply.ifBlank { "Great question! Let's practice together." },
                arabicExplanation = arabicExp.ifBlank { "إجابة ذكية من كونان." },
                correctedEnglish = corrected,
                suggestedReplies = suggestions,
                isSampleFallback = false
            )
        }.getOrNull()
    }

    internal fun parseVoiceAssessmentJson(
        rawJson: String,
        targetPhrase: String?,
        fallbackHypotheses: List<String>,
        isFreeChatMode: Boolean
    ): VoiceToneAiAssessment? {
        return runCatching {
            val obj = JSONObject(rawJson)
            val aiRecognized = obj.optString("recognizedText").trim()
            val recognized = aiRecognized.ifBlank { fallbackHypotheses.firstOrNull().orEmpty() }
            if (recognized.isBlank()) return null

            val effectiveTarget = targetPhrase?.takeIf { it.isNotBlank() } ?: recognized
            val combinedHypotheses = (listOf(recognized) + fallbackHypotheses).distinct()

            // Application-side validation: verify word-by-word accuracy with local PronunciationEvaluator
            // so AI scores cannot blindly reward completely mismatched words.
            val deterministicReport = PronunciationEvaluator.evaluate(effectiveTarget, combinedHypotheses)

            val aiScore = obj.optInt("scorePercent", deterministicReport.scorePercent).coerceIn(0, 100)
            val validatedScore = if (!targetPhrase.isNullOrBlank()) {
                // Blend AI auditory evaluation with deterministic word match verification (max +18% tolerance)
                aiScore.coerceIn(
                    (deterministicReport.scorePercent - 15).coerceAtLeast(0),
                    (deterministicReport.scorePercent + 18).coerceAtMost(100)
                )
            } else {
                aiScore
            }
            val aiClarity = obj.optInt("clarityScore", deterministicReport.clarityScore).coerceIn(0, 100)
            val aiFluency = obj.optInt("fluencyScore", deterministicReport.fluencyScore).coerceIn(0, 100)

            val toneAr = obj.optString("toneAndIntonationArabic").trim().takeIf { it.isNotBlank() }
            val feedbackAr = obj.optString("conanFeedbackArabic").trim()
                .ifBlank { deterministicReport.conanFeedbackArabic }
            val feedbackEn = obj.optString("conanFeedbackEnglish").trim()
                .ifBlank { deterministicReport.conanFeedbackEnglish }
            val script = obj.optString("spokenCorrectionScript").trim()
                .ifBlank { deterministicReport.spokenCorrectionScript }
            val tips = extractStringList(obj.optJSONArray("tipsArabic"))
                .ifEmpty { deterministicReport.tipsArabic }
                .take(4)

            val enrichedReport = deterministicReport.copy(
                recognizedText = recognized,
                scorePercent = validatedScore,
                clarityScore = aiClarity,
                fluencyScore = aiFluency,
                conanFeedbackArabic = feedbackAr,
                conanFeedbackEnglish = feedbackEn,
                spokenCorrectionScript = script,
                tipsArabic = tips,
                toneAnalysisArabic = toneAr,
                isAiAnalyzed = true
            )

            val tutorReply = if (isFreeChatMode) {
                val enReply = obj.optString("englishReply").trim()
                val arReply = obj.optString("arabicExplanation").trim()
                if (enReply.isNotBlank() || arReply.isNotBlank()) {
                    val corrected = obj.opt("correctedEnglish")
                        ?.toString()
                        ?.takeUnless { it.equals("null", ignoreCase = true) || it.isBlank() }
                        ?.trim()
                    AiTutorReply(
                        englishReply = enReply.ifBlank { "Nice job! Tell me more." },
                        arabicExplanation = buildString {
                            if (!toneAr.isNullOrBlank()) {
                                append("تحليل النبرة والصوت: ")
                                append(toneAr)
                                if (arReply.isNotBlank()) append("\n")
                            }
                            append(arReply)
                        },
                        correctedEnglish = corrected,
                        suggestedReplies = extractStringList(obj.optJSONArray("suggestedReplies")).take(3),
                        isSampleFallback = false
                    )
                } else null
            } else null

            VoiceToneAiAssessment(
                recognizedText = recognized,
                report = enrichedReport,
                tutorReply = tutorReply
            )
        }.getOrNull()
    }

    private fun extractStringList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until array.length()) {
            val item = array.optString(i).trim()
            if (item.isNotBlank()) list.add(item)
        }
        return list
    }
}
