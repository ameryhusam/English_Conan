package com.example.data.ai

import com.example.data.lexicon.OfflineLexicon

data class AiTutorReply(
    val englishReply: String,
    val arabicExplanation: String,
    val correctedEnglish: String? = null,
    val suggestedReplies: List<String> = emptyList(),
    val isSampleFallback: Boolean = true
)

interface AiTutorRepository {
    suspend fun respondToFreeChat(userEnglishMessage: String): AiTutorReply
    suspend fun explainUnknownWord(englishWord: String): AiTutorReply
}

/**
 * Local instant conversation and grammar-coaching tutor.
 * Runs 100% locally without Firebase or external APIs.
 */
class LocalFallbackAiTutorRepository : AiTutorRepository {

    override suspend fun respondToFreeChat(userEnglishMessage: String): AiTutorReply {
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

            cleaned.split(Regex("\\s+")).size <= 2 ->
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
            Regex("\\bi am (go|went|work|study|eat|like|want)\\b").containsMatchIn(lower) -> {
                val verb = Regex("\\bi am (go|went|work|study|eat|like|want)\\b").find(lower)?.groupValues?.get(1) ?: "go"
                val fixedVerb = if (verb == "went") "go" else verb
                "I $fixedVerb / I am ${fixedVerb}ing" to
                    "تصحيح نحوي: لا نضع (am) قبل الفعل الأساسي؛ قل \"I $fixedVerb\" للعادات أو أضف (-ing) للآن."
            }
            Regex("\\b(he|she|it) don't\\b").containsMatchIn(lower) -> {
                val subj = Regex("\\b(he|she|it) don't\\b").find(lower)?.groupValues?.get(1) ?: "he"
                "${subj.replaceFirstChar { it.uppercase() }} doesn't..." to
                    "تصحيح نحوي: مع الضمائر (he / she / it) نستخدم (doesn't) بدلاً من (don't)."
            }
            Regex("\\b(he|she|it) have\\b").containsMatchIn(lower) -> {
                val subj = Regex("\\b(he|she|it) have\\b").find(lower)?.groupValues?.get(1) ?: "he"
                "${subj.replaceFirstChar { it.uppercase() }} has..." to
                    "تصحيح نحوي: مع (he / she / it) نستخدم (has) وليس (have)."
            }
            Regex("\\ba [aeiou][a-z]+\\b").containsMatchIn(lower) -> {
                val match = Regex("\\ba ([aeiou][a-z]+)\\b").find(lower)?.groupValues?.get(1) ?: "apple"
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
