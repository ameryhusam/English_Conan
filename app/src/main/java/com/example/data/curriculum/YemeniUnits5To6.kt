package com.example.data.curriculum

import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniExerciseType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem

object YemeniUnits5To6 {

    private fun v(en: String, ar: String, ph: String, exEn: String, exAr: String, cat: String) =
        YemeniVocabItem(en, ar, ph, exEn, exAr, cat)

    val units: List<YemeniUnit> = listOf(
        YemeniUnit(
            unitNumber = 5,
            id = "yemen7_u5",
            titleEnglish = "Unit 5: Days, Telling Time, Daily Routine & After School",
            titleArabic = "الوحدة 5: الأيام، الساعة، الروتين اليومي، وما بعد المدرسة",
            pupilBookPageRange = "ص 29–35",
            pupilStartPdfPage = 31,
            workbookPageRange = "ص 35–46",
            workbookStartPdfPage = 37,
            tutorIntroArabic = "الوحدة الخامسة تغطي كل دروس كتاب الطالب (ص 29–35) والنشاط (ص 35–46): أغنية الصباح وأيام الأسبوع، روتيني الصباحي، قراءة الساعة، مقارنة يوم علي وتوم (المضارع البسيط -s/-es)، أنشطة ما بعد المدرسة، الأرقام حتى 100 والجمع الشاذ، مع جميع مفردات الوحدة 5 (WB ص 87)!",
            grammarRulesArabic = listOf(
                "أيام الأسبوع السبعة تبدأ بحرف كبير: Saturday, Sunday, Monday, Tuesday, Wednesday, Thursday, Friday.",
                "السؤال عن الوقت: What's the time, please? — It's six o'clock. (ومع الأوقات نستخدم at: at 7 o'clock).",
                "المضارع البسيط مع (He / She / Ali): نضيف s أو es للفعل: get->gets, come->comes, go->goes, wash->washes, watch->watches.",
                "الجمع غير المنتظم والشاذ (WB ص 45): man->men, woman->women, fish->fish, box->boxes, bus->buses, glass->glasses."
            ),
            vocabulary = listOf(
                v("Saturday", "السبت", "/ˈsætərdeɪ/", "School begins on Saturday.", "تبدأ المدرسة يوم السبت.", "أيام الأسبوع"),
                v("Sunday", "الأحد", "/ˈsʌndeɪ/", "On Sunday we study English.", "يوم الأحد ندرس الإنجليزية.", "أيام الأسبوع"),
                v("Monday", "الاثنين", "/ˈmʌndeɪ/", "Monday morning at school.", "صباح الاثنين في المدرسة.", "أيام الأسبوع"),
                v("Tuesday", "الثلاثاء", "/ˈtjuːzdeɪ/", "Ali plays football on Tuesday.", "يلعب علي كرة القدم الثلاثاء.", "أيام الأسبوع"),
                v("Wednesday", "الأربعاء", "/ˈwenzdeɪ/", "Note silent 'd' in Wednesday.", "لاحظ أن d صامتة في Wednesday.", "أيام الأسبوع"),
                v("Thursday", "الخميس", "/ˈθɜːrzdeɪ/", "We go shopping on Thursday.", "نذهب للتسوق يوم الخميس.", "أيام الأسبوع"),
                v("Friday", "الجمعة", "/ˈfraɪdeɪ/", "Every Friday we visit friends.", "كل جمعة نزور الأصدقاء.", "أيام الأسبوع"),
                v("O'clock / Time", "تماماً / الوقت", "/əˈklɒk/ /taɪm/", "What's the time? It's eight o'clock.", "كم الساعة؟ إنها الثامنة تماماً.", "الوقت"),
                v("Morning", "الصباح", "/ˈmɔːrnɪŋ/", "This is the way in the morning.", "هكذا نفعل في الصباح.", "الوقت"),
                v("Get up", "يستيقظ", "/ɡet ʌp/", "Ali gets up at 6 o'clock.", "يستيقظ علي الساعة السادسة.", "روتين يومي"),
                v("Have breakfast", "يتناول الفطور", "/ˈbrekfəst/", "I have breakfast at home.", "أتناول الفطور في البيت.", "روتين يومي"),
                v("Wash / Brush", "يغسل / يفرّش", "/wɒʃ/ /brʌʃ/", "Wash your face and brush your teeth.", "اغسل وجهك وفرّش أسنانك.", "روتين يومي"),
                v("Clean / Shoes", "ينظف / حذاء", "/kliːn/ /ʃuːz/", "Clean your shoes every day.", "نظّف حذاءك كل يوم.", "روتين يومي"),
                v("Face / Hair / Teeth", "وجه / شعر / أسنان", "/feɪs/ /heər/ /tiːθ/", "Brush teeth and comb hair.", "نظف أسنانك ومشط شعرك.", "أجزاء ونظافة"),
                v("Come / Go", "يأتي / يذهب", "/kʌm/ /ɡoʊ/", "Ali goes to school at 7.", "يذهب علي للمدرسة الساعة 7.", "أفعال"),
                v("Home / School", "البيت / المدرسة", "/hoʊm/ /skuːl/", "Go home at one o'clock.", "عد للبيت الساعة الواحدة.", "أماكن"),
                v("Bed", "سرير / نوم", "/bed/", "Go to bed at nine o'clock.", "اذهب للنوم الساعة التاسعة.", "روتين يومي"),
                v("After school", "بعد المدرسة", "/ˈɑːftər/", "After school, I do my homework.", "بعد المدرسة، أؤدي واجبي.", "أنشطة"),
                v("Read / Watch TV", "يقرأ / يشاهد التلفاز", "/riːd/ /wɒtʃ/", "Read books and watch TV.", "اقرأ الكتب وشاهد التلفاز.", "أنشطة"),
                v("Play football", "يلعب كرة القدم", "/pleɪ ˈfʊtbɔːl/", "Play football at the park.", "العب كرة القدم في الحديقة.", "أنشطة"),
                v("Visit / Help", "يزور / يساعد", "/ˈvɪzɪt/ /help/", "Help my mother and visit friends.", "أساعد أمي وأزور أصدقائي.", "أنشطة"),
                v("Listen to cassette", "يستمع للكاسيت", "/ˈlɪsən/", "Listen to English cassettes.", "استمع لأشرطة الإنجليزية.", "أنشطة"),
                v("Homework", "واجب منزلي", "/ˈhoʊmwɜːrk/", "Do your homework neatly.", "اكتب واجبك بنظام.", "مدرسة"),
                v("Go shopping / swimming", "يتسوق / يسبح", "/ˈʃɒpɪŋ/", "We go swimming on Friday.", "نذهب للسباحة يوم الجمعة.", "أنشطة"),
                v("Men / Women", "رجال / نساء", "/men/ /ˈwɪmɪn/", "Two men and three women.", "رجلان وثلاث نساء.", "الجمع الشاذ"),
                v("Eleven / Twelve", "أحد عشر / اثنا عشر", "/ɪˈlevən/ /twelv/", "It's eleven or twelve o'clock.", "الساعة الحادية أو الثانية عشرة.", "أرقام")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u5_s1",
                    titleArabic = "الدرس 1: أغنية الصباح وأيام الأسبوع السبعة",
                    titleEnglish = "5.1 Song: This is the Way & Days of the Week",
                    pageLabel = "Pupil's Book pp.29–30 • Workbook pp.35–38",
                    explanationArabic = "حفظ أيام الأسبوع السبعة، وأفعال النظافة الصباحية: wash my face, brush my teeth, clean my shoes.",
                    englishLines = listOf(
                        "Saturday, Sunday, Monday, Tuesday, Wednesday, Thursday, Friday." to "أيام الأسبوع بالترتيب من السبت إلى الجمعة",
                        "This is the way I wash my face on Saturday morning." to "هكذا أغسل وجهي صباح يوم السبت.",
                        "This is the way I brush my teeth and clean my shoes." to "هكذا أنظف أسناني وألمّع حذائي."
                    ),
                    conanTipArabic = "في كلمة (Wednesday) حرف d لا يُنطق، وفي (teeth / Thursday) أخرج طرف اللسان لصوت th."
                ),
                YemeniLessonSection(
                    id = "u5_s2",
                    titleArabic = "الدرس 2: كم الساعة؟ (What's the time?) + الأرقام 10–100",
                    titleEnglish = "5.2 Telling the Time & Numbers 10–100",
                    pageLabel = "Pupil's Book p.31 • Workbook pp.39–40, 44",
                    explanationArabic = "قراءة الساعة الصحيحة من 1 إلى 12 o'clock، وحفظ العشرات: ten, twenty, thirty ... hundred.",
                    englishLines = listOf(
                        "What's the time, please? It's six o'clock." to "كم الساعة من فضلك؟ إنها السادسة تماماً.",
                        "10 ten, 20 twenty, 30 thirty, 40 forty, 50 fifty" to "العشرات من 10 إلى 50",
                        "60 sixty, 70 seventy, 80 eighty, 90 ninety, 100 a hundred" to "العشرات من 60 إلى 100"
                    ),
                    conanTipArabic = "انتبه لإملاء forty (40) بدون u، مقارنة بـ four (4)!"
                ),
                YemeniLessonSection(
                    id = "u5_s3",
                    titleArabic = "الدرس 3: روتيني اليومي مقارنةً بيوم علي وتوم",
                    titleEnglish = "5.3 Daily Routine (1st & 3rd Person: Ali & Tom)",
                    pageLabel = "Pupil's Book pp.32–33 • Workbook pp.41–43",
                    explanationArabic = "تعلّم الفرق بين الحديث عن نفسك (I get up) والحديث عن الغائب (Ali gets up / goes / washes).",
                    englishLines = listOf(
                        "I get up at six o'clock and have breakfast at half past six." to "أستيقظ الساعة السادسة وأفطر.",
                        "Ali gets up at 6, comes to school at 7, and goes home at 1." to "يستيقظ علي الساعة 6 ويأتي للمدرسة الساعة 7 ويعود للبيت الساعة 1.",
                        "Tom gets up at 8, comes to school at 9, and goes home at 4." to "توم يستيقظ الساعة 8 ويأتي الساعة 9 ويعود الساعة 4."
                    ),
                    conanTipArabic = "إذا انتهى الفعل بـ o/sh/ch مثل go/wash/watch نضيف (es) مع He/She/Ali!"
                ),
                YemeniLessonSection(
                    id = "u5_s4",
                    titleArabic = "الدرس 4: ماذا تفعل بعد المدرسة؟ + قراءة (Me)",
                    titleEnglish = "5.4 After School & Bill/Aisha Reading",
                    pageLabel = "Pupil's Book pp.34–35 • Workbook pp.45–46",
                    explanationArabic = "الحديث عن الهوايات بعد المدرسة (read, watch TV, play football, help my mother) وقراءة يوميات Bill و Aisha.",
                    englishLines = listOf(
                        "What do you do after school? I do my homework and help my mother." to "ماذا تفعل بعد المدرسة؟ أؤدي واجبي وأساعد أمي.",
                        "On Friday we visit friends and go to the park." to "يوم الجمعة نزور الأصدقاء ونذهب للحديقة.",
                        "I'm Aisha. I live in Egypt. Every Friday I go shopping." to "أنا عائشة. أعيش في مصر. كل جمعة أذهب للتسوق."
                    ),
                    conanTipArabic = "تذكّر الجمع الشاذ في كتاب النشاط ص 45: men, women, teeth, fish!"
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u5_ex1",
                    lessonId = "u5_s3",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر صيغة الفعل الصحيحة مع (Ali) في المضارع البسيط:",
                    questionEnglish = "Ali ____ to school at seven o'clock.",
                    options = listOf("go", "goes", "going", "to go"),
                    correctAnswer = "goes",
                    explanationArabic = "الفاعل Ali مفرد غائب، والفعل go ينتهي بـ o فيأخذ es."
                ),
                YemeniExercise(
                    id = "u5_ex2",
                    lessonId = "u5_s4",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الجمع الشاذ الصحيح لكلمة (woman) — WB ص 45:",
                    questionEnglish = "One woman -> three ____",
                    options = listOf("womans", "womanes", "women", "mens"),
                    correctAnswer = "women",
                    explanationArabic = "جمع woman هو women وجمع man هو men."
                ),
                YemeniExercise(
                    id = "u5_ex3",
                    lessonId = "u5_s1",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحرفين الناقصين (th) ليوم (الخميس) — WB ص 40:",
                    questionEnglish = "Complete the spelling of (الخميس):",
                    letterMask = "_ _ u r s d a y",
                    missingLettersHint = "الحرفان الناقصان: T, h",
                    options = listOf("Thursday", "Tuesday", "Sursday", "Fursday"),
                    correctAnswer = "Thursday",
                    explanationArabic = "يوم الخميس هو Thursday ويبدأ بحرف كبير T ثم h."
                ),
                YemeniExercise(
                    id = "u5_ex4",
                    lessonId = "u5_s2",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة للساعة (o'clock):",
                    questionEnglish = "It's seven o'_ l _ c k.",
                    letterMask = "o ' _ l _ c k",
                    missingLettersHint = "الحرفان الناقصان: c, o",
                    options = listOf("o'clock", "o'klok", "oclock", "o'clok"),
                    correctAnswer = "o'clock",
                    explanationArabic = "تُكتب الساعة o'clock بالفاصلة العليا والحرفين c و o."
                ),
                YemeniExercise(
                    id = "u5_ex5",
                    lessonId = "u5_s3",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل صوت (ee/ea) لكلمة (أسنان) من تمرين WB ص 42:",
                    questionEnglish = "I brush my (أسنان):",
                    letterMask = "t _ _ t h",
                    missingLettersHint = "الحرفان الناقصان: e, e",
                    options = listOf("teeth", "teath", "teth", "tooth"),
                    correctAnswer = "teeth",
                    explanationArabic = "كلمة teeth (أسنان) تكتب بحرفي ee."
                ),
                YemeniExercise(
                    id = "u5_ex6",
                    lessonId = "u5_s2",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة السؤال عن الوقت (PB ص 31):",
                    questionEnglish = "Complete the time question:",
                    dialogueLines = listOf(
                        "Ali" to "____",
                        "Hassan" to "It's ten o'clock."
                    ),
                    options = listOf(
                        "What's the time, please?",
                        "How many books have you got?",
                        "Where is my pen?",
                        "Can you swim?"
                    ),
                    correctAnswer = "What's the time, please?",
                    explanationArabic = "للسؤال عن الوقت بأدب نقول: What's the time, please?."
                ),
                YemeniExercise(
                    id = "u5_ex7",
                    lessonId = "u5_s4",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل حوار ما بعد المدرسة (PB ص 34):",
                    questionEnglish = "Complete Tom's answer:",
                    dialogueLines = listOf(
                        "Ali" to "What do you do after school?",
                        "Tom" to "____"
                    ),
                    options = listOf(
                        "I read books and do my homework.",
                        "Yes, it is on the desk.",
                        "No, I haven't got a radio.",
                        "It's Tuesday morning."
                    ),
                    correctAnswer = "I read books and do my homework.",
                    explanationArabic = "السؤال What do you do after school? يُجاب بالفعل المضارع لأنشطة المساء."
                ),
                YemeniExercise(
                    id = "u5_ex8",
                    lessonId = "u5_s2",
                    type = YemeniExerciseType.VOCAB_OR_PHONICS,
                    promptArabic = "احسب واختر الناتج الصحيح (WB ص 44):",
                    questionEnglish = "forty + thirty = ____",
                    options = listOf("sixty", "seventy", "eighty", "fifty"),
                    correctAnswer = "seventy",
                    explanationArabic = "40 + 30 = 70 (seventy)."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 6,
            id = "yemen7_u6",
            titleEnglish = "Unit 6: Present Continuous, Places, Clothes & Story",
            titleArabic = "الوحدة 6: المضارع المستمر، الملابس، العروض، والقصة",
            pupilBookPageRange = "ص 36–43",
            pupilStartPdfPage = 38,
            workbookPageRange = "ص 47–57",
            workbookStartPdfPage = 49,
            tutorIntroArabic = "الوحدة السادسة تشمل جميع الدروس (ص 36–43): ماذا يفعلون في البيت؟ قصة أين علي؟ أغنية أين حسن؟ الملابس وألوانها، العروض (Yes, please / No, thanks)، هوايتي المفضلة، وقصة فاطمة وسلوى + الترقيم وإملاء (-ing)، مع كامل مفردات الوحدة 6 (WB ص 88)!",
            grammarRulesArabic = listOf(
                "المضارع المستمر: am / is / are + V-ing لوصف ما يحدث في هذه اللحظة.",
                "إملاء (-ing) من WB ص 54: نحذف e النهائية (have->having, come->coming, take->taking)، ونضاعف الحرف الأخير بعد علة قصيرة (sit->sitting, run->running).",
                "التمييز: I like playing football (أحب عموماً) vs I want to play now (أريد الآن).",
                "الترقيم (WB ص 56): ابدأ بـ Capital letter، ضع الفاصلة العليا في It's / What's، وأنهِ بـ (?) للسؤال أو (.) للجملة."
            ),
            vocabulary = listOf(
                v("Watching TV", "يشاهد التلفاز", "/ˈwɒtʃɪŋ/", "Tom is watching TV now.", "توم يشاهد التلفاز الآن.", "أفعال مستمرة"),
                v("Wearing", "يرتدي", "/ˈweərɪŋ/", "He is wearing a white shirt.", "هو يرتدي قميصاً أبيض.", "أفعال مستمرة"),
                v("Buying", "يشتري", "/ˈbaɪɪŋ/", "Salwa is buying a blue dress.", "سلوى تشتري فستاناً أزرق.", "أفعال مستمرة"),
                v("Running / Sitting", "يركض / يجلس", "/ˈrʌnɪŋ/ /ˈsɪtɪŋ/", "Notice double n and t.", "لاحظ مضاعفة n و t.", "أفعال مستمرة"),
                v("Talking to", "يتحدث إلى", "/ˈtɔːkɪŋ/", "Ahmed is talking to his friend.", "أحمد يتحدث لصديقه.", "أفعال مستمرة"),
                v("Taking / Having", "يأخذ / يتناول", "/ˈteɪkɪŋ/", "Drop final 'e' before -ing.", "احذف e قبل -ing.", "أفعال مستمرة"),
                v("Beach / Sea", "شاطئ / بحر", "/biːtʃ/ /siː/", "Playing football at the beach.", "اللعب على الشاطئ.", "أماكن"),
                v("Supermarket", "سوبرماركت", "/ˈsuːpərmɑːrkɪt/", "Buy food at the supermarket.", "شراء الطعام من السوبرماركت.", "أماكن"),
                v("Park", "حديقة عامة", "/pɑːrk/", "Hassan is in the park.", "حسن في الحديقة.", "أماكن"),
                v("Clothes", "ملابس", "/kloʊðz/", "Look at these colourful clothes.", "انظر لهذه الملابس الملونة.", "ملابس"),
                v("Dress", "فستان", "/dres/", "Anne is wearing a red dress.", "آن ترتدي فستاناً أحمر.", "ملابس"),
                v("Skirt", "تنورة", "/skɜːrt/", "A black skirt and white blouse.", "تنورة سوداء وبلوزة بيضاء.", "ملابس"),
                v("Blouse", "بلوزة", "/blaʊz/", "Fatma likes her pink blouse.", "فاطمة تحب بلوزتها.", "ملابس"),
                v("Shirt / T-shirt", "قميص / تيشيرت", "/ʃɜːrt/", "A clean white shirt.", "قميص أبيض نظيف.", "ملابس"),
                v("Trousers", "بنطال", "/ˈtraʊzərz/", "Blue trousers (always plural).", "بنطال أزرق (دائماً جمع).", "ملابس"),
                v("Sweater / Jacket", "سترة صوف / جاكيت", "/ˈswetər/ /ˈdʒækɪt/", "Wear a jacket today.", "ارتدِ جاكيت اليوم.", "ملابس"),
                v("Shoes / Socks", "حذاء / جوارب", "/ʃuːz/ /sɒks/", "Brown shoes and white socks.", "حذاء بني وجوارب بيضاء.", "ملابس"),
                v("Belt / Scarf", "حزام / وشاح", "/belt/ /skɑːrf/", "A brown belt and green scarf.", "حزام بني ووشاح أخضر.", "ملابس"),
                v("Money", "نقود", "/ˈmʌni/", "Fatma has got some money.", "فاطمة معها بعض النقود.", "قصة الدرس"),
                v("Favourite", "المفضّل", "/ˈfeɪvərɪt/", "What is your favourite colour?", "ما هو لونك المفضل؟", "صفات"),
                v("Pastime", "هواية / وقت فراغ", "/ˈpɑːstaɪm/", "Reading is my favourite pastime.", "القراءة هوايتي المفضلة.", "هوايات"),
                v("What's wrong?", "ما الخطب / ما المشكلة؟", "/rɒŋ/", "Hi Salwa, what's wrong?", "مرحباً سلوى، ما المشكلة؟", "عبارات")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u6_s1",
                    titleArabic = "الدرس 1: ماذا يفعلون في البيت؟ (المضارع المستمر)",
                    titleEnglish = "6.1 At Home: Present Continuous",
                    pageLabel = "Pupil's Book pp.36–37 • Workbook pp.47–48",
                    explanationArabic = "وصف ما يفعله أفراد الأسرة الآن باستخدام (am / is / are + verb-ing).",
                    englishLines = listOf(
                        "What is Tom doing? He is watching TV." to "ماذا يفعل توم؟ إنه يشاهد التلفاز.",
                        "What is Mrs White doing? She is drinking coffee." to "ماذا تفعل السيدة وايت؟ إنها تشرب القهوة.",
                        "What are they doing? They are playing football." to "ماذا يفعلون؟ إنهم يلعبون كرة القدم."
                    ),
                    conanTipArabic = "للسؤال نضع is/are قبل الاسم: Is Anne reading? Yes, she is."
                ),
                YemeniLessonSection(
                    id = "u6_s2",
                    titleArabic = "الدرس 2: قصة أين علي؟ وأغنية أين حسن؟",
                    titleEnglish = "6.2 Story: Where's Ali? & Song: Where's Hassan?",
                    pageLabel = "Pupil's Book pp.38–39 • Workbook pp.49–50",
                    explanationArabic = "تتبع أماكن علي وحسن (at home, at the beach, in the park, at the supermarket) وماذا يفعلان هناك.",
                    englishLines = listOf(
                        "Where's Ali? He's at the beach! What's he doing? He's swimming." to "أين علي؟ إنه على الشاطئ! ماذا يفعل؟ إنه يسبح.",
                        "Where's Hassan? He's in the park, running and playing." to "أين حسن؟ إنه في الحديقة يركض ويلعب.",
                        "Is he at the supermarket? No, he isn't." to "هل هو في السوبرماركت؟ لا، ليس هناك."
                    ),
                    conanTipArabic = "انتبه لحروف الجر مع الأماكن: at home / at the beach / at the supermarket / in the park."
                ),
                YemeniLessonSection(
                    id = "u6_s3",
                    titleArabic = "الدرس 3: الملابس، العروض المهذبة، والمفضل لدي",
                    titleEnglish = "6.3 Clothes, Polite Offers & My Favourite",
                    pageLabel = "Pupil's Book pp.40–41 • Workbook pp.51–54",
                    explanationArabic = "تسمية جميع الملابس (dress, skirt, shirt, blouse, trousers, sweater, shoes, socks)، عرض شيء بأدب، وكتابة فقرة (My favourite).",
                    englishLines = listOf(
                        "She is wearing a blue dress, white socks and black shoes." to "إنها ترتدي فستاناً أزرق وجوارب بيضاء وحذاءً أسود.",
                        "Do you want to come shopping? — Yes, please! / No, thanks." to "هل تريد أن تأتي للتسوق؟ — نعم من فضلك / لا شكراً.",
                        "My favourite colour is green and my favourite pastime is swimming." to "لوني المفضل الأخضر وهوايتي المفضلة السباحة."
                    ),
                    conanTipArabic = "تذكّر: clothes / trousers / shoes / socks دائماً تعامل معاملة الجمع (They are)."
                ),
                YemeniLessonSection(
                    id = "u6_s4",
                    titleArabic = "الدرس 4: قصة فاطمة وسلوى + الترقيم وإملاء (-ing)",
                    titleEnglish = "6.4 Story: Fatma & Salwa + Punctuation & -ing Rules",
                    pageLabel = "Pupil's Book pp.42–43 • Workbook pp.55–57",
                    explanationArabic = "قراءة قصة فاطمة وسلوى وأحمد، وإتقان حذف e أو مضاعفة الساكن مع (-ing) وعلامات الترقيم.",
                    englishLines = listOf(
                        "Hi Salwa! What's wrong? — I can't find my money!" to "أهلاً سلوى! ما المشكلة؟ — لا أجد نقودي!",
                        "have -> having  |  write -> writing  |  take -> taking" to "حذف حرف e الصامت قبل إضافة ing",
                        "sit -> sitting  |  run -> running  |  shop -> shopping" to "مضاعفة الحرف الأخير بعد حرف علة قصير"
                    ),
                    conanTipArabic = "في كتاب النشاط ص 56: لا تنسَ الحروف الكبيرة لأسماء الأشخاص وبداية الجمل!"
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u6_ex1",
                    lessonId = "u6_s4",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اكتب صيغة (-ing) الصحيحة للفعل (sit) من WB ص 54:",
                    questionEnglish = "Look! Tom is ____ on the chair.",
                    options = listOf("siting", "sitting", "siteing", "sit"),
                    correctAnswer = "sitting",
                    explanationArabic = "نضاعف حرف t لأن قبله حرف علة قصير واحداً: sitting."
                ),
                YemeniExercise(
                    id = "u6_ex2",
                    lessonId = "u6_s3",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الصيغة الصحيحة بعد الفعل (want):",
                    questionEnglish = "Do you want ____ football with us?",
                    options = listOf("play", "playing", "to play", "plays"),
                    correctAnswer = "to play",
                    explanationArabic = "الفعل want يتبعه (to + المصدر): want to play."
                ),
                YemeniExercise(
                    id = "u6_ex3",
                    lessonId = "u6_s4",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الترقيم الصحيح (WB ص 56):",
                    questionEnglish = "Which sentence has correct punctuation?",
                    options = listOf(
                        "has ali got a bike.",
                        "Has Ali got a bike?",
                        "Has ali got a bike!",
                        "Has Ali got a bike."
                    ),
                    correctAnswer = "Has Ali got a bike?",
                    explanationArabic = "بداية الجملة Capital، اسم Ali يبدأ بـ Capital، والسؤال ينتهي بـ (؟)."
                ),
                YemeniExercise(
                    id = "u6_ex4",
                    lessonId = "u6_s3",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحرفين الناقصين لكلمة (قميص) من تمرين s/sh WB ص 52:",
                    questionEnglish = "Complete the missing letters for (قميص):",
                    letterMask = "_ _ i r t",
                    missingLettersHint = "الحرفان الناقصان: s, h",
                    options = listOf("shirt", "skirt", "sirt", "chirt"),
                    correctAnswer = "shirt",
                    explanationArabic = "كلمة shirt تبدأ بصوت sh (ش)."
                ),
                YemeniExercise(
                    id = "u6_ex5",
                    lessonId = "u6_s3",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (بنطال) من WB ص 51:",
                    questionEnglish = "Complete the spelling for (بنطال):",
                    letterMask = "t r _ _ s e r s",
                    missingLettersHint = "الحرفان الناقصان: o, u",
                    options = listOf("trousers", "trausers", "trowsers", "trusers"),
                    correctAnswer = "trousers",
                    explanationArabic = "تُكتب trousers بحرفي ou بعد tr."
                ),
                YemeniExercise(
                    id = "u6_ex6",
                    lessonId = "u6_s2",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحرفين الناقصين لكلمة (شاطئ):",
                    questionEnglish = "Ali is playing at the:",
                    letterMask = "b _ _ c h",
                    missingLettersHint = "الحرفان الناقصان: e, a",
                    options = listOf("beach", "beech", "bech", "bach"),
                    correctAnswer = "beach",
                    explanationArabic = "كلمة beach (شاطئ) تكتب بـ ea ثم ch."
                ),
                YemeniExercise(
                    id = "u6_ex7",
                    lessonId = "u6_s1",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة البيت (PB ص 36):",
                    questionEnglish = "Complete Anne's answer:",
                    dialogueLines = listOf(
                        "Tom" to "What is Mrs White doing?",
                        "Anne" to "____"
                    ),
                    options = listOf(
                        "She is drinking coffee.",
                        "She gets up every morning.",
                        "They are brown shoes.",
                        "Yes, please!"
                    ),
                    correctAnswer = "She is drinking coffee.",
                    explanationArabic = "السؤال بالمضارع المستمر (is ... doing?) يُجاب بالمضارع المستمر (is drinking)."
                ),
                YemeniExercise(
                    id = "u6_ex8",
                    lessonId = "u6_s3",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة الدعوة والرفض بأدب (PB ص 40 / WB ص 53):",
                    questionEnglish = "Complete the polite refusal:",
                    dialogueLines = listOf(
                        "Fuad" to "Do you want to watch TV, Ali?",
                        "Ali" to "____"
                    ),
                    options = listOf(
                        "No, thanks. I want to play football.",
                        "He is in the park.",
                        "I am wearing a jacket.",
                        "It's on the desk."
                    ),
                    correctAnswer = "No, thanks. I want to play football.",
                    explanationArabic = "للرفض بأدب نقول No, thanks ثم نذكر ما نريد فعله."
                )
            )
        )
    )
}
