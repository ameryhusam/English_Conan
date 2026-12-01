package com.example.ui.yemen7

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem
import com.example.speech.SpeechListenState
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.PronunciationReportCard
import com.example.ui.components.SpeechMicButton
import com.example.ui.theme.BowtieCrimson
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.ClueEmeraldContainer
import com.example.ui.theme.ClueRed
import com.example.ui.theme.ClueRedContainer
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YemeniTutorScreen(
    viewModel: YemeniTutorViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            viewModel.toggleMicListening()
        }
    }

    LaunchedEffect(state.noticeMessage) {
        val msg = state.noticeMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearNotice()
        }
    }

    val unit = state.selectedUnit

    CosmicBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SnackbarHost(hostState = snackbarHostState)
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    YemeniTutorHeaderCard(
                        unit = unit,
                        bestScore = state.progressByUnit[unit.id]?.bestScore ?: 0,
                        onOpenPupilBook = { viewModel.openBookAtCurrentUnit(YemeniBookType.PUPIL_BOOK) },
                        onOpenWorkbook = { viewModel.openBookAtCurrentUnit(YemeniBookType.WORKBOOK) }
                    )
                }

                // Unit Selector (1 to 8)
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.units, key = { it.unitNumber }) { item ->
                            val selected = item.unitNumber == unit.unitNumber
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.selectUnit(item.unitNumber) },
                                label = {
                                    Text("الوحدة ${item.unitNumber}", fontWeight = FontWeight.SemiBold)
                                },
                                modifier = Modifier.testTag("yemen_unit_chip_${item.unitNumber}")
                            )
                        }
                    }
                }

                // Mode Tabs (Lessons / PDF Book Browser / Workbook Exercises / Vocabulary)
                item {
                    TabRow(
                        selectedTabIndex = state.activeTab.ordinal,
                        containerColor = CosmicSurface,
                        contentColor = NeonAqua
                    ) {
                        YemeniTutorTab.entries.forEach { tab ->
                            Tab(
                                selected = state.activeTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                text = {
                                    Text(
                                        text = tab.labelArabic,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.testTag("yemen_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                when (state.activeTab) {
                    YemeniTutorTab.LESSONS -> {
                        item {
                            GrammarSummaryCard(unit = unit)
                        }
                        items(unit.sections, key = { it.id }) { section ->
                            YemeniSectionCard(
                                section = section,
                                onSpeak = { text, slow -> viewModel.speakEnglish(text, slow) },
                                onPractice = { text -> viewModel.startPractice(text) }
                            )
                        }
                    }

                    YemeniTutorTab.BOOK -> {
                        item {
                            YemeniBookBrowserPane(
                                state = state,
                                onSwitchBook = { viewModel.switchBookType(it) },
                                onPreviousPage = { viewModel.goToPreviousPage() },
                                onNextPage = { viewModel.goToNextPage() },
                                onJumpToPage = { viewModel.jumpToPage(it) },
                                onSpeakEnglish = { viewModel.speakEnglish(it) },
                                onPracticeEnglish = { viewModel.startPractice(it) }
                            )
                        }
                    }

                    YemeniTutorTab.WORKBOOK -> {
                        item {
                            val checkedCount = unit.workbookExercises.count { it.id in state.checkedExerciseIds }
                            val correctCount = unit.workbookExercises.count {
                                it.id in state.checkedExerciseIds && state.selectedAnswers[it.id] == it.correctAnswer
                            }
                            Surface(
                                color = CosmicSurfaceHigh,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "تمارين كتاب النشاط (${unit.workbookPageRange}) • الصحيحة: $correctCount / ${unit.workbookExercises.size} (تم التحقق: $checkedCount)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MagnifierGold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        items(unit.workbookExercises, key = { it.id }) { exercise ->
                            WorkbookExerciseCard(
                                exercise = exercise,
                                selectedOption = state.selectedAnswers[exercise.id],
                                isChecked = exercise.id in state.checkedExerciseIds,
                                onSelectOption = { opt -> viewModel.selectExerciseOption(exercise.id, opt) },
                                onCheck = { viewModel.checkExercise(exercise) },
                                onSpeak = { viewModel.speakEnglish(exercise.correctAnswer) }
                            )
                        }
                    }

                    YemeniTutorTab.VOCABULARY -> {
                        items(unit.vocabulary, key = { "${unit.id}_${it.english}" }) { vocab ->
                            YemeniVocabCard(
                                item = vocab,
                                isSaved = vocab.english.lowercase() in state.savedWordSet,
                                onSpeak = { slow -> viewModel.speakEnglish(vocab.english, slow) },
                                onPractice = { viewModel.startPractice(vocab.english) },
                                onSave = { viewModel.saveVocabToWordbook(vocab) }
                            )
                        }
                    }
                }

                // Bottom space so Floating Conan Assistant never covers the last card's buttons
                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }

    val practicingText = state.practicingText
    if (practicingText != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissPractice() },
            containerColor = CosmicSurface
        ) {
            YemeniPracticeSheet(
                targetEnglish = practicingText,
                listenState = state.listenState,
                isSpeechAvailable = state.isSpeechAvailable,
                hasMicPermission = hasMicPermission,
                report = state.latestReport,
                onRequestMic = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                onToggleMic = {
                    if (hasMicPermission) viewModel.toggleMicListening()
                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                onListenNormal = { viewModel.speakEnglish(practicingText, slow = false) },
                onListenSlow = { viewModel.speakEnglish(practicingText, slow = true) },
                onSpeakCorrection = {
                    state.latestReport?.spokenCorrectionScript?.takeIf { it.isNotBlank() }?.let {
                        viewModel.speakEnglish(it, slow = false)
                    }
                },
                onEvaluateTyped = { viewModel.evaluateTypedAttempt(it) },
                onClose = { viewModel.dismissPractice() }
            )
        }
    }
}

@Composable
private fun YemeniTutorHeaderCard(
    unit: YemeniUnit,
    bestScore: Int,
    onOpenPupilBook: () -> Unit,
    onOpenWorkbook: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface.copy(alpha = 0.94f)),
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.conan_mentor_avatar_1796055548900),
                    contentDescription = "المدرس الخصوصي كونان للصف السابع",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF8EE))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.School, contentDescription = null, tint = MagnifierGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "أستاذك الخصوصي — الصف السابع (المنهج اليمني)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MagnifierGold
                        )
                    }
                    Text(
                        text = unit.titleArabic,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${unit.titleEnglish} • إتقان التمارين: $bestScore%",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonAqua
                    )
                }
            }

            Text(
                text = unit.tutorIntroArabic,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenPupilBook,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("open_pupil_book_unit_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("الطالب (${unit.pupilBookPageRange})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenWorkbook,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("open_workbook_unit_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("النشاط (${unit.workbookPageRange})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun GrammarSummaryCard(unit: YemeniUnit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHigh),
        border = BorderStroke(1.dp, MagnifierGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "ملخص قواعد الوحدة ${unit.unitNumber}",
                style = MaterialTheme.typography.titleMedium,
                color = MagnifierGold,
                fontWeight = FontWeight.Bold
            )
            unit.grammarRulesArabic.forEach { rule ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.TipsAndUpdates,
                        contentDescription = null,
                        tint = NeonAqua,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp)
                    )
                    Text(
                        text = rule,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun YemeniSectionCard(
    section: YemeniLessonSection,
    onSpeak: (String, Boolean) -> Unit,
    onPractice: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(section.titleArabic, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(section.pageLabel, style = MaterialTheme.typography.labelSmall, color = NeonAqua)
                }
            }
            Text(section.explanationArabic, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            section.englishLines.forEach { (en, ar) ->
                Surface(
                    color = CosmicSurfaceHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = en,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = NeonAqua
                        )
                        Text(
                            text = ar,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSpeak(en, false) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("استماع")
                            }
                            OutlinedButton(
                                onClick = { onSpeak(en, true) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("بطيء")
                            }
                            Button(
                                onClick = { onPractice(en) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("نطق")
                            }
                        }
                    }
                }
            }

            Surface(
                color = ElectricBlue.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "نصيحة الأستاذ كونان: ${section.conanTipArabic}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MagnifierGold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun WorkbookExerciseCard(
    exercise: YemeniExercise,
    selectedOption: String?,
    isChecked: Boolean,
    onSelectOption: (String) -> Unit,
    onCheck: () -> Unit,
    onSpeak: () -> Unit
) {
    val isCorrect = isChecked && selectedOption == exercise.correctAnswer
    val borderColor = when {
        !isChecked -> CosmicBorder.copy(alpha = 0.6f)
        isCorrect -> ClueEmerald
        else -> ClueRed
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workbook_exercise_${exercise.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(exercise.promptArabic, style = MaterialTheme.typography.labelLarge, color = MagnifierGold)
            Text(
                text = exercise.questionEnglish,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = PlusJakartaFontFamily,
                color = Color.White
            )
            exercise.options.forEach { option ->
                val chosen = selectedOption == option
                Surface(
                    onClick = { onSelectOption(option) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (chosen) ElectricBlue.copy(alpha = 0.25f) else CosmicSurfaceHigh,
                    border = BorderStroke(1.dp, if (chosen) NeonAqua else CosmicBorder.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = chosen, onClick = { onSelectOption(option) })
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = PlusJakartaFontFamily,
                            color = Color.White
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCheck,
                    enabled = selectedOption != null,
                    colors = ButtonDefaults.buttonColors(containerColor = BowtieCrimson),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("check_exercise_${exercise.id}")
                ) {
                    Text("تحقق من الإجابة")
                }
                IconButton(onClick = onSpeak, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "نطق الإجابة", tint = NeonAqua)
                }
            }

            if (isChecked) {
                Surface(
                    color = if (isCorrect) ClueEmeraldContainer else ClueRedContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (isCorrect) ClueEmerald else ClueRed
                        )
                        Text(
                            text = if (isCorrect) {
                                "أحسنت! ${exercise.explanationArabic}"
                            } else {
                                "الإجابة الصحيحة: ${exercise.correctAnswer} — ${exercise.explanationArabic}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCorrect) ClueEmerald else ClueRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YemeniVocabCard(
    item: YemeniVocabItem,
    isSaved: Boolean,
    onSpeak: (Boolean) -> Unit,
    onPractice: () -> Unit,
    onSave: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.english,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = NeonAqua
                    )
                    Text(
                        text = "${item.arabic}  •  ${item.phonetic}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
                IconButton(
                    onClick = onSave,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("save_yemen_vocab_${item.english.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkAdd,
                        contentDescription = "حفظ الكلمة في القاموس",
                        tint = if (isSaved) BowtieCrimson else MagnifierGold
                    )
                }
            }
            Text(
                text = "${item.exampleEnglish}\n${item.exampleArabic}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onSpeak(false) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("استماع")
                }
                OutlinedButton(onClick = { onSpeak(true) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("بطيء")
                }
                Button(onClick = onPractice, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تقييم النطق")
                }
            }
        }
    }
}

@Composable
private fun YemeniPracticeSheet(
    targetEnglish: String,
    listenState: SpeechListenState,
    isSpeechAvailable: Boolean,
    hasMicPermission: Boolean,
    report: com.example.domain.model.PronunciationReport?,
    onRequestMic: () -> Unit,
    onToggleMic: () -> Unit,
    onListenNormal: () -> Unit,
    onListenSlow: () -> Unit,
    onSpeakCorrection: () -> Unit,
    onEvaluateTyped: (String) -> Unit,
    onClose: () -> Unit
) {
    var typed by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("تدرّب مع الأستاذ كونان", style = MaterialTheme.typography.labelLarge, color = MagnifierGold)
        Text(targetEnglish, style = MaterialTheme.typography.titleLarge, fontFamily = PlusJakartaFontFamily, color = NeonAqua)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onListenNormal, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.listen_normal))
            }
            OutlinedButton(onClick = onListenSlow, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.listen_slow))
            }
        }
        if (!hasMicPermission) {
            Button(onClick = onRequestMic, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text(stringResource(R.string.grant_mic_permission))
            }
        }
        SpeechMicButton(
            isListening = listenState is SpeechListenState.Listening,
            rmsDb = (listenState as? SpeechListenState.Listening)?.rmsDb ?: 0f,
            onClick = onToggleMic,
            modifier = Modifier.fillMaxWidth(),
            testTag = "yemen_mic_button"
        )
        if (!isSpeechAvailable) {
            Text(stringResource(R.string.speech_unavailable_hint), style = MaterialTheme.typography.labelMedium)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it },
                label = { Text(stringResource(R.string.type_fallback_label)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { if (typed.isNotBlank()) onEvaluateTyped(typed) },
                enabled = typed.isNotBlank(),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(stringResource(R.string.check_text_button))
            }
        }
        if (report != null) {
            PronunciationReportCard(
                report = report,
                onSpeakCorrection = onSpeakCorrection,
                onSpeakSlowTarget = onListenSlow
            )
        }
        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) {
            Text("إغلاق")
        }
    }
}
