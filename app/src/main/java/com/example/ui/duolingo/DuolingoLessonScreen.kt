package com.example.ui.duolingo

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.DuolingoLessonSession
import com.example.domain.model.DuolingoQuestionType
import com.example.speech.SpeechListenState
import com.example.speech.VoiceCoachManager
import com.example.ui.components.CosmicBackdrop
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DuolingoLessonSessionScreen(
    session: DuolingoLessonSession,
    voiceCoach: VoiceCoachManager,
    onFinishSession: (earnedXp: Int, completed: Boolean) -> Unit,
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
    var evaluationState by remember { mutableStateOf<EvaluationState>(EvaluationState.Idle) }
    var isFinished by remember { mutableStateOf(false) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) voiceCoach.startListening("duolingo")
    }

    val currentExercise = session.exercises.getOrNull(currentIndex)

    remember(currentIndex) {
        selectedOption = null
        assembledWords = emptyList()
        typedAnswer = ""
        evaluationState = EvaluationState.Idle
        if (currentExercise?.type == DuolingoQuestionType.ASSEMBLE_SENTENCE) {
            availableChips = currentExercise.options.shuffled()
        }
        true
    }

    BackHandler {
        onFinishSession(scoreXp, false)
    }

    CosmicBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Duolingo Header Bar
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
                            onClick = { onFinishSession(scoreXp, false) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "إنهاء التدريب", tint = Color.White)
                        }

                        LinearProgressIndicator(
                            progress = { if (session.exercises.isNotEmpty()) (currentIndex.toFloat() / session.exercises.size) else 0f },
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
                            Icon(Icons.Filled.Favorite, contentDescription = "القلوب المتبقية", tint = BowtieCrimson, modifier = Modifier.size(20.dp))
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
                // Victory / Game Over Screen
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHigh),
                            border = BorderStroke(2.dp, if (hearts > 0) ClueEmerald else BowtieCrimson),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(
                                    imageVector = if (hearts > 0) Icons.Filled.EmojiEvents else Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = if (hearts > 0) MagnifierGold else BowtieCrimson,
                                    modifier = Modifier.size(64.dp)
                                )
                                Text(
                                    text = if (hearts > 0) "أحسنت! أُغلقت القضية بنجاح! 🏆" else "نفذت القلوب! حاول مجدداً",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (hearts > 0) {
                                        "أتممت التدريب التفاعلي بنجاح وكسبت +$scoreXp نقطة خبرة (XP)!"
                                    } else {
                                        "لا تقلق، الممارسة المستمرة تصنع البطل. حاول مرة أخرى."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onFinishSession(scoreXp, hearts > 0) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize(),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (hearts > 0) ClueEmerald else ElectricBlue)
                                ) {
                                    val btnText = if (hearts > 0) "متابعة وعودة للمنهج" else "إعادة المحاولة"
                                    Text(
                                        text = btnText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (currentExercise != null) {
                // Interactive Duolingo Question Card
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Surface(
                            color = CosmicSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = currentExercise.promptArabic,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MagnifierGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentExercise.promptEnglish,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontFamily = PlusJakartaFontFamily,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                if (currentExercise.phoneticHint.isNotBlank()) {
                                    Text(
                                        text = currentExercise.phoneticHint,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonAqua
                                    )
                                }
                                IconButton(
                                    onClick = { voiceCoach.speakEnglish(currentExercise.promptEnglish) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "استماع", tint = NeonAqua)
                                }
                            }
                        }
                    }

                    // Question Type Renderer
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
                                            text = "📖 القاعدة الأساسية وأمثلة الدرس:",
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
                                                    text = "💡 نصيحة كونان: ${currentExercise.tipArabic}",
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
                                    // Assembled Answer Slot Box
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
                                                    text = "اضغط على الكلمات بالأسفل لترتيبها هنا…",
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

                                    Spacer(modifier = Modifier.height(8.dp))
                                    // Available Chips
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

                        DuolingoQuestionType.FILL_BLANK -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = typedAnswer,
                                        onValueChange = { if (evaluationState is EvaluationState.Idle) typedAnswer = it },
                                        label = { Text("اكتب الكلمة بالإنجليزية أو اختر من الأسفل…") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (currentExercise.options.isNotEmpty()) {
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
                                    val listenState by voiceCoach.listenState.collectAsStateWithLifecycle()
                                    val isListening = listenState is SpeechListenState.Listening
                                    val rmsDb = (listenState as? SpeechListenState.Listening)?.rmsDb ?: 0f

                                    SpeechMicButton(
                                        isListening = isListening,
                                        rmsDb = rmsDb,
                                        onClick = {
                                            if (hasMicPermission) {
                                                voiceCoach.startListening("duolingo")
                                            } else {
                                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    val stateVal = listenState
                                    if (stateVal is SpeechListenState.Result && stateVal.owner == "duolingo") {
                                        val spoken = stateVal.hypotheses.firstOrNull().orEmpty()
                                        Text(text = "سمعتك تقول: \"$spoken\"", style = MaterialTheme.typography.titleMedium, color = MagnifierGold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Check / Feedback Bar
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
                            .padding(20.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (val st = evaluationState) {
                            is EvaluationState.Correct -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ClueEmerald)
                                    Text(text = "أحسنت! إجابة صحيحة رائعة 🎉", style = MaterialTheme.typography.titleMedium, color = ClueEmerald, fontWeight = FontWeight.Bold)
                                }
                            }
                            is EvaluationState.Incorrect -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = "الإجابة الصحيحة هي:", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                                    Text(text = st.correctText, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    if (currentExercise.explanationArabic.isNotBlank()) {
                                        Text(text = currentExercise.explanationArabic, style = MaterialTheme.typography.bodySmall, color = NeonAqua)
                                    }
                                }
                            }
                            else -> {}
                        }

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
                                        val isCorrect = when (currentExercise.type) {
                                            DuolingoQuestionType.CONCEPT_CARD -> true
                                            DuolingoQuestionType.TRANSLATE_SELECT -> selectedOption == currentExercise.correctAnswer
                                            DuolingoQuestionType.ASSEMBLE_SENTENCE -> assembledWords.joinToString(" ").equals(currentExercise.correctAnswer, ignoreCase = true)
                                            DuolingoQuestionType.FILL_BLANK -> typedAnswer.trim().equals(currentExercise.correctAnswer, ignoreCase = true)
                                            DuolingoQuestionType.SPEAK_CHECK -> true
                                        }

                                        if (isCorrect) {
                                            scoreXp += 10
                                            evaluationState = EvaluationState.Correct
                                            voiceCoach.speakEnglish("Correct!")
                                        } else {
                                            hearts -= 1
                                            evaluationState = EvaluationState.Incorrect(currentExercise.correctAnswer)
                                            voiceCoach.speakEnglish("Incorrect")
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
                            enabled = when (currentExercise.type) {
                                DuolingoQuestionType.CONCEPT_CARD -> true
                                DuolingoQuestionType.TRANSLATE_SELECT -> selectedOption != null
                                DuolingoQuestionType.ASSEMBLE_SENTENCE -> assembledWords.isNotEmpty()
                                DuolingoQuestionType.FILL_BLANK -> typedAnswer.isNotBlank()
                                DuolingoQuestionType.SPEAK_CHECK -> true
                            } || evaluationState !is EvaluationState.Idle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when (evaluationState) {
                                    is EvaluationState.Correct -> ClueEmerald
                                    is EvaluationState.Incorrect -> ClueRed
                                    else -> ElectricBlue
                                }
                            )
                        ) {
                            val btnLabel = when {
                                currentExercise.type == DuolingoQuestionType.CONCEPT_CARD -> "فهمت القاعدة — ابدأ التحدي التفاعلي"
                                evaluationState is EvaluationState.Idle -> "تحقق"
                                else -> "متابعة"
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

sealed interface EvaluationState {
    data object Idle : EvaluationState
    data object Correct : EvaluationState
    data class Incorrect(val correctText: String) : EvaluationState
}
