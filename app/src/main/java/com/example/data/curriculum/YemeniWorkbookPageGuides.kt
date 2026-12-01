package com.example.data.curriculum

object YemeniWorkbookPageGuides {

    private fun n(
        titleAr: String,
        expAr: String,
        examples: List<String>,
        words: List<Pair<String, String>> = emptyList()
    ) = YemeniPageNote(titleAr, expAr, examples, words)

    private val explicitPages: Map<Int, YemeniPageNote> = mapOf(
        1 to n(
            "غلاف كتاب النشاط (Workbook 1)",
            "الغلاف الرسمي لكتاب التدريبات والأنشطة (English Course for Yemen - Workbook 1). هنا تطبق ما تعلمته في كل وحدة بالكتابة والإملاء.",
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
            "نشاط الوحدة 1 (ص 1): تتبع ونسخ الحروف (A–M)",
            "درّب يدك على اتجاه رسم الحروف الكبيرة والصغيرة من A حتى M ومطابقة كل حرف كبير مع شكله الصغير.",
            listOf("Trace Capital A to M and match small letters a to m."),
            listOf("Trace" to "تتبّع", "Match" to "صِل")
        ),
        4 to n(
            "نشاط الوحدة 1 (ص 2): تتبع ونسخ الحروف (N–Z)",
            "أكمل كتابة الحروف من N إلى Z، وانتبه للتمييز الدقيق بين p و q وبين b و d.",
            listOf("Practice writing p, q, b, d carefully."),
            listOf("Alphabet" to "الأبجدية", "Small" to "صغير")
        ),
        5 to n(
            "نشاط الوحدة 1 (ص 3): توصيل الحروف بالترتيب الأبجدي",
            "تدرّب على ترتيب الأبجدية الكاملة وربط الحروف الكبيرة بالصغيرة (B->b, G->g, R->r).",
            listOf("Join A, B, C, D, E in alphabetical order."),
            listOf("Order" to "ترتيب", "Letter" to "حرف")
        ),
        6 to n(
            "نشاط الوحدة 1 (ص 4): تمييز الحروف المتشابهة وإملاؤها",
            "تمارين بحث وتلوين للتمييز بين الحروف المتقاربة شكلاً ونطقها السليم.",
            listOf("Circle small b, d, p, and q."),
            listOf("Circle" to "ضع دائرة", "Same" to "متشابه")
        ),
        7 to n(
            "نشاط الوحدة 1 (ص 5): عدّ الصور وكتابة الأرقام (1–10)",
            "اكتب الأرقام من one إلى ten بالحروف وأكمل الحروف الناقصة في three و eight.",
            listOf("Count the objects and write one to ten."),
            listOf("Three" to "ثلاثة", "Eight" to "ثمانية", "Ten" to "عشرة")
        ),
        // Unit 2 WB: PDF 8..14 (Book pp. 6..12)
        8 to n(
            "نشاط الوحدة 2 (ص 6): تدريبات التحية (Anne & Tom)",
            "اقرأ فقاعات الحوار وأكمل تحيات الصباح والوداع بين آن وتوم بالخط الصحيح.",
            listOf("Hello, Anne! Good morning, Tom. Goodbye!"),
            listOf("Good morning" to "صباح الخير", "Hello" to "مرحباً")
        ),
        9 to n(
            "نشاط الوحدة 2 (ص 7): كتابة أسماء الأدوات ووسائل النقل",
            "انظر للصور وأجب عن What's this? بكتابة bus, car, plane, pen, pencil, ruler, rubber.",
            listOf("What's this? It's a pencil. It's a yellow bus."),
            listOf("Pencil" to "قلم رصاص", "Ruler" to "مسطرة")
        ),
        10 to n(
            "نشاط الوحدة 2 (ص 8): تمارين الألوان وأسئلة Yes/No",
            "تدرّب على إملاء الألوان السبعة وتصحيح الجمل المنفية: No, it's red.",
            listOf("Is this blue? No, it's green."),
            listOf("Green" to "أخضر", "White" to "أبيض")
        ),
        11 to n(
            "نشاط الوحدة 2 (ص 9): جمل الملكية (has got / have got)",
            "أكمل الفراغات بـ has got للمفرد و have got للجمع مع كلمات boy, girl, man, woman.",
            listOf("The boy has got a ball. They have got a boat."),
            listOf("Has got" to "يملك", "Bicycle" to "دراجة")
        ),
        12 to n(
            "نشاط الوحدة 2 (ص 10): توصيل وكتابة أجزاء الجسم",
            "سمِّ أجزاء الجسم على الرسم وتدرّب على إملاء head, eyes, ears, arms, legs, knees.",
            listOf("Point to your head, arms and knees."),
            listOf("Knee" to "ركبة", "Toes" to "أصابع القدم")
        ),
        13 to n(
            "نشاط الوحدة 2 (ص 11): تمارين حروف المكان (in / on / under)",
            "حدد أين تقع الكرة والكتاب والقلم داخل الحقيبة أو على الطاولة أو تحت الكرسي.",
            listOf("The book is on the desk. The pen is under the chair."),
            listOf("Under" to "تحت", "On" to "على", "In" to "في")
        ),
        14 to n(
            "نشاط الوحدة 2 (ص 12): مراجعة الوحدة الثانية (is / are)",
            "اختبار قصير يجمع المفرد والجمع وأماكن الأشياء وإملاء كلمات الوحدة.",
            listOf("Where are the bags? They are under the desk."),
            listOf("Window" to "نافذة", "Board" to "سبورة")
        ),
        // Unit 3 WB: PDF 15..23 (Book pp. 13..21)
        15 to n(
            "نشاط الوحدة 3 (ص 13): فرز أصوات حروف العلة القصيرة والطويلة",
            "صنّف الكلمات حسب الصوت في جدول النشاط: الصوت القصير (cat, pin) مقابل الطويل بوجود (e) مثل (cake, nine).",
            listOf("Sort cat vs cake, and pin vs nine."),
            listOf("Gate" to "بوابة", "Bike" to "دراجة")
        ),
        16 to n(
            "نشاط الوحدة 3 (ص 14): كتابة بطاقة الاسم والعمر",
            "درّب نفسك على كتابة جمل التعارف وتبديل My / His / Her حسب الشخص.",
            listOf("His name is Hassan. He is eight years old."),
            listOf("Name" to "اسم", "His" to "له", "Her" to "لها")
        ),
        17 to n(
            "نشاط الوحدة 3 (ص 15): خريطة البلدان والمدن",
            "أكمل الجمل بأسماء البلدان والمدن: Yemen, Sana'a, Aden, England, Cairo, Amman, Baghdad.",
            listOf("Where is Fatma from? She is from Yemen."),
            listOf("Yemen" to "اليمن", "England" to "إنجلترا")
        ),
        18 to n(
            "نشاط الوحدة 3 (ص 16): شجرة العائلة وإملاء القرابة",
            "أكمل الحروف الناقصة في father, mother, brother, sister وأعمار عائلة فاطمة.",
            listOf("Father, mother, brother and sister."),
            listOf("Father" to "أب", "Mother" to "أم", "Sister" to "أخت")
        ),
        19 to n(
            "نشاط الوحدة 3 (ص 17): أسئلة (How many brothers/sisters...?)",
            "اكتب أسئلة كاملة تبدأ بـ How many وتذكّر جمع الاسم دائماً بعد How many.",
            listOf("How many brothers has Fuad got?"),
            listOf("How many" to "كم عدد", "Family" to "عائلة")
        ),
        20 to n(
            "نشاط الوحدة 3 (ص 18): الاستطاعة بالصور (can / can't)",
            "انظر للجدول وأجب عن أسئلة Can he/she/it...? بـ Yes, ... can أو No, ... can't.",
            listOf("Can Tom ride a bike? Yes, he can."),
            listOf("Can" to "يستطيع", "Climb" to "يتسلق")
        ),
        21 to n(
            "نشاط الوحدة 3 (ص 19): توصيل الحيوانات وقدراتها",
            "اكتب جملاً تقارن بين قدرات الجمل والسمكة والقطة والطائر.",
            listOf("Fish can swim, but camels can't fly."),
            listOf("Camel" to "جمل", "Bird" to "طائر")
        ),
        22 to n(
            "نشاط الوحدة 3 (ص 20): إملاء أفعال الحركة (swim, walk, hop, jump)",
            "تمرين مهم لإكمال الحروف الناقصة في أفعال الاستطاعة وكتابتها بخط سليم.",
            listOf("swim, hop, jump, run, touch."),
            listOf("Swim" to "يسبح", "Hop" to "يقفز")
        ),
        23 to n(
            "نشاط الوحدة 3 (ص 21): أسئلة فهم قصة كاميرا فاطمة",
            "أعد ترتيب أحداث قصة البحث عن الكاميرا وأجب عن أسئلة Who has got...?. ",
            listOf("Who has got Fatma's camera? Amna has got it!"),
            listOf("Find" to "يجد", "Ask" to "يسأل")
        ),
        // Unit 4 WB: PDF 24..36 (Book pp. 22..34)
        24 to n(
            "نشاط الوحدة 4 (ص 22): إملاء الفواكه وتمرين (like / don't like)",
            "أكمل إملاء banana, apple, date, orange واكتب عمّا تحبه وما لا تحبه.",
            listOf("I like bananas. I don't like dates."),
            listOf("Banana" to "موزة", "Date" to "تمرة")
        ),
        25 to n(
            "نشاط الوحدة 4 (ص 23): تدريب (a) قبل الساكن و (an) قبل المتحرك",
            "ضع الدائرة أو اكتب الأداة الصحيحة قبل كل مفرد معدود في القائمة.",
            listOf("an apple, an egg, an orange, a cake, a banana."),
            listOf("Egg" to "بيضة", "Orange" to "برتقالة")
        ),
        26 to n(
            "نشاط الوحدة 4 (ص 24): أسئلة العرض والرد المهذب",
            "تدرّب على كتابة الحوار القصير: Do you want...? Yes, please / No, thank you.",
            listOf("Do you want an apple? Yes, please!"),
            listOf("Please" to "من فضلك", "Want" to "يريد")
        ),
        27 to n(
            "نشاط الوحدة 4 (ص 25): تصنيف المعدود وغير المعدود (a/an vs some)",
            "ميّز السوائل والأطعمة غير المعدودة (milk, tea, rice, bread) التي نضع معها some.",
            listOf("some milk, some rice, some bread and cheese."),
            listOf("Milk" to "حليب", "Bread" to "خبز")
        ),
        28 to n(
            "نشاط الوحدة 4 (ص 26): تمرين استماع وكتابة عن طلبات بوب",
            "استخدم Does Bob want...? وأجب بـ Yes, he does أو No, he doesn't.",
            listOf("Does Bob want cheese? Yes, he does."),
            listOf("Cheese" to "جبن", "Chicken" to "دجاج")
        ),
        29 to n(
            "نشاط الوحدة 4 (ص 27): تكوين جمل عن الوجبات",
            "تذكّر حذف s من الفعل بعد doesn't عند كتابة الجمل المنفية.",
            listOf("He wants meat, but he doesn't want fish."),
            listOf("Meat" to "لحم", "Lamb" to "لحم ضأن")
        ),
        30 to n(
            "نشاط الوحدة 4 (ص 28): تدريبات قراءة قائمة الطعام",
            "اقرأ قائمة الأسعار والأطعمة وأجب عن الأسئلة المكتوبة بالصفحة.",
            listOf("What does Ali want for lunch?"),
            listOf("Rice" to "أرز", "Thirsty" to "عطشان")
        ),
        31 to n(
            "نشاط الوحدة 4 (ص 29): مراجعة منتصف الوحدة الرابعة",
            "جمع مهارات الإعجاب والعروض واستخدام some قبل الطعام غير المعدود.",
            listOf("I'm thirsty. Can I have some orange juice?"),
            listOf("Juice" to "عصير", "Coffee" to "قهوة")
        ),
        32 to n(
            "نشاط الوحدة 4 (ص 30): توصيل العبوات الثمانية بالمشروبات",
            "صِل كل وعاء بمحتواه: cup of coffee، bottle of Pepsi، carton of milk، packet of tea.",
            listOf("a glass of water, a can of 7-up, a jar of coffee, a bag of rice."),
            listOf("Carton" to "كرتون", "Packet" to "باكيت")
        ),
        33 to n(
            "نشاط الوحدة 4 (ص 31): إملاء أسماء العبوات وكتابتها",
            "درّب يدك على كتابة bottle, glass, cup, bag, jar, carton مع حرف الجر of.",
            listOf("Two cartons of milk and a bag of rice, please."),
            listOf("Bottle" to "زجاجة", "Jar" to "برطمان")
        ),
        34 to n(
            "نشاط الوحدة 4 (ص 32): استكمال حوار البائع والمشتري (Anne at the shop)",
            "أكمل الفراغات في المحادثة بين آن وصاحب المتجر بعبارات الشراء المهذبة.",
            listOf("Can I have six brown eggs, please? Here you are."),
            listOf("Shop" to "متجر", "Anything else" to "أي شيء آخر")
        ),
        35 to n(
            "نشاط الوحدة 4 (ص 33): الربط بـ (and) في الإثبات و (or) في النفي",
            "تمارين تحويل الجمل المثبتة بالربط (and) إلى منفية بالربط (or).",
            listOf("I haven't got a pen or a pencil."),
            listOf("And" to "و", "Or" to "أو")
        ),
        36 to n(
            "نشاط الوحدة 4 (ص 34): نهاية الكلمات (-le) في bottle و table و apple",
            "تمرين صوتي وإملائي مهم: أكمل الحرفين الأخيرين (-le) في bottle, table, apple.",
            listOf("b-o-t-t-l-e, t-a-b-l-e, a-p-p-l-e."),
            listOf("Bottle" to "زجاجة", "Table" to "طاولة")
        ),
        // Unit 5 WB: PDF 37..48 (Book pp. 35..46)
        37 to n(
            "نشاط الوحدة 5 (ص 35): كتابة أفعال الروتين الصباحي",
            "تدرّب على كتابة عبارات النظافة: wash my face, brush my teeth, clean my shoes.",
            listOf("I wash my face and brush my teeth."),
            listOf("Wash" to "يغسل", "Brush" to "يفرّش")
        ),
        38 to n(
            "نشاط الوحدة 5 (ص 36): ترتيب وكتابة أيام الأسبوع السبعة",
            "انسخ الأيام السبعة مع الحرص على أن تبدأ جميعها بحرف كبير (Capital).",
            listOf("Saturday, Sunday, Monday, Tuesday, Wednesday, Thursday, Friday."),
            listOf("Saturday" to "السبت", "Sunday" to "الأحد")
        ),
        39 to n(
            "نشاط الوحدة 5 (ص 37): تدريب إضافي على إملاء أيام الأسبوع",
            "انتبه للحرف الصامت d في Wednesday ونطق th في Thursday.",
            listOf("Today is Wednesday. Tomorrow is Thursday."),
            listOf("Wednesday" to "الأربعاء", "Thursday" to "الخميس")
        ),
        40 to n(
            "نشاط الوحدة 5 (ص 38): مراجعة مفردات الصباح وأيام العطلة",
            "اربط الأنشطة بالأيام ولاحظ استخدام حرف الجر on قبل اليوم (on Friday).",
            listOf("On Friday we visit our friends."),
            listOf("Friday" to "الجمعة", "Visit" to "يزور")
        ),
        41 to n(
            "نشاط الوحدة 5 (ص 39): رسم عقارب الساعة وقراءتها",
            "ارسم العقارب حسب الوقت المطلوب واكتب الساعة بالحروف مستخدماً o'clock.",
            listOf("What's the time? It's nine o'clock."),
            listOf("Time" to "وقت", "O'clock" to "تماماً")
        ),
        42 to n(
            "نشاط الوحدة 5 (ص 40): إكمال إملاء الأوقات وصوت (th)",
            "تدرّب على إملاء Thursday و teeth و three و o'clock بدقة.",
            listOf("Thursday at three o'clock."),
            listOf("Thursday" to "الخميس", "Teeth" to "أسنان")
        ),
        43 to n(
            "نشاط الوحدة 5 (ص 41): جدول مقارنة يوم علي وتوم",
            "اكتب جملاً بالمضارع البسيط مع الشخص الثالث (Ali gets up / goes / comes).",
            listOf("Ali gets up at 6 o'clock and goes to school at 7."),
            listOf("Gets up" to "يستيقظ", "Goes" to "يذهب")
        ),
        44 to n(
            "نشاط الوحدة 5 (ص 42): تحويل الأفعال للغائب (+s / +es) وإملاء teeth",
            "تذكّر إضافة es بعد o/sh/ch مثل goes, washes, watches، وإملاء ee في teeth.",
            listOf("wash -> washes, watch -> watches, go -> goes."),
            listOf("Teeth" to "أسنان", "Home" to "البيت")
        ),
        45 to n(
            "نشاط الوحدة 5 (ص 43): فقرة عن يومك الشخصي (My day)",
            "استبدل الساعات لتكتب 4 جمل قصيرة تصف يومك الدراسي منذ الاستيقاظ وحتى المساء.",
            listOf("I come home at one o'clock and do my homework."),
            listOf("Homework" to "واجب", "Breakfast" to "فطور")
        ),
        46 to n(
            "نشاط الوحدة 5 (ص 44): الأرقام العشرية حتى 100 والجمع الحسابي",
            "أكمل العمليات الحسابية كتابةً بالحروف: ten, twenty, thirty, forty, fifty ... a hundred.",
            listOf("Forty plus thirty equals seventy!"),
            listOf("Forty" to "أربعون", "Seventy" to "سبعون", "Hundred" to "مئة")
        ),
        47 to n(
            "نشاط الوحدة 5 (ص 45): الجمع الشاذ في الإنجليزية (man->men, woman->women)",
            "احفظ الجمع غير المنتظم: man->men، woman->women، tooth->teeth، foot->feet، fish->fish.",
            listOf("One man -> two men. One woman -> three women."),
            listOf("Men" to "رجال", "Women" to "نساء")
        ),
        48 to n(
            "نشاط الوحدة 5 (ص 46): أنشطة ما بعد المدرسة + مراجعة الوحدة 5",
            "تمرين كتابة فقرة قصيرة عن نشاطات العصر والمساء مع قراءة يوميات عائشة.",
            listOf("After school, I read books and help my mother."),
            listOf("After school" to "بعد المدرسة", "Shopping" to "تسوق")
        ),
        // Unit 6 WB: PDF 49..59 (Book pp. 47..57)
        49 to n(
            "نشاط الوحدة 6 (ص 47): كتابة جمل المضارع المستمر في البيت",
            "أكمل الفراغات بـ is / are والفعل المنتهي بـ (-ing) لوصف ماذا يفعل كل شخص الآن.",
            listOf("Tom is watching TV. They are playing football."),
            listOf("Watching" to "يشاهد", "Playing" to "يلعب")
        ),
        50 to n(
            "نشاط الوحدة 6 (ص 48): أسئلة النفي والإثبات في المضارع المستمر",
            "حوّل الجملة إلى سؤال بوضع Is / Are في البداية وأجب بإجابة قصيرة.",
            listOf("Is Mrs White drinking coffee? Yes, she is."),
            listOf("Drinking" to "يشرب", "Talking" to "يتحدث")
        ),
        51 to n(
            "نشاط الوحدة 6 (ص 49): تتبع أماكن علي في الخريطة",
            "أكمل الحوار حول مكان علي (at home, at the beach, at the supermarket).",
            listOf("Where's Ali? He's swimming at the beach."),
            listOf("Beach" to "شاطئ", "Supermarket" to "سوبرماركت")
        ),
        52 to n(
            "نشاط الوحدة 6 (ص 50): حروف الجر مع الأماكن (in the park / at home)",
            "ميز بين الأماكن التي تأخذ at وتلك التي تأخذ in في تمارين الكتاب.",
            listOf("Hassan is in the park; Anne is at home."),
            listOf("Park" to "حديقة", "Sea" to "بحر")
        ),
        53 to n(
            "نشاط الوحدة 6 (ص 51): أسماء الملابس وألوانها",
            "لوّن واكتب جملتين تصفان ما يرتديه الولد والبنت باستخدام is wearing.",
            listOf("He is wearing a white shirt and blue trousers."),
            listOf("Trousers" to "بنطال", "Dress" to "فستان", "Skirt" to "تنورة")
        ),
        54 to n(
            "نشاط الوحدة 6 (ص 52): التمييز الصوتي والإملائي بين (s) و (sh)",
            "تدرّب على نطق وكتابة الكلمات التي تبدأ بـ s مثل skirt و socks مقابل sh مثل shirt و shoes.",
            listOf("skirt and socks vs shirt and shoes."),
            listOf("Shirt" to "قميص", "Shoes" to "حذاء", "Socks" to "جوارب")
        ),
        55 to n(
            "نشاط الوحدة 6 (ص 53): العروض المهذبة والتمييز بين (like -ing) و (want to)",
            "قارن بين الهواية العامة (I like swimming) والرغبة الآن (I want to swim now).",
            listOf("Do you want to play football? No, thanks."),
            listOf("Want" to "يريد", "Favourite" to "مفضل")
        ),
        56 to n(
            "نشاط الوحدة 6 (ص 54): قواعد إملاء (-ing) — حذف e ومضاعفة الحرف",
            "تدريب حاسم للامتحان: have->having، write->writing، sit->sitting، run->running، shop->shopping.",
            listOf("having, taking, coming, sitting, running, shopping."),
            listOf("Having" to "يتناول", "Sitting" to "يجلس", "Running" to "يركض")
        ),
        57 to n(
            "نشاط الوحدة 6 (ص 55): أسئلة قصة فاطمة وسلوى وأحمد",
            "أجب عن أسئلة الفهم حول النقود الضائعة وماذا اشترت سلوى.",
            listOf("Salwa is buying a blue dress with her money."),
            listOf("Buying" to "يشتري", "Money" to "نقود")
        ),
        58 to n(
            "نشاط الوحدة 6 (ص 56): علامات الترقيم (Capital letters, ', ?, .)",
            "أعد كتابة الجمل بوضع الحرف الكبير في البداية وللأسماء والفاصلة العليا وعلامة الاستفهام.",
            listOf("Has Ali got a bike? Yes, it's blue."),
            listOf("Question mark" to "علامة استفهام", "Capital" to "حرف كبير")
        ),
        59 to n(
            "نشاط الوحدة 6 (ص 57): فقرة (هوايتي ولوني المفضل) — My favourite",
            "اكتب فقرة قصيرة تتحدث فيها عن لونك المفضل وهوايتك وطعامك المفضل.",
            listOf("My favourite colour is blue and my favourite pastime is reading."),
            listOf("Pastime" to "هواية", "Blouse" to "بلوزة")
        ),
        // Word List & Revision: PDF 86..98
        86 to n(
            "قائمة المفردات الأبجدية (A–B) — WB ص 84",
            "راجع جميع كلمات الوحدة 1 و2 وبدايات الحروف A و B مع معانيها ونطقها.",
            listOf("armchair, apple, bag, bakery, banana, bank, beach, bicycle."),
            listOf("Alphabet" to "الأبجدية", "Word list" to "قائمة الكلمات")
        ),
        98 to n(
            "ختام كتاب النشاط — مراجعة القاموس الشامل",
            "أتممت صفحات كتاب النشاط! يمكنك الآن اختبار نفسك في جميع الدروس عبر تبويب (امتحانات النشاط).",
            listOf("Well done! Let's review with the interactive quiz!"),
            listOf("Review" to "مراجعة", "Dictionary" to "قاموس")
        )
    )

