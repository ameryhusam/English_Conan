package com.example.data.curriculum

import com.example.domain.model.BasicsLesson
import com.example.domain.model.CefrLevel
import com.example.domain.model.LessonPhrase

internal object AdvancedGrammarCatalog {

    private fun p(
        id: String,
        en: String,
        ar: String,
        ph: String,
        approx: String,
        note: String
    ) = LessonPhrase(id, en, ar, ph, approx, note)

    private fun lesson(
        id: String,
        num: Int,
        cefr: CefrLevel,
        titleAr: String,
        titleEn: String,
        sumAr: String,
        sumEn: String,
        ruleEn: String,
        ruleAr: String,
        iconKey: String,
        phrases: List<LessonPhrase>
    ) = BasicsLesson(
        id = id,
        caseNumber = num,
        titleArabic = titleAr,
        titleEnglish = titleEn,
        summaryArabic = sumAr,
        levelBadge = "${cefr.code} • ${cefr.titleArabic}",
        phrases = phrases,
        cefrLevel = cefr,
        summaryEnglish = sumEn,
        grammarRuleEnglish = ruleEn,
        grammarRuleArabic = ruleAr,
        iconKey = iconKey
    )

    val a1GrammarAdditions: List<BasicsLesson> = listOf(
        lesson(
            id = "a1_can_cant",
            num = 7,
            cefr = CefrLevel.A1,
            titleAr = "القدرة والاستطاعة: Can / Can't",
            titleEn = "Can / Can't",
            sumAr = "التعبير عن المهارات والقدرات والطلب بأسلوب بسيط.",
            sumEn = "Abilities and skills",
            ruleEn = "Subject + can / can't + base verb",
            ruleAr = "نستخدم (can) قبل الفعل في المصدر للتعبير عن القدرة، و(can't) لعدم القدرة لجميع الضمائر.",
            iconKey = "ability",
            phrases = listOf(
                p("a1c1", "I can speak English well.", "أستطيع التحدث بالإنجليزية جيداً.", "/aɪ kæn spiːk ˈɪŋ.ɡlɪʃ wel/", "آي كان سبيك إنغليش ويل", "في الجملة المثبتة تُخفَّف (can) أحياناً في الكلام السريع."),
                p("a1c2", "She can't drive a car yet.", "هي لا تستطيع قيادة السيارة بعد.", "/ʃiː kænt draɪv ə kɑːr jet/", "شي كانت درايف أ كار يت", "أظهر حرف T بوضوح في (can't) لتمييز النفي عن الإثبات."),
                p("a1c3", "Can you read this note?", "هل يمكنك قراءة هذه الملاحظة؟", "/kæn juː riːd ðɪs noʊt/", "كان يو ريد ذِس نوت؟", "نبدأ السؤال بـ (Can) متبوعاً بالفاعل ثم الفعل الأساسي.")
            )
        ),
        lesson(
            id = "a1_past_simple",
            num = 8,
            cefr = CefrLevel.A1,
            titleAr = "الماضي البسيط: Past Simple",
            titleEn = "Past Simple",
            sumAr = "التحدث عن الأحداث والأفعال التي انتهت في الماضي.",
            sumEn = "Events and actions in the past",
            ruleEn = "Subject + Verb-ed (or irregular past) / Did + Subject + Verb?",
            ruleAr = "نضيف (-ed) للأفعال المنتظمة أو نستخدم التصريف الثاني للأفعال الشاذة مثل (went, saw).",
            iconKey = "book",
            phrases = listOf(
                p("a1p1", "I visited the museum yesterday.", "زُرت المتحف أمس.", "/aɪ ˈvɪz.ɪtɪd ðə mjuːˈziː.əm ˈjes.tər.deɪ/", "آي فيزتِد ذَ ميوزيم يسترداي", "المقطع (-ed) بعد حرف T يُنطق (/ɪd/) بوضوح."),
                p("a1p2", "We saw a bright light outside.", "رأينا ضوءاً ساطعاً في الخارج.", "/wiː sɔː ə braɪt laɪt ˌaʊtˈsaɪd/", "وي سو أ برايت لايت أوتسايد", "الفعل (saw) هو الماضي الشاذ من (see)، وحرفا GH في (bright) صامتان."),
                p("a1p3", "Did you finish your homework?", "هل أنهيت واجبك المنزلي؟", "/dɪd juː ˈfɪn.ɪʃ jʊr ˈhoʊm.wɜːrk/", "دِد يو فينيش يور هوموورك؟", "بعد (Did) يعود الفعل إلى صورته الأساسية بدون (-ed).")
            )
        ),
        lesson(
            id = "a1_plural_nouns",
            num = 9,
            cefr = CefrLevel.A1,
            titleAr = "جمع الأسماء: Plural Nouns",
            titleEn = "Plural Nouns",
            sumAr = "تحويل المفرد إلى جمع منتظم وشاذ في الإنجليزية.",
            sumEn = "More than one thing",
            ruleEn = "Noun + -s / -es / -ies (and irregular: men, women, children)",
            ruleAr = "نضيف (s) أو (es) للجمع المنتظم، وهناك جموع شاذة مثل (child → children).",
            iconKey = "target",
            phrases = listOf(
                p("a1pl1", "Two books and three watches.", "كتابان وثلاث ساعات يد.", "/tuː bʊks ænd θriː ˈwɒtʃ.ɪz/", "تو بُوكس آند ثري ووتشِز", "الكلمات المنتهية بـ (ch) تأخذ (-es) وتُنطق (/ɪz/)."),
                p("a1pl2", "The children are playing happily.", "الأطفال يلعبون بسعادة.", "/ðə ˈtʃɪl.drən ɑːr ˈpleɪ.ɪŋ ˈhæp.ɪ.li/", "ذَ تشِلدرن آر بلاينغ هابيلي", "(children) جمع شاذ لكلمة (child) ولا نضيف لها (s)."),
                p("a1pl3", "All cities have busy streets.", "كل المدن فيها شوارع مزدحمة.", "/ɔːl ˈsɪt.iz hæv ˈbɪz.i striːts/", "أول سيتيز هاف بيزي ستريتس", "عند انتهاء الاسم بحرف ساكن ثم (y) مثل (city) تتحول إلى (cities).")
            )
        ),
        lesson(
            id = "a1_present_continuous",
            num = 10,
            cefr = CefrLevel.A1,
            titleAr = "المضارع المستمر: Present Continuous",
            titleEn = "Present Continuous",
            sumAr = "وصف الأفعال التي تحدث في هذه اللحظة الآن.",
            sumEn = "Actions happening now",
            ruleEn = "Subject + am / is / are + Verb-ing",
            ruleAr = "نستخدم (am/is/are) متبوعة بالفعل مضافاً إليه (-ing) لما يحدث الآن.",
            iconKey = "action",
            phrases = listOf(
                p("a1pc1", "I am learning English right now.", "أنا أتعلم الإنجليزية الآن.", "/aɪ æm ˈlɜːrn.ɪŋ ˈɪŋ.ɡlɪʃ raɪt naʊ/", "آي آم ليرنينغ إنغليش رايت ناو", "اختم (-ing) بنغمة أنفية لطيفة بدون إظهار G قوية."),
                p("a1pc2", "He is writing a secret message.", "هو يكتب رسالة سرية.", "/hiː ɪz ˈraɪ.tɪŋ ə ˈsiː.krət ˈmes.ɪdʒ/", "هي إز رايتينغ أ سيكريت ميسِدج", "تذكر أن حرف W في (writing) صامت."),
                p("a1pc3", "Are they waiting at the station?", "هل هم ينتظرون في المحطة؟", "/ɑːr ðeɪ ˈweɪ.tɪŋ æt ðə ˈsteɪ.ʃən/", "آر ذي ويتينغ آت ذَ ستيشن؟", "نبدأ السؤال بـ (Are) للجمع أو (Is) للمفرد.")
            )
        ),
        lesson(
            id = "a1_present_simple",
            num = 11,
            cefr = CefrLevel.A1,
            titleAr = "المضارع البسيط: Present Simple",
            titleEn = "Present Simple",
            sumAr = "التعبير عن العادات اليومية والحقائق المتكررة.",
            sumEn = "Daily habits and routines",
            ruleEn = "I/You/We/They + Verb | He/She/It + Verb-s",
            ruleAr = "نستخدم الفعل الأساسي للعادات، ونضيف (-s) أو (-es) مع (he, she, it).",
            iconKey = "sun",
            phrases = listOf(
                p("a1ps1", "I wake up early every morning.", "أستيقظ مبكراً كل صباح.", "/aɪ weɪk ʌp ˈɜːr.li ˈev.ri ˈmɔːr.nɪŋ/", "آي ويك أب إيرلي إيفري مورنينغ", "للعادات اليومية نستخدم المضارع البسيط مع كلمات مثل (every day / always)."),
                p("a1ps2", "Conan solves mysteries very fast.", "كونان يحل الألغاز بسرعة كبيرة.", "/ˈkoʊ.nən sɒlvz ˈmɪs.tə.riz ˈver.i fæst/", "كونان سولفز ميستريز فيري فاست", "أضفنا (s) للفعل (solves) لأن الفاعل مفرد غائب."),
                p("a1ps3", "She drinks tea without sugar.", "هي تشرب الشاي بدون سكر.", "/ʃiː drɪŋks tiː wɪˈðaʊt ˈʃʊɡ.ər/", "شي درينكس تي ويذاوت شوغر", "انطق (without) بصوت الذال في (th) والشين في (sugar).")
            )
        )
    )

