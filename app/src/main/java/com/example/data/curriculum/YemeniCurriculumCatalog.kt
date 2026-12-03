package com.example.data.curriculum

import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniPageGuide
import com.example.domain.model.YemeniSemester
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem

object YemeniCurriculumCatalog {
    val firstSemesterUnits: List<YemeniUnit> = YemeniCurriculumUnits1To4.units
    val secondSemesterUnits: List<YemeniUnit> = YemeniCurriculumUnits5To8.units
    val units: List<YemeniUnit> = firstSemesterUnits + secondSemesterUnits

    fun unitsForSemester(semester: YemeniSemester): List<YemeniUnit> {
        return when (semester) {
            YemeniSemester.FIRST -> firstSemesterUnits
            YemeniSemester.SECOND -> secondSemesterUnits
        }
    }

    fun getUnit(unitNumber: Int): YemeniUnit {
        return units.firstOrNull { it.unitNumber == unitNumber } ?: units.first()
    }

    fun allOrderedSectionIds(semester: YemeniSemester): List<String> {
        return unitsForSemester(semester).flatMap { unit -> unit.sections.map { it.id } }
    }

    /**
     * Returns only the vocabulary items belonging to a specific lesson section
     * so lessons never mix words from other lessons in the same unit.
     */
    fun vocabularyForSection(unit: YemeniUnit, section: YemeniLessonSection): List<YemeniVocabItem> {
        val explicit = unit.vocabulary.filter { it.lessonId == section.id }
        if (explicit.isNotEmpty()) return explicit

        val sectionCategories = sectionCategoryMapping[section.id].orEmpty()
        val combinedSectionText = buildString {
            append(section.titleEnglish).append(' ')
            append(section.explanationArabic).append(' ')
            section.englishLines.forEach { append(it.first).append(' ') }
        }.lowercase()

        val matched = unit.vocabulary.filter { vocab ->
            val primaryEn = cleanSpellWord(vocab.english).lowercase()
            val catMatch = sectionCategories.isNotEmpty() && vocab.categoryArabic in sectionCategories
            val textMatch = primaryEn.length >= 3 && combinedSectionText.contains(primaryEn)
            catMatch || textMatch
        }

        return matched.ifEmpty {
            val sectionIndex = unit.sections.indexOfFirst { it.id == section.id }.coerceAtLeast(0)
            val totalSections = unit.sections.size.coerceAtLeast(1)
            val chunkSize = (unit.vocabulary.size / totalSections).coerceAtLeast(3)
            val from = (sectionIndex * chunkSize).coerceAtMost((unit.vocabulary.size - 1).coerceAtLeast(0))
            val to = (from + chunkSize).coerceAtMost(unit.vocabulary.size)
            unit.vocabulary.subList(from, to)
        }
    }

    fun cleanSpellWord(rawEnglish: String): String {
        return rawEnglish
            .substringBefore("/")
            .substringBefore("(")
            .substringBefore("..")
            .replace("'", "'")
            .trim()
    }

