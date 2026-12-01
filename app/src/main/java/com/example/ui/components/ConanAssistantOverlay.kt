package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConanSmartAssistantOverlay(
    currentRoute: String,
    isSpeakingTts: Boolean,
    listenState: SpeechListenState,
    onNavigateToRoute: (String) -> Unit,
    onSpeakEnglish: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var sheetOpen by remember { mutableStateOf(false) }
    var questionText by remember { mutableStateOf("") }
    var lastAnswer by remember(currentRoute) {
        mutableStateOf(YemeniCurriculumCatalog.answerStudentQuestion("", currentRoute))
    }

    val isListening = listenState is SpeechListenState.Listening
    val isActiveVoice = isSpeakingTts || isListening
    val infiniteTransition = rememberInfiniteTransition(label = "conanBubblePulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActiveVoice) 1.1f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActiveVoice) 480 else 1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "conanScale"
    )

    val avatarRes = if (isListening) {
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
                color = if (isActiveVoice) BowtieCrimson else MagnifierGold
            ),
            shadowElevation = 8.dp,
            modifier = Modifier
                .scale(pulse)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable {
                    lastAnswer = YemeniCurriculumCatalog.answerStudentQuestion("", currentRoute)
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
                            tint = MagnifierGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = when {
                                isListening -> "أستمع…"
                                isSpeakingTts -> "يتحدث…"
                                else -> "اسأل كونان"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    AnimatedVisibility(visible = currentRoute == ConanRoutes.YEMEN_7TH) {
                        Text(
                            text = "مدرس الصف 7",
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
            onDismissRequest = { sheetOpen = false },
            containerColor = CosmicSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                            text = "المساعد الذكي كونان",
                            style = MaterialTheme.typography.titleLarge,
                            color = MagnifierGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "أستاذك الخصوصي لشرح المنهج اليمني (الصف 7) وتصحيح النطق",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonAqua
                        )
                    }
                    IconButton(
                        onClick = { onSpeakEnglish("Hello! Ask me about any English lesson or pronunciation.") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "ترحيب صوتي", tint = NeonAqua)
                    }
                }

                Surface(
                    color = CosmicSurfaceHigh,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lastAnswer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                val quickQuestions = listOf(
                    "اشرح لي الوحدة 8 الماضي",
                    "الفرق بين a و an",
                    "أصوات العلة الوحدة 3",
                    "قاعدة الوقت والساعة",
                    "كيف أحسّن النطق؟"
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickQuestions.forEach { preset ->
                        AssistChip(
                            onClick = {
                                lastAnswer = YemeniCurriculumCatalog.answerStudentQuestion(preset, currentRoute)
                            },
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
                        placeholder = { Text("اكتب سؤالك لكونان (مثلاً: الوحدة 6)...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("conan_assistant_input")
                    )
                    Button(
                        onClick = {
                            if (questionText.isNotBlank()) {
                                lastAnswer = YemeniCurriculumCatalog.answerStudentQuestion(questionText, currentRoute)
                                questionText = ""
                            }
                        },
                        enabled = questionText.isNotBlank(),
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
                            onNavigateToRoute(ConanRoutes.YEMEN_7TH)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("كتاب الصف 7")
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
