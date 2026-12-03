package com.example.data.curriculum

import com.example.domain.model.BasicsLesson
import com.example.domain.model.DuolingoExerciseItem
import com.example.domain.model.DuolingoLessonSession
import com.example.domain.model.DuolingoQuestionType
import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniExerciseType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem

object DuolingoLessonGenerator {

    fun generateForBasicsLesson(lesson: BasicsLesson): DuolingoLessonSession {
        val exercises = mutableListOf<DuolingoExerciseItem>()
        val allPhrases = lesson.phrases
        val distractors = allPhrases.map { it.arabic }.distinct()

        // Step 0: Concept introduction card before practice challenges
        exercises.add(
            DuolingoExerciseItem(
                id = "${lesson.id}_concept",
                type = DuolingoQuestionType.CONCEPT_CARD,
                promptArabic = "الخطوة الأولى: افهم القاعدة الأساسية للدرس ثم انتقل للأسئلة",
                promptEnglish = lesson.titleEnglish,
                correctAnswer = "",
                explanationArabic = lesson.grammarRuleArabic.ifBlank { lesson.summaryArabic },
                examples = allPhrases.take(4).map { it.english to it.arabic },
                tipArabic = lesson.summaryArabic.ifBlank {
                    allPhrases.firstOrNull { it.grammarNoteArabic.isNotBlank() }?.grammarNoteArabic.orEmpty()
                }
            )
        )

        val practice = mutableListOf<DuolingoExerciseItem>()
        allPhrases.forEachIndexed { index, phrase ->
            val wrongOptions = (distractors - phrase.arabic).shuffled().take(3)
            val options = (wrongOptions + phrase.arabic).shuffled()
            practice.add(
                DuolingoExerciseItem(
                    id = "${lesson.id}_tr_$index",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "اختر الترجمة الصحيحة لهذه الجملة:",
                    promptEnglish = phrase.english,
                    correctAnswer = phrase.arabic,
                    options = options,
                    phoneticHint = phrase.phonetic,
                    explanationArabic = phrase.grammarNoteArabic.ifBlank { "المعنى: ${phrase.arabic}" }
                )
            )

            val words = phrase.english.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size in 2..9) {
                practice.add(
                    DuolingoExerciseItem(
                        id = "${lesson.id}_asm_$index",
                        type = DuolingoQuestionType.ASSEMBLE_SENTENCE,
                        promptArabic = "رتّب الكلمات لتكوين الجملة الإنجليزية الصحيحة:",
                        promptEnglish = phrase.arabic,
                        correctAnswer = phrase.english,
                        options = words.shuffled(),
                        phoneticHint = phrase.phonetic,
                        explanationArabic = "الترتيب الصحيح: ${phrase.english}"
                    )
                )
            }

            practice.add(
                DuolingoExerciseItem(
                    id = "${lesson.id}_spk_$index",
                    type = DuolingoQuestionType.SPEAK_CHECK,
                    promptArabic = "تدرّب على النطق الصحيح لهذه الجملة مع كونان:",
                    promptEnglish = phrase.english,
                    correctAnswer = phrase.english,
                    phoneticHint = phrase.phonetic,
                    explanationArabic = phrase.arabic
                )
            )
        }

        exercises.addAll(practice.shuffled())

