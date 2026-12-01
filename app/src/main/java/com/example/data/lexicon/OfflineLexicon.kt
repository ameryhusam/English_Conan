package com.example.data.lexicon

data class LexiconEntry(
    val word: String,
    val arabic: String,
    val phonetic: String,
    val partOfSpeech: String,
    val exampleEnglish: String,
    val exampleArabic: String
)

object OfflineLexicon {

    private val cleanRegex = Regex("[^a-z\\s-]")
    private val nonAlphaSplitRegex = Regex("[^A-Za-z]+")

    private val entries: Map<String, LexiconEntry> by lazy {
        rawEntries.associateBy { it.word.lowercase() }
    }

    fun lookup(query: String): LexiconEntry? {
        val cleaned = query.trim().lowercase()
            .replace(cleanRegex, "")
            .trim()
        if (cleaned.isBlank()) return null

        entries[cleaned]?.let { return it }

        // Handle multi-word ML Kit labels like "coffee cup" or "mobile phone"
        if (cleaned.contains(" ")) {
            val parts = cleaned.split(" ").filter { it.isNotBlank() }
            for (part in parts.reversed()) {
                entries[part]?.let { return it }
            }
        }

        // Morphological suffix stripping for regular plurals / verbs
        val candidates = buildList {
            if (cleaned.endsWith("ies") && cleaned.length > 4) add(cleaned.dropLast(3) + "y")
            if (cleaned.endsWith("es") && cleaned.length > 3) add(cleaned.dropLast(2))
            if (cleaned.endsWith("s") && cleaned.length > 2) add(cleaned.dropLast(1))
            if (cleaned.endsWith("ing") && cleaned.length > 4) {
                add(cleaned.dropLast(3))
                add(cleaned.dropLast(3) + "e")
            }
            if (cleaned.endsWith("ed") && cleaned.length > 3) {
                add(cleaned.dropLast(2))
                add(cleaned.dropLast(1))
            }
        }
        for (candidate in candidates) {
            entries[candidate]?.let { return it }
        }
        return null
    }

    fun translateWordsFromText(text: String): List<Pair<String, LexiconEntry?>> {
        val tokens = text.split(nonAlphaSplitRegex)
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinctBy { it.lowercase() }
        return tokens.map { token -> token to lookup(token) }
    }

    private fun e(
        w: String,
        ar: String,
        ph: String,
        pos: String,
        exEn: String,
        exAr: String
    ) = LexiconEntry(w, ar, ph, pos, exEn, exAr)

