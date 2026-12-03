package com.example.ui.duolingo

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.DuolingoLessonSession
import com.example.domain.model.DuolingoQuestionType
import com.example.domain.model.DuolingoSkillCategory
import com.example.domain.model.PronunciationReport
import com.example.domain.model.SessionCompletionReport
import com.example.speech.PronunciationEvaluator
import com.example.speech.SpeechListenState
import com.example.speech.VoiceCoachManager
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.PronunciationReportCard
import com.example.ui.components.SpeechMicButton
import com.example.ui.theme.BowtieCrimson
import com.example.ui.theme.ClueAmber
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DuolingoLessonSessionScreen(
    session: DuolingoLessonSession,
    voiceCoach: VoiceCoachManager,
    onFinishSession: (SessionCompletionReport) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(5) }
    var scoreXp by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var assembledWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var availableChips by remember { mutableStateOf<List<String>>(emptyList()) }
    var typedAnswer by remember { mutableStateOf("") }
    var showSpellingHint by remember { mutableStateOf(false) }
    var speakReport by remember { mutableStateOf<PronunciationReport?>(null) }
    var speechFallbackNotice by remember { mutableStateOf<String?>(null) }
    var evaluationState by remember { mutableStateOf<EvaluationState>(EvaluationState.Idle) }
    var isFinished by remember { mutableStateOf(false) }

    // Per-skill score tracking for comprehensive end-of-lesson evaluation
    val skillScores = remember {
        mutableStateMapOf<DuolingoSkillCategory, MutableList<Int>>()
    }
    var correctCount by remember { mutableIntStateOf(0) }
    var evaluatedCount by remember { mutableIntStateOf(0) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val currentExercise = session.exercises.getOrNull(currentIndex)
    val listenState by voiceCoach.listenState.collectAsStateWithLifecycle()

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            speechFallbackNotice = null
            voiceCoach.startListening("duolingo")
        } else {
            speechFallbackNotice = "يرجى منح إذن الميكروفون لتقييم النطق الفعلي."
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && currentExercise != null) {
            val matches = result.data
                ?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
                ?.filter { it.isNotBlank() }
                .orEmpty()
            if (matches.isNotEmpty()) {
                speechFallbackNotice = null
                speakReport = PronunciationEvaluator.evaluate(currentExercise.correctAnswer, matches)
            }
        }
    }

    // Automatically evaluate captured speech whenever VoiceCoach emits a fresh Result for "duolingo"
    LaunchedEffect(listenState, currentIndex) {
        val st = listenState
        if (st is SpeechListenState.Result && st.owner == "duolingo" && currentExercise?.type == DuolingoQuestionType.SPEAK_CHECK) {
            speakReport = PronunciationEvaluator.evaluate(currentExercise.correctAnswer, st.hypotheses)
        }
    }

    // Reset per-question UI state whenever advancing to a new exercise
    LaunchedEffect(currentIndex) {
        selectedOption = null
        assembledWords = emptyList()
        typedAnswer = ""
        showSpellingHint = false
        speakReport = null
        speechFallbackNotice = null
        evaluationState = EvaluationState.Idle
        voiceCoach.resetListenState("duolingo")
        if (currentExercise?.type == DuolingoQuestionType.ASSEMBLE_SENTENCE) {
            availableChips = currentExercise.options.shuffled()
        }
    }

    fun buildCompletionReport(completedAll: Boolean): SessionCompletionReport {
        fun avgFor(cat: DuolingoSkillCategory): Int {
            val list = skillScores[cat].orEmpty()
            return if (list.isEmpty()) 0 else (list.sum() / list.size).coerceIn(0, 100)
        }
        val overall = if (evaluatedCount == 0) 0 else ((correctCount * 100) / evaluatedCount).coerceIn(0, 100)
        return SessionCompletionReport(
            lessonId = session.lessonId,
            earnedXp = scoreXp,
            completed = completedAll && hearts > 0 && overall >= 60,
            overallScore = overall,
            comprehensionScore = avgFor(DuolingoSkillCategory.COMPREHENSION),
            grammarScore = avgFor(DuolingoSkillCategory.GRAMMAR),
            spellingScore = avgFor(DuolingoSkillCategory.SPELLING),
            pronunciationScore = avgFor(DuolingoSkillCategory.PRONUNCIATION),
            correctCount = correctCount,
            totalCount = evaluatedCount.coerceAtLeast(1)
        )
    }

    BackHandler {
        voiceCoach.cancelListening()
        onFinishSession(buildCompletionReport(false))
    }

    CosmicBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header Bar
            Surface(
                color = CosmicSurface.copy(alpha = 0.95f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                voiceCoach.cancelListening()
                                onFinishSession(buildCompletionReport(false))
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "إنهاء التدريب", tint = Color.White)
                        }

                        LinearProgressIndicator(
                            progress = {
                                if (session.exercises.isNotEmpty()) {
                                    (currentIndex.toFloat() / session.exercises.size).coerceIn(0f, 1f)
                                } else 0f
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = ClueEmerald,
                            trackColor = Color.White.copy(alpha = 0.15f)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(start = 12.dp)
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = "المحاولات المتبقية", tint = BowtieCrimson, modifier = Modifier.size(20.dp))
                            Text(
                                text = "$hearts",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (isFinished || hearts <= 0) {
                val report = remember(isFinished, hearts, scoreXp, correctCount, evaluatedCount) {
                    buildCompletionReport(completedAll = isFinished && hearts > 0)
                }
                val passedLesson = report.completed

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHigh),
                            border = BorderStroke(2.dp, if (passedLesson) ClueEmerald else BowtieCrimson),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (passedLesson) Icons.Filled.EmojiEvents else Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = if (passedLesson) MagnifierGold else BowtieCrimson,
                                    modifier = Modifier.size(58.dp)
                                )
                                Text(
                                    text = when {
                                        hearts <= 0 -> "نفدت المحاولات — أعد المحاولة لإتقان الدرس"
                                        passedLesson -> "أحسنت! أتممت الدرس بنجاح (${report.overallScore}%)"
                                        else -> "أنهيت الجولة (${report.overallScore}%) — تحتاج 60% لفتح الدرس التالي"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "الإجابات الصحيحة: ${report.correctCount} من ${report.totalCount} • نقاط الخبرة: +${report.earnedXp} XP",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeonAqua,
                                    textAlign = TextAlign.Center
                                )

                                // 4-Skill Mastery Evaluation Summary
                                Surface(
                                    color = CosmicSurface,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.65f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "تقييم المهارات الأربع في هذا الدرس:",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MagnifierGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        SkillReportRow("الفهم والترجمة", report.comprehensionScore, skillScores.containsKey(DuolingoSkillCategory.COMPREHENSION))
                                        SkillReportRow("القواعد وبناء الجمل", report.grammarScore, skillScores.containsKey(DuolingoSkillCategory.GRAMMAR))
                                        SkillReportRow("الإملاء والكتابة (Spelling)", report.spellingScore, skillScores.containsKey(DuolingoSkillCategory.SPELLING))
                                        SkillReportRow("النطق الصوتي", report.pronunciationScore, skillScores.containsKey(DuolingoSkillCategory.PRONUNCIATION))
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { onFinishSession(report) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("duolingo_finish_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (passedLesson) ClueEmerald else ElectricBlue
                                    )
                                ) {
                                    Text(
                                        text = if (passedLesson) "حفظ الإنجاز ومتابعة المسار" else "عودة إلى المنهج",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (currentExercise != null) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Prompt Card (never reveals English answer on SPELLING_WRITE)
                    item {
                        Surface(
                            color = CosmicSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentExercise.promptArabic,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MagnifierGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = ElectricBlue.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = currentExercise.skillCategory.labelArabic,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonAqua,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                if (currentExercise.type == DuolingoQuestionType.SPELLING_WRITE) {
                                    // Visual Illustration + Arabic Meaning Card for Spelling Test
                                    Surface(
                                        color = CosmicSurfaceHigh,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, NeonAqua.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(CircleShape)
                                                    .background(ElectricBlue.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = currentExercise.visualCueEmoji.ifBlank { "📝" },
                                                    fontSize = 32.sp
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = currentExercise.arabicTargetHint.ifBlank { currentExercise.promptEnglish },
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (currentExercise.promptEnglish.contains("_")) {
                                                    Text(
                                                        text = currentExercise.promptEnglish,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        fontFamily = PlusJakartaFontFamily,
                                                        color = NeonAqua
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = { voiceCoach.speakEnglish(currentExercise.correctAnswer, slow = true) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = "استماع للكلمة ببطء (إملاء)",
                                                    tint = NeonAqua
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    if (currentExercise.visualCueEmoji.isNotBlank()) {
                                        Text(
                                            text = "${currentExercise.visualCueEmoji}  ${currentExercise.promptEnglish}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontFamily = PlusJakartaFontFamily,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Text(
                                            text = currentExercise.promptEnglish,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontFamily = PlusJakartaFontFamily,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (currentExercise.phoneticHint.isNotBlank()) {
                                        Text(
                                            text = currentExercise.phoneticHint,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonAqua
                                        )
                                    }
                                    val containsLatin = currentExercise.promptEnglish.any { it in 'a'..'z' || it in 'A'..'Z' }
                                    if (containsLatin && currentExercise.type != DuolingoQuestionType.CONCEPT_CARD) {
                                        OutlinedButton(
                                            onClick = { voiceCoach.speakEnglish(currentExercise.promptEnglish) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("استماع للنطق")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Interactive Body by Question Type
                    when (currentExercise.type) {
                        DuolingoQuestionType.CONCEPT_CARD -> {
                            item {
                                Surface(
                                    color = CosmicSurfaceHigh,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, MagnifierGold.copy(alpha = 0.65f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "افهم القاعدة والأمثلة قبل البدء بالتمارين:",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MagnifierGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (currentExercise.explanationArabic.isNotBlank()) {
                                            Text(
                                                text = currentExercise.explanationArabic,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = Color.White
                                            )
                                        }
                                        currentExercise.examples.forEach { (en, ar) ->
                                            Surface(
                                                color = CosmicSurface,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = en,
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            fontFamily = PlusJakartaFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            color = NeonAqua
                                                        )
                                                        Text(
                                                            text = ar,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.White.copy(alpha = 0.85f)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { voiceCoach.speakEnglish(en) },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                            contentDescription = "استماع للمثال",
                                                            tint = NeonAqua
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (currentExercise.tipArabic.isNotBlank()) {
                                            Surface(
                                                color = ElectricBlue.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "ملاحظة مهمة: ${currentExercise.tipArabic}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MagnifierGold,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        DuolingoQuestionType.TRANSLATE_SELECT -> {
                            items(currentExercise.options.size) { idx ->
                                val opt = currentExercise.options[idx]
                                val isSelected = selectedOption == opt
                                Surface(
                                    onClick = { if (evaluationState is EvaluationState.Idle) selectedOption = opt },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) ElectricBlue.copy(alpha = 0.35f) else CosmicSurfaceHigh,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) NeonAqua else CosmicBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }

                        DuolingoQuestionType.ASSEMBLE_SENTENCE -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(
                                        color = CosmicSurfaceHigh,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, NeonAqua.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        FlowRow(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (assembledWords.isEmpty()) {
                                                Text(
                                                    text = "اضغط على الكلمات بالأسفل لترتيب الجملة هنا…",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            } else {
                                                assembledWords.forEachIndexed { aIdx, word ->
                                                    Surface(
                                                        onClick = {
                                                            if (evaluationState is EvaluationState.Idle) {
                                                                assembledWords = assembledWords.toMutableList().also { it.removeAt(aIdx) }
                                                                availableChips = availableChips + word
                                                            }
                                                        },
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = ElectricBlue
                                                    ) {
                                                        Text(
                                                            text = word,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        availableChips.forEach { chip ->
                                            Surface(
                                                onClick = {
                                                    if (evaluationState is EvaluationState.Idle) {
                                                        availableChips = availableChips - chip
                                                        assembledWords = assembledWords + chip
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = CosmicSurface,
                                                border = BorderStroke(1.dp, CosmicBorder)
                                            ) {
                                                Text(
                                                    text = chip,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        DuolingoQuestionType.FILL_BLANK,
                        DuolingoQuestionType.SPELLING_WRITE -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = typedAnswer,
                                        onValueChange = { if (evaluationState is EvaluationState.Idle) typedAnswer = it },
                                        label = { Text("اكتب الكلمة بالإنجليزية (Spelling)…") },
                                        leadingIcon = { Icon(Icons.Filled.Spellcheck, contentDescription = null, tint = NeonAqua) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Ascii,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(onDone = {}),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("spelling_answer_input")
                                    )
                                    if (currentExercise.spellingHintText.isNotBlank()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TextButton(
                                                onClick = { showSpellingHint = !showSpellingHint },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = MagnifierGold, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (showSpellingHint) "إخفاء التلميح" else "عرض تلميح إملائي")
                                            }
                                            if (showSpellingHint) {
                                                Text(
                                                    text = currentExercise.spellingHintText,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MagnifierGold
                                                )
                                            }
                                        }
                                    }
                                    if (currentExercise.type == DuolingoQuestionType.FILL_BLANK && currentExercise.options.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            currentExercise.options.forEach { opt ->
                                                val active = typedAnswer.trim().equals(opt, ignoreCase = true)
                                                Surface(
                                                    onClick = {
                                                        if (evaluationState is EvaluationState.Idle) typedAnswer = opt
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (active) ElectricBlue.copy(alpha = 0.35f) else CosmicSurfaceHigh,
                                                    border = BorderStroke(1.dp, if (active) NeonAqua else CosmicBorder),
                                                    modifier = Modifier.minimumInteractiveComponentSize()
                                                ) {
                                                    Text(
                                                        text = opt,
                                                        fontFamily = PlusJakartaFontFamily,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        DuolingoQuestionType.SPEAK_CHECK -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    val isListening = listenState is SpeechListenState.Listening
                                    val rmsDb = (listenState as? SpeechListenState.Listening)?.rmsDb ?: 0f

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { voiceCoach.speakEnglish(currentExercise.correctAnswer, slow = true) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("استماع بطيء")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                try {
                                                    speechFallbackNotice = null
                                                    systemSpeechLauncher.launch(
                                                        voiceCoach.createSystemSpeechIntent("Say: ${currentExercise.correctAnswer}")
                                                    )
                                                } catch (_: ActivityNotFoundException) {
                                                    speechFallbackNotice = "خدمة نافذة الصوت غير متوفرة على هذا الجهاز."
                                                } catch (_: Exception) {
                                                    speechFallbackNotice = "تعذّر فتح نافذة الصوت."
                                                }
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("صوت النظام")
                                        }
                                    }

                                    SpeechMicButton(
                                        isListening = isListening,
                                        rmsDb = rmsDb,
                                        onClick = {
                                            if (hasMicPermission) {
                                                if (isListening) voiceCoach.stopListening()
                                                else {
                                                    speakReport = null
                                                    voiceCoach.startListening("duolingo")
                                                }
                                            } else {
                                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "duolingo_speak_mic_button"
                                    )

                                    val st = listenState
                                    if (st is SpeechListenState.Error && st.owner == "duolingo") {
                                        Text(
                                            text = st.messageArabic,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    if (speechFallbackNotice != null) {
                                        Text(
                                            text = speechFallbackNotice!!,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ClueAmber
                                        )
                                    }

                                    val latestSpeak = speakReport
                                    if (latestSpeak != null) {
                                        PronunciationReportCard(
                                            report = latestSpeak,
                                            onSpeakCorrection = {
                                                if (latestSpeak.spokenCorrectionScript.isNotBlank()) {
                                                    voiceCoach.speakEnglish(latestSpeak.spokenCorrectionScript)
                                                }
                                            },
                                            onSpeakSlowTarget = {
                                                voiceCoach.speakEnglish(currentExercise.correctAnswer, slow = true)
                                            }
                                        )
                                    } else {
                                        Text(
                                            text = "لن يُحتسب سؤال النطق صحيحاً قبل تسجيل صوتك وتقييمه بواسطة محلل النطق.",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MagnifierGold
                                        )
                                    }

                                    // Explicit honest skip option when mic cannot be used — records 0% (never counts as correct!)
                                    if (evaluationState is EvaluationState.Idle) {
                                        TextButton(
                                            onClick = {
                                                voiceCoach.cancelListening()
                                                evaluatedCount += 1
                                                skillScores.getOrPut(DuolingoSkillCategory.PRONUNCIATION) { mutableListOf() }.add(0)
                                                if (currentIndex + 1 < session.exercises.size) {
                                                    currentIndex++
                                                } else {
                                                    isFinished = true
                                                }
                                            },
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text("تخطي النطق الآن (بدون نقاط)", color = Color.White.copy(alpha = 0.7f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Verification / Next Step Bar
                Surface(
                    color = when (evaluationState) {
                        is EvaluationState.Correct -> ClueEmeraldContainer
                        is EvaluationState.Incorrect -> ClueRedContainer
                        else -> CosmicSurface
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(18.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (val st = evaluationState) {
                            is EvaluationState.Correct -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ClueEmerald)
                                    Text(
                                        text = "إجابة صحيحة! أحسنت",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ClueEmerald,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            is EvaluationState.Incorrect -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "الإجابة الصحيحة:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = st.correctText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = PlusJakartaFontFamily,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (currentExercise.explanationArabic.isNotBlank()) {
                                        Text(
                                            text = currentExercise.explanationArabic,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NeonAqua
                                        )
                                    }
                                }
                            }
                            else -> {}
                        }

                        val canSubmit = when (currentExercise.type) {
                            DuolingoQuestionType.CONCEPT_CARD -> true
                            DuolingoQuestionType.TRANSLATE_SELECT -> selectedOption != null
                            DuolingoQuestionType.ASSEMBLE_SENTENCE -> assembledWords.isNotEmpty()
                            DuolingoQuestionType.FILL_BLANK,
                            DuolingoQuestionType.SPELLING_WRITE -> typedAnswer.isNotBlank()
                            DuolingoQuestionType.SPEAK_CHECK -> speakReport != null
                        } || evaluationState !is EvaluationState.Idle

                        Button(
                            onClick = {
                                if (currentExercise.type == DuolingoQuestionType.CONCEPT_CARD) {
                                    if (currentIndex + 1 < session.exercises.size) {
                                        currentIndex++
                                    } else {
                                        isFinished = true
                                    }
                                    return@Button
                                }
                                when (evaluationState) {
                                    is EvaluationState.Idle -> {
                                        evaluatedCount += 1
                                        val isCorrect: Boolean
                                        val skillEarnedScore: Int
                                        when (currentExercise.type) {
                                            DuolingoQuestionType.CONCEPT_CARD -> {
                                                isCorrect = true
                                                skillEarnedScore = 100
                                            }
                                            DuolingoQuestionType.TRANSLATE_SELECT -> {
                                                isCorrect = selectedOption == currentExercise.correctAnswer
                                                skillEarnedScore = if (isCorrect) 100 else 0
                                            }
                                            DuolingoQuestionType.ASSEMBLE_SENTENCE -> {
                                                val normUser = assembledWords.joinToString(" ").replace(Regex("\\s+"), " ").trim()
                                                val normTarget = currentExercise.correctAnswer.replace(Regex("\\s+"), " ").trim()
                                                isCorrect = normUser.equals(normTarget, ignoreCase = true)
                                                skillEarnedScore = if (isCorrect) 100 else 0
                                            }
                                            DuolingoQuestionType.FILL_BLANK,
                                            DuolingoQuestionType.SPELLING_WRITE -> {
                                                val normUser = typedAnswer.trim().replace(Regex("\\s+"), " ")
                                                val normTarget = currentExercise.correctAnswer.trim().replace(Regex("\\s+"), " ")
                                                isCorrect = normUser.equals(normTarget, ignoreCase = true)
                                                skillEarnedScore = if (isCorrect) 100 else 0
                                            }
                                            DuolingoQuestionType.SPEAK_CHECK -> {
                                                val pct = speakReport?.scorePercent ?: 0
                                                isCorrect = speakReport != null && pct >= 65
                                                skillEarnedScore = pct
                                            }
                                        }

                                        skillScores
                                            .getOrPut(currentExercise.skillCategory) { mutableListOf() }
                                            .add(skillEarnedScore)

                                        if (isCorrect) {
                                            correctCount += 1
                                            scoreXp += 10
                                            evaluationState = EvaluationState.Correct
                                            voiceCoach.speakEnglish("Correct!")
                                        } else {
                                            hearts -= 1
                                            evaluationState = EvaluationState.Incorrect(currentExercise.correctAnswer)
                                            voiceCoach.speakEnglish("Try again")
                                        }
                                    }
                                    else -> {
                                        if (currentIndex + 1 < session.exercises.size && hearts > 0) {
                                            currentIndex++
                                        } else {
                                            isFinished = true
                                        }
                                    }
                                }
                            },
                            enabled = canSubmit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("duolingo_primary_action_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when (evaluationState) {
                                    is EvaluationState.Correct -> ClueEmerald
                                    is EvaluationState.Incorrect -> ClueRed
                                    else -> ElectricBlue
                                }
                            )
                        ) {
                            val btnLabel = when {
                                currentExercise.type == DuolingoQuestionType.CONCEPT_CARD -> "انتقل إلى الأسئلة والتطبيق"
                                evaluationState is EvaluationState.Idle -> {
                                    if (currentExercise.type == DuolingoQuestionType.SPEAK_CHECK) "اعتماد تقييم النطق"
                                    else "تحقق من الإجابة"
                                }
                                else -> if (currentIndex + 1 < session.exercises.size && hearts > 0) "السؤال التالي" else "عرض التقييم النهائي"
                            }
                            Text(
                                text = btnLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillReportRow(
    label: String,
    scorePercent: Int,
    wasTested: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = Color.White)
            Text(
                text = if (wasTested) "$scorePercent%" else "لم يُختبر هنا",
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    !wasTested -> Color.White.copy(alpha = 0.6f)
                    scorePercent >= 75 -> ClueEmerald
                    scorePercent >= 50 -> ClueAmber
                    else -> BowtieCrimson
                },
                fontWeight = FontWeight.Bold
            )
        }
        if (wasTested) {
            LinearProgressIndicator(
                progress = { (scorePercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = when {
                    scorePercent >= 75 -> ClueEmerald
                    scorePercent >= 50 -> ClueAmber
                    else -> BowtieCrimson
                },
                trackColor = Color.White.copy(alpha = 0.12f)
            )
        }
    }
}

sealed interface EvaluationState {
    data object Idle : EvaluationState
    data object Correct : EvaluationState
    data class Incorrect(val correctText: String) : EvaluationState
}