    fun visualCueForVocab(vocab: YemeniVocabItem): String {
        val en = vocab.english.lowercase()
        val cat = vocab.categoryArabic
        return when {
            en.contains("apple") -> "🍎"
            en.contains("banana") -> "🍌"
            en.contains("orange") -> "🍊"
            en.contains("date") -> "🌴"
            en.contains("egg") -> "🥚"
            en.contains("bread") -> "🍞"
            en.contains("cheese") -> "🧀"
            en.contains("rice") -> "🍚"
            en.contains("chicken") -> "🍗"
            en.contains("meat") || en.contains("lamb") -> "🥩"
            en.contains("coffee") -> "☕"
            en.contains("tea") -> "🍵"
            en.contains("juice") -> "🧃"
            en.contains("milk") -> "🥛"
            en.contains("water") -> "💧"
            en.contains("pepsi") || en.contains("bottle") -> "🍾"
            en.contains("cake") -> "🍰"
            en.contains("burger") -> "🍔"
            en.contains("sandwich") -> "🥪"
            en.contains("bus") -> "🚌"
            en.contains("car") -> "🚗"
            en.contains("plane") -> "✈️"
            en.contains("boat") -> "⛵"
            en.contains("bicycle") || en.contains("bike") -> "🚲"
            en.contains("pen") -> "🖊️"
            en.contains("pencil") -> "✏️"
            en.contains("book") -> "📘"
            en.contains("ruler") -> "📏"
            en.contains("bag") -> "🎒"
            en.contains("chair") -> "🪑"
            en.contains("door") -> "🚪"
            en.contains("window") -> "🪟"
            en.contains("house") || en.contains("home") -> "🏠"
            en.contains("camera") -> "📷"
            en.contains("radio") -> "📻"
            en.contains("ball") || en.contains("football") -> "⚽"
            en.contains("red") -> "🟥"
            en.contains("blue") -> "🟦"
            en.contains("yellow") -> "🟨"
            en.contains("green") -> "🟩"
            en.contains("brown") -> "🟫"
            en.contains("black") -> "⬛"
            en.contains("white") -> "⬜"
            en.contains("eye") -> "👁️"
            en.contains("ear") -> "👂"
            en.contains("mouth") -> "👄"
            en.contains("nose") -> "👃"
            en.contains("hand") -> "✋"
            en.contains("foot") || en.contains("feet") -> "🦶"
            en.contains("camel") -> "🐪"
            en.contains("cat") -> "🐱"
            en.contains("fish") -> "🐟"
            en.contains("bird") -> "🐦"
            en.contains("swim") -> "🏊"
            en.contains("run") -> "🏃"
            en.contains("sing") -> "🎤"
            en.contains("time") || en.contains("o'clock") -> "🕒"
            en.contains("dress") -> "👗"
            en.contains("shirt") || en.contains("blouse") -> "👕"
            en.contains("trousers") -> "👖"
            en.contains("shoes") -> "👞"
            en.contains("socks") -> "🧦"
            en.contains("lamp") -> "💡"
            en.contains("sofa") || en.contains("armchair") -> "🛋️"
            en.contains("mosque") -> "🕌"
            en.contains("hospital") -> "🏥"
            en.contains("restaurant") -> "🍽️"
            en.contains("telephone") -> "☎️"
            cat.contains("أرقام") -> "🔢"
            cat.contains("العائلة") -> "👨‍👩‍👧‍👦"
            cat.contains("أيام") -> "📅"
            cat.contains("ألوان") -> "🎨"
            cat.contains("بلدان") -> "🌍"
            else -> "📖"
        }
    }

    private val sectionCategoryMapping: Map<String, Set<String>> = mapOf(
        "u1_s1" to setOf("أساسيات", "الحروف"),
        "u1_s2" to setOf("أرقام"),
        "u2_s1" to setOf("تحيات", "أساسيات"),
        "u2_s2" to setOf("مواصلات", "أدوات مدرسية"),
        "u2_s3" to setOf("ألوان"),
        "u2_s4" to setOf("أشخاص", "أشياء"),
        "u2_s5" to setOf("أجزاء الجسم"),
        "u2_s6" to setOf("أثاث الصف", "أماكن"),
        "u3_s1" to setOf("مفردات الدرس"),
        "u3_s2" to setOf("بلدان ومدن", "التعارف", "أسئلة"),
        "u3_s3" to setOf("العائلة", "ضمائر", "الأشخاص"),
        "u3_s4" to setOf("أفعال", "حيوانات", "صفات", "كلمات ربط"),
        "u4_s1" to setOf("فواكه"),
        "u4_s2" to setOf("لحوم", "مشروبات", "أفعال", "صفات"),
        "u4_s3" to setOf("عبوات", "أماكن", "عبارات المتجر"),
        "u5_s1" to setOf("أيام الأسبوع", "أجزاء ونظافة"),
        "u5_s2" to setOf("الوقت", "أرقام"),
        "u5_s3" to setOf("روتين يومي", "أفعال", "أماكن"),
        "u5_s4" to setOf("أنشطة", "مدرسة", "الجمع الشاذ"),
        "u6_s1" to setOf("أفعال مستمرة"),
        "u6_s2" to setOf("أماكن"),
        "u6_s3" to setOf("ملابس", "صفات", "هوايات"),
        "u6_s4" to setOf("قصة الدرس", "عبارات"),
        "u7_s1" to setOf("أثاث", "أجهزة"),
        "u7_s2" to setOf("مباني المدينة", "الأعداد الترتيبية"),
        "u7_s3" to setOf("غرف المنزل", "قصة الدرس"),
        "u7_s4" to setOf("مواقع"),
        "u8_s1" to setOf("أفعال منتظمة", "زمن الحاضر", "أوقات"),
        "u8_s2" to setOf("أفعال شاذة", "زمن الماضي"),
        "u8_s3" to setOf("المطعم", "صفات", "اقتراحات"),
        "u8_s4" to setOf("أماكن وطعام")
    )