    fun noteForPage(pdfPageNumber: Int, unit: com.example.domain.model.YemeniUnit): YemeniPageNote {
        explicitPages[pdfPageNumber]?.let { return it }

        // Pages 60..85 belong to Workbook Unit 7 (60..75, book pp. 58..73) and Unit 8 (76..85, book pp. 74..83)
        // Pages 86..98 belong to the alphabetical Word List & revision.
        return when (pdfPageNumber) {
            in 60..62 -> n(
                "نشاط الوحدة 7 (ص ${pdfPageNumber - 2}): أثاث الغرفة و There is / There are",
                "تدرّب على تسمية أثاث غرفة المعيشة والنوم (armchair, sofa, cushion, lamp, carpet, curtains) وبناء جمل بـ There is و There are.",
                listOf("There is a lamp on the table. There are two cushions."),
                listOf("Armchair" to "كرسي مريح", "Sofa" to "أريكة", "Carpet" to "سجادة")
            )
            in 63..65 -> n(
                "نشاط الوحدة 7 (ص ${pdfPageNumber - 2}): الأعداد الترتيبية ومباني المدينة",
                "احفظ كتابة الطوابق (ground floor, 1st first .. 7th seventh) وانتبه لكلمة fifth بدون v، وحدد شقة كل شخص.",
                listOf("ground floor, first, second, third, fourth, fifth, sixth, seventh."),
                listOf("First" to "الأول", "Fifth" to "الخامس", "Block of flats" to "عمارة سكنية")
            )
            in 66..69 -> n(
                "نشاط الوحدة 7 (ص ${pdfPageNumber - 2}): غرف المنزل وإملاء (ch/sh) والمكالمة",
                "تدرّب على إملاء kitchen و cushion و bathroom، واستكمل حوار سميرة على الهاتف.",
                listOf("Mum is in the kitchen. Hello, can I speak to Tim, please?"),
                listOf("Kitchen" to "مطبخ", "Cushion" to "وسادة", "Telephone" to "هاتف")
            )
            in 70..75 -> n(
                "نشاط الوحدة 7 (ص ${pdfPageNumber - 2}): وصف الشارع وحروف المكان وأصوات oo/ou/ow",
                "حدّد موقع المسجد والبنك والمخبز باستخدام in front of و behind و next to، وفرّق بين أصوات book و room و house و town.",
                listOf("Where can I buy bread? At the bakery next to the bank."),
                listOf("Street" to "شارع", "Bakery" to "مخبز", "In front of" to "أمام", "Behind" to "خلف")
            )
            in 76..77 -> n(
                "نشاط الوحدة 8 (ص ${pdfPageNumber - 2}): الأفعال الماضية المنتظمة (-ed)",
                "درّب يدك على تحويل الأفعال للماضي المنتظم بإضافة -ed (played, visited, walked, prayed, worked) وبـ d فقط في phoned و lived.",
                listOf("Yesterday we visited our friends and played football."),
                listOf("Yesterday" to "أمس", "Played" to "لعب", "Visited" to "زار")
            )
            in 78..80 -> n(
                "نشاط الوحدة 8 (ص ${pdfPageNumber - 2}): جدول الأفعال الشاذة + was / were / did",
                "احفظ تصاريف الماضي الشاذ (go->went, come->came, buy->bought, see->saw, have->had) وتذكّر عودة الفعل للمصدر بعد Did.",
                listOf("Where were you yesterday? Did Ali buy a sandwich?"),
                listOf("Bought" to "اشترى", "Went" to "ذهب", "Were" to "كانوا / كنتَ")
            )
            in 81..85 -> n(
                "نشاط الوحدة 8 (ص ${pdfPageNumber - 2}): المطعم والاقتراحات (Let's) والقصة",
                "أكمل حوار المطعم (burger, sandwich)، واكتب اقتراحات بـ Let's، وأكمل إملاء yesterday و sandwich.",
                listOf("An egg sandwich, please! Let's go to the beach!"),
                listOf("Sandwich" to "شطيرة", "Burger" to "برجر", "Let's" to "هيا بنا")
            )
            in 86..98 -> {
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
                    else -> "X – Z والمراجعة"
                }
                n(
                    "قائمة المفردات الأبجدية ($letterGroup) — ص ${pdfPageNumber - 2}",
                    "تحتوي هذه الصفحة على كلمات كتاب الصف السابع المصنفة أبجدياً ($letterGroup) مع رقم الوحدة. استمع للنطق وأضف الكلمات الصعبة لقاموسك.",
                    listOf("Review alphabetical vocabulary group $letterGroup."),
                    listOf("Word list" to "قائمة المفردات", "Dictionary" to "قاموس", "Review" to "مراجعة")
                )
            }
            else -> n(
                "تمارين ${unit.titleArabic} (ص $pdfPageNumber)",
                unit.tutorIntroArabic,
                unit.workbookExercises.take(2).map { it.questionEnglish },
                unit.vocabulary.take(4).map { it.english to it.arabic }
            )
        }
    }
}
