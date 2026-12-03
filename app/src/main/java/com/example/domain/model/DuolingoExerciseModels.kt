package com.example.domain.model

enum class DuolingoQuestionType {
    TRANSLATE_SELECT, // Multiple choice: What is the translation of "X"?
    ASSEMBLE_SENTENCE, // Tap word chips in correct order
    FILL_BLANK, // Complete the missing word
    SPEAK_CHECK // Practice pronunciation / speaking
}

data class DuolingoExerciseItem(
    val id: String,
    val type: DuolingoQuestionType,
    val promptArabic: String,
    val promptEnglish: String,
    val correctAnswer: String,
    val options: List<String> = emptyList(),
    val phoneticHint: String = "",
    val explanationArabic: String = ""
)

data class DuolingoLessonSession(
    val lessonId: String,
    val lessonTitleArabic: String,
    val exercises: List<DuolingoExerciseItem>,
    val xpReward: Int = 20
)
