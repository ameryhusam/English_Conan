package com.example.domain.model

enum class DuolingoQuestionType {
    CONCEPT_CARD,       // Interactive rule & examples introduction before exercises
    TRANSLATE_SELECT,   // Comprehension: English <-> Arabic meaning choice
    ASSEMBLE_SENTENCE,  // Grammar & sentence construction: order English words
    FILL_BLANK,         // Workbook grammar/cloze fill
    SPELLING_WRITE,     // Spelling recall test: Arabic + visual cue -> type English word cleanly
    SPEAK_CHECK         // Real voice evaluation via PronunciationEvaluator (never auto-passed)
}

enum class DuolingoSkillCategory(val labelArabic: String) {
    CONCEPT("القاعدة"),
    COMPREHENSION("الفهم والترجمة"),
    GRAMMAR("القواعد وبناء الجمل"),
    SPELLING("الإملاء والكتابة"),
    PRONUNCIATION("النطق الصوتي")
}

data class DuolingoExerciseItem(
    val id: String,
    val type: DuolingoQuestionType,
    val promptArabic: String,
    val promptEnglish: String,
    val correctAnswer: String,
    val options: List<String> = emptyList(),
    val phoneticHint: String = "",
    val explanationArabic: String = "",
    val examples: List<Pair<String, String>> = emptyList(),
    val tipArabic: String = "",
    val visualCueEmoji: String = "",
    val arabicTargetHint: String = "",
    val spellingHintText: String = "",
    val skillCategory: DuolingoSkillCategory = when (type) {
        DuolingoQuestionType.CONCEPT_CARD -> DuolingoSkillCategory.CONCEPT
        DuolingoQuestionType.TRANSLATE_SELECT -> DuolingoSkillCategory.COMPREHENSION
        DuolingoQuestionType.ASSEMBLE_SENTENCE -> DuolingoSkillCategory.GRAMMAR
        DuolingoQuestionType.FILL_BLANK -> DuolingoSkillCategory.GRAMMAR
        DuolingoQuestionType.SPELLING_WRITE -> DuolingoSkillCategory.SPELLING
        DuolingoQuestionType.SPEAK_CHECK -> DuolingoSkillCategory.PRONUNCIATION
    }
)

data class DuolingoLessonSession(
    val lessonId: String,
    val lessonTitleArabic: String,
    val exercises: List<DuolingoExerciseItem>,
    val xpReward: Int = 20,
    val semesterTerm: Int = 1,
    val unitNumber: Int = 1
)

data class SessionCompletionReport(
    val lessonId: String,
    val earnedXp: Int,
    val completed: Boolean,
    val overallScore: Int,
    val comprehensionScore: Int,
    val grammarScore: Int,
    val spellingScore: Int,
    val pronunciationScore: Int,
    val correctCount: Int,
    val totalCount: Int
)

data class LessonSkillRecord(
    val lessonId: String,
    val completed: Boolean = false,
    val bestScore: Int = 0,
    val earnedXp: Int = 0,
    val comprehensionScore: Int = 0,
    val grammarScore: Int = 0,
    val spellingScore: Int = 0,
    val pronunciationScore: Int = 0,
    val attempts: Int = 0,
    val lastPracticedAt: Long = 0L
)
