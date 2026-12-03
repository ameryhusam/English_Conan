package com.example.ui.yemen7

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.LearningNodeStatus
import com.example.domain.model.LearningPathCalculator
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniExerciseEvaluator
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniUnit
import com.example.speech.SpeechListenState
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.PronunciationReportCard
import com.example.ui.components.SemesterSwitcherBar
import com.example.ui.components.SpeechMicButton
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YemeniTutorScreen(
    viewModel: YemeniTutorViewModel,
    onStartDuolingoLesson: (YemeniLessonSection, Int) -> Unit = { _, _ -> },
    onStartVocabQuiz: (YemeniUnit) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var fallbackErrorNotice by remember { mutableStateOf<String?>(null) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasMicPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            fallbackErrorNotice = null
            viewModel.toggleMicListening()
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.filter { it.isNotBlank() }
                .orEmpty()
            if (matches.isNotEmpty()) {
                fallbackErrorNotice = null
                viewModel.submitSystemSpeechResults(matches)
            }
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
    val visibleExercises = remember(unit, state.selectedExamLessonId, state.selectedExerciseTypeFilter) {
        unit.workbookExercises.filter { ex ->
            (state.selectedExamLessonId == null || ex.lessonId == state.selectedExamLessonId) &&
                (state.selectedExerciseTypeFilter == null || ex.type == state.selectedExerciseTypeFilter)
        }
    }
    val filteredVocab = remember(unit, state.vocabSearchQuery) {
        val q = state.vocabSearchQuery.trim().lowercase()
        if (q.isEmpty()) unit.vocabulary
        else unit.vocabulary.filter {
            it.english.lowercase().contains(q) ||
                it.arabic.contains(q) ||
                it.categoryArabic.contains(q)
        }
    }

    val roomBestMap = remember(state.progressByUnit) {
        state.progressByUnit.mapValues { it.value.bestScore }
    }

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
                item(key = "header_${unit.id}") {
                    YemeniTutorHeaderCard(
                        unit = unit,
                        bestScore = state.progressByUnit[unit.id]?.bestScore ?: 0,
                        onOpenPupilBook = { viewModel.openBookAtCurrentUnit(YemeniBookType.PUPIL_BOOK) },
                        onOpenWorkbook = { viewModel.openBookAtCurrentUnit(YemeniBookType.WORKBOOK) }
                    )
                }

                item(key = "semester_switcher") {
                    SemesterSwitcherBar(
                        selectedSemester = state.selectedSemester,
                        onSelectSemester = { viewModel.selectSemester(it) }
                    )
                }

                item(key = "unit_selector") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.units, key = { it.unitNumber }) { item ->
                            FilterChip(
                                selected = item.unitNumber == unit.unitNumber,
                                onClick = { viewModel.selectUnit(item.unitNumber) },
                                label = { Text("الوحدة ${item.unitNumber}", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("yemen_unit_chip_${item.unitNumber}")
                            )
                        }
                    }
                }

                item(key = "mode_tabs") {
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
                        item(key = "grammar_summary_${unit.id}") {
                            GrammarSummaryCard(unit = unit)
                        }
                        items(unit.sections, key = { it.id }) { section ->
                            val lessonExercises = unit.workbookExercises.filter { it.lessonId == section.id }
                            val sampleExercise = lessonExercises.firstOrNull { it.options.size >= 2 }
                            val pathNode = remember(section.id, unit.unitNumber, state.learningPathSkills, roomBestMap) {
                                LearningPathCalculator.nodeStatusForSection(
                                    sectionId = section.id,
                                    unitNumber = unit.unitNumber,
                                    skillMap = state.learningPathSkills,
                                    roomProgressBestScores = roomBestMap
                                )
                            }
                            YemeniSectionCard(
                                section = section,
                                lessonExamCount = lessonExercises.size,
                                nodeStatus = pathNode?.status ?: LearningNodeStatus.ACTIVE,
                                bestLessonScore = pathNode?.record?.bestScore ?: 0,
                                sampleExercise = sampleExercise,
                                selectedSampleOption = sampleExercise?.let { state.selectedAnswers[it.id] },
                                isSampleChecked = sampleExercise?.let { it.id in state.checkedExerciseIds } ?: false,
                                onSelectSampleOption = { exId, opt -> viewModel.selectExerciseOption(exId, opt) },
                                onCheckSampleExercise = { ex -> viewModel.checkExercise(ex) },
                                onSpeak = { text, slow -> viewModel.speakEnglish(text, slow) },
                                onPractice = { text -> viewModel.startPractice(text) },
                                onStartDuolingoLesson = {
                                    if (pathNode?.isLocked == true) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("هذا الدرس مقفل في مسار التعلّم — أكمل الدرس السابق أولاً.")
                                        }
                                    } else {
                                        onStartDuolingoLesson(section, unit.unitNumber)
                                    }
                                },
                                onStartLessonExam = { viewModel.openExamForLesson(section.id) },
                                onOpenUnitVocab = { viewModel.openUnitVocab() }
                            )
                        }
                    }

                    YemeniTutorTab.BOOK -> {
                        item(key = "pdf_browser") {
                            YemeniBookBrowserPane(
                                state = state,
                                onSwitchBook = { viewModel.switchBookType(it) },
                                onPreviousPage = { viewModel.goToPreviousPage() },
                                onNextPage = { viewModel.goToNextPage() },
                                onJumpToPage = { viewModel.jumpToPage(it) },
                                onSpeakEnglish = { viewModel.speakEnglish(it) },
                                onPracticeEnglish = { viewModel.startPractice(it) },
                                onSelectExerciseOption = { id, opt -> viewModel.selectExerciseOption(id, opt) },
                                onTypedMissingChange = { id, typed -> viewModel.updateMissingLettersInput(id, typed) },
                                onCheckExercise = { ex -> viewModel.checkExercise(ex) },
                                onStartDuolingoLesson = onStartDuolingoLesson,
                                onOpenFullUnitExercises = { viewModel.openFullUnitExercises() },
                                onOpenUnitVocab = { viewModel.openUnitVocab() }
                            )
                        }
                    }

                    YemeniTutorTab.WORKBOOK -> {
                        item(key = "exam_header_${unit.id}") {
                            YemeniExamHeaderAndFilters(
                                unit = unit,
                                visibleExercises = visibleExercises,
                                state = state,
                                onSelectLessonFilter = { viewModel.selectExamLessonFilter(it) },
                                onSelectTypeFilter = { viewModel.selectExerciseTypeFilter(it) },
                                onGradeAll = { viewModel.gradeAllVisibleExercises(visibleExercises) },
                                onResetExam = { viewModel.resetCurrentExam(visibleExercises) }
                            )
                        }
                        if (visibleExercises.isEmpty()) {
                            item(key = "empty_exam_filter") {
                                Surface(
                                    color = CosmicSurface,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "لا توجد أسئلة مطابقة لهذا التصفية في هذا الدرس، اختر (جميع الأنواع) لعرض كامل أسئلة الدرس أو الوحدة.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(visibleExercises, key = { it.id }) { exercise ->
                                InteractiveExamExerciseCard(
                                    exercise = exercise,
                                    selectedOption = state.selectedAnswers[exercise.id],
                                    typedMissingAnswer = state.typedMissingAnswers[exercise.id],
                                    isChecked = exercise.id in state.checkedExerciseIds,
                                    onSelectOption = { opt -> viewModel.selectExerciseOption(exercise.id, opt) },
                                    onTypedMissingChange = { typed ->
                                        viewModel.updateMissingLettersInput(exercise.id, typed)
                                    },
                                    onCheck = { viewModel.checkExercise(exercise) },
                                    onSpeak = { txt -> viewModel.speakEnglish(txt) }
                                )
                            }
                        }
                    }

                    YemeniTutorTab.VOCABULARY -> {
                        item(key = "vocab_header_${unit.id}") {
                            YemeniVocabHeaderControls(
                                unit = unit,
                                filteredCount = filteredVocab.size,
                                searchQuery = state.vocabSearchQuery,
                                onSearchChange = { viewModel.updateVocabSearchQuery(it) },
                                onSaveAllUnitVocab = { viewModel.saveAllUnitVocabToWordbook(unit) },
                                onStartVocabMasteryQuiz = { onStartVocabQuiz(unit) }
                            )
                        }
                        itemsIndexed(
                            items = filteredVocab,
                            key = { idx, item -> "${unit.id}_${idx}_${item.english}" }
                        ) { _, vocab ->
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

                item(key = "bottom_assistant_spacer") {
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
                fallbackErrorNotice = fallbackErrorNotice,
                report = state.latestReport,
                onRequestMic = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                onToggleMic = {
                    if (hasMicPermission) viewModel.toggleMicListening()
                    else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                onLaunchSystemSpeech = {
                    try {
                        fallbackErrorNotice = null
                        systemSpeechLauncher.launch(viewModel.createSystemSpeechIntent())
                    } catch (_: ActivityNotFoundException) {
                        fallbackErrorNotice = "لا توجد خدمة نوافذ صوتية على الجهاز؛ اكتب الكلمة بالأسفل."
                    } catch (_: Exception) {
                        fallbackErrorNotice = "تعذّر فتح نافذة الصوت، استخدم الكتابة بالأسفل."
                    }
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
                    Text(unit.titleArabic, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        text = "${unit.titleEnglish} • إتقان الامتحان: $bestScore%",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonAqua
                    )
                }
            }
            Text(unit.tutorIntroArabic, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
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
                    Text(text = rule, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun YemeniSectionCard(
    section: YemeniLessonSection,
    lessonExamCount: Int,
    nodeStatus: LearningNodeStatus,
    bestLessonScore: Int,
    sampleExercise: YemeniExercise?,
    selectedSampleOption: String?,
    isSampleChecked: Boolean,
    onSelectSampleOption: (String, String) -> Unit,
    onCheckSampleExercise: (YemeniExercise) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onPractice: (String) -> Unit,
    onStartDuolingoLesson: () -> Unit,
    onStartLessonExam: () -> Unit,
    onOpenUnitVocab: () -> Unit
) {
    val isLocked = nodeStatus == LearningNodeStatus.LOCKED
    val isCompleted = nodeStatus == LearningNodeStatus.COMPLETED
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(
            width = if (nodeStatus == LearningNodeStatus.ACTIVE) 1.5.dp else 1.dp,
            color = when (nodeStatus) {
                LearningNodeStatus.COMPLETED -> ClueEmerald.copy(alpha = 0.75f)
                LearningNodeStatus.ACTIVE -> MagnifierGold.copy(alpha = 0.75f)
                LearningNodeStatus.LOCKED -> CosmicBorder.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(section.titleArabic, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("${section.titleEnglish} • ${section.pageLabel}", style = MaterialTheme.typography.labelSmall, color = NeonAqua)
                }
                Surface(
                    color = when (nodeStatus) {
                        LearningNodeStatus.COMPLETED -> ClueEmerald.copy(alpha = 0.2f)
                        LearningNodeStatus.ACTIVE -> ElectricBlue.copy(alpha = 0.25f)
                        LearningNodeStatus.LOCKED -> Color.White.copy(alpha = 0.08f)
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when (nodeStatus) {
                                LearningNodeStatus.COMPLETED -> Icons.Filled.CheckCircle
                                LearningNodeStatus.ACTIVE -> Icons.Filled.PlayCircle
                                LearningNodeStatus.LOCKED -> Icons.Filled.Lock
                            },
                            contentDescription = null,
                            tint = when (nodeStatus) {
                                LearningNodeStatus.COMPLETED -> ClueEmerald
                                LearningNodeStatus.ACTIVE -> MagnifierGold
                                LearningNodeStatus.LOCKED -> Color.White.copy(alpha = 0.65f)
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when (nodeStatus) {
                                LearningNodeStatus.COMPLETED -> "مكتمل ($bestLessonScore%)"
                                LearningNodeStatus.ACTIVE -> "الدرس الحالي"
                                LearningNodeStatus.LOCKED -> "مقفل"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            // Step 1: Rule & Concept in interactive Duolingo card
            Surface(
                color = CosmicSurfaceHigh,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonAqua.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "1️⃣ القاعدة والفكرة الأساسية:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MagnifierGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = section.explanationArabic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }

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
                        Text(text = ar, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onSpeak(en, false) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("استماع")
                            }
                            OutlinedButton(onClick = { onSpeak(en, true) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("بطيء")
                            }
                            Button(onClick = { onPractice(en) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("نطق")
                            }
                        }
                    }
                }
            }

            // Step 2: Inline Duolingo-style Mini Understanding Check (no spoiled answer)
            if (sampleExercise != null) {
                Surface(
                    color = ElectricBlue.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "2️⃣ تحقّق من فهمك السريع (سؤال من كتاب النشاط):",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonAqua,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = sampleExercise.promptArabic,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                        Text(
                            text = sampleExercise.questionEnglish,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = PlusJakartaFontFamily,
                            color = MagnifierGold,
                            fontWeight = FontWeight.SemiBold
                        )
                        sampleExercise.options.forEach { option ->
                            val isSelected = selectedSampleOption == option
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectSampleOption(sampleExercise.id, option) },
                                label = { Text(option, fontFamily = PlusJakartaFontFamily) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onCheckSampleExercise(sampleExercise) },
                                enabled = !selectedSampleOption.isNullOrBlank(),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("تحقّق")
                            }
                            if (isSampleChecked) {
                                val isRight = YemeniExerciseEvaluator.isAnswerCorrect(
                                    sampleExercise,
                                    selectedSampleOption,
                                    null
                                )
                                Text(
                                    text = if (isRight) "✅ ممتاز! ${sampleExercise.explanationArabic}" else "❌ الصحيح: ${sampleExercise.correctAnswer} — ${sampleExercise.explanationArabic}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isRight) ClueEmerald else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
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

            // Step 3: Interactive Lesson Actions (Duolingo Path Lock + Authentic Exercises + Vocabulary)
            Button(
                onClick = onStartDuolingoLesson,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isLocked -> CosmicSurfaceHigh
                        isCompleted -> ClueEmerald
                        else -> ElectricBlue
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("lesson_duolingo_button_${section.id}")
            ) {
                Icon(
                    imageVector = if (isLocked) Icons.Filled.Lock else Icons.Filled.PlayCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        isLocked -> "مقفل — أتمّ الدرس السابق في المسار"
                        isCompleted -> "مراجعة التدريب التفاعلي والإملاء للدرس"
                        else -> "ابدأ التدريب التفاعلي للدرس (فهم، إملاء، نطق)"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (lessonExamCount > 0) {
                    OutlinedButton(
                        onClick = onStartLessonExam,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("lesson_exam_button_${section.id}")
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("تمارين الدرس ($lessonExamCount)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = onOpenUnitVocab,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("lesson_vocab_button_${section.id}")
                ) {
                    Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("مفردات الوحدة", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    fallbackErrorNotice: String?,
    report: com.example.domain.model.PronunciationReport?,
    onRequestMic: () -> Unit,
    onToggleMic: () -> Unit,
    onLaunchSystemSpeech: () -> Unit,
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpeechMicButton(
                isListening = listenState is SpeechListenState.Listening,
                rmsDb = (listenState as? SpeechListenState.Listening)?.rmsDb ?: 0f,
                onClick = onToggleMic,
                modifier = Modifier.weight(1f),
                testTag = "yemen_mic_button"
            )
            OutlinedButton(onClick = onLaunchSystemSpeech, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.system_voice_fallback))
            }
        }
        if (listenState is SpeechListenState.Error) {
            Text(listenState.messageArabic, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
        } else if (!isSpeechAvailable) {
            Text(stringResource(R.string.speech_unavailable_hint), style = MaterialTheme.typography.labelMedium)
        }
        if (fallbackErrorNotice != null) {
            Text(fallbackErrorNotice, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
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
