package com.example.data.curriculum

import com.example.domain.model.BasicsLesson
import com.example.domain.model.ConversationScenario
import com.example.domain.model.ConversationTurn
import com.example.domain.model.LessonPhrase

object BasicsCurriculum {

    val lessons: List<BasicsLesson> = listOf(
        BasicsLesson(
            id = "case_greetings",
            caseNumber = 1,
            titleArabic = "القضية ١: التحيات والتعارف",
            titleEnglish = "Greetings & Introductions",
            summaryArabic = "تعلّم كيف تبدأ أي محادثة بالإنجليزية بثقة وتعرّف عن نفسك.",
            levelBadge = "مبتدئ A1",
            phrases = listOf(
                LessonPhrase(
                    id = "g1",
                    english = "Hello, my name is Conan.",
                    arabic = "مرحباً، اسمي كونان.",
                    phonetic = "/həˈloʊ maɪ neɪm ɪz ˈkoʊ.nən/",
                    arabicApproximation = "هَـلو، ماي نيم إز كونان",
                    grammarNoteArabic = "نستخدم (My name is...) لتقديم الاسم، وصوت الـ H يُنطق بوضوح كالهاء الخفيفة."
                ),
                LessonPhrase(
                    id = "g2",
                    english = "How are you today?",
                    arabic = "كيف حالك اليوم؟",
                    phonetic = "/haʊ ɑːr juː təˈdeɪ/",
                    arabicApproximation = "هاو آر يو تُوداي؟",
                    grammarNoteArabic = "للسؤال عن الحال نستخدم (How are you?). ركّز على مدّ كلمة (are)."
                ),
                LessonPhrase(
                    id = "g3",
                    english = "I am fine, thank you.",
                    arabic = "أنا بخير، شكراً لك.",
                    phonetic = "/aɪ æm faɪn θæŋk juː/",
                    arabicApproximation = "آي آم فاين، ثانك يو",
                    grammarNoteArabic = "حرفا TH في (thank) يُنطقان كحرف الثاء العربية بإخراج طرف اللسان."
                ),
                LessonPhrase(
                    id = "g4",
                    english = "Nice to meet you!",
                    arabic = "سعيد بلقائك!",
                    phonetic = "/naɪs tuː miːt juː/",
                    arabicApproximation = "نايس تو ميت يو",
                    grammarNoteArabic = "تُقال عند مقابلة شخص للمرة الأولى، وحرف C في (nice) يُنطق كالسين."
                )
            )
        ),
        BasicsLesson(
            id = "case_numbers_time",
            caseNumber = 2,
            titleArabic = "القضية ٢: الشفرات والأرقام والوقت",
            titleEnglish = "Numbers & Telling Time",
            summaryArabic = "الأرقام الأساسية والسؤال عن الساعة لحل ألغاز المواعيد.",
            levelBadge = "مبتدئ A1",
            phrases = listOf(
                LessonPhrase(
                    id = "n1",
                    english = "One, two, three, four, five.",
                    arabic = "واحد، اثنان، ثلاثة، أربعة، خمسة.",
                    phonetic = "/wʌn tuː θriː fɔːr faɪv/",
                    arabicApproximation = "وَن، تو، ثري، فور، فايف",
                    grammarNoteArabic = "انتبه لنطق (three) بالثاء وليس التاء، وحرف V في (five) كالفاء المهموسة المجهورة."
                ),
                LessonPhrase(
                    id = "n2",
                    english = "What time is it now?",
                    arabic = "كم الساعة الآن؟",
                    phonetic = "/wʌt taɪm ɪz ɪt naʊ/",
                    arabicApproximation = "وَات تايم إز إت ناو؟",
                    grammarNoteArabic = "حرف H في (What) صامت لا يُنطق، وتُوصل (is it) بسرعة في الكلام الطبيعي."
                ),
                LessonPhrase(
                    id = "n3",
                    english = "It is nine o'clock.",
                    arabic = "الساعة التاسعة تماماً.",
                    phonetic = "/ɪt ɪz naɪn əˈklɒk/",
                    arabicApproximation = "إت إز ناين أوكلوك",
                    grammarNoteArabic = "نستخدم (o'clock) فقط مع الساعات الكاملة بدون دقائق."
                ),
                LessonPhrase(
                    id = "n4",
                    english = "See you tomorrow morning.",
                    arabic = "أراك غداً صباحاً.",
                    phonetic = "/siː juː təˈmɒr.oʊ ˈmɔːr.nɪŋ/",
                    arabicApproximation = "سي يو تومورو مورنينغ",
                    grammarNoteArabic = "حرف G في نهاية (morning) يكون خفيفاً جداً ولا يُشدد كالجيم المصرية."
                )
            )
        ),
        BasicsLesson(
            id = "case_objects_articles",
            caseNumber = 3,
            titleArabic = "القضية ٣: أدوات التعريف وأشياء الغرفة",
            titleEnglish = "Objects & A / An / The",
            summaryArabic = "تسمية الأشياء من حولك واستخدام أدوات النكرة والمعرفة بدقة.",
            levelBadge = "مبتدئ A1",
            phrases = listOf(
                LessonPhrase(
                    id = "o1",
                    english = "This is a blue book.",
                    arabic = "هذا كتاب أزرق.",
                    phonetic = "/ðɪs ɪz ə bluː bʊk/",
                    arabicApproximation = "ذِس إز أ بلو بُوك",
                    grammarNoteArabic = "نستخدم (a) قبل الكلمة المفردة التي تبدأ بصوت ساكن، و(TH) في (This) كحرف الذال."
                ),
                LessonPhrase(
                    id = "o2",
                    english = "I have an apple and a pen.",
                    arabic = "لدي تفاحة وقلم.",
                    phonetic = "/aɪ hæv æn ˈæp.əl ænd ə pen/",
                    arabicApproximation = "آي هاف آن آبِل آند أ بِين",
                    grammarNoteArabic = "نستخدم (an) قبل الصوت المتحرك مثل (apple)، وانتبه لنفخة الهواء في حرف P في (pen)."
                ),
                LessonPhrase(
                    id = "o3",
                    english = "Where is the golden key?",
                    arabic = "أين المفتاح الذهبي؟",
                    phonetic = "/wer ɪz ðə ˈɡoʊl.dən kiː/",
                    arabicApproximation = "وير إز ذَ غولدن كي؟",
                    grammarNoteArabic = "نستخدم (the) عندما نتحدث عن شيء محدد ومعروف للطرفين."
                ),
                LessonPhrase(
                    id = "o4",
                    english = "The glasses are on the desk.",
                    arabic = "النظارة فوق المكتب.",
                    phonetic = "/ðə ˈɡlæs.ɪz ɑːr ɒn ðə desk/",
                    arabicApproximation = "ذَ غلاسِز آر أون ذَ ديسك",
                    grammarNoteArabic = "كلمة (glasses) جمع دائماً في الإنجليزية لذا تأخذ الفعل (are)."
                )
            )
        ),
        BasicsLesson(
            id = "case_daily_verbs",
            caseNumber = 4,
            titleArabic = "القضية ٤: الأفعال اليومية الأساسية",
            titleEnglish = "Essential Action Verbs",
            summaryArabic = "أهم الأفعال التي تستخدمها كل يوم للتعبير عن أفعالك البسيطة.",
            levelBadge = "مبتدئ A1",
            phrases = listOf(
                LessonPhrase(
                    id = "v1",
                    english = "I read and write every day.",
                    arabic = "أنا أقرأ وأكتب كل يوم.",
                    phonetic = "/aɪ riːd ænd raɪt ˈev.ri deɪ/",
                    arabicApproximation = "آي ريد آند رايت إيفري داي",
                    grammarNoteArabic = "حرف W في بداية (write) صامت تماماً ولا يُنطق!"
                ),
                LessonPhrase(
                    id = "v2",
                    english = "Please open the window.",
                    arabic = "من فضلك افتح النافذة.",
                    phonetic = "/pliːz ˈoʊ.pən ðə ˈwɪn.doʊ/",
                    arabicApproximation = "بليز أوبن ذَ ويندو",
                    grammarNoteArabic = "للطلب المهذب نضع (Please) في بداية الجملة أو نهايتها مع فعل الأمر."
                ),
                LessonPhrase(
                    id = "v3",
                    english = "Listen carefully and speak slowly.",
                    arabic = "استمع جيداً وتحدث ببطء.",
                    phonetic = "/ˈlɪs.ən ˈker.fəl.i ænd spiːk ˈsloʊ.li/",
                    arabicApproximation = "لِسِن كيرفولي آند سبيك سلولي",
                    grammarNoteArabic = "حرف T في وسط كلمة (listen) صامت ولا يُنطق."
                ),
                LessonPhrase(
                    id = "v4",
                    english = "I want to learn English.",
                    arabic = "أريد أن أتعلم الإنجليزية.",
                    phonetic = "/aɪ wɒnt tuː lɜːrn ˈɪŋ.ɡlɪʃ/",
                    arabicApproximation = "آي وونت تو ليرن إنغليش",
                    grammarNoteArabic = "بعد الفعل (want) نضع (to) ثم الفعل في صيغته الأساسية بدون إضافات."
                )
            )
        ),
        BasicsLesson(
            id = "case_wh_questions",
            caseNumber = 5,
            titleArabic = "القضية ٥: أسئلة التحقيق (Wh- Questions)",
            titleEnglish = "Asking Wh- Questions",
            summaryArabic = "أدوات الاستفهام التي يحتاجها كل محقق لطرح الأسئلة الصحيحة.",
            levelBadge = "أساسي A1+",
            phrases = listOf(
                LessonPhrase(
                    id = "q1",
                    english = "What is your favorite color?",
                    arabic = "ما هو لونك المفضل؟",
                    phonetic = "/wʌt ɪz jʊr ˈfeɪ.vər.ɪt ˈkʌl.ər/",
                    arabicApproximation = "وات إز يور فيفوريت كَلَر؟",
                    grammarNoteArabic = "نستخدم (What) للسؤال عن الأشياء والمعلومات."
                ),
                LessonPhrase(
                    id = "q2",
                    english = "Who is your English teacher?",
                    arabic = "مَن هو معلمك للغة الإنجليزية؟",
                    phonetic = "/huː ɪz jʊr ˈɪŋ.ɡlɪʃ ˈtiː.tʃər/",
                    arabicApproximation = "هو إز يور إنغليش تيتشر؟",
                    grammarNoteArabic = "في كلمة (Who) حرف W صامت وننطق (هو) مباشرة."
                ),
                LessonPhrase(
                    id = "q3",
                    english = "Why are you smiling?",
                    arabic = "لماذا تبتسم؟",
                    phonetic = "/waɪ ɑːr juː ˈsmaɪ.lɪŋ/",
                    arabicApproximation = "واي آر يو سمايلينغ؟",
                    grammarNoteArabic = "نستخدم (Why) للسؤال عن السبب."
                ),
                LessonPhrase(
                    id = "q4",
                    english = "Can you help me please?",
                    arabic = "هل يمكنك مساعدتي من فضلك؟",
                    phonetic = "/kæn juː help miː pliːz/",
                    arabicApproximation = "كان يو هيلب مي بليز؟",
                    grammarNoteArabic = "السؤال بـ (Can you...?) طريقة مهذبة وسهلة لطلب المساعدة."
                )
            )
        ),
        BasicsLesson(
            id = "case_city_cafe",
            caseNumber = 6,
            titleArabic = "القضية ٦: في المدينة والمقهى",
            titleEnglish = "City & Cafe Phrases",
            summaryArabic = "عبارات عملية للطلب في المقهى والسؤال عن الاتجاهات والأسعار.",
            levelBadge = "أساسي A1+",
            phrases = listOf(
                LessonPhrase(
                    id = "c1",
                    english = "Excuse me, where is the library?",
                    arabic = "عفواً، أين المكتبة؟",
                    phonetic = "/ɪkˈskjuːz miː wer ɪz ðə ˈlaɪ.brer.i/",
                    arabicApproximation = "إكسكيوز مي، وير إز ذَ لايبراري؟",
                    grammarNoteArabic = "ابدأ دائماً بـ (Excuse me) للفت الانتباه بأدب."
                ),
                LessonPhrase(
                    id = "c2",
                    english = "Go straight and turn right.",
                    arabic = "سر للأمام مباشرة ثم انعطف يميناً.",
                    phonetic = "/ɡoʊ streɪt ænd tɜːrn raɪt/",
                    arabicApproximation = "غو ستريت آند تيرن رايت",
                    grammarNoteArabic = "حرفا GH في (straight) و(right) صامتان لا يُنطقان!"
                ),
                LessonPhrase(
                    id = "c3",
                    english = "A cup of tea, please.",
                    arabic = "كوب من الشاي من فضلك.",
                    phonetic = "/ə kʌp ʌv tiː pliːz/",
                    arabicApproximation = "أ كَب أوف تي، بليز",
                    grammarNoteArabic = "طريقة سريعة ومهذبة للطلب في أي مقهى أو مطعم."
                ),
                LessonPhrase(
                    id = "c4",
                    english = "How much is this book?",
                    arabic = "كم سعر هذا الكتاب؟",
                    phonetic = "/haʊ mʌtʃ ɪz ðɪs bʊk/",
                    arabicApproximation = "هاو مَتش إز ذِس بُوك؟",
                    grammarNoteArabic = "نستخدم (How much is...?) للسؤال عن سعر أي منتج مفرد."
                )
            )
        )
    ) + AdvancedGrammarCatalog.a1GrammarAdditions + AdvancedGrammarCatalog.levelA2ToCLessons