    val levelA2ToCLessons: List<BasicsLesson> = listOf(
        // ==================== A2 ELEMENTARY ====================
        lesson(
            id = "a2_comparatives",
            num = 12,
            cefr = CefrLevel.A2,
            titleAr = "المقارنة: Comparatives",
            titleEn = "Comparatives",
            sumAr = "المقارنة بين شيئين أو شخصين باستخدام صفات المقارنة.",
            sumEn = "Comparing two things",
            ruleEn = "short adj + -er + than  |  more + long adj + than",
            ruleAr = "للصفات القصيرة نضيف (-er) ثم (than)، وللصفات الطويلة نضع (more) قبل الصفة.",
            iconKey = "scale",
            phrases = listOf(
                p("a2cmp1", "This book is clearer than that one.", "هذا الكتاب أوضح من ذلك.", "/ðɪs bʊk ɪz ˈklɪr.ər ðæn ðæt wʌn/", "ذِس بُوك إز كليرر ذان ذات ون", "انطق (than) بصوت الذال الخفيف وليس الزاي."),
                p("a2cmp2", "Speaking is more useful than guessing.", "التحدث أكثر فائدة من التخمين.", "/ˈspiː.kɪŋ ɪz mɔːr ˈjuːs.fəl ðæn ˈɡes.ɪŋ/", "سبيكينغ إز مور يوسفل ذان غيسينغ", "الصفة الطويلة (useful) تأخذ (more) قبلها.")
            )
        ),
        lesson(
            id = "a2_first_conditional",
            num = 13,
            cefr = CefrLevel.A2,
            titleAr = "الشرط الأول: First Conditional",
            titleEn = "First Conditional",
            sumAr = "التعبير عن احتمالات حقيقية وممكنة في المستقبل.",
            sumEn = "Real future possibilities",
            ruleEn = "If + Present Simple, Subject + will + base verb",
            ruleAr = "بعد (If) نستخدم المضارع البسيط، وفي جواب الشرط نستخدم (will + الفعل).",
            iconKey = "umbrella",
            phrases = listOf(
                p("a2fc1", "If you practice daily, you will improve.", "إذا تدربت يومياً، سوف تتحسن.", "/ɪf juː ˈpræk.tɪs ˈdeɪ.li juː wɪl ɪmˈpruːv/", "إف يو براكتِس ديلي يو ويل إمبروف", "لاحظ نبرة الهواء في حرف P في (practice) و(improve)."),
                p("a2fc2", "If it rains tomorrow, we will stay inside.", "إذا أمطرت غداً، سنبقى بالداخل.", "/ɪf ɪt reɪnz təˈmɒr.oʊ wiː wɪl steɪ ɪnˈsaɪd/", "إف إت رينز تومورو وي ويل ستاي إنسايد", "بعد (If) لم نضع (will) بل (rains) في المضارع البسيط.")
            )
        ),
        lesson(
            id = "a2_going_to",
            num = 14,
            cefr = CefrLevel.A2,
            titleAr = "المستقبل المخطط: be going to",
            titleEn = "Future with 'be going to'",
            sumAr = "الحديث عن الخطط والنيات المستقبلية القريبة.",
            sumEn = "Plans & intentions",
            ruleEn = "Subject + am/is/are + going to + base verb",
            ruleAr = "تُستخدم (be going to) للخطط والقرارات التي نويت فعلها مسبقاً.",
            iconKey = "rocket",
            phrases = listOf(
                p("a2gt1", "I am going to learn five words today.", "سوف أتعلم خمس كلمات اليوم.", "/aɪ æm ˈɡoʊ.ɪŋ tuː lɜːrn faɪv wɜːrdz təˈdeɪ/", "آي آم غوينغ تو ليرن فايف ووردز توداي", "افصل بين (going) و(to) بوضوح أثناء التدريب المبتدئ."),
                p("a2gt2", "We are going to visit London next month.", "نحن ذاهبون لزيارة لندن الشهر القادم.", "/wiː ɑːr ˈɡoʊ.ɪŋ tuː ˈvɪz.ɪt ˈlʌn.dən nekst mʌnθ/", "وي آر غوينغ تو فيزت لندن نيكست مانث", "انتبه لنطق الثاء في نهاية كلمة (month).")
            )
        ),
        lesson(
            id = "a2_how_much_many",
            num = 15,
            cefr = CefrLevel.A2,
            titleAr = "الكمية والعدد: How much / How many",
            titleEn = "Questions with 'How much/How many'",
            sumAr = "السؤال عن الكميات غير المعدودة والأعداد المعدودة.",
            sumEn = "Asking about quantity",
            ruleEn = "How many + plural countable noun | How much + uncountable noun",
            ruleAr = "نستخدم (How many) مع المعدود الجمع مثل (books)، و(How much) مع غير المعدود والأسعار.",
            iconKey = "abacus",
            phrases = listOf(
                p("a2hm1", "How many words did you save today?", "كم عدد الكلمات التي حفظتها اليوم؟", "/haʊ ˈmen.i wɜːrdz dɪd juː seɪv təˈdeɪ/", "هاو ميني ووردز دِد يو سيف توداي؟", "(words) اسم معدود جمع لذا نستخدم (How many)."),
                p("a2hm2", "How much time do we have left?", "كم من الوقت تبقى لدينا؟", "/haʊ mʌtʃ taɪm duː wiː hæv left/", "هاو ماتش تايم دو وي هاف ليفت؟", "(time) اسم غير معدود لذلك يأخذ (How much).")
            )
        ),
        lesson(
            id = "a2_present_perfect",
            num = 16,
            cefr = CefrLevel.A2,
            titleAr = "المضارع التام: Present Perfect Simple",
            titleEn = "Present Perfect Simple",
            sumAr = "ربط حدث في الماضي بنتيجته وتأثيره في الحاضر.",
            sumEn = "Past connected to present",
            ruleEn = "Subject + have / has + Past Participle (V3)",
            ruleAr = "نستخدم (have/has) + التصريف الثالث للحديث عن تجارب الحياة أو إنجازات أثرها مستمر.",
            iconKey = "sparkle",
            phrases = listOf(
                p("a2pp1", "I have finished three lessons already.", "لقد أنهيت ثلاثة دروس بالفعل.", "/aɪ hæv ˈfɪn.ɪʃt θriː ˈles.ənz ɔːlˈred.i/", "آي هاف فينيشت ثري ليسنز أولريدي", "نهاية (finished) تُنطق كصوت (t) خفيف: /fɪnɪʃt/."),
                p("a2pp2", "Have you ever visited another country?", "هل سبق لك زيارة بلد آخر؟", "/hæv juː ˈev.ər ˈvɪz.ɪtɪd əˈnʌð.ər ˈkʌn.tri/", "هاف يو إيفر فيزتِد أناذر كانتري؟", "كلمة (ever) تُستخدم في السؤال عن التجارب السابقة.")
            )
        ),
        lesson(
            id = "a2_second_conditional",
            num = 17,
            cefr = CefrLevel.A2,
            titleAr = "الشرط الثاني: Second Conditional",
            titleEn = "Second Conditional",
            sumAr = "التعبير عن مواقف خيالية أو غير محتملة في الحاضر.",
            sumEn = "Unreal present and future",
            ruleEn = "If + Past Simple, Subject + would + base verb",
            ruleAr = "نستخدم الماضي البسيط بعد (If) مع (would + الفعل) لوصف التمني والخيال.",
            iconKey = "cloud",
            phrases = listOf(
                p("a2sc1", "If I had more time, I would read more.", "لو كان لدي وقت أكثر، لقرأت أكثر.", "/ɪf aɪ hæd mɔːr taɪm aɪ wʊd riːd mɔːr/", "إف آي هاد مور تايم آي وود ريد مور", "حرف L في (would) صامت تماماً."),
                p("a2sc2", "If I were you, I would speak slowly.", "لو كنت مكانك، لتحدثت ببطء.", "/ɪf aɪ wɜːr juː aɪ wʊd spiːk ˈsloʊ.li/", "إف آي وير يو آي وود سبيك سلولي", "عبارة (If I were you) ممتازة لإعطاء النصائح بأدب.")
            )
        ),
        lesson(
            id = "a2_superlatives",
            num = 18,
            cefr = CefrLevel.A2,
            titleAr = "صيغة التفضيل: Superlatives",
            titleEn = "Superlatives",
            sumAr = "تمييز الأفضل والأكبر والأكثر بين مجموعة كاملة.",
            sumEn = "The best, biggest, most...",
            ruleEn = "the + adj-est  |  the most + long adj  |  the best / the worst",
            ruleAr = "نضع دائماً (the) قبل الصفة المضافة إليها (-est) أو قبل (most).",
            iconKey = "medal",
            phrases = listOf(
                p("a2sup1", "Practice is the best way to learn.", "الممارسة هي أفضل طريقة للتعلم.", "/ˈpræk.tɪs ɪz ðə best weɪ tuː lɜːrn/", "براكتِس إز ذَ بيست واي تو ليرن", "(the best) صيغة التفضيل الشاذة من (good)."),
                p("a2sup2", "This is the most interesting clue here.", "هذا هو الدليل الأكثر تشويقاً هنا.", "/ðɪs ɪz ðə moʊst ˈɪn.trəst.ɪŋ kluː hɪr/", "ذِس إز ذَ موست إنترستينغ كلو هير", "في (interesting) تُخفف النبرة الوسطى في الكلام الطبيعي.")
            )
        ),

        // ==================== B1 INTERMEDIATE ====================
        lesson(
            id = "b1_obligation",
            num = 19,
            cefr = CefrLevel.B1,
            titleAr = "الإلزام والنصيحة: Have to / Need / Ought to",
            titleEn = "Have to, need, ought to",
            sumAr = "التعبير عن الضرورة والواجب وتقديم النصائح القوية.",
            sumEn = "Obligation and necessity",
            ruleEn = "have to / need to (necessity) | ought to / should (advice)",
            ruleAr = "(have to) للضرورة الملزمة، و(ought to) للنصيحة الأخلاقية أو الصواب.",
            iconKey = "clipboard",
            phrases = listOf(
                p("b1ob1", "You have to listen before speaking.", "عليك أن تستمع قبل التحدث.", "/juː hæv tuː ˈlɪs.ən bɪˈfɔːr ˈspiː.kɪŋ/", "يو هاف تو لِسن بيفور سبيكينغ", "لا تنسَ أن حرف T في (listen) صامت."),
                p("b1ob2", "We ought to check every clue carefully.", "ينبغي أن نفحص كل دليل بعناية.", "/wiː ɔːt tuː tʃek ˈev.ri kluː ˈker.fəl.i/", "وي أوت تو تشيك إيفري كلو كيرفولي", "حرفا GH في (ought) صامتان وتُنطق (/ɔːt/).")
            )
        ),
        lesson(
            id = "b1_passive",
            num = 20,
            cefr = CefrLevel.B1,
            titleAr = "المبني للمجهول: The Passive",
            titleEn = "The Passive",
            sumAr = "التركيز على الفعل أو الشيء المتأثر به بدلاً من الفاعل.",
            sumEn = "Focus on the action",
            ruleEn = "Object + be (is/was/has been) + Past Participle (V3)",
            ruleAr = "نستخدم (be + التصريف الثالث) عندما يكون الحدث أهم من معرفة من قام به.",
            iconKey = "swap",
            phrases = listOf(
                p("b1pa1", "English is spoken all over the world.", "الإنجليزية يُتحدّث بها في جميع أنحاء العالم.", "/ˈɪŋ.ɡlɪʃ ɪz ˈspoʊ.kən ɔːl ˈoʊ.vər ðə wɜːrld/", "إنغليش إز سبوكن أول أوفر ذَ وورلد", "ركز على صوت V في (over) ونطق (spoken)."),
                p("b1pa2", "The mystery was solved by Conan.", "تم حل اللغز بواسطة كونان.", "/ðə ˈmɪs.tər.i wəz sɒlvd baɪ ˈkoʊ.nən/", "ذَ ميستري وز سولفد باي كونان", "التركيز هنا على اللغز الذي تم حله.")
            )
        ),
        lesson(
            id = "b1_past_perfect",
            num = 21,
            cefr = CefrLevel.B1,
            titleAr = "الماضي التام: Past Perfect Simple",
            titleEn = "Past Perfect Simple",
            sumAr = "ترتيب حدثين في الماضي لتوضيح أيهما وقع أولاً.",
            sumEn = "Past before past",
            ruleEn = "Subject + had + Past Participle (V3)",
            ruleAr = "الحدث الأقدم في الماضي يأخذ (had + V3)، والحدث الأحدث يأخذ الماضي البسيط.",
            iconKey = "rewind",
            phrases = listOf(
                p("b1pp1", "The train had left before I arrived.", "كان القطار قد غادر قبل أن أصل.", "/ðə treɪn hæd left bɪˈfɔːr aɪ əˈraɪvd/", "ذَ ترين هاد ليفت بيفور آي أرايفد", "مغادرة القطار سبقت الوصول لذا جاءت مع (had left)."),
                p("b1pp2", "She had already learned the words.", "كانت قد تعلمت الكلمات مسبقاً.", "/ʃiː hæd ɔːlˈred.i lɜːrnd ðə wɜːrdz/", "شي هاد أولريدي ليرند ذَ ووردز", "انتبه لمدّ صوت R في (learned) و(words).")
            )
        ),
        lesson(
            id = "b1_past_perfect_cont",
            num = 22,
            cefr = CefrLevel.B1,
            titleAr = "الماضي التام المستمر: Past Perfect Continuous",
            titleEn = "Past Perfect Continuous",
            sumAr = "وصف استمرار فعل لفترة معينة قبل لحظة في الماضي.",
            sumEn = "Ongoing actions before a moment in the past",
            ruleEn = "Subject + had been + Verb-ing",
            ruleAr = "نستخدم (had been + V-ing) لإبراز طول المدة قبل حدوث أمر آخر في الماضي.",
            iconKey = "hourglass",
            phrases = listOf(
                p("b1ppc1", "I had been studying for two hours.", "كنت أدرس لمدة ساعتين متواصلتين.", "/aɪ hæd biːn ˈstʌd.i.ɪŋ fɔːr tuː ˈaʊ.ərz/", "آي هاد بين ستاديينغ فور تو آورز", "حرف H في (hours) صامت وتُنطق (آورز)."),
                p("b1ppc2", "They had been waiting since morning.", "كانوا ينتظرون منذ الصباح.", "/ðeɪ hæd biːn ˈweɪ.tɪŋ sɪns ˈmɔːr.nɪŋ/", "ذي هاد بين ويتينغ سينس مورنينغ", "حرف C في (since) يُنطق سيناً واضحة.")
            )
        ),
        lesson(
            id = "b1_phrasal_verbs",
            num = 23,
            cefr = CefrLevel.B1,
            titleAr = "الأفعال المركبة: Phrasal Verbs",
            titleEn = "Phrasal Verbs",
            sumAr = "تعبيرات يومية شائعة تتكون من فعل وحرف جر يغير معناه.",
            sumEn = "Common expressions for everyday actions",
            ruleEn = "Verb + Particle (look up, give up, find out, turn on)",
            ruleAr = "تعلّم الأفعال المركبة كوحدة واحدة لأن معناها يختلف عن معنى الفعل منفرداً.",
            iconKey = "shuffle",
            phrases = listOf(
                p("b1pv1", "Never give up on your English goal.", "لا تستسلم أبداً لهدفك في الإنجليزية.", "/ˈnev.ər ɡɪv ʌp ɒn jʊr ˈɪŋ.ɡlɪʃ ɡoʊl/", "نيفر غيف أب أون يور إنغليش غول", "(give up) تعني يتوقف عن المحاولة أو يستسلم."),
                p("b1pv2", "Look up new words in your dictionary.", "ابحث عن الكلمات الجديدة في قاموسك.", "/lʊk ʌp njuː wɜːrdz ɪn jʊr ˈdɪk.ʃən.er.i/", "لوك أب نيو ووردز إن يور ديكشنري", "(look up) تعني يبحث عن معنى كلمة أو معلومة.")
            )
        ),
        lesson(
            id = "b1_relative_clauses",
            num = 24,
            cefr = CefrLevel.B1,
            titleAr = "جمل الوصل: Relative Clauses",
            titleEn = "Relative Clauses",
            sumAr = "ربط جملتين لوصف الأشخاص والأماكن والأشياء بدقة.",
            sumEn = "Who, which, that, where",
            ruleEn = "who (people) | which / that (things) | where (places)",
            ruleAr = "(who) للعاقل، (which/that) لغير العاقل، و(where) للمكان.",
            iconKey = "link",
            phrases = listOf(
                p("b1rc1", "Conan is the detective who helps students.", "كونان هو المحقق الذي يساعد الطلاب.", "/ˈkoʊ.nən ɪz ðə dɪˈtek.tɪv huː helps ˈstuː.dənts/", "كونان إز ذَ ديتيكتيف هو هيلبس ستيودنتس", "استخدمنا (who) لأنها تشير لشخص عاقل."),
                p("b1rc2", "This is the app that improves pronunciation.", "هذا هو التطبيق الذي يحسّن النطق.", "/ðɪs ɪz ði æp ðæt ɪmˈpruːvz prəˌnʌn.siˈeɪ.ʃən/", "ذِس إز ذي آب ذات إمبروفز برونانسياشن", "تُنطق (the) بصوت (/ði/) قبل الكلمة المبدوءة بمتحرك مثل (app).")
            )
        ),

        // ==================== B2 UPPER INTERMEDIATE ====================
        lesson(
            id = "b2_cleft_sentences",
            num = 25,
            cefr = CefrLevel.B2,
            titleAr = "جمل التوكيد: Cleft Sentences",
            titleEn = "Cleft Sentences",
            sumAr = "تسليط الضوء وتأكيد جزء معين في الجملة لإبراز أهميته.",
            sumEn = "Emphatic structures",
            ruleEn = "It is [focused part] that...  |  What [subject + verb] is...",
            ruleAr = "نستخدم (It is... that) أو (What... is) لجذب انتباه المستمع إلى المعلومة الأهم.",
            iconKey = "flashlight",
            phrases = listOf(
                p("b2cl1", "It is daily practice that builds fluency.", "إن التدريب اليومي هو ما يبني الطلاقة.", "/ɪt ɪz ˈdeɪ.li ˈpræk.tɪs ðæt bɪldz ˈfluː.ən.si/", "إت إز ديلي براكتس ذات بيلدز فلوينسي", "أكّدنا على (daily practice) بوضعه بعد (It is)."),
                p("b2cl2", "What you need is clear feedback.", "ما تحتاجه حقاً هو تقييم واضح.", "/wʌt juː niːd ɪz klɪr ˈfiːd.bæk/", "وات يو نيد إز كلير فيدباك", "أسلوب طبيعي جداً في المحادثات المهنية.")
            )
        ),
        lesson(
            id = "b2_conditionals",
            num = 26,
            cefr = CefrLevel.B2,
            titleAr = "الشرط الثالث والمختلط: Conditionals",
            titleEn = "Conditionals",
            sumAr = "تخيل نتائج مختلفة لأحداث انتهت في الماضي وربطها بالحاضر.",
            sumEn = "All conditional types",
            ruleEn = "If + had + V3, Subject + would have + V3",
            ruleAr = "الشرط الثالث يصف الندم أو تغير نتيجة في الماضي لم تعد قابلة للتغيير.",
            iconKey = "shuffle",
            phrases = listOf(
                p("b2cd1", "If I had heard you, I would have helped.", "لو كنتُ سمعتك، لكنتُ ساعدتك.", "/ɪf aɪ hæd hɜːrd juː aɪ wʊd hæv helpt/", "إف آي هاد هيرد يو آي وود هاف هيلبت", "في الكلام السريع تُختصر (would have) أحياناً إلى (/wʊdəv/)."),
                p("b2cd2", "If we had started earlier, we would be ready now.", "لو بدأنا أبكر، لكنا جاهزين الآن.", "/ɪf wiː hæd ˈstɑːr.tɪd ˈɜːr.li.ər wiː wʊd biː ˈred.i naʊ/", "إف وي هاد ستارتد إيرلير وي وود بي ريدي ناو", "هذا شرط مختلط يربط ماضياً بحاضر.")
            )
        ),
        lesson(
            id = "b2_quantifiers",
            num = 27,
            cefr = CefrLevel.B2,
            titleAr = "الكميات الدقيقة: Few / Little / None of",
            titleEn = "Few, a few, little, a little, none of",
            sumAr = "التمييز الدقيق بين القليل الكافي والقليل غير الكافي والانعدام.",
            sumEn = "Talking about small or zero amounts",
            ruleEn = "a few / a little (positive: some) | few / little (negative: almost none)",
            ruleAr = "وجود (a) يعطي معنى إيجابياً (قليل يكفي)، وغيابها يعني أن الكمية لا تكاد تكفي.",
            iconKey = "chart",
            phrases = listOf(
                p("b2q1", "We still have a little time to practice.", "لا يزال لدينا بعض الوقت الكافي للتدريب.", "/wiː stɪl hæv ə ˈlɪt.əl taɪm tuː ˈpræk.tɪs/", "وي ستيل هاف أ ليتل تايم تو براكتس", "(a little) مع غير المعدود تعني وقتاً قليلاً لكنه يكفي."),
                p("b2q2", "None of these mistakes were serious.", "لم يكن أيٌّ من هذه الأخطاء خطيراً.", "/nʌn ʌv ðiːz mɪˈsteɪks wɜːr ˈsɪr.i.əs/", "نَن أوف ذيز ميستيكس وير سيريس", "انطق (these) بصوت الذال ومدّ الياء.")
            )
        ),
        lesson(
            id = "b2_future_perfect",
            num = 28,
            cefr = CefrLevel.B2,
            titleAr = "المستقبل التام: Future Perfect Simple",
            titleEn = "Future Perfect Simple",
            sumAr = "وصف عمل سيكون قد اكتمل بحلول نقطة معينة في المستقبل.",
            sumEn = "Completed future actions",
            ruleEn = "Subject + will have + Past Participle (V3)",
            ruleAr = "نستخدم (will have + V3) مع تعبيرات مثل (by next week / by tonight).",
            iconKey = "crystal",
            phrases = listOf(
                p("b2fp1", "By next month, I will have mastered fifty words.", "بحلول الشهر القادم، سأكون قد أتقنت خمسين كلمة.", "/baɪ nekst mʌnθ aɪ wɪl hæv ˈmæs.tərd ˈfɪf.ti wɜːrdz/", "باي نيكست مانث آي ويل هاف ماسترد فيفتي ووردز", "انطق حرف F في (fifty) و(f) بوضوح تام."),
                p("b2fp2", "She will have finished her presentation by noon.", "ستكون قد أنهت عرضها بحلول الظهيرة.", "/ʃiː wɪl hæv ˈfɪn.ɪʃt hɜːr ˌprez.ənˈteɪ.ʃən baɪ nuːn/", "شي ويل هاف فينشت هير برزنتيشن باي نون", "(by + وقت مستقبلي) علامة أساسية للمستقبل التام.")
            )
        ),
        lesson(
            id = "b2_linking_words",
            num = 29,
            cefr = CefrLevel.B2,
            titleAr = "أدوات الربط: Linking Words",
            titleEn = "Linking Words",
            sumAr = "ربط الأفكار للتناقض والسبب والنتيجة بأسلوب متماسك.",
            sumEn = "Connecting ideas",
            ruleEn = "Although / Even though (contrast) | Therefore / As a result (effect)",
            ruleAr = "تمنح أدوات الربط كلامك وتعبيرك سلاسة ومنطقية في النقاشات.",
            iconKey = "link",
            phrases = listOf(
                p("b2lw1", "Although it was difficult, I kept practicing.", "رغم أنه كان صعباً، واصلت التدريب.", "/ɔːlˈðoʊ ɪt wəz ˈdɪf.ɪ.kəlt aɪ kept ˈpræk.tɪs.ɪŋ/", "أولذو إت وز ديفيكلت آي كيبت براكتيسينغ", "حرفا GH في (Although) صامتان تماماً."),
                p("b2lw2", "He practiced daily; therefore, his accent improved.", "تدرب يومياً؛ ولذلك تحسنت لهجته.", "/hiː ˈpræk.tɪst ˈdeɪ.li ˈðer.fɔːr hɪz ˈæk.sent ɪmˈpruːvd/", "هي براكتست ديلي ذيرفور هز أكسنت إمبروفد", "(therefore) تربط السبب بالنتيجة بأسلوب أنيق.")
            )
        ),

        // ==================== C ADVANCED ====================
        lesson(
            id = "c_advanced_conditionals",
            num = 30,
            cefr = CefrLevel.C,
            titleAr = "الشرط المتقدم: Advanced Conditionals",
            titleEn = "Advanced Conditional Structures",
            sumAr = "تراكيب شرطية متقدمة بدون (If) للتعبير البلاغي.",
            sumEn = "Complex 'if' scenarios",
            ruleEn = "Should you need... | Were we to start... | Had I known...",
            ruleAr = "يمكن حذف (If) وتقديم (Had / Were / Should) في الأسلوب الرسمي الراقي.",
            iconKey = "shuffle",
            phrases = listOf(
                p("c_ac1", "Had I known earlier, I would have joined you.", "لو كنت قد علمت أبكر، لانضممت إليكم.", "/hæd aɪ noʊn ˈɜːr.li.ər aɪ wʊd hæv dʒɔɪnd juː/", "هاد آي نون إيرلير آي وود هاف جويند يو", "تذكّر أن حرف K في (known) صامت تماماً."),
                p("c_ac2", "Should you need assistance, please let me know.", "إن احتجت لأي مساعدة، أرجو إعلامي.", "/ʃʊd juː niːd əˈsɪs.təns pliːz let miː noʊ/", "شود يو نيد أسيستنس بليز ليت مي نو", "أسلوب مهذب ورسمي جداً في الرسائل والاجتماعات.")
            )
        ),
        lesson(
            id = "c_inversion",
            num = 31,
            cefr = CefrLevel.C,
            titleAr = "التقديم والتأخير: Inversion",
            titleEn = "Inversion",
            sumAr = "قلب ترتيب الفاعل والفعل لإحداث تأثير بلاغي قوي.",
            sumEn = "Emphatic word order",
            ruleEn = "Negative Adverbial (Not only / Never / Rarely) + Auxiliary + Subject + Verb",
            ruleAr = "عند بدء الجملة بنفي مثل (Not only) أو (Never) نقدم الفعل المساعد على الفاعل.",
            iconKey = "drama",
            phrases = listOf(
                p("c_inv1", "Not only did he speak clearly, but he also listened well.", "لم يتحدث بوضوح فحسب، بل استمع جيداً أيضاً.", "/nɒt ˈoʊn.li dɪd hiː spiːk ˈklɪr.li bʌt hiː ˈɔːl.soʊ ˈlɪs.ənd wel/", "نوت أونلي دِد هي سبيك كليرلي بات هي أولسو لِسند ويل", "قدمنا (did) قبل (he) لبدء الجملة بـ (Not only)."),
                p("c_inv2", "Never have I heard such clear pronunciation.", "لم أسمع قط نطقاً بهذا الوضوح.", "/ˈnev.ər hæv aɪ hɜːrd sʌtʃ klɪr prəˌnʌn.siˈeɪ.ʃən/", "نيفر هاف آي هيرد ساتش كلير برونانسياشن", "التأكيد في البداية يبرز الدهشة والتقدير.")
            )
        ),
        lesson(
            id = "c_modals_deduction",
            num = 32,
            cefr = CefrLevel.C,
            titleAr = "أفعال الاستنتاج: Modals of Deduction",
            titleEn = "Modals of deduction and speculation",
            sumAr = "التعبير عن اليقين والاحتمال والاستنتاج المنطقي كالمحققين.",
            sumEn = "Guesses and assumptions",
            ruleEn = "must have + V3 (certain) | might have + V3 (possible) | can't have + V3 (impossible)",
            ruleAr = "مثالية للتحليل المنطقي: (must have) لليقين، و(might have) للاحتمال.",
            iconKey = "search",
            phrases = listOf(
                p("c_md1", "He must have practiced for months to speak like that.", "لا بد أنه تدرب لأشهر ليتحدث بتلك الطريقة.", "/hiː mʌst hæv ˈpræk.tɪst fɔːr mʌnθs/", "هي ماست هاف براكتست فور مانثس", "(must have + V3) تعبر عن استنتاج منطقي قوي عن الماضي."),
                p("c_md2", "She might have left her notebook at the library.", "ربما تركت دفترها في المكتبة.", "/ʃiː maɪt hæv left hɜːr ˈnoʊt.bʊk æt ðə ˈlaɪ.brer.i/", "شي مايت هاف ليفت هير نوتبوك آت ذَ لايبراري", "انتبه أن حرفي GH في (might) صامتان.")
            )
        ),
        lesson(
            id = "c_spoken_features",
            num = 33,
            cefr = CefrLevel.C,
            titleAr = "أساليب الكلام الطبيعي: Ellipsis & Hedging",
            titleEn = "Spoken Features: Ellipsis and Hedging",
            sumAr = "التحدث بدبلوماسية واختصار طبيعي مثل المتحدثين الأصليين.",
            sumEn = "Diplomatic speech",
            ruleEn = "Hedging: It seems to me / I tend to think | Ellipsis: Ready when you are",
            ruleAr = "نستخدم كلمات التخفيف الدبلوماسية عند إبداء الرأي، ونحذف الكلمات المفهومة من السياق.",
            iconKey = "voice",
            phrases = listOf(
                p("c_sf1", "I tend to think daily speaking works best.", "أميل إلى الاعتقاد بأن التحدث اليومي هو الأنجح.", "/aɪ tend tuː θɪŋk ˈdeɪ.li ˈspiː.kɪŋ wɜːrks best/", "آي تيند تو ثينك ديلي سبيكينغ ووركس بيست", "عبارة (I tend to think) تجعل رأيك أكثر لباقة وهدوءاً."),
                p("c_sf2", "Sounds great! Ready whenever you are.", "يبدو رائعاً! مستعد وقتما تكون مستعداً.", "/saʊndz ɡreɪt ˈred.i wenˈev.ər juː ɑːr/", "ساوندز غريت ريدي وين إيفر يو آر", "حذفنا (That) و(I am) للاختصار الطبيعي في الحوار.")
            )
        )
    )
}
