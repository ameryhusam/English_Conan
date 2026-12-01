package com.example.data.curriculum

import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem

object YemeniCurriculumUnits1To4 {
    val units: List<YemeniUnit> = listOf(
        YemeniUnit(
            unitNumber = 1,
            id = "yemen7_u1",
            titleEnglish = "Unit 1: Alphabet & Numbers 1–10",
            titleArabic = "الوحدة 1: الحروف الإنجليزية والأرقام (1–10)",
            pupilBookPageRange = "ص 1–2",
            pupilStartPdfPage = 3,
            workbookPageRange = "ص 1–5",
            workbookStartPdfPage = 3,
            tutorIntroArabic = "أهلاً بك في الصف السابع! يبدأ كونان معك بأول صفحات كتاب الطالب (A a – Z z) والأرقام من 1 إلى 10 مع تمييز الحروف المتشابهة (b, d, p, q).",
            grammarRulesArabic = listOf(
                "كل حرف إنجليزي له شكل كبير (Capital: A, B, C) وشكل صغير (Small: a, b, c).",
                "فرّق بين اتجاه دائرة الحرف: (b) تتجه يميناً، (d) تتجه يساراً، (p) تتجه يميناً للأسفل، (q) يساراً للأسفل.",
                "الأرقام الأساسية من 1 إلى 10 تُستخدم للعدّ وللسؤال عن العمر والأشياء."
            ),
            vocabulary = listOf(
                YemeniVocabItem("Alphabet", "الأبجدية", "/ˈælfəbet/", "We learn the English alphabet.", "نتعلم الحروف الأبجدية الإنجليزية."),
                YemeniVocabItem("One", "واحد (1)", "/wʌn/", "I have one pen.", "لدي قلم واحد."),
                YemeniVocabItem("Two", "اثنان (2)", "/tuː/", "Two books on the desk.", "كتابان على الطاولة."),
                YemeniVocabItem("Three", "ثلاثة (3)", "/θriː/", "Three blue rulers.", "ثلاث مساطر زرقاء."),
                YemeniVocabItem("Four", "أربعة (4)", "/fɔːr/", "Four chairs in class.", "أربعة كراسٍ في الفصل."),
                YemeniVocabItem("Five", "خمسة (5)", "/faɪv/", "Five fingers on my hand.", "خمسة أصابع في يدي."),
                YemeniVocabItem("Six", "ستة (6)", "/sɪks/", "Number six is a car.", "رقم ستة هو سيارة."),
                YemeniVocabItem("Seven", "سبعة (7)", "/ˈsevən/", "Seven days in a week.", "سبعة أيام في الأسبوع."),
                YemeniVocabItem("Eight", "ثمانية (8)", "/eɪt/", "Hassan is eight years old.", "حسن عمره ثماني سنوات."),
                YemeniVocabItem("Nine", "تسعة (9)", "/naɪn/", "Nine green apples.", "تسع تفاحات خضراء."),
                YemeniVocabItem("Ten", "عشرة (10)", "/ten/", "Count from one to ten.", "عُدّ من واحد إلى عشرة.")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u1_s1",
                    titleArabic = "مراجعة الحروف الكبيرة والصغيرة",
                    titleEnglish = "Capital & Small Letters",
                    pageLabel = "Pupil's Book p.1 • Workbook pp.1–4",
                    explanationArabic = "تدريب التعرف على جميع الحروف من A إلى Z وربط الحرف الكبير بالحرف الصغير كما في تمارين كتاب النشاط.",
                    englishLines = listOf(
                        "A B C D E F G — H I J K L M N" to "المجموعة الأولى من الحروف الكبيرة",
                        "O P Q R S T U — V W X Y Z" to "المجموعة الثانية من الحروف الكبيرة",
                        "a b c d e f g h i j k l m n o p q r s t u v w x y z" to "الحروف الصغيرة الكاملة"
                    ),
                    conanTipArabic = "انتبه لنطق حرف (H إيتش) و(J جيه) و(G جي) ولا تخلط بين (P) وبـ (B)!"
                ),
                YemeniLessonSection(
                    id = "u1_s2",
                    titleArabic = "الأرقام والعدّ (1 إلى 10)",
                    titleEnglish = "Numbers 1 to 10",
                    pageLabel = "Pupil's Book p.2 • Workbook p.5",
                    explanationArabic = "في الصفحة الثانية من الكتاب تتعلم عدّ الأرقام من 1 إلى 10 وكتابتها بالحروف والأرقام.",
                    englishLines = listOf(
                        "1 one, 2 two, 3 three, 4 four, 5 five" to "الأرقام من 1 إلى 5",
                        "6 six, 7 seven, 8 eight, 9 nine, 10 ten" to "الأرقام من 6 إلى 10"
                    ),
                    conanTipArabic = "في كلمة (three) أخرج طرف لسانك قليلاً لصوت (th)، وفي (eight) الحرفان gh صامتان!"
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u1_ex1",
                    promptArabic = "اختر الحرف الصغير المطابق للحرف الكبير (B):",
                    questionEnglish = "Which small letter matches Capital B?",
                    options = listOf("d", "b", "p", "q"),
                    correctAnswer = "b",
                    explanationArabic = "الحرف الصغير لـ B هو b (بطنه تتجه لليمين)، بينما d يتجه لليسار."
                ),
                YemeniExercise(
                    id = "u1_ex2",
                    promptArabic = "اختر الحرف الصغير المطابق للحرف الكبير (Q):",
                    questionEnglish = "Which small letter matches Capital Q?",
                    options = listOf("p", "g", "q", "d"),
                    correctAnswer = "q",
                    explanationArabic = "الحرف الصغير لـ Q هو q."
                ),
                YemeniExercise(
                    id = "u1_ex3",
                    promptArabic = "ما التهجئة الصحيحة للرقم (8)؟",
                    questionEnglish = "How do you spell number 8?",
                    options = listOf("eit", "eight", "eigt", "ate"),
                    correctAnswer = "eight",
                    explanationArabic = "الرقم 8 يُكتب eight والحرفان gh لا يُنطقان."
                ),
                YemeniExercise(
                    id = "u1_ex4",
                    promptArabic = "أكمل تسلسل الأرقام من Workbook 1:",
                    questionEnglish = "two, four, six, ___ , ten",
                    options = listOf("seven", "eight", "nine", "five"),
                    correctAnswer = "eight",
                    explanationArabic = "النمط يعدّ بالاثنين: 2, 4, 6, 8, 10."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 2,
            id = "yemen7_u2",
            titleEnglish = "Unit 2: Greetings, Classroom, Colours & Body",
            titleArabic = "الوحدة 2: التحيات، الفصل، الألوان، وأجزاء الجسم",
            pupilBookPageRange = "ص 3–9",
            pupilStartPdfPage = 5,
            workbookPageRange = "ص 6–12",
            workbookStartPdfPage = 8,
            tutorIntroArabic = "الوحدة الثانية مليئة بالمحادثات اليومية الممتعة مع Anne و Tom: التحيات، السؤال What's this?، الألوان، الملكية (has got / have got)، حروف المكان (in / on / under)، وأغنية أجزاء الجسم!",
            grammarRulesArabic = listOf(
                "للسؤال عن شيء مفرد: What's this? والإجابة: It's a pen. / It's an apple.",
                "الملكية: (He / She has got...) للمفرد الغائب، و (They / I / You have got...) للجمع والمتكلم.",
                "المفرد والجمع: It is (It's) للمفرد، و They are للجمع (two pencils, three cars).",
                "حروف المكان: in (داخل)، on (فوق/على)، under (تحت)."
            ),
            vocabulary = listOf(
                YemeniVocabItem("Hello", "مرحباً", "/həˈloʊ/", "Hello! How are you?", "مرحباً! كيف حالك؟"),
                YemeniVocabItem("Good morning", "صباح الخير", "/ɡʊd ˈmɔːrnɪŋ/", "Good morning, teacher!", "صباح الخير يا أستاذ!"),
                YemeniVocabItem("Goodbye", "مع السلامة", "/ɡʊdˈbaɪ/", "Goodbye! See you tomorrow.", "مع السلامة! أراك غداً."),
                YemeniVocabItem("Pencil", "قلم رصاص", "/ˈpensəl/", "What's this? It's a pencil.", "ما هذا؟ إنه قلم رصاص."),
                YemeniVocabItem("Ruler", "مسطرة", "/ˈruːlər/", "The ruler is on the desk.", "المسطرة على الطاولة."),
                YemeniVocabItem("Rubber", "ممحاة", "/ˈrʌbər/", "It's a white rubber.", "إنها ممحاة بيضاء."),
                YemeniVocabItem("Red", "أحمر", "/red/", "Is this white? No, it's red.", "هل هذا أبيض؟ لا، إنه أحمر."),
                YemeniVocabItem("Blue", "أزرق", "/bluː/", "I have got a blue bag.", "لدي حقيبة زرقاء."),
                YemeniVocabItem("Yellow", "أصفر", "/ˈjeloʊ/", "A yellow bus.", "حافلة صفراء."),
                YemeniVocabItem("Bicycle", "دراجة", "/ˈbaɪsɪkəl/", "Tom has got a bicycle.", "توم لديه دراجة."),
                YemeniVocabItem("Head", "رأس", "/hed/", "Touch your head and knees.", "المس رأسك وركبتيك.")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u2_s1",
                    titleArabic = "التحيات والأشياء الصفية",
                    titleEnglish = "Greetings & What's this?",
                    pageLabel = "Pupil's Book pp.3–4 • Workbook pp.6–7",
                    explanationArabic = "تعلّم حوار Anne و Tom في الصباح، ثم اسأل عن أشياء المدرسة ووسائل النقل.",
                    englishLines = listOf(
                        "Hello, Anne. — Good morning, Tom. — Goodbye!" to "مرحباً آن. — صباح الخير توم. — وداعاً!",
                        "What's this? It's a book / a pen / a ruler / a desk." to "ما هذا؟ إنه كتاب / قلم حبر / مسطرة / طاولة.",
                        "What's number 6? It's a car." to "ما رقم 6؟ إنها سيارة."
                    ),
                    conanTipArabic = "لاحظ أن What's هي اختصار What is، و It's هي اختصار It is."
                ),
                YemeniLessonSection(
                    id = "u2_s2",
                    titleArabic = "الألوان والملكية وأجزاء الجسم",
                    titleEnglish = "Colours, Has/Have Got & Body Song",
                    pageLabel = "Pupil's Book pp.5–9 • Workbook pp.8–12",
                    explanationArabic = "تدرب على الألوان (red, blue, yellow, green, brown, black, white) وعلى جمل الملكية وحروف المكان (in, on, under).",
                    englishLines = listOf(
                        "Is this white? No, it's red." to "هل هذا أبيض؟ لا، إنه أحمر.",
                        "Tom has got a ball. They have got a boat." to "توم لديه كرة. هم لديهم قارب.",
                        "Arms, legs, fingers, toes, eyes, ears, mouth, nose." to "أذرع، أرجل، أصابع اليد، أصابع القدم، عيون، آذان، فم، أنف.",
                        "Where is the pen? It's under the chair." to "أين القلم؟ إنه تحت الكرسي."
                    ),
                    conanTipArabic = "في (knee ركبة) حرف k في البداية صامت! نُطقها (ني)."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u2_ex1",
                    promptArabic = "اختر الصيغة الصحيحة للملكية مع (He):",
                    questionEnglish = "Ali ____ got a blue bicycle.",
                    options = listOf("have", "has", "are", "am"),
                    correctAnswer = "has",
                    explanationArabic = "الفاعل المفرد الغائب (He / Ali / Anne) يأخذ has got."
                ),
                YemeniExercise(
                    id = "u2_ex2",
                    promptArabic = "أجب عن سؤال الجمع من ص 8–9:",
                    questionEnglish = "Where ____ the books? They are on the table.",
                    options = listOf("is", "am", "are", "has"),
                    correctAnswer = "are",
                    explanationArabic = "كلمة books جمع، لذلك نستخدم are."
                ),
                YemeniExercise(
                    id = "u2_ex3",
                    promptArabic = "أكمل أغنية الألوان من ص 5:",
                    questionEnglish = "Red and yellow, green and ____.",
                    options = listOf("blue", "desk", "rubber", "nose"),
                    correctAnswer = "blue",
                    explanationArabic = "من كلمات أغنية الألوان في كتاب الطالب ص 5."
                ),
                YemeniExercise(
                    id = "u2_ex4",
                    promptArabic = "أين القطة إذا كانت بداخل الصندوق؟",
                    questionEnglish = "The cat is ____ the box.",
                    options = listOf("on", "in", "under", "to"),
                    correctAnswer = "in",
                    explanationArabic = "in تعني داخل، on على، under تحت."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 3,
            id = "yemen7_u3",
            titleEnglish = "Unit 3: Family, Countries, Can & Vowel Sounds",
            titleArabic = "الوحدة 3: العائلة، البلدان، الاستطاعة، وأصوات العلة",
            pupilBookPageRange = "ص 10–19",
            pupilStartPdfPage = 12,
            workbookPageRange = "ص 13–21",
            workbookStartPdfPage = 15,
            tutorIntroArabic = "في الوحدة الثالثة يقدم كونان لك عائلة فاطمة من اليمن، ومهارات الاستطاعة (I can swim/ride a bike)، وقصة كاميرا فاطمة، وأهم قاعدة نطق في الصف السابع: الفرق بين حروف العلة القصيرة والطويلة (a vs a-e, i vs i-e)!",
            grammarRulesArabic = listOf(
                "حرف العلة السحري (e) في النهاية: يجعل (cat -> cake) و (pin -> nine) يُنطقان كاسم الحرف!",
                "الاستطاعة: I can + الفعل مجرد (I can swim) والنفي (I can't fly)، والسؤال (Can you jump?).",
                "السؤال عن العدد: How many brothers have you got? (دائماً يأتي بعدها اسم جمع).",
                "صفات الملكية: My (لي), Your (لك), His (له), Her (لها), Our (لنا), Their (لهم)."
            ),
            vocabulary = listOf(
                YemeniVocabItem("Father", "أب", "/ˈfɑːðər/", "My father is from Sana'a.", "والدي من صنعاء."),
                YemeniVocabItem("Mother", "أم", "/ˈmʌðər/", "Fatma's mother is at home.", "أم فاطمة في المنزل."),
                YemeniVocabItem("Brother", "أخ", "/ˈbrʌðər/", "I have got two brothers.", "لدي أخوان."),
                YemeniVocabItem("Sister", "أخت", "/ˈsɪstər/", "Amna is her little sister.", "آمنة أختها الصغيرة."),
                YemeniVocabItem("Swim", "يسبح", "/swɪm/", "I can swim in the sea.", "أستطيع السباحة في البحر."),
                YemeniVocabItem("Climb", "يتسلق", "/klaɪm/", "Can a cat climb a tree?", "هل تستطيع القطة تسلق شجرة؟"),
                YemeniVocabItem("Ride a bike", "يركب دراجة", "/raɪd ə baɪk/", "Fuad can ride a bike.", "فؤاد يستطيع ركوب الدراجة."),
                YemeniVocabItem("Camel", "جمل", "/ˈkæməl/", "A camel can walk on sand.", "الجمل يستطيع المشي على الرمل."),
                YemeniVocabItem("Cake", "كعكة", "/keɪk/", "Notice long 'a' in cake and gate.", "لاحظ الصوت الطويل في cake و gate."),
                YemeniVocabItem("Camera", "كاميرا", "/ˈkæmrə/", "Who has got Fatma's camera?", "من معه كاميرا فاطمة؟")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u3_s1",
                    titleArabic = "أصوات العلة القصيرة والطويلة",
                    titleEnglish = "Short & Long Vowel Sounds",
                    pageLabel = "Pupil's Book p.10 • Workbook p.13",
                    explanationArabic = "مقارنة دقيقة بين نطق (a) في cat، و(a) قبل ll في ball، و(a-e) في cake، ثم أصوات e, i, i-e, o, u.",
                    englishLines = listOf(
                        "a: cat, man, fan, hand  |  a-e: cake, gate, date, face" to "الفرق بين المد القصير والطويل لحرف A",
                        "i: in, bin, pin, sit  |  i-e: white, nine, bike, bite" to "الفرق بين i القصيرة و i-e الطويلة",
                        "e: red, bed  |  o: dog, box  |  u: bus, sun, run" to "أصوات الحروف القصيرة في منتصف الكلمة"
                    ),
                    conanTipArabic = "اختبر نطقك: (pin دبوس) قصيرة وسريعة، أما (pine / nine) فتنطق كـ (آي)!"
                ),
                YemeniLessonSection(
                    id = "u3_s2",
                    titleArabic = "التعارف وعائلة فاطمة والاستطاعة",
                    titleEnglish = "Where are you from? & Fatma's Family",
                    pageLabel = "Pupil's Book pp.11–19 • Workbook pp.14–21",
                    explanationArabic = "تعلّم تقديم نفسك ومدينتك (Sana'a, Aden, Cairo, Amman, Baghdad) والتحدث عن أسرتك ومهاراتك مع قصة (Who has got Fatma's camera?).",
                    englishLines = listOf(
                        "Where are you from? I'm from Yemen. I live in Sana'a." to "من أين أنت؟ أنا من اليمن. أعيش في صنعاء.",
                        "How many brothers has Fatma got? Two: Fuad and Hassan." to "كم أخاً لدى فاطمة؟ اثنان: فؤاد وحسن.",
                        "Can you ride a bike? Yes, I can. / No, I can't." to "هل تستطيع ركوب الدراجة؟ نعم أستطيع / لا أستطيع."
                    ),
                    conanTipArabic = "في كلمة (bird / climb) لا تنطق حرف b في آخر climb! يُنطق كلايم."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u3_ex1",
                    promptArabic = "أي كلمة لها نفس صوت العلة في (cake)؟",
                    questionEnglish = "Find the word with the same sound as 'cake':",
                    options = listOf("cat", "ball", "gate", "man"),
                    correctAnswer = "gate",
                    explanationArabic = "كل من cake و gate ينتهيان بصوت (a-e) الطويل /eɪ/."
                ),
                YemeniExercise(
                    id = "u3_ex2",
                    promptArabic = "أكمل سؤال الضمائر لـ Fatma:",
                    questionEnglish = "____ name is Fatma. She is eleven.",
                    options = listOf("His", "Her", "Their", "Our"),
                    correctAnswer = "Her",
                    explanationArabic = "نستخدم Her للملكية المؤنثة المفردة (اسمها فاطمة)."
                ),
                YemeniExercise(
                    id = "u3_ex3",
                    promptArabic = "اختر الجواب الصحيح لـ (Can a bird fly?) من ص 16:",
                    questionEnglish = "Can a bird fly?",
                    options = listOf("Yes, it can.", "No, it can't.", "Yes, I am.", "No, it hasn't."),
                    correctAnswer = "Yes, it can.",
                    explanationArabic = "الطائر يستطيع الطيران، والسؤال بدأ بـ Can فالجواب بـ can."
                ),
                YemeniExercise(
                    id = "u3_ex4",
                    promptArabic = "أكمل السؤال عن مدينة الطالب:",
                    questionEnglish = "____ are you from? — I'm from Aden.",
                    options = listOf("What", "Who", "Where", "How many"),
                    correctAnswer = "Where",
                    explanationArabic = "نسأل عن المكان والبلد بـ Where."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 4,
            id = "yemen7_u4",
            titleEnglish = "Unit 4: Food, Drinks, Likes & Containers",
            titleArabic = "الوحدة 4: الطعام والشراب، الرغبات، والعبوات",
            pupilBookPageRange = "ص 20–28",
            pupilStartPdfPage = 22,
            workbookPageRange = "ص 22–34",
            workbookStartPdfPage = 24,
            tutorIntroArabic = "أهلاً بك في الوحدة الرابعة: السوق والمطعم! يتعلم الطالب هنا استخدام a / an / some، الفرق بين الأسماء المعدودة (dates, eggs) وغير المعدودة (rice, coffee, milk)، وعبوات السوبرماركت وقصة Anne في المتجر.",
            grammarRulesArabic = listOf(
                "أدوات النكرة: نضع (an) قبل الصوت المتحرك (an apple, an egg, an orange)، و(a) قبل الساكن (a date, a cake).",
                "غير المعدود لا يُجمع بـ s ولا يأخذ a/an وحده: نستخدم some coffee أو عبوة مثل a cup of coffee.",
                "التعبير عن الإعجاب: I like bananas / I don't like dates. — Do you like fish?",
                "الرغبة والطلب مع He/She: Does Bob want tea? Yes, he does. / No, he doesn't."
            ),
            vocabulary = listOf(
                YemeniVocabItem("Dates", "تمر", "/deɪts/", "I like sweet Yemeni dates.", "أحب التمر اليمني الحلو."),
                YemeniVocabItem("Oranges", "برتقال", "/ˈɔːrɪndʒɪz/", "Do you want an orange?", "هل تريد برتقالة؟"),
                YemeniVocabItem("Bread", "خبز", "/bred/", "Some bread and cheese, please.", "بعض الخبز والجبن من فضلك."),
                YemeniVocabItem("Rice", "أرز", "/raɪs/", "A bag of rice.", "كيس من الأرز."),
                YemeniVocabItem("Chicken", "دجاج", "/ˈtʃɪkɪn/", "Tom likes chicken and lamb.", "توم يحب الدجاج ولحم الضأن."),
                YemeniVocabItem("Coffee", "قهوة", "/ˈkɒfi/", "A cup of coffee, please.", "فنجان قهوة من فضلك."),
                YemeniVocabItem("Milk", "حليب", "/mɪlk/", "A carton of milk.", "علبة كرتون حليب."),
                YemeniVocabItem("Bottle", "زجاجة", "/ˈbɒtəl/", "A bottle of water.", "زجاجة ماء."),
                YemeniVocabItem("Packet", "باكيت / علبة", "/ˈpækɪt/", "A packet of tea.", "علبة شاي."),
                YemeniVocabItem("Shop", "متجر / دكان", "/ʃɒp/", "Anne is at the shop.", "آن في المتجر.")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u4_s1",
                    titleArabic = "الطعام: أحب ولا أحب (a / an / some)",
                    titleEnglish = "Likes, Dislikes & Uncountable Nouns",
                    pageLabel = "Pupil's Book pp.20–24 • Workbook pp.22–29",
                    explanationArabic = "تدرّب على سؤال: Do you like...? و Do you want a/an...? مع الفواكه والمشروبات والأطعمة غير المعدودة.",
                    englishLines = listOf(
                        "I like bananas, and I like apples, but I don't like dates." to "أحب الموز والتفاح، لكني لا أحب التمر.",
                        "Do you want an egg or an orange?" to "هل تريد بيضة أم برتقالة؟",
                        "Does Bob want coffee? No, he wants tea." to "هل يريد بوب قهوة؟ لا، يريد شاياً."
                    ),
                    conanTipArabic = "تذكّر: في النفي والسؤال نستخدم (does / doesn't + want) بدون s على الفعل!"
                ),
                YemeniLessonSection(
                    id = "u4_s2",
                    titleArabic = "العبوات وقصة آن في المتجر",
                    titleEnglish = "Containers & Anne at the Shop",
                    pageLabel = "Pupil's Book pp.25–28 • Workbook pp.30–34",
                    explanationArabic = "ربط كل مشروب أو طعام بالعبوة المناسبة له، وقراءة قصة Anne وحوار البائع والمشتري.",
                    englishLines = listOf(
                        "a glass of water • a cup of coffee • a bottle of Pepsi" to "كوب ماء • فنجان قهوة • زجاجة بيبسي",
                        "a can of 7-up • a jar of coffee • a carton of milk" to "علبة مشروب غازي • برطمان قهوة • كرتون حليب",
                        "a packet of tea • a bag of rice" to "باكيت شاي • كيس أرز"
                    ),
                    conanTipArabic = "لربط خيارين بالإيجاب نستخدم (and)، وبالتخيير أو النفي نستخدم (or)!"
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u4_ex1",
                    promptArabic = "اختر الأداة المناسبة قبل (apple):",
                    questionEnglish = "Do you want ____ apple?",
                    options = listOf("a", "an", "some", "two"),
                    correctAnswer = "an",
                    explanationArabic = "الكلمة مفردة وتبدأ بصوت متحرك (a) لذلك نختار an."
                ),
                YemeniExercise(
                    id = "u4_ex2",
                    promptArabic = "اختر العبوة الصحيحة للأرز (rice) من ص 25:",
                    questionEnglish = "A ____ of rice.",
                    options = listOf("cup", "glass", "bag", "jar"),
                    correctAnswer = "bag",
                    explanationArabic = "الأرز يُشترى في كيس: a bag of rice."
                ),
                YemeniExercise(
                    id = "u4_ex3",
                    promptArabic = "اختر الفعل الصحيح بعد (Does Tom):",
                    questionEnglish = "Does Tom ____ cheese?",
                    options = listOf("likes", "like", "liking", "to like"),
                    correctAnswer = "like",
                    explanationArabic = "بعد Does يعود الفعل إلى أصله المجرد (like) بدون s."
                ),
                YemeniExercise(
                    id = "u4_ex4",
                    promptArabic = "أكمل الجملة المنفية بـ (and) أم (or):",
                    questionEnglish = "I haven't got a pen ____ a pencil.",
                    options = listOf("and", "or", "but", "so"),
                    correctAnswer = "or",
                    explanationArabic = "في الجمل المنفية نربط بين شيئين بكلمة or كما في ملخص الوحدة 4 ص 28."
                )
            )
        )
    )
}
