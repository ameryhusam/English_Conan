package com.example.data.curriculum

object YemeniWorkbookPageGuides {

    private fun n(
        titleAr: String,
        expAr: String,
        examples: List<String>,
        words: List<Pair<String, String>> = emptyList(),
        lessonId: String? = null
    ) = YemeniPageNote(
        titleArabic = titleAr,
        explanationArabic = expAr,
        spokenExamples = examples,
        keyWords = words,
        lessonId = lessonId
    )

    private val explicitPages: Map<Int, YemeniPageNote> = mapOf(
        1 to n(
            "غلاف كتاب النشاط (Workbook 1)",
            "الغلاف الرسمي لكتاب التدريبات والأنشطة (English Course for Yemen - Workbook 1). انتقل إلى الصفحة 3 لبدء تمارين الوحدة الأولى.",
            listOf("Welcome to Workbook One!"),
            listOf("Workbook" to "كتاب النشاط", "Exercise" to "تمرين")
        ),
        2 to n(
            "إرشادات الخط والكتابة الإنجليزية",
            "تعلّم كتابة الحروف بين السطور الأربعة بطريقة صحيحة ومرتبة قبل بدء تمارين الوحدة الأولى.",
            listOf("Write neatly between the four lines!"),
            listOf("Write" to "يكتب", "Line" to "سطر")
        ),
        // Unit 1 WB: PDF 3..7 (Book pp. 1..5)
        3 to n(
            "نشاط الوحدة 1 (ص 1): تتبع ونسخ الأرقام والحروف الأولى",
            "درّب يدك على كتابة الأرقام 1–10 ومطابقة الحروف المتشابهة في التمرين الأول.",
            listOf("Trace 1 to 10 and circle matching small letters b, d, p, q, s."),
            listOf("Trace" to "تتبّع", "Match" to "صِل"),
            lessonId = "u1_s2"
        ),
        4 to n(
            "نشاط الوحدة 1 (ص 2): تمييز الحروف المتشابهة وإكمال الناقص",
            "تمارين التركيز بين الحروف المتقاربة شكلاً (a/c/o/p/q و e/k/l/m/n و m/n/r/u/v) والأبجدية الكاملة.",
            listOf("Circle matching letters and complete the alphabet a–z."),
            listOf("Alphabet" to "الأبجدية", "Small" to "صغير"),
            lessonId = "u1_s1"
        ),
        5 to n(
            "نشاط الوحدة 1 (ص 3): ربط الحروف الكبيرة بالصغيرة (A–Z)",
            "تدرّب على ترتيب الأبجدية الكاملة وربط الحروف الكبيرة بالصغيرة (B->b, G->g, R->r).",
            listOf("Join Capital A–Z with small letters a–z in order."),
            listOf("Order" to "ترتيب", "Letter" to "حرف"),
            lessonId = "u1_s1"
        ),
        6 to n(
            "نشاط الوحدة 1 (ص 4): تسمية صور الأشياء والأرقام",
            "تعرّف على الكلمات الأساسية المصوّرة في تمارين الوحدة الأولى (chair, bag, bicycle, book, desk).",
            listOf("Match pictures: chair, bag, bicycle, book, desk, bus, car."),
            listOf("Circle" to "ضع دائرة", "Book" to "كتاب"),
            lessonId = "u1_s1"
        ),
        7 to n(
            "نشاط الوحدة 1 (ص 5): كتابة الكلمات المصوّرة (pen, pencil, table, rubber, ruler)",
            "درّب نفسك على كتابة مفردات الأدوات المدرسية الأولى ومطابقتها بالصور.",
            listOf("Write: pen, pencil, table, rubber, ruler, boat, phone."),
            listOf("Pen" to "قلم حبر", "Ruler" to "مسطرة", "Rubber" to "ممحاة"),
            lessonId = "u1_s2"
        ),
        // Unit 2 WB: PDF 8..14 (Book pp. 6..12)
        8 to n(
            "نشاط الوحدة 2 (ص 6): تدريبات التحية والجمع (2.1–2.3)",
            "اقرأ فقاعات الحوار وأكمل التحيات، ثم عُدّ السيارات والأقلام والكراسي باستخدام الجمع بـ (-s).",
            listOf("Count plural objects: 3 cars, 4 pencils, 6 chairs, 2 bags."),
            listOf("Good morning" to "صباح الخير", "Hello" to "مرحباً"),
            lessonId = "u2_s1"
        ),
        9 to n(
            "نشاط الوحدة 2 (ص 7): كتابة أسماء الأدوات ووسائل النقل",
            "انظر للصور وأجب عن What's this? بكتابة bus, car, plane, pen, pencil, ruler, rubber.",
            listOf("What's this? It's a pencil. It's a yellow bus."),
            listOf("Pencil" to "قلم رصاص", "Ruler" to "مسطرة"),
            lessonId = "u2_s2"
        ),
        10 to n(
            "نشاط الوحدة 2 (ص 8): تمارين الألوان وأسئلة Yes/No",
            "تدرّب على إملاء الألوان السبعة وتصحيح الجمل المنفية: No, it's red.",
            listOf("Is this blue? No, it's green."),
            listOf("Green" to "أخضر", "White" to "أبيض"),
            lessonId = "u2_s3"
        ),
        11 to n(
            "نشاط الوحدة 2 (ص 9): من يملك ماذا؟ (has got / have got — 2.9)",
            "سمِّ الصورة (camera, boat, desk) وأكمل من يملك كل غرض: البنت، الرجل، الأولاد، أو المرأة.",
            listOf("The girls have got a bag. The woman has got a camera."),
            listOf("Has got" to "يملك", "Bicycle" to "دراجة"),
            lessonId = "u2_s4"
        ),
        12 to n(
            "نشاط الوحدة 2 (ص 10): الحساب من 1–19 وأجزاء الجسم (2.10)",
            "حل مسائل الجمع والطرح الإنجليزية (1+5=6, 6+6=12, 19-6=13) ثم أجزاء الجسم.",
            listOf("Ten plus eight is eighteen. Nineteen minus six is thirteen."),
            listOf("Knee" to "ركبة", "Toes" to "أصابع القدم"),
            lessonId = "u2_s5"
        ),
        13 to n(
            "نشاط الوحدة 2 (ص 11): تمارين حروف المكان (2.12 — in / on / under)",
            "حدد أين الحقيبة والطائرة والسيارة داخل الحقيبة أو على الطاولة أو تحت الطاولة.",
            listOf("Where is the plane? It's in the bag. The car is under the table."),
            listOf("Under" to "تحت", "On" to "على", "In" to "في"),
            lessonId = "u2_s6"
        ),
        14 to n(
            "نشاط الوحدة 2 (ص 12): مراجعة وإملاء 15 كلمة مصوّرة (2.14–2.15)",
            "أكمل الجمل بـ has got / have got / is / are واكتب إملاء الـ 15 كلمة المصوّرة في نهاية الوحدة.",
            listOf("He has got a camera. They have got two bikes. Spell all 15 words!"),
            listOf("Window" to "نافذة", "Board" to "سبورة"),
            lessonId = "u2_s6"
        ),
        // Unit 3 WB: PDF 15..23 (Book pp. 13..21)
        15 to n(
            "نشاط الوحدة 3 (ص 13): فك الحروف وإكمال كلمات الأصوات (3.1)",
            "رتّب الحروف المتفرقة وأكمل الكلمات: man, hand, ball, wall, cake, plane.",
            listOf("Read and write: man, hand, ball, wall, cake, plane."),
            listOf("Gate" to "بوابة", "Wall" to "حائط"),
            lessonId = "u3_s1"
        ),
        16 to n(
            "نشاط الوحدة 3 (ص 14): إكمال الاسم والعمر (His / Her / pen / pencil)",
            "درّب نفسك على كتابة بطاقة التعارف وتبديل His / Her وإملاء pen و pencil.",
            listOf("His name is Tom. He is eleven. He is from England."),
            listOf("Name" to "اسم", "His" to "له", "Her" to "لها"),
            lessonId = "u3_s2"
        ),
        17 to n(
            "نشاط الوحدة 3 (ص 15): البلدان والمدن (3.5 — Yemen, England, Iraq)",
            "أكمل الجمل بأسماء البلدان والمدن: Sana'a, Aden, England, Cairo, Amman, Baghdad.",
            listOf("Where is Fatma from? She is from Yemen."),
            listOf("Yemen" to "اليمن", "England" to "إنجلترا"),
            lessonId = "u3_s2"
        ),
        18 to n(
            "نشاط الوحدة 3 (ص 16): عائلة فاطمة (3.8 — Fatma's family)",
            "اقرأ الفقرة وأجب: كم أخاً وأختاً لدى فاطمة ومن هما فؤاد وحسن وآمنة مع إملاء العائلة.",
            listOf("Amna is Fatma's sister. Fuad and Hassan are Fatma's brothers."),
            listOf("Father" to "أب", "Mother" to "أم", "Sister" to "أخت"),
            lessonId = "u3_s3"
        ),
        19 to n(
            "نشاط الوحدة 3 (ص 17): الاختصارات والأعمار (3.9–3.10)",
            "اربط الاختصارات بأصلها (isn't = is not, aren't = are not, I've got = I have got, He's = He has/is).",
            listOf("He's got a camera. I'm eleven. They aren't brothers."),
            listOf("How many" to "كم عدد", "Family" to "عائلة"),
            lessonId = "u3_s3"
        ),
        20 to n(
            "نشاط الوحدة 3 (ص 18): الاستطاعة والنفي (can / can't / hasn't got)",
            "انظر للجدول وأجب عن أسئلة Can he/she...? و hasn't got / haven't got.",
            listOf("Can Tom ride a bike? Yes, he can."),
            listOf("Can" to "يستطيع", "Climb" to "يتسلق"),
            lessonId = "u3_s4"
        ),
        21 to n(
            "نشاط الوحدة 3 (ص 19): قدرات الحيوانات وتمرين (can / can not — 3.13)",
            "اكتب جملاً تقارن بين قدرات الجمل والسمكة والقطة والطائر.",
            listOf("Fish can swim, but camels can not fly."),
            listOf("Camel" to "جمل", "Bird" to "طائر"),
            lessonId = "u3_s4"
        ),
        22 to n(
            "نشاط الوحدة 3 (ص 20): ترتيب جمل قصة كاميرا فاطمة (3.14)",
            "أعد ترتيب الكلمات لتكوين الجمل الأربع الصحيحة لقصة كاميرا فاطمة الضائعة.",
            listOf("Fatma can not find her camera. Her small sister has got it."),
            listOf("Find" to "يجد", "Ask" to "يسأل"),
            lessonId = "u3_s4"
        ),
        23 to n(
            "نشاط الوحدة 3 (ص 21): القوافي والألوان المخفية (3.15)",
            "وصّل الكلمات المتقافية (sun/run, she/he/me/we, ball/wall/small, look/book) واكتشف الألوان السبعة المخفية.",
            listOf("Find hidden colours: red, green, blue, white, brown, black, yellow!"),
            listOf("Swim" to "يسبح", "Rhyme" to "قافية"),
            lessonId = "u3_s1"
        ),
        // Unit 4 WB: PDF 24..36 (Book pp. 22..34)
        24 to n(
            "نشاط الوحدة 4 (ص 22): إملاء الفواكه وتمرين (apples, bananas, cakes, dates — 4.2)",
            "أكمل إملاء banana, apple, date, orange واكتب عمّا تحبه وما لا تحبه.",
            listOf("I like bananas and apples. I don't like dates."),
            listOf("Banana" to "موزة", "Date" to "تمرة"),
            lessonId = "u4_s1"
        ),
        25 to n(
            "نشاط الوحدة 4 (ص 23): تدريب (a) قبل الساكن و (an) قبل المتحرك",
            "ضع الأداة الصحيحة قبل كل مفرد معدود في القائمة.",
            listOf("an apple, an egg, an orange, a cake, a banana."),
            listOf("Egg" to "بيضة", "Orange" to "برتقالة"),
            lessonId = "u4_s1"
        ),
        26 to n(
            "نشاط الوحدة 4 (ص 24): أسئلة العرض والرد المهذب",
            "تدرّب على كتابة الحوار القصير: Do you want...? Yes, please / No, thank you.",
            listOf("Do you want an apple? Yes, please!"),
            listOf("Please" to "من فضلك", "Want" to "يريد"),
            lessonId = "u4_s1"
        ),
        27 to n(
            "نشاط الوحدة 4 (ص 25): تصنيف المعدود وغير المعدود (a/an vs some)",
            "ميّز السوائل والأطعمة غير المعدودة (milk, tea, rice, bread) التي نضع معها some.",
            listOf("some milk, some rice, some bread and cheese."),
            listOf("Milk" to "حليب", "Bread" to "خبز"),
            lessonId = "u4_s2"
        ),
        28 to n(
            "نشاط الوحدة 4 (ص 26): ماذا يريد وماذا يحب بوب؟ (4.8 — want/wants)",
            "استخدم want/wants و like/likes و doesn't like حسب الفاعل.",
            listOf("Does Bob want cheese? Yes, he wants some cheese."),
            listOf("Cheese" to "جبن", "Chicken" to "دجاج"),
            lessonId = "u4_s2"
        ),
        29 to n(
            "نشاط الوحدة 4 (ص 27): تكوين جمل عن الوجبات",
            "تذكّر حذف s من الفعل بعد doesn't عند كتابة الجمل المنفية.",
            listOf("He wants meat, but he doesn't want fish."),
            listOf("Meat" to "لحم", "Lamb" to "لحم ضأن"),
            lessonId = "u4_s2"
        ),
        30 to n(
            "نشاط الوحدة 4 (ص 28): أصوات (p/b/d/br/c/ch) وترتيب الحروف (4.10)",
            "رتّب حروف camera, desk, chair, brown, brother, board وبناء شجرة الكلمات.",
            listOf("Unscramble: a-r-e-c-m-a -> camera; h-c-i-a-r -> chair."),
            listOf("Chair" to "كرسي", "Brother" to "أخ"),
            lessonId = "u4_s2"
        ),
        31 to n(
            "نشاط الوحدة 4 (ص 29): الكلمات المخفية والعبوات (4.11)",
            "استخرج الكلمات المخفية (milk, tea, Pepsi, bottle, glass, cup) وركّب عروضاً مهذبة.",
            listOf("A cup of tea, a glass of milk, a bottle of Pepsi, please!"),
            listOf("Juice" to "عصير", "Coffee" to "قهوة"),
            lessonId = "u4_s3"
        ),
        32 to n(
            "نشاط الوحدة 4 (ص 30): توصيل العبوات الثمانية بالمشروبات",
            "صِل كل وعاء بمحتواه: cup of coffee، bottle of Pepsi، carton of milk، packet of tea.",
            listOf("a glass of water, a can of 7-up, a jar of coffee, a bag of rice."),
            listOf("Carton" to "كرتون", "Packet" to "باكيت"),
            lessonId = "u4_s3"
        ),
        33 to n(
            "نشاط الوحدة 4 (ص 31): إملاء أسماء العبوات والقوافي (4.14)",
            "طابق القوافي: cheese/he's/please، shop/hop، jar/car/are، egg/leg، do/you/blue.",
            listOf("cheese rhymes with please; shop rhymes with hop!"),
            listOf("Bottle" to "زجاجة", "Jar" to "برطمان"),
            lessonId = "u4_s3"
        ),
        34 to n(
            "نشاط الوحدة 4 (ص 32): استكمال حوار البائع والمشتري (Anne at the shop)",
            "أكمل الفراغات في المحادثة بين آن وصاحب المتجر بعبارات الشراء المهذبة.",
            listOf("Can I have six brown eggs, please? Here you are."),
            listOf("Shop" to "متجر", "Anything else" to "أي شيء آخر"),
            lessonId = "u4_s3"
        ),
        35 to n(
            "نشاط الوحدة 4 (ص 33): تمرين (a / an / some) مع 14 اسماً والربط بـ and / or (4.15)",
            "صنّف 14 كلمة طعام وشراب بين a (مثل a date)، و an (مثل an orange)، و some (مثل some coffee/lamb/bread).",
            listOf("a date, an egg, an orange, some coffee, some cheese, some chicken."),
            listOf("And" to "و", "Or" to "أو"),
            lessonId = "u4_s3"
        ),
        36 to n(
            "نشاط الوحدة 4 (ص 34): نهايات (-er) و (-le) في آخر الكلمات",
            "تمرين صوتي وإملائي مهم: أكمل النهايات ruler, rubber, brother و bottle, table, apple.",
            listOf("rul-er, rubb-er, moth-er  •  bott-le, tab-le, app-le."),
            listOf("Bottle" to "زجاجة", "Table" to "طاولة"),
            lessonId = "u4_s3"
        ),
        // Unit 5 WB: PDF 37..48 (Book pp. 35..46)
        37 to n(
            "نشاط الوحدة 5 (ص 35): كتابة أفعال الروتين الصباحي",
            "تدرّب على كتابة عبارات النظافة: wash my face, brush my teeth, clean my shoes.",
            listOf("I wash my face and brush my teeth."),
            listOf("Wash" to "يغسل", "Brush" to "يفرّش"),
            lessonId = "u5_s1"
        ),
        38 to n(
            "نشاط الوحدة 5 (ص 36): العشرات والحساب (+, -, ×, ÷ — 5.2)",
            "أكمل العمليات الحسابية بالعشرات كتابةً: ten, twenty, thirty, forty ... a hundred.",
            listOf("Forty plus thirty equals seventy!"),
            listOf("Forty" to "أربعون", "Seventy" to "سبعون"),
            lessonId = "u5_s2"
        ),
        39 to n(
            "نشاط الوحدة 5 (ص 37): ترتيب الأيام السبعة واختصاراتها (5.3)",
            "رتّب الأيام 1–7 وطابقها باختصاراتها: Sat., Sun., Mon., Tue., Wed., Thur., Fri.",
            listOf("Saturday (Sat.), Sunday (Sun.), Wednesday (Wed.), Thursday (Thur.)."),
            listOf("Wednesday" to "الأربعاء", "Thursday" to "الخميس"),
            lessonId = "u5_s1"
        ),
        40 to n(
            "نشاط الوحدة 5 (ص 38): مراجعة أيام العطلة واستخدام on (5.5)",
            "اربط الأنشطة بالأيام واكتب الجملة: I don't come to school on Friday.",
            listOf("I don't come to school on Friday."),
            listOf("Friday" to "الجمعة", "Visit" to "يزور"),
            lessonId = "u5_s1"
        ),
        41 to n(
            "نشاط الوحدة 5 (ص 39): الجمع العادي والشاذ (5.6)",
            "درّب نفسك على الجمع بـ s (cars, cups)، وبـ es (watches, boxes, glasses, buses)، والشاذ (2 men, 3 women, 4 fish).",
            listOf("two men, three women, four fish, five watches, six buses."),
            listOf("Men" to "رجال", "Women" to "نساء"),
            lessonId = "u5_s4"
        ),
        42 to n(
            "نشاط الوحدة 5 (ص 40): كتابة الساعات والأرقام one..twelve (5.7–5.8)",
            "اكتب الأرقام one إلى twelve واقرأ الوقت بالضبط (o'clock).",
            listOf("What's the time? It's nine o'clock."),
            listOf("Thursday" to "الخميس", "O'clock" to "تماماً"),
            lessonId = "u5_s2"
        ),
        43 to n(
            "نشاط الوحدة 5 (ص 41): روتين علي وتوم بالمفرد الغائب (5.9)",
            "اكتب جملاً بالمضارع البسيط مع الشخص الثالث (Ali gets up at 6 / goes to school at 7 / comes home at 1).",
            listOf("Ali gets up at 6 o'clock and goes to school at 7."),
            listOf("Gets up" to "يستيقظ", "Goes" to "يذهب"),
            lessonId = "u5_s3"
        ),
        44 to n(
            "نشاط الوحدة 5 (ص 42): التمييز الصوتي لحرفي (th) المجهور والمهموس (5.10)",
            "صنّف صوت ذ (the, this, that, mother) مقابل صوت ث (thanks, thing, thirsty, Thursday, three, teeth).",
            listOf("father / mother / they vs three / teeth / Thursday / thirsty."),
            listOf("Teeth" to "أسنان", "Thirsty" to "عطشان"),
            lessonId = "u5_s3"
        ),
        45 to n(
            "نشاط الوحدة 5 (ص 43): عبارات أنشطة ما بعد المدرسة (5.11)",
            "طابق كل فعل بمكمّله: play football, help my mother, read books, go swimming/shopping, visit friends, watch TV, do homework, listen to cassettes.",
            listOf("After school, Anne reads books and helps her mother."),
            listOf("Homework" to "واجب", "Listen" to "يستمع"),
            lessonId = "u5_s4"
        ),
        46 to n(
            "نشاط الوحدة 5 (ص 44): أصوات (ee / ea) وترتيب جمل ما بعد المدرسة (5.12)",
            "فرّق بين مد /iː/ في (cheese, green, teeth, read, clean) وقصير /e/ في (bread, breakfast, head)، ورتّب جمل Anne و Tom.",
            listOf("After school Anne reads books. Tom and Bill play football."),
            listOf("Bread" to "خبز", "Clean" to "ينظف"),
            lessonId = "u5_s4"
        ),
        47 to n(
            "نشاط الوحدة 5 (ص 45): تمارين الجمع والمراجعة",
            "راجع الأعداد والأيام وقاعدة s/es للغائب والجمع الشاذ.",
            listOf("One man -> two men. Ali watches TV and washes his face."),
            listOf("Watch TV" to "يشاهد التلفاز", "Wash" to "يغسل"),
            lessonId = "u5_s3"
        ),
        48 to n(
            "نشاط الوحدة 5 (ص 46): قطعة عائشة والتعبير الكتابي (5.15)",
            "اقرأ بطاقة عائشة (Aisha is 11. She is from Egypt. 1 brother, 2 sisters. Helps her mother every day) ثم اكتب عن نفسك.",
            listOf("Aisha is eleven. She is from Egypt and helps her mother every day."),
            listOf("After school" to "بعد المدرسة", "Shopping" to "تسوق"),
            lessonId = "u5_s4"
        ),
        // Unit 6 WB: PDF 49..59 (Book pp. 47..57)
        49 to n(
            "نشاط الوحدة 6 (ص 47): كتابة جمل المضارع المستمر في البيت (6.2)",
            "أكمل الجمل بـ is / are + V-ing لوصف ماذا يفعلون الآن: reading a book, talking to her mother, eating apples, playing football.",
            listOf("He is reading a book. They are eating apples."),
            listOf("Watching" to "يشاهد", "Playing" to "يلعب"),
            lessonId = "u6_s1"
        ),
        50 to n(
            "نشاط الوحدة 6 (ص 48): أسئلة النفي والإثبات في المضارع المستمر",
            "حوّل الجملة إلى سؤال بوضع Is / Are في البداية وأجب بإجابة قصيرة.",
            listOf("Is Mrs White drinking coffee? Yes, she is."),
            listOf("Drinking" to "يشرب", "Talking" to "يتحدث"),
            lessonId = "u6_s1"
        ),
        51 to n(
            "نشاط الوحدة 6 (ص 49): حروف الأماكن وترتيب جمل المضارع المستمر (6.4)",
            "رتّب: I am listening to cassettes / Anne is doing her homework / The boys are helping their father، وميّز at/in.",
            listOf("at the beach / at school / at home / in the park."),
            listOf("Beach" to "شاطئ", "Supermarket" to "سوبرماركت"),
            lessonId = "u6_s2"
        ),
        52 to n(
            "نشاط الوحدة 6 (ص 50): حروف الجر مع الأماكن وأغنية حسن",
            "ميز بين الأماكن التي تأخذ at وتلك التي تأخذ in في تمارين الكتاب.",
            listOf("Hassan is in the park; Anne is at home."),
            listOf("Park" to "حديقة", "Sea" to "بحر"),
            lessonId = "u6_s2"
        ),
        53 to n(
            "نشاط الوحدة 6 (ص 51): أسماء الملابس وألوانها",
            "لوّن واكتب جملتين تصفان ما يرتديه الولد والبنت باستخدام is wearing.",
            listOf("He is wearing a white shirt and blue trousers."),
            listOf("Trousers" to "بنطال", "Dress" to "فستان", "Skirt" to "تنورة"),
            lessonId = "u6_s3"
        ),
        54 to n(
            "نشاط الوحدة 6 (ص 52): مقاطع البداية (tr/dr/bl/sh) والأصوات (6.7)",
            "صنّف: trousers/tea، dress/drink، blouse/belt، shirt/sock/shoe/wash/brush.",
            listOf("skirt and socks vs shirt and shoes; wash and brush."),
            listOf("Shirt" to "قميص", "Shoes" to "حذاء", "Socks" to "جوارب"),
            lessonId = "u6_s3"
        ),
        55 to n(
            "نشاط الوحدة 6 (ص 53): يحب ولا يحب (6.10 — Ali, Salwa, Fuad) والتصنيف (6.11)",
            "اكتب جملاً: Ali likes playing football، Salwa doesn't like shopping، ثم صنّف الكلمات في 4 مجموعات.",
            listOf("Salwa likes watching TV. Fuad doesn't like washing the car."),
            listOf("Pastime" to "هواية", "Favourite" to "مفضل"),
            lessonId = "u6_s3"
        ),
        56 to n(
            "نشاط الوحدة 6 (ص 54): قواعد إملاء (-ing) الأربعة (6.14)",
            "صنّف الأفعال في 4 مجموعات: playing/going، having/coming/riding (حذف e)، swimming/running/sitting (مضاعفة)، cleaning/eating.",
            listOf("having, taking, coming, sitting, running, shopping."),
            listOf("Having" to "يتناول", "Sitting" to "يجلس", "Running" to "يركض"),
            lessonId = "u6_s4"
        ),
        57 to n(
            "نشاط الوحدة 6 (ص 55): أسئلة قصة فاطمة وسلوى وأحمد",
            "أجب عن أسئلة الفهم حول النقود الضائعة وماذا اشترت سلوى.",
            listOf("Salwa is buying a blue dress with her money."),
            listOf("Buying" to "يشتري", "Money" to "نقود"),
            lessonId = "u6_s4"
        ),
        58 to n(
            "نشاط الوحدة 6 (ص 56): علامات الترقيم (Capital letters, ', ?, . — 6.15)",
            "صحّح 4 جمل كاملة: Fuad and Hassan are Fatma's brothers. / What's the time, please? It's four o'clock.",
            listOf("Fatma wants some rice, some bread and some cheese."),
            listOf("Question mark" to "علامة استفهام", "Capital" to "حرف كبير"),
            lessonId = "u6_s4"
        ),
        59 to n(
            "نشاط الوحدة 6 (ص 57): لغز الكلمات المتقاطعة للملابس (6.15)",
            "أكمل شبكة الكلمات المتقاطعة لأسماء الملابس: dress, trousers, skirt, sweater, shirt, belt.",
            listOf("Crossword clues: dress, trousers, skirt, sweater, shirt, belt."),
            listOf("Belt" to "حزام", "Blouse" to "بلوزة"),
            lessonId = "u6_s3"
        ),
        // Unit 7 WB: PDF 60..75 (Book pp. 58..73)
        60 to n(
            "نشاط الوحدة 7 (ص 58): الأعداد الترتيبية والشقق (7.1–7.2)",
            "حدّد الطابق الصحيح (1st–5th): Fatma 1st, Amna 2nd, Najeeb 3rd, Ali 4th.",
            listOf("Fatma lives on the first floor. Najeeb lives on the third floor."),
            listOf("First" to "الأول", "Third" to "الثالث"),
            lessonId = "u7_s2"
        ),
        61 to n(
            "نشاط الوحدة 7 (ص 59): أنشطة عائلة سلوى في الغرف (7.3)",
            "أكمل ما يفعله علي وأحمد وعائشة وسميرة وسلوى في كل غرفة بالمنزل.",
            listOf("Ali is reading a book. Aisha is drinking a Pepsi. Ahmed is cleaning his shoes."),
            listOf("Living room" to "غرفة المعيشة", "Bedroom" to "غرفة النوم"),
            lessonId = "u7_s3"
        ),
        62 to n(
            "نشاط الوحدة 7 (ص 60): مقاعد الصف (next to / in front of / behind — 7.4)",
            "استخدم خريطة مقاعد الطالبات: Salwa next to Aisha، Amna in front of Salwa، Sameera behind Fatma.",
            listOf("Amna sits in front of Salwa. Sameera sits behind Fatma."),
            listOf("Next to" to "بجانب", "In front of" to "أمام", "Behind" to "خلف"),
            lessonId = "u7_s4"
        ),
        63 to n(
            "نشاط الوحدة 7 (ص 61): غرفة جاك وترتيب جمل الأثاث (7.5–7.6)",
            "رتّب جمل الأثاث: The lamp is behind the sofa / The small table is in front of the sofa / The cassettes are on the shelf.",
            listOf("There is a lamp behind the sofa. The cassettes are on the shelf."),
            listOf("Sofa" to "أريكة", "Lamp" to "مصباح", "Shelf" to "رف"),
            lessonId = "u7_s1"
        ),
        64 to n(
            "نشاط الوحدة 7 (ص 62): الأثاث والأعداد الترتيبية 1st–7th",
            "راجع كتابة fifth و sixth و seventh وحدّد مواقع قطع الأثاث في المنزل.",
            listOf("1st first, 2nd second, 3rd third, 4th fourth, 5th fifth, 6th sixth, 7th seventh."),
            listOf("Fifth" to "الخامس", "Armchair" to "كرسي مريح"),
            lessonId = "u7_s2"
        ),
        65 to n(
            "نشاط الوحدة 7 (ص 63): هناك / يوجد للمفرد والجمع (There is / are)",
            "ميّز متى نستخدم There is للمفرد ومتى نستخدم There are للجمع وأجب عن Is there / Are there.",
            listOf("Is there a stereo in Jack's room? Yes, there is."),
            listOf("Curtains" to "ستائر", "Carpet" to "سجادة"),
            lessonId = "u7_s1"
        ),
        66 to n(
            "نشاط الوحدة 7 (ص 64): أصوات (s / sh / ch) وقصة الهاتف (7.9)",
            "صنّف وأكمل الحروف: shelf, shoe, chair, sofa, cushion, kitchen, fish, watch.",
            listOf("s: sofa | sh: shelf, shoe, cushion, fish | ch: chair, kitchen, watch."),
            listOf("Kitchen" to "مطبخ", "Cushion" to "وسادة"),
            lessonId = "u7_s3"
        ),
        67 to n(
            "نشاط الوحدة 7 (ص 65): أيام الأسبوع بالأعداد الترتيبية (7.10)",
            "اربط اليوم بترتيبه: Saturday is the first day ... Friday is the seventh day.",
            listOf("Saturday is the 1st day; Friday is the 7th day of the week."),
            listOf("Telephone" to "هاتف", "Seventh" to "السابع"),
            lessonId = "u7_s2"
        ),
        68 to n(
            "نشاط الوحدة 7 (ص 66): أسئلة المكالمة الهاتفية وعائلة تيم",
            "أكمل محادثة الهاتف المهذبة وحدّد من ردّ على الاتصال.",
            listOf("Hello, can I speak to Tim? Wait a minute, please."),
            listOf("Stairs" to "درج", "Ringing" to "يرن"),
            lessonId = "u7_s3"
        ),
        69 to n(
            "نشاط الوحدة 7 (ص 67): مراجعة غرف المنزل والأنشطة",
            "اكتب أين يوجد كل فرد في المنزل وماذا يفعل الآن.",
            listOf("Mum is in the kitchen. Dad is in the living room."),
            listOf("Hall" to "صالة", "Bathroom" to "حمام"),
            lessonId = "u7_s3"
        ),
        70 to n(
            "نشاط الوحدة 7 (ص 68): لغز خريطة الشارع وأصوات (fr/fl/st/str — 7.12)",
            "حدد أين منزل حسن وآمنة وسلوى وفؤاد بالنسبة للمخبز والسوبرماركت، ثم أكمل floor/front/flat/street/stairs/stereo.",
            listOf("Hassan's house is behind the bakery. Fuad lives next to the bookshop."),
            listOf("Street" to "شارع", "Bakery" to "مخبز", "Flat" to "شقة"),
            lessonId = "u7_s4"
        ),
        71 to n(
            "نشاط الوحدة 7 (ص 69): وصف المباني والمواقع في المدينة",
            "أجب عن أسئلة الموقع بين المسجد والبنك ومكتب البريد والمستشفى.",
            listOf("Where is the hospital? It is behind the mosque."),
            listOf("Mosque" to "مسجد", "Hospital" to "مستشفى"),
            lessonId = "u7_s4"
        ),
        72 to n(
            "نشاط الوحدة 7 (ص 70): ترتيب جمل القصة والشراء (7.14)",
            "رتّب: Kim wants to buy some bread / She wants to go to Fatma's flat on Friday / Is Fatma's flat on the sixth floor?",
            listOf("Is Fatma's flat on the sixth floor?"),
            listOf("Bookshop" to "مكتبة كتب", "Restaurant" to "مطعم"),
            lessonId = "u7_s4"
        ),
        73 to n(
            "نشاط الوحدة 7 (ص 71): تصنيف الأثاث (F) والمباني (B) وأصوات (oo/ou/ow — 7.15)",
            "فرّق بين الأثاث (F) والمباني (B)، وبين أصوات oo/ou/ow في bookshop, bedroom, house, blouse, town, down.",
            listOf("oo: bookshop, school | ou: house, blouse | ow: town, down."),
            listOf("Bank" to "بنك", "Police station" to "مركز الشرطة"),
            lessonId = "u7_s4"
        ),
        74 to n(
            "نشاط الوحدة 7 (ص 72): مراجعة مواضع المباني وأين نشتري",
            "اربط كل سلعة بالمتجر الصحيح (خبز->bakery، كتب->bookshop، طعام->restaurant).",
            listOf("Where can I buy fresh bread? At the bakery next to the bank."),
            listOf("Supermarket" to "سوبرماركت", "Post office" to "بريد"),
            lessonId = "u7_s4"
        ),
        75 to n(
            "نشاط الوحدة 7 (ص 73): التقييم النهائي للوحدة السابعة",
            "تدريب شامل يجمع الأعداد الترتيبية، الأثاث، الغرف، وخريطة الشارع.",
            listOf("There are two cushions on the sofa on the second floor."),
            listOf("Flat" to "شقة", "Between" to "بين"),
            lessonId = "u7_s4"
        ),
        // Unit 8 WB: PDF 76..85 (Book pp. 74..83)
        76 to n(
            "نشاط الوحدة 8 (ص 74): هل فعلت أمس؟ (8.2 — Did you...?)",
            "تدرّب على السؤال في الماضي بـ Did you...? والإجابة القصيرة بـ Yes, I did أو No, I didn't.",
            listOf("Did you help your mother yesterday? Yes, I did. / No, I didn't."),
            listOf("Did" to "هل في الماضي", "Yesterday" to "أمس"),
            lessonId = "u8_s1"
        ),
        77 to n(
            "نشاط الوحدة 8 (ص 75): الأفعال الثمانية المخفية والماضي المنتظم (8.5)",
            "استخرج الأفعال من الشبكة: pray, work, visit, phone, drive, buy, have, read واكتب ماضيها.",
            listOf("pray->prayed, work->worked, visit->visited, phone->phoned."),
            listOf("Prayed" to "صلّى", "Visited" to "زار"),
            lessonId = "u8_s1"
        ),
        78 to n(
            "نشاط الوحدة 8 (ص 76): جدول الأفعال المنتظمة والشاذة في الماضي (8.8)",
            "أكمل الجدول: المنتظم (played, phoned, hopped, walked, visited, lived, watched) والشاذ (hear->heard, come->came, do->did, buy->bought, see->saw, run->ran).",
            listOf("go->went, buy->bought, see->saw, come->came, have->had, hear->heard."),
            listOf("Bought" to "اشترى", "Went" to "ذهب", "Heard" to "سمع"),
            lessonId = "u8_s2"
        ),
        79 to n(
            "نشاط الوحدة 8 (ص 77): أين كنت؟ + قصة دراجة توم (8.9–8.10)",
            "استخدم was/were للإجابة عن أين كنت أمس، وحل أسئلة صح وخطأ وترتيب قصة توم وآن وبيل.",
            listOf("Where were you yesterday? Bill has got Tom's bicycle. Anne had a 7-up."),
            listOf("Was" to "كان", "Were" to "كانوا"),
            lessonId = "u8_s2"
        ),
        80 to n(
            "نشاط الوحدة 8 (ص 78): تمارين المطعم (At the restaurant — sandwich & burger)",
            "أكمل محادثة الزبون والنادل في المطعم بالطلب المهذب والرد السليم.",
            listOf("An egg sandwich and an orange juice, please."),
            listOf("Sandwich" to "شطيرة", "Burger" to "برجر"),
            lessonId = "u8_s3"
        ),
        81 to n(
            "نشاط الوحدة 8 (ص 79): الاقتراحات بـ (Let's + المصدر) والقبول/الرفض",
            "كوّن اقتراحات ليوم العطلة واختر الرد المناسب (Yes, great! أو Sorry, it's terrible weather).",
            listOf("Let's go to the park! — Yes, great!"),
            listOf("Let's" to "هيا بنا", "Terrible" to "سيئ جداً"),
            lessonId = "u8_s3"
        ),
        82 to n(
            "نشاط الوحدة 8 (ص 80): أغنية في طريقي إلى المدرسة والأفعال الشاذة",
            "راجع تصاريف heard, saw, ran, gave أثناء متابعة أحداث الأغنية.",
            listOf("All on my way to school, I heard a bird and ran fast."),
            listOf("Ran" to "ركض", "Gave" to "أعطى"),
            lessonId = "u8_s4"
        ),
        83 to n(
            "نشاط الوحدة 8 (ص 81): مراجعة مقارنة الأزمنة الثلاثة",
            "فرّق بين كل يوم (every day) والآن (now) وأمس (yesterday) في جمل متكاملة.",
            listOf("Every day Ali walks; now he is walking; yesterday he walked."),
            listOf("Today" to "اليوم", "Now" to "الآن"),
            lessonId = "u8_s4"
        ),
        84 to n(
            "نشاط الوحدة 8 (ص 82): فقرة ماذا فعلت في عطلة الأسبوع",
            "اكتب أربع جمل بالماضي عن زيارتك للمزرعة أو المسجد أو أصدقائك.",
            listOf("Last Friday I prayed at the mosque and visited my uncle's farm."),
            listOf("Farm" to "مزرعة", "Last Friday" to "الجمعة الماضية"),
            lessonId = "u8_s4"
        ),
        85 to n(
            "نشاط الوحدة 8 (ص 83): المراجعة النهائية قبل قائمة الكلمات",
            "اختبار مراجعة نهائي لجميع قواعد كتاب الصف السابع قبل قائمة المفردات الأبجدية.",
            listOf("Did Tom buy a blue bike yesterday? Yes, he did!"),
            listOf("Review" to "مراجعة", "Hungry" to "جائع"),
            lessonId = "u8_s4"
        ),
        // Word List & Back Cover: PDF 86..98
        86 to n(
            "قائمة المفردات الأبجدية (A–B) — WB ص 84",
            "راجع جميع كلمات الصف السابع التي تبدأ بـ A و B مع معانيها وأرقام وحداتها.",
            listOf("armchair, apple, bag, bakery, banana, bank, beach, bicycle."),
            listOf("Alphabet" to "الأبجدية", "Word list" to "قائمة الكلمات")
        ),
        98 to n(
            "الغلاف الخلفي لكتاب النشاط",
            "هذا هو الغلاف الخلفي الرسمي لكتاب النشاط! انتقل إلى تبويب «تمارين الدرس والنشاط» لاختبار إتقانك للمنهج كاملاً.",
            listOf("Well done! You completed the whole Yemeni Grade 7 Workbook!"),
            listOf("Review" to "مراجعة", "Success" to "نجاح")
        )
    )

