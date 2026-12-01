package com.example.data.curriculum

import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniExerciseType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem

object YemeniUnits3To4 {

    private fun v(en: String, ar: String, ph: String, exEn: String, exAr: String, cat: String) =
        YemeniVocabItem(en, ar, ph, exEn, exAr, cat)

    val units: List<YemeniUnit> = listOf(
        YemeniUnit(
            unitNumber = 3,
            id = "yemen7_u3",
            titleEnglish = "Unit 3: Sounds, Personal Info, Family, Can & Camera Story",
            titleArabic = "الوحدة 3: الأصوات، التعارف، العائلة، الاستطاعة، والقصة",
            pupilBookPageRange = "ص 10–19",
            pupilStartPdfPage = 12,
            workbookPageRange = "ص 13–21",
            workbookStartPdfPage = 15,
            tutorIntroArabic = "الوحدة الثالثة تغطي جميع دروس الطالب (ص 10–19): أصوات حروف العلة القصيرة والطويلة، التعارف والبلدان (Sana'a, Aden, Cairo, Amman, Baghdad)، عائلة فاطمة وقصيدة My family and me، الاستطاعة (I can)، ألغاز الحيوانات، وقصة (Who has got Fatma's camera?)، مع جميع مفردات قائمة الوحدة 3 (WB ص 85)!",
            grammarRulesArabic = listOf(
                "حرف العلة السحري (e) في النهاية: يمد الحرف ليُقرأ كاسمه (cat -> cake ، pin -> nine).",
                "صفات الملكية: my (لي)، your (لك)، his (له)، her (لها)، their (لهم).",
                "السؤال عن العدد والعمر والبلد: How many brothers...? / How old are you? / Where are you from?",
                "الاستطاعة: I / He / We can + الفعل مجرداً (I can swim / Can you climb? Yes, I can / No, I can't)."
            ),
            vocabulary = listOf(
                v("Yemen", "اليمن", "/ˈjemən/", "I'm from Yemen.", "أنا من اليمن.", "بلدان ومدن"),
                v("Sana'a / Aden", "صنعاء / عدن", "/sɑːnˈɑː/", "Fatma lives in Sana'a.", "تعيش فاطمة في صنعاء.", "بلدان ومدن"),
                v("England", "إنجلترا", "/ˈɪŋɡlənd/", "Tom is from England.", "توم من إنجلترا.", "بلدان ومدن"),
                v("Egypt / Jordan / Iraq", "مصر / الأردن / العراق", "/ˈiːdʒɪpt/", "Cairo, Amman and Baghdad.", "القاهرة وعمان وبغداد.", "بلدان ومدن"),
                v("Family", "عائلة", "/ˈfæməli/", "Fatma's family is happy.", "عائلة فاطمة سعيدة.", "العائلة"),
                v("Father / Dad", "أب / أبي", "/ˈfɑːðər/", "My father is at home.", "أبي في المنزل.", "العائلة"),
                v("Mother / Mum", "أم / أمي", "/ˈmʌðər/", "My mother cooks well.", "أمي تطبخ جيداً.", "العائلة"),
                v("Brother", "أخ", "/ˈbrʌðər/", "Fuad is Fatma's brother.", "فؤاد أخو فاطمة.", "العائلة"),
                v("Sister", "أخت", "/ˈsɪstər/", "Amna is her little sister.", "آمنة أختها الصغيرة.", "العائلة"),
                v("Friend", "صديق", "/frend/", "Bill is Tom's friend.", "بيل صديق توم.", "الأشخاص"),
                v("Name", "اسم", "/neɪm/", "My name is Fuad.", "اسمي فؤاد.", "التعارف"),
                v("How old / How many", "كم العمر / كم العدد", "/haʊ/", "How old is Hassan? He's eight.", "كم عمر حسن؟ عمره ثمانٍ.", "أسئلة"),
                v("Walk / Run", "يمشي / يركض", "/wɔːk/ /rʌn/", "I can run fast.", "أستطيع الركض بسرعة.", "أفعال"),
                v("Hop / Jump", "يقفز على رجل / يقفز", "/hɒp/ /dʒʌmp/", "Can you hop and jump?", "هل تستطيع الحجل والقفز؟", "أفعال"),
                v("Swim", "يسبح", "/swɪm/", "I can swim in the sea.", "أستطيع السباحة في البحر.", "أفعال"),
                v("Climb", "يتسلق", "/klaɪm/", "A cat can climb a tree.", "تستطيع القطة تسلق شجرة.", "أفعال"),
                v("Ride a bike", "يركب دراجة", "/raɪd/", "Jack can ride a bike.", "جاك يستطيع ركوب الدراجة.", "أفعال"),
                v("Touch toes", "يلمس أصابع القدم", "/tʌtʃ/", "Touch your toes!", "المس أصابع قدميك!", "أفعال"),
                v("Sing", "يغني", "/sɪŋ/", "A bird can sing.", "يستطيع الطائر أن يغني.", "أفعال"),
                v("Find / Ask", "يجد / يسأل", "/faɪnd/ /ɑːsk/", "Find Fatma's camera!", "ابحث عن كاميرا فاطمة!", "أفعال"),
                v("Camel", "جمل", "/ˈkæməl/", "A camel is big.", "الجمل كبير.", "حيوانات"),
                v("Cat / Fish / Bird", "قطة / سمكة / طائر", "/kæt/ /fɪʃ/ /bɜːrd/", "Fish can swim, birds can fly.", "السمك يسبح والطيور تطير.", "حيوانات"),
                v("Big / Small / Fast", "كبير / صغير / سريع", "/bɪɡ/ /smɔːl/", "A small cat runs fast.", "قطة صغيرة تركض بسرعة.", "صفات"),
                v("Gate / Sand / Bin", "بوابة / رمل / سلة", "/ɡeɪt/ /sænd/ /bɪn/", "Short and long vowel words.", "كلمات أصوات العلة.", "مفردات الدرس"),
                v("Maybe / Oh / But", "ربما / أوه / لكن", "/ˈmeɪbi/", "Maybe Tom has got it.", "ربما الكاميرا مع توم.", "كلمات ربط"),
                v("His / Her / My / Their", "له / لها / لي / لهم", "/hɪz/ /hɜːr/", "His bike, her camera, their house.", "دراجته، كاميرتها، منزلهم.", "ضمائر")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u3_s1",
                    titleArabic = "الدرس 1: أصوات حروف العلة القصيرة والطويلة",
                    titleEnglish = "3.1 Letters & Sounds (a, a-e, e, i, i-e, o, u)",
                    pageLabel = "Pupil's Book p.10 • Workbook p.13",
                    explanationArabic = "التمييز السمعي والإملائي بين حروف العلة القصيرة والمد الطويل بوجود (e) في آخر الكلمة.",
                    englishLines = listOf(
                        "a: man, cat, hand  |  a (all): ball, wall, tall  |  a-e: cake, gate, date" to "أصوات حرف A الثلاثة",
                        "e: red, bed, hen  |  i: in, bin, pin, sit  |  i-e: white, nine, bike, bite" to "أصوات E و I القصيرة والطويلة",
                        "o: on, dog, box, shop  |  u: bus, sun, up, run" to "أصوات O و U القصيرة"
                    ),
                    conanTipArabic = "تذكّر: حرف (e) الصامت في آخر الكلمة يغيّر نطق العلة من قصير إلى طويل!"
                ),
                YemeniLessonSection(
                    id = "u3_s2",
                    titleArabic = "الدرس 2: التعارف، العمر، والبلدان",
                    titleEnglish = "3.2 Personal Info & Countries",
                    pageLabel = "Pupil's Book pp.11–12 • Workbook pp.14–15",
                    explanationArabic = "اسأل وأجب عن الاسم والعمر والمدينة والبلد (Yemen, England, Iraq, Jordan, Egypt).",
                    englishLines = listOf(
                        "What's your name? My name's Fuad. How old are you? I'm 12." to "ما اسمك؟ اسمي فؤاد. كم عمرك؟ عمري 12.",
                        "Where are you from? I'm from Yemen. I live in Sana'a." to "من أين أنت؟ أنا من اليمن. أعيش في صنعاء.",
                        "Where is Hassan from? He is from Aden." to "من أين حسن؟ هو من عدن."
                    ),
                    conanTipArabic = "للمفرد الغائب المذكر نستخدم His name، وللمؤنث Her name."
                ),
                YemeniLessonSection(
                    id = "u3_s3",
                    titleArabic = "الدرس 3: عائلة فاطمة وقصيدة (My family and me)",
                    titleEnglish = "3.3 Fatma's Family & Poem",
                    pageLabel = "Pupil's Book pp.13–15 • Workbook pp.16–17",
                    explanationArabic = "تعرّف على أفراد عائلة فاطمة (Fuad 12, Fatma 11, Hassan 8, Amna 5) والسؤال بـ How many.",
                    englishLines = listOf(
                        "How many brothers has Fatma got? She has got two brothers." to "كم أخاً لدى فاطمة؟ لديها أخوان.",
                        "How many sisters have you got? I have got one sister." to "كم أختاً لديك؟ لدي أخت واحدة.",
                        "Mum and Dad, brother and sister, my family and me!" to "أمي وأبي، أخي وأختي، عائلتي وأنا!"
                    ),
                    conanTipArabic = "دائماً بعد How many يأتي اسم جمع (brothers / sisters / books)."
                ),
                YemeniLessonSection(
                    id = "u3_s4",
                    titleArabic = "الدرس 4: الاستطاعة والألغاز وقصة الكاميرا",
                    titleEnglish = "3.4 Ability (I can), Animal Puzzles & Camera Story",
                    pageLabel = "Pupil's Book pp.16–19 • Workbook pp.18–21",
                    explanationArabic = "التحدث عن المهارات بـ (I can / can't)، حل ألغاز الحيوانات (What is it?)، وقصة البحث عن كاميرا فاطمة.",
                    englishLines = listOf(
                        "I can swim and ride a bike, but I can't climb a wall." to "أستطيع السباحة وركوب الدراجة، لكني لا أستطيع تسلق حائط.",
                        "It is small. It can sing and fly. What is it? It's a bird!" to "هو صغير، يغني ويطير. ما هو؟ إنه طائر!",
                        "Who has got Fatma's camera? Maybe Fuad has got it!" to "من معه كاميرا فاطمة؟ ربما مع فؤاد!"
                    ),
                    conanTipArabic = "الفعل بعد can / can't يأتي دائماً مجرداً بدون s أو to."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u3_ex1",
                    lessonId = "u3_s1",
                    type = YemeniExerciseType.VOCAB_OR_PHONICS,
                    promptArabic = "أي كلمة لها نفس صوت العلة الطويل في (cake)؟",
                    questionEnglish = "Which word has the same vowel sound as 'cake'?",
                    options = listOf("cat", "ball", "gate", "man"),
                    correctAnswer = "gate",
                    explanationArabic = "cake و gate كلاهما بصوت a-e الطويل /eɪ/."
                ),
                YemeniExercise(
                    id = "u3_ex2",
                    lessonId = "u3_s2",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر صفة الملكية الصحيحة لـ Fatma:",
                    questionEnglish = "____ name is Fatma. She is eleven.",
                    options = listOf("His", "Her", "Their", "Our"),
                    correctAnswer = "Her",
                    explanationArabic = "نستخدم Her للمؤنث المفرد."
                ),
                YemeniExercise(
                    id = "u3_ex3",
                    lessonId = "u3_s3",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "أكمل السؤال عن عدد الإخوة:",
                    questionEnglish = "____ brothers has Fuad got?",
                    options = listOf("How old", "How many", "Where", "Who"),
                    correctAnswer = "How many",
                    explanationArabic = "نسأل عن العدد بـ How many متبوعةً باسم جمع."
                ),
                YemeniExercise(
                    id = "u3_ex4",
                    lessonId = "u3_s4",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الصيغة الصحيحة بعد (Can):",
                    questionEnglish = "Can a camel ____?",
                    options = listOf("swims", "swimming", "swim", "to swim"),
                    correctAnswer = "swim",
                    explanationArabic = "بعد can / can't يأتي الفعل مجرداً تماماً."
                ),
                YemeniExercise(
                    id = "u3_ex5",
                    lessonId = "u3_s3",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (أب) كما في WB ص 16:",
                    questionEnglish = "Complete the missing letters for (أب):",
                    letterMask = "f _ t _ e r",
                    missingLettersHint = "الحروف الناقصة: a, h",
                    options = listOf("father", "fother", "fater", "mother"),
                    correctAnswer = "father",
                    explanationArabic = "كلمة father تتضمن حرفي th في الوسط."
                ),
                YemeniExercise(
                    id = "u3_ex6",
                    lessonId = "u3_s4",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (يسبح) من WB ص 20:",
                    questionEnglish = "Complete the missing letters for (يسبح):",
                    letterMask = "s _ _ m",
                    missingLettersHint = "الحروف الناقصة: w, i",
                    options = listOf("swim", "swam", "swem", "sing"),
                    correctAnswer = "swim",
                    explanationArabic = "swim تكتب بحرف w ثم i."
                ),
                YemeniExercise(
                    id = "u3_ex7",
                    lessonId = "u3_s2",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة التعارف والبلد (PB ص 12):",
                    questionEnglish = "Complete the question and answer:",
                    dialogueLines = listOf(
                        "Ali" to "Where are you from, Bill?",
                        "Bill" to "____"
                    ),
                    options = listOf("I'm from England.", "Yes, I can.", "It's a camel.", "Two brothers."),
                    correctAnswer = "I'm from England.",
                    explanationArabic = "السؤال بـ Where are you from? جوابه I'm from + اسم البلد."
                ),
                YemeniExercise(
                    id = "u3_ex8",
                    lessonId = "u3_s4",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة قصة كاميرا فاطمة (PB ص 18):",
                    questionEnglish = "Complete Hassan's answer:",
                    dialogueLines = listOf(
                        "Fatma" to "Have you got my camera, Hassan?",
                        "Hassan" to "____"
                    ),
                    options = listOf("No, I haven't. Ask Fuad!", "I am twelve.", "It's in Sana'a.", "Yes, I can swim."),
                    correctAnswer = "No, I haven't. Ask Fuad!",
                    explanationArabic = "السؤال بـ Have you got...? يُجاب بـ Yes, I have / No, I haven't."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 4,
            id = "yemen7_u4",
            titleEnglish = "Unit 4: Food, Drinks, Articles & Containers",
            titleArabic = "الوحدة 4: الطعام والشراب، الأدوات، والعبوات",
            pupilBookPageRange = "ص 20–28",
            pupilStartPdfPage = 22,
            workbookPageRange = "ص 22–34",
            workbookStartPdfPage = 24,
            tutorIntroArabic = "الوحدة الرابعة تشمل جميع دروس الطعام والشراب (ص 20–28): الإعجاب وعدم الإعجاب، أدوات النكرة (a/an/some)، غير المعدود، طلبات بوب (Does Bob want...?)، العبوات الثمانية في المتجر، وقصة (Anne at the shop)، مع كامل مفردات قائمة الوحدة 4 (WB ص 86)!",
            grammarRulesArabic = listOf(
                "نضع (an) قبل المفرد الذي يبدأ بصوت متحرك (an apple, an egg, an orange)، و(a) قبل الساكن (a date, a banana).",
                "غير المعدود (milk, coffee, tea, juice, water, rice, bread, cheese, chicken, lamb, meat) يأخذ some أو عبوة.",
                "السؤال مع الجمع/المتكلم: Do you like/want...? — ومع المفرد الغائب: Does Bob want...? (بدون s في الفعل).",
                "الربط: نستخدم (and) في الإثبات، و(or) في النفي والتخيير (I haven't got a pen or a pencil)."
            ),
            vocabulary = listOf(
                v("Apple", "تفاحة", "/ˈæpəl/", "Do you want an apple?", "هل تريد تفاحة؟", "فواكه"),
                v("Banana", "موزة", "/bəˈnɑːnə/", "I like bananas.", "أحب الموز.", "فواكه"),
                v("Date", "تمرة", "/deɪt/", "Have a sweet date!", "تناول تمرة حلوة!", "فواكه"),
                v("Orange", "برتقالة", "/ˈɔːrɪndʒ/", "An orange, please.", "برتقالة من فضلك.", "فواكه"),
                v("Egg", "بيضة", "/eɡ/", "Six brown eggs, please.", "ست بيضات بنية من فضلك.", "طعام"),
                v("Bread", "خبز", "/bred/", "Some bread and cheese.", "بعض الخبز والجبن.", "طعام"),
                v("Cheese", "جبن", "/tʃiːz/", "Does Bob want cheese?", "هل يريد بوب جبناً؟", "طعام"),
                v("Rice", "أرز", "/raɪs/", "A bag of rice.", "كيس أرز.", "طعام"),
                v("Chicken", "دجاج", "/ˈtʃɪkɪn/", "Tom likes chicken.", "توم يحب الدجاج.", "لحوم"),
                v("Lamb", "لحم ضأن", "/læm/", "Rice and lamb.", "أرز ولحم ضأن.", "لحوم"),
                v("Meat", "لحم", "/miːt/", "Does he want some meat?", "هل يريد بعض اللحم؟", "لحوم"),
                v("Coffee", "قهوة", "/ˈkɒfi/", "A cup of coffee / A jar of coffee.", "فنجان قهوة / برطمان قهوة.", "مشروبات"),
                v("Tea", "شاي", "/tiː/", "A packet of tea.", "علبة شاي.", "مشروبات"),
                v("Juice", "عصير", "/dʒuːs/", "Orange juice, please.", "عصير برتقال من فضلك.", "مشروبات"),
                v("Milk", "حليب", "/mɪlk/", "A carton of milk.", "كرتون حليب.", "مشروبات"),
                v("Water", "ماء", "/ˈwɔːtər/", "A glass of water.", "كوب ماء.", "مشروبات"),
                v("Pepsi / 7-up", "بيبسي / سفن أب", "/ˈpepsi/", "A bottle of Pepsi and a can of 7-up.", "زجاجة بيبسي وعلبة سفن أب.", "مشروبات"),
                v("Cup / Glass", "فنجان / كوب", "/kʌp/ /ɡlɑːs/", "A cup of tea and a glass of juice.", "فنجان شاي وكوب عصير.", "عبوات"),
                v("Bottle / Can", "زجاجة / علبة معدنية", "/ˈbɒtəl/ /kæn/", "A bottle of water, a can of 7-up.", "زجاجة ماء وعلبة سفن أب.", "عبوات"),
                v("Jar / Carton", "برطمان / علبة كرتون", "/dʒɑːr/ /ˈkɑːrtən/", "A jar of coffee, a carton of milk.", "برطمان قهوة وكرتون حليب.", "عبوات"),
                v("Packet / Bag", "باكيت / كيس", "/ˈpækɪt/ /bæɡ/", "A packet of tea, a bag of rice.", "علبة شاي وكيس أرز.", "عبوات"),
                v("Shop", "متجر", "/ʃɒp/", "Anne is at the shop.", "آن في المتجر.", "أماكن"),
                v("Want / Like", "يريد / يحب", "/wɒnt/ /laɪk/", "I'm thirsty, I want water.", "أنا عطشان، أريد ماءً.", "أفعال"),
                v("Eat / Drink", "يأكل / يشرب", "/iːt/ /drɪŋk/", "Eat healthy food and drink water.", "كل طعاماً صحياً واشرب الماء.", "أفعال"),
                v("Thirsty", "عطشان", "/ˈθɜːrsti/", "Are you thirsty? Have some juice.", "هل أنت عطشان؟ اشرب عصيراً.", "صفات"),
                v("Please / Thank you", "من فضلك / شكراً", "/pliːz/", "Can I have tea, please? — Here you are.", "هل يمكنني أخذ شاي؟ — تفضل.", "عبارات المتجر"),
                v("Anything else?", "أي شيء آخر؟", "/ˈeniθɪŋ/", "Anything else? — No, thanks.", "هل تريد شيئاً آخر؟ — لا، شكراً.", "عبارات المتجر")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u4_s1",
                    titleArabic = "الدرس 1: الفواكه والوجبات (أحب ولا أحب + a/an)",
                    titleEnglish = "4.1 Likes, Dislikes & Offers (a / an)",
                    pageLabel = "Pupil's Book pp.20–21 • Workbook pp.22–24",
                    explanationArabic = "التعبير عمّا تحب وتكره من الفواكه والمأكولات، وعرض شيء مفرد باستخدام a أو an.",
                    englishLines = listOf(
                        "I like bananas and apples, but I don't like dates." to "أحب الموز والتفاح، لكني لا أحب التمر.",
                        "Do you want an apple or an orange? — Yes, please!" to "هل تريد تفاحة أم برتقالة؟ — نعم، من فضلك!",
                        "Do you want a cake? — No, thank you." to "هل تريد كعكة؟ — لا، شكراً."
                    ),
                    conanTipArabic = "تذكّر قاعدة الصوت المتحرك: an apple, an egg, an orange!"
                ),
                YemeniLessonSection(
                    id = "u4_s2",
                    titleArabic = "الدرس 2: الطعام غير المعدود وطلبات بوب",
                    titleEnglish = "4.2 Uncountable Food, Drink & Does Bob Want...?",
                    pageLabel = "Pupil's Book pp.22–24 • Workbook pp.25–29",
                    explanationArabic = "الأطعمة والمشروبات غير المعدودة واستخدام some، وصيغة السؤال بـ Does he/she want...?.",
                    englishLines = listOf(
                        "I'm thirsty! Do you want some tea or some juice?" to "أنا عطشان! هل تريد بعض الشاي أم العصير؟",
                        "Does Bob want some meat? Yes, he does. / No, he doesn't." to "هل يريد بوب بعض اللحم؟ نعم يريد / لا يريد.",
                        "He wants rice and chicken, not fish." to "هو يريد أرزاً ودجاجاً، لا سمكاً."
                    ),
                    conanTipArabic = "انتبه: بعد Does / doesn't نُبقي الفعل want بدون s!"
                ),
                YemeniLessonSection(
                    id = "u4_s3",
                    titleArabic = "الدرس 3: العبوات في السوبرماركت وقصة آن في المتجر",
                    titleEnglish = "4.3 Containers & Anne at the Shop",
                    pageLabel = "Pupil's Book pp.25–28 • Workbook pp.30–34",
                    explanationArabic = "ربط السوائل والمواد الغذائية بالعبوات، وحوار التسوق الكامل وقصة Anne والبيض.",
                    englishLines = listOf(
                        "a glass of water • a cup of coffee • a bottle of Pepsi • a can of 7-up" to "كوب ماء • فنجان قهوة • زجاجة بيبسي • علبة سفن أب",
                        "a jar of coffee • a carton of milk • a packet of tea • a bag of rice" to "برطمان قهوة • كرتون حليب • علبة شاي • كيس أرز",
                        "Shopkeeper: Anything else? — Anne: Yes, six brown eggs, please." to "البائع: أي شيء آخر؟ — آن: نعم، ست بيضات بنية من فضلك."
                    ),
                    conanTipArabic = "لربط اسمين في النفي نستخدم or وليس and: I don't like tea or coffee."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u4_ex1",
                    lessonId = "u4_s1",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الأداة المناسبة قبل (orange):",
                    questionEnglish = "Do you want ____ orange?",
                    options = listOf("a", "an", "some", "two"),
                    correctAnswer = "an",
                    explanationArabic = "orange مفرد وتبدأ بصوت متحرك، فنختار an."
                ),
                YemeniExercise(
                    id = "u4_ex2",
                    lessonId = "u4_s2",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الفعل الصحيح بعد (Does Bob):",
                    questionEnglish = "Does Bob ____ cheese and bread?",
                    options = listOf("wants", "want", "wanting", "to want"),
                    correctAnswer = "want",
                    explanationArabic = "بعد Does يعود الفعل للمصدر المجرد (want)."
                ),
                YemeniExercise(
                    id = "u4_ex3",
                    lessonId = "u4_s3",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "أكمل الجملة المنفية بـ (and) أم (or) — PB ص 28:",
                    questionEnglish = "I haven't got a pen ____ a pencil.",
                    options = listOf("and", "or", "but", "so"),
                    correctAnswer = "or",
                    explanationArabic = "في النفي نربط بين خيارين بكلمة or."
                ),
                YemeniExercise(
                    id = "u4_ex4",
                    lessonId = "u4_s1",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (موزة) من WB ص 22:",
                    questionEnglish = "Complete the missing letters for (موزة):",
                    letterMask = "b _ n _ n a",
                    missingLettersHint = "الحروف الناقصة: a, a",
                    options = listOf("banana", "banena", "bonana", "banan"),
                    correctAnswer = "banana",
                    explanationArabic = "تُكتب banana بثلاثة حروف a."
                ),
                YemeniExercise(
                    id = "u4_ex5",
                    lessonId = "u4_s2",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (جبن):",
                    questionEnglish = "Complete the missing letters for (جبن):",
                    letterMask = "c h _ _ s e",
                    missingLettersHint = "الحروف الناقصة: e, e",
                    options = listOf("cheese", "chease", "chiese", "chase"),
                    correctAnswer = "cheese",
                    explanationArabic = "كلمة cheese فيها حرفا ee ممدودان."
                ),
                YemeniExercise(
                    id = "u4_ex6",
                    lessonId = "u4_s3",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الأخيرة لكلمة (زجاجة) من تمرين WB ص 34:",
                    questionEnglish = "Complete the ending (-le) for (زجاجة):",
                    letterMask = "b o t t _ _",
                    missingLettersHint = "الحرفان الناقصان: l, e",
                    options = listOf("bottle", "bottel", "bottal", "botle"),
                    correctAnswer = "bottle",
                    explanationArabic = "تنتهي الكلمة بـ le مثل bottle و table."
                ),
                YemeniExercise(
                    id = "u4_ex7",
                    lessonId = "u4_s3",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة الشراء بين آن والبائع (PB ص 26):",
                    questionEnglish = "Complete Anne's polite request:",
                    dialogueLines = listOf(
                        "Shopkeeper" to "Hello! What do you want?",
                        "Anne" to "____",
                        "Shopkeeper" to "Here you are. Anything else?"
                    ),
                    options = listOf(
                        "Can I have a carton of milk, please?",
                        "No, it's under the table.",
                        "She is eleven years old.",
                        "Goodbye!"
                    ),
                    correctAnswer = "Can I have a carton of milk, please?",
                    explanationArabic = "في المتجر نطلب بأدب باستخدام Can I have..., please?."
                ),
                YemeniExercise(
                    id = "u4_ex8",
                    lessonId = "u4_s2",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل حوار العطش في البيت (PB ص 23):",
                    questionEnglish = "Complete the offer reply:",
                    dialogueLines = listOf(
                        "Tom" to "Are you thirsty? Do you want some juice?",
                        "Ali" to "____"
                    ),
                    options = listOf("Yes, please!", "No, he doesn't.", "It's a bag of rice.", "My name's Ali."),
                    correctAnswer = "Yes, please!",
                    explanationArabic = "لقبول عرض مهذب نقول Yes, please!."
                )
            )
        )
    )
}