        return DuolingoLessonSession(
            lessonId = lesson.id,
            lessonTitleArabic = lesson.titleArabic,
            exercises = exercises,
            xpReward = exercises.size * 10
        )
    }

    fun generateForYemeniSection(
        section: YemeniLessonSection,
        unitNumber: Int,
        unitExercises: List<YemeniExercise> = emptyList(),
        unitVocab: List<YemeniVocabItem> = emptyList()
    ): DuolingoLessonSession {
        val unit = YemeniCurriculumCatalog.getUnit(unitNumber)
        val resolvedExercises = unitExercises.ifEmpty {
            unit.workbookExercises.filter { it.lessonId == section.id }
        }
        val resolvedVocab = unitVocab.ifEmpty { unit.vocabulary }

        val exercises = mutableListOf<DuolingoExerciseItem>()
        val lines = section.englishLines

        // 1. Teach concept & grammar first in Duolingo style
        exercises.add(
            DuolingoExerciseItem(
                id = "ym_${section.id}_concept",
                type = DuolingoQuestionType.CONCEPT_CARD,
                promptArabic = "💡 شرح أساسيات الدرس (${section.pageLabel}):",
                promptEnglish = section.titleEnglish,
                correctAnswer = "",
                explanationArabic = section.explanationArabic,
                examples = lines,
                tipArabic = section.conanTipArabic
            )
        )

        // 2. Interactive translation & sentence assembly from the lesson's phrases
        val fallbackArDistractors = listOf(
            "مرحباً! كيف حالك اليوم؟",
            "هذا كتابي على الطاولة.",
            "أحب عصير البرتقال والتفاح.",
            "ذهبتُ إلى المدرسة بالأمس."
        )
        val allAr = (lines.map { it.second } + fallbackArDistractors).distinct()

        lines.forEachIndexed { index, (rawEn, ar) ->
            val wrongs = (allAr - ar).shuffled().take(3)
            val opts = (wrongs + ar).shuffled()

            exercises.add(
                DuolingoExerciseItem(
                    id = "ym_${section.id}_tr_$index",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "تحقق من الفهم — اختر المعنى الصحيح من الدرس:",
                    promptEnglish = rawEn,
                    correctAnswer = ar,
                    options = opts,
                    explanationArabic = section.conanTipArabic
                )
            )

            // Clean single sentence for word assembly when a line bundles bullet items
            val cleanSentence = rawEn.substringBefore("|").substringBefore("•").trim()
            val words = cleanSentence.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size in 3..9) {
                exercises.add(
                    DuolingoExerciseItem(
                        id = "ym_${section.id}_asm_$index",
                        type = DuolingoQuestionType.ASSEMBLE_SENTENCE,
                        promptArabic = "ركّب الجملة الإنجليزية بالترتيب الصحيح:",
                        promptEnglish = ar.substringBefore("•").trim(),
                        correctAnswer = cleanSentence,
                        options = words.shuffled(),
                        explanationArabic = section.explanationArabic
                    )
                )
            }
        }

        // 3. Vocabulary practice integrated cleanly inside the lesson
        resolvedVocab.take(4).forEachIndexed { vIdx, vocab ->
            val wrongMeanings = (resolvedVocab.map { it.arabic } - vocab.arabic).shuffled().take(3)
            exercises.add(
                DuolingoExerciseItem(
                    id = "ym_${section.id}_voc_$vIdx",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "احفظ مفردات الدرس — ما معنى الكلمة التالية؟",
                    promptEnglish = vocab.english,
                    correctAnswer = vocab.arabic,
                    options = (wrongMeanings + vocab.arabic).shuffled(),
                    phoneticHint = vocab.phonetic,
                    explanationArabic = "${vocab.exampleEnglish} (${vocab.exampleArabic})"
                )
            )
        }

        // 4. Authentic Workbook drills mapped to this lesson section
        resolvedExercises.filter { it.lessonId == section.id }.take(5).forEach { wbEx ->
            exercises.add(mapWorkbookExerciseToDuolingo(wbEx))
        }

        // 5. Pronunciation check from the lesson
        val speakLine = lines.firstOrNull()?.first
            ?.substringBefore("|")
            ?.substringBefore("•")
            ?.trim()
        if (!speakLine.isNullOrBlank()) {
            exercises.add(
                DuolingoExerciseItem(
                    id = "ym_${section.id}_spk",
                    type = DuolingoQuestionType.SPEAK_CHECK,
                    promptArabic = "تحدّي النطق — انطق هذه العبارة من الدرس بوضوح:",
                    promptEnglish = speakLine,
                    correctAnswer = speakLine,
                    explanationArabic = lines.first().second
                )
            )
        }

        return DuolingoLessonSession(
            lessonId = section.id,
            lessonTitleArabic = section.titleArabic,
            exercises = exercises,
            xpReward = exercises.size * 10
        )
    }

    fun generateForYemeniUnitReview(unit: YemeniUnit): DuolingoLessonSession {
        val exercises = mutableListOf<DuolingoExerciseItem>()

        // Interactive Unit Grammar Overview Concept Card
        exercises.add(
            DuolingoExerciseItem(
                id = "unit_${unit.unitNumber}_overview_concept",
                type = DuolingoQuestionType.CONCEPT_CARD,
                promptArabic = "💡 ملخص قواعد الوحدة ${unit.unitNumber} قبل الاختبار التفاعلي:",
                promptEnglish = unit.titleEnglish,
                correctAnswer = "",
                explanationArabic = unit.grammarRulesArabic.joinToString("\n• ", prefix = "• "),
                examples = unit.sections.flatMap { it.englishLines }.take(4),
                tipArabic = unit.tutorIntroArabic
            )
        )

        // Interleave Lesson Mini-Concepts + Vocab + Workbook Drills + Sentence Assembly
        unit.sections.forEach { section ->
            section.englishLines.firstOrNull()?.let { (rawEn, ar) ->
                val clean = rawEn.substringBefore("|").substringBefore("•").trim()
                val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
                if (words.size in 3..8) {
                    exercises.add(
                        DuolingoExerciseItem(
                            id = "unit_${unit.unitNumber}_asm_${section.id}",
                            type = DuolingoQuestionType.ASSEMBLE_SENTENCE,
                            promptArabic = "رتّب جملة من (${section.titleArabic}):",
                            promptEnglish = ar.substringBefore("•").trim(),
                            correctAnswer = clean,
                            options = words.shuffled(),
                            explanationArabic = section.conanTipArabic
                        )
                    )
                }
            }
        }

        unit.vocabulary.take(6).forEachIndexed { idx, vocab ->
            val wrongs = (unit.vocabulary.map { it.arabic } - vocab.arabic).shuffled().take(3)
            val opts = (wrongs + vocab.arabic).shuffled()
            exercises.add(
                DuolingoExerciseItem(
                    id = "unit_${unit.unitNumber}_voc_$idx",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "مفردات الوحدة ${unit.unitNumber} — اختر المعنى الصحيح:",
                    promptEnglish = vocab.english,
                    correctAnswer = vocab.arabic,
                    options = opts,
                    phoneticHint = vocab.phonetic,
                    explanationArabic = "${vocab.english} (${vocab.categoryArabic}) — ${vocab.exampleEnglish}"
                )
            )
        }

        unit.workbookExercises.take(6).forEach { wbEx ->
            exercises.add(mapWorkbookExerciseToDuolingo(wbEx))
        }

        return DuolingoLessonSession(
            lessonId = unit.id,
            lessonTitleArabic = "مراجعة دولينجو الشاملة: ${unit.titleArabic}",
            exercises = exercises,
            xpReward = exercises.size * 15
        )
    }

    private fun mapWorkbookExerciseToDuolingo(wbEx: YemeniExercise): DuolingoExerciseItem {
        return when (wbEx.type) {
            YemeniExerciseType.MISSING_LETTERS -> DuolingoExerciseItem(
                id = "wb_${wbEx.id}",
                type = DuolingoQuestionType.FILL_BLANK,
                promptArabic = "✏️ إملاء من كتاب النشاط: ${wbEx.promptArabic}",
                promptEnglish = "${wbEx.questionEnglish}\n[ ${wbEx.letterMask} ]",
                correctAnswer = wbEx.correctAnswer,
                options = wbEx.options,
                phoneticHint = wbEx.missingLettersHint,
                explanationArabic = wbEx.explanationArabic
            )
            YemeniExerciseType.COMPLETE_DIALOGUE -> {
                val dialogueText = wbEx.dialogueLines.joinToString("\n") { "${it.first}: ${it.second}" }
                DuolingoExerciseItem(
                    id = "wb_${wbEx.id}",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "💬 ${wbEx.promptArabic}",
                    promptEnglish = dialogueText.ifBlank { wbEx.questionEnglish },
                    correctAnswer = wbEx.correctAnswer,
                    options = wbEx.options,
                    explanationArabic = wbEx.explanationArabic
                )
            }
            else -> DuolingoExerciseItem(
                id = "wb_${wbEx.id}",
                type = DuolingoQuestionType.TRANSLATE_SELECT,
                promptArabic = "📝 تمرين كتاب النشاط: ${wbEx.promptArabic}",
                promptEnglish = wbEx.questionEnglish,
                correctAnswer = wbEx.correctAnswer,
                options = wbEx.options,
                explanationArabic = wbEx.explanationArabic
            )
        }
    }
}
