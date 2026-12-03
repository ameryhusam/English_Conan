package com.example.ui.wordbook

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WordEntity
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily

enum class VocabQuizType {
    IMAGE_TO_WORD,      // Show emoji/image, choose English word
    ENGLISH_TO_ARABIC,  // Show English word, choose Arabic translation
    ARABIC_TO_ENGLISH   // Show Arabic word, choose English word
}

data class VocabQuizQuestion(
    val type: VocabQuizType,
    val englishWord: String,
    val arabicTranslation: String,
    val emoji: String,
    val phonetic: String,
    val options: List<String>,
    val correctAnswer: String
)

@Composable
fun VocabularyQuizDialog(
    words: List<WordEntity>,
    onListen: (String) -> Unit,
    onToggleMastered: (WordEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val questionPool = remember(words) {
        val sourceList = if (words.size >= 4) words else defaultQuizWords
        sourceList.shuffled().take(10).map { w ->
            val type = listOf(VocabQuizType.IMAGE_TO_WORD, VocabQuizType.ENGLISH_TO_ARABIC, VocabQuizType.ARABIC_TO_ENGLISH).random()
            val correctAns = when (type) {
                VocabQuizType.IMAGE_TO_WORD, VocabQuizType.ARABIC_TO_ENGLISH -> w.englishWord
                VocabQuizType.ENGLISH_TO_ARABIC -> w.arabicTranslation
            }
            val distractors = sourceList.filter { it.englishWord != w.englishWord }.shuffled().take(3).map { d ->
                when (type) {
                    VocabQuizType.IMAGE_TO_WORD, VocabQuizType.ARABIC_TO_ENGLISH -> d.englishWord
                    VocabQuizType.ENGLISH_TO_ARABIC -> d.arabicTranslation
                }
            }
            val options = (distractors + correctAns).shuffled()
            VocabQuizQuestion(
                type = type,
                englishWord = w.englishWord,
                arabicTranslation = w.arabicTranslation,
                emoji = getEmojiForWord(w.englishWord),
                phonetic = w.phonetic,
                options = options,
                correctAnswer = correctAns
            )
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(5) }
    var xpEarned by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isAnswerCorrect by remember { mutableStateOf<Boolean?>(null) }
    var quizCompleted by remember { mutableStateOf(false) }

    val currentQ = questionPool.getOrNull(currentIndex)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MagnifierGold)
                    Text("اختبار المفردات المرئي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(hearts) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                        }
                    }
                    Text("XP +$xpEarned", color = MagnifierGold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        },
        text = {
            if (quizCompleted || currentQ == null || hearts <= 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = if (hearts > 0) Icons.Filled.Star else Icons.Filled.Close,
                        contentDescription = null,
                        tint = if (hearts > 0) MagnifierGold else Color(0xFFFF5252),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        text = if (hearts > 0) "أحسنت! أتممت الاختبار بنجاح" else "انتهت قلوب المحاولات!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color.White
                    )
                    Text(
                        text = "مجموع النقاط المكتسبة: +$xpEarned XP\nعدد الأسئلة المجابة: $currentIndex من ${questionPool.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            currentIndex = 0
                            hearts = 5
                            xpEarned = 0
                            selectedOption = null
                            isAnswerCorrect = null
                            quizCompleted = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إعادة الاختبار")
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questionPool.size.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = NeonAqua,
                        trackColor = CosmicSurfaceHigh
                    )

                    Text(
                        text = "السؤال ${currentIndex + 1} من ${questionPool.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHigh),
                        border = BorderStroke(1.dp, CosmicBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            when (currentQ.type) {
                                VocabQuizType.IMAGE_TO_WORD -> {
                                    Surface(
                                        shape = CircleShape,
                                        color = CosmicSurface,
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = currentQ.emoji, fontSize = 36.sp)
                                        }
                                    }
                                    Text(
                                        text = "ما هي الكلمة الإنجليزية المناسبة لهذه الصورة؟",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                VocabQuizType.ENGLISH_TO_ARABIC -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = currentQ.englishWord,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonAqua
                                        )
                                        IconButton(onClick = { onListen(currentQ.englishWord) }) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "استماع", tint = NeonAqua)
                                        }
                                    }
                                    if (currentQ.phonetic.isNotBlank()) {
                                        Text(text = currentQ.phonetic, style = MaterialTheme.typography.labelMedium, fontFamily = PlusJakartaFontFamily)
                                    }
                                    Text(
                                        text = "اختر الترجمة العربية الصحيحة:",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                VocabQuizType.ARABIC_TO_ENGLISH -> {
                                    Text(
                                        text = currentQ.arabicTranslation,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MagnifierGold
                                    )
                                    Text(
                                        text = "اختر الكلمة الإنجليزية المقابلة:",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        currentQ.options.forEach { option ->
                            val isSelected = selectedOption == option
                            val isCorrectOpt = option == currentQ.correctAnswer

                            val btnColor = when {
                                selectedOption == null -> CosmicSurface
                                isCorrectOpt -> ClueEmerald.copy(alpha = 0.35f)
                                isSelected -> Color(0xFFFF5252).copy(alpha = 0.35f)
                                else -> CosmicSurface
                            }

                            val borderColor = when {
                                selectedOption == null -> CosmicBorder
                                isCorrectOpt -> ClueEmerald
                                isSelected -> Color(0xFFFF5252)
                                else -> CosmicBorder
                            }

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = btnColor),
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            ) {
                                TextButton(
                                    onClick = {
                                        if (selectedOption == null) {
                                            selectedOption = option
                                            val correct = option == currentQ.correctAnswer
                                            isAnswerCorrect = correct
                                            if (correct) {
                                                xpEarned += 15
                                            } else {
                                                hearts--
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = PlusJakartaFontFamily,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedOption != null) {
                        Button(
                            onClick = {
                                if (currentIndex + 1 < questionPool.size && hearts > 0) {
                                    currentIndex++
                                    selectedOption = null
                                    isAnswerCorrect = null
                                } else {
                                    quizCompleted = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ClueEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (currentIndex + 1 < questionPool.size) "السؤال التالي ➔" else "إنهاء الاختبار 🎉",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

private fun getEmojiForWord(word: String): String {
    return when (word.lowercase().trim()) {
        "apple" -> "🍎"
        "banana" -> "🍌"
        "book" -> "📖"
        "notebook" -> "📓"
        "pen" -> "🖊️"
        "pencil" -> "✏️"
        "cat" -> "🐱"
        "dog" -> "🐶"
        "car" -> "🚗"
        "bus" -> "🚌"
        "water" -> "💧"
        "coffee" -> "☕"
        "tea" -> "🍵"
        "phone", "mobile", "smartphone" -> "📱"
        "computer", "laptop" -> "💻"
        "clock", "watch" -> "⏰"
        "flower" -> "🌸"
        "tree" -> "🌳"
        "house", "home" -> "🏠"
        "school" -> "🏫"
        "sun" -> "☀️"
        "umbrella" -> "☂️"
        "key" -> "🔑"
        "money", "coin" -> "🪙"
        "shirt" -> "👕"
        "shoe" -> "👟"
        "hat", "cap" -> "🧢"
        "glasses" -> "👓"
        "detective" -> "🕵️"
        "food" -> "🍲"
        "music" -> "🎵"
        else -> "💡"
    }
}

private val defaultQuizWords = listOf(
    WordEntity(englishWord = "apple", arabicTranslation = "تفاحة", phonetic = "/ˈæp.əl/", partOfSpeech = "اسم", exampleEnglish = "An apple a day.", exampleArabic = "تفاحة في اليوم.", source = "DEFAULT"),
    WordEntity(englishWord = "book", arabicTranslation = "كتاب", phonetic = "/bʊk/", partOfSpeech = "اسم", exampleEnglish = "I read a book.", exampleArabic = "أقرأ كتاباً.", source = "DEFAULT"),
    WordEntity(englishWord = "cat", arabicTranslation = "قطة", phonetic = "/kæt/", partOfSpeech = "اسم", exampleEnglish = "The cat sleeps.", exampleArabic = "القطة نائمة.", source = "DEFAULT"),
    WordEntity(englishWord = "car", arabicTranslation = "سيارة", phonetic = "/kɑːr/", partOfSpeech = "اسم", exampleEnglish = "A blue car.", exampleArabic = "سيارة زرقاء.", source = "DEFAULT"),
    WordEntity(englishWord = "water", arabicTranslation = "ماء", phonetic = "/ˈwɔː.tər/", partOfSpeech = "اسم", exampleEnglish = "Drink water.", exampleArabic = "اشرب ماء.", source = "DEFAULT"),
    WordEntity(englishWord = "phone", arabicTranslation = "هاتف", phonetic = "/foʊn/", partOfSpeech = "اسم", exampleEnglish = "My phone is here.", exampleArabic = "هاتفي هنا.", source = "DEFAULT"),
    WordEntity(englishWord = "coffee", arabicTranslation = "قهوة", phonetic = "/ˈkɒf.i/", partOfSpeech = "اسم", exampleEnglish = "Morning coffee.", exampleArabic = "قهوة الصباح.", source = "DEFAULT"),
    WordEntity(englishWord = "clock", arabicTranslation = "ساعة حائط", phonetic = "/klɒk/", partOfSpeech = "اسم", exampleEnglish = "The clock shows nine.", exampleArabic = "الساعة تشير للتاسعة.", source = "DEFAULT"),
    WordEntity(englishWord = "flower", arabicTranslation = "زهرة", phonetic = "/ˈflaʊ.ər/", partOfSpeech = "اسم", exampleEnglish = "Red flower.", exampleArabic = "زهرة حمراء.", source = "DEFAULT"),
    WordEntity(englishWord = "detective", arabicTranslation = "محقق", phonetic = "/dɪˈtek.tɪv/", partOfSpeech = "اسم", exampleEnglish = "Clever detective.", exampleArabic = "محقق ذكي.", source = "DEFAULT")
)
