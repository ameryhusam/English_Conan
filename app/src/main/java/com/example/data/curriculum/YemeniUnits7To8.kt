package com.example.data.curriculum

import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniExerciseType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem

object YemeniUnits7To8 {

    private fun v(en: String, ar: String, ph: String, exEn: String, exAr: String, cat: String) =
        YemeniVocabItem(en, ar, ph, exEn, exAr, cat)

    val units: List<YemeniUnit> = listOf(
        YemeniUnit(
            unitNumber = 7,
            id = "yemen7_u7",
            titleEnglish = "Unit 7: House, Furniture, Buildings, Ordinals & Street",
            titleArabic = "الوحدة 7: المنزل، الأثاث، المباني، الأعداد الترتيبية، والشارع",
            pupilBookPageRange = "ص 44–52",
            pupilStartPdfPage = 46,
            workbookPageRange = "ص 58–73",
            workbookStartPdfPage = 60,
            tutorIntroArabic = "الوحدة السابعة تشمل جميع دروس الطالب (ص 44–52) والنشاط (ص 58–73): أثاث الغرفة، مباني المدينة والأعداد الترتيبية (1st–7th)، وصف غرفة جاك بـ (There is/are)، غرف البيت وأغنية بيتي، قصة الهاتف يرن، وصف الشارع وحوار الشراء، مع كامل مفردات الوحدة 7 (WB ص 89)!",
            grammarRulesArabic = listOf(
                "لوصف وجود مفرد: There is a lamp. — وللجمع: There are two cushions. (والسؤال: Is there...? / Are there...?).",
                "الأعداد الترتيبية (WB ص 61): ground floor (الأرضي)، 1st first، 2nd second، 3rd third، 4th fourth، 5th fifth، 6th sixth، 7th seventh.",
                "حروف تحديد موقع المباني: in front of (أمام)، behind (خلف)، next to (بجانب)، between (بين)، over there (هناك).",
                "السؤال عن مكان الشراء: Where can I buy bread? — At the bakery next to the bank."
            ),
            vocabulary = listOf(
                v("Armchair", "كرسي بمسندين", "/ˈɑːrmtʃeər/", "There is an armchair in the room.", "يوجد كرسي مريح في الغرفة.", "أثاث"),
                v("Sofa", "أريكة / كنبة", "/ˈsoʊfə/", "Two cushions on the sofa.", "وسادتان على الأريكة.", "أثاث"),
                v("Cushion", "وسادة", "/ˈkʊʃən/", "A soft red cushion.", "وسادة حمراء ناعمة.", "أثاث"),
                v("Lamp", "مصباح", "/læmp/", "The lamp is on the table.", "المصباح على الطاولة.", "أثاث"),
                v("Carpet", "سجادة", "/ˈkɑːrpɪt/", "A beautiful carpet on the floor.", "سجادة جميلة على الأرضية.", "أثاث"),
                v("Curtains", "ستائر", "/ˈkɜːrtənz/", "Blue curtains on the window.", "ستائر زرقاء على النافذة.", "أثاث"),
                v("Picture / Shelf", "صورة / رف", "/ˈpɪktʃər/ /ʃelf/", "Books on the shelf.", "كتب على الرف.", "أثاث"),
                v("Stereo", "مسجل صوت", "/ˈsterioʊ/", "Listen to the stereo.", "استمع للمسجل.", "أجهزة"),
                v("Bedroom", "غرفة النوم", "/ˈbedruːm/", "My bed is in the bedroom.", "سريري في غرفة النوم.", "غرف المنزل"),
                v("Living room", "غرفة المعيشة", "/ˈlɪvɪŋ ruːm/", "We watch TV in the living room.", "نشاهد التلفاز في غرفة المعيشة.", "غرف المنزل"),
                v("Kitchen", "مطبخ", "/ˈkɪtʃɪn/", "Mum is in the kitchen.", "أمي في المطبخ.", "غرف المنزل"),
                v("Hall / Stairs", "صالة / درج", "/hɔːl/ /steərz/", "Run up the stairs.", "اصعد الدرج.", "غرف المنزل"),
                v("Block of flats", "عمارة سكنية", "/flæt/", "We live in a flat on the second floor.", "نسكن في شقة بالطابق الثاني.", "مباني المدينة"),
                v("Mosque", "مسجد", "/mɒsk/", "Pray at the mosque.", "صلِّ في المسجد.", "مباني المدينة"),
                v("Bakery", "مخبز", "/ˈbeɪkəri/", "Buy bread at the bakery.", "اشترِ الخبز من المخبز.", "مباني المدينة"),
                v("Bank", "بنك / مصرف", "/bæŋk/", "The bank is next to the post office.", "البنك بجانب مكتب البريد.", "مباني المدينة"),
                v("Post office", "مكتب البريد", "/ˈpoʊst ɒfɪs/", "Post a letter at the post office.", "أرسل رسالة من البريد.", "مباني المدينة"),
                v("Hospital", "مستشفى", "/ˈhɒspɪtəl/", "The hospital is behind the mosque.", "المستشفى خلف المسجد.", "مباني المدينة"),
                v("Police station", "مركز الشرطة", "/pəˈliːs/", "The police station is in this street.", "مركز الشرطة في هذا الشارع.", "مباني المدينة"),
                v("Bookshop", "مكتبة بيع كتب", "/ˈbʊkʃɒp/", "Buy books at the bookshop.", "اشترِ كتباً من المكتبة.", "مباني المدينة"),
                v("Restaurant", "مطعم", "/ˈrestərɒnt/", "A nice restaurant over there.", "مطعم جميل هناك.", "مباني المدينة"),
                v("Ground floor", "الطابق الأرضي", "/ɡraʊnd flɔːr/", "The bookshop is on the ground floor.", "المكتبة في الطابق الأرضي.", "الأعداد الترتيبية"),
                v("First (1st) .. Seventh (7th)", "الأول .. السابع", "/fɜːrst/", "First, second, third, fourth, fifth, sixth, seventh.", "الأول، الثاني، الثالث، الرابع، الخامس، السادس، السابع.", "الأعداد الترتيبية"),
                v("In front of / Behind", "أمام / خلف", "/bɪˈhaɪnd/", "The car is in front of the bank.", "السيارة أمام البنك.", "مواقع"),
                v("Next to", "بجانب", "/nekst tuː/", "Next to the supermarket.", "بجانب السوبرماركت.", "مواقع"),
                v("Telephone / Ringing", "هاتف / يرن", "/ˈtelɪfoʊn/", "Answer the telephone, Sameera!", "ردّي على الهاتف يا سميرة!", "قصة الدرس")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u7_s1",
                    titleArabic = "الدرس 1: الأثاث وغرفة جاك (There is / There are)",
                    titleEnglish = "7.1 Furniture & Jack's Room",
                    pageLabel = "Pupil's Book pp.44, 46 • Workbook pp.58–60",
                    explanationArabic = "تعلم أسماء أثاث الغرفة ووصف ما يوجد بداخلها باستخدام There is للمفرد و There are للجمع.",
                    englishLines = listOf(
                        "There is an armchair, a sofa, a lamp and a carpet." to "يوجد كرسي مريح وأريكة ومصباح وسجادة.",
                        "There are two cushions and three pictures on the wall." to "توجد وسادتان وثلاث صور على الحائط.",
                        "Is there a shelf? Yes, there is. — Are there curtains? Yes, there are." to "هل يوجد رف؟ نعم. — هل توجد ستائر؟ نعم."
                    ),
                    conanTipArabic = "في (curtains ستائر) و(cushions وسائد) تدرب على نطقها وسماعها بوضوح!"
                ),
                YemeniLessonSection(
                    id = "u7_s2",
                    titleArabic = "الدرس 2: مباني المدينة والأعداد الترتيبية (1st–7th)",
                    titleEnglish = "7.2 Town Buildings & Ordinal Numbers",
                    pageLabel = "Pupil's Book pp.45, 47 • Workbook pp.61–63",
                    explanationArabic = "التعرف على مباني المدينة وتحديد الطوابق من الأرضي حتى السابع بالأعداد الترتيبية.",
                    englishLines = listOf(
                        "ground floor -> 1st first, 2nd second, 3rd third, 4th fourth, 5th fifth, 6th sixth, 7th seventh." to "الطابق الأرضي ثم الطوابق من الأول للسابع",
                        "Ali lives in a block of flats on the third floor." to "يسكن علي في عمارة سكنية بالطابق الثالث.",
                        "mosque, bank, bakery, post office, hospital, bookshop, police station." to "المباني الرئيسية في المدينة"
                    ),
                    conanTipArabic = "انتبه لإملاء fifth (تحولت five إلى fif + th) بدون حرف v!"
                ),
                YemeniLessonSection(
                    id = "u7_s3",
                    titleArabic = "الدرس 3: غرف المنزل، أغنية بيتي، وقصة الهاتف يرن",
                    titleEnglish = "7.3 Rooms of the House, Song & Telephone Story",
                    pageLabel = "Pupil's Book pp.48–49 • Workbook pp.64–67",
                    explanationArabic = "تسمية غرف المنزل (bedroom, living room, kitchen, hall, bathroom) وقصة سميرة والهاتف.",
                    englishLines = listOf(
                        "Run up the stairs, open the door, welcome to my house!" to "اصعد الدرج، افتح الباب، أهلاً بك في بيتي!",
                        "The telephone is ringing! Sameera, can you answer it?" to "الهاتف يرن! يا سميرة هل يمكنك الرد؟",
                        "Hello, Mr Saleh speaking. Can I speak to Tim?" to "مرحباً، السيد صالح يتحدث. هل أستطيع التحدث مع تيم؟"
                    ),
                    conanTipArabic = "عبارة مهذبة في الهاتف: Can I speak to..., please? — Wait a minute, please."
                ),
                YemeniLessonSection(
                    id = "u7_s4",
                    titleArabic = "الدرس 4: في الشارع والاتجاهات وحوار الشراء",
                    titleEnglish = "7.4 Describing the Street & Buying Things",
                    pageLabel = "Pupil's Book pp.50–52 • Workbook pp.68–73",
                    explanationArabic = "تحديد موقع أي محل باستخدام in front of / behind / next to / over there، وأصوات (oo/ou/ow).",
                    englishLines = listOf(
                        "Where can I buy orange juice? At the supermarket next to the bakery." to "أين يمكنني شراء عصير البرتقال؟ من السوبرماركت بجانب المخبز.",
                        "The post office is in front of the hospital and behind the bank." to "مكتب البريد أمام المستشفى وخلف البنك.",
                        "Look at WB sounds: book / room / house / town / down." to "أصوات كتاب النشاط: oo القصيرة والطويلة و ou/ow"
                    ),
                    conanTipArabic = "تذكّر الفرق بين (oo) في bookshop و(ou) في house و(ow) في town!"
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u7_ex1",
                    lessonId = "u7_s1",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الفعل الصحيح لوصف الجمع في الغرفة:",
                    questionEnglish = "There ____ three armchairs in the living room.",
                    options = listOf("is", "are", "am", "has"),
                    correctAnswer = "are",
                    explanationArabic = "الاسم three armchairs جمع، فنستخدم There are."
                ),
                YemeniExercise(
                    id = "u7_ex2",
                    lessonId = "u7_s2",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الكتابة الصحيحة للعدد الترتيبي (5th) — WB ص 61:",
                    questionEnglish = "Which is the correct spelling of 5th?",
                    options = listOf("fiveth", "fith", "fifth", "fifty"),
                    correctAnswer = "fifth",
                    explanationArabic = "العدد الترتيبي الخامس يُكتب fifth وليس fiveth."
                ),
                YemeniExercise(
                    id = "u7_ex3",
                    lessonId = "u7_s4",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر حرف المكان الصحيح للوصف (أمام المسجد):",
                    questionEnglish = "The car is ____ the mosque.",
                    options = listOf("behind", "in front of", "under", "on"),
                    correctAnswer = "in front of",
                    explanationArabic = "in front of = أمام، بينما behind = خلف."
                ),
                YemeniExercise(
                    id = "u7_ex4",
                    lessonId = "u7_s3",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحرفين الناقصين لكلمة (مطبخ) من تمرين WB ص 64:",
                    questionEnglish = "Complete the missing letters (ch/sh) for (مطبخ):",
                    letterMask = "k i t _ _ e n",
                    missingLettersHint = "الحرفان الناقصان: c, h",
                    options = listOf("kitchen", "kishen", "kiten", "kitchin"),
                    correctAnswer = "kitchen",
                    explanationArabic = "تُكتب kitchen بحرفي ch في الوسط."
                ),
                YemeniExercise(
                    id = "u7_ex5",
                    lessonId = "u7_s1",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحرفين الناقصين لكلمة (وسادة) من WB ص 64:",
                    questionEnglish = "Complete the missing letters for (وسادة):",
                    letterMask = "c u _ _ i o n",
                    missingLettersHint = "الحرفان الناقصان: s, h",
                    options = listOf("cushion", "cuchion", "cusion", "cushin"),
                    correctAnswer = "cushion",
                    explanationArabic = "كلمة cushion تحوي صوت sh."
                ),
                YemeniExercise(
                    id = "u7_ex6",
                    lessonId = "u7_s4",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحرفين الناقصين لكلمة (شارع) من تمرين WB ص 68:",
                    questionEnglish = "Complete (str-) in (شارع):",
                    letterMask = "_ _ _ e e t",
                    missingLettersHint = "الأحرف الناقصة: s, t, r",
                    options = listOf("street", "steet", "sreet", "streat"),
                    correctAnswer = "street",
                    explanationArabic = "تبدأ كلمة street بالأحرف الثلاثة str."
                ),
                YemeniExercise(
                    id = "u7_ex7",
                    lessonId = "u7_s4",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة السؤال عن المكان في الشارع (PB ص 51 / WB ص 71):",
                    questionEnglish = "Complete Saleh's helpful answer:",
                    dialogueLines = listOf(
                        "Tim" to "Excuse me, where can I buy fresh bread?",
                        "Saleh" to "____"
                    ),
                    options = listOf(
                        "At the bakery next to the bank.",
                        "He is watching television.",
                        "Yes, there are two lamps.",
                        "I went yesterday."
                    ),
                    correctAnswer = "At the bakery next to the bank.",
                    explanationArabic = "نشتري الخبز من المخبز (bakery) ونحدد مكانه بـ next to."
                ),
                YemeniExercise(
                    id = "u7_ex8",
                    lessonId = "u7_s3",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل مكالمة الهاتف (PB ص 49 / WB ص 69):",
                    questionEnglish = "Complete the phone conversation:",
                    dialogueLines = listOf(
                        "Sameera" to "Hello, 54321?",
                        "Tim" to "____"
                    ),
                    options = listOf(
                        "Hello, can I speak to Fatma, please?",
                        "There is a carpet on the floor.",
                        "Two cartons of milk.",
                        "Goodbye tomorrow."
                    ),
                    correctAnswer = "Hello, can I speak to Fatma, please?",
                    explanationArabic = "عند الرد على الهاتف نطلب التحدث للشخص بعبارة Can I speak to..., please?."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 8,
            id = "yemen7_u8",
            titleEnglish = "Unit 8: Past Simple, Restaurants & Suggestions (Let's)",
            titleArabic = "الوحدة 8: الزمن الماضي، المطعم، والاقتراحات",
            pupilBookPageRange = "ص 53–62",
            pupilStartPdfPage = 55,
            workbookPageRange = "ص 74–94",
            workbookStartPdfPage = 76,
            tutorIntroArabic = "الوحدة الثامنة تختم منهج الصف السابع بالكامل (ص 53–62): الأفعال في الحاضر والماضي المنتظم (-ed) والشاذ، ماذا فعلوا أمس والجمعة الماضية؟ السؤال بـ Where were you / Did you...؟ حوار المطعم، الاقتراح بـ Let's، أغنية في طريقي للمدرسة، وقصة توم وآن وبيل، مع كامل مفردات الوحدة 8 (WB ص 90)!",
            grammarRulesArabic = listOf(
                "الماضي المنتظم: نضيف -ed (played, visited, helped, walked, worked, prayed, talked, listened, phoned, lived) أو نضاعف الحرف (hop -> hopped).",
                "الماضي الشاذ (جدول WB ص 78): go->went, come->came, see->saw, buy->bought, have/has->had, do->did, drive->drove, hear->heard, run->ran, give->gave, read->read (/red/).",
                "فعل الكون في الماضي: am/is -> was ، و are -> were (Where were you yesterday? I was at the farm).",
                "السؤال والنفي في الماضي: Did you go? — Yes, I did / No, I didn't (بعد Did يعود الفعل للمصدر!). والاقتراح: Let's + مصدر."
            ),
            vocabulary = listOf(
                v("Yesterday", "أمس", "/ˈjestərdeɪ/", "Where were you yesterday?", "أين كنتَ أمس؟", "زمن الماضي"),
                v("Last Monday / Friday", "الاثنين / الجمعة الماضية", "/lɑːst/", "Last Friday we visited the farm.", "الجمعة الماضية زرنا المزرعة.", "زمن الماضي"),
                v("Last night", "الليلة الماضية", "/naɪt/", "I watched TV last night.", "شاهدت التلفاز الليلة الماضية.", "زمن الماضي"),
                v("Today / Now", "اليوم / الآن", "/təˈdeɪ/ /naʊ/", "Today is sunny; yesterday was cold.", "اليوم مشمس؛ أمس كان بارداً.", "زمن الحاضر"),
                v("Afternoon / Evening", "العصر / المساء", "/ˌɑːftərˈnuːn/", "Yesterday evening we walked home.", "مساء أمس مشينا للبيت.", "أوقات"),
                v("Was / Were", "كان / كانوا", "/wɒz/ /wɜːr/", "I was at home; they were at school.", "كنتُ في البيت؛ كانوا في المدرسة.", "أفعال شاذة"),
                v("Did", "فَعَلَ (أداة سؤال الماضي)", "/dɪd/", "What did you do yesterday?", "ماذا فعلتَ أمس؟", "أفعال شاذة"),
                v("Go / Went out", "يذهب / خرج", "/went/", "Tom went out to the park.", "خرج توم إلى الحديقة.", "أفعال شاذة"),
                v("Come / Came", "يأتي / أتى", "/keɪm/", "My friends came at five.", "أتى أصدقائي الساعة الخامسة.", "أفعال شاذة"),
                v("Have / Had", "يملك / تناول", "/hæd/", "We had lunch at two.", "تناولنا الغداء الساعة الثانية.", "أفعال شاذة"),
                v("Buy / Bought", "يشتري / اشترى", "/bɔːt/", "Dad bought fresh fruit.", "اشترى أبي فاكهة طازجة.", "أفعال شاذة"),
                v("See / Saw", "يرى / رأى", "/sɔː/", "I saw a bird in the tree.", "رأيتُ طائراً في الشجرة.", "أفعال شاذة"),
                v("Drive / Drove", "يقود / قاد", "/droʊv/", "My father drove to the farm.", "قاد أبي السيارة للمزرعة.", "أفعال شاذة"),
                v("Hear / Heard", "يسمع / سَمِعَ", "/hɜːrd/", "I heard a car on my way.", "سمعتُ سيارة في طريقي.", "أفعال شاذة"),
                v("Give / Gave", "يعطي / أعطى", "/ɡeɪv/", "She gave me a sandwich.", "أعطتني شطيرة.", "أفعال شاذة"),
                v("Run / Ran", "يركض / ركض", "/ræn/", "Hassan ran very fast.", "ركض حسن بسرعة كبيرة.", "أفعال شاذة"),
                v("Played / Visited", "لعب / زار", "/pleɪd/ /ˈvɪzɪtɪd/", "We visited our uncle.", "زرنا عمّنا.", "أفعال منتظمة"),
                v("Prayed / Worked", "صلّى / عمل", "/preɪd/ /wɜːrkt/", "Dad prayed at the mosque.", "صلّى أبي في المسجد.", "أفعال منتظمة"),
                v("Burger", "برجر", "/ˈbɜːrɡər/", "One burger and orange juice, please.", "برجر وعصير برتقال من فضلك.", "المطعم"),
                v("Sandwich", "شطيرة / ساندويتش", "/ˈsænwɪdʒ/", "A cheese or egg sandwich.", "شطيرة جبن أو بيض.", "المطعم"),
                v("Hungry", "جائع", "/ˈhʌŋɡri/", "I'm hungry! Let's eat.", "أنا جائع! هيا نأكل.", "صفات"),
                v("Great / Terrible", "رائع / سيئ جداً", "/ɡreɪt/ /ˈterəbəl/", "Oh dear, the weather is terrible!", "يا إلهي، الطقس سيئ جداً!", "صفات"),
                v("Farm / Fruit", "مزرعة / فواكه", "/fɑːrm/ /fruːt/", "Fresh fruit from the farm.", "فاكهة طازجة من المزرعة.", "أماكن وطعام"),
                v("Let's / Sorry", "هيا بنا / آسف", "/lets/ /ˈsɒri/", "Let's play a game! — Sorry, I'm busy.", "هيا نلعب لعبة! — آسف، أنا مشغول.", "اقتراحات")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u8_s1",
                    titleArabic = "الدرس 1: الأفعال في الحاضر والماضي المنتظم (-ed)",
                    titleEnglish = "8.1 Present & Regular Past Tense",
                    pageLabel = "Pupil's Book pp.53–54 • Workbook pp.74–75",
                    explanationArabic = "مقارنة ما نفعله اليوم وما فعلناه أمس (yesterday) باستخدام الأفعال المنتظمة المنتهية بـ -ed.",
                    englishLines = listOf(
                        "play -> played  •  walk -> walked  •  help -> helped" to "أفعال منتظمة بإضافة (-ed)",
                        "visit -> visited  •  pray -> prayed  •  work -> worked  •  phone -> phoned" to "أفعال يومية في الماضي",
                        "Yesterday evening I watched TV and listened to cassettes." to "مساء أمس شاهدت التلفاز واستمعت للأشرطة."
                    ),
                    conanTipArabic = "إذا انتهى الفعل بـ e مثل phone / live نضيف d فقط: phoned, lived."
                ),
                YemeniLessonSection(
                    id = "u8_s2",
                    titleArabic = "الدرس 2: الأفعال الماضية الشاذة + was / were / did",
                    titleEnglish = "8.2 Irregular Past Verbs & Yesterday Conversations",
                    pageLabel = "Pupil's Book pp.55–57 • Workbook pp.76–78",
                    explanationArabic = "حفظ تصاريف الأفعال الشاذة، استخدام was/were، والسؤال والنفي بـ Did / didn't.",
                    englishLines = listOf(
                        "go->went • come->came • see->saw • buy->bought • have->had" to "أهم 5 أفعال شاذة في الوحدة",
                        "Where were you yesterday? I was at my uncle's farm." to "أين كنتَ أمس؟ كنت في مزرعة عمي.",
                        "Did Ali go to the bakery? Yes, he did. / No, he didn't." to "هل ذهب علي للمخبز؟ نعم / لا."
                    ),
                    conanTipArabic = "احذر الفخ! بعد Did / didn't يعود الفعل لأصله: Did you buy? (وليس bought)."
                ),
                YemeniLessonSection(
                    id = "u8_s3",
                    titleArabic = "الدرس 3: في المطعم والاقتراحات (Let's...)",
                    titleEnglish = "8.3 At the Restaurant & Making Suggestions",
                    pageLabel = "Pupil's Book pp.58–60 • Workbook pp.79–81",
                    explanationArabic = "حوار طلب الساندويتش والبرجر في المطعم، وتقديم الاقتراحات بـ Let's والرد بـ Great! أو Sorry.",
                    englishLines = listOf(
                        "Waiter: What do you want? — Customer: An egg sandwich and a bottle of Pepsi, please." to "النادل: ماذا تريد؟ — الزبون: شطيرة بيض وزجاجة بيبسي من فضلك.",
                        "Let's go to the park! — Yes, great!" to "هيا نذهب إلى الحديقة! — نعم، رائع!",
                        "Let's play football! — Sorry, it's terrible weather!" to "هيا نلعب كرة القدم! — آسف، الجو سيئ جداً!"
                    ),
                    conanTipArabic = "بعد Let's نضع دائماً الفعل مجرداً بدون s أو ed: Let's go / Let's eat."
                ),
                YemeniLessonSection(
                    id = "u8_s4",
                    titleArabic = "الدرس 4: أغنية في طريقي للمدرسة + القصة الختامية",
                    titleEnglish = "8.4 Song & Story: Tom, Anne and Bill",
                    pageLabel = "Pupil's Book pp.61–62 • Workbook pp.82–94",
                    explanationArabic = "مراجعة شاملة للأزمنة من خلال الأغنية والقصة الختامية للكتاب، مع قائمة المفردات الأبجدية في آخر كتاب النشاط.",
                    englishLines = listOf(
                        "All on my way to school: I heard a bird, I saw a dog." to "في طريقي إلى المدرسة: سمعتُ طائراً ورأيتُ كلباً.",
                        "Tom bought a bike, Anne helped him, and Bill rode with them." to "اشترى توم دراجة وساعدته آن وركب بيل معهما.",
                        "I went home, had lunch and read my English book." to "عدتُ للبيت، تناولت الغداء، وقرأت كتابي الإنجليزي."
                    ),
                    conanTipArabic = "مبروك إتمام دروس الصف السابع! استخدم قائمة Word List في الكتاب لمراجعة كل وحدة."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u8_ex1",
                    lessonId = "u8_s2",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "حوّل الفعل (buy) إلى الزمن الماضي (جدول WB ص 78):",
                    questionEnglish = "Yesterday, Fatma ____ a nice scarf.",
                    options = listOf("buyed", "buys", "bought", "buying"),
                    correctAnswer = "bought",
                    explanationArabic = "الفعل buy ماضيه شاذ وهو bought."
                ),
                YemeniExercise(
                    id = "u8_ex2",
                    lessonId = "u8_s2",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر فعل الكون الماضي الصحيح مع (you):",
                    questionEnglish = "Where ____ you last Friday?",
                    options = listOf("was", "were", "is", "are"),
                    correctAnswer = "were",
                    explanationArabic = "الضمير you يأخذ دائماً were في الماضي."
                ),
                YemeniExercise(
                    id = "u8_ex3",
                    lessonId = "u8_s2",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "صحّح الفعل بعد أداة السؤال الماضية (Did):",
                    questionEnglish = "Did Ali ____ his grandfather yesterday?",
                    options = listOf("visited", "visits", "visit", "visiting"),
                    correctAnswer = "visit",
                    explanationArabic = "مع Did يعود الفعل لمصدره المجرد (visit)."
                ),
                YemeniExercise(
                    id = "u8_ex4",
                    lessonId = "u8_s3",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر صيغة الاقتراح الصحيحة (PB ص 59):",
                    questionEnglish = "____ go to the beach!",
                    options = listOf("Does", "Let's", "Were", "Has"),
                    correctAnswer = "Let's",
                    explanationArabic = "نستخدم Let's + الفعل المجرد للاقتراح."
                ),
                YemeniExercise(
                    id = "u8_ex5",
                    lessonId = "u8_s1",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (أمس):",
                    questionEnglish = "Complete the missing letters for (أمس):",
                    letterMask = "y _ s t _ r d a y",
                    missingLettersHint = "الحرفان الناقصان: e, e",
                    options = listOf("yesterday", "yastarday", "yestirday", "yesday"),
                    correctAnswer = "yesterday",
                    explanationArabic = "كلمة yesterday تُكتب بحرف e بعد y وبعد t."
                ),
                YemeniExercise(
                    id = "u8_ex6",
                    lessonId = "u8_s3",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (شطيرة):",
                    questionEnglish = "Complete the missing letters for (شطيرة):",
                    letterMask = "s _ n d w _ c h",
                    missingLettersHint = "الحرفان الناقصان: a, i",
                    options = listOf("sandwich", "sendwich", "sandwetch", "sanwich"),
                    correctAnswer = "sandwich",
                    explanationArabic = "تُكتب sandwich بالحرف d الصامت في النطق السريع وبـ i قبل ch."
                ),
                YemeniExercise(
                    id = "u8_ex7",
                    lessonId = "u8_s3",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة المطعم (PB ص 58 / WB ص 79):",
                    questionEnglish = "Complete the customer's order:",
                    dialogueLines = listOf(
                        "Waiter" to "Good afternoon. What do you want?",
                        "Hassan" to "____",
                        "Waiter" to "Here you are. Anything else?"
                    ),
                    options = listOf(
                        "A chicken sandwich and an orange juice, please.",
                        "Yesterday I went to the farm.",
                        "I am wearing brown shoes.",
                        "Where were you last Monday?"
                    ),
                    correctAnswer = "A chicken sandwich and an orange juice, please.",
                    explanationArabic = "في المطعم نطلب الوجبة والمشروب مع كلمة please."
                ),
                YemeniExercise(
                    id = "u8_ex8",
                    lessonId = "u8_s4",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل الحوار عن عطلة أمس (PB ص 56 / WB ص 77):",
                    questionEnglish = "Complete Bill's past-tense answer:",
                    dialogueLines = listOf(
                        "Tom" to "What did you do yesterday?",
                        "Bill" to "____"
                    ),
                    options = listOf(
                        "I visited my friend and played football.",
                        "I am going to the park tomorrow.",
                        "Yes, there is a sofa.",
                        "Let's go to the bakery!"
                    ),
                    correctAnswer = "I visited my friend and played football.",
                    explanationArabic = "السؤال What did you do...? يُجاب بأفعال في الزمن الماضي (visited / played)."
                )
            )
        )
    )
}
