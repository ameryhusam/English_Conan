package com.example.data.curriculum

import com.example.domain.model.BasicsLesson
import com.example.domain.model.DuolingoExerciseItem
import com.example.domain.model.DuolingoLessonSession
import com.example.domain.model.DuolingoQuestionType
import com.example.domain.model.DuolingoSkillCategory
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

        // Step 1: Rule & concept introduction before interactive challenges
        exercises.add(
            DuolingoExerciseItem(
                id = "${lesson.id}_concept",
                type = DuolingoQuestionType.CONCEPT_CARD,
                promptArabic = "ملخص القاعدة والأمثلة التطبيقية للدرس:",
                promptEnglish = lesson.titleEnglish,
                correctAnswer = "",
                explanationArabic = lesson.grammarRuleArabic.ifBlank { lesson.summaryArabic },
                examples = allPhrases.take(4).map { it.english to it.arabic },
                tipArabic = lesson.summaryArabic.ifBlank {
                    allPhrases.firstOrNull { it.grammarNoteArabic.isNotBlank() }?.grammarNoteArabic.orEmpty()
                }
            )
        )

        val comprehension = mutableListOf<DuolingoExerciseItem>()
        val grammar = mutableListOf<DuolingoExerciseItem>()
        val spelling = mutableListOf<DuolingoExerciseItem>()
        val speaking = mutableListOf<DuolingoExerciseItem>()

        allPhrases.forEachIndexed { index, phrase ->
            val wrongOptions = (distractors - phrase.arabic).shuffled().take(3)
            val options = (wrongOptions + phrase.arabic).shuffled()
            comprehension.add(
                DuolingoExerciseItem(
                    id = "${lesson.id}_tr_$index",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "اختر المعنى العربي الدقيق لهذه العبارة:",
                    promptEnglish = phrase.english,
                    correctAnswer = phrase.arabic,
                    options = options,
                    phoneticHint = phrase.phonetic,
                    explanationArabic = phrase.grammarNoteArabic.ifBlank { "المعنى: ${phrase.arabic}" }
                )
            )

            val words = phrase.english.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size in 2..9) {
                grammar.add(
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

            // Pick clean keywords from the phrase for spelling recall
            val keyWord = words
                .map { it.replace(Regex("[^A-Za-z]"), "") }
                .firstOrNull { it.length in 4..10 }
            if (keyWord != null && spelling.size < 2 && spelling.none { it.correctAnswer.equals(keyWord, true) }) {
                spelling.add(
                    DuolingoExerciseItem(
                        id = "${lesson.id}_sp_$index",
                        type = DuolingoQuestionType.SPELLING_WRITE,
                        promptArabic = "اختبار الإملاء: اكتب الكلمة الإنجليزية الناقصة في الجملة:",
                        promptEnglish = phrase.english.replace(
                            Regex("\\b${Regex.escape(keyWord)}\\b", RegexOption.IGNORE_CASE),
                            "______"
                        ),
                        correctAnswer = keyWord,
                        arabicTargetHint = "${phrase.arabic} — المطلوب إملاء كلمة ($keyWord.length أحرف)".replace(
                            "$keyWord.length",
                            "${keyWord.length}"
                        ),
                        spellingHintText = "تبدأ بحرف (${keyWord.first().uppercaseChar()}) وتتكون من ${keyWord.length} أحرف",
                        visualCueEmoji = "✍️",
                        explanationArabic = "الكلمة الصحيحة: $keyWord (${phrase.arabic})"
                    )
                )
            }
        }

        allPhrases.firstOrNull()?.let { target ->
            speaking.add(
                DuolingoExerciseItem(
                    id = "${lesson.id}_spk_0",
                    type = DuolingoQuestionType.SPEAK_CHECK,
                    promptArabic = "تقييم النطق: استمع أولاً ثم انطق هذه العبارة بصوت واضح:",
                    promptEnglish = target.english,
                    correctAnswer = target.english,
                    phoneticHint = target.phonetic,
                    explanationArabic = target.arabic
                )
            )
        }

        exercises.addAll(comprehension.take(3))
        exercises.addAll(grammar.take(2))
        exercises.addAll(spelling.take(2))
        exercises.addAll(speaking)

        return DuolingoLessonSession(
            lessonId = lesson.id,
            lessonTitleArabic = lesson.titleArabic,
            exercises = exercises,
            xpReward = exercises.size * 10,
            semesterTerm = 1,
            unitNumber = 0
        )
    }

    /**
     * Generates a strictly scoped interactive session for a single lesson section:
     * Only questions, vocabulary, spelling, and speaking belonging to THIS lesson are included.
     */
    fun generateForYemeniSection(
        section: YemeniLessonSection,
        unitNumber: Int,
        unitExercises: List<YemeniExercise> = emptyList(),
        unitVocab: List<YemeniVocabItem> = emptyList()
    ): DuolingoLessonSession {
        val unit = YemeniCurriculumCatalog.getUnit(unitNumber)
        val scopedExercises = unitExercises.ifEmpty {
            unit.workbookExercises.filter { it.lessonId == section.id }
        }.filter { it.lessonId == section.id }

        val scopedVocab = if (unitVocab.isNotEmpty() && unitVocab.size < unit.vocabulary.size) {
            unitVocab
        } else {
            YemeniCurriculumCatalog.vocabularyForSection(unit, section)
        }

        val exercises = mutableListOf<DuolingoExerciseItem>()
        val lines = section.englishLines

        // 1. Interactive Concept & Rule Overview
        exercises.add(
            DuolingoExerciseItem(
                id = "ym_${section.id}_concept",
                type = DuolingoQuestionType.CONCEPT_CARD,
                promptArabic = "ملخص الدرس والقاعدة الأساسية (${section.pageLabel})",
                promptEnglish = section.titleEnglish,
                correctAnswer = "",
                explanationArabic = section.explanationArabic,
                examples = lines,
                tipArabic = section.conanTipArabic
            )
        )

        // 2. Comprehension (EN -> AR) & Reverse Translation (AR -> EN) strictly from this lesson's sentences
        val fallbackArDistractors = listOf(
            "مرحباً! كيف حالك اليوم؟",
            "هذا كتابي على الطاولة.",
            "أحب عصير البرتقال والتفاح.",
            "ذهبتُ إلى المدرسة بالأمس."
        )
        val allArInUnit = (unit.sections.flatMap { it.englishLines.map { line -> line.second } } + fallbackArDistractors).distinct()

        lines.take(2).forEachIndexed { index, (rawEn, ar) ->
            val wrongs = (allArInUnit - ar).shuffled().take(3)
            val opts = (wrongs + ar).shuffled()

            exercises.add(
                DuolingoExerciseItem(
                    id = "ym_${section.id}_tr_$index",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "قياس الفهم — اختر المعنى الصحيح لهذه العبارة من الدرس:",
                    promptEnglish = rawEn,
                    correctAnswer = ar,
                    options = opts,
                    explanationArabic = "${section.conanTipArabic}\n(${rawEn} = ${ar})"
                )
            )
        }

        // 3. Sentence Assembly strictly from this lesson's phrases
        lines.forEachIndexed { index, (rawEn, ar) ->
            val cleanSentence = rawEn.substringBefore("|").substringBefore("•").trim()
            val words = cleanSentence.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size in 3..9 && !cleanSentence.contains("->")) {
                exercises.add(
                    DuolingoExerciseItem(
                        id = "ym_${section.id}_asm_$index",
                        type = DuolingoQuestionType.ASSEMBLE_SENTENCE,
                        promptArabic = "بناء الجمل — رتّب الكلمات الإنجليزية بالترتيب الصحيح:",
                        promptEnglish = ar.substringBefore("•").trim(),
                        correctAnswer = cleanSentence,
                        options = words.shuffled(),
                        explanationArabic = section.explanationArabic
                    )
                )
            }
        }

        // 4. Lesson-Scoped Vocabulary Comprehension + Real Recall Spelling Tests
        val cleanVocab = scopedVocab.distinctBy { YemeniCurriculumCatalog.cleanSpellWord(it.english).lowercase() }
        val unitArPool = unit.vocabulary.map { it.arabic }.distinct()

        cleanVocab.take(3).forEachIndexed { vIdx, vocab ->
            val cleanEn = YemeniCurriculumCatalog.cleanSpellWord(vocab.english)
            val wrongMeanings = (unitArPool - vocab.arabic).shuffled().take(3)
            exercises.add(
                DuolingoExerciseItem(
                    id = "ym_${section.id}_voc_tr_$vIdx",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "مفردات الدرس — اختر المعنى الصحيح للكلمة:",
                    promptEnglish = cleanEn,
                    correctAnswer = vocab.arabic,
                    options = (wrongMeanings + vocab.arabic).shuffled(),
                    phoneticHint = vocab.phonetic,
                    visualCueEmoji = YemeniCurriculumCatalog.visualCueForVocab(vocab),
                    explanationArabic = "${vocab.exampleEnglish} (${vocab.exampleArabic})"
                )
            )
        }

        // Add genuine spelling recall tests (show visual cue + Arabic meaning -> student types English word)
        cleanVocab
            .filter { vocab ->
                val clean = YemeniCurriculumCatalog.cleanSpellWord(vocab.english)
                clean.matches(Regex("[A-Za-z][A-Za-z' -]{1,15}"))
            }
            .take(3)
            .forEachIndexed { sIdx, vocab ->
                val targetWord = YemeniCurriculumCatalog.cleanSpellWord(vocab.english)
                val visual = YemeniCurriculumCatalog.visualCueForVocab(vocab)
                exercises.add(
                    DuolingoExerciseItem(
                        id = "ym_${section.id}_spell_$sIdx",
                        type = DuolingoQuestionType.SPELLING_WRITE,
                        promptArabic = "اختبار الإملاء والكتابة — اكتب الكلمة الإنجليزية الموافقة للصورة والمعنى:",
                        promptEnglish = vocab.arabic,
                        correctAnswer = targetWord,
                        phoneticHint = vocab.phonetic,
                        visualCueEmoji = visual,
                        arabicTargetHint = "${vocab.arabic} (${vocab.categoryArabic})",
                        spellingHintText = "تبدأ بحرف (${targetWord.first().uppercaseChar()}) • عدد الأحرف: ${targetWord.length}",
                        explanationArabic = "الكتابة الصحيحة: $targetWord — ${vocab.exampleEnglish} (${vocab.exampleArabic})"
                    )
                )
            }

        // 5. Authentic Workbook Exercises strictly matching THIS section.id
        scopedExercises.take(4).forEach { wbEx ->
            exercises.add(mapWorkbookExerciseToDuolingo(wbEx))
        }

        // 6. Strict Speaking Check strictly from THIS lesson's lines
        val speakLine = lines.firstOrNull()?.first
            ?.substringBefore("|")
            ?.substringBefore("•")
            ?.substringBefore("—")
            ?.replace(Regex("^(Tom|Anne|Teacher|Pupil|Waiter|Customer|Shopkeeper):\\s*", RegexOption.IGNORE_CASE), "")
            ?.trim()
        if (!speakLine.isNullOrBlank() && !speakLine.contains("->")) {
            exercises.add(
                DuolingoExerciseItem(
                    id = "ym_${section.id}_spk",
                    type = DuolingoQuestionType.SPEAK_CHECK,
                    promptArabic = "تقييم النطق — استمع للنطق الصحيح ثم سجّل صوتك ناطقاً بهذه الجملة:",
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
            xpReward = exercises.size * 10,
            semesterTerm = unit.semester.termNumber,
            unitNumber = unit.unitNumber
        )
    }

    /**
     * Dedicated 4-Skill Mastery Quiz (Translation + Spelling with visual/Arabic prompt + Pronunciation)
     * scoped to either a unit or a single lesson section.
     */
    fun generateForVocabMasteryQuiz(
        unit: YemeniUnit,
        section: YemeniLessonSection? = null
    ): DuolingoLessonSession {
        val targetVocab = if (section != null) {
            YemeniCurriculumCatalog.vocabularyForSection(unit, section)
        } else {
            unit.vocabulary
        }.distinctBy { YemeniCurriculumCatalog.cleanSpellWord(it.english).lowercase() }

        val chosen = targetVocab.shuffled().take(8)
        val unitArPool = unit.vocabulary.map { it.arabic }.distinct()
        val unitEnPool = unit.vocabulary.map { YemeniCurriculumCatalog.cleanSpellWord(it.english) }.distinct()

        val exercises = mutableListOf<DuolingoExerciseItem>()
        exercises.add(
            DuolingoExerciseItem(
                id = "voc_quiz_${unit.id}_${section?.id ?: "all"}_intro",
                type = DuolingoQuestionType.CONCEPT_CARD,
                promptArabic = "مراجعة شاملة للمفردات: الفهم، الإملاء (Spelling)، الترجمة، والنطق",
                promptEnglish = section?.titleEnglish ?: unit.titleEnglish,
                correctAnswer = "",
                explanationArabic = "يقيس هذا الاختبار 4 مهارات أساسية لكل كلمة:\n1. معرفة المعنى العربي والإنجليزي.\n2. كتابة الكلمة إملائياً من المعنى أو الصورة دون غش.\n3. نطق الكلمة وتقييمها صوتياً.",
                examples = chosen.take(5).map {
                    "${YemeniCurriculumCatalog.visualCueForVocab(it)} ${YemeniCurriculumCatalog.cleanSpellWord(it.english)}" to it.arabic
                },
                tipArabic = "اضغط على أي مثال لسماع نطقه الصحيح قبل بدء التقييم!"
            )
        )

        // Part A: Translation EN -> AR and AR -> EN
        chosen.take(4).forEachIndexed { idx, vocab ->
            val cleanEn = YemeniCurriculumCatalog.cleanSpellWord(vocab.english)
            val visual = YemeniCurriculumCatalog.visualCueForVocab(vocab)
            if (idx % 2 == 0) {
                val wrongs = (unitArPool - vocab.arabic).shuffled().take(3)
                exercises.add(
                    DuolingoExerciseItem(
                        id = "voc_tr_en_ar_${unit.id}_$idx",
                        type = DuolingoQuestionType.TRANSLATE_SELECT,
                        promptArabic = "الترجمة والفهم — ما معنى الكلمة التالية؟",
                        promptEnglish = cleanEn,
                        correctAnswer = vocab.arabic,
                        options = (wrongs + vocab.arabic).shuffled(),
                        phoneticHint = vocab.phonetic,
                        visualCueEmoji = visual,
                        explanationArabic = "${vocab.exampleEnglish} (${vocab.exampleArabic})"
                    )
                )
            } else {
                val wrongs = (unitEnPool - cleanEn).shuffled().take(3)
                exercises.add(
                    DuolingoExerciseItem(
                        id = "voc_tr_ar_en_${unit.id}_$idx",
                        type = DuolingoQuestionType.TRANSLATE_SELECT,
                        promptArabic = "الترجمة العكسية — اختر الكلمة الإنجليزية الصحيحة لمعنى ($visual ${vocab.arabic}):",
                        promptEnglish = vocab.arabic,
                        correctAnswer = cleanEn,
                        options = (wrongs + cleanEn).shuffled(),
                        visualCueEmoji = visual,
                        explanationArabic = "${vocab.exampleEnglish} (${vocab.exampleArabic})"
                    )
                )
            }
        }

        // Part B: Pure Recall Spelling Test (Visual + Arabic -> Type English Word)
        chosen
            .filter { YemeniCurriculumCatalog.cleanSpellWord(it.english).matches(Regex("[A-Za-z][A-Za-z' -]{1,16}")) }
            .take(4)
            .forEachIndexed { idx, vocab ->
                val cleanEn = YemeniCurriculumCatalog.cleanSpellWord(vocab.english)
                val visual = YemeniCurriculumCatalog.visualCueForVocab(vocab)
                exercises.add(
                    DuolingoExerciseItem(
                        id = "voc_spell_${unit.id}_$idx",
                        type = DuolingoQuestionType.SPELLING_WRITE,
                        promptArabic = "اختبار الإملاء (Spelling) — انظر للصورة والمعنى ثم اكتب الكلمة بالإنجليزية:",
                        promptEnglish = vocab.arabic,
                        correctAnswer = cleanEn,
                        phoneticHint = vocab.phonetic,
                        visualCueEmoji = visual,
                        arabicTargetHint = "${vocab.arabic} (${vocab.categoryArabic})",
                        spellingHintText = "تبدأ بحرف (${cleanEn.first().uppercaseChar()}) • عدد الأحرف: ${cleanEn.length}",
                        explanationArabic = "الكتابة الصحيحة: $cleanEn — ${vocab.exampleEnglish}"
                    )
                )
            }

        // Part C: Live Pronunciation Checks
        chosen
            .filter { YemeniCurriculumCatalog.cleanSpellWord(it.english).length >= 3 }
            .take(2)
            .forEachIndexed { idx, vocab ->
                val cleanEn = YemeniCurriculumCatalog.cleanSpellWord(vocab.english)
                val visual = YemeniCurriculumCatalog.visualCueForVocab(vocab)
                exercises.add(
                    DuolingoExerciseItem(
                        id = "voc_spk_${unit.id}_$idx",
                        type = DuolingoQuestionType.SPEAK_CHECK,
                        promptArabic = "اختبار النطق الصوتي — انطق الكلمة التالية ($visual ${vocab.arabic}) بوضوح:",
                        promptEnglish = cleanEn,
                        correctAnswer = cleanEn,
                        phoneticHint = vocab.phonetic,
                        visualCueEmoji = visual,
                        explanationArabic = "${vocab.arabic} — ${vocab.exampleEnglish}"
                    )
                )
            }

        val scopeTitle = section?.titleArabic ?: unit.titleArabic
        return DuolingoLessonSession(
            lessonId = "vocab_mastery_${unit.id}",
            lessonTitleArabic = "تقييم المفردات والإملاء والنطق: $scopeTitle",
            exercises = exercises,
            xpReward = exercises.size * 12,
            semesterTerm = unit.semester.termNumber,
            unitNumber = unit.unitNumber
        )
    }

    fun generateForYemeniUnitReview(unit: YemeniUnit): DuolingoLessonSession {
        val exercises = mutableListOf<DuolingoExerciseItem>()

        // Interactive Unit Grammar Overview Concept Card
        exercises.add(
            DuolingoExerciseItem(
                id = "unit_${unit.unitNumber}_overview_concept",
                type = DuolingoQuestionType.CONCEPT_CARD,
                promptArabic = "ملخص قواعد الوحدة ${unit.unitNumber} قبل الاختبار الشامل:",
                promptEnglish = unit.titleEnglish,
                correctAnswer = "",
                explanationArabic = unit.grammarRulesArabic.joinToString("\n• ", prefix = "• "),
                examples = unit.sections.flatMap { it.englishLines }.take(4),
                tipArabic = unit.tutorIntroArabic
            )
        )

        // Sentence assembly across sections
        unit.sections.forEach { section ->
            section.englishLines.firstOrNull()?.let { (rawEn, ar) ->
                val clean = rawEn.substringBefore("|").substringBefore("•").trim()
                val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
                if (words.size in 3..8 && !clean.contains("->")) {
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

        // Vocab Translation + Spelling Recall
        val cleanVocabList = unit.vocabulary.distinctBy { YemeniCurriculumCatalog.cleanSpellWord(it.english).lowercase() }
        cleanVocabList.take(4).forEachIndexed { idx, vocab ->
            val cleanEn = YemeniCurriculumCatalog.cleanSpellWord(vocab.english)
            val wrongs = (unit.vocabulary.map { it.arabic } - vocab.arabic).shuffled().take(3)
            exercises.add(
                DuolingoExerciseItem(
                    id = "unit_${unit.unitNumber}_voc_$idx",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = "مفردات الوحدة ${unit.unitNumber} — اختر المعنى الصحيح:",
                    promptEnglish = cleanEn,
                    correctAnswer = vocab.arabic,
                    options = (wrongs + vocab.arabic).shuffled(),
                    phoneticHint = vocab.phonetic,
                    visualCueEmoji = YemeniCurriculumCatalog.visualCueForVocab(vocab),
                    explanationArabic = "${cleanEn} (${vocab.categoryArabic}) — ${vocab.exampleEnglish}"
                )
            )
        }

        cleanVocabList
            .filter { YemeniCurriculumCatalog.cleanSpellWord(it.english).matches(Regex("[A-Za-z][A-Za-z' -]{2,15}")) }
            .take(3)
            .forEachIndexed { idx, vocab ->
                val cleanEn = YemeniCurriculumCatalog.cleanSpellWord(vocab.english)
                exercises.add(
                    DuolingoExerciseItem(
                        id = "unit_${unit.unitNumber}_spell_$idx",
                        type = DuolingoQuestionType.SPELLING_WRITE,
                        promptArabic = "اختبار الإملاء للوحدة — اكتب الكلمة الإنجليزية:",
                        promptEnglish = vocab.arabic,
                        correctAnswer = cleanEn,
                        phoneticHint = vocab.phonetic,
                        visualCueEmoji = YemeniCurriculumCatalog.visualCueForVocab(vocab),
                        arabicTargetHint = "${vocab.arabic} (${vocab.categoryArabic})",
                        spellingHintText = "تبدأ بحرف (${cleanEn.first().uppercaseChar()}) • عدد الأحرف: ${cleanEn.length}",
                        explanationArabic = "الكتابة الصحيحة: $cleanEn (${vocab.exampleEnglish})"
                    )
                )
            }

        // Balanced sample across different sections in the unit's workbook drills
        val perSection = unit.sections.mapNotNull { sec ->
            unit.workbookExercises.firstOrNull { it.lessonId == sec.id }
        }
        (perSection + unit.workbookExercises).distinctBy { it.id }.take(6).forEach { wbEx ->
            exercises.add(mapWorkbookExerciseToDuolingo(wbEx))
        }

        return DuolingoLessonSession(
            lessonId = unit.id,
            lessonTitleArabic = "مراجعة شاملة: ${unit.titleArabic}",
            exercises = exercises,
            xpReward = exercises.size * 15,
            semesterTerm = unit.semester.termNumber,
            unitNumber = unit.unitNumber
        )
    }

    private fun mapWorkbookExerciseToDuolingo(wbEx: YemeniExercise): DuolingoExerciseItem {
        return when (wbEx.type) {
            YemeniExerciseType.MISSING_LETTERS -> DuolingoExerciseItem(
                id = "wb_${wbEx.id}",
                type = DuolingoQuestionType.SPELLING_WRITE,
                promptArabic = "إملاء كتاب النشاط: ${wbEx.promptArabic}",
                promptEnglish = wbEx.questionEnglish,
                correctAnswer = wbEx.correctAnswer,
                phoneticHint = wbEx.letterMask,
                arabicTargetHint = wbEx.questionEnglish,
                spellingHintText = wbEx.missingLettersHint.ifBlank { "القالب: ${wbEx.letterMask}" },
                visualCueEmoji = "📝",
                explanationArabic = wbEx.explanationArabic
            )
            YemeniExerciseType.COMPLETE_DIALOGUE -> {
                val dialogueText = wbEx.dialogueLines.joinToString("\n") { "${it.first}: ${it.second}" }
                DuolingoExerciseItem(
                    id = "wb_${wbEx.id}",
                    type = DuolingoQuestionType.TRANSLATE_SELECT,
                    promptArabic = wbEx.promptArabic,
                    promptEnglish = dialogueText.ifBlank { wbEx.questionEnglish },
                    correctAnswer = wbEx.correctAnswer,
                    options = wbEx.options,
                    explanationArabic = wbEx.explanationArabic,
                    skillCategory = DuolingoSkillCategory.GRAMMAR
                )
            }
            else -> DuolingoExerciseItem(
                id = "wb_${wbEx.id}",
                type = DuolingoQuestionType.TRANSLATE_SELECT,
                promptArabic = wbEx.promptArabic,
                promptEnglish = wbEx.questionEnglish,
                correctAnswer = wbEx.correctAnswer,
                options = wbEx.options,
                explanationArabic = wbEx.explanationArabic,
                skillCategory = if (wbEx.type == YemeniExerciseType.GRAMMAR_MCQ) {
                    DuolingoSkillCategory.GRAMMAR
                } else {
                    DuolingoSkillCategory.COMPREHENSION
                }
            )
        }
    }
}
