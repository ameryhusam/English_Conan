package com.example.data.curriculum

import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniExerciseType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem

object YemeniUnits1To2 {

    private fun v(en: String, ar: String, ph: String, exEn: String, exAr: String, cat: String) =
        YemeniVocabItem(en, ar, ph, exEn, exAr, cat)

    val units: List<YemeniUnit> = listOf(
        YemeniUnit(
            unitNumber = 1,
            id = "yemen7_u1",
            titleEnglish = "Unit 1: The English Alphabet & Numbers 1–10",
            titleArabic = "الوحدة 1: الحروف الإنجليزية والأرقام (1–10)",
            pupilBookPageRange = "ص 1–2",
            pupilStartPdfPage = 3,
            workbookPageRange = "ص 1–5",
            workbookStartPdfPage = 3,
            tutorIntroArabic = "أهلاً بك في الصف السابع! يبدأ كونان معك بجميع حروف الأبجدية الإنجليزية (A a – Z z) وتمييز الحروف المتشابهة (b, d, p, q, s) والأرقام من 1 إلى 10 قراءةً وكتابةً وإملاءً.",
            grammarRulesArabic = listOf(
                "كل حرف إنجليزي له شكل كبير (Capital: A–Z) في بداية الأسماء والجمل، وشكل صغير (Small: a–z).",
                "فرّق بين اتجاه الحروف المتشابهة: (b) بطنها لليمين للأعلى، (d) لليسار للأعلى، (p) لليمين للأسفل، (q) لليسار للأسفل.",
                "الأرقام من 1 إلى 10: one, two, three, four, five, six, seven, eight, nine, ten."
            ),
            vocabulary = listOf(
                v("Alphabet", "الأبجدية", "/ˈælfəbet/", "We learn the English alphabet.", "نتعلم الحروف الأبجدية الإنجليزية.", "أساسيات"),
                v("Capital letter", "حرف كبير", "/ˈkæpɪtəl/", "Write Capital B and small b.", "اكتب B الكبيرة و b الصغيرة.", "الحروف"),
                v("Small letter", "حرف صغير", "/smɔːl/", "Match capital to small letters.", "صِل الحرف الكبير بالصغير.", "الحروف"),
                v("Number", "رقم", "/ˈnʌmbər/", "Count the numbers one to ten.", "عُدّ الأرقام من واحد إلى عشرة.", "أرقام"),
                v("One", "واحد (1)", "/wʌn/", "I have one pen.", "لدي قلم واحد.", "أرقام"),
                v("Two", "اثنان (2)", "/tuː/", "Two books on the desk.", "كتابان على الطاولة.", "أرقام"),
                v("Three", "ثلاثة (3)", "/θriː/", "Three blue rulers.", "ثلاث مساطر زرقاء.", "أرقام"),
                v("Four", "أربعة (4)", "/fɔːr/", "Four chairs in class.", "أربعة كراسٍ في الفصل.", "أرقام"),
                v("Five", "خمسة (5)", "/faɪv/", "Five fingers on my hand.", "خمسة أصابع في يدي.", "أرقام"),
                v("Six", "ستة (6)", "/sɪks/", "Number six is a car.", "رقم ستة هو سيارة.", "أرقام"),
                v("Seven", "سبعة (7)", "/ˈsevən/", "Seven days in a week.", "سبعة أيام في الأسبوع.", "أرقام"),
                v("Eight", "ثمانية (8)", "/eɪt/", "Hassan is eight years old.", "حسن عمره ثماني سنوات.", "أرقام"),
                v("Nine", "تسعة (9)", "/naɪn/", "Nine green apples.", "تسع تفاحات خضراء.", "أرقام"),
                v("Ten", "عشرة (10)", "/ten/", "Count from one to ten.", "عُدّ من واحد إلى عشرة.", "أرقام")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u1_s1",
                    titleArabic = "الدرس 1: الحروف الأبجدية الكبيرة والصغيرة",
                    titleEnglish = "1.1 Capital & Small Letters (A–Z)",
                    pageLabel = "Pupil's Book p.1 • Workbook pp.1–4",
                    explanationArabic = "تدريب التعرف على جميع الحروف من A إلى Z، اتجاه الكتابة الصحيح في كراس النشاط، وربط الحرف الكبير بالحرف الصغير.",
                    englishLines = listOf(
                        "A a  B b  C c  D d  E e  F f  G g" to "المجموعة الأولى (A إلى G)",
                        "H h  I i  J j  K k  L l  M m  N n" to "المجموعة الثانية (H إلى N)",
                        "O o  P p  Q q  R r  S s  T t  U u" to "المجموعة الثالثة (O إلى U)",
                        "V v  W w  X x  Y y  Z z" to "المجموعة الرابعة (V إلى Z)"
                    ),
                    conanTipArabic = "انتبه: لا تخلط بين P (نفخة هواء) و B، وميّز كتابة b/d و p/q!"
                ),
                YemeniLessonSection(
                    id = "u1_s2",
                    titleArabic = "الدرس 2: الأرقام والعدّ (1 إلى 10)",
                    titleEnglish = "1.2 Numbers 1 to 10",
                    pageLabel = "Pupil's Book p.2 • Workbook p.5",
                    explanationArabic = "قراءة وكتابة الأرقام من 1 إلى 10 بالحروف، وحل مسائل العدّ والتسلسل في كتاب النشاط.",
                    englishLines = listOf(
                        "1 one  •  2 two  •  3 three  •  4 four  •  5 five" to "الأرقام من 1 إلى 5",
                        "6 six  •  7 seven  •  8 eight  •  9 nine  •  10 ten" to "الأرقام من 6 إلى 10",
                        "Teacher: Count from one to ten! — Pupil: One, two, three..." to "حوار العدّ في الصف"
                    ),
                    conanTipArabic = "في (three) أخرج طرف اللسان لصوت th، وفي (eight) الحرفان gh صامتان!"
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u1_ex1",
                    lessonId = "u1_s1",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الحرف الصغير المطابق للحرف الكبير (B) — WB p.3:",
                    questionEnglish = "Which small letter matches Capital B?",
                    options = listOf("d", "b", "p", "q"),
                    correctAnswer = "b",
                    explanationArabic = "الحرف الصغير لـ B هو b، بينما d يخص D."
                ),
                YemeniExercise(
                    id = "u1_ex2",
                    lessonId = "u1_s1",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الحرف الصغير المطابق للحرف الكبير (G):",
                    questionEnglish = "Which small letter matches Capital G?",
                    options = listOf("q", "j", "g", "p"),
                    correctAnswer = "g",
                    explanationArabic = "الحرف الصغير لـ G هو g."
                ),
                YemeniExercise(
                    id = "u1_ex3",
                    lessonId = "u1_s2",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة للرقم (3):",
                    questionEnglish = "Complete the spelling of number 3:",
                    letterMask = "t _ r _ e",
                    missingLettersHint = "الحروف الناقصة: h, e",
                    options = listOf("three", "tree", "there", "throw"),
                    correctAnswer = "three",
                    explanationArabic = "تُكتب three بإضافة h و e."
                ),
                YemeniExercise(
                    id = "u1_ex4",
                    lessonId = "u1_s2",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة للرقم (8):",
                    questionEnglish = "Complete the spelling of number 8:",
                    letterMask = "e _ g _ t",
                    missingLettersHint = "الحروف الناقصة: i, h",
                    options = listOf("eight", "eigt", "eght", "ate"),
                    correctAnswer = "eight",
                    explanationArabic = "تُكتب eight بحرفي gh الصامتين."
                ),
                YemeniExercise(
                    id = "u1_ex5",
                    lessonId = "u1_s2",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل الحوار بين المعلم والطالب في الدرس الأول:",
                    questionEnglish = "Complete the pupil's reply:",
                    dialogueLines = listOf(
                        "Teacher" to "What number comes after six?",
                        "Pupil" to "____"
                    ),
                    options = listOf("Five", "Seven", "Eight", "Nine"),
                    correctAnswer = "Seven",
                    explanationArabic = "بعد ستة (six) يأتي سبعة (seven)."
                ),
                YemeniExercise(
                    id = "u1_ex6",
                    lessonId = "u1_s1",
                    type = YemeniExerciseType.VOCAB_OR_PHONICS,
                    promptArabic = "ما الترتيب الصحيح للحروف التالية؟",
                    questionEnglish = "L, M, N, ____ , P, Q",
                    options = listOf("K", "O", "R", "U"),
                    correctAnswer = "O",
                    explanationArabic = "الترتيب الأبجدي هو L, M, N, O, P, Q."
                )
            )
        ),
        YemeniUnit(
            unitNumber = 2,
            id = "yemen7_u2",
            titleEnglish = "Unit 2: Greetings, Objects, Colours, Body & Location",
            titleArabic = "الوحدة 2: التحيات، الأشياء، الألوان، الجسم، والمكان",
            pupilBookPageRange = "ص 3–9",
            pupilStartPdfPage = 5,
            workbookPageRange = "ص 6–12",
            workbookStartPdfPage = 8,
            tutorIntroArabic = "الوحدة الثانية تغطي دروس Anne و Tom بالكامل: التحيات، سؤال What's this?، أغنية الألوان، الملكية (has got / have got)، أغنية أجزاء الجسم، وحروف المكان (in / on / under)، مع جميع مفردات قائمة الوحدة 2 (WB ص 84)!",
            grammarRulesArabic = listOf(
                "للسؤال عن شيء مفرد: What's this? والإجابة: It's a/an ... (مختصر What is / It is).",
                "الملكية: He / She / Tom / Anne + has got ، و I / You / They + have got.",
                "أفعال الكون: It is (للمفرد)، They are (للجمع مثل two books).",
                "حروف المكان: in (داخل)، on (على)، under (تحت)."
            ),
            vocabulary = listOf(
                v("Hello", "مرحباً", "/həˈloʊ/", "Hello, Anne!", "مرحباً يا آن!", "تحيات"),
                v("Good morning", "صباح الخير", "/ɡʊd ˈmɔːrnɪŋ/", "Good morning, Tom.", "صباح الخير يا توم.", "تحيات"),
                v("Goodbye", "مع السلامة", "/ɡʊdˈbaɪ/", "Goodbye, see you!", "وداعاً، أراك لاحقاً!", "تحيات"),
                v("'Bye", "باي / وداعاً", "/baɪ/", "'Bye, Tom!", "وداعاً يا توم!", "تحيات"),
                v("Yes", "نعم", "/jes/", "Yes, it is.", "نعم، هو كذلك.", "أساسيات"),
                v("No", "لا", "/noʊ/", "No, it's red.", "لا، إنه أحمر.", "أساسيات"),
                v("Bus", "حافلة", "/bʌs/", "It's a yellow bus.", "إنها حافلة صفراء.", "مواصلات"),
                v("Car", "سيارة", "/kɑːr/", "What's number 6? It's a car.", "ما رقم 6؟ إنها سيارة.", "مواصلات"),
                v("Plane", "طائرة", "/pleɪn/", "Look at the white plane.", "انظر إلى الطائرة البيضاء.", "مواصلات"),
                v("Boat", "قارب", "/boʊt/", "They have got a boat.", "هم لديهم قارب.", "مواصلات"),
                v("Bicycle", "دراجة", "/ˈbaɪsɪkəl/", "Tom has got a bicycle.", "توم لديه دراجة.", "مواصلات"),
                v("Pen", "قلم حبر", "/pen/", "The pen is under the chair.", "القلم تحت الكرسي.", "أدوات مدرسية"),
                v("Pencil", "قلم رصاص", "/ˈpensəl/", "What's this? It's a pencil.", "ما هذا؟ إنه قلم رصاص.", "أدوات مدرسية"),
                v("Book", "كتاب", "/bʊk/", "Open your English book.", "افتح كتابك الإنجليزي.", "أدوات مدرسية"),
                v("Ruler", "مسطرة", "/ˈruːlər/", "My ruler is green.", "مسطرتي خضراء.", "أدوات مدرسية"),
                v("Rubber", "ممحاة", "/ˈrʌbər/", "Pass the rubber, please.", "ناولني الممحاة من فضلك.", "أدوات مدرسية"),
                v("Bag", "حقيبة", "/bæɡ/", "The ruler is in the bag.", "المسطرة داخل الحقيبة.", "أدوات مدرسية"),
                v("Desk", "طاولة مدرسية", "/desk/", "The book is on the desk.", "الكتاب على الطاولة.", "أثاث الصف"),
                v("Chair", "كرسي", "/tʃeər/", "Sit on the chair.", "اجلس على الكرسي.", "أثاث الصف"),
                v("Table", "طاولة", "/ˈteɪbəl/", "The cake is on the table.", "الكعكة على الطاولة.", "أثاث الصف"),
                v("Board", "سبورة", "/bɔːrd/", "Look at the board.", "انظر إلى السبورة.", "أثاث الصف"),
                v("Door", "باب", "/dɔːr/", "Open the door.", "افتح الباب.", "أثاث الصف"),
                v("Window", "نافذة", "/ˈwɪndoʊ/", "The bird is on the window.", "الطائر على النافذة.", "أثاث الصف"),
                v("Wall", "حائط", "/wɔːl/", "A picture on the wall.", "صورة على الحائط.", "أثاث الصف"),
                v("House", "منزل", "/haʊs/", "Anne is in the house.", "آن داخل المنزل.", "أماكن"),
                v("Boy", "ولد", "/bɔɪ/", "The boy has got a ball.", "الولد لديه كرة.", "أشخاص"),
                v("Girl", "بنت", "/ɡɜːrl/", "The girl has got a bag.", "البنت لديها حقيبة.", "أشخاص"),
                v("Man", "رجل", "/mæn/", "The man has got a car.", "الرجل لديه سيارة.", "أشخاص"),
                v("Woman", "امرأة", "/ˈwʊmən/", "The woman has got a camera.", "المرأة لديها كاميرا.", "أشخاص"),
                v("Ball", "كرة", "/bɔːl/", "Kick the red ball.", "اركل الكرة الحمراء.", "أشياء"),
                v("Radio", "مذياع", "/ˈreɪdioʊ/", "Dad has got a radio.", "أبي لديه مذياع.", "أشياء"),
                v("Camera", "كاميرا", "/ˈkæmrə/", "She has got a camera.", "هي لديها كاميرا.", "أشياء"),
                v("Cake", "كعكة", "/keɪk/", "A big chocolate cake.", "كعكة كبيرة.", "أشياء"),
                v("Red", "أحمر", "/red/", "Is this white? No, it's red.", "هل هذا أبيض؟ لا، أحمر.", "ألوان"),
                v("Blue", "أزرق", "/bluː/", "I have got a blue bag.", "لدي حقيبة زرقاء.", "ألوان"),
                v("Yellow", "أصفر", "/ˈjeloʊ/", "The bus is yellow.", "الحافلة صفراء.", "ألوان"),
                v("Green", "أخضر", "/ɡriːn/", "Green trees and yellow sun.", "أشجار خضراء وشمس صفراء.", "ألوان"),
                v("Brown", "بني", "/braʊn/", "A brown desk.", "طاولة بنية.", "ألوان"),
                v("Black", "أسود", "/blæk/", "A black pen.", "قلم أسود.", "ألوان"),
                v("White", "أبيض", "/waɪt/", "A white plane.", "طائرة بيضاء.", "ألوان"),
                v("Head", "رأس", "/hed/", "Touch your head.", "المس رأسك.", "أجزاء الجسم"),
                v("Eyes / Ears", "عيون / آذان", "/aɪz/ /ɪərz/", "Two eyes and two ears.", "عينان وأذنان.", "أجزاء الجسم"),
                v("Mouth / Nose", "فم / أنف", "/maʊθ/ /noʊz/", "Point to your mouth and nose.", "أشر إلى فمك وأنفك.", "أجزاء الجسم"),
                v("Hands / Arms", "يدان / أذرع", "/hændz/ /ɑːrmz/", "Wash your hands.", "اغسل يديك.", "أجزاء الجسم"),
                v("Legs / Feet", "أرجل / أقدام", "/leɡz/ /fiːt/", "Arms, legs, hands and feet.", "أذرع وأرجل وأيدٍ وأقدام.", "أجزاء الجسم"),
                v("Fingers / Toes", "أصابع اليد / القدم", "/ˈfɪŋɡərz/", "Ten fingers and ten toes.", "عشرة أصابع يد وعشرة أصابع قدم.", "أجزاء الجسم"),
                v("Knee", "ركبة", "/niː/", "Touch your knee!", "المس ركبتك!", "أجزاء الجسم")
            ),
            sections = listOf(
                YemeniLessonSection(
                    id = "u2_s1",
                    titleArabic = "الدرس 1: التحيات (Anne & Tom)",
                    titleEnglish = "2.1 Greetings",
                    pageLabel = "Pupil's Book p.3 • Workbook p.6",
                    explanationArabic = "تعلم تحية الصباح Hello و Good morning والوداع Goodbye / 'Bye مع شخصيتي المنهج Anne و Tom.",
                    englishLines = listOf(
                        "Tom: Hello, Anne! — Anne: Hello, Tom!" to "توم: مرحباً آن! — آن: مرحباً توم!",
                        "Anne: Good morning, Tom." to "آن: صباح الخير يا توم.",
                        "Tom: Goodbye, Anne! — Anne: 'Bye!" to "توم: مع السلامة يا آن! — آن: وداعاً!"
                    ),
                    conanTipArabic = "تُستخدم Good morning في الصباح، و Hello في أي وقت."
                ),
                YemeniLessonSection(
                    id = "u2_s2",
                    titleArabic = "الدرس 2: ما هذا؟ (وسائل النقل والصف)",
                    titleEnglish = "2.2 What's this?",
                    pageLabel = "Pupil's Book p.4 • Workbook p.7",
                    explanationArabic = "اسأل عن المفرد بـ What's this? وأجب بـ It's a ... مع أدوات المدرسة ووسائل النقل.",
                    englishLines = listOf(
                        "What's this? It's a pencil / a book / a ruler / a rubber." to "ما هذا؟ إنه قلم رصاص / كتاب / مسطرة / ممحاة.",
                        "What's number 1? It's a bus. What's number 6? It's a car." to "ما رقم 1؟ إنها حافلة. ما رقم 6؟ إنها سيارة.",
                        "It's a plane / a pen / a desk / a chair." to "إنها طائرة / قلم حبر / طاولة / كرسي."
                    ),
                    conanTipArabic = "What's = What is ، و It's = It is."
                ),
                YemeniLessonSection(
                    id = "u2_s3",
                    titleArabic = "الدرس 3: أغنية الألوان (Colours)",
                    titleEnglish = "2.3 Song: Colours",
                    pageLabel = "Pupil's Book p.5 • Workbook p.8",
                    explanationArabic = "تعلّم الألوان السبعة الأساسية والسؤال والجواب بـ Yes / No.",
                    englishLines = listOf(
                        "Red and yellow, green and blue, brown and black and white." to "أحمر وأصفر، أخضر وأزرق، بني وأسود وأبيض.",
                        "Is this white? — No, it's red." to "هل هذا أبيض؟ — لا، إنه أحمر.",
                        "Is this a blue car? — Yes, it is." to "هل هذه سيارة زرقاء؟ — نعم، هي كذلك."
                    ),
                    conanTipArabic = "الصفة تسبق الاسم في الإنجليزية: نقول a blue car وليس a car blue!"
                ),
                YemeniLessonSection(
                    id = "u2_s4",
                    titleArabic = "الدرس 4: الملكية (has got / have got)",
                    titleEnglish = "2.4 Possession: He/She has got & They have got",
                    pageLabel = "Pupil's Book p.6 • Workbook p.9",
                    explanationArabic = "عبّر عمّا يملكه الولد والبنت والرجل والمرأة: boy, girl, man, woman.",
                    englishLines = listOf(
                        "Tom has got a ball and a bicycle." to "توم لديه كرة ودراجة.",
                        "Anne has got a camera and a bag." to "آن لديها كاميرا وحقيبة.",
                        "They have got a boat and a radio." to "هم لديهم قارب ومذياع."
                    ),
                    conanTipArabic = "He / She / It تأخذ has got، بينما I / You / We / They تأخذ have got."
                ),
                YemeniLessonSection(
                    id = "u2_s5",
                    titleArabic = "الدرس 5: أغنية أجزاء الجسم (Parts of Body)",
                    titleEnglish = "2.5 Song: Parts of the Body",
                    pageLabel = "Pupil's Book p.7 • Workbook p.10",
                    explanationArabic = "ردّد أجزاء الجسم وحرّكها: الذراعين والأرجل والأصابع والرأس والركبتين.",
                    englishLines = listOf(
                        "Head, eyes, ears, mouth and nose." to "الرأس، العيون، الآذان، الفم والأنف.",
                        "Arms and legs, hands and feet, fingers and toes." to "الأذرع والأرجل، الأيدي والأقدام، أصابع اليد والقدم.",
                        "Touch your head and knees!" to "المس رأسك وركبتيك!"
                    ),
                    conanTipArabic = "مفرد قدم foot والجمع الشاذ feet! وفي knee حرف k صامت."
                ),
                YemeniLessonSection(
                    id = "u2_s6",
                    titleArabic = "الدرس 6: أين هم؟ وحروف المكان + الملخص",
                    titleEnglish = "2.6 Where is / Where are (in, on, under)",
                    pageLabel = "Pupil's Book pp.8–9 • Workbook pp.11–12",
                    explanationArabic = "حدّد مكان المفرد (It's) والجمع (They are) باستخدام in / on / under.",
                    englishLines = listOf(
                        "Where is the pen? It's under the chair." to "أين القلم؟ إنه تحت الكرسي.",
                        "Where are the books? They are on the table." to "أين الكتب؟ إنها على الطاولة.",
                        "The boy is in the house; the bird is on the window." to "الولد داخل المنزل؛ والطائر على النافذة."
                    ),
                    conanTipArabic = "للمفرد نسأل Where is...? وللجمع نسأل Where are...?."
                )
            ),
            workbookExercises = listOf(
                YemeniExercise(
                    id = "u2_ex1",
                    lessonId = "u2_s4",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر الصيغة الصحيحة للملكية مع (He / Ali):",
                    questionEnglish = "Ali ____ got a blue bicycle.",
                    options = listOf("have", "has", "are", "am"),
                    correctAnswer = "has",
                    explanationArabic = "الفاعل المفرد الغائب (Ali / Tom / Anne) يأخذ has got."
                ),
                YemeniExercise(
                    id = "u2_ex2",
                    lessonId = "u2_s6",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر فعل الكون المناسب للجمع (books):",
                    questionEnglish = "Where ____ the books? They are on the table.",
                    options = listOf("is", "am", "are", "has"),
                    correctAnswer = "are",
                    explanationArabic = "الاسم books جمع، فنستخدم are ونجيب بـ They are."
                ),
                YemeniExercise(
                    id = "u2_ex3",
                    lessonId = "u2_s6",
                    type = YemeniExerciseType.GRAMMAR_MCQ,
                    promptArabic = "اختر حرف المكان الصحيح (القطة بداخل الحقيبة):",
                    questionEnglish = "The ruler is ____ the bag.",
                    options = listOf("on", "in", "under", "to"),
                    correctAnswer = "in",
                    explanationArabic = "in = داخل، on = على، under = تحت."
                ),
                YemeniExercise(
                    id = "u2_ex4",
                    lessonId = "u2_s2",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (قلم رصاص):",
                    questionEnglish = "Complete the missing letters for (قلم رصاص):",
                    letterMask = "p _ n c _ l",
                    missingLettersHint = "الحروف الناقصة: e, i",
                    options = listOf("pencil", "pencel", "pansil", "pen"),
                    correctAnswer = "pencil",
                    explanationArabic = "تُكتب الكلمة الصحيحة pencil بحرفي e و i."
                ),
                YemeniExercise(
                    id = "u2_ex5",
                    lessonId = "u2_s4",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لكلمة (دراجة):",
                    questionEnglish = "Complete the missing letters for (دراجة):",
                    letterMask = "b _ c _ c l e",
                    missingLettersHint = "الحروف الناقصة: i, y",
                    options = listOf("bicycle", "bycicle", "bicicle", "bicycel"),
                    correctAnswer = "bicycle",
                    explanationArabic = "كلمة bicycle تُكتب بحرف i أولاً ثم y."
                ),
                YemeniExercise(
                    id = "u2_ex6",
                    lessonId = "u2_s5",
                    type = YemeniExerciseType.MISSING_LETTERS,
                    promptArabic = "أكمل الحروف الناقصة لجزء الجسم (نافذة / أو ركبة): أكمل كلمة (نافذة):",
                    questionEnglish = "Complete the word for (نافذة):",
                    letterMask = "w _ n d _ w",
                    missingLettersHint = "الحروف الناقصة: i, o",
                    options = listOf("window", "wendow", "windaw", "wendo"),
                    correctAnswer = "window",
                    explanationArabic = "كلمة window (نافذة) تبدأ بـ wi وتنتهي بـ ow."
                ),
                YemeniExercise(
                    id = "u2_ex7",
                    lessonId = "u2_s1",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل محادثة الصباح بين آن وتوم (PB ص 3):",
                    questionEnglish = "Complete Tom's greeting:",
                    dialogueLines = listOf(
                        "Anne" to "Good morning, Tom!",
                        "Tom" to "____"
                    ),
                    options = listOf("Good morning, Anne!", "It's a yellow bus.", "I have got a bag.", "Under the desk."),
                    correctAnswer = "Good morning, Anne!",
                    explanationArabic = "الرد المهذب على Good morning هو Good morning!"
                ),
                YemeniExercise(
                    id = "u2_ex8",
                    lessonId = "u2_s3",
                    type = YemeniExerciseType.COMPLETE_DIALOGUE,
                    promptArabic = "أكمل المحادثة عن اللون (PB ص 5):",
                    questionEnglish = "Complete the answer about the colour:",
                    dialogueLines = listOf(
                        "Tom" to "Is this ball white?",
                        "Anne" to "____"
                    ),
                    options = listOf("No, it's red.", "They are chairs.", "Goodbye!", "Good morning."),
                    correctAnswer = "No, it's red.",
                    explanationArabic = "للإجابة بالنفي عن لون مفرد نقول: No, it's red."
                )
            )
        )
    )
}
