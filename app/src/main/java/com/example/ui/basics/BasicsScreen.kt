package com.example.ui.basics

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.LessonProgressEntity
import com.example.domain.model.BasicsLesson
import com.example.domain.model.LessonPhrase
import com.example.speech.SpeechListenState
import com.example.ui.components.ConanHeroCard
import com.example.ui.components.LocalModeNoticeBanner
import com.example.ui.components.PronunciationReportCard
import com.example.ui.components.SpeechMicButton
import com.example.ui.theme.BowtieCrimson
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.PlusJakartaFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicsScreen(
    viewModel: BasicsViewModel,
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

    LaunchedEffect(state.savedPhraseNotice) {
        val notice = state.savedPhraseNotice
        if (notice != null) {
            snackbarHostState.showSnackbar(notice)
            viewModel.clearSavedNotice()
        }
    }

    val selectedLesson = state.selectedLesson
    if (selectedLesson != null) {
        BackHandler {
            viewModel.closeLesson()
        }
        LessonDetailView(
            lesson = selectedLesson,
            progress = state.progressByLesson[selectedLesson.id],
            onBack = { viewModel.closeLesson() },
            onListenNormal = { viewModel.speakPhrase(it.english, slow = false) },
            onListenSlow = { viewModel.speakPhrase(it.english, slow = true) },
            onPracticePhrase = { viewModel.selectPhraseForPractice(it) },
            onSavePhraseWord = { phrase ->
                val mainWord = phrase.english
                    .split(Regex("[^A-Za-z]+"))
                    .firstOrNull { it.length >= 3 }
                    ?: phrase.english
                viewModel.saveKeyWord(mainWord)
            },
            snackbarHostState = snackbarHostState,
            modifier = modifier
        )
    } else {
        val casesSolved = state.progressByLesson.values.count { it.completedPhrases >= it.totalPhrases && it.totalPhrases > 0 }
        val rankLabel = when {
            casesSolved >= 5 -> stringResource(R.string.rank_master)
            casesSolved >= 2 -> stringResource(R.string.rank_silver)
            else -> stringResource(R.string.rank_junior)
        }

        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SnackbarHost(hostState = snackbarHostState)
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    ConanHeroCard(
                        title = stringResource(R.string.home_greeting_title),
                        subtitle = stringResource(R.string.home_greeting_subtitle),
                        rankLabel = rankLabel,
                        wordsSavedCount = state.wordsSavedCount,
                        casesSolvedCount = casesSolved
                    )
                }

                item {
                    LocalModeNoticeBanner(compact = true)
                }

                item {
                    Text(
                        text = stringResource(R.string.cases_section_title),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(state.lessons, key = { it.id }) { lesson ->
                    LessonCaseCard(
                        lesson = lesson,
                        progress = state.progressByLesson[lesson.id],
                        onClick = { viewModel.openLesson(lesson) }
                    )
                }
            }
        }
    }

    val practicingPhrase = state.practicingPhrase
    if (practicingPhrase != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissPracticeSheet() }
        ) {
            PhrasePracticeSheetContent(
                phrase = practicingPhrase,
                listenState = state.listenState,
                isSpeechAvailable = state.isSpeechAvailable,
                hasMicPermission = hasMicPermission,
                report = state.latestReport,
                onRequestMicPermission = {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                onToggleMic = {
                    if (hasMicPermission) {
                        viewModel.toggleMicListening()
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onListenSlow = { viewModel.speakPhrase(practicingPhrase.english, slow = true) },
                onListenNormal = { viewModel.speakPhrase(practicingPhrase.english, slow = false) },
                onSpeakCorrection = {
                    val script = state.latestReport?.spokenCorrectionScript
                    if (!script.isNullOrBlank()) {
                        viewModel.speakPhrase(script, slow = false)
                    }
                },
                onEvaluateTyped = { viewModel.evaluateTypedAttempt(it) },
                onClose = { viewModel.dismissPracticeSheet() }
            )
        }
    }
}

@Composable
private fun LessonCaseCard(
    lesson: BasicsLesson,
    progress: LessonProgressEntity?,
    onClick: () -> Unit
) {
    val completed = progress?.completedPhrases ?: 0
    val total = lesson.phrases.size
    val fraction = if (total > 0) completed.toFloat() / total.toFloat() else 0f
    val isDone = completed >= total

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDone) ClueEmerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = lesson.levelBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (isDone) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "مكتمل",
                            tint = ClueEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "أُغلقت القضية",
                            style = MaterialTheme.typography.labelSmall,
                            color = ClueEmerald
                        )
                    }
                } else {
                    Text(
                        text = "$completed / $total عبارات",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = lesson.titleArabic,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = lesson.titleEnglish,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = PlusJakartaFontFamily,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = lesson.summaryArabic,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (isDone) ClueEmerald else BowtieCrimson
            )
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: BasicsLesson,
    progress: LessonProgressEntity?,
    onBack: () -> Unit,
    onListenNormal: (LessonPhrase) -> Unit,
    onListenSlow: (LessonPhrase) -> Unit,
    onPracticePhrase: (LessonPhrase) -> Unit,
    onSavePhraseWord: (LessonPhrase) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SnackbarHost(hostState = snackbarHostState)
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("lesson_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_to_cases)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.titleArabic,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${lesson.titleEnglish} • أفضل نتيجة: ${progress?.bestScore ?: 0}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(lesson.phrases, key = { it.id }) { phrase ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = phrase.english,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = phrase.arabic,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${phrase.phonetic}  •  ${phrase.arabicApproximation}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "ملاحظة كونان: ${phrase.grammarNoteArabic}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onListenNormal(phrase) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("phrase_listen_${phrase.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.listen_normal))
                            }
                            OutlinedButton(
                                onClick = { onListenSlow(phrase) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("phrase_slow_${phrase.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SlowMotionVideo,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.listen_slow))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onPracticePhrase(phrase) },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("phrase_practice_${phrase.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.speak_and_check))
                            }
                            IconButton(
                                onClick = { onSavePhraseWord(phrase) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("phrase_save_${phrase.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkAdd,
                                    contentDescription = "حفظ الكلمة في المفكرة",
                                    tint = BowtieCrimson
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhrasePracticeSheetContent(
    phrase: LessonPhrase,
    listenState: SpeechListenState,
    isSpeechAvailable: Boolean,
    hasMicPermission: Boolean,
    report: com.example.domain.model.PronunciationReport?,
    onRequestMicPermission: () -> Unit,
    onToggleMic: () -> Unit,
    onListenSlow: () -> Unit,
    onListenNormal: () -> Unit,
    onSpeakCorrection: () -> Unit,
    onEvaluateTyped: (String) -> Unit,
    onClose: () -> Unit
) {
    var typedAttempt by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.target_phrase_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = phrase.english,
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = PlusJakartaFontFamily,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "${phrase.arabic}  •  ${phrase.arabicApproximation}",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onListenNormal,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.listen_normal))
            }
            OutlinedButton(
                onClick = onListenSlow,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.listen_slow))
            }
        }

        if (!hasMicPermission) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.mic_permission_needed),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onRequestMicPermission,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(stringResource(R.string.grant_mic_permission))
                    }
                }
            }
        }

        val isListening = listenState is SpeechListenState.Listening
        val rmsDb = (listenState as? SpeechListenState.Listening)?.rmsDb ?: 0f

        SpeechMicButton(
            isListening = isListening,
            rmsDb = rmsDb,
            onClick = onToggleMic,
            modifier = Modifier.fillMaxWidth()
        )

        if (listenState is SpeechListenState.Listening) {
            Text(
                text = if (listenState.partialText.isNotBlank()) {
                    "أسمع الآن: \"${listenState.partialText}\""
                } else {
                    stringResource(R.string.listening_now)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = BowtieCrimson
            )
        } else if (listenState is SpeechListenState.Error) {
            Text(
                text = listenState.messageArabic,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (!isSpeechAvailable) {
            Text(
                text = stringResource(R.string.speech_unavailable_hint),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = typedAttempt,
                onValueChange = { typedAttempt = it },
                label = { Text(stringResource(R.string.type_fallback_label)) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("lesson_typed_attempt_input")
            )
            Button(
                onClick = {
                    if (typedAttempt.isNotBlank()) {
                        onEvaluateTyped(typedAttempt)
                    }
                },
                enabled = typedAttempt.isNotBlank(),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("lesson_typed_check_button")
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

        TextButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("إغلاق")
        }
    }
}