    val scenarios: List<ConversationScenario> = listOf(
        ConversationScenario(
            id = "scenario_intro",
            titleArabic = "التعارف الأول مع كونان",
            titleEnglish = "First Meeting",
            descriptionArabic = "تدرّب على تقديم نفسك والرد على أسئلة كونان البسيطة.",
            turns = listOf(
                ConversationTurn(
                    id = "t1",
                    conanPromptEnglish = "Hello! I am Detective Conan. Who are you?",
                    conanPromptArabic = "مرحباً! أنا المحقق كونان. مَن أنت؟",
                    expectedReplyEnglish = "Hello Conan, I am a new student.",
                    expectedReplyArabic = "مرحباً كونان، أنا طالب جديد.",
                    hintArabic = "قل: Hello Conan, I am a new student.",
                    acceptableKeywords = listOf("hello", "conan", "student", "i am")
                ),
                ConversationTurn(
                    id = "t2",
                    conanPromptEnglish = "Nice to meet you! How are you today?",
                    conanPromptArabic = "سعيد بلقائك! كيف حالك اليوم؟",
                    expectedReplyEnglish = "I am fine, thank you.",
                    expectedReplyArabic = "أنا بخير، شكراً لك.",
                    hintArabic = "قل: I am fine, thank you.",
                    acceptableKeywords = listOf("fine", "good", "great", "thank")
                ),
                ConversationTurn(
                    id = "t3",
                    conanPromptEnglish = "Great! Why do you want to learn English?",
                    conanPromptArabic = "رائع! لماذا تريد تعلم اللغة الإنجليزية؟",
                    expectedReplyEnglish = "I want to speak English well.",
                    expectedReplyArabic = "أريد أن أتحدث الإنجليزية جيداً.",
                    hintArabic = "قل: I want to speak English.",
                    acceptableKeywords = listOf("want", "learn", "speak", "english")
                )
            )
        ),
        ConversationScenario(
            id = "scenario_cafe",
            titleArabic = "مهمة في المقهى",
            titleEnglish = "At the Cafe",
            descriptionArabic = "اطلب مشروباً واسأل عن السعر بنطق واضح.",
            turns = listOf(
                ConversationTurn(
                    id = "c1",
                    conanPromptEnglish = "Welcome to the Detective Cafe! What would you like to drink?",
                    conanPromptArabic = "أهلاً بك في مقهى المحققين! ماذا تود أن تشرب؟",
                    expectedReplyEnglish = "A cup of coffee, please.",
                    expectedReplyArabic = "كوب من القهوة من فضلك.",
                    hintArabic = "قل: A cup of coffee, please. أو A cup of tea, please.",
                    acceptableKeywords = listOf("cup", "coffee", "tea", "water", "please")
                ),
                ConversationTurn(
                    id = "c2",
                    conanPromptEnglish = "Here you go! Would you like to ask the price?",
                    conanPromptArabic = "تفضل! هل تود السؤال عن السعر؟",
                    expectedReplyEnglish = "How much is this?",
                    expectedReplyArabic = "كم سعر هذا؟",
                    hintArabic = "قل: How much is this?",
                    acceptableKeywords = listOf("how", "much", "price")
                ),
                ConversationTurn(
                    id = "c3",
                    conanPromptEnglish = "It is three dollars. Thank you for visiting!",
                    conanPromptArabic = "السعر ثلاثة دولارات. شكراً لزيارتك!",
                    expectedReplyEnglish = "Thank you very much, goodbye!",
                    expectedReplyArabic = "شكراً جزيلاً لك، مع السلامة!",
                    hintArabic = "قل: Thank you, goodbye!",
                    acceptableKeywords = listOf("thank", "thanks", "bye", "goodbye")
                )
            )
        ),
        ConversationScenario(
            id = "scenario_clue",
            titleArabic = "لغز الغرفة السرية",
            titleEnglish = "Mystery Room Clue",
            descriptionArabic = "ساعد كونان في وصف الأشياء والألوان بالإنجليزية.",
            turns = listOf(
                ConversationTurn(
                    id = "m1",
                    conanPromptEnglish = "Look at the desk! What do you see on the table?",
                    conanPromptArabic = "انظر إلى المكتب! ماذا ترى على الطاولة؟",
                    expectedReplyEnglish = "I see a blue book and a key.",
                    expectedReplyArabic = "أرى كتاباً أزرق ومفتاحاً.",
                    hintArabic = "قل: I see a book and a key.",
                    acceptableKeywords = listOf("see", "book", "key", "pen")
                ),
                ConversationTurn(
                    id = "m2",
                    conanPromptEnglish = "Good observation! Where is the library in this city?",
                    conanPromptArabic = "ملاحظة جيدة! أين المكتبة في هذه المدينة؟",
                    expectedReplyEnglish = "Go straight and turn right.",
                    expectedReplyArabic = "سر للأمام مباشرة ثم انعطف يميناً.",
                    hintArabic = "قل: Go straight and turn right.",
                    acceptableKeywords = listOf("straight", "right", "left", "there")
                )
            )
        )
    )
}