    fun noteForPage(pdfPageNumber: Int, unit: com.example.domain.model.YemeniUnit): YemeniPageNote {
        explicitPages[pdfPageNumber]?.let { return it }

        return if (pdfPageNumber in 86..97) {
            val letterGroup = when (pdfPageNumber) {
                86 -> "A – B"
                87 -> "C – D"
                88 -> "E – F"
                89 -> "G – H"
                90 -> "I – L"
                91 -> "M – O"
                92 -> "P – R"
                93 -> "S"
                94 -> "T – W"
                95 -> "W – Y"
                96 -> "قائمة الأفعال"
                else -> "ملحق المراجعة"
            }
            n(
                "قائمة المفردات الأبجدية ($letterGroup) — WB ص ${pdfPageNumber - 2}",
                "تحتوي هذه الصفحة على كلمات كتاب الصف السابع المصنفة أبجدياً ($letterGroup) مع رقم الوحدة. استمع للنطق وأضف الكلمات الصعبة لقاموسك.",
                listOf("Review alphabetical vocabulary group $letterGroup."),
                listOf("Word list" to "قائمة المفردات", "Dictionary" to "قاموس", "Review" to "مراجعة"),
                lessonId = null
            )
        } else {
            n(
                "تمارين ${unit.titleArabic} (ص $pdfPageNumber)",
                unit.tutorIntroArabic,
                unit.workbookExercises.take(2).map { it.questionEnglish },
                unit.vocabulary.take(4).map { it.english to it.arabic },
                lessonId = unit.sections.firstOrNull()?.id
            )
        }
    }
}
