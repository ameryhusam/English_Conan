package com.example.data.curriculum

data class YemeniPageNote(
    val titleArabic: String,
    val explanationArabic: String,
    val spokenExamples: List<String>,
    val keyWords: List<Pair<String, String>> = emptyList(),
    val quizQuestion: String = "ما هي القاعدة الأساسية المستفادة من هذه الصفحة؟",
    val quizOptions: List<String> = listOf("فهم القواعد والمفردات", "اللعب العشوائي", "الاستماع بدون تركيز", "لا شيء"),
    val quizCorrectAnswer: String = "فهم القواعد والمفردات",
    val lessonId: String? = null
)
