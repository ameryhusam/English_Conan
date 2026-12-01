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

data class YemeniVocabItem(
    val english: String,
    val arabic: String,
    val phonetic: String,
    val exampleEnglish: String,
    val exampleArabic: String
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
    val explanationArabic: String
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
)

data class YemeniPageGuide(
    val bookType: YemeniBookType,
    val pdfPageNumber: Int,
    val unitNumber: Int,
    val pageTitleArabic: String,
    val pageTitleEnglish: String,
    val tutorExplanationArabic: String,
    val spokenExamples: List<String>,
    val keyWords: List<Pair<String, String>>
)
