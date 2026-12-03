package com.example.data.curriculum

object YemeniPupilBookPageGuides {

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

    val pages: Map<Int, YemeniPageNote> = mapOf(
        // Front matter & Official Table of Contents (NEVER bound to Unit 1 Lesson 1)
        1 to n(
            "غلاف كتاب الطالب — الصف السابع",
            "غلاف المنهج اليمني الرسمي للغة الإنجليزية (English Course for Yemen - Pupil's Book 1). انتقل إلى الصفحة 4 لبدء الوحدة الأولى أو افتح الفهرس.",
            listOf("Welcome to English Course for Yemen, Pupil's Book One!"),
            listOf("Course" to "منهج", "Pupil" to "تلميذ"),
            lessonId = null
        ),
        2 to n(
            "صفحة العنوان وبيانات الكتاب",
            "صفحة التقديم والبيانات الرسمية لكتاب الطالب الأول. يحتوي الكتاب على 8 وحدات تعليمية شاملة من ص 1 حتى ص 62.",
            listOf("Republic of Yemen • Ministry of Education • Pupil's Book 1"),
            listOf("Book" to "كتاب", "Unit" to "وحدة"),
            lessonId = null
        ),
        3 to n(
            "فهرس محتويات كتاب الطالب (Contents)",
            "هذه هي صفحة الفهرس الرسمية للكتاب وتوضح أرقام صفحات الوحدات الثماني (من ص 1 إلى ص 62). اضغط زر «الفهرس» بالأعلى أو انتقل إلى صفحة 4 لبداية الوحدة الأولى مباشرة.",
            listOf("Contents: Units 1 to 8 — Start Unit 1 on Book Page 1 (PDF Page 4)!"),
            listOf("Contents" to "الفهرس", "Page" to "صفحة", "Unit" to "وحدة"),
            lessonId = null
        ),
        // Unit 1 (Book pp. 1–2 -> PDF pp. 4–5)
        4 to n(
            "الوحدة 1 (ص 1): الحروف الإنجليزية (A a – Z z)",
            "تعرّف على الأبجدية الإنجليزية كاملة (26 حرفاً): الحروف الكبيرة (Capital) في بداية الجمل والأسماء، والصغيرة (Small) داخل الكلمات. استمع للنطق وردد كل مجموعة.",
            listOf("A B C D E F G", "H I J K L M N", "O P Q R S T U V W X Y Z"),
            listOf("Alphabet" to "الأبجدية", "Capital" to "حرف كبير", "Small" to "حرف صغير"),
            lessonId = "u1_s1"
        ),
        5 to n(
            "الوحدة 1 (ص 2): الأرقام من 1 إلى 10",
            "تعلّم نطق وكتابة الأرقام من one إلى ten وربط كل رقم بصورته. انتبه لصوت (th) في three والحرفين الصامتين (gh) في eight.",
            listOf("One, two, three, four, five.", "Six, seven, eight, nine, ten."),
            listOf("Three" to "ثلاثة", "Seven" to "سبعة", "Eight" to "ثمانية", "Ten" to "عشرة"),
            lessonId = "u1_s2"
        ),
        // Unit 2 (Book pp. 3–9 -> PDF pp. 6–12)
        6 to n(
            "الوحدة 2 (ص 3): التحيات والوداع (Anne & Tom)",
            "ابدأ المحادثة بـ Hello في أي وقت و Good morning صباحاً، وعند الانصراف قل Goodbye أو 'Bye.",
            listOf("Hello, Anne! Good morning, Tom.", "Goodbye, Tom! 'Bye!"),
            listOf("Hello" to "مرحباً", "Good morning" to "صباح الخير", "Goodbye" to "مع السلامة"),
            lessonId = "u2_s1"
        ),
        7 to n(
            "الوحدة 2 (ص 4): ما هذا؟ (What's this?)",
            "تعلّم السؤال عن الأشياء المفردة بـ What's this? والإجابة بـ It's a ... مع وسائل النقل وأدوات المدرسة.",
            listOf("What's this? It's a yellow bus.", "What's number six? It's a car.", "It's a pencil and a ruler."),
            listOf("Bus" to "حافلة", "Pencil" to "قلم رصاص", "Ruler" to "مسطرة", "Rubber" to "ممحاة"),
            lessonId = "u2_s2"
        ),
        8 to n(
            "الوحدة 2 (ص 5): أغنية الألوان (Colours)",
            "ردّد أغنية الألوان السبعة وتدرّب على نفي وإثبات اللون بـ Yes, it is / No, it's red.",
            listOf("Red and yellow, green and blue, brown and black and white.", "Is this white? No, it's red."),
            listOf("Red" to "أحمر", "Blue" to "أزرق", "Yellow" to "أصفر", "Green" to "أخضر"),
            lessonId = "u2_s3"
        ),
        9 to n(
            "الوحدة 2 (ص 6): الملكية (has got / have got)",
            "لاحظ الفرق: مع المفرد الغائب (Tom / Anne / the man / the woman) نستخدم has got، ومع الجمع (They / the boys) نستخدم have got.",
            listOf("Tom has got a bicycle and a ball.", "Anne has got a camera.", "They have got a boat."),
            listOf("Has got" to "يملك للمفرد", "Bicycle" to "دراجة", "Camera" to "كاميرا", "Boat" to "قارب"),
            lessonId = "u2_s4"
        ),
        10 to n(
            "الوحدة 2 (ص 7): أغنية أجزاء الجسم",
            "أشر إلى أجزاء جسمك أثناء الاستماع: الرأس، العينين، الأذنين، الفم، الأنف، الأذرع، الأرجل، والركبتين.",
            listOf("Head, eyes, ears, mouth and nose.", "Arms and legs, hands and feet, fingers and toes, touch your knees!"),
            listOf("Head" to "رأس", "Eyes" to "عيون", "Hands" to "أيدٍ", "Knee" to "ركبة"),
            lessonId = "u2_s5"
        ),
        11 to n(
            "الوحدة 2 (ص 8): أين هو؟ (Where is it? — داخل الصف)",
            "اسأل عن موقع شيء مفرد داخل الصف (السبورة، الباب، النافذة، الحقيبة) بـ Where is...? وأجب بـ It's in / on / under.",
            listOf("Where is the pen? It's under the chair.", "Look at the board, the door, and the window!"),
            listOf("Board" to "سبورة", "Door" to "باب", "Window" to "نافذة", "Under" to "تحت"),
            lessonId = "u2_s6"
        ),
        12 to n(
            "الوحدة 2 (ص 9): أين هم؟ (Where are they?) + ملخص الوحدة 2",
            "اسأل عن الجمع بـ Where are...? وأجب بـ They are in/on/under مع House و Wall، مع مراجعة شاملة لقواعد الوحدة الثانية.",
            listOf("Where are the books? They are on the table.", "He has got a radio. They are in the house."),
            listOf("House" to "منزل", "Wall" to "حائط", "On" to "على", "In" to "داخل"),
            lessonId = "u2_s6"
        ),
        // Unit 3 (Book pp. 10–19 -> PDF pp. 13–22)
        13 to n(
            "الوحدة 3 (ص 10): الحروف والأصوات — حرف (a / a-e)",
            "ميّز أصوات حرف (a): القصير (man, fan, cat, hand)، و(all/al) مثل (ball, wall, tall)، والطويل بوجود (e) السحرية (cake, gate, date, face).",
            listOf("man, fan, can, hand  •  ball, wall, tall  •  cake, gate, date, face"),
            listOf("Gate" to "بوابة", "Cake" to "كعكة", "Wall" to "حائط", "Hand" to "يد"),
            lessonId = "u3_s1"
        ),
        14 to n(
            "الوحدة 3 (ص 11): تابع الحروف والأصوات (e, i, i-e, o, u)",
            "تابع التمييز السمعي والإملائي لحروف العلة: e (red, bed)، و i القصير (pin, bin) مقابل الطويل (nine, bike, white)، و o (dog, box)، و u (sun, bus).",
            listOf("red bed, pin and nine, dog on a box, run in the sun."),
            listOf("Nine" to "تسعة", "Bike" to "دراجة", "Sun" to "شمس"),
            lessonId = "u3_s1"
        ),
        15 to n(
            "الوحدة 3 (ص 12): ما اسمه / اسمها؟ (Tom, Bill, Jack & Anne)",
            "تعلّم تقديم شخص آخر باستخدام His name's... للمذكر و Her name's... للمؤنث مع السؤال عن العمر.",
            listOf("What's his name? His name's Tom. He is eleven.", "Her name's Anne. She is from England."),
            listOf("His" to "له", "Her" to "لها", "Eleven" to "أحد عشر", "Twelve" to "اثنا عشر"),
            lessonId = "u3_s2"
        ),
        16 to n(
            "الوحدة 3 (ص 13): من أين أنت؟ (البلدان والمدن)",
            "تعرّف على اليمن (Sana'a, Aden) والعراق (Baghdad) والأردن (Amman) ومصر (Cairo) وإنجلترا، وكيف نسأل: Where are you from?.",
            listOf("Where are you from? I'm from Yemen. I live in Sana'a.", "Hassan is from Aden; Ali is from Cairo."),
            listOf("Yemen" to "اليمن", "Iraq" to "العراق", "Jordan" to "الأردن", "Egypt" to "مصر"),
            lessonId = "u3_s2"
        ),
        17 to n(
            "الوحدة 3 (ص 14): عائلة فاطمة (Fatma's family)",
            "اقرأ بطاقات أفراد عائلة فاطمة وفؤاد وحسن وآمنة مع أعمارهم والسؤال بـ How many brothers / sisters.",
            listOf("Fuad is Fatma's brother (12). Amna is her little sister (5).", "How many brothers has Fatma got? Two."),
            listOf("Father" to "أب", "Mother" to "أم", "Brother" to "أخ", "Sister" to "أخت"),
            lessonId = "u3_s3"
        ),
        18 to n(
            "الوحدة 3 (ص 15): قصيدة العائلة (My family and me)",
            "أنشودة لطيفة تراجع كلمات العائلة والأصدقاء والإيقاع الصوتي الإنجليزي. استمع لها ثم رددها بصوتك.",
            listOf("Mum and Dad, brother and sister, my family and me!"),
            listOf("Family" to "عائلة", "Friend" to "صديق", "How many" to "كم عدد"),
            lessonId = "u3_s3"
        ),
        19 to n(
            "الوحدة 3 (ص 16): الاستطاعة (I can / I can't)",
            "عبّر عن قدراتك باستخدام can والفعل مجرداً بدون إضافات: swim, climb, hop, ride a bike, touch toes.",
            listOf("I can swim and ride a bike, but I can't climb a wall."),
            listOf("Swim" to "يسبح", "Climb" to "يتسلق", "Ride" to "يركب", "Hop" to "يقفز"),
            lessonId = "u3_s4"
        ),
        20 to n(
            "الوحدة 3 (ص 17): ما هذا؟ ألغاز الحيوانات (What is it?)",
            "حل ألغاز الحيوانات (bird, fish, cat, camel) في الصفحة اعتماداً على ما يستطيع الحيوان فعله وحجمه.",
            listOf("It is small. It can sing and fly. What is it? It's a bird!"),
            listOf("Camel" to "جمل", "Bird" to "طائر", "Fish" to "سمكة", "Fast" to "سريع"),
            lessonId = "u3_s4"
        ),
        21 to n(
            "الوحدة 3 (ص 18): قصة من معه كاميرا فاطمة؟ (Who has got Fatma's camera?)",
            "تبحث فاطمة عن كاميرتها الضائعة وتبدأ التحقيق بسؤال والديها وإخوتها (Have you got my camera?).",
            listOf("Have you got my camera, Hassan? No, I haven't. Ask Fuad!", "Look! Amna has got it!"),
            listOf("Find" to "يجد", "Ask" to "يسأل", "Maybe" to "ربما"),
            lessonId = "u3_s4"
        ),
        22 to n(
            "الوحدة 3 (ص 19): ملخص قواعد الوحدة الثالثة (Language summary)",
            "مراجعة شاملة لقواعد الوحدة الثالثة: صفات الملكية (His/Her/Their)، الاختصارات ('s/'ve/n't)، How many، و Can / Can't.",
            listOf("I'm Tom. He's eleven. Fatma can swim, but she can't fly."),
            listOf("Their" to "لهم", "Can't" to "لا يستطيع"),
            lessonId = "u3_s4"
        ),
        // Unit 4 (Book pp. 20–28 -> PDF pp. 23–31)
        23 to n(
            "الوحدة 4 (ص 20): الطعام والفواكه — أحب ولا أحب",
            "عبّر عن ذوقك باستخدام I like مع جمع الأسماء (bananas, apples, dates) و I don't like للرفض.",
            listOf("I like apples and bananas. I don't like dates."),
            listOf("Apple" to "تفاحة", "Banana" to "موزة", "Date" to "تمرة"),
            lessonId = "u4_s1"
        ),
        24 to n(
            "الوحدة 4 (ص 21): أغنية أحب التفاح (Song: I like apples)",
            "أنشودة ممتعة لمراجعة أسماء الفواكه والمأكولات والتعبير عن الرغبة والإعجاب.",
            listOf("I like apples, yes I do! Do you like bananas too?"),
            listOf("Orange" to "برتقالة", "Cake" to "كعكة"),
            lessonId = "u4_s1"
        ),
        25 to n(
            "الوحدة 4 (ص 22): هل تريد تمرة؟ (Do you want a date? — a / an)",
            "القاعدة الذهبية: ضع an قبل الصوت المتحرك (an apple, an orange, an egg) و a قبل الصوت الساكن (a date, a banana).",
            listOf("Do you want an orange? Yes, please!", "Do you want a date? No, thank you."),
            listOf("Egg" to "بيضة", "Want" to "يريد", "Please" to "من فضلك"),
            lessonId = "u4_s1"
        ),
        26 to n(
            "الوحدة 4 (ص 23): أشياء للأكل والشرب — غير المعدود (some)",
            "الأطعمة والمشروبات التي لا تُعد بالحبة (water, milk, tea, coffee, bread, cheese, rice) نضع قبلها some.",
            listOf("I'm thirsty! Do you want some water or some juice?"),
            listOf("Water" to "ماء", "Juice" to "عصير", "Thirsty" to "عطشان", "Milk" to "حليب"),
            lessonId = "u4_s2"
        ),
        27 to n(
            "الوحدة 4 (ص 24): هل يريد بوب بعض اللحم؟ (Does Bob want...?)",
            "للسؤال عن مفرد غائب في المضارع نستخدم Does، ونحذف s من الفعل في السؤال والنفي.",
            listOf("Does Bob want some lamb and rice? Yes, he does. / No, he doesn't."),
            listOf("Chicken" to "دجاج", "Meat" to "لحم", "Lamb" to "لحم ضأن"),
            lessonId = "u4_s2"
        ),
        28 to n(
            "الوحدة 4 (ص 25): العبوات — هل يمكنني أخذ كوب ماء؟",
            "اربط كل مشروب أو سلعة بعبوتها الصحيحة: cup of tea، glass of water، bottle of Pepsi، carton of milk، jar of coffee، packet of tea، can of 7-up، bag of rice.",
            listOf("Can I have a glass of water, please? — a carton of milk, a bag of rice."),
            listOf("Cup" to "فنجان", "Glass" to "كوب", "Bottle" to "زجاجة", "Carton" to "كرتون"),
            lessonId = "u4_s3"
        ),
        29 to n(
            "الوحدة 4 (ص 26): آن في المتجر (Anne at the shop — الجزء 1)",
            "تعلّم جمل التسوق المهذبة مع البائع: Can I have... please?، Here you are، و Anything else?.",
            listOf("Shopkeeper: Anything else? — Anne: Six brown eggs, please."),
            listOf("Shop" to "متجر", "Anything else" to "أي شيء آخر", "Bread" to "خبز"),
            lessonId = "u4_s3"
        ),
        30 to n(
            "الوحدة 4 (ص 27): آن في المتجر (الختام) وقراءة القائمة",
            "إكمال قصة التسوق وتدريب قراءة قائمة المشتريات وتحديد العبوة الصحيحة لكل طلب في المتجر.",
            listOf("I want a bag of rice and two packets of tea, please."),
            listOf("Packet" to "باكيت", "Bag" to "كيس", "Jar" to "برطمان", "Cheese" to "جبن"),
            lessonId = "u4_s3"
        ),
        31 to n(
            "الوحدة 4 (ص 28): ملخص الوحدة الرابعة والربط بـ (and / or)",
            "في الإثبات نستخدم and (bread and cheese)، وفي النفي والتخيير نستخدم or (I haven't got tea or coffee) مع مراجعة شاملة للوحدة 4.",
            listOf("I like tea and milk. I don't like coffee or eggs."),
            listOf("And" to "و", "Or" to "أو / ولا", "Rice" to "أرز"),
            lessonId = "u4_s3"
        ),
        // Unit 5 (Book pp. 29–35 -> PDF pp. 32–38)
        32 to n(
            "الوحدة 5 (ص 29): أغنية الصباح (This is the way)",
            "أنشودة النظافة الصباحية: غسل الوجه وتفريش الأسنان وتمشيط الشعر وتنظيف الحذاء كل صباح.",
            listOf("This is the way I wash my face and brush my teeth."),
            listOf("Wash" to "يغسل", "Brush" to "يفرّش", "Teeth" to "أسنان"),
            lessonId = "u5_s1"
        ),
        33 to n(
            "الوحدة 5 (ص 30): يوم علي وأيام الأسبوع السبعة",
            "احفظ أيام الأسبوع بالترتيب وتذكّر أن جميعها يبدأ بحرف كبير (Capital)، وحرف d صامت في Wednesday، ومع حرف الجر on.",
            listOf("Saturday, Sunday, Monday, Tuesday, Wednesday, Thursday, Friday.", "I don't go to school on Friday."),
            listOf("Saturday" to "السبت", "Wednesday" to "الأربعاء", "Friday" to "الجمعة"),
            lessonId = "u5_s1"
        ),
        34 to n(
            "الوحدة 5 (ص 31): كم الساعة؟ (What's the time?)",
            "اسأل عن الساعة الصحيحة بـ What's the time, please? وأجب بـ It's + الرقم + o'clock.",
            listOf("What's the time, please? It's six o'clock. It's twelve o'clock."),
            listOf("Time" to "وقت", "O'clock" to "تماماً", "Eleven" to "أحد عشر"),
            lessonId = "u5_s2"
        ),
        35 to n(
            "الوحدة 5 (ص 32): يوم علي ويوم توم (s / es للغائب)",
            "قارن روتين علي في اليمن وتوم في إنجلترا، وأضف s/es للفعل مع المفرد الغائب (gets, comes, goes).",
            listOf("Ali gets up at 6 and goes to school at 7.", "Tom comes home at four."),
            listOf("Gets up" to "يستيقظ", "Goes" to "يذهب", "School" to "مدرسة"),
            lessonId = "u5_s3"
        ),
        36 to n(
            "الوحدة 5 (ص 33): ماذا تفعل بعد المدرسة؟ (After school)",
            "استخدم أنشطة المساء: قراءة الكتب، مشاهدة التلفاز، مساعدة الأم، السباحة، التسوق، وأداء الواجب المنزلي.",
            listOf("What do you do after school? I do my homework and play football."),
            listOf("Homework" to "واجب", "Watch TV" to "يشاهد التلفاز", "Visit" to "يزور"),
            lessonId = "u5_s4"
        ),
        37 to n(
            "الوحدة 5 (ص 34): قراءة (أنا — بيل وعائشة)",
            "اقرأ فقرتي Bill و Aisha وتدرّب على التحدث عن بلدك ويوم الجمعة وعطلتك مع أصدقائك.",
            listOf("I'm Aisha. I live in Egypt. Every Friday I visit friends."),
            listOf("Morning" to "صباح", "Shopping" to "تسوق", "Breakfast" to "فطور"),
            lessonId = "u5_s4"
        ),
        38 to n(
            "الوحدة 5 (ص 35): ملخص قواعد الوحدة الخامسة (Language summary)",
            "مراجعة شاملة لأيام الأسبوع، قراءة الساعة، المضارع البسيط (-s/-es)، والجمع الشاذ (men, women, teeth).",
            listOf("Ali gets up at six o'clock. One man -> two men; one woman -> three women."),
            listOf("Men" to "رجال", "Women" to "نساء"),
            lessonId = "u5_s4"
        ),
        // Unit 6 (Book pp. 36–43 -> PDF pp. 39–46)
        39 to n(
            "الوحدة 6 (ص 36): في البيت (المضارع المستمر am/is/are + V-ing)",
            "المضارع المستمر لوصف ما يحدث الآن أمامنا: ماذا يفعل توم والسيدة وايت الآن في البيت؟",
            listOf("What is Tom doing? He is watching TV. Mrs White is drinking coffee."),
            listOf("Watching" to "يشاهد", "Drinking" to "يشرب", "Reading" to "يقرأ"),
            lessonId = "u6_s1"
        ),
        40 to n(
            "الوحدة 6 (ص 37): قصة أين علي؟ (Where's Ali?)",
            "تتبّع أماكن علي في القصة: هل هو في البيت أم السوبرماركت أم يسبح على الشاطئ؟",
            listOf("Where's Ali? He's at the beach! He is swimming in the sea."),
            listOf("Beach" to "شاطئ", "Sea" to "بحر", "Supermarket" to "سوبرماركت"),
            lessonId = "u6_s2"
        ),
        41 to n(
            "الوحدة 6 (ص 38): أغنية أين حسن؟ (Where's Hassan?)",
            "أنشودة حماسية تراجع الأماكن وحروف الجر (in the park, at home) مع أفعال الحركة في المضارع المستمر.",
            listOf("Where's Hassan? He is in the park, running and playing!"),
            listOf("Park" to "حديقة", "Running" to "يركض"),
            lessonId = "u6_s2"
        ),
        42 to n(
            "الوحدة 6 (ص 39): الملابس ولغز (من هو؟ A/B/C)",
            "تعلّم أسماء الملابس بالكامل: dress, skirt, blouse, shirt, trousers, sweater, shoes, socks وتدرب على وصف ما يرتديه كل شخص.",
            listOf("She is wearing a blue dress and white socks. Who is he?"),
            listOf("Clothes" to "ملابس", "Dress" to "فستان", "Shirt" to "قميص", "Trousers" to "بنطال"),
            lessonId = "u6_s3"
        ),
        43 to n(
            "الوحدة 6 (ص 40): أحب / لا أحب والعروض (Do you want to...?)",
            "فرق مهم: نستخدم like + verb-ing للهواية الدائمة، و want to + مصدر للرغبة الآن.",
            listOf("Do you want to come shopping? Yes, please! / No, thanks."),
            listOf("Buying" to "يشتري", "Want to" to "يريد أن"),
            lessonId = "u6_s3"
        ),
        44 to n(
            "الوحدة 6 (ص 41): هوايتي ولوني المفضل (My favourite)",
            "اقرأ وتدرّب على التعبير عن لونك وطعامك وهوايتك المفضلة باستخدام My favourite.",
            listOf("My favourite colour is blue and my favourite pastime is reading."),
            listOf("Favourite" to "مفضل", "Pastime" to "هواية"),
            lessonId = "u6_s3"
        ),
        45 to n(
            "الوحدة 6 (ص 42): قصة فاطمة وسلوى والنقود الضائعة",
            "اقرأ حوار فاطمة وسلوى وأحمد وحاول تتبّع ماذا تشتري سلوى بنقودها.",
            listOf("Hi Salwa, what's wrong? I can't find my money!"),
            listOf("Money" to "نقود", "Wrong" to "خطأ / مشكلة", "Belt" to "حزام"),
            lessonId = "u6_s4"
        ),
        46 to n(
            "الوحدة 6 (ص 43): ملخص الوحدة السادسة وقواعد إملاء (-ing)",
            "مراجعة شاملة لقواعد (-ing): حذف حرف e النهائية (have->having, come->coming) ومضاعفة الحرف الأخير (sit->sitting, run->running).",
            listOf("have becomes having; ride becomes riding; sit becomes sitting!"),
            listOf("Having" to "يتناول", "Sitting" to "يجلس", "Scarf" to "وشاح"),
            lessonId = "u6_s4"
        ),
        // Unit 7 (Book pp. 44–52 -> PDF pp. 47–55)
        47 to n(
            "الوحدة 7 (ص 44): أثاث المنزل ومباني المدينة (1–18)",
            "تعرّف على مفردات الأثاث (armchair, sofa, cushion, lamp, carpet, curtains) ومباني المدينة المرقّمة من 1 إلى 18.",
            listOf("armchair, sofa, cushion, lamp, carpet, curtains, shelf, stereo."),
            listOf("Sofa" to "أريكة", "Armchair" to "كرسي مريح", "Carpet" to "سجادة"),
            lessonId = "u7_s1"
        ),
        48 to n(
            "الوحدة 7 (ص 45): الأعداد الترتيبية (1st–7th) والعمارة السكنية",
            "احفظ كتابة الطوابق في العمارة السكنية: الطابق الأرضي ground floor ثم الأول 1st first حتى السابع 7th seventh.",
            listOf("The bookshop is on the ground floor. Ali lives on the third floor."),
            listOf("First" to "الأول", "Third" to "الثالث", "Fifth" to "الخامس", "Flat" to "شقة"),
            lessonId = "u7_s2"
        ),
        49 to n(
            "الوحدة 7 (ص 46): أين هم؟ غرف منزل عائلة سلوى",
            "سمِّ غرف المنزل الخمس (bedroom, living room, kitchen, hall, bathroom) وحدّد ماذا يفعل كل فرد في غرفته.",
            listOf("Where is Salwa? She is in the living room reading a book."),
            listOf("Bedroom" to "غرفة النوم", "Kitchen" to "مطبخ", "Living room" to "غرفة المعيشة"),
            lessonId = "u7_s3"
        ),
        50 to n(
            "الوحدة 7 (ص 47): هذه غرفتي (غرفة جاك — There is / There are)",
            "صف غرفة جاك باستخدام There is للمفرد و There are للجمع مع الأثاث والأعداد.",
            listOf("There is a lamp on the table. There are two cushions on the sofa."),
            listOf("Cushion" to "وسادة", "Lamp" to "مصباح", "Curtains" to "ستائر"),
            lessonId = "u7_s1"
        ),
        51 to n(
            "الوحدة 7 (ص 48): أغنية بيتي (Song: Welcome to my house)",
            "أنشودة ترحيبية جميلة تراجع الدرج والباب والغرف بأسلوب إيقاعي ممتع.",
            listOf("Run up the stairs, open the door, welcome to my house!"),
            listOf("Stairs" to "درج", "Door" to "باب", "Hall" to "صالة"),
            lessonId = "u7_s3"
        ),
        52 to n(
            "الوحدة 7 (ص 49): قصة الهاتف يرن (The telephone is ringing)",
            "تعلّم آداب المكالمة الهاتفية بالإنجليزية: الرد، طلب المتحدث (Can I speak to...?)، والانتظار المهذب.",
            listOf("Hello, can I speak to Tim, please? Wait a minute, please."),
            listOf("Telephone" to "هاتف", "Ringing" to "يرن"),
            lessonId = "u7_s3"
        ),
        53 to n(
            "الوحدة 7 (ص 50): في الشارع (In the street — وصف المواقع)",
            "استخدم ظروف المكان بدقة: in front of (أمام)، behind (خلف)، next to (بجانب)، و between (بين) لتحديد مواقع المسجد والبنك والمستشفى.",
            listOf("The post office is in front of the hospital and next to the bank."),
            listOf("In front of" to "أمام", "Behind" to "خلف", "Next to" to "بجانب", "Mosque" to "مسجد"),
            lessonId = "u7_s4"
        ),
        54 to n(
            "الوحدة 7 (ص 51): أين أشتري عصير البرتقال؟ (Tim & Saleh)",
            "اربط كل سلعة بالمتجر المناسب: الخبز من bakery والكتب من bookshop والغداء في restaurant والعصير من supermarket.",
            listOf("Where can I buy orange juice? At the supermarket next to the bakery."),
            listOf("Bakery" to "مخبز", "Bookshop" to "مكتبة كتب", "Restaurant" to "مطعم"),
            lessonId = "u7_s4"
        ),
        55 to n(
            "الوحدة 7 (ص 52): ملخص قواعد الوحدة السابعة (Language summary)",
            "مراجعة شاملة لـ There is / There are والأعداد الترتيبية حتى السابع (7th) وحروف المكان وأصوات الكلمات.",
            listOf("1st first, 2nd second, 3rd third, 4th fourth, 5th fifth, 6th sixth, 7th seventh."),
            listOf("Police station" to "مركز الشرطة", "Hospital" to "مستشفى"),
            lessonId = "u7_s4"
        ),
        // Unit 8 (Book pp. 53–62 -> PDF pp. 56–65)
        56 to n(
            "الوحدة 8 (ص 53): الحاضر والماضي (أفعال 1–16)",
            "مقارنة أفعال اليوم بأفعال أمس بإضافة (-ed) للفعل المنتظم (played, helped, walked, visited) والتعرّف على الشاذ.",
            listOf("Today I play football. Yesterday I played football and visited Ali."),
            listOf("Yesterday" to "أمس", "Played" to "لعب", "Visited" to "زار"),
            lessonId = "u8_s1"
        ),
        57 to n(
            "الوحدة 8 (ص 54): ماذا فعلوا أمس؟ (1–6 — الأفعال المنتظمة)",
            "كوّن جملاً عن مساء أمس والجمعة الماضية مستخدماً الأفعال المنتظمة (prayed, worked, phoned, watched, walked).",
            listOf("Yesterday evening I watched TV and phoned my friend."),
            listOf("Prayed" to "صلّى", "Worked" to "عمل", "Evening" to "مساء"),
            lessonId = "u8_s1"
        ),
        58 to n(
            "الوحدة 8 (ص 55): ماذا فعلوا أمس؟ (7–12 — الأفعال الشاذة)",
            "تعلّم أهم الأفعال الماضية الشاذة بالصور والأمثلة: go->went, come->came, see->saw, buy->bought, have->had, drive->drove.",
            listOf("I went to the shop, saw my friend, and bought an apple."),
            listOf("Went" to "ذهب", "Came" to "أتى", "Bought" to "اشترى", "Saw" to "رأى"),
            lessonId = "u8_s2"
        ),
        59 to n(
            "الوحدة 8 (ص 56): أين كنت أمس؟ ماذا فعلت؟ (was/were & did)",
            "استخدم was مع المفرد و were مع المخاطب والجمع، وتذكّر عودة الفعل للمصدر بعد Did و didn't!",
            listOf("Where were you yesterday? I was at my uncle's farm.", "Did Ali go? No, he didn't."),
            listOf("Was" to "كان للمفرد", "Were" to "كانوا / كنتَ", "Did" to "هل في الماضي"),
            lessonId = "u8_s2"
        ),
        60 to n(
            "الوحدة 8 (ص 57): في المطعم (At the restaurant)",
            "اطلب شطيرة أو برجر ومشروباً بأدب عند التحدث مع النادل باستخدام please.",
            listOf("Waiter: What do you want? — Customer: An egg sandwich and juice, please."),
            listOf("Burger" to "برجر", "Sandwich" to "شطيرة", "Hungry" to "جائع"),
            lessonId = "u8_s3"
        ),
        61 to n(
            "الوحدة 8 (ص 58): هيا نذهب إلى الحديقة! (الاقتراحات بـ Let's)",
            "اقترح نشاطاً على صديقك بـ Let's + المصدر، واقبل بـ Yes, great! أو اعتذر بـ Sorry...",
            listOf("Let's go to the park! — Yes, great! / Sorry, it's terrible weather."),
            listOf("Let's" to "هيا بنا", "Great" to "رائع", "Terrible" to "سيئ جداً"),
            lessonId = "u8_s3"
        ),
        62 to n(
            "الوحدة 8 (ص 59): أغنية في طريقي للمدرسة (All on my way to school)",
            "ردّد الأغنية الممتعة التي تراجع الأفعال الماضية الشاذة (heard, saw, ran, gave).",
            listOf("All on my way to school, I heard a bird and I saw a dog."),
            listOf("Heard" to "سمع", "Ran" to "ركض", "Gave" to "أعطى"),
            lessonId = "u8_s4"
        ),
        63 to n(
            "الوحدة 8 (ص 60): القصة الختامية (Tom, Anne and Bill — الجزء 1)",
            "اقرأ بداية قصة توم وآن وبيل في المزرعة والمتنزه وتتبّع الأفعال الماضية في الأحداث.",
            listOf("Tom went to the park on his bicycle and met Bill."),
            listOf("Drove" to "قاد", "Had" to "تناول / ملك"),
            lessonId = "u8_s4"
        ),
        64 to n(
            "الوحدة 8 (ص 61): القصة الختامية (Tom, Anne and Bill — الجزء 2)",
            "أكمل أحداث القصة وحل أسئلة الفهم والتفكير حول ما فعله توم وآن وبيل.",
            listOf("Anne had a 7-up and Bill rode Tom's bicycle!"),
            listOf("Bicycle" to "دراجة", "Yesterday" to "أمس"),
            lessonId = "u8_s4"
        ),
        65 to n(
            "الوحدة 8 (ص 62): ملخص قواعد الوحدة الثامنة والأزمنة الثلاثة",
            "خاتمة كتاب الطالب الرسمية! مقارنة شاملة بين المضارع البسيط (كل يوم)، المستمر (الآن)، والماضي البسيط المنتظم والشاذ (أمس).",
            listOf("Every day I walk; now I am walking; yesterday I walked!"),
            listOf("Today" to "اليوم", "Now" to "الآن", "Yesterday" to "أمس"),
            lessonId = "u8_s4"
        )
    )
}
