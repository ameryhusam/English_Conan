package com.example.data.curriculum

import com.example.domain.model.BasicsLesson
import com.example.domain.model.DuolingoExerciseItem
import com.example.domain.model.DuolingoLessonSession
import com.example.domain.model.DuolingoQuestionType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit

object DuolingoLessonGenerator {

    fun generateForBasicsLesson(lesson: BasicsLesson): DuolingoLessonSession {
        val exercises = mutableListOf<DuolingoExerciseItem>()
        val allPhrases = lesson.phrases
        val distractors = allPhrases.map { it.arabic }.distinct()

        allPhrases.forEachIndexed { index, phrase ->
            // 1. Translate Select (English to Arabic)
            val wrongOptions = (distractors - phrase.arabic).shuffled().take(3)
            val options = (wrongOptions + phrase.arabic).shuffled()
            exercises.add(
                DuolingoExerciseItem(
                    id = "${lesson.id}_tr_$index",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "اختر الترجمة الصحيحة لهذه الجملة:",
                    promptEnglish = phrase.english,
                    correctAnswer = phrase.arabic,
                    options = options,
                    phoneticHint = phrase.phonetic,
                    explanationArabic = phrase.grammarNoteArabic.ifBlank { "ملاحظة: ${phrase.arabic}" }
                )
            )

            // 2. Assemble Sentence (Word Chips)
            val words = phrase.english.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size >= 2) {
                exercises.add(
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

            // 3. Speak Check
            exercises.add(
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

        return DuolingoLessonSession(
            lessonId = lesson.id,
            lessonTitleArabic = lesson.titleArabic,
            exercises = exercises.shuffled(),
            xpReward = exercises.size * 10
        )
    }

    fun generateForYemeniSection(section: YemeniLessonSection, unitNumber: Int): DuolingoLessonSession {
        val exercises = mutableListOf<DuolingoExerciseItem>()
        val lines = section.englishLines
        val allAr = lines.map { it.second }

        lines.forEachIndexed { index, (en, ar) ->
            val wrongs = (allAr - ar).shuffled().take(3)
            val opts = (wrongs + ar).shuffled()

            exercises.add(
                DuolingoExerciseItem(
                    id = "ym_${section.id}_$index",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "اختر المعنى الصحيح للعبارة من المنهج اليمني (وحدة $unitNumber):",
                    promptEnglish = en,
                    correctAnswer = ar,
                    options = opts,
                    explanationArabic = section.conanTipArabic
                )
            )

            val words = en.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size >= 2) {
                exercises.add(
                    DuolingoExerciseItem(
                        id = "ym_${section.id}_asm_$index",
                        type = DuolingoQuestionType.ASSEMBLE_SENTENCE,
                        promptArabic = "رتّب كلمات الجملة الإنجليزية:",
                        promptEnglish = ar,
                        correctAnswer = en,
                        options = words.shuffled(),
                        explanationArabic = section.explanationArabic
                    )
                )
            }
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
        unit.vocabulary.take(8).forEachIndexed { idx, vocab ->
            val wrongs = (unit.vocabulary.map { it.arabic } - vocab.arabic).shuffled().take(3)
            val opts = (wrongs + vocab.arabic).shuffled()
            exercises.add(
                DuolingoExerciseItem(
                    id = "unit_${unit.unitNumber}_voc_$idx",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "ما معنى المفردة التالية في قاموس الوحدة ${unit.unitNumber}:",
                    promptEnglish = vocab.english,
                    correctAnswer = vocab.arabic,
                    options = opts,
                    phoneticHint = vocab.phonetic,
                    explanationArabic = "${vocab.english} (${vocab.categoryArabic}) — ${vocab.exampleEnglish}"
                )
            )
        }

        return DuolingoLessonSession(
            lessonId = unit.id,
            lessonTitleArabic = "مراجعة شاملة: ${unit.titleArabic}",
            exercises = exercises,
            xpReward = exercises.size * 15
        )
    }
}
