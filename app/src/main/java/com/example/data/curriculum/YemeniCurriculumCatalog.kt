package com.example.data.curriculum

import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniPageGuide
import com.example.domain.model.YemeniUnit

object YemeniCurriculumCatalog {
    val units: List<YemeniUnit> = YemeniCurriculumUnits1To4.units + YemeniCurriculumUnits5To8.units

    fun getUnit(unitNumber: Int): YemeniUnit {
        return units.firstOrNull { it.unitNumber == unitNumber } ?: units.first()
    }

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
