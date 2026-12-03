package com.example.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ConanHeroCard
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.LocalModeNoticeBanner
import com.example.ui.theme.BowtieCrimson
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily

@Composable
fun DashboardScreen(
    wordsSavedCount: Int,
    casesSolvedCount: Int,
    isCloudAiActive: Boolean,
    onNavigateToCurriculum: () -> Unit,
    onNavigateToSpeak: () -> Unit,
    onNavigateToDictionary: () -> Unit,
    onStartQuickLesson: () -> Unit,
    modifier: Modifier = Modifier
) {
    CosmicBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    ConanHeroCard(
                        title = stringResource(R.string.home_greeting_title),
                        subtitle = stringResource(R.string.home_greeting_subtitle),
                        rankLabel = if (casesSolvedCount >= 5) stringResource(R.string.rank_master) else stringResource(R.string.rank_silver),
                        wordsSavedCount = wordsSavedCount,
                        casesSolvedCount = casesSolvedCount,
                        totalLessonsCount = 33
                    )
                }

                item {
                    LocalModeNoticeBanner(compact = true, isCloudAiActive = isCloudAiActive)
                }

                // Quick Continue / Duolingo Lesson CTA Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onStartQuickLesson),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHigh),
                        border = BorderStroke(1.5.dp, NeonAqua.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ابدأ الدرس التفاعلي السريع",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "تعلّم المفردات وتدرّب على النطق بطريقة دولينجو التفاعلية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonAqua
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White)
                        }
                    }
                }

                // Quick Action Grid (Curriculum, Speak, Dictionary)
                item {
                    Text(
                        text = "أقسام الأكاديمية",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardFeatureCard(
                            title = "المنهج الدراسي",
                            subtitle = "الصف 7 + القواعد A1-C",
                            icon = Icons.Filled.School,
                            tint = MagnifierGold,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToCurriculum
                        )
                        DashboardFeatureCard(
                            title = "المحادثة الفورية",
                            subtitle = "حوار ونبرة صوت AI",
                            icon = Icons.Filled.RecordVoiceOver,
                            tint = NeonAqua,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToSpeak
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardFeatureCard(
                            title = "قاموسي والعدسة",
                            subtitle = "كلماتك المحفوظة و OCR",
                            icon = Icons.Filled.CameraAlt,
                            tint = ClueEmerald,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToDictionary
                        )
                        DashboardFeatureCard(
                            title = "إنجازاتي وXP",
                            subtitle = "$wordsSavedCount كلمة • $casesSolvedCount قضايا",
                            icon = Icons.Filled.EmojiEvents,
                            tint = MagnifierGold,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToCurriculum
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardFeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