    /**
     * Maps every 1-based PDF page from either Pupil's Book 1 (1..65) or Workbook 1 (1..98)
     * to Conan's page-specific private-tutor explanation, spoken examples, and key words.
     */
    fun explainBookPage(bookType: YemeniBookType, pdfPageNumber: Int): YemeniPageGuide {
        val unit = findUnitForPdfPage(bookType, pdfPageNumber)
        if (bookType == YemeniBookType.PUPIL_BOOK) {
            val safePage = pdfPageNumber.coerceIn(1, 65)
            val isFrontMatter = safePage <= 3
            val note = YemeniPupilBookPageGuides.pages[safePage]
            val resolvedUnitNum = if (isFrontMatter) 0 else unit.unitNumber
            val unitExamples = if (isFrontMatter) {
                emptyList()
            } else {
                unit.sections.firstOrNull()?.englishLines?.map { it.first }?.take(3)
                    ?: unit.vocabulary.take(3).map { it.exampleEnglish }
            }
            val unitWords = if (isFrontMatter) {
                emptyList()
            } else {
                unit.vocabulary.take(4).map { it.english to it.arabic }
            }
            val titleEn = if (isFrontMatter) {
                "Pupil's Book • Contents & Cover • PDF Page $safePage"
            } else {
                "Pupil's Book • Unit $resolvedUnitNum • PDF Page $safePage"
            }
            return YemeniPageGuide(
                bookType = bookType,
                pdfPageNumber = safePage,
                unitNumber = resolvedUnitNum,
                pageTitleArabic = note?.titleArabic ?: unit.titleArabic,
                pageTitleEnglish = titleEn,
                tutorExplanationArabic = note?.explanationArabic
                    ?: "${unit.tutorIntroArabic}\n\nالقاعدة الأهم هنا: ${unit.grammarRulesArabic.firstOrNull().orEmpty()}",
                spokenExamples = note?.spokenExamples?.takeIf { it.isNotEmpty() } ?: unitExamples,
                keyWords = note?.keyWords?.takeIf { it.isNotEmpty() } ?: unitWords,
                lessonId = if (isFrontMatter) null else note?.lessonId ?: unit.sections.firstOrNull()?.id
            )
        } else {
            val safePage = pdfPageNumber.coerceIn(1, 98)
            val isFrontMatter = safePage <= 2
            val note = YemeniWorkbookPageGuides.noteForPage(safePage, unit)
            val resolvedUnitNum = when {
                isFrontMatter -> 0
                safePage >= 86 -> 8
                else -> unit.unitNumber
            }
            val unitExamples = if (isFrontMatter) emptyList() else unit.workbookExercises.take(2).map { it.questionEnglish }
            val unitWords = if (isFrontMatter) emptyList() else unit.vocabulary.take(4).map { it.english to it.arabic }
            val titleEn = when {
                isFrontMatter -> "Workbook • Cover & Handwriting Guide • PDF Page $safePage"
                safePage >= 86 -> "Workbook • Alphabetical Word List • PDF Page $safePage"
                else -> "Workbook • Unit $resolvedUnitNum • PDF Page $safePage"
            }
            return YemeniPageGuide(
                bookType = bookType,
                pdfPageNumber = safePage,
                unitNumber = resolvedUnitNum,
                pageTitleArabic = note.titleArabic,
                pageTitleEnglish = titleEn,
                tutorExplanationArabic = note.explanationArabic,
                spokenExamples = note.spokenExamples.takeIf { it.isNotEmpty() } ?: unitExamples,
                keyWords = note.keyWords.takeIf { it.isNotEmpty() } ?: unitWords,
                lessonId = if (isFrontMatter || safePage >= 86) null else note.lessonId ?: unit.sections.firstOrNull()?.id
            )
        }
    }

    fun findUnitForPdfPage(bookType: YemeniBookType, pdfPageNumber: Int): YemeniUnit {
        val matching = units.lastOrNull { unit ->
            val start = if (bookType == YemeniBookType.PUPIL_BOOK) unit.pupilStartPdfPage else unit.workbookStartPdfPage
            pdfPageNumber >= start
        }
        return matching ?: units.first()
    }

    fun findSectionForPage(guide: YemeniPageGuide): com.example.domain.model.YemeniLessonSection? {
        if (guide.unitNumber <= 0) return null
        val unit = getUnit(guide.unitNumber)
        return guide.lessonId?.let { id -> unit.sections.firstOrNull { it.id == id } }
            ?: unit.sections.firstOrNull()
    }

