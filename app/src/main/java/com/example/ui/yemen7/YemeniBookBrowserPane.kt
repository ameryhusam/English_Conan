package com.example.ui.yemen7

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.YemeniBookType
import com.example.ui.theme.BowtieCrimson
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YemeniBookBrowserPane(
    state: YemeniTutorUiState,
    onSwitchBook: (YemeniBookType) -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onJumpToPage: (Int) -> Unit,
    onSpeakEnglish: (String) -> Unit,
    onPracticeEnglish: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var zoomed by remember { mutableStateOf(false) }
    var showTableOfContentsDialog by remember { mutableStateOf(false) }

    // Vertical sub-tabs inside lesson view: 0 = Explanation, 1 = Quiz & Tenses, 2 = Vocab & Pronunciation
    var lessonSubTab by remember(state.currentPdfPage, state.selectedBookType) { mutableIntStateOf(0) }

    // Quiz selection state with randomized options
    var selectedQuizOption by remember(state.currentPdfPage, state.selectedBookType) { mutableStateOf<String?>(null) }
    var quizAnsweredCorrectly by remember(state.currentPdfPage, state.selectedBookType) { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Book Switcher & Table of Contents Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            YemeniBookType.entries.forEach { bookType ->
                FilterChip(
                    selected = state.selectedBookType == bookType,
                    onClick = { onSwitchBook(bookType) },
                    label = {
                        Text(
                            text = if (bookType == YemeniBookType.PUPIL_BOOK) "كتاب الطالب" else "كتاب النشاط",
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("book_switch_${bookType.name.lowercase()}")
                )
            }

            OutlinedButton(
                onClick = { showTableOfContentsDialog = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("open_toc_dialog_button")
            ) {
                Icon(Icons.Filled.List, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("الفهرس")
            }
        }

        // Page Navigation Controls
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CosmicSurface,
            border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onPreviousPage,
                        enabled = state.currentPdfPage > 1,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("book_prev_page_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "السابق")
                        Text("السابق")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "صفحة ${state.currentPdfPage} من ${state.totalPdfPages}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MagnifierGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الوحدة ${state.currentPageGuide.unitNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAqua
                        )
                    }

                    OutlinedButton(
                        onClick = onNextPage,
                        enabled = state.currentPdfPage < state.totalPdfPages,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("book_next_page_button")
                    ) {
                        Text("التالي")
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "التالي")
                    }
                }

                // Quick Jump to Any Unit's Exact Page
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { zoomed = !zoomed },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (zoomed) Icons.Filled.ZoomOut else Icons.Filled.ZoomIn,
                            contentDescription = if (zoomed) "تصغير الصفحة" else "تكبير الصفحة",
                            tint = NeonAqua
                        )
                    }
                    state.units.forEach { u ->
                        val targetPage = if (state.selectedBookType == YemeniBookType.PUPIL_BOOK) {
                            u.pupilStartPdfPage
                        } else {
                            u.workbookStartPdfPage
                        }
                        AssistChip(
                            onClick = { onJumpToPage(targetPage) },
                            label = { Text("وحدة ${u.unitNumber}") }
                        )
                    }
                }
            }
        }

        // Native PdfRenderer Book Page Canvas
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, MagnifierGold.copy(alpha = 0.65f)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            when {
                state.isLoadingPage -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = BowtieCrimson)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "جاري فتح الصفحة من مجلد books…",
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                state.pageError != null -> {
                    Text(
                        text = state.pageError,
                        color = BowtieCrimson,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
                state.pageBitmap != null -> {
                    val bmp = state.pageBitmap
                    val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (zoomed) Modifier.horizontalScroll(rememberScrollState()) else Modifier
                            )
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "صفحة ${state.currentPdfPage} من الكتاب",
                            contentScale = ContentScale.Fit,
                            modifier = if (zoomed) {
                                Modifier
                                    .width(580.dp)
                                    .aspectRatio(aspect)
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(aspect)
                            }
                        )
                    }
                }
            }
        }

        // =====================================================================
        // DIRECTLY BELOW BOOK PAGE: Vertical Interactive Tabs & Lesson Study Card
        // =====================================================================
        val guide = state.currentPageGuide
        val correctAns = guide.keyWords.firstOrNull()?.second ?: "فهم وتطبيق القواعد والمفردات"
        
        // Robust randomization for quiz options to ensure answers are challenging and not obvious
        val randomizedQuizOptions = remember(guide.pdfPageNumber, state.selectedBookType) {
            val distractorPool = listOf(
                "الماضي البسيط مع الأفعال الشاذة",
                "المضارع المستمر والتعبير عن اللحظة الحالية",
                "استخدام has got للمفرد و have got للجمع",
                "أدوات النكرة a و an وحروف الجر in/on/under",
                "تكوين الأسئلة بـ Do / Does و How many",
                "التعرف على الأبجدية والأرقام والتحيات"
            )
            val filteredDistractors = distractorPool.filter { it != correctAns }.shuffled().take(3)
            (filteredDistractors + correctAns).shuffled()
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHigh),
            border = BorderStroke(1.5.dp, ElectricBlue.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("conan_interactive_study_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header with Conan Avatar & Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.conan_mentor_avatar_1796055548900),
                        contentDescription = "أستاذك الخصوصي كونان",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF8EE))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MagnifierGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "مُذكّرة الأستاذ كونان التفاعلية للدرس",
                                style = MaterialTheme.typography.labelLarge,
                                color = MagnifierGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = guide.pageTitleArabic,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Vertical / Segmented Navigation Tabs inside the study card
                ScrollableTabRow(
                    selectedTabIndex = lessonSubTab,
                    containerColor = CosmicSurface,
                    edgePadding = 0.dp
                ) {
                    Tab(
                        selected = lessonSubTab == 0,
                        onClick = { lessonSubTab = 0 },
                        text = { Text("💡 1. شرح الأساسيات", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("lesson_tab_explanation")
                    )
                    Tab(
                        selected = lessonSubTab == 1,
                        onClick = { lessonSubTab = 1 },
                        text = { Text("🧠 2. أسئلة وبناء الجمل والأزمنة", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("lesson_tab_quiz")
                    )
                    Tab(
                        selected = lessonSubTab == 2,
                        onClick = { lessonSubTab = 2 },
                        text = { Text("🔊 3. المفردات والنطق والترجمة", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("lesson_tab_vocab")
                    )
                }

                // Sub-tab Content
                when (lessonSubTab) {
                    0 -> {
                        // Explanation & Grammar Fundamentals
                        Surface(
                            color = CosmicSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CosmicBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "📖 شرح القواعد والأهداف التعليمية للدرس:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonAqua,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = guide.tutorExplanationArabic,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                                if (guide.spokenExamples.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "أمثلة نموذجية من الكتاب:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MagnifierGold
                                    )
                                    guide.spokenExamples.forEach { ex ->
                                        Text(
                                            text = "• $ex",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = PlusJakartaFontFamily,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Interactive Quiz & Tenses Practice (Randomized, challenging options)
                        Surface(
                            color = CosmicSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MagnifierGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Quiz, contentDescription = null, tint = MagnifierGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "تحدي فهم الدرس وبناء الجمل:",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MagnifierGold
                                    )
                                }

                                Text(
                                    text = "اختر الإجابة الأدق لقياس استيعابك لقواعد وأهداف صفحة ${guide.pdfPageNumber}:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    randomizedQuizOptions.forEach { opt ->
                                        val isSelected = selectedQuizOption == opt
                                        val isCorrectOpt = opt == correctAns

                                        val bg = when {
                                            selectedQuizOption == null -> CosmicSurfaceHigh
                                            isCorrectOpt -> ClueEmerald.copy(alpha = 0.35f)
                                            isSelected -> Color(0xFFFF5252).copy(alpha = 0.35f)
                                            else -> CosmicSurfaceHigh
                                        }
                                        val borderCol = when {
                                            selectedQuizOption == null -> CosmicBorder
                                            isCorrectOpt -> ClueEmerald
                                            isSelected -> Color(0xFFFF5252)
                                            else -> CosmicBorder
                                        }

                                        Surface(
                                            color = bg,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, borderCol),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            TextButton(
                                                onClick = {
                                                    if (selectedQuizOption == null) {
                                                        selectedQuizOption = opt
                                                        quizAnsweredCorrectly = (opt == correctAns)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                            ) {
                                                Text(
                                                    text = opt,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontFamily = PlusJakartaFontFamily,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = selectedQuizOption != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (quizAnsweredCorrectly == true) Icons.Filled.CheckCircle else Icons.Filled.HelpOutline,
                                            contentDescription = null,
                                            tint = if (quizAnsweredCorrectly == true) ClueEmerald else Color(0xFFFF5252),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (quizAnsweredCorrectly == true) "إجابة صحيحة! لقد أتقنت هدف الدرس (+15 XP)" else "إجابة خاطئة. راجع الشرح وحاول مرة أخرى!",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (quizAnsweredCorrectly == true) ClueEmerald else Color(0xFFFF5252),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Vocab, Pronunciation & Translation Activities
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "🔤 مفردات وقاموس الدرس (حفظ وترجمة ونطق):",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonAqua,
                                fontWeight = FontWeight.Bold
                            )
                            if (guide.keyWords.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    guide.keyWords.forEach { (en, ar) ->
                                        AssistChip(
                                            onClick = { onSpeakEnglish(en) },
                                            label = {
                                                Text(
                                                    text = "$en = $ar",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontFamily = PlusJakartaFontFamily
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp), tint = NeonAqua)
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "🎤 التدرب على النطق والتقييم الفوري:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MagnifierGold,
                                fontWeight = FontWeight.Bold
                            )
                            guide.spokenExamples.forEach { example ->
                                Surface(
                                    color = CosmicSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = example,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = PlusJakartaFontFamily,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onSpeakEnglish(example) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "استماع للمثال",
                                                tint = NeonAqua
                                            )
                                        }
                                        Button(
                                            onClick = { onPracticeEnglish(example) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Mic,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("تقييم النطق")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // =====================================================================
    // Table of Contents Quick Navigation Dialog ("فهرس محتويات الكتاب")
    // =====================================================================
    if (showTableOfContentsDialog) {
        AlertDialog(
            onDismissRequest = { showTableOfContentsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.List, contentDescription = null, tint = MagnifierGold)
                    Text("فهرس وحدات ودروس الكتاب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .horizontalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "اختر الوحدة للانتقال السريع إلى صفحتها الأساسية:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    state.units.forEach { u ->
                        val targetPage = if (state.selectedBookType == YemeniBookType.PUPIL_BOOK) {
                            u.pupilStartPdfPage
                        } else {
                            u.workbookStartPdfPage
                        }
                        Surface(
                            color = CosmicSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CosmicBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            TextButton(
                                onClick = {
                                    onJumpToPage(targetPage)
                                    showTableOfContentsDialog = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "الوحدة ${u.unitNumber}: ${u.titleArabic}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${u.titleEnglish} • ص ${u.pupilBookPageRange}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonAqua
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTableOfContentsDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}
