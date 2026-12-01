package com.example.domain.model

enum class CefrLevel(
    val code: String,
    val titleEnglish: String,
    val titleArabic: String,
    val goalHintArabic: String
) {
    A1(
        code = "A1",
        titleEnglish = "Beginner",
        titleArabic = "مبتدئ",
        goalHintArabic = "أساسيات النطق والقواعد اليومية للبدء بثقة"
    ),
    A2(
        code = "A2",
        titleEnglish = "Elementary",
        titleArabic = "أساسي",
        goalHintArabic = "توسيع الجمل والمقارنات والزمن المستقبل والماضي"
    ),
    B1(
        code = "B1",
        titleEnglish = "Intermediate",
        titleArabic = "متوسط",
        goalHintArabic = "التعبير بطلاقة في المواقف اليومية والأفعال المركبة"
    ),
    B2(
        code = "B2",
        titleEnglish = "Upper Intermediate",
        titleArabic = "فوق المتوسط",
        goalHintArabic = "التراكيب المترابطة والأزمنة المركبة بدقة"
    ),
    C(
        code = "C",
        titleEnglish = "Advanced",
        titleArabic = "متقدم",
        goalHintArabic = "أساليب الحديث المتقدمة والتراكيب البلاغية والاحتمالات"
    )
}

enum class WordMatchStatus {
    EXACT,
    CLOSE,
    MISSED
}

data class WordEvaluation(
    val targetWord: String,
    val spokenWord: String?,
    val status: WordMatchStatus,
    val tipArabic: String? = null
)

data class PhonemeFeedback(
    val symbol: String,
    val soundNameArabic: String,
    val status: WordMatchStatus,
    val tipArabic: String
)

data class PronunciationReport(
    val targetPhrase: String,
    val recognizedText: String,
    val scorePercent: Int,
    val wordEvaluations: List<WordEvaluation>,
    val conanFeedbackArabic: String,
    val conanFeedbackEnglish: String,
    val spokenCorrectionScript: String,
    val tipsArabic: List<String>,
    val clarityScore: Int = scorePercent,
    val fluencyScore: Int = scorePercent,
    val phonemeChecks: List<PhonemeFeedback> = emptyList(),
    val toneAnalysisArabic: String? = null,
    val isAiAnalyzed: Boolean = false
)

data class LessonPhrase(
    val id: String,
    val english: String,
    val arabic: String,
    val phonetic: String,
    val arabicApproximation: String,
    val grammarNoteArabic: String
)

data class BasicsLesson(
    val id: String,
    val caseNumber: Int,
    val titleArabic: String,
    val titleEnglish: String,
    val summaryArabic: String,
    val levelBadge: String,
    val phrases: List<LessonPhrase>,
    val cefrLevel: CefrLevel = CefrLevel.A1,
    val summaryEnglish: String = "",
    val grammarRuleEnglish: String = "",
    val grammarRuleArabic: String = "",
    val iconKey: String = "book"
)

data class ConversationTurn(
    val id: String,
    val conanPromptEnglish: String,
    val conanPromptArabic: String,
    val expectedReplyEnglish: String,
    val expectedReplyArabic: String,
    val hintArabic: String,
    val acceptableKeywords: List<String>
)

data class ConversationScenario(
    val id: String,
    val titleArabic: String,
    val titleEnglish: String,
    val descriptionArabic: String,
    val turns: List<ConversationTurn>
)

data class ChatMessage(
    val id: String,
    val isFromConan: Boolean,
    val englishText: String,
    val arabicText: String? = null,
    val correctedEnglish: String? = null,
    val report: PronunciationReport? = null,
    val isSampleAiNotice: Boolean = false
)

enum class WordSource(val labelArabic: String) {
    PERSONAL("قاموسي الخاص"),
    CAMERA("كاميرا"),
    GALLERY("صورة مرفوعة"),
    LESSON("درس أساسيات")
}

enum class OcrKind {
    TEXT_OCR,
    OBJECT_LABEL
}

data class OcrExtractedWord(
    val englishWord: String,
    val arabicTranslation: String,
    val phonetic: String,
    val partOfSpeech: String,
    val exampleEnglish: String,
    val exampleArabic: String,
    val kind: OcrKind,
    val confidence: Float,
    val isDictionaryMatch: Boolean,
    val isSaved: Boolean = false
)
