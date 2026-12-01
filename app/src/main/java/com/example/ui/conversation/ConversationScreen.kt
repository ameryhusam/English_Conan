package com.example.ui.conversation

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.ChatMessage
import com.example.speech.SpeechListenState
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.LocalModeNoticeBanner
import com.example.ui.components.PronunciationReportCard
import com.example.ui.components.SpeechMicButton
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.ClueEmeraldContainer
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily

private enum class PendingMicAction {
    SPEECH_RECOGNIZER,
    TONE_RECORDER
}

@Composable
fun ConversationScreen(
    viewModel: ConversationViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val listState = rememberLazyListState()
    var typedInput by remember { mutableStateOf("") }
    var fallbackErrorNotice by remember { mutableStateOf<String?>(null) }
    var pendingMicAction by remember { mutableStateOf<PendingMicAction?>(null) }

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
        val action = pendingMicAction
        pendingMicAction = null
        if (granted) {
            fallbackErrorNotice = null
            when (action) {
                PendingMicAction.TONE_RECORDER -> viewModel.toggleAudioClipRecording()
                PendingMicAction.SPEECH_RECOGNIZER, null -> viewModel.toggleMicListening()
            }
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

    val launchSystemSpeechDialog: () -> Unit = {
        try {
            fallbackErrorNotice = null
            systemSpeechLauncher.launch(viewModel.createSystemSpeechIntent())
        } catch (_: ActivityNotFoundException) {
            fallbackErrorNotice = "لا توجد خدمة نوافذ صوتية مثبتة على هذا الجهاز؛ استخدم خانة الكتابة بالأسفل."
        } catch (_: Exception) {
            fallbackErrorNotice = "تعذّر فتح نافذة الصوت، يمكنك كتابة الجملة بالأسفل."
        }
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            try {
                listState.animateScrollToItem(state.messages.lastIndex)
            } catch (_: Exception) {
                // Ignore scroll cancellation if list changes rapidly
            }
        }
    }

    CosmicBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                // Top Conan Listening Header
                Surface(
                    color = CosmicSurface.copy(alpha = 0.94f),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.conan_listening_avatar_1796055549585),
                                contentDescription = "كونان يستمع لنطقك",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFF8EE))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.speak_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = if (state.customPracticeWord != null) {
                                        "تدريب نطق: ${state.customPracticeWord}"
                                    } else if (state.isFreeChatMode) {
                                        "وضع المحادثة الفورية + التصحيح النحوي"
                                    } else {
                                        state.selectedScenario.titleArabic
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonAqua
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleAutoVoice() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_auto_voice_button")
                            ) {
                                Icon(
                                    imageVector = if (state.autoVoiceFeedback) {
                                        Icons.AutoMirrored.Filled.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Filled.VolumeOff
                                    },
                                    contentDescription = "تبديل النطق الصوتي التلقائي",
                                    tint = NeonAqua
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item(key = "free_chat_chip") {
                                FilterChip(
                                    selected = state.isFreeChatMode,
                                    onClick = { viewModel.enableFreeChatMode() },
                                    label = { Text("محادثة فورية حرة") },
                                    modifier = Modifier.testTag("free_chat_mode_chip")
                                )
                            }
                            items(state.scenarios, key = { it.id }) { scenario ->
                                FilterChip(
                                    selected = !state.isFreeChatMode &&
                                        state.customPracticeWord == null &&
                                        state.selectedScenario.id == scenario.id,
                                    onClick = { viewModel.selectScenario(scenario) },
                                    label = { Text(scenario.titleArabic) }
                                )
                            }
                        }
                    }
                }

                // Messages & Inline Pronunciation Reports
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.isFreeChatMode || state.isCloudAiActive) {
                        item(key = "local_notice_banner") {
                            LocalModeNoticeBanner(
                                compact = true,
                                isCloudAiActive = state.isCloudAiActive
                            )
                        }
                    }

                    items(state.messages, key = { it.id }) { msg ->
                        ChatBubbleItem(
                            message = msg,
                            onSpeak = { text, slow -> viewModel.speakText(text, slow) }
                        )
                    }

                    if (state.isProcessingAi) {
                        item(key = "ai_processing_row") {
                            Surface(
                                color = CosmicSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, NeonAqua.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            tint = NeonAqua,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "كونان يحلل الصوت والنبرة ويُجهّز الرد…",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = NeonAqua
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Hint + Quick Replies + Microphone + System Speech Fallback + Input
                Surface(
                    color = CosmicSurface,
                    tonalElevation = 4.dp,
                    border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val uniqueSuggestions = remember(state.suggestedReplies) {
                            state.suggestedReplies.distinct()
                        }
                        if (state.isFreeChatMode && uniqueSuggestions.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(
                                    items = uniqueSuggestions,
                                    key = { index, suggestion -> "${index}_$suggestion" }
                                ) { _, suggestion ->
                                    AssistChip(
                                        onClick = {
                                            viewModel.speakText(suggestion, slow = false)
                                            typedInput = suggestion
                                        },
                                        label = {
                                            Text(
                                                text = suggestion,
                                                fontFamily = PlusJakartaFontFamily,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    )
                                }
                            }
                        } else if (!state.isFreeChatMode && state.customPracticeWord == null) {
                            val turn = state.selectedScenario.turns.getOrNull(state.currentTurnIndex)
                            if (turn != null) {
                                Surface(
                                    color = CosmicSurfaceHigh,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            tint = MagnifierGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "الجملة المقترحة: ${turn.expectedReplyEnglish}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontFamily = PlusJakartaFontFamily,
                                                color = Color.White
                                            )
                                            Text(
                                                text = turn.hintArabic,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.speakText(turn.expectedReplyEnglish, slow = true) },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "استماع للجملة المقترحة ببطء",
                                                tint = NeonAqua
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!hasMicPermission) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.mic_permission_needed),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        pendingMicAction = PendingMicAction.SPEECH_RECOGNIZER
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(stringResource(R.string.grant_mic_permission))
                                }
                            }
                        }

                        if (!state.aiStatusNotice.isNullOrBlank()) {
                            Surface(
                                color = CosmicSurfaceHigh,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MagnifierGold.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = state.aiStatusNotice.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MagnifierGold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.clearAiNotice() },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "إغلاق التنبيه",
                                            tint = MagnifierGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        val listenState = state.listenState
                        if (state.isRecordingAudioClip) {
                            Text(
                                text = "جاري تسجيل صوتك لتحليل النبرة والنطق بـ Gemini AI… اضغط إيقاف عند الانتهاء.",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonAqua
                            )
                        } else if (listenState is SpeechListenState.Listening) {
                            Text(
                                text = if (listenState.partialText.isNotBlank()) {
                                    "أسمع الآن: \"${listenState.partialText}\""
                                } else {
                                    stringResource(R.string.listening_now)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MagnifierGold
                            )
                        } else if (listenState is SpeechListenState.Error) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = listenState.messageArabic,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                if (listenState.needsSystemFallback) {
                                    OutlinedButton(
                                        onClick = launchSystemSpeechDialog,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("system_speech_fallback_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.RecordVoiceOver,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(stringResource(R.string.system_voice_fallback))
                                    }
                                }
                            }
                        }

                        if (fallbackErrorNotice != null) {
                            Text(
                                text = fallbackErrorNotice.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SpeechMicButton(
                                isListening = listenState is SpeechListenState.Listening,
                                rmsDb = (listenState as? SpeechListenState.Listening)?.rmsDb ?: 0f,
                                onClick = {
                                    if (hasMicPermission) {
                                        viewModel.toggleMicListening()
                                    } else {
                                        pendingMicAction = PendingMicAction.SPEECH_RECOGNIZER
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "conversation_mic_button"
                            )
                            if (state.isCloudAiActive) {
                                Button(
                                    onClick = {
                                        if (hasMicPermission) {
                                            viewModel.toggleAudioClipRecording()
                                        } else {
                                            pendingMicAction = PendingMicAction.TONE_RECORDER
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    enabled = !state.isProcessingAi,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (state.isRecordingAudioClip) com.example.ui.theme.BowtieCrimson else CosmicSurfaceHigh,
                                        contentColor = if (state.isRecordingAudioClip) Color.White else NeonAqua
                                    ),
                                    border = BorderStroke(1.dp, NeonAqua.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("conversation_tone_record_button")
                                ) {
                                    Icon(
                                        imageVector = if (state.isRecordingAudioClip) Icons.Filled.Stop else Icons.Filled.GraphicEq,
                                        contentDescription = "تسجيل صوتك لتحليل النبرة",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (state.isRecordingAudioClip) "إيقاف وتحليل" else "تحليل النبرة AI")
                                }
                            }
                            if (!state.isFreeChatMode && state.customPracticeWord == null) {
                                OutlinedButton(
                                    onClick = { viewModel.nextTurn() },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("conversation_next_turn_button")
                                ) {
                                    Text("التالي")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else if (!state.isCloudAiActive) {
                                OutlinedButton(
                                    onClick = launchSystemSpeechDialog,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("conversation_system_voice_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.RecordVoiceOver,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.system_voice_fallback))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = typedInput,
                                onValueChange = { typedInput = it },
                                placeholder = { Text(stringResource(R.string.type_fallback_label)) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("conversation_text_input")
                            )
                            Button(
                                onClick = {
                                    if (typedInput.isNotBlank()) {
                                        viewModel.submitTextAttempt(typedInput)
                                        typedInput = ""
                                    }
                                },
                                enabled = typedInput.isNotBlank(),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("conversation_send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "إرسال النص"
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
private fun ChatBubbleItem(
    message: ChatMessage,
    onSpeak: (String, Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isFromConan) Alignment.Start else Alignment.End
    ) {
        if (message.isFromConan) {
            Card(
                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(0.92f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المحقق كونان",
                            style = MaterialTheme.typography.labelMedium,
                            color = MagnifierGold,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { onSpeak(message.englishText, false) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "استماع لكونان",
                                tint = NeonAqua,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = message.englishText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    if (!message.correctedEnglish.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = ClueEmeraldContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoFixHigh,
                                    contentDescription = null,
                                    tint = ClueEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "الأصح: ${message.correctedEnglish}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = PlusJakartaFontFamily,
                                    color = ClueEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (!message.arabicText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = message.arabicText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                color = ElectricBlue,
                modifier = Modifier.fillMaxWidth(0.86f)
            ) {
                Text(
                    text = message.englishText.ifBlank { "—" },
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = PlusJakartaFontFamily,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            if (message.report != null) {
                Spacer(modifier = Modifier.height(8.dp))
                PronunciationReportCard(
                    report = message.report,
                    onSpeakCorrection = {
                        if (message.report.spokenCorrectionScript.isNotBlank()) {
                            onSpeak(message.report.spokenCorrectionScript, false)
                        }
                    },
                    onSpeakSlowTarget = {
                        onSpeak(message.report.targetPhrase, true)
                    }
                )
            }
        }
    }
}
