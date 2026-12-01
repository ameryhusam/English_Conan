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
     * Maps any 1-based PDF page from either Pupil's Book 1 (1..65) or Workbook 1 (1..98)
     * to Conan's private-tutor explanation, spoken examples, and unit context.
     */
    fun explainBookPage(bookType: YemeniBookType, pdfPageNumber: Int): YemeniPageGuide {
        val unit = findUnitForPdfPage(bookType, pdfPageNumber)
        if (bookType == YemeniBookType.PUPIL_BOOK) {
            if (pdfPageNumber <= 2) {
                return YemeniPageGuide(
                    bookType = bookType,
                    pdfPageNumber = pdfPageNumber,
                    unitNumber = 1,
                    pageTitleArabic = "غلاف ومقدمة كتاب الطالب — الصف السابع",
                    pageTitleEnglish = "English Course For Yemen - Pupil's Book 1",
                    tutorExplanationArabic = "هذه صفحة الغلاف والبيانات الرسمية لكتاب اللغة الإنجليزية للصف السابع في الجمهورية اليمنية (Pupil's Book 1). اضغط (التالي) للانتقال مباشرة إلى الوحدة الأولى والحروف الأبجدية!",
                    spokenExamples = listOf(
                        "Welcome to English Course for Yemen, Book One!",
                        "Let's start Unit One together!"
                    ),
                    keyWords = listOf("Course" to "منهج / مقرر", "Yemen" to "اليمن", "Pupil" to "تلميذ")
                )
            }
            val pageSummary = pupilBookPageNotes[pdfPageNumber]
            val section = unit.sections.firstOrNull()
            return YemeniPageGuide(
                bookType = bookType,
                pdfPageNumber = pdfPageNumber,
                unitNumber = unit.unitNumber,
                pageTitleArabic = pageSummary?.first ?: unit.titleArabic,
                pageTitleEnglish = "Unit ${unit.unitNumber} • PDF Page $pdfPageNumber",
                tutorExplanationArabic = pageSummary?.second
                    ?: "${unit.tutorIntroArabic}\n\nالقاعدة الأهم هنا: ${unit.grammarRulesArabic.firstOrNull().orEmpty()}",
                spokenExamples = section?.englishLines?.map { it.first }?.take(3)
                    ?: unit.vocabulary.take(3).map { it.exampleEnglish },
                keyWords = unit.vocabulary.take(5).map { it.english to it.arabic }
            )
        } else {
            if (pdfPageNumber <= 2) {
                return YemeniPageGuide(
                    bookType = bookType,
                    pdfPageNumber = pdfPageNumber,
                    unitNumber = 1,
                    pageTitleArabic = "غلاف ومقدمة كتاب النشاط (Workbook 1)",
                    pageTitleEnglish = "English Course For Yemen - Workbook 1",
                    tutorExplanationArabic = "هذا هو كتاب الأنشطة والتدريبات للصف السابع (Workbook 1). ستجد فيه تمارين الكتابة، الأرقام، الأصوات، والأزمنة لكل وحدة، بالإضافة لقائمة المفردات الشاملة في آخر الكتاب.",
                    spokenExamples = listOf("Let's practice with Workbook One!"),
                    keyWords = listOf("Workbook" to "كتاب النشاط", "Exercise" to "تمرين")
                )
            }
            if (pdfPageNumber >= 86) {
                return YemeniPageGuide(
                    bookType = bookType,
                    pdfPageNumber = pdfPageNumber,
                    unitNumber = 8,
                    pageTitleArabic = "قائمة مفردات الكتاب الأبجدية (Word List)",
                    pageTitleEnglish = "Alphabetical Word List (pp.84–94)",
                    tutorExplanationArabic = "هذه الصفحات الختامية من كتاب النشاط تحتوي على جميع كلمات الصف السابع مرتبة أبجدياً (A–Z) مع رقم الوحدة لكل كلمة. استمع لنطق أي كلمة أو احفظها في قاموسك الشخصي!",
                    spokenExamples = listOf(
                        "Check the alphabetical word list to review every unit.",
                        "Practice your pronunciation word by word!"
                    ),
                    keyWords = listOf("Word list" to "قائمة الكلمات", "Review" to "مراجعة", "Dictionary" to "قاموس")
                )
            }
            val wbRule = unit.grammarRulesArabic.joinToString("\n• ", prefix = "• ")
            return YemeniPageGuide(
                bookType = bookType,
                pdfPageNumber = pdfPageNumber,
                unitNumber = unit.unitNumber,
                pageTitleArabic = "تمارين ${unit.titleArabic} (كتاب النشاط)",
                pageTitleEnglish = "Workbook Unit ${unit.unitNumber} • PDF Page $pdfPageNumber",
                tutorExplanationArabic = "تشرح هذه الصفحة تدريبات ${unit.titleArabic}. تذكّر القواعد الذهبية قبل الحل:\n$wbRule",
                spokenExamples = unit.workbookExercises.take(2).map { it.questionEnglish } +
                    unit.vocabulary.take(2).map { it.english },
                keyWords = unit.vocabulary.take(5).map { it.english to it.arabic }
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
                    "في استوديو المحادثة يمكنك التحدث بالمايك أو الكتابة لتصحيح القواعد والنطق فوراً. جرب سؤال كونان عن وحدة محددة مثل (اشرح لي الوحدة 8) أو (الفرق بين a و an)."
                activeScreenRoute.contains("scanner") ->
                    "وجّه الكاميرا نحو كتابك أو ارفع صورة من المعرض، وسيقرأ كونان النص الإنجليزي ويشرح كل كلمة مع نطقها الصوتي."
                activeScreenRoute.contains("wordbook") ->
                    "هنا قاموسك الشخصي! اضغط (+) لإضافة أي مفردة جديدة أو مراجعة بطاقات الكلمات التي حفظتها من الدروس والعدسة."
                else ->
                    "مرحباً يا صديقي! أنا مساعدك الذكي كونان. اسألني عن أي وحدة في منهج الصف السابع (مثل: الوحدة 3، الماضي، الأوقات، a و an) أو جرّب قسم الصف السابع لتصفح الكتاب كاملاً!"
            }
        }
    }

    private val pupilBookPageNotes: Map<Int, Pair<String, String>> = mapOf(
        3 to Pair("الوحدة 1 — الحروف الإنجليزية (A–Z)", "تعرّف على أشكال الحروف الكبيرة والصغيرة ونطقها السليم."),
        4 to Pair("الوحدة 1 — الأرقام (1–10)", "تعلّم نطق وكتابة الأرقام من one إلى ten مع عدّ الصور في الصفحة."),
        5 to Pair("الوحدة 2 — التحيات (Anne & Tom)", "ابدأ يومك بعبارتي Hello و Good morning والوداع Goodbye / 'Bye."),
        6 to Pair("الوحدة 2 — ما هذا؟ (What's this?)", "اسأل عن وسائل النقل والأدوات: bus, car, plane, pencil, book, ruler, rubber, pen, desk, chair."),
        7 to Pair("الوحدة 2 — أغنية الألوان (Colours)", "تعلّم الألوان السبعة الأساسية: red, blue, yellow, green, brown, black, white وسؤال Is this white?."),
        8 to Pair("الوحدة 2 — الملكية (Has got / Have got)", "كيف تقول إن شخصاً يملك شيئاً: Tom has got a ball / They have got a boat."),
        9 to Pair("الوحدة 2 — أغنية أجزاء الجسم", "ردّد أجزاء الجسم: arms, legs, fingers, toes, eyes, ears, mouth, nose, knees."),
        10 to Pair("الوحدة 2 — أين هم؟ (in / on / under)", "حدد موقع المفرد بـ It's in/on/under والجمع بـ They are in/on/under."),
        11 to Pair("الوحدة 2 — ملخص قواعد الوحدة 2", "مراجعة أفعال الكون is/are وتركيب الملكية has got / have got."),
        12 to Pair("الوحدة 3 — أصوات العلة (Vowels)", "درس نطق مهم: الفرق بين الصوت القصير (cat, pin, red, dog, sun) والصوت الطويل (cake, nine)."),
        13 to Pair("الوحدة 3 — التعارف والبلدان", "قدّم اسمك وعمرك ومدينتك: Sana'a, Aden, Cairo, Amman, Baghdad."),
        14 to Pair("الوحدة 3 — عائلة فاطمة (Fatma's family)", "تعرّف على أسماء العائلة: father, mother, brother, sister وكم عدد الإخوة How many."),
        17 to Pair("الوحدة 3 — الاستطاعة (I can...)", "عبّر عمّا تستطيع فعله: swim, walk, hop, jump, ride a bike, climb, touch my toes."),
        22 to Pair("الوحدة 4 — أحب ولا أحب (الطعام)", "عبّر عن ذوقك في الفواكه والمأكولات: I like dates / I don't like eggs."),
        27 to Pair("الوحدة 4 — عبوات السوبرماركت", "اربط الطعام بوعائه: a cup of coffee, a glass of water, a bottle of Pepsi, a bag of rice."),
        31 to Pair("الوحدة 5 — أغنية الصباح وأيام الأسبوع", "أنشد This is the way وتعلم أيام الأسبوع السبعة من السبت للجمعة."),
        33 to Pair("الوحدة 5 — كم الساعة؟ (What's the time?)", "اقرأ الساعات الصحيحة من 1 إلى 12 باستخدام o'clock."),
        38 to Pair("الوحدة 6 — ماذا يفعلون الآن؟", "استخدم المضارع المستمر (is / are + -ing) لوصف المشهد الحالي."),
        42 to Pair("الوحدة 6 — الملابس (Clothes)", "أسماء الملابس وألوانها مع صيغ العرض المهذبة."),
        46 to Pair("الوحدة 7 — أثاث المنزل و There is / There are", "صف غرفتك ومنزلك بدقة: sofa, armchair, lamp, carpet, curtains."),
        47 to Pair("الوحدة 7 — مباني المدينة والأعداد الترتيبية", "تعرّف على mosque, bank, bakery, hospital, bookshop مع الطوابق 1st–5th."),
        55 to Pair("الوحدة 8 — الزمن الماضي (Yesterday)", "تحويل الأفعال للماضي المنتظم (-ed) والشاذ (went, came, saw, bought, had)."),
        60 to Pair("الوحدة 8 — في المطعم والاقتراحات (Let's...)", "اطلب وجبتك في المطعم واقترح أنشطة ممتعة على أصدقائك.")
    )
}
