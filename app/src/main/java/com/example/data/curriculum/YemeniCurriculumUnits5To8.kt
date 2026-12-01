package com.example.data.curriculum

import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem

object YemeniCurriculumUnits5To8 {
    val units: List<YemeniUnit> = listOf(
        YemeniUnit(
            unitNumber = 5,
            id = "yemen7_u5",
            titleEnglish = "Unit 5: Days, Time & Daily Routine",
            titleArabic = "الوحدة 5: الأيام، الوقت، والروتين اليومي",
            pupilBookPageRange = "ص 29–35",
            pupilStartPdfPage = 31,
            workbookPageRange = "ص 35–46",
            workbookStartPdfPage = 37,
            tutorIntroArabic = "في الوحدة الخامسة يتعلم الطالب مع كونان أغنية 'This is the way' وأيام الأسبوع السبعة، وقراءة الساعة، والفرق المهم في المضارع البسيط بين (I get up) و (Ali gets up) وإضافة (-s / -es)!",
            grammarRulesArabic = listOf(
                "أيام الأسبوع تبدأ دائماً بحرف كبير: Saturday, Sunday, Monday, Tuesday, Wednesday, Thursday, Friday.",
                "السؤال عن الوقت: What's the time, please? — It's six o'clock.",
                "المضارع البسيط مع (He / She / Ali): نضيف s أو es للفعل (gets up, washes, goes, watches).",
                "في النفي والسؤال مع (He / She): نستخدم doesn't / Does ويعود الفعل بدون s."
            ),
            vocabulary = listOf(
                YemeniVocabItem("Saturday", "السبت", "/ˈsætərdeɪ/", "School starts on Saturday in Yemen.", "تبدأ المدرسة يوم السبت في اليمن."),
                YemeniVocabItem("Friday", "الجمعة", "/ˈfraɪdeɪ/", "On Friday, we visit our friends.", "في يوم الجمعة نزور أصدقاءنا."),
                YemeniVocabItem("O'clock", "بالضبط (للساعة)", "/əˈklɒk/", "It's seven o'clock.", "الساعة السابعة تماماً."),
                YemeniVocabItem("Get up", "يستيقظ", "/ɡet ʌp/", "Ali gets up at six o'clock.", "يستيقظ علي الساعة السادسة."),
                YemeniVocabItem("Breakfast", "فطور", "/ˈbrekfəst/", "I have breakfast at home.", "أتناول الفطور في المنزل."),
                YemeniVocabItem("Brush teeth", "ينظف الأسنان", "/brʌʃ tiːθ/", "I brush my teeth every morning.", "أنظف أسناني كل صباح."),
                YemeniVocabItem("Homework", "واجب منزلي", "/ˈhoʊmwɜːrk/", "After school, I do my homework.", "بعد المدرسة أؤدي واجبي المنزلي."),
                YemeniVocabItem("Shopping", "التسوق", "/ˈʃɒpɪŋ/", "We go shopping on Thursday.", "نذهب للتسوق يوم الخميس."),
                YemeniVocabItem("Football", "كرة القدم", "/ˈfʊtbɔːl/", "Hassan plays football at four.", "يلعب حسن كرة القدم الساعة الرابعة."),
                YemeniVocabItem("Help", "يساعد", "/help/", "Fatma helps her mother.", "فاطمة تساعد أمها.")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u5_s1",
                    titleArabic = "أغنية الصباح وأيام الأسبوع والوقت",
                    titleEnglish = "This is the Way & Telling the Time",
                    pageLabel = "Pupil's Book pp.29–31 • Workbook pp.35–40",
                    explanationArabic = "تعلم أفعال النظافة اليومية مع أيام الأسبوع السبعة، وقراءة الساعات من 1 إلى 12.",
                    englishLines = listOf(
                        "This is the way I wash my face, brush my teeth, clean my shoes." to "هكذا أغسل وجهي وأفرش أسناني وأنظف حذائي.",
                        "What's the time, please? It's ten o'clock." to "كم الساعة من فضلك؟ إنها العاشرة تماماً.",
                        "Saturday, Sunday, Monday, Tuesday, Wednesday, Thursday, Friday." to "أيام الأسبوع من السبت إلى الجمعة."
                    ),
                    conanTipArabic = "انتبه لنطق (Wednesday وينزدي) فحرف d صامت! وفي كتاب النشاط تتعلم أيضاً الأرقام حتى 100 وجمع الكلمات."
                ),
                YemeniLessonSection(
                    id = "u5_s2",
                    titleArabic = "يوم علي ويوم توم (الروتين اليومي)",
                    titleEnglish = "Ali's Day vs Tom's Day",
                    pageLabel = "Pupil's Book pp.32–35 • Workbook pp.41–46",
                    explanationArabic = "مقارنة جدول علي في اليمن وجدول توم في إنجلترا باستخدام أفعال الغائب (-s/-es) وأنشطة ما بعد المدرسة.",
                    englishLines = listOf(
                        "Ali gets up at 6 o'clock and goes to school at 7." to "يستيقظ علي الساعة 6 ويذهب للمدرسة الساعة 7.",
                        "He comes home at one o'clock and plays football." to "يعود للبيت الساعة الواحدة ويلعب كرة القدم.",
                        "What do you do after school? I read books and do my homework." to "ماذا تفعل بعد المدرسة؟ أقرأ الكتب وأكتب واجبي."
                    ),
                    conanTipArabic = "الأفعال المنتهية بـ o أو sh أو ch تأخذ (es) مع المفرد: go -> goes, wash -> washes, watch -> watches."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u5_ex1",
                    promptArabic = "اختر الصيغة الصحيحة للفعل مع (Ali):",
                    questionEnglish = "Ali ____ to school at seven o'clock.",
                    options = listOf("go", "goes", "going", "to go"),
                    correctAnswer = "goes",
                    explanationArabic = "الفاعل Ali مفرد غائب، والفعل go ينتهي بـ o فيأخذ es."
                ),
                YemeniExercise(
                    id = "u5_ex2",
                    promptArabic = "ما اليوم الذي يأتي بعد (Tuesday)؟",
                    questionEnglish = "Saturday, Sunday, Monday, Tuesday, ____",
                    options = listOf("Friday", "Thursday", "Wednesday", "Sunday"),
                    correctAnswer = "Wednesday",
                    explanationArabic = "بعد الثلاثاء (Tuesday) يأتي الأربعاء (Wednesday)."
                ),
                YemeniExercise(
                    id = "u5_ex3",
                    promptArabic = "احسب واكتب الناتج باللغة الإنجليزية (من Workbook ص 44):",
                    questionEnglish = "forty + thirty = ____",
                    options = listOf("sixty", "seventy", "eighty", "fifty"),
                    correctAnswer = "seventy",
                    explanationArabic = "40 + 30 = 70 (seventy)."
                ),
                YemeniExercise(
                    id = "u5_ex4",
                    promptArabic = "أي صوت نسمعه في بداية (three / Thursday)؟",
                    questionEnglish = "Which sound starts the word 'Thursday'?",
                    options = listOf("/th/", "/sh/", "/ch/", "/ph/"),
                    correctAnswer = "/th/",
                    explanationArabic = "يبدأ يوم الخميس بـ Th كما في تمارين الأصوات في كتاب النشاط."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 6,
            id = "yemen7_u6",
            titleEnglish = "Unit 6: Present Continuous, Clothes & Offers",
            titleArabic = "الوحدة 6: المضارع المستمر، الملابس، والعروض",
            pupilBookPageRange = "ص 36–43",
            pupilStartPdfPage = 38,
            workbookPageRange = "ص 47–57",
            workbookStartPdfPage = 49,
            tutorIntroArabic = "أهلاً بك في الوحدة السادسة! هنا نتحدث عمّا يحدث الآن أمامنا (What is Tom doing? He is watching TV)، ونتعلم أسماء الملابس، وقبول أو رفض العروض بأدب، وقواعد إضافة (-ing)!",
            grammarRulesArabic = listOf(
                "المضارع المستمر: am / is / are + الفعل + ing (لوصف ما يحدث الآن).",
                "قواعد الإملاء مع ing: نحذف e الصامتة (have -> having)، ونضاعف الساكن بعد علة قصيرة (sit -> sitting).",
                "العروض المهذبة: Do you want to come? — Yes, please! / No, thanks.",
                "الفرق بين الإعجاب والرغبة: I like playing football (هواية عامة) مقابل I want to watch TV (رغبة الآن)."
            ),
            vocabulary = listOf(
                YemeniVocabItem("Watching TV", "يشاهد التلفاز", "/ˈwɒtʃɪŋ/", "Tom is watching TV now.", "توم يشاهد التلفاز الآن."),
                YemeniVocabItem("Beach", "شاطئ", "/biːtʃ/", "Ali is playing at the beach.", "علي يلعب على الشاطئ."),
                YemeniVocabItem("Supermarket", "سوبرماركت", "/ˈsuːpərmɑːrkɪt/", "He is buying bread at the supermarket.", "هو يشتري خبزاً من السوبرماركت."),
                YemeniVocabItem("Dress", "فستان", "/dres/", "Anne is wearing a blue dress.", "آن ترتدي فستاناً أزرق."),
                YemeniVocabItem("Trousers", "بنطال", "/ˈtraʊzərz/", "Black trousers and a white shirt.", "بنطال أسود وقميص أبيض."),
                YemeniVocabItem("Shirt", "قميص", "/ʃɜːrt/", "His shirt is clean.", "قميصه نظيف."),
                YemeniVocabItem("Sweater", "سترة صوفية", "/ˈswetər/", "Wear a sweater when it's cold.", "ارتدِ سترة عندما يكون الجو بارداً."),
                YemeniVocabItem("Shoes", "حذاء", "/ʃuːz/", "Brown shoes.", "حذاء بني."),
                YemeniVocabItem("Socks", "جوارب", "/sɒks/", "White socks and shoes.", "جوارب بيضاء وحذاء."),
                YemeniVocabItem("Scarf", "وشاح", "/skɑːrf/", "A red scarf.", "وشاح أحمر.")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u6_s1",
                    titleArabic = "ماذا يفعلون الآن؟ وأين حسن؟",
                    titleEnglish = "At Home & Where's Hassan?",
                    pageLabel = "Pupil's Book pp.36–39 • Workbook pp.47–51",
                    explanationArabic = "وصف الأفعال الجارية الآن في المنزل أو الشاطئ أو الحديقة مع أغنية (Where's Hassan?).",
                    englishLines = listOf(
                        "What is Mrs White doing? She's cooking." to "ماذا تفعل السيدة وايت؟ إنها تطبخ.",
                        "Where's Hassan? He's in the park. What's he doing? He's running!" to "أين حسن؟ إنه في الحديقة. ماذا يفعل؟ إنه يركض!",
                        "sit -> sitting  |  run -> running  |  write -> writing" to "قواعد إضافة ing للأفعال"
                    ),
                    conanTipArabic = "انتبه! كلمات مثل trousers و shoes و socks تُعامل جمعاً دائماً: They are brown."
                ),
                YemeniLessonSection(
                    id = "u6_s2",
                    titleArabic = "الملابس والعروض وقصة فاطمة وسلوى",
                    titleEnglish = "Clothes, Offers & Cartoon Story",
                    pageLabel = "Pupil's Book pp.40–43 • Workbook pp.52–57",
                    explanationArabic = "تسمية الملابس وألوانها، قبول أو رفض العروض (Yes, please / No, thanks)، علامات الترقيم (Capital, comma, apostrophe, ?, .).",
                    englishLines = listOf(
                        "Do you want to play football? Yes, please! / No, thanks." to "هل تريد أن تلعب كرة القدم؟ نعم من فضلك / لا شكراً.",
                        "What is Tom wearing? A green sweater and blue trousers." to "ماذا يرتدي توم؟ سترة خضراء وبنطالاً أزرق.",
                        "I like swimming, and I want to go to the beach." to "أحب السباحة، وأريد أن أذهب إلى الشاطئ."
                    ),
                    conanTipArabic = "علامات الترقيم في كتاب النشاط مهمة: ابدأ الجملة بـ Capital وانهِ السؤال بـ (?) والخبر بـ (.)."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u6_ex1",
                    promptArabic = "اكتب صيغة (-ing) الصحيحة للفعل (sit):",
                    questionEnglish = "He is ____ on the chair.",
                    options = listOf("siting", "sitting", "siteing", "sit"),
                    correctAnswer = "sitting",
                    explanationArabic = "نضاعف حرف t لأن قبله حرف علة قصير واحداً: sitting."
                ),
                YemeniExercise(
                    id = "u6_ex2",
                    promptArabic = "اختر الصيغة الصحيحة بعد (want):",
                    questionEnglish = "Do you want ____ football?",
                    options = listOf("play", "playing", "to play", "plays"),
                    correctAnswer = "to play",
                    explanationArabic = "الفعل want يتبعه عادة (to + المصدر): want to play."
                ),
                YemeniExercise(
                    id = "u6_ex3",
                    promptArabic = "صحّح الترقيم: (has ali got a bike)",
                    questionEnglish = "Which punctuation is correct?",
                    options = listOf(
                        "has Ali got a bike.",
                        "Has Ali got a bike?",
                        "Has ali got a bike!",
                        "Has Ali got a bike."
                    ),
                    correctAnswer = "Has Ali got a bike?",
                    explanationArabic = "بداية الجملة Capital واسم Ali يبدأ بـ Capital ولأنها سؤال نضع علامة (؟)."
                ),
                YemeniExercise(
                    id = "u6_ex4",
                    promptArabic = "أي الكلمات تمثل ملابس للقدمين؟",
                    questionEnglish = "What do you wear on your feet?",
                    options = listOf("shirt and scarf", "shoes and socks", "dress and belt", "skirt and sweater"),
                    correctAnswer = "shoes and socks",
                    explanationArabic = "نرتدي الجوارب والأحذية (socks and shoes) في القدمين."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 7,
            id = "yemen7_u7",
            titleEnglish = "Unit 7: House, Buildings, Ordinals & Street",
            titleArabic = "الوحدة 7: المنزل، المباني، الأعداد الترتيبية، والشارع",
            pupilBookPageRange = "ص 44–52",
            pupilStartPdfPage = 46,
            workbookPageRange = "ص 58–73",
            workbookStartPdfPage = 60,
            tutorIntroArabic = "أهلاً بك في الوحدة السابعة! يتجول كونان معك داخل المنزل (There is / There are) وفي شوارع المدينة بين المسجد والمخبز والبنك والمستشفى، مع الأعداد الترتيبية (1st–7th) ووصف المواقع (next to, in front of, behind)!",
            grammarRulesArabic = listOf(
                "للمفرد الموجود في المكان: There is a sofa. — وللجمع: There are two chairs.",
                "السؤال عن الأماكن في الحي: Where can I buy bread? — At the bakery next to the bank.",
                "الأعداد الترتيبية للطوابق: ground floor (الأرضي)، 1st first, 2nd second, 3rd third, 4th fourth, 5th fifth.",
                "حروف تحديد الموقع: in front of (أمام)، behind (خلف)، next to (بجانب)، between (بين)."
            ),
            vocabulary = listOf(
                YemeniVocabItem("Living room", "غرفة المعيشة", "/ˈlɪvɪŋ ruːm/", "There is a sofa in the living room.", "توجد أريكة في غرفة المعيشة."),
                YemeniVocabItem("Bedroom", "غرفة النوم", "/ˈbedruːm/", "My bed is in the bedroom.", "سريري في غرفة النوم."),
                YemeniVocabItem("Kitchen", "مطبخ", "/ˈkɪtʃɪn/", "Mum is cooking in the kitchen.", "أمي تطبخ في المطبخ."),
                YemeniVocabItem("Mosque", "مسجد", "/mɒsk/", "The mosque is next to the bookshop.", "المسجد بجانب المكتبة."),
                YemeniVocabItem("Bakery", "مخبز", "/ˈbeɪkəri/", "We buy fresh bread at the bakery.", "نشتري خبزاً طازجاً من المخبز."),
                YemeniVocabItem("Hospital", "مستشفى", "/ˈhɒspɪtəl/", "The hospital is behind the bank.", "المستشفى خلف البنك."),
                YemeniVocabItem("Post office", "مكتب البريد", "/ˈpoʊst ɒfɪs/", "You can post a letter at the post office.", "يمكنك إرسال رسالة في مكتب البريد."),
                YemeniVocabItem("Bookshop", "مكتبة بيع الكتب", "/ˈbʊkʃɒp/", "Buy a dictionary at the bookshop.", "اشترِ قاموساً من المكتبة."),
                YemeniVocabItem("First", "الأول (1st)", "/fɜːrst/", "Our flat is on the first floor.", "شقتنا في الطابق الأول."),
                YemeniVocabItem("Next to", "بجانب", "/nekst tuː/", "The bakery is next to the bank.", "المخبز بجانب البنك.")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u7_s1",
                    titleArabic = "غرف البيت وأغنية بيتي (There is / There are)",
                    titleEnglish = "Jack's Room & My House Song",
                    pageLabel = "Pupil's Book pp.44–49 • Workbook pp.58–66",
                    explanationArabic = "وصف أثاث المنزل (armchair, sofa, lamp, carpet, curtains) وغرف البيت وقراءة قصة (The telephone is ringing).",
                    englishLines = listOf(
                        "There is a lamp on the table and there are two pictures on the wall." to "يوجد مصباح على الطاولة وتوجد صورتان على الحائط.",
                        "Is there a stereo? Yes, there is. Are there cushions? Yes, there are." to "هل يوجد مسجل؟ نعم يوجد. هل توجد وسائد؟ نعم.",
                        "The telephone is ringing! Who is it?" to "الهاتف يرن! من المتصل؟"
                    ),
                    conanTipArabic = "تذكّر: في كلمة (cupboard خزانة) لا ننطق حرف p! تُنطق (كابُرد)."
                ),
                YemeniLessonSection(
                    id = "u7_s2",
                    titleArabic = "المباني والأعداد الترتيبية والاتجاهات",
                    titleEnglish = "Buildings, Ordinals & In the Street",
                    pageLabel = "Pupil's Book pp.45, 50–52 • Workbook pp.67–73",
                    explanationArabic = "تعلّم مواقع المباني في الشارع (in front of, behind, next to) وحوار الشراء من الدكان.",
                    englishLines = listOf(
                        "Where can I buy orange juice? At the supermarket next to the bookshop." to "أين يمكنني شراء عصير البرتقال؟ من السوبرماركت بجانب المكتبة.",
                        "Ali lives on the second floor; Hassan is on the third floor." to "يسكن علي في الطابق الثاني؛ وحسن في الطابق الثالث.",
                        "1st first, 2nd second, 3rd third, 4th fourth, 5th fifth." to "الأعداد الترتيبية من الأول إلى الخامس."
                    ),
                    conanTipArabic = "أصوات كتاب النشاط: فرّق بين (oo) القصيرة في book و(oo) الطويلة في room و(ou/ow) في house / down."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u7_ex1",
                    promptArabic = "اختر (is) أم (are) لوصف الأثاث:",
                    questionEnglish = "There ____ three armchairs in the living room.",
                    options = listOf("is", "are", "am", "has"),
                    correctAnswer = "are",
                    explanationArabic = "الاسم three armchairs جمع، فنستخدم There are."
                ),
                YemeniExercise(
                    id = "u7_ex2",
                    promptArabic = "أين نشتري الخبز الطازج؟",
                    questionEnglish = "Where can I buy bread?",
                    options = listOf("At the bank", "At the bakery", "At the police station", "At the post office"),
                    correctAnswer = "At the bakery",
                    explanationArabic = "الخبز يُباع في المخبز (bakery)."
                ),
                YemeniExercise(
                    id = "u7_ex3",
                    promptArabic = "ما الكتابة الصحيحة للعدد الترتيبي (3rd)؟",
                    questionEnglish = "3rd = ____",
                    options = listOf("three", "second", "third", "first"),
                    correctAnswer = "third",
                    explanationArabic = "1st = first, 2nd = second, 3rd = third."
                ),
                YemeniExercise(
                    id = "u7_ex4",
                    promptArabic = "أي كلمة تعني (مقابل أو أمام)؟",
                    questionEnglish = "The car is ____ the mosque (أمام المسجد).",
                    options = listOf("behind", "in front of", "under", "on"),
                    correctAnswer = "in front of",
                    explanationArabic = "in front of = أمام، بينما behind = خلف."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 8,
            id = "yemen7_u8",
            titleEnglish = "Unit 8: Past Simple, Restaurants & Suggestions",
            titleArabic = "الوحدة 8: الزمن الماضي، المطعم، والاقتراحات",
            pupilBookPageRange = "ص 53–62",
            pupilStartPdfPage = 55,
            workbookPageRange = "ص 74–94",
            workbookStartPdfPage = 76,
            tutorIntroArabic = "مبارك وصولك للوحدة الثامنة والأخيرة من الصف السابع! هنا نتقن الزمن الماضي البسيط للأفعال المنتظمة (-ed) والشاذة (went, came, saw, bought, had)، وأفعال الكون في الماضي (was / were)، وحوار المطعم والاقتراح (Let's...)!",
            grammarRulesArabic = listOf(
                "الماضي المنتظم: نضيف ed (walked, played, visited) أو نضاعف الحرف (hop -> hopped).",
                "أفعال ماضية شاذة مهمة: go->went, come->came, see->saw, buy->bought, have/has->had, do->did, am/is->was, are->were.",
                "السؤال والنفي في الماضي: Did you play? — Yes, I did. / No, I didn't (ويعود الفعل للمصدر!).",
                "الاقتراحات: Let's + الفعل مجرد (Let's go to the park!)."
            ),
            vocabulary = listOf(
                YemeniVocabItem("Yesterday", "أمس", "/ˈjestərdeɪ/", "Where were you yesterday?", "أين كنتَ أمس؟"),
                YemeniVocabItem("Went", "ذهب (ماضي go)", "/went/", "Yesterday, Ali went to the mosque.", "أمس، ذهب علي إلى المسجد."),
                YemeniVocabItem("Came", "أتى (ماضي come)", "/keɪm/", "My friends came to visit me.", "أتى أصدقائي لزيارتي."),
                YemeniVocabItem("Saw", "رأى (ماضي see)", "/sɔː/", "I saw a camel on Friday.", "رأيتُ جملاً يوم الجمعة."),
                YemeniVocabItem("Bought", "اشترى (ماضي buy)", "/bɔːt/", "Dad bought a new bicycle.", "اشترى أبي دراجة جديدة."),
                YemeniVocabItem("Visited", "زار", "/ˈvɪzɪtɪd/", "We visited our grandfather.", "زرنا جدّنا."),
                YemeniVocabItem("Restaurant", "مطعم", "/ˈrestərɒnt/", "Let's eat at the restaurant.", "هيا نأكل في المطعم."),
                YemeniVocabItem("Sandwich", "شطيرة", "/ˈsænwɪdʒ/", "A cheese sandwich, please.", "شطيرة جبن من فضلك."),
                YemeniVocabItem("Terrible", "سيئ جداً", "/ˈterəbəl/", "Oh dear, it's terrible!", "يا إلهي، إنه فظيع!"),
                YemeniVocabItem("Great", "رائع", "/ɡreɪt/", "Let's play football! — Great!", "هيا نلعب كرة القدم! — رائع!")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u8_s1",
                    titleArabic = "الأفعال في الحاضر والماضي (أمس والجمعة الماضية)",
                    titleEnglish = "Present & Past Tense (Regular & Irregular)",
                    pageLabel = "Pupil's Book pp.53–57 • Workbook pp.74–78",
                    explanationArabic = "تحويل الجمل من المضارع إلى الماضي (Yesterday / Last Friday) والتمييز بين was/were و did/didn't.",
                    englishLines = listOf(
                        "play -> played  |  visit -> visited  |  help -> helped" to "أفعال منتظمة تُضاف لها (-ed)",
                        "go -> went  |  come -> came  |  see -> saw  |  buy -> bought" to "أفعال شاذة تحفظ تصاريفها",
                        "Did you watch TV yesterday? Yes, I did. / No, I didn't." to "السؤال والجواب في الماضي بـ Did",
                        "Where were you yesterday? I was at home." to "استخدام was للمفرد و were للجمع والمخاطب"
                    ),
                    conanTipArabic = "احذر من الفخ الشهير: بعد (Did) أو (didn't) نقول (Did you go?) وليس (went)!"
                ),
                YemeniLessonSection(
                    id = "u8_s2",
                    titleArabic = "في المطعم والاقتراحات وأغنية الطريق للمدرسة",
                    titleEnglish = "At the Restaurant, Let's... & Story",
                    pageLabel = "Pupil's Book pp.58–62 • Workbook pp.79–94",
                    explanationArabic = "حوار طلب الطعام في المطعم، تقديم اقتراحات بـ (Let's...)، وقراءة القصة الختامية لدراجة توم وآن وبيل.",
                    englishLines = listOf(
                        "What do you want? A burger and orange juice, please." to "ماذا تريد؟ برجر وعصير برتقال من فضلك.",
                        "Let's go to the park! — Yes, great!" to "هيا نذهب إلى الحديقة! — نعم، رائع!",
                        "All on my way to school: I heard a bird, I saw a dog." to "في طريقي إلى المدرسة: سمعتُ طائراً ورأيتُ كلباً."
                    ),
                    conanTipArabic = "في نهاية كتاب النشاط (ص 84–94) توجد قائمة كل كلمات المنهج مرتبة أبجدياً — راجعها عبر تصفح الكتاب!"
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u8_ex1",
                    promptArabic = "حوّل الفعل (buy) إلى الزمن الماضي:",
                    questionEnglish = "Yesterday, Fatma ____ a nice scarf.",
                    options = listOf("buyed", "buys", "bought", "buying"),
                    correctAnswer = "bought",
                    explanationArabic = "الفعل buy ماضيه شاذ وهو bought (وحرفا gh صامتان)."
                ),
                YemeniExercise(
                    id = "u8_ex2",
                    promptArabic = "اختر فعل الكون الماضي المناسب مع (you):",
                    questionEnglish = "Where ____ you last Friday?",
                    options = listOf("was", "were", "is", "are"),
                    correctAnswer = "were",
                    explanationArabic = "الضمير you يأخذ دائماً were في الماضي."
                ),
                YemeniExercise(
                    id = "u8_ex3",
                    promptArabic = "صحّح الجملة بعد (Did):",
                    questionEnglish = "Did Ali ____ his grandfather yesterday?",
                    options = listOf("visited", "visits", "visit", "visiting"),
                    correctAnswer = "visit",
                    explanationArabic = "مع Did يعود الفعل إلى صورته الأولى (visit)."
                ),
                YemeniExercise(
                    id = "u8_ex4",
                    promptArabic = "اختر صيغة الاقتراح الصحيحة من ص 59:",
                    questionEnglish = "____ go to the beach!",
                    options = listOf("Does", "Let's", "Were", "Has"),
                    correctAnswer = "Let's",
                    explanationArabic = "نستخدم Let's + الفعل لتقديم اقتراح ودي: Let's go!"
                )
            )
        )
    )
}