    fun answerStudentQuestion(query: String, activeScreenRoute: String): String {
        val q = query.trim().lowercase()
        return when {
            q.contains("ماضي") || q.contains("past") || q.contains("did") || q.contains("was") || q.contains("were") || q.contains("وحدة 8") || q.contains("unit 8") ->
                "في الوحدة 8 (ص 53–62): الماضي البسيط يتكون من إضافة (-ed) للأفعال المنتظمة مثل played/visited، أو تصريف شاذ مثل go->went و buy->bought. وللسؤال والنفي نستخدم (Did / didn't) مع إعادة الفعل للمصدر!"
            q.contains("مضارع مستمر") || q.contains("ing") || q.contains("ملابس") || q.contains("clothes") || q.contains("وحدة 6") || q.contains("unit 6") ->
                "في الوحدة 6 (ص 36–43): المضارع المستمر يصف ما يحدث الآن بتركيب (am/is/are + V-ing). انتبه: نحذف e في النهاية (have->having) ونضاعف الحرف الأخير في (sit->sitting)."
            q.contains("ساعة") || q.contains("وقت") || q.contains("روتين") || q.contains("أيام") || q.contains("time") || q.contains("وحدة 5") || q.contains("unit 5") ->
                "في الوحدة 5 (ص 29–35): للسؤال عن الوقت نقول (What's the time, please? It's six o'clock). ومع الغائب المفرد (Ali/Fatma) نضيف s/es للفعل: Ali gets up and goes to school."
            q.contains("طعام") || q.contains("شراب") || q.contains("عبوة") || q.contains("food") || q.contains("a ") || q.contains("an ") || q.contains("وحدة 4") || q.contains("unit 4") ->
                "في الوحدة 4 (ص 20–28): نضع (an) قبل الأصوات المتحركة (an apple, an egg) و(a) قبل الساكن (a date). أما السوائل والأطعمة غير المعدودة فنستخدم معها (some) أو عبوة مثل (a cup of coffee / a bag of rice)."
            q.contains("عائلة") || q.contains("can") || q.contains("صوت") || q.contains("vowel") || q.contains("وحدة 3") || q.contains("unit 3") ->
                "في الوحدة 3 (ص 10–19): وجود حرف (e) في نهاية الكلمة يمد حرف العلة مثل (cat -> cake) و (pin -> nine). وللاستطاعة نستخدم (I can swim / Can you climb?)."
            q.contains("لون") || q.contains("الوان") || q.contains("has got") || q.contains("have got") || q.contains("وحدة 2") || q.contains("unit 2") ->
                "في الوحدة 2 (ص 3–9): للملكية نستخدم (has got) مع He/She/It و (have got) مع I/You/They. وللمكان نستخدم (in داخل، on على، under تحت)."
            q.contains("منزل") || q.contains("مباني") || q.contains("there is") || q.contains("وحدة 7") || q.contains("unit 7") ->
                "في الوحدة 7 (ص 44–52): نستخدم (There is) للمفرد و(There are) للجمع. والأعداد الترتيبية هي: 1st first، 2nd second، 3rd third، 4th fourth."
            q.contains("نطق") || q.contains("pronun") || q.contains("صوت") ->
                "لتحسين نطقك في أي كلمة: اضغط زر (نطق بطيء) أولاً، ركز على صوت th بإخراج طرف اللسان، وميّز بين P مع دفعة هواء و B العادية، ثم اضغط الميكروفون ليقيّم كونان كل كلمة ويشير باللون الأخضر أو الكهرماني!"
            q.contains("كاميرا") || q.contains("ocr") || q.contains("صور") ->
                "افتح تبويب (عدسة الكلمات) لالتقاط صورة أي صفحة أو جسم أو رفع صورة من الاستوديو، وسيستخرج كونان الكلمات ويترجمها للعربية ويحفظها في قاموسك!"
            else -> when {
                activeScreenRoute.contains("yemen") ->
                    "أنت الآن في قسم المدرس الخصوصي للصف السابع (المنهج اليمني). يمكنك اختيار أي وحدة (1–8)، أو فتح (تصفح الكتاب الرسمي) لقراءة صفحات كتاب الطالب وكتاب النشاط مع شرح كونان الفوري!"
                activeScreenRoute.contains("speak") ->
                    "في استوديو المحادثة يمكنك التحدث بالمايك أو تسجيل صوتك لتحليل النبرة والنطق أو الكتابة لتصحيح القواعد فوراً. جرب سؤال كونان عن أي قاعدة أو درس!"
                activeScreenRoute.contains("scanner") ->
                    "وجّه الكاميرا نحو كتابك أو ارفع صورة من المعرض، وسيقرأ كونان النص الإنجليزي ويشرح كل كلمة مع نطقها الصوتي."
                activeScreenRoute.contains("wordbook") ->
                    "هنا قاموسك الشخصي! اضغط (+) لإضافة أي مفردة جديدة أو مراجعة بطاقات الكلمات التي حفظتها من الدروس والعدسة."
                else ->
                    "مرحباً يا صديقي! أنا مساعدك الذكي كونان. اسألني أي سؤال في اللغة الإنجليزية أو منهج الصف السابع، أو اضغط زر المايك للتحدث معي!"
            }
        }
    }
}
