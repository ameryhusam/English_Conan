package com.example.data.curriculum

object YemeniPupilBookPageGuides {

    private fun n(
        titleAr: String,
        expAr: String,
        examples: List<String>,
        words: List<Pair<String, String>> = emptyList(),
        quizQ: String = "ما هو المعنى أو القاعدة الرئيسية لهذه الصفحة؟",
        quizOpts: List<String> = if (words.isNotEmpty()) listOf(words.first().second, "إجابة أخرى 1", "إجابة أخرى 2", "إجابة أخرى 3").shuffled() else listOf("قواعد المنهج اليمني", "خطأ 1", "خطأ 2", "خطأ 3"),
        quizAns: String = words.firstOrNull()?.second ?: "قواعد المنهج اليمني"
    ) = YemeniPageNote(titleAr, expAr, examples, words, quizQ, quizOpts, quizAns)

    val pages: Map<Int, YemeniPageNote> = mapOf(
        1 to n(
            "غلاف كتاب الطالب — الصف السابع",
            "غلاف المنهج اليمني الرسمي للغة الإنجليزية (English Course for Yemen - Pupil's Book 1). ابدأ مع الأستاذ كونان من الصفحة التالية.",
            listOf("Welcome to English Course for Yemen, Pupil's Book One!"),
            listOf("Course" to "منهج", "Pupil" to "تلميذ")
        ),
        2 to n(
            "فهرس الوحدات وأهداف المنهج",
            "يوضح الفهرس الوحدات الثماني للكتاب من الأبجدية والتحيات وحتى الزمن الماضي والمطعم. انتقل للصفحة 3 لبداية الوحدة الأولى.",
            listOf("Eight units from Alphabet to Past Tense!"),
            listOf("Unit" to "وحدة", "Lesson" to "درس")
        ),
        // Unit 1 (PDF 3..4 -> Book p.1..2)
        3 to n(
            "الوحدة 1 (ص 1): الحروف الإنجليزية (A a – Z z)",
            "تعرّف على الأبجدية الإنجليزية كاملة: الحروف الكبيرة (Capital) في بداية الجمل والأسماء، والصغيرة (Small) داخل الكلمات. استمع للنطق وردد كل مجموعة.",
            listOf("A B C D E F G", "H I J K L M N", "O P Q R S T U V W X Y Z"),
            listOf("Alphabet" to "الأبجدية", "Capital" to "حرف كبير", "Small" to "حرف صغير")
        ),
        4 to n(
            "الوحدة 1 (ص 2): الأرقام من 1 إلى 10",
            "تعلّم نطق وكتابة الأرقام من one إلى ten وربط كل رقم بصورته. انتبه لصوت (th) في three والحرفين الصامتين (gh) في eight.",
            listOf("One, two, three, four, five.", "Six, seven, eight, nine, ten."),
            listOf("Three" to "ثلاثة", "Seven" to "سبعة", "Eight" to "ثمانية")
        ),
        // Unit 2 (PDF 5..11 -> Book p.3..9)
        5 to n(
            "الوحدة 2 (ص 3): التحيات والوداع (Anne & Tom)",
            "ابدأ المحادثة بـ Hello في أي وقت و Good morning صباحاً، وعند الانصراف قل Goodbye أو 'Bye.",
            listOf("Hello, Anne! Good morning, Tom.", "Goodbye, Tom! 'Bye!"),
            listOf("Hello" to "مرحباً", "Good morning" to "صباح الخير", "Goodbye" to "مع السلامة")
        ),
        6 to n(
            "الوحدة 2 (ص 4): ما هذا؟ (What's this?)",
            "تعلّم السؤال عن الأشياء المفردة بـ What's this? والإجابة بـ It's a ... مع وسائل النقل وأدوات المدرسة.",
            listOf("What's this? It's a yellow bus.", "What's number six? It's a car.", "It's a pencil and a ruler."),
            listOf("Bus" to "حافلة", "Pencil" to "قلم رصاص", "Ruler" to "مسطرة", "Rubber" to "ممحاة")
        ),
        7 to n(
            "الوحدة 2 (ص 5): أغنية الألوان (Colours)",
            "ردّد أغنية الألوان السبعة وتدرّب على نفي وإثبات اللون بـ Yes, it is / No, it's red.",
            listOf("Red and yellow, green and blue, brown and black and white.", "Is this white? No, it's red."),
            listOf("Red" to "أحمر", "Blue" to "أزرق", "Yellow" to "أصفر", "Green" to "أخضر")
        ),
        8 to n(
            "الوحدة 2 (ص 6): الملكية (has got / have got)",
            "لاحظ الفرق: مع المفرد الغائب (Tom / Anne / the man) نستخدم has got، ومع الجمع (They) نستخدم have got.",
            listOf("Tom has got a bicycle and a ball.", "Anne has got a camera.", "They have got a boat."),
            listOf("Has got" to "يملك للمفرد", "Bicycle" to "دراجة", "Camera" to "كاميرا", "Boat" to "قارب")
        ),
        9 to n(
            "الوحدة 2 (ص 7): أغنية أجزاء الجسم",
            "أشر إلى أجزاء جسمك أثناء الاستماع: الرأس، العينين، الأذنين، الفم، الأنف، الأذرع، الأرجل، والركبتين.",
            listOf("Head, eyes, ears, mouth and nose.", "Arms and legs, fingers and toes, touch your knees!"),
            listOf("Head" to "رأس", "Eyes" to "عيون", "Hands" to "أيدٍ", "Knee" to "ركبة")
        ),
        10 to n(
            "الوحدة 2 (ص 8): أين هم؟ (in / on / under)",
            "اسأل عن موقع المفرد بـ Where is...? (It's in/on/under) والجمع بـ Where are...? (They are in/on/under).",
            listOf("Where is the pen? It's under the chair.", "Where are the books? They are on the table."),
            listOf("In" to "داخل", "On" to "على", "Under" to "تحت")
        ),
        11 to n(
            "الوحدة 2 (ص 9): ملخص قواعد الوحدة الثانية",
            "مراجعة مركّزة للفرق بين is و are، وبين has got و have got، ومراجعة حروف الجر المكانية.",
            listOf("He has got a radio. They have got two books.", "The bag is under the desk."),
            listOf("Desk" to "طاولة", "Door" to "باب", "Window" to "نافذة")
        ),
        // Unit 3 (PDF 12..21 -> Book p.10..19)
        12 to n(
            "الوحدة 3 (ص 10): أصوات حروف العلة (a, e, i, o, u)",
            "انتبه لقوة حرف (e) السحري في آخر الكلمة: يحول صوت a القصير (cat) إلى طويل (cake)، و i القصير (pin) إلى طويل (nine).",
            listOf("cat and cake, pin and nine, red bed, dog and sun."),
            listOf("Gate" to "بوابة", "Cake" to "كعكة", "Nine" to "تسعة")
        ),
        13 to n(
            "الوحدة 3 (ص 11): أسماء الأولاد والبنات والتعارف",
            "تعلّم تقديم شخص آخر باستخدام His name's... للمذكر و Her name's... للمؤنث مع السؤال عن العمر.",
            listOf("His name's Fuad. He is twelve.", "Her name's Fatma. She is eleven."),
            listOf("His" to "له", "Her" to "لها", "Old" to "عمر")
        ),
        14 to n(
            "الوحدة 3 (ص 12): البلدان والمدن (Where are you from?)",
            "تعرّف على اليمن (Sana'a, Aden) والدول العربية وإنجلترا، وكيفية السؤال عن الموطن.",
            listOf("Where are you from? I'm from Yemen. I live in Sana'a.", "Bill is from England."),
            listOf("Yemen" to "اليمن", "England" to "إنجلترا", "Live" to "يعيش")
        ),
        15 to n(
            "الوحدة 3 (ص 13): عائلة فاطمة (Fatma's family)",
            "اقرأ بطاقات أفراد عائلة فاطمة وفؤاد وحسن وآمنة مع أعمارهم وصلة القرابة.",
            listOf("Fuad is Fatma's brother. Amna is her little sister."),
            listOf("Father" to "أب", "Mother" to "أم", "Brother" to "أخ", "Sister" to "أخت")
        ),
        16 to n(
            "الوحدة 3 (ص 14): كم عدد الإخوة؟ (How many...?)",
            "استخدم How many + اسم جمع للسؤال عن العدد: How many brothers has Fatma got?",
            listOf("How many brothers have you got? I have got two brothers."),
            listOf("How many" to "كم عدد", "Two" to "اثنان")
        ),
        17 to n(
            "الوحدة 3 (ص 15): قصيدة العائلة (My family and me)",
            "أنشودة لطيفة تراجع كلمات العائلة والإيقاع الصوتي الإنجليزي. استمع لها ثم رددها بصوتك.",
            listOf("Mum and Dad, brother and sister, my family and me!"),
            listOf("Family" to "عائلة", "Friend" to "صديق")
        ),
        18 to n(
            "الوحدة 3 (ص 16): الاستطاعة (I can / I can't)",
            "عبّر عن قدراتك باستخدام can والفعل مجرداً بدون إضافات: swim, climb, hop, ride a bike.",
            listOf("I can swim and ride a bike, but I can't climb a wall."),
            listOf("Swim" to "يسبح", "Climb" to "يتسلق", "Ride" to "يركب")
        ),
        19 to n(
            "الوحدة 3 (ص 17): ماذا يستطيعون؟ ألغاز الحيوانات",
            "حل ألغاز الحيوانات في الصفحة اعتماداً على ما يستطيع الحيوان فعله (fly, sing, swim, run fast).",
            listOf("It is small. It can sing and fly. What is it? It's a bird!"),
            listOf("Camel" to "جمل", "Bird" to "طائر", "Fish" to "سمكة")
        ),
        20 to n(
            "الوحدة 3 (ص 18): قصة كاميرا فاطمة (الجزء 1)",
            "تبحث فاطمة عن كاميرتها الضائعة وتبدأ التحقيق بسؤال إخوتها (Have you got my camera?).",
            listOf("Have you got my camera, Hassan? No, I haven't. Ask Fuad!"),
            listOf("Find" to "يجد", "Ask" to "يسأل", "Maybe" to "ربما")
        ),
        21 to n(
            "الوحدة 3 (ص 19): قصة كاميرا فاطمة (الختام) + الملخص",
            "نهاية القصة ومراجعة قواعد الوحدة الثالثة: ضمائر الملكية، How many، و Can / Can't.",
            listOf("Look! Amna has got the camera in her bag!"),
            listOf("Their" to "لهم", "Can" to "يستطيع")
        ),
        // Unit 4 (PDF 22..30 -> Book p.20..28)
        22 to n(
            "الوحدة 4 (ص 20): الطعام والفواكه — أحب ولا أحب",
            "عبّر عن ذوقك باستخدام I like مع جمع الأسماء (bananas, apples, dates) و I don't like للرفض.",
            listOf("I like apples and bananas. I don't like dates."),
            listOf("Apple" to "تفاحة", "Banana" to "موزة", "Date" to "تمرة")
        ),
        23 to n(
            "الوحدة 4 (ص 21): هل تريد تفاحة؟ (a / an)",
            "القاعدة الذهبية: ضع an قبل الصوت المتحرك (an apple, an orange, an egg) و a قبل الصوت الساكن (a cake).",
            listOf("Do you want an orange? Yes, please!", "Do you want a banana? No, thank you."),
            listOf("Orange" to "برتقالة", "Egg" to "بيضة", "Want" to "يريد")
        ),
        24 to n(
            "الوحدة 4 (ص 22): المشروبات والطعام غير المعدود (some)",
            "الأطعمة والمشروبات التي لا تُعد بالحبة (water, milk, tea, coffee, bread, cheese, rice) نضع قبلها some.",
            listOf("I'm thirsty! Do you want some water or some juice?"),
            listOf("Water" to "ماء", "Juice" to "عصير", "Thirsty" to "عطشان")
        ),
        25 to n(
            "الوحدة 4 (ص 23): طلبات بوب (Does Bob want...?)",
            "للسؤال عن مفرد غائب في المضارع نستخدم Does، ونحذف s من الفعل في السؤال والنفي.",
            listOf("Does Bob want some chicken and rice? Yes, he does. / No, he doesn't."),
            listOf("Chicken" to "دجاج", "Meat" to "لحم", "Lamb" to "لحم ضأن")
        ),
        26 to n(
            "الوحدة 4 (ص 24): قائمة وجبات وتدريب على الحوار",
            "كوّن حواراً من صورتين لاختيار الطعام والمشروب باستخدام Do / Does و Yes / No.",
            listOf("Does Fatma want bread and cheese? Yes, she does."),
            listOf("Bread" to "خبز", "Cheese" to "جبن", "Rice" to "أرز")
        ),
        27 to n(
            "الوحدة 4 (ص 25): العبوات الثمانية في المتجر",
            "اربط كل مشروب أو سلعة بعبوتها الصحيحة: cup of coffee، glass of water، bottle of Pepsi، bag of rice.",
            listOf("a carton of milk, a jar of coffee, a packet of tea, a can of 7-up."),
            listOf("Cup" to "فنجان", "Glass" to "كوب", "Bottle" to "زجاجة", "Carton" to "كرتون")
        ),
        28 to n(
            "الوحدة 4 (ص 26): آن في المتجر (Anne at the shop)",
            "تعلّم جمل التسوق المهذبة مع البائع: Can I have... please?، Here you are، و Anything else?.",
            listOf("Shopkeeper: Anything else? — Anne: Six brown eggs, please."),
            listOf("Shop" to "متجر", "Please" to "من فضلك", "Anything else" to "أي شيء آخر")
        ),
        29 to n(
            "الوحدة 4 (ص 27): تتمة التسوق وقراءة القائمة",
            "تدريب قراءة قائمة المشتريات وتحديد العبوة الصحيحة لكل طلب في المتجر.",
            listOf("I want a bag of rice and two packets of tea, please."),
            listOf("Packet" to "باكيت", "Bag" to "كيس", "Jar" to "برطمان")
        ),
        30 to n(
            "الوحدة 4 (ص 28): الربط بـ (and) و (or) + ملخص الوحدة",
            "في الإثبات نستخدم and (bread and cheese)، وفي النفي والتخيير نستخدم or (I haven't got tea or coffee).",
            listOf("I like tea and milk. I don't like coffee or eggs."),
            listOf("And" to "و", "Or" to "أو / ولا")
        ),
        // Unit 5 (PDF 31..37 -> Book p.29..35)
        31 to n(
            "الوحدة 5 (ص 29): أغنية الصباح (This is the way)",
            "أنشودة النظافة الصباحية: غسل الوجه وتفريش الأسنان وتنظيف الحذاء كل صباح.",
            listOf("This is the way I wash my face and brush my teeth."),
            listOf("Wash" to "يغسل", "Brush" to "يفرّش", "Teeth" to "أسنان")
        ),
        32 to n(
            "الوحدة 5 (ص 30): أيام الأسبوع السبعة",
            "احفظ أيام الأسبوع بالترتيب وتذكّر أن جميعها يبدأ بحرف كبير (Capital)، وحرف d صامت في Wednesday.",
            listOf("Saturday, Sunday, Monday, Tuesday, Wednesday, Thursday, Friday."),
            listOf("Saturday" to "السبت", "Wednesday" to "الأربعاء", "Friday" to "الجمعة")
        ),
        33 to n(
            "الوحدة 5 (ص 31): كم الساعة؟ (What's the time?)",
            "اسأل عن الساعة الصحيحة بـ What's the time, please? وأجب بـ It's + الرقم + o'clock.",
            listOf("What's the time, please? It's six o'clock. It's twelve o'clock."),
            listOf("Time" to "وقت", "O'clock" to "تماماً", "Eleven" to "أحد عشر")
        ),
        34 to n(
            "الوحدة 5 (ص 32): روتيني اليومي (My daily routine)",
            "تحدث عن يومك من الاستيقاظ وحتى النوم مستخدماً حرف الجر at قبل الساعة.",
            listOf("I get up at six o'clock and have breakfast at half past six."),
            listOf("Get up" to "يستيقظ", "Breakfast" to "فطور", "Bed" to "سرير")
        ),
        35 to n(
            "الوحدة 5 (ص 33): يوم علي ويوم توم (s / es للغائب)",
            "قارن روتين علي في اليمن وتوم في إنجلترا، وأضف s/es للفعل مع المفرد الغائب (gets, comes, goes).",
            listOf("Ali gets up at 6 and goes to school at 7.", "Tom comes home at four."),
            listOf("Gets up" to "يستيقظ", "Goes" to "يذهب", "School" to "مدرسة")
        ),
        36 to n(
            "الوحدة 5 (ص 34): ماذا تفعل بعد المدرسة؟",
            "استخدم أنشطة المساء: قراءة الكتب، مشاهدة التلفاز، مساعدة الأم، وأداء الواجب المنزلي.",
            listOf("What do you do after school? I do my homework and play football."),
            listOf("Homework" to "واجب", "Watch TV" to "يشاهد التلفاز", "Visit" to "يزور")
        ),
        37 to n(
            "الوحدة 5 (ص 35): قراءة (أنا — بيل وعائشة) + الملخص",
            "اقرأ فقرتي Bill و Aisha وتدرّب على التحدث عن بلدك ويوم الجمعة مع أصدقائك.",
            listOf("I'm Aisha. I live in Egypt. Every Friday I visit friends."),
            listOf("Morning" to "صباح", "Shopping" to "تسوق")
        ),
        // Unit 6 (PDF 38..45 -> Book p.36..43)
        38 to n(
            "الوحدة 6 (ص 36): ماذا يفعلون في البيت؟ (Present Continuous)",
            "المضارع المستمر (am/is/are + V-ing) لوصف ما يحدث الآن أمامنا في الصورة.",
            listOf("What is Tom doing? He is watching TV. Mrs White is drinking coffee."),
            listOf("Watching" to "يشاهد", "Drinking" to "يشرب")
        ),
        39 to n(
            "الوحدة 6 (ص 37): تدريب السؤال والجواب في الحاضر المستمر",
            "أسئلة Yes/No بوضع Is/Are في بداية السؤال لوصف أفعال متعددة.",
            listOf("Are they playing football? Yes, they are. Is Anne reading? No, she isn't."),
            listOf("Reading" to "يقرأ", "Talking" to "يتحدث")
        ),
        40 to n(
            "الوحدة 6 (ص 38): قصة أين علي؟ (Where's Ali?)",
            "تتبّع أماكن علي في القصة: هل هو في البيت أم السوبرماركت أم يسبح على الشاطئ؟",
            listOf("Where's Ali? He's at the beach! He is swimming in the sea."),
            listOf("Beach" to "شاطئ", "Sea" to "بحر", "Supermarket" to "سوبرماركت")
        ),
        41 to n(
            "الوحدة 6 (ص 39): أغنية أين حسن؟ (Where's Hassan?)",
            "أنشودة حماسية تراجع الأماكن وحروف الجر (in the park, at home) مع أفعال الحركة.",
            listOf("Where's Hassan? He is in the park, running and playing!"),
            listOf("Park" to "حديقة", "Running" to "يركض")
        ),
        42 to n(
            "الوحدة 6 (ص 40): الملابس وألوانها (Clothes)",
            "تعلّم أسماء الملابس بالكامل: dress, skirt, blouse, shirt, trousers, jacket, sweater, shoes, socks.",
            listOf("She is wearing a blue dress and white socks."),
            listOf("Clothes" to "ملابس", "Dress" to "فستان", "Shirt" to "قميص", "Trousers" to "بنطال")
        ),
        43 to n(
            "الوحدة 6 (ص 41): العروض المهذبة والهواية المفضلة",
            "كيف تعرض شيئاً أو تدعو صديقك (Do you want to...?) والرد بأدب بـ Yes, please أو No, thanks.",
            listOf("Do you want to come shopping? Yes, please!", "My favourite pastime is reading."),
            listOf("Favourite" to "مفضل", "Pastime" to "هواية", "Buying" to "يشتري")
        ),
        44 to n(
            "الوحدة 6 (ص 42): قصة فاطمة وسلوى والنقود الضائعة",
            "اقرأ حوار فاطمة وسلوى وأحمد وحاول توقع نهاية القصة باللغة الإنجليزية.",
            listOf("Hi Salwa, what's wrong? I can't find my money!"),
            listOf("Money" to "نقود", "Wrong" to "خطأ / مشكلة", "Belt" to "حزام")
        ),
        45 to n(
            "الوحدة 6 (ص 43): ختام القصة + ملخص قواعد -ing",
            "تذكّر حذف حرف e قبل -ing في (having, taking) ومضاعفة الساكن في (sitting, running).",
            listOf("have becomes having; sit becomes sitting!"),
            listOf("Having" to "يتناول", "Sitting" to "يجلس", "Scarf" to "وشاح")
        ),
        // Unit 7 (PDF 46..54 -> Book p.44..52)
        46 to n(
            "الوحدة 7 (ص 44): أثاث المنزل (Furniture)",
            "تعرّف على مفردات الأثاث: الأريكة، الكرسي بمسندين، الوسادة، المصباح، السجادة، والستائر.",
            listOf("armchair, sofa, cushion, lamp, carpet, curtains, shelf, stereo."),
            listOf("Sofa" to "أريكة", "Armchair" to "كرسي مريح", "Carpet" to "سجادة")
        ),
        47 to n(
            "الوحدة 7 (ص 45): مباني المدينة والأعداد الترتيبية",
            "أهم المباني في الشارع (mosque, bank, bakery, hospital, bookshop, post office) والطوابق (ground, 1st–7th).",
            listOf("The bookshop is on the ground floor. Ali lives on the third floor."),
            listOf("Mosque" to "مسجد", "Bakery" to "مخبز", "First" to "الأول", "Third" to "الثالث")
        ),
        48 to n(
            "الوحدة 7 (ص 46): غرفة جاك — There is / There are",
            "صف غرفة جاك باستخدام There is للمفرد و There are للجمع مع الأعداد والأثاث.",
            listOf("There is a lamp on the table. There are two cushions on the sofa."),
            listOf("Cushion" to "وسادة", "Lamp" to "مصباح", "Curtains" to "ستائر")
        ),
        49 to n(
            "الوحدة 7 (ص 47): وصف الشقة والمبنى بالسؤال والجواب",
            "تدرّب على السؤال بـ Is there...? / Are there...? مع أسماء المباني والطوابق.",
            listOf("Is there a hospital in this street? Yes, there is."),
            listOf("Flat" to "شقة", "Hospital" to "مستشفى", "Bank" to "بنك")
        ),
        50 to n(
            "الوحدة 7 (ص 48): غرف المنزل وأغنية بيتي (Welcome to my house)",
            "سمِّ غرف البيت الخمس وردّد أغنية الترحيب: اصعد الدرج وافتح الباب.",
            listOf("Run up the stairs, open the door, welcome to my house!"),
            listOf("Bedroom" to "غرفة النوم", "Kitchen" to "مطبخ", "Living room" to "غرفة المعيشة")
        ),
        51 to n(
            "الوحدة 7 (ص 49): قصة الهاتف يرن (The telephone is ringing)",
            "تعلّم آداب المكالمة الهاتفية بالإنجليزية: سؤال المتصل والرد المهذب.",
            listOf("Hello, can I speak to Tim, please? Wait a minute, please."),
            listOf("Telephone" to "هاتف", "Ringing" to "يرن", "Stairs" to "درج")
        ),
        52 to n(
            "الوحدة 7 (ص 50): وصف الشارع ومواقع المباني",
            "استخدم ظروف المكان: in front of (أمام)، behind (خلف)، next to (بجانب)، و between (بين).",
            listOf("The post office is in front of the hospital and next to the bank."),
            listOf("In front of" to "أمام", "Behind" to "خلف", "Next to" to "بجانب")
        ),
        53 to n(
            "الوحدة 7 (ص 51): أين أشتري الأشياء؟ (Where can I buy...?)",
            "اربط كل سلعة بالمتجر المناسب: الخبز من bakery والكتب من bookshop والغداء في restaurant.",
            listOf("Where can I buy fresh bread? At the bakery next to the bank."),
            listOf("Bookshop" to "مكتبة كتب", "Restaurant" to "مطعم", "Street" to "شارع")
        ),
        54 to n(
            "الوحدة 7 (ص 52): مراجعة الوحدة السابعة وتلخيص التراكيب",
            "مراجعة شاملة لـ There is/are والأعداد الترتيبية حتى السابع (7th) وحروف المكان.",
            listOf("1st first, 2nd second, 3rd third, 4th fourth, 5th fifth."),
            listOf("Fifth" to "الخامس", "Police station" to "مركز الشرطة")
        ),
        // Unit 8 (PDF 55..65 -> Book p.53..62 + Ending)
        55 to n(
            "الوحدة 8 (ص 53): الحاضر والماضي المنتظم (-ed)",
            "مقارنة أفعال اليوم بأفعال أمس بإضافة (-ed) للفعل المنتظم مثل played, helped, walked, visited.",
            listOf("Today I play football. Yesterday I played football and visited Ali."),
            listOf("Yesterday" to "أمس", "Played" to "لعب", "Visited" to "زار")
        ),
        56 to n(
            "الوحدة 8 (ص 54): ماذا فعلوا أمس؟ (Yesterday evening)",
            "كوّن جملاً عن مساء أمس والجمعة الماضية مستخدماً prayed, worked, phoned, watched TV.",
            listOf("Yesterday evening I watched TV and phoned my friend."),
            listOf("Prayed" to "صلّى", "Worked" to "عمل", "Evening" to "مساء")
        ),
        57 to n(
            "الوحدة 8 (ص 55): الأفعال الماضية الشاذة (go->went, buy->bought)",
            "أهم الأفعال الشاذة في المنهج: go->went, come->came, see->saw, buy->bought, have->had.",
            listOf("I went to the shop, saw my friend, and bought an apple."),
            listOf("Went" to "ذهب", "Came" to "أتى", "Bought" to "اشترى", "Saw" to "رأى")
        ),
        58 to n(
            "الوحدة 8 (ص 56): أين كنت أمس؟ (was / were)",
            "استخدم was مع المفرد (I / he / she) و were مع الجمع والمخاطب (you / we / they).",
            listOf("Where were you yesterday? I was at my uncle's farm."),
            listOf("Was" to "كان للمفرد", "Were" to "كانوا / كنتَ", "Farm" to "مزرعة")
        ),
        59 to n(
            "الوحدة 8 (ص 57): السؤال والنفي في الماضي (Did / didn't)",
            "انتبه جيداً: بعد Did و didn't نعيد الفعل لصورته الأصلية بدون ed أو تصريف ماضٍ.",
            listOf("What did you do yesterday? Did Ali go to school? No, he didn't."),
            listOf("Did" to "هل في الماضي", "Last Friday" to "الجمعة الماضية")
        ),
        60 to n(
            "الوحدة 8 (ص 58): في المطعم (At the restaurant)",
            "اطلب شطيرة أو برجر ومشروباً بأدب عند التحدث مع النادل باستخدام please.",
            listOf("Waiter: What do you want? — Customer: An egg sandwich and juice, please."),
            listOf("Burger" to "برجر", "Sandwich" to "شطيرة", "Hungry" to "جائع")
        ),
        61 to n(
            "الوحدة 8 (ص 59): تقديم الاقتراحات (Let's + المصدر)",
            "اقترح نشاطاً على صديقك بـ Let's، واقبل بـ Yes, great! أو اعتذر بـ Sorry...",
            listOf("Let's go to the beach! — Yes, great! / Sorry, it's terrible weather."),
            listOf("Let's" to "هيا بنا", "Great" to "رائع", "Terrible" to "سيئ جداً")
        ),
        62 to n(
            "الوحدة 8 (ص 60): أغنية في طريقي للمدرسة (On my way to school)",
            "ردّد الأغنية التي تراجع الأفعال الماضية الشاذة (heard, saw, ran, gave).",
            listOf("All on my way to school, I heard a bird and I saw a dog."),
            listOf("Heard" to "سمع", "Ran" to "ركض", "Gave" to "أعطى")
        ),
        63 to n(
            "الوحدة 8 (ص 61): القصة الختامية (Tom, Anne and Bill — الجزء 1)",
            "اقرأ بداية قصة توم وآن وبيل وتتبّع الأفعال الماضية في الأحداث.",
            listOf("Tom bought a new bicycle and rode to the park."),
            listOf("Drove" to "قاد", "Had" to "تناول / ملك")
        ),
        64 to n(
            "الوحدة 8 (ص 62): ختام القصة + ملخص الأزمنة",
            "الجزء الختامي من القصة ومقارنة شاملة بين المضارع البسيط والمستمر والماضي البسيط.",
            listOf("Every day I walk; now I am walking; yesterday I walked!"),
            listOf("Today" to "اليوم", "Now" to "الآن", "Yesterday" to "أمس")
        ),
        65 to n(
            "الغلاف الخلفي وختام كتاب الطالب",
            "مبارك لك إتمام جميع صفحات كتاب الطالب للصف السابع! انتقل لقسم الامتحانات أو راجع مفردات كل وحدة.",
            listOf("Congratulations! You finished Pupil's Book One!"),
            listOf("Review" to "مراجعة", "Success" to "نجاح")
        )
    )
}
