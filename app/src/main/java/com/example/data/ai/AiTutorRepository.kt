package com.example.data.ai

import com.example.data.lexicon.OfflineLexicon

data class AiTutorReply(
    val englishReply: String,
    val arabicExplanation: String,
    val isSampleFallback: Boolean = true
)

interface AiTutorRepository {
    suspend fun respondToFreeChat(userEnglishMessage: String): AiTutorReply
    suspend fun explainUnknownWord(englishWord: String): AiTutorReply
}

/**
 * Local fallback implementation used when Firebase / Gemini AI Logic is disabled.
 * Returns clearly labeled local/sample responses and never calls external APIs or embeds keys.
 */
class LocalFallbackAiTutorRepository : AiTutorRepository {

    override suspend fun respondToFreeChat(userEnglishMessage: String): AiTutorReply {
        val cleaned = userEnglishMessage.trim().lowercase()
        val matchedLexicon = OfflineLexicon.translateWordsFromText(cleaned)
            .mapNotNull { it.second }
            .take(3)

        val reply = when {
            cleaned.contains("hello") || cleaned.contains("hi") ->
                "Hello, Detective partner! Let's practice basic English together."
            cleaned.contains("name") ->
                "Nice to meet you! Remember to pronounce each word clearly."
            cleaned.contains("thank") ->
                "You are very welcome! Keep practicing every day."
            cleaned.contains("time") ->
                "Good question! You can ask: What time is it now?"
            cleaned.contains("help") ->
                "Of course! Try speaking slowly or scan any English word with the Lens."
            else ->
                "Interesting clue! Try saying a short sentence like: I see a blue book."
        }

        val vocabHint = if (matchedLexicon.isNotEmpty()) {
            val summary = matchedLexicon.joinToString(" • ") { "${it.word}: ${it.arabic}" }
            " [نموذج رد محلي] كلمات تعرّفت عليها من جملتك: $summary"
        } else {
            " [نموذج رد محلي] يمكنك استخدام الميكروفون لاختبار نطقك كلمة بكلمة بدقة محلياً."
        }

        return AiTutorReply(
            englishReply = reply,
            arabicExplanation = vocabHint,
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
                arabicExplanation = "[وضع محلي] هذه الكلمة غير موجودة في القاموس المحلي المصغّر؛ الترجمة السحابية للكلمات المتقدمة تتطلب تفعيل Firebase.",
                isSampleFallback = true
            )
        }
    }
}
