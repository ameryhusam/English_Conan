package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.ai.AiTutorRepository
import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.speech.SpeechListenState
import com.example.ui.navigation.ConanRoutes
import com.example.ui.theme.BowtieCrimson
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

const val ASSISTANT_VOICE_OWNER = "assistant"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConanSmartAssistantOverlay(
    currentRoute: String,
    activeUnitContext: String?,
    aiTutorRepository: AiTutorRepository,
    isSpeakingTts: Boolean,
    listenState: SpeechListenState,
    onStartAssistantListening: () -> Unit,
    onStopAssistantListening: () -> Unit,
    onResetAssistantListening: () -> Unit,
    onCreateSystemSpeechIntent: () -> Intent,
    onNavigateToRoute: (String) -> Unit,
    onSpeakEnglish: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sheetOpen by remember { mutableStateOf(false) }
    var questionText by remember { mutableStateOf("") }
    var isLoadingAnswer by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var lastAnswer by remember(currentRoute) {
        mutableStateOf(YemeniCurriculumCatalog.answerStudentQuestion("", currentRoute))
    }
    var lastEnglishSample by remember(currentRoute) {
        mutableStateOf<String?>(null)
    }
    var dynamicSuggestions by remember(currentRoute) {
        mutableStateOf<List<String>>(emptyList())
    }

    val submitQuestion: (String) -> Unit = { rawQuery ->
        val clean = rawQuery.trim()
        if (clean.isNotBlank()) {
            questionText = ""
            statusNotice = null
            isLoadingAnswer = true
            scope.launch {
                try {
                    val reply = aiTutorRepository.answerAssistantQuestion(
                        question = clean,
                        activeScreenRoute = currentRoute,
                        unitContext = activeUnitContext
                    )
                    lastAnswer = reply.arabicExplanation
                    lastEnglishSample = reply.englishReply.takeIf { it.isNotBlank() && !reply.isSampleFallback }
                    dynamicSuggestions = reply.suggestedReplies
                    statusNotice = reply.statusNoticeArabic
                    if (!reply.isSampleFallback && reply.englishReply.isNotBlank()) {
                        onSpeakEnglish(reply.englishReply)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastAnswer = YemeniCurriculumCatalog.answerStudentQuestion(clean, currentRoute)
                    statusNotice = e.localizedMessage
                } finally {
                    isLoadingAnswer = false
                }
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            statusNotice = null
            onStartAssistantListening()
        } else {
            statusNotice = "يرجى منح إذن الميكروفون للتحدث مع المساعد كونان."
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull { it.isNotBlank() }
            if (!spoken.isNullOrBlank()) {
                submitQuestion(spoken)
            }
        }
    }

    LaunchedEffect(listenState) {
        if (listenState is SpeechListenState.Result && listenState.owner == ASSISTANT_VOICE_OWNER) {
            val spoken = listenState.hypotheses.firstOrNull { it.isNotBlank() }
            onResetAssistantListening()
            if (!spoken.isNullOrBlank()) {
                submitQuestion(spoken)
            }
        }
    }

    val isAssistantListening =
        listenState is SpeechListenState.Listening && listenState.owner == ASSISTANT_VOICE_OWNER
    val isListeningAny = listenState is SpeechListenState.Listening
    val isActiveVoice = isSpeakingTts || isListeningAny
    val infiniteTransition = rememberInfiniteTransition(label = "conanBubblePulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActiveVoice) 1.08f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActiveVoice) 480 else 1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "conanScale"
    )

    val avatarRes = if (isListeningAny) {
        R.drawable.conan_listening_avatar_1796055549585
    } else {
        R.drawable.conan_mentor_avatar_1796055548900
    }

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(50),
            color = CosmicSurfaceHigh.copy(alpha = 0.96f),
            border = BorderStroke(
                width = 2.dp,
                color = if (isActiveVoice) BowtieCrimson else if (aiTutorRepository.isCloudAiConfigured) NeonAqua else MagnifierGold
            ),
            shadowElevation = 8.dp,
            modifier = Modifier
                .scale(pulse)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable {
                    sheetOpen = true
                }
                .testTag("conan_floating_assistant_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp)
            ) {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = "المساعد الذكي كونان",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF8EE))
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = if (aiTutorRepository.isCloudAiConfigured) NeonAqua else MagnifierGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = when {
                                isListeningAny -> "أستمع…"
                                isSpeakingTts -> "يتحدث…"
                                aiTutorRepository.isCloudAiConfigured -> "كونان AI"
                                else -> "اسأل كونان"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    AnimatedVisibility(visible = currentRoute == ConanRoutes.CURRICULUM) {
                        Text(
                            text = "أستاذ المنهج",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAqua
                        )
                    }
                }
            }
        }
    }

    if (sheetOpen) {
        ModalBottomSheet(
            onDismissRequest = {
                if (isAssistantListening) onStopAssistantListening()
                sheetOpen = false
            },
            containerColor = CosmicSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.conan_mentor_avatar_1796055548900),
                        contentDescription = "المحقق كونان المساعد الذكي",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF8EE))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (aiTutorRepository.isCloudAiConfigured) {
                                "المساعد الذكي كونان (Gemini AI)"
                            } else {
                                "المساعد الذكي كونان"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MagnifierGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (aiTutorRepository.isCloudAiConfigured) {
                                "اسألني أي سؤال بالإنجليزية أو العربية كتابةً أو صوتاً"
                            } else {
                                "أستاذك الخصوصي لشرح المنهج اليمني (الصف 7) وتصحيح النطق"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonAqua
                        )
                    }
                    IconButton(
                        onClick = {
                            onSpeakEnglish(lastEnglishSample ?: "Hello! Ask me about any English lesson or pronunciation.")
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "سماع المثال الصوتي", tint = NeonAqua)
                    }
                }

                if (isLoadingAnswer) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = NeonAqua
                    )
                }

                Surface(
                    color = CosmicSurfaceHigh,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = lastAnswer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                        if (!lastEnglishSample.isNullOrBlank()) {
                            Surface(
                                color = ElectricBlue.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSpeakEnglish(lastEnglishSample.orEmpty()) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "استماع للمثال",
                                        tint = NeonAqua,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = lastEnglishSample.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = PlusJakartaFontFamily,
                                        color = NeonAqua
                                    )
                                }
                            }
                        }
                    }
                }

                if (isAssistantListening) {
                    Text(
                        text = if (listenState is SpeechListenState.Listening && listenState.partialText.isNotBlank()) {
                            "أسمعك: \"${listenState.partialText}\""
                        } else {
                            "كونان يستمع لسؤالك الآن…"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MagnifierGold
                    )
                } else if (listenState is SpeechListenState.Error && listenState.owner == ASSISTANT_VOICE_OWNER) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = listenState.messageArabic,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        if (listenState.needsSystemFallback) {
                            OutlinedButton(
                                onClick = {
                                    try {
                                        systemSpeechLauncher.launch(onCreateSystemSpeechIntent())
                                    } catch (_: ActivityNotFoundException) {
                                        statusNotice = "نافذة صوت النظام غير متوفرة على هذا الجهاز."
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("صوت النظام")
                            }
                        }
                    }
                }

                if (!statusNotice.isNullOrBlank()) {
                    Text(
                        text = statusNotice.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MagnifierGold
                    )
                }

                val quickQuestions = if (dynamicSuggestions.isNotEmpty()) {
                    dynamicSuggestions
                } else {
                    listOf(
                        "اشرح لي الوحدة 8 الماضي",
                        "الفرق بين a و an",
                        "أصوات العلة الوحدة 3",
                        "كيف أستخدم Do و Does؟",
                        "كيف أحسّن النطق؟"
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickQuestions.forEach { preset ->
                        AssistChip(
                            onClick = { submitQuestion(preset) },
                            label = { Text(preset, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        placeholder = { Text("اسأل كونان أي سؤال بالإنجليزية أو العربية…") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("conan_assistant_input")
                    )
                    IconButton(
                        onClick = {
                            if (isAssistantListening) {
                                onStopAssistantListening()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onStartAssistantListening()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (isAssistantListening) BowtieCrimson else CosmicSurfaceHigh,
                            contentColor = if (isAssistantListening) Color.White else NeonAqua
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("conan_assistant_mic")
                    ) {
                        Icon(
                            imageVector = if (isAssistantListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            contentDescription = if (isAssistantListening) "إيقاف الاستماع" else "اسأل بالصوت"
                        )
                    }
                    Button(
                        onClick = { submitQuestion(questionText) },
                        enabled = questionText.isNotBlank() && !isLoadingAnswer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("conan_assistant_send")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            sheetOpen = false
                            onNavigateToRoute(ConanRoutes.CURRICULUM)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("المنهج والكتاب")
                    }
                    OutlinedButton(
                        onClick = {
                            sheetOpen = false
                            onNavigateToRoute(ConanRoutes.SPEAK)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("محادثة فورية")
                    }
                }
            }
        }
    }
}
