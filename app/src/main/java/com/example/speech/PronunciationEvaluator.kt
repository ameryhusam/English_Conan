package com.example.speech

import com.example.domain.model.PhonemeFeedback
import com.example.domain.model.PronunciationReport
import com.example.domain.model.WordEvaluation
import com.example.domain.model.WordMatchStatus
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object PronunciationEvaluator {

    private val contractions = mapOf(
        "i'm" to "i am",
        "you're" to "you are",
        "he's" to "he is",
        "she's" to "she is",
        "it's" to "it is",
        "we're" to "we are",
        "they're" to "they are",
        "what's" to "what is",
        "where's" to "where is",
        "who's" to "who is",
        "don't" to "do not",
        "doesn't" to "does not",
        "didn't" to "did not",
        "can't" to "can not",
        "cannot" to "can not",
        "won't" to "will not",
        "i've" to "i have",
        "you've" to "you have",
        "we've" to "we have",
        "they've" to "they have",
        "i'll" to "i will",
        "you'll" to "you will",
        "we'll" to "we will",
        "she'll" to "she will",
        "he'll" to "he will",
        "isn't" to "is not",
        "aren't" to "are not",
        "wasn't" to "was not",
        "weren't" to "were not",
        "wouldn't" to "would not",
        "shouldn't" to "should not",
        "couldn't" to "could not",
        "o'clock" to "oclock"
    )

    private val nonAlnumRegex = Regex("[^a-z0-9\\s]")
    private val whitespaceRegex = Regex("\\s+")
    private val vowelStripRegex = Regex("[aeiouy]")
    private val contractionRules: List<Pair<Regex, String>> = contractions.entries.map { (shortForm, expanded) ->
        Regex("\\b${Regex.escape(shortForm)}\\b") to expanded
    }

    fun evaluate(
        targetPhrase: String,
        hypotheses: List<String>
    ): PronunciationReport {
        val targetWords = tokenize(targetPhrase)
        if (targetWords.isEmpty()) {
            return PronunciationReport(
                targetPhrase = targetPhrase,
                recognizedText = hypotheses.firstOrNull().orEmpty(),
                scorePercent = 0,
                wordEvaluations = emptyList(),
                conanFeedbackArabic = "لا توجد جملة مستهدفة للمقارنة.",
                conanFeedbackEnglish = "No target phrase to evaluate.",
                spokenCorrectionScript = "",
                tipsArabic = emptyList(),
                clarityScore = 0,
                fluencyScore = 0,
                phonemeChecks = emptyList()
            )
        }

        val cleanHypotheses = hypotheses.map { it.trim() }.filter { it.isNotBlank() }
        if (cleanHypotheses.isEmpty()) {
            val missed = targetWords.map { WordEvaluation(it, null, WordMatchStatus.MISSED, tipForWord(it, null)) }
            return PronunciationReport(
                targetPhrase = targetPhrase,
                recognizedText = "",
                scorePercent = 0,
                wordEvaluations = missed,
                conanFeedbackArabic = "لم أسمع أي صوت واضح! قرّب الهاتف وحاول نطق الجملة بصوت مسموع.",
                conanFeedbackEnglish = "I could not hear any words. Please try speaking a little louder.",
                spokenCorrectionScript = "Try again! Listen carefully: $targetPhrase",
                tipsArabic = listOf("تحدث بوضوح وبسرعة متوسطة بالقرب من الميكروفون."),
                clarityScore = 0,
                fluencyScore = 0,
                phonemeChecks = analyzePhonemes(missed)
            )
        }

        // Select the hypothesis with the highest similarity score to targetPhrase
        val bestEvaluation = cleanHypotheses.maxByOrNull { scoreRawSimilarity(targetWords, tokenize(it)) }!!
        val spokenWords = tokenize(bestEvaluation)

        val wordEvaluations = alignWords(targetWords, spokenWords)
        val totalScore = if (wordEvaluations.isEmpty()) {
            0
        } else {
            val sum = wordEvaluations.sumOf { eval ->
                when (eval.status) {
                    WordMatchStatus.EXACT -> 100
                    WordMatchStatus.CLOSE -> 68
                    WordMatchStatus.MISSED -> 0
                }
            }
            (sum.toDouble() / wordEvaluations.size).roundToInt().coerceIn(0, 100)
        }

        val exactCount = wordEvaluations.count { it.status == WordMatchStatus.EXACT }
        val nonMissedCount = wordEvaluations.count { it.status != WordMatchStatus.MISSED }
        val clarityScore = if (wordEvaluations.isEmpty()) 0 else {
            ((exactCount * 100 + wordEvaluations.count { it.status == WordMatchStatus.CLOSE } * 62).toDouble() / wordEvaluations.size)
                .roundToInt().coerceIn(0, 100)
        }
        val fluencyScore = if (wordEvaluations.isEmpty()) 0 else {
            val completeness = (nonMissedCount.toDouble() / wordEvaluations.size) * 100.0
            val lengthPenalty = kotlin.math.abs(spokenWords.size - targetWords.size) * 6
            (completeness - lengthPenalty).roundToInt().coerceIn(0, 100)
        }

        val phonemeChecks = analyzePhonemes(wordEvaluations)

        val tips = (wordEvaluations.mapNotNull { it.tipArabic } +
            phonemeChecks.filter { it.status != WordMatchStatus.EXACT }.map { it.tipArabic })
            .distinct()
            .take(4)

        val problemWords = wordEvaluations
            .filter { it.status != WordMatchStatus.EXACT }
            .map { it.targetWord }

        val (feedbackAr, feedbackEn, spokenScript) = when {
            totalScore >= 90 -> Triple(
                "عمل استخباراتي مذهل! نطقك مطابق وواضح جداً.",
                "Case solved! Your pronunciation is crystal clear.",
                "Excellent job! You pronounced it clearly: $targetPhrase"
            )
            totalScore >= 70 -> {
                val focus = problemWords.joinToString(", ")
                Triple(
                    "أحسنت! نطقك قريب جداً، فقط ركّز على توضيح: $focus.",
                    "Good work! Focus a bit more on: $focus.",
                    "Good try! Focus on the word ${problemWords.firstOrNull().orEmpty()}. Listen: $targetPhrase"
                )
            }
            totalScore >= 40 -> {
                val focus = problemWords.take(2).joinToString(", ")
                Triple(
                    "محاولة جيدة يا صديقي! بعض الكلمات تحتاج إعادة: $focus. استمع للنطق البطيء ثم أعد المحاولة.",
                    "Nice effort! Let's practice $focus slowly.",
                    "Let's practice together. Listen slowly to: $targetPhrase"
                )
            }
            else -> Triple(
                "هناك فرق كبير عن الجملة المطلوبة. استمع لنطق كونان البطيء أولاً ثم كرّر كلمة بكلمة.",
                "Let's listen slowly first and repeat word by word.",
                "Listen carefully and repeat after me: $targetPhrase"
            )
        }

        return PronunciationReport(
            targetPhrase = targetPhrase,
            recognizedText = bestEvaluation,
            scorePercent = totalScore,
            wordEvaluations = wordEvaluations,
            conanFeedbackArabic = feedbackAr,
            conanFeedbackEnglish = feedbackEn,
            spokenCorrectionScript = spokenScript,
            tipsArabic = tips,
            clarityScore = clarityScore,
            fluencyScore = fluencyScore,
            phonemeChecks = phonemeChecks
        )
    }

    private fun analyzePhonemes(evaluations: List<WordEvaluation>): List<PhonemeFeedback> {
        val checks = mutableListOf<PhonemeFeedback>()

        fun evaluateSound(
            symbol: String,
            nameArabic: String,
            tipArabic: String,
            predicate: (WordEvaluation) -> Boolean
        ) {
            val matching = evaluations.filter(predicate)
            if (matching.isEmpty()) return
            val status = when {
                matching.all { it.status == WordMatchStatus.EXACT } -> WordMatchStatus.EXACT
                matching.any { it.status == WordMatchStatus.MISSED } &&
                    matching.none { it.status == WordMatchStatus.EXACT } -> WordMatchStatus.MISSED
                else -> WordMatchStatus.CLOSE
            }
            checks.add(PhonemeFeedback(symbol, nameArabic, status, tipArabic))
        }

        evaluateSound(
            symbol = "/θ/ /ð/",
            nameArabic = "صوت TH",
            tipArabic = "أخرج طرف اللسان قليلاً بين الأسنان الأمامية عند نطق (th)."
        ) { it.targetWord.contains("th") }

        evaluateSound(
            symbol = "/p/",
            nameArabic = "صوت P",
            tipArabic = "انطق (P) مع دفعة هواء واضحة من الشفتين لتمييزه عن (B)."
        ) { it.targetWord.contains("p") && !it.targetWord.contains("ph") }

        evaluateSound(
            symbol = "/v/",
            nameArabic = "صوت V",
            tipArabic = "لامس الشفة السفلى بالأسنان العليا مع اهتزاز الحنجرة لصوت (V)."
        ) { it.targetWord.contains("v") }

        evaluateSound(
            symbol = "/ŋ/",
            nameArabic = "نهاية -ing",
            tipArabic = "اختم كلمات (-ing) بصوت أنفي ناعم دون تشديد حرف G."
        ) { it.targetWord.endsWith("ing") && it.targetWord.length > 4 }

        evaluateSound(
            symbol = "Silent",
            nameArabic = "حروف صامتة",
            tipArabic = "تجاوز الحروف الصامتة مثل (k في know، w في write، gh في right)."
        ) {
            it.targetWord.startsWith("kn") ||
                it.targetWord.startsWith("wr") ||
                it.targetWord.contains("gh")
        }

        evaluateSound(
            symbol = "/r/",
            nameArabic = "صوت R",
            tipArabic = "اثنِ طرف اللسان للخلف قليلاً دون لمس سقف الفم لنطق (R) الإنجليزية."
        ) { it.targetWord.contains("r") }

        return checks.take(4)
    }

    internal fun tokenize(input: String): List<String> {
        var normalized = input.lowercase().trim()
        contractionRules.forEach { (pattern, expanded) ->
            normalized = normalized.replace(pattern, expanded)
        }
        return normalized
            .replace(nonAlnumRegex, " ")
            .split(whitespaceRegex)
            .filter { it.isNotBlank() }
    }

    private fun scoreRawSimilarity(target: List<String>, spoken: List<String>): Double {
        if (target.isEmpty()) return 0.0
        val aligned = alignWords(target, spoken)
        return aligned.sumOf {
            when (it.status) {
                WordMatchStatus.EXACT -> 1.0
                WordMatchStatus.CLOSE -> 0.65
                WordMatchStatus.MISSED -> 0.0
            }
        } / target.size
    }

    private fun alignWords(target: List<String>, spoken: List<String>): List<WordEvaluation> {
        val usedIndices = mutableSetOf<Int>()
        return target.mapIndexed { idx, tWord ->
            val searchOrder = buildList {
                for (offset in 0..max(target.size, spoken.size)) {
                    val forward = idx + offset
                    if (forward in spoken.indices) add(forward)
                    val backward = idx - offset
                    if (offset > 0 && backward in spoken.indices) add(backward)
                }
            }.distinct()

            var exactIdx: Int? = null
            var bestCloseIdx: Int? = null
            var bestCloseSim = 0.0

            for (sIdx in searchOrder) {
                if (sIdx in usedIndices) continue
                val sWord = spoken[sIdx]
                if (tWord == sWord) {
                    exactIdx = sIdx
                    break
                }
                val sim = wordSimilarity(tWord, sWord)
                if (sim >= 0.55 && sim > bestCloseSim) {
                    bestCloseSim = sim
                    bestCloseIdx = sIdx
                }
            }

            when {
                exactIdx != null -> {
                    usedIndices.add(exactIdx)
                    WordEvaluation(tWord, spoken[exactIdx], WordMatchStatus.EXACT)
                }
                bestCloseIdx != null -> {
                    usedIndices.add(bestCloseIdx)
                    val sWord = spoken[bestCloseIdx]
                    val status = if (sWord == tWord) WordMatchStatus.EXACT else WordMatchStatus.CLOSE
                    WordEvaluation(
                        targetWord = tWord,
                        spokenWord = sWord,
                        status = status,
                        tipArabic = if (status == WordMatchStatus.CLOSE) tipForWord(tWord, sWord) else null
                    )
                }
                else -> {
                    WordEvaluation(
                        targetWord = tWord,
                        spokenWord = null,
                        status = WordMatchStatus.MISSED,
                        tipArabic = tipForWord(tWord, null)
                    )
                }
            }
        }
    }

    internal fun wordSimilarity(a: String, b: String): Double {
        if (a == b) return 1.0
        val maxLen = max(a.length, b.length)
        if (maxLen == 0) return 1.0
        val dist = levenshtein(a, b)
        val editSim = 1.0 - (dist.toDouble() / maxLen)
        val phoneticMatchBonus = if (phoneticKey(a) == phoneticKey(b)) 0.25 else 0.0
        return min(1.0, editSim + phoneticMatchBonus)
    }

    internal fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }

    /**
     * Simplified phonetic key tuned for common Arabic->English consonant substitutions
     * (p/b, v/f, th/t/s/z, c/k/s).
     */
    internal fun phoneticKey(word: String): String {
        return word.lowercase()
            .replace("ph", "f")
            .replace("th", "t")
            .replace("sh", "s")
            .replace("ch", "s")
            .replace("p", "b")
            .replace("v", "f")
            .replace("c", "k")
            .replace("q", "k")
            .replace("z", "s")
            .replace(vowelStripRegex, "")
    }

    private fun tipForWord(target: String, spoken: String?): String {
        val lower = target.lowercase()
        return when {
            lower.contains("th") ->
                "في كلمة ($target): أخرج طرف اللسان قليلاً بين الأسنان لنطق (th) مثل الثاء أو الذال."
            lower.contains("p") && (spoken?.contains("b") == true || lower.startsWith("p")) ->
                "في كلمة ($target): انطق حرف (P) بنفخة هواء خفيفة من الشفتين وليس مثل الباء (B)."
            lower.contains("v") ->
                "في كلمة ($target): ضع الأسنان العليا على الشفة السفلى مع اهتزاز الصوت لنطق (V)."
            lower.startsWith("kn") || lower.startsWith("wr") || lower.contains("gh") ->
                "انتبه في كلمة ($target): هناك حروف صامتة لا تُنطق (مثل k في know أو w في write أو gh في right)."
            spoken != null ->
                "نطقتَ \"$spoken\" بدلاً من \"$target\". استمع للكلمة ببطء وكررها."
            else ->
                "كلمة \"$target\" لم تُسمَع بوضوح — حاول نطقها بهدوء ووضوح."
        }
    }
}