    private val rawEntries: List<LexiconEntry> = listOf(
        // Greetings & Basics
        e("hello", "مرحباً", "/həˈloʊ/", "تحية", "Hello! Nice to meet you.", "مرحباً! سررت بلقائك."),
        e("hi", "أهلاً", "/haɪ/", "تحية", "Hi, my friend!", "أهلاً يا صديقي!"),
        e("welcome", "أهلاً وسهلاً", "/ˈwel.kəm/", "تحية", "Welcome to our office.", "أهلاً بك في مكتبنا."),
        e("good", "جيد", "/ɡʊd/", "صفة", "That is a good clue.", "هذا دليل جيد."),
        e("morning", "صباح", "/ˈmɔːr.nɪŋ/", "اسم", "Good morning, Detective!", "صباح الخير أيها المحقق!"),
        e("afternoon", "بعد الظهر", "/ˌæf.tərˈnuːn/", "اسم", "Good afternoon everyone.", "طاب مساؤكم جميعاً."),
        e("evening", "مساء", "/ˈiːv.nɪŋ/", "اسم", "Good evening, sir.", "مساء الخير يا سيدي."),
        e("night", "ليل", "/naɪt/", "اسم", "Good night and sleep well.", "تصبح على خير ونم جيداً."),
        e("goodbye", "مع السلامة", "/ˌɡʊdˈbaɪ/", "تحية", "Goodbye, see you tomorrow.", "مع السلامة، أراك غداً."),
        e("bye", "وداعاً", "/baɪ/", "تحية", "Bye for now!", "وداعاً الآن!"),
        e("please", "من فضلك", "/pliːz/", "أدب", "Please speak slowly.", "من فضلك تحدث ببطء."),
        e("thank", "يشكر", "/θæŋk/", "فعل", "Thank you very much.", "شكراً جزيلاً لك."),
        e("thanks", "شكراً", "/θæŋks/", "تعبير", "Thanks for your help!", "شكراً لمساعدتك!"),
        e("sorry", "آسف", "/ˈsɒr.i/", "صفة", "Sorry, I did not hear you.", "آسف، لم أسمعك."),
        e("excuse", "يعذر / عفواً", "/ɪkˈskjuːz/", "فعل", "Excuse me, where is the exit?", "عفواً، أين المخرج؟"),
        e("yes", "نعم", "/jes/", "تعبير", "Yes, that is right.", "نعم، هذا صحيح."),
        e("no", "لا", "/noʊ/", "تعبير", "No, thank you.", "لا، شكراً لك."),
        e("okay", "حسناً", "/oʊˈkeɪ/", "تعبير", "Okay, let us start!", "حسناً، لنبدأ!"),
        e("fine", "بخير", "/faɪn/", "صفة", "I am fine, thank you.", "أنا بخير، شكراً لك."),
        e("great", "رائع", "/ɡreɪt/", "صفة", "Great job on your accent!", "عمل رائع في نطقك!"),
        e("help", "مساعدة / يساعد", "/help/", "فعل / اسم", "Can you help me?", "هل يمكنك مساعدتي؟"),
        e("name", "اسم", "/neɪm/", "اسم", "My name is Conan.", "اسمي كونان."),
        e("friend", "صديق", "/frend/", "اسم", "You are a good friend.", "أنت صديق جيد."),
        e("teacher", "معلم", "/ˈtiː.tʃər/", "اسم", "The teacher explains clearly.", "المعلم يشرح بوضوح."),
        e("student", "طالب", "/ˈstuː.dənt/", "اسم", "The student learns fast.", "الطالب يتعلم بسرعة."),
        e("english", "اللغة الإنجليزية", "/ˈɪŋ.ɡlɪʃ/", "اسم", "I speak English every day.", "أتحدث الإنجليزية كل يوم."),
        e("arabic", "اللغة العربية", "/ˈær.ə.bɪk/", "اسم", "Arabic is my language.", "العربية هي لغتي."),

        // Pronouns & Question Words
        e("who", "مَن", "/huː/", "أداة استفهام", "Who is at the door?", "مَن على الباب؟"),
        e("what", "ماذا / ما", "/wʌt/", "أداة استفهام", "What is this object?", "ما هذا الشيء؟"),
        e("where", "أين", "/wer/", "أداة استفهام", "Where is my book?", "أين كتابي؟"),
        e("when", "متى", "/wen/", "أداة استفهام", "When does class start?", "متى يبدأ الدرس؟"),
        e("why", "لماذا", "/waɪ/", "أداة استفهام", "Why is the window open?", "لماذا النافذة مفتوحة؟"),
        e("how", "كيف", "/haʊ/", "أداة استفهام", "How are you today?", "كيف حالك اليوم؟"),
        e("which", "أيّ", "/wɪtʃ/", "أداة استفهام", "Which key opens the box?", "أي مفتاح يفتح الصندوق؟"),
        e("this", "هذا / هذه", "/ðɪs/", "إشارة", "This is an important clue.", "هذا دليل مهم."),
        e("that", "ذلك / تلك", "/ðæt/", "إشارة", "Look at that building.", "انظر إلى ذلك المبنى."),
        e("here", "هنا", "/hɪr/", "ظرف", "Put the notebook here.", "ضع الدفتر هنا."),
        e("there", "هناك", "/ðer/", "ظرف", "The café is over there.", "المقهى هناك."),

        // Everyday Objects & ML Kit Image Labels
        e("book", "كتاب", "/bʊk/", "اسم", "I read a book every night.", "أقرأ كتاباً كل ليلة."),
        e("notebook", "دفتر ملاحظات", "/ˈnoʊt.bʊk/", "اسم", "Write the clue in your notebook.", "اكتب الدليل في دفترك."),
        e("paper", "ورقة / ورق", "/ˈpeɪ.pər/", "اسم", "There is a note on the paper.", "توجد ملاحظة على الورقة."),
        e("page", "صفحة", "/peɪdʒ/", "اسم", "Open page ten.", "افتح الصفحة العاشرة."),
        e("pen", "قلم حبر", "/pen/", "اسم", "May I borrow your pen?", "هل يمكنني استعارة قلمك؟"),
        e("pencil", "قلم رصاص", "/ˈpen.səl/", "اسم", "Draw a circle with a pencil.", "ارسم دائرة بقلم رصاص."),
        e("cup", "كوب / فنجان", "/kʌp/", "اسم", "A cup of hot tea, please.", "كوب من الشاي الساخن من فضلك."),
        e("mug", "كوب كبير", "/mʌɡ/", "اسم", "This blue mug is mine.", "هذا الكوب الأزرق لي."),
        e("glass", "كأس زجاجي / زجاج", "/ɡlæs/", "اسم", "Drink a glass of water.", "اشرب كأساً من الماء."),
        e("glasses", "نظارة", "/ˈɡlæs.ɪz/", "اسم", "Conan wears round glasses.", "يرتدي كونان نظارة مستديرة."),
        e("eyewear", "نظارات", "/ˈaɪ.wer/", "اسم", "Clean your eyewear carefully.", "نظف نظارتك بعناية."),
        e("bottle", "زجاجة / قارورة", "/ˈbɒt.əl/", "اسم", "Bring a bottle of water.", "أحضر زجاجة ماء."),
        e("water", "ماء", "/ˈwɔː.tər/", "اسم", "Water is essential for life.", "الماء ضروري للحياة."),
        e("coffee", "قهوة", "/ˈkɒf.i/", "اسم", "I drink coffee in the morning.", "أشرب القهوة في الصباح."),
        e("tea", "شاي", "/tiː/", "اسم", "Would you like some tea?", "هل ترغب ببعض الشاي؟"),
        e("milk", "حليب", "/mɪlk/", "اسم", "Cold milk is fresh.", "الحليب البارد طازج."),
        e("bread", "خبز", "/bred/", "اسم", "Fresh bread smells delicious.", "رائحة الخبز الطازج شهية."),
        e("food", "طعام", "/fuːd/", "اسم", "The food is ready.", "الطعام جاهز."),
        e("fruit", "فاكهة", "/fruːt/", "اسم", "Eat fresh fruit daily.", "تناول الفاكهة الطازجة يومياً."),
        e("apple", "تفاحة", "/ˈæp.əl/", "اسم", "An apple a day keeps you healthy.", "تفاحة في اليوم تبقيك بصحة جيدة."),
        e("banana", "موزة", "/bəˈnæn.ə/", "اسم", "The banana is yellow.", "الموزة صفراء."),
        e("orange", "برتقالة / برتقالي", "/ˈɔːr.ɪndʒ/", "اسم / صفة", "I want an orange juice.", "أريد عصير برتقال."),
        e("plate", "طبق / صحن", "/pleɪt/", "اسم", "Put the cake on the plate.", "ضع الكعكة على الطبق."),
        e("bowl", "وعاء / سلطانية", "/boʊl/", "اسم", "A bowl of soup.", "وعاء من الحساء."),
        e("spoon", "ملعقة", "/spuːn/", "اسم", "Use a clean spoon.", "استخدم ملعقة نظيفة."),
        e("fork", "شوكة", "/fɔːrk/", "اسم", "Hold the fork gently.", "أمسك الشوكة برفق."),
        e("knife", "سكين", "/naɪf/", "اسم", "Be careful with the knife.", "كن حذراً مع السكين."),
        e("phone", "هاتف", "/foʊn/", "اسم", "My phone is on the desk.", "هاتفي على المكتب."),
        e("mobile", "جوال / محمول", "/ˈmoʊ.bəl/", "اسم / صفة", "Check your mobile phone.", "تحقق من هاتفك المحمول."),
        e("smartphone", "هاتف ذكي", "/ˈsmɑːrt.foʊn/", "اسم", "I learn English on my smartphone.", "أتعلم الإنجليزية على هاتفي الذكي."),
        e("computer", "حاسوب", "/kəmˈpjuː.tər/", "اسم", "The computer is very fast.", "الحاسوب سريع جداً."),
        e("laptop", "حاسوب محمول", "/ˈlæp.tɒp/", "اسم", "She works on a laptop.", "هي تعمل على حاسوب محمول."),
        e("keyboard", "لوحة مفاتيح", "/ˈkiː.bɔːrd/", "اسم", "Type your answer on the keyboard.", "اكتب إجابتك على لوحة المفاتيح."),
        e("mouse", "فأرة", "/maʊs/", "اسم", "Click the mouse button.", "انقر على زر الفأرة."),
        e("screen", "شاشة", "/skriːn/", "اسم", "Look at the screen.", "انظر إلى الشاشة."),
        e("monitor", "شاشة عرض", "/ˈmɒn.ɪ.tər/", "اسم", "The monitor is bright.", "شاشة العرض ساطعة."),
        e("camera", "كاميرا", "/ˈkæm.ər.ə/", "اسم", "Point the camera at the word.", "وجّه الكاميرا نحو الكلمة."),
        e("chair", "كرسي", "/tʃer/", "اسم", "Please sit on the chair.", "من فضلك اجلس على الكرسي."),
        e("table", "طاولة", "/ˈteɪ.bəl/", "اسم", "The keys are on the table.", "المفاتيح على الطاولة."),
        e("desk", "مكتب", "/desk/", "اسم", "Conan sits at his desk.", "يجلس كونان على مكتبه."),
        e("furniture", "أثاث", "/ˈfɜːr.nɪ.tʃər/", "اسم", "This room has wooden furniture.", "هذه الغرفة بها أثاث خشبي."),
        e("sofa", "أريكة", "/ˈsoʊ.fə/", "اسم", "Rest on the sofa.", "استرح على الأريكة."),
        e("couch", "كنبة / أريكة", "/kaʊtʃ/", "اسم", "The cat is on the couch.", "القطة على الأريكة."),
        e("bed", "سرير", "/bed/", "اسم", "Go to bed early.", "اذهب إلى السرير باكراً."),
        e("pillow", "وسادة", "/ˈpɪl.oʊ/", "اسم", "The pillow is soft.", "الوسادة ناعمة."),
        e("door", "باب", "/dɔːr/", "اسم", "Close the door quietly.", "أغلق الباب بهدوء."),
        e("window", "نافذة", "/ˈwɪn.doʊ/", "اسم", "Open the window for fresh air.", "افتح النافذة للهواء النقي."),
        e("wall", "حائط / جدار", "/wɔːl/", "اسم", "There is a map on the wall.", "توجد خريطة على الحائط."),
        e("floor", "أرضية / طابق", "/flɔːr/", "اسم", "Do not drop the glass on the floor.", "لا تسقط الكأس على الأرضية."),
        e("lamp", "مصباح", "/læmp/", "اسم", "Turn on the desk lamp.", "أشعل مصباح المكتب."),
        e("light", "ضوء / خفيف", "/laɪt/", "اسم / صفة", "The room has good light.", "الغرفة بها إضاءة جيدة."),
        e("key", "مفتاح", "/kiː/", "اسم", "We found the golden key!", "لقد وجدنا المفتاح الذهبي!"),
        e("watch", "ساعة يد / يشاهد", "/wɒtʃ/", "اسم / فعل", "Check the time on your watch.", "تحقق من الوقت في ساعتك."),
        e("clock", "ساعة حائط", "/klɒk/", "اسم", "The clock shows nine o'clock.", "الساعة تشير إلى التاسعة."),
        e("bag", "حقيبة", "/bæɡ/", "اسم", "My notebook is inside the bag.", "دفتري داخل الحقيبة."),
        e("backpack", "حقيبة ظهر", "/ˈbæk.pæk/", "اسم", "Pack your books in the backpack.", "ضع كتبك في حقيبة الظهر."),
        e("shoe", "حذاء", "/ʃuː/", "اسم", "Tie your shoe lace.", "اربط حذاءك."),
        e("footwear", "أحذية", "/ˈfʊt.wer/", "اسم", "Comfortable footwear helps you walk.", "الأحذية المريحة تساعدك على المشي."),
        e("hat", "قبعة", "/hæt/", "اسم", "The detective wears a blue hat.", "يرتدي المحقق قبعة زرقاء."),
        e("cap", "قبعة رياضية", "/kæp/", "اسم", "Put on your cap.", "ارتدِ قبعتك."),
        e("shirt", "قميص", "/ʃɜːrt/", "اسم", "He wears a white shirt.", "يرتدي قميصاً أبيض."),
        e("jacket", "سترة", "/ˈdʒæk.ɪt/", "اسم", "Put on a warm jacket.", "ارتدِ سترة دافئة."),
        e("clothing", "ملابس", "/ˈkloʊ.ðɪŋ/", "اسم", "Clean clothing looks neat.", "الملابس النظيفة تبدو أنيقة."),
        e("umbrella", "مظلة", "/ʌmˈbrel.ə/", "اسم", "Take an umbrella when it rains.", "خذ مظلة عندما تمطر."),
        e("money", "نقود / مال", "/ˈmʌn.i/", "اسم", "Save your money wisely.", "ادخر أموالك بحكمة."),
        e("coin", "عملة معدنية", "/kɔɪn/", "اسم", "I found a silver coin.", "وجدت عملة فضية."),
        e("card", "بطاقة", "/kɑːrd/", "اسم", "Show your library card.", "أبرز بطاقة المكتبة."),
        e("map", "خريطة", "/mæp/", "اسم", "Follow the city map.", "اتبع خريطة المدينة."),
        e("letter", "حرف / رسالة", "/ˈlet.ər/", "اسم", "Read every letter carefully.", "اقرأ كل حرف بعناية."),
        e("box", "صندوق", "/bɒks/", "اسم", "What is inside this box?", "ماذا يوجد داخل هذا الصندوق؟"),
        e("gift", "هدية", "/ɡɪft/", "اسم", "This book is a gift for you.", "هذا الكتاب هدية لك."),
        e("toy", "لعبة", "/tɔɪ/", "اسم", "The child likes this toy.", "يحب الطفل هذه اللعبة."),
        e("ball", "كرة", "/bɔːl/", "اسم", "Pass the ball to me.", "مرر الكرة إلي."),
        e("headphones", "سماعات رأس", "/ˈhed.foʊnz/", "اسم", "Use headphones to hear clearly.", "استخدم سماعات الرأس لتسمع بوضوح."),
        e("music", "موسيقى", "/ˈmjuː.zɪk/", "اسم", "Soft music helps you focus.", "الموسيقى الهادئة تساعدك على التركيز."),
        e("television", "تلفاز", "/ˈtel.ɪ.vɪʒ.ən/", "اسم", "Turn off the television.", "أطفئ التلفاز."),

        // Nature, Animals & Places
        e("flower", "زهرة", "/ˈflaʊ.ər/", "اسم", "The red flower smells sweet.", "الزهرة الحمراء رائحتها عطرة."),
        e("plant", "نبات / يزرع", "/plænt/", "اسم / فعل", "Water the green plant.", "اسقِ النبات الأخضر."),
        e("tree", "شجرة", "/triː/", "اسم", "A tall tree stands outside.", "تقف شجرة طويلة في الخارج."),
        e("leaf", "ورقة شجر", "/liːf/", "اسم", "A green leaf fell down.", "سقطت ورقة شجر خضراء."),
        e("cat", "قطة", "/kæt/", "اسم", "The cat is sleeping.", "القطة نائمة."),
        e("dog", "كلب", "/dɒɡ/", "اسم", "The dog is very friendly.", "الكلب ودود جداً."),
        e("bird", "طائر", "/bɜːrd/", "اسم", "A small bird is singing.", "طائر صغير يغرد."),
        e("animal", "حيوان", "/ˈæn.ɪ.məl/", "اسم", "Every animal needs water.", "كل حيوان يحتاج إلى الماء."),
        e("car", "سيارة", "/kɑːr/", "اسم", "The blue car stopped here.", "توقفت السيارة الزرقاء هنا."),
        e("vehicle", "مركبة", "/ˈviː.ɪ.kəl/", "اسم", "Check the vehicle number.", "تحقق من رقم المركبة."),
        e("bicycle", "دراجة هوائية", "/ˈbaɪ.sɪ.kəl/", "اسم", "I ride my bicycle to school.", "أركب دراجتي إلى المدرسة."),
        e("bus", "حافلة", "/bʌs/", "اسم", "Take the morning bus.", "اركب حافلة الصباح."),
        e("train", "قطار", "/treɪn/", "اسم", "The train arrives at six.", "يصل القطار في السادسة."),
        e("house", "منزل", "/haʊs/", "اسم", "Welcome to my house.", "أهلاً بك في منزلي."),
        e("home", "بيت / وطن", "/hoʊm/", "اسم", "I go home at five.", "أعود إلى البيت في الخامسة."),
        e("room", "غرفة", "/ruːm/", "اسم", "Clean your room today.", "نظف غرفتك اليوم."),
        e("school", "مدرسة", "/skuːl/", "اسم", "Children go to school.", "يذهب الأطفال إلى المدرسة."),
        e("library", "مكتبة", "/ˈlaɪ.brer.i/", "اسم", "Read quietly in the library.", "اقرأ بهدوء في المكتبة."),
        e("street", "شارع", "/striːt/", "اسم", "Cross the street safely.", "اعبر الشارع بأمان."),
        e("road", "طريق", "/roʊd/", "اسم", "Follow the main road.", "اتبع الطريق الرئيسي."),
        e("building", "مبنى", "/ˈbɪl.dɪŋ/", "اسم", "This building is tall.", "هذا المبنى طويل."),
        e("city", "مدينة", "/ˈsɪt.i/", "اسم", "The city is bright at night.", "المدينة مضيئة ليلاً."),
        e("sky", "سماء", "/skaɪ/", "اسم", "The sky is clear blue.", "السماء زرقاء صافية."),
        e("sun", "شمس", "/sʌn/", "اسم", "The sun shines brightly.", "تشرق الشمس بسطوع."),
        e("cloud", "سحابة", "/klaʊd/", "اسم", "Look at that white cloud.", "انظر إلى تلك السحابة البيضاء."),
        e("hand", "يد", "/hænd/", "اسم", "Raise your hand.", "ارفع يدك."),
        e("face", "وجه", "/feɪs/", "اسم", "Wash your face.", "اغسل وجهك."),
        e("eye", "عين", "/aɪ/", "اسم", "Keep an eye on the clue.", "راقب الدليل جيداً."),
        e("smile", "ابتسامة / يبتسم", "/smaɪl/", "اسم / فعل", "Start your day with a smile.", "ابدأ يومك بابتسامة."),
        e("person", "شخص", "/ˈpɜːr.sən/", "اسم", "A kind person helps others.", "الشخص اللطيف يساعد الآخرين."),

        // Numbers & Time
        e("zero", "صفر", "/ˈzɪr.oʊ/", "رقم", "Start from zero.", "ابدأ من الصفر."),
        e("one", "واحد", "/wʌn/", "رقم", "I have one question.", "لدي سؤال واحد."),
        e("two", "اثنان", "/tuː/", "رقم", "Wait two minutes.", "انتظر دقيقتين."),
        e("three", "ثلاثة", "/θriː/", "رقم", "Count to three.", "عُدّ إلى ثلاثة."),
        e("four", "أربعة", "/fɔːr/", "رقم", "There are four clues.", "توجد أربعة أدلة."),
        e("five", "خمسة", "/faɪv/", "رقم", "High five!", "أحسنت!"),
        e("six", "ستة", "/sɪks/", "رقم", "Six o'clock in the morning.", "السادسة صباحاً."),
        e("seven", "سبعة", "/ˈsev.ən/", "رقم", "Seven days in a week.", "سبعة أيام في الأسبوع."),
        e("eight", "ثمانية", "/eɪt/", "رقم", "Eight hours of sleep.", "ثماني ساعات من النوم."),
        e("nine", "تسعة", "/naɪn/", "رقم", "School starts at nine.", "تبدأ المدرسة في التاسعة."),
        e("ten", "عشرة", "/ten/", "رقم", "Ten out of ten!", "عشرة من عشرة!"),
        e("hundred", "مئة", "/ˈhʌn.drəd/", "رقم", "One hundred percent!", "مئة بالمئة!"),
        e("time", "وقت", "/taɪm/", "اسم", "What time is it?", "كم الساعة؟"),
        e("hour", "ساعة زمنية", "/ˈaʊər/", "اسم", "Practice for half an hour.", "تدرب لنصف ساعة."),
        e("minute", "دقيقة", "/ˈmɪn.ɪt/", "اسم", "Just one minute, please.", "دقيقة واحدة فقط من فضلك."),
        e("day", "يوم", "/deɪ/", "اسم", "Have a wonderful day!", "أتمنى لك يوماً رائعاً!"),
        e("week", "أسبوع", "/wiːk/", "اسم", "See you next week.", "أراك الأسبوع القادم."),
        e("month", "شهر", "/mʌnθ/", "اسم", "This month is exciting.", "هذا الشهر مشوق."),
        e("today", "اليوم", "/təˈdeɪ/", "ظرف", "What did you learn today?", "ماذا تعلمت اليوم؟"),
        e("tomorrow", "غداً", "/təˈmɒr.oʊ/", "ظرف", "We solve the case tomorrow.", "سنحل القضية غداً."),
        e("yesterday", "أمس", "/ˈjes.tər.deɪ/", "ظرف", "I practiced yesterday.", "تدربت بالأمس."),
        e("now", "الآن", "/naʊ/", "ظرف", "Speak now!", "تحدث الآن!"),

        // Colors
        e("red", "أحمر", "/red/", "لون", "Conan wears a red bow tie.", "يرتدي كونان ربطة عنق حمراء."),
        e("blue", "أزرق", "/bluː/", "لون", "His jacket is dark blue.", "سترته زرقاء داكنة."),
        e("green", "أخضر", "/ɡriːn/", "لون", "Green means correct!", "الأخضر يعني صحيح!"),
        e("yellow", "أصفر", "/ˈjel.oʊ/", "لون", "Yellow light means caution.", "الضوء الأصفر يعني الانتباه."),
        e("black", "أسود", "/blæk/", "لون", "Write with black ink.", "اكتب بحبر أسود."),
        e("white", "أبيض", "/waɪt/", "لون", "A clean white shirt.", "قميص أبيض نظيف."),
        e("brown", "بني", "/braʊn/", "لون", "A brown leather bag.", "حقيبة جلدية بنية."),
        e("pink", "وردي", "/pɪŋk/", "لون", "Pink flowers bloom.", "تتفتح الزهور الوردية."),
        e("purple", "بنفسجي", "/ˈpɜːr.pəl/", "لون", "A purple notebook.", "دفتر بنفسجي."),
        e("gray", "رمادي", "/ɡreɪ/", "لون", "Gray clouds in the sky.", "سحب رمادية في السماء."),
        e("gold", "ذهبي / ذهب", "/ɡoʊld/", "لون / اسم", "A gold magnifying glass.", "عدسة مكبرة ذهبية."),

        // Essential Verbs
        e("look", "ينظر", "/lʊk/", "فعل", "Look closely at the picture.", "انظر عن قرب إلى الصورة."),
        e("see", "يرى", "/siː/", "فعل", "I see an English word.", "أرى كلمة إنجليزية."),
        e("listen", "يستمع", "/ˈlɪs.ən/", "فعل", "Listen carefully to the sound.", "استمع جيداً إلى الصوت."),
        e("hear", "يسمع", "/hɪr/", "فعل", "Can you hear me clearly?", "هل تسمعني بوضوح؟"),
        e("speak", "يتحدث", "/spiːk/", "فعل", "Speak English with confidence.", "تحدث الإنجليزية بثقة."),
        e("talk", "يتكلم", "/tɔːk/", "فعل", "Let us talk about today.", "دعنا نتكلم عن اليوم."),
        e("say", "يقول", "/seɪ/", "فعل", "Say this sentence again.", "قل هذه الجملة مجدداً."),
        e("tell", "يخبر", "/tel/", "فعل", "Tell me the truth.", "أخبرني بالحقيقة."),
        e("ask", "يسأل", "/æsk/", "فعل", "Ask a polite question.", "اسأل سؤالاً مهذباً."),
        e("answer", "يجيب / إجابة", "/ˈæn.sər/", "فعل / اسم", "Your answer is correct.", "إجابتك صحيحة."),
        e("read", "يقرأ", "/riːd/", "فعل", "Read the sign on the door.", "اقرأ اللافتة على الباب."),
        e("write", "يكتب", "/raɪt/", "فعل", "Write new words down.", "دوّن الكلمات الجديدة."),
        e("learn", "يتعلم", "/lɜːrn/", "فعل", "We learn something new daily.", "نتعلم شيئاً جديداً يومياً."),
        e("study", "يدرس", "/ˈstʌd.i/", "فعل", "Study for ten minutes.", "ادرس لمدة عشر دقائق."),
        e("know", "يعرف", "/noʊ/", "فعل", "I know the answer!", "أنا أعرف الإجابة!"),
        e("think", "يفكر / يعتقد", "/θɪŋk/", "فعل", "Think before you speak.", "فكر قبل أن تتحدث."),
        e("understand", "يفهم", "/ˌʌn.dərˈstænd/", "فعل", "Do you understand this word?", "هل تفهم هذه الكلمة؟"),
        e("open", "يفتح / مفتوح", "/ˈoʊ.pən/", "فعل / صفة", "Open the book.", "افتح الكتاب."),
        e("close", "يغلق / قريب", "/kloʊz/", "فعل / صفة", "Close the window.", "أغلق النافذة."),
        e("take", "يأخذ", "/teɪk/", "فعل", "Take a photo of the text.", "التقط صورة للنص."),
        e("give", "يعطي", "/ɡɪv/", "فعل", "Give me a hint.", "أعطني تلميحاً."),
        e("make", "يصنع / يجعل", "/meɪk/", "فعل", "Make a simple sentence.", "كوّن جملة بسيطة."),
        e("find", "يجد", "/faɪnd/", "فعل", "Find the hidden clue.", "ابحث عن الدليل المخفي."),
        e("search", "يبحث", "/sɜːrtʃ/", "فعل", "Search your wordbook.", "ابحث في مفكرتك."),
        e("eat", "يأكل", "/iːt/", "فعل", "Let us eat lunch.", "هيا نتناول الغداء."),
        e("drink", "يشرب", "/drɪŋk/", "فعل", "Drink clean water.", "اشرب ماءً نظيفاً."),
        e("sleep", "ينام", "/sliːp/", "فعل", "Sleep well tonight.", "نم جيداً الليلة."),
        e("walk", "يمشي", "/wɔːk/", "فعل", "Walk straight ahead.", "امشِ للأمام مباشرة."),
        e("run", "يركض / يشغّل", "/rʌn/", "فعل", "Do not run inside.", "لا تركض في الداخل."),
        e("sit", "يجلس", "/sɪt/", "فعل", "Sit down, please.", "اجلس من فضلك."),
        e("stand", "يقف", "/stænd/", "فعل", "Stand up straight.", "قف منتصباً."),
        e("go", "يذهب", "/ɡoʊ/", "فعل", "Let us go now.", "هيا نذهب الآن."),
        e("come", "يأتي", "/kʌm/", "فعل", "Come here quickly!", "تعال إلى هنا بسرعة!"),
        e("buy", "يشتري", "/baɪ/", "فعل", "I want to buy a notebook.", "أريد شراء دفتر."),
        e("pay", "يدفع", "/peɪ/", "فعل", "Pay at the counter.", "ادفع عند الصندوق."),
        e("work", "يعمل / عمل", "/wɜːrk/", "فعل / اسم", "Hard work brings success.", "العمل الجاد يجلب النجاح."),
        e("play", "يلعب / يشغل", "/pleɪ/", "فعل", "Play the audio again.", "شغّل الصوت مجدداً."),
        e("like", "يحب / يعجبه", "/laɪk/", "فعل", "I like detective stories.", "أحب قصص المحققين."),
        e("love", "يحب", "/lʌv/", "فعل", "I love learning English.", "أحب تعلم الإنجليزية."),
        e("want", "يريد", "/wɒnt/", "فعل", "I want to practice speaking.", "أريد التدرب على التحدث."),
        e("need", "يحتاج", "/niːd/", "فعل", "You need more practice.", "تحتاج لمزيد من التدريب."),
        e("try", "يحاول", "/traɪ/", "فعل", "Try pronouncing it slowly.", "حاول نطقها ببطء."),
        e("check", "يتحقق / يفحص", "/tʃek/", "فعل", "Check your pronunciation.", "تحقق من نطقك."),
        e("save", "يحفظ", "/seɪv/", "فعل", "Save this word to review later.", "احفظ هذه الكلمة لمراجعتها لاحقاً."),
        e("start", "يبدأ", "/stɑːrt/", "فعل", "Start a new case.", "ابدأ قضية جديدة."),
        e("stop", "يتوقف / قف", "/stɒp/", "فعل", "Stop at the red sign.", "توقف عند الإشارة الحمراء."),

        // Adjectives, Signs & Detective Words
        e("big", "كبير", "/bɪɡ/", "صفة", "A big clue!", "دليل كبير!"),
        e("small", "صغير", "/smɔːl/", "صفة", "A small detail matters.", "التفصيل الصغير مهم."),
        e("new", "جديد", "/nuː/", "صفة", "Learn five new words.", "تعلم خمس كلمات جديدة."),
        e("old", "قديم / كبير السن", "/oʊld/", "صفة", "An old mystery book.", "كتاب ألغاز قديم."),
        e("hot", "حار / ساخن", "/hɒt/", "صفة", "Be careful, the tea is hot.", "انتبه، الشاي ساخن."),
        e("cold", "بارد", "/koʊld/", "صفة", "Cold water in summer.", "ماء بارد في الصيف."),
        e("fast", "سريع", "/fæst/", "صفة", "The fast train left.", "غادر القطار السريع."),
        e("slow", "بطيء", "/sloʊ/", "صفة", "Use slow playback to hear clearly.", "استخدم النطق البطيء لتسمع بوضوح."),
        e("easy", "سهل", "/ˈiː.zi/", "صفة", "English basics are easy with practice.", "أساسيات الإنجليزية سهلة مع التدريب."),
        e("hard", "صعب / صلب", "/hɑːrd/", "صفة", "Nothing is too hard for a detective.", "لا شيء صعب جداً على المحقق."),
        e("happy", "سعيد", "/ˈhæp.i/", "صفة", "I am happy to help you.", "أنا سعيد بمساعدتك."),
        e("right", "صحيح / يمين", "/raɪt/", "صفة / اتجاه", "Turn right at the corner.", "انعطف يميناً عند الزاوية."),
        e("left", "يسار", "/left/", "اتجاه", "The library is on the left.", "المكتبة على اليسار."),
        e("straight", "مباشرة / مستقيم", "/streɪt/", "اتجاه", "Go straight ahead.", "سر للأمام مباشرة."),
        e("correct", "صحيح", "/kəˈrekt/", "صفة", "Your sentence is completely correct!", "جملتك صحيحة تماماً!"),
        e("wrong", "خاطئ", "/rɒŋ/", "صفة", "Do not worry about wrong tries.", "لا تقلق بشأن المحاولات الخاطئة."),
        e("clean", "نظيف", "/kliːn/", "صفة", "Keep your desk clean.", "حافظ على نظافة مكتبك."),
        e("exit", "مخرج", "/ˈek.sɪt/", "اسم", "Follow the exit sign.", "اتبع لافتة المخرج."),
        e("entrance", "مدخل", "/ˈen.trəns/", "اسم", "Meet me at the entrance.", "قابلني عند المدخل."),
        e("push", "ادفع", "/pʊʃ/", "فعل", "Push the door to open.", "ادفع الباب لتفتحه."),
        e("pull", "اسحب", "/pʊl/", "فعل", "Pull the handle gently.", "اسحب المقبض بلطف."),
        e("warning", "تحذير", "/ˈwɔːr.nɪŋ/", "اسم", "Read the warning label.", "اقرأ ملصق التحذير."),
        e("danger", "خطر", "/ˈdeɪn.dʒər/", "اسم", "Stay away from danger.", "ابتعد عن الخطر."),
        e("menu", "قائمة طعام", "/ˈmen.juː/", "اسم", "May I see the menu?", "هل يمكنني رؤية قائمة الطعام؟"),
        e("price", "سعر", "/praɪs/", "اسم", "What is the price?", "كم السعر؟"),
        e("shop", "متجر", "/ʃɒp/", "اسم", "Visit the book shop.", "زر متجر الكتب."),
        e("store", "متجر", "/stɔːr/", "اسم", "The store opens at eight.", "يفتح المتجر في الثامنة."),
        e("clue", "دليل", "/kluː/", "اسم", "Every word is a new clue.", "كل كلمة هي دليل جديد."),
        e("case", "قضية", "/keɪs/", "اسم", "Case closed!", "أُغلقت القضية!"),
        e("detective", "محقق", "/dɪˈtek.tɪv/", "اسم", "A good detective listens carefully.", "المحقق الجيد يستمع بعناية."),
        e("mystery", "لغز", "/ˈmɪs.tər.i/", "اسم", "Solve the language mystery.", "حل لغز اللغة."),
        e("secret", "سر", "/ˈsiː.krət/", "اسم", "Practice is the secret to fluency.", "التدريب هو سر الطلاقة."),
        e("truth", "حقيقة", "/truːθ/", "اسم", "There is always one truth!", "هناك دائماً حقيقة واحدة!"),
        e("word", "كلمة", "/wɜːrd/", "اسم", "Pronounce each word clearly.", "انطق كل كلمة بوضوح."),
        e("text", "نص", "/tekst/", "اسم", "Scan any English text.", "امسح أي نص إنجليزي."),

        // Pronouns, Prepositions & Connectors
        e("you", "أنت / أنتم", "/juː/", "ضمير", "You are doing great!", "أنت تبلي بلاءً حسناً!"),
        e("he", "هو", "/hiː/", "ضمير", "He is a clever detective.", "هو محقق ذكي."),
        e("she", "هي", "/ʃiː/", "ضمير", "She reads every morning.", "هي تقرأ كل صباح."),
        e("we", "نحن", "/wiː/", "ضمير", "We learn together.", "نحن نتعلم معاً."),
        e("they", "هم / هن", "/ðeɪ/", "ضمير", "They live in a big city.", "هم يعيشون في مدينة كبيرة."),
        e("in", "في / داخل", "/ɪn/", "حرف جر", "The pen is in the bag.", "القلم داخل الحقيبة."),
        e("on", "على / فوق", "/ɒn/", "حرف جر", "The book is on the desk.", "الكتاب على المكتب."),
        e("under", "تحت", "/ˈʌn.dər/", "حرف جر", "Look under the table.", "انظر تحت الطاولة."),
        e("with", "مع / بـ", "/wɪð/", "حرف جر", "Come with me.", "تعال معي."),
        e("from", "مِن", "/frɒm/", "حرف جر", "I am from Jordan.", "أنا من الأردن."),
        e("and", "و", "/ænd/", "رابط", "Tea and coffee.", "شاي وقهوة."),
        e("but", "لكن", "/bʌt/", "رابط", "It is small, but useful.", "إنه صغير، لكنه مفيد."),
        e("because", "لأن", "/bɪˈkɒz/", "رابط", "I study because I love English.", "أدرس لأنني أحب الإنجليزية."),

        // Family, Weather & Extra Daily Vocabulary
        e("family", "عائلة", "/ˈfæm.əl.i/", "اسم", "I love my family.", "أحب عائلتي."),
        e("mother", "أم", "/ˈmʌð.ər/", "اسم", "My mother cooks delicious food.", "أمي تطبخ طعاماً شهياً."),
        e("father", "أب", "/ˈfɑː.ðər/", "اسم", "My father reads the news.", "أبي يقرأ الأخبار."),
        e("brother", "أخ", "/ˈbrʌð.ər/", "اسم", "My brother plays football.", "أخي يلعب كرة القدم."),
        e("sister", "أخت", "/ˈsɪs.tər/", "اسم", "My sister likes drawing.", "أختي تحب الرسم."),
        e("boy", "ولد", "/bɔɪ/", "اسم", "The young boy wears glasses.", "الولد الصغير يرتدي نظارة."),
        e("girl", "بنت", "/ɡɜːrl/", "اسم", "The girl holds a notebook.", "البنت تحمل دفتراً."),
        e("man", "رجل", "/mæn/", "اسم", "That man is our neighbor.", "ذلك الرجل جارنا."),
        e("woman", "امرأة", "/ˈwʊm.ən/", "اسم", "The woman works at the bank.", "تعمل المرأة في البنك."),
        e("rain", "مطر", "/reɪn/", "اسم", "Do not forget your umbrella in the rain.", "لا تنسَ مظلتك في المطر."),
        e("fresh", "طازج / منعش", "/freʃ/", "صفة", "Fresh air in the morning.", "هواء منعش في الصباح."),
        e("free", "مجاني / حُر", "/friː/", "صفة", "Free entry today.", "دخول مجاني اليوم."),
        e("sale", "تخفيض / بيع", "/seɪl/", "اسم", "Books are on sale!", "توجد تخفيضات على الكتب!"),
        e("airport", "مطار", "/ˈer.pɔːrt/", "اسم", "Go straight to the airport.", "اتجه مباشرة إلى المطار."),
        e("hospital", "مستشفى", "/ˈhɒs.pɪ.təl/", "اسم", "Where is the nearest hospital?", "أين أقرب مستشفى؟"),
        e("hotel", "فندق", "/hoʊˈtel/", "اسم", "The hotel is near the station.", "الفندق قريب من المحطة."),
        e("station", "محطة", "/ˈsteɪ.ʃən/", "اسم", "Meet at the train station.", "نلتقي في محطة القطار."),
        e("police", "شرطة", "/pəˈliːs/", "اسم", "Call the police in an emergency.", "اتصل بالشرطة عند الطوارئ."),
        e("doctor", "طبيب", "/ˈdɒk.tər/", "اسم", "Visit the doctor if you feel sick.", "زر الطبيب إذا شعرت بالمرض.")
    )
}
