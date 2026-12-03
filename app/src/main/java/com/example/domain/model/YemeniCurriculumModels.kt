package com.example.domain.model

enum class YemeniBookType(
    val assetPath: String,
    val cacheFileName: String,
    val titleArabic: String,
    val titleEnglish: String
) {
    PUPIL_BOOK(
        assetPath = "books/pupils_book_1.pdf",
        cacheFileName = "pupils_book_1.pdf",
        titleArabic = "كتاب الطالب (Pupil's Book 1)",
        titleEnglish = "English Course For Yemen - Pupil's Book 1"
    ),
    WORKBOOK(
        assetPath = "books/workbook_1.pdf",
        cacheFileName = "workbook_1.pdf",
        titleArabic = "كتاب النشاط (Workbook 1)",
        titleEnglish = "English Course For Yemen - Workbook 1"
    )
}

enum class YemeniExerciseType(
    val labelArabic: String,
    val badgeArabic: String
) {
    GRAMMAR_MCQ("القواعد والتراكيب", "قواعد"),
    MISSING_LETTERS("إكمال الحروف الناقصة", "حروف ناقصة"),
    COMPLETE_DIALOGUE("استكمال المحادثات", "محادثة"),
    VOCAB_OR_PHONICS("المفردات والأصوات", "مفردات وأصوات")
}

enum class YemeniSemester(
    val termNumber: Int,
    val titleArabic: String,
    val shortTitleArabic: String,
    val unitRangeArabic: String,
    val unitRange: IntRange
) {
    FIRST(
        termNumber = 1,
        titleArabic = "الفصل الدراسي الأول",
        shortTitleArabic = "الفصل الأول",
        unitRangeArabic = "الوحدات 1 – 4",
        unitRange = 1..4
    ),
    SECOND(
        termNumber = 2,
        titleArabic = "الفصل الدراسي الثاني",
        shortTitleArabic = "الفصل الثاني",
        unitRangeArabic = "الوحدات 5 – 8",
        unitRange = 5..8
    )
}

data class YemeniVocabItem(
    val english: String,
    val arabic: String,
    val phonetic: String,
    val exampleEnglish: String,
    val exampleArabic: String,
    val categoryArabic: String = "",
    val lessonId: String = ""
)

data class YemeniLessonSection(
    val id: String,
    val titleArabic: String,
    val titleEnglish: String,
    val pageLabel: String,
    val explanationArabic: String,
    val englishLines: List<Pair<String, String>>,
    val conanTipArabic: String
)

data class YemeniExercise(
    val id: String,
    val promptArabic: String,
    val questionEnglish: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationArabic: String,
    val type: YemeniExerciseType = YemeniExerciseType.GRAMMAR_MCQ,
    val lessonId: String = "",
    val letterMask: String = "",
    val missingLettersHint: String = "",
    val dialogueLines: List<Pair<String, String>> = emptyList()
)

data class YemeniUnit(
    val unitNumber: Int,
    val id: String,
    val titleEnglish: String,
    val titleArabic: String,
    val pupilBookPageRange: String,
    val pupilStartPdfPage: Int,
    val workbookPageRange: String,
    val workbookStartPdfPage: Int,
    val tutorIntroArabic: String,
    val grammarRulesArabic: List<String>,
    val vocabulary: List<YemeniVocabItem>,
    val sections: List<YemeniLessonSection>,
    val workbookExercises: List<YemeniExercise>
) {
    val semester: YemeniSemester
        get() = if (unitNumber <= 4) YemeniSemester.FIRST else YemeniSemester.SECOND
}

data class YemeniPageGuide(
    val bookType: YemeniBookType,
    val pdfPageNumber: Int,
    val unitNumber: Int,
    val pageTitleArabic: String,
    val pageTitleEnglish: String,
    val tutorExplanationArabic: String,
    val spokenExamples: List<String>,
    val keyWords: List<Pair<String, String>>,
    val lessonId: String? = null
)

object YemeniExerciseEvaluator {

    fun hasAttempt(
        exercise: YemeniExercise,
        selectedOption: String?,
        typedAnswer: String?
    ): Boolean {
        return when (exercise.type) {
            YemeniExerciseType.MISSING_LETTERS ->
                !typedAnswer.isNullOrBlank() || !selectedOption.isNullOrBlank()
            else -> !selectedOption.isNullOrBlank()
        }
    }

    fun isAnswerCorrect(
        exercise: YemeniExercise,
        selectedOption: String?,
        typedAnswer: String?
    ): Boolean {
        if (exercise.type == YemeniExerciseType.MISSING_LETTERS) {
            val candidate = (typedAnswer?.takeIf { it.isNotBlank() } ?: selectedOption)
                .orEmpty()
                .trim()
                .lowercase()
                .replace(Regex("\\s+"), " ")
            if (candidate.isEmpty()) return false
            val target = exercise.correctAnswer.trim().lowercase().replace(Regex("\\s+"), " ")
            if (candidate == target) return true

            val expectedMissing = extractMissingLetters(exercise.letterMask, target)
            val normalizedCandidateLetters = candidate
                .replace(" ", "")
                .replace(",", "")
                .replace("-", "")
            return expectedMissing.isNotEmpty() && normalizedCandidateLetters == expectedMissing
        }
        val selected = selectedOption?.trim().orEmpty()
        return selected.equals(exercise.correctAnswer.trim(), ignoreCase = true)
    }

    fun extractMissingLetters(letterMask: String, fullAnswer: String): String {
        val compactMask = letterMask.replace(" ", "")
        val compactAnswer = fullAnswer.trim().lowercase().replace(" ", "")
        if (compactMask.length != compactAnswer.length) return ""
        val sb = StringBuilder()
        for (i in compactMask.indices) {
            if (compactMask[i] == '_') {
                sb.append(compactAnswer[i])
            }
        }
        return sb.toString()
    }
}
