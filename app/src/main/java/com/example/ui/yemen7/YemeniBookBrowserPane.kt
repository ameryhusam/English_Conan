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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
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
import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.ui.theme.BowtieCrimson
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.ClueRed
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
    onSelectExerciseOption: (String, String) -> Unit,
    onTypedMissingChange: (String, String) -> Unit,
    onCheckExercise: (YemeniExercise) -> Unit,
    onStartDuolingoLesson: (YemeniLessonSection, Int) -> Unit,
    onOpenFullUnitExercises: () -> Unit,
    onOpenUnitVocab: () -> Unit,
    modifier: Modifier = Modifier
) {
    var zoomed by remember { mutableStateOf(false) }
    var showTableOfContentsDialog by remember { mutableStateOf(false) }

    // 0 = Interactive Duolingo-style Lesson Explanation, 1 = Real Book/Workbook Exercises ("تمارين الدرس"), 2 = Lesson Vocab & Pronunciation
    var lessonSubTab by remember(state.currentPdfPage, state.selectedBookType) { mutableIntStateOf(0) }
    // Interactive micro-lesson stepper inside Tab 0 (0 = Rule & Examples, 1 = Mini Concept Check, 2 = Quick Vocab Match)
    var duoConceptStep by remember(state.currentPdfPage, state.selectedBookType) { mutableIntStateOf(0) }
    var selectedMiniCheckOption by remember(state.currentPdfPage, state.selectedBookType) { mutableStateOf<String?>(null) }

    val guide = state.currentPageGuide
    val matchedUnit: YemeniUnit? = remember(guide.unitNumber, state.units) {
        if (guide.unitNumber in 1..8) state.units.firstOrNull { it.unitNumber == guide.unitNumber } else null
    }
    val matchedSection: YemeniLessonSection? = remember(guide, matchedUnit) {
        if (matchedUnit == null) null
        else YemeniCurriculumCatalog.findSectionForPage(guide) ?: matchedUnit.sections.firstOrNull()
    }
    val lessonExercises: List<YemeniExercise> = remember(matchedUnit, guide.lessonId) {
        when {
            matchedUnit == null -> emptyList()
            guide.lessonId != null -> {
                matchedUnit.workbookExercises.filter { it.lessonId == guide.lessonId }
                    .ifEmpty { matchedUnit.workbookExercises.take(6) }
            }
            else -> matchedUnit.workbookExercises.take(6)
        }
    }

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
                        val subtitleLabel = if (guide.unitNumber in 1..8) {
                            "الوحدة ${guide.unitNumber}"
                        } else {
                            "فهرس / غلاف الكتاب"
                        }
                        Text(
                            text = subtitleLabel,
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

                // Quick Jump to Any Unit's Exact Content Page (Never TOC)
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

        // Front-Matter / Official TOC helper banner (e.g. if user explicitly browses to page 1..3)
        if (guide.unitNumber == 0) {
            val firstContentPage = if (state.selectedBookType == YemeniBookType.PUPIL_BOOK) 4 else 3
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ElectricBlue.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, NeonAqua.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = guide.pageTitleArabic,
                            style = MaterialTheme.typography.labelLarge,
                            color = MagnifierGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "هذه الصفحة للتصفح فقط. ابدأ الدرس الأول من ص $firstContentPage أو اختر درساً من الفهرس.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onJumpToPage(firstContentPage) },
                        colors = ButtonDefaults.buttonColors(containerColor = ClueEmerald),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("jump_to_unit1_lesson1_btn")
                    ) {
                        Text("الدرس 1")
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
        // DIRECTLY BELOW BOOK PAGE: Duolingo Interactive Explanation + Real Lesson Exercises + Vocab
        // =====================================================================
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

                // Sub-tabs directly below the book page
                ScrollableTabRow(
                    selectedTabIndex = lessonSubTab,
                    containerColor = CosmicSurface,
                    edgePadding = 0.dp
                ) {
                    Tab(
                        selected = lessonSubTab == 0,
                        onClick = { lessonSubTab = 0 },
                        text = { Text("💡 1. شرح الدرس (دولينجو)", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("lesson_tab_explanation")
                    )
                    Tab(
                        selected = lessonSubTab == 1,
                        onClick = { lessonSubTab = 1 },
                        text = {
                            val countSuffix = if (lessonExercises.isNotEmpty()) " (${lessonExercises.size})" else ""
                            Text("📝 2. تمارين الدرس$countSuffix", fontWeight = FontWeight.Bold)
                        },
                        modifier = Modifier.testTag("lesson_tab_exercises")
                    )
                    Tab(
                        selected = lessonSubTab == 2,
                        onClick = { lessonSubTab = 2 },
                        text = { Text("🔊 3. المفردات والنطق", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("lesson_tab_vocab")
                    )
                }

                when (lessonSubTab) {
                    0 -> {
                        // Duolingo-Style Step-by-Step Interactive Lesson Explanation inside the page
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (guide.unitNumber == 0) {
                                Surface(
                                    color = CosmicSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, CosmicBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = guide.tutorExplanationArabic,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White
                                        )
                                        Button(
                                            onClick = {
                                                onJumpToPage(if (state.selectedBookType == YemeniBookType.PUPIL_BOOK) 4 else 3)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = ClueEmerald),
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Text("ابدأ الدرس الأول مباشرة")
                                        }
                                    }
                                }
                            } else {
                                // Interactive 3-Step Duolingo Progress Pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        0 to "1. القاعدة والأمثلة",
                                        1 to "2. تحقق من فهمك",
                                        2 to "3. إتقان المفردات"
                                    ).forEach { (stepIdx, label) ->
                                        FilterChip(
                                            selected = duoConceptStep == stepIdx,
                                            onClick = { duoConceptStep = stepIdx },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                when (duoConceptStep) {
                                    0 -> {
                                        // Step 1: Interactive Rule Card + Listen to Examples
                                        Surface(
                                            color = CosmicSurface,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "🎯 الفكرة الأساسية في هذه الصفحة:",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = NeonAqua,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = guide.tutorExplanationArabic,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Color.White
                                                )
                                                if (matchedSection != null && matchedSection.conanTipArabic.isNotBlank()) {
                                                    Surface(
                                                        color = ElectricBlue.copy(alpha = 0.18f),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            text = "💡 نصيحة كونان: ${matchedSection.conanTipArabic}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MagnifierGold,
                                                            modifier = Modifier.padding(10.dp)
                                                        )
                                                    }
                                                }
                                                guide.spokenExamples.forEach { ex ->
                                                    Surface(
                                                        color = CosmicSurfaceHigh,
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = ex,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                fontFamily = PlusJakartaFontFamily,
                                                                color = NeonAqua,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            IconButton(
                                                                onClick = { onSpeakEnglish(ex) },
                                                                modifier = Modifier.minimumInteractiveComponentSize()
                                                            ) {
                                                                Icon(
                                                                    Icons.AutoMirrored.Filled.VolumeUp,
                                                                    contentDescription = "استماع للمثال",
                                                                    tint = NeonAqua
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                Button(
                                                    onClick = { duoConceptStep = 1 },
                                                    colors = ButtonDefaults.buttonColors(containerColor = ClueEmerald),
                                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                                ) {
                                                    Text("فهمت القاعدة ← اختبر فهمي الآن", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }

                                    1 -> {
                                        // Step 2: Real Check Question from the Lesson's Workbook Drills
                                        val quickCheckEx = lessonExercises.firstOrNull {
                                            it.type == com.example.domain.model.YemeniExerciseType.GRAMMAR_MCQ ||
                                                it.type == com.example.domain.model.YemeniExerciseType.VOCAB_OR_PHONICS ||
                                                it.type == com.example.domain.model.YemeniExerciseType.COMPLETE_DIALOGUE
                                        } ?: lessonExercises.firstOrNull()

                                        Surface(
                                            color = CosmicSurface,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, MagnifierGold.copy(alpha = 0.55f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (quickCheckEx == null) {
                                                    Text(
                                                        text = "أكمل دراسة الأمثلة ثم انتقل لتبويب «تمارين الدرس».",
                                                        color = Color.White
                                                    )
                                                } else {
                                                    Text(
                                                        text = "⚡ تحقق سريع بنمط دولينجو (${quickCheckEx.promptArabic})",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MagnifierGold,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    if (quickCheckEx.dialogueLines.isNotEmpty()) {
                                                        quickCheckEx.dialogueLines.forEach { (sp, line) ->
                                                            Text(
                                                                text = "$sp: $line",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                fontFamily = PlusJakartaFontFamily,
                                                                color = NeonAqua
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = quickCheckEx.questionEnglish,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontFamily = PlusJakartaFontFamily,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    val randomizedOpts = remember(quickCheckEx.id) {
                                                        quickCheckEx.options.shuffled()
                                                    }
                                                    randomizedOpts.forEach { opt ->
                                                        val picked = selectedMiniCheckOption == opt
                                                        val isRight = opt == quickCheckEx.correctAnswer
                                                        val col = when {
                                                            selectedMiniCheckOption == null -> CosmicSurfaceHigh
                                                            isRight -> ClueEmerald.copy(alpha = 0.35f)
                                                            picked -> ClueRed.copy(alpha = 0.35f)
                                                            else -> CosmicSurfaceHigh
                                                        }
                                                        Surface(
                                                            onClick = {
                                                                if (selectedMiniCheckOption == null) {
                                                                    selectedMiniCheckOption = opt
                                                                    if (isRight) onSpeakEnglish(opt)
                                                                }
                                                            },
                                                            color = col,
                                                            shape = RoundedCornerShape(10.dp),
                                                            border = BorderStroke(
                                                                1.dp,
                                                                if (selectedMiniCheckOption != null && isRight) ClueEmerald else CosmicBorder
                                                            ),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .minimumInteractiveComponentSize()
                                                        ) {
                                                            Text(
                                                                text = opt,
                                                                fontFamily = PlusJakartaFontFamily,
                                                                color = Color.White,
                                                                modifier = Modifier.padding(12.dp)
                                                            )
                                                        }
                                                    }
                                                    AnimatedVisibility(visible = selectedMiniCheckOption != null) {
                                                        val ok = selectedMiniCheckOption == quickCheckEx.correctAnswer
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.HelpOutline,
                                                                contentDescription = null,
                                                                tint = if (ok) ClueEmerald else ClueRed
                                                            )
                                                            Text(
                                                                text = if (ok) "ممتاز! ${quickCheckEx.explanationArabic}" else "الصواب: ${quickCheckEx.correctAnswer} — ${quickCheckEx.explanationArabic}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = if (ok) ClueEmerald else Color.White
                                                            )
                                                        }
                                                    }
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedButton(
                                                        onClick = { duoConceptStep = 2 },
                                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                                    ) {
                                                        Text("الخطوة 3: المفردات")
                                                    }
                                                    Button(
                                                        onClick = { lessonSubTab = 1 },
                                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                                    ) {
                                                        Text("تمارين الدرس (${lessonExercises.size})")
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    else -> {
                                        // Step 3: Interactive Vocabulary & Full Duolingo Mode Launcher
                                        Surface(
                                            color = CosmicSurface,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, NeonAqua.copy(alpha = 0.55f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Text(
                                                    text = "🔤 اضغط على أي كلمة لسماع نطقها وحفظ ترجمتها:",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = NeonAqua,
                                                    fontWeight = FontWeight.Bold
                                                )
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
                                        }
                                    }
                                }

                                if (matchedSection != null) {
                                    Button(
                                        onClick = { onStartDuolingoLesson(matchedSection, matchedUnit?.unitNumber ?: 1) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ClueEmerald),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("start_duolingo_from_book_btn")
                                    ) {
                                        Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("فتح جلسة دولينجو التفاعلية الكاملة لهذا الدرس", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Tab 2: "تمارين الدرس" — Real Book & Workbook Exercises for the Active Page/Lesson
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Quiz, contentDescription = null, tint = MagnifierGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (matchedSection != null) {
                                            "تمارين ${matchedSection.titleArabic} (${lessonExercises.size})"
                                        } else {
                                            "تمارين الدرس من الكتاب والنشاط"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MagnifierGold
                                    )
                                }
                            }

                            if (lessonExercises.isEmpty()) {
                                Surface(
                                    color = CosmicSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, CosmicBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "هذه صفحة فهرس أو ملخص كلمات لا ترتبط بتمرين منفرد. اختر وحدة أو درساً من الفهرس لحل التمارين الشاملة.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White
                                        )
                                        OutlinedButton(
                                            onClick = onOpenFullUnitExercises,
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Text("عرض جميع تمارين الوحدة")
                                        }
                                    }
                                }
                            } else {
                                lessonExercises.forEach { exercise ->
                                    InteractiveExamExerciseCard(
                                        exercise = exercise,
                                        selectedOption = state.selectedAnswers[exercise.id],
                                        typedMissingAnswer = state.typedMissingAnswers[exercise.id],
                                        isChecked = exercise.id in state.checkedExerciseIds,
                                        onSelectOption = { opt -> onSelectExerciseOption(exercise.id, opt) },
                                        onTypedMissingChange = { typed -> onTypedMissingChange(exercise.id, typed) },
                                        onCheck = { onCheckExercise(exercise) },
                                        onSpeak = onSpeakEnglish
                                    )
                                }
                                OutlinedButton(
                                    onClick = onOpenFullUnitExercises,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("open_all_unit_exercises_from_book_btn")
                                ) {
                                    Text("فتح بنك التمارين الكامل للوحدة (${matchedUnit?.workbookExercises?.size ?: lessonExercises.size} تمرين)")
                                }
                            }
                        }
                    }

                    else -> {
                        // Tab 3: Vocab, Pronunciation & Lesson Dictionary Link
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "🔤 مفردات هذه الصفحة (اضغط للاستماع):",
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
                            if (matchedUnit != null) {
                                OutlinedButton(
                                    onClick = onOpenUnitVocab,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("open_unit_vocab_from_book_btn")
                                ) {
                                    Text("فتح قاموس ومفردات الوحدة كاملة (${matchedUnit.vocabulary.size} مفردة)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // =====================================================================
    // Table of Contents Quick Navigation Dialog ("فهرس الكتاب والدروس")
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.selectedBookType == YemeniBookType.PUPIL_BOOK) {
                        item(key = "toc_official_page") {
                            Surface(
                                color = ElectricBlue.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NeonAqua.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                TextButton(
                                    onClick = {
                                        onJumpToPage(3)
                                        showTableOfContentsDialog = false
                                    },
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "📄 عرض صفحة الفهرس الأصلية في الكتاب (ص 3)",
                                        color = NeonAqua,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    items(state.units, key = { it.unitNumber }) { u ->
                        val targetPage = if (state.selectedBookType == YemeniBookType.PUPIL_BOOK) {
                            u.pupilStartPdfPage
                        } else {
                            u.workbookStartPdfPage
                        }
                        Surface(
                            color = CosmicSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CosmicBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = {
                                        onJumpToPage(targetPage)
                                        showTableOfContentsDialog = false
                                    },
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "الوحدة ${u.unitNumber}: ${u.titleArabic}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MagnifierGold
                                        )
                                        Text(
                                            text = if (state.selectedBookType == YemeniBookType.PUPIL_BOOK) {
                                                "${u.titleEnglish} • ${u.pupilBookPageRange} (PDF ص $targetPage)"
                                            } else {
                                                "${u.titleEnglish} • ${u.workbookPageRange} (PDF ص $targetPage)"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonAqua
                                        )
                                    }
                                }
                                u.sections.forEachIndexed { idx, sec ->
                                    val approxPage = findPdfPageForSection(state.selectedBookType, sec.id, targetPage + idx)
                                    TextButton(
                                        onClick = {
                                            onJumpToPage(approxPage)
                                            showTableOfContentsDialog = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "• ${sec.titleArabic} (PDF ص $approxPage)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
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

private fun findPdfPageForSection(
    bookType: YemeniBookType,
    sectionId: String,
    fallbackPage: Int
): Int {
    val maxPage = if (bookType == YemeniBookType.PUPIL_BOOK) 65 else 85
    val startSearch = if (bookType == YemeniBookType.PUPIL_BOOK) 4 else 3
    for (p in startSearch..maxPage) {
        val g = YemeniCurriculumCatalog.explainBookPage(bookType, p)
        if (g.lessonId == sectionId) return p
    }
    return fallbackPage.coerceIn(startSearch, maxPage)
}
