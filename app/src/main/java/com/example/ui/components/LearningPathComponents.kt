package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.LearningNodeStatus
import com.example.domain.model.LearningPathNode
import com.example.domain.model.SemesterPathSummary
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniSemester
import com.example.domain.model.YemeniUnit
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua

@Composable
fun SemesterSwitcherBar(
    selectedSemester: YemeniSemester,
    onSelectSemester: (YemeniSemester) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        YemeniSemester.entries.forEach { semester ->
            val selected = selectedSemester == semester
            FilterChip(
                selected = selected,
                onClick = { onSelectSemester(semester) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricBlue.copy(alpha = 0.35f),
                    selectedLabelColor = NeonAqua
                ),
                label = {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = semester.titleArabic,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = semester.unitRangeArabic,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MagnifierGold else Color.White.copy(alpha = 0.7f)
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("semester_chip_${semester.termNumber}")
            )
        }
    }
}

@Composable
fun SemesterProgressSummaryCard(
    summary: SemesterPathSummary,
    onContinueActiveLesson: (LearningPathNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val progressPct = if (summary.totalCount > 0) {
        (summary.completedCount.toFloat() / summary.totalCount).coerceIn(0f, 1f)
    } else 0f

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHigh),
        border = BorderStroke(1.5.dp, NeonAqua.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مسار ${summary.semester.titleArabic}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${summary.semester.unitRangeArabic} • منجز: ${summary.completedCount} من ${summary.totalCount} درس",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonAqua
                    )
                }
                Surface(
                    color = MagnifierGold.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "+${summary.totalXp} XP",
                        style = MaterialTheme.typography.labelLarge,
                        color = MagnifierGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progressPct },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50)),
                color = ClueEmerald,
                trackColor = Color.White.copy(alpha = 0.14f)
            )

            // 4-Skill Mastery Chips across this semester
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SkillMiniPill("الفهم", summary.avgComprehension, Modifier.weight(1f))
                SkillMiniPill("الإملاء", summary.avgSpelling, Modifier.weight(1f))
                SkillMiniPill("النطق", summary.avgPronunciation, Modifier.weight(1f))
                SkillMiniPill("القواعد", summary.avgGrammar, Modifier.weight(1f))
            }

            summary.nextActiveNode?.let { nextNode ->
                Button(
                    onClick = { onContinueActiveLesson(nextNode) },
                    colors = ButtonDefaults.buttonColors(containerColor = ClueEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("continue_semester_path_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (nextNode.isCompleted) {
                            "مراجعة آخر درس (${nextNode.section.titleArabic.substringAfter(": ").trim()})"
                        } else {
                            "متابعة الدرس التالي: ${nextNode.section.titleArabic}"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillMiniPill(
    label: String,
    score: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CosmicSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1
            )
            Text(
                text = if (score > 0) "$score%" else "—",
                style = MaterialTheme.typography.labelMedium,
                color = if (score >= 70) ClueEmerald else MagnifierGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LearningPathUnitHeader(
    unit: YemeniUnit,
    completedInUnit: Int,
    totalInUnit: Int,
    onOpenBook: (YemeniUnit, YemeniBookType) -> Unit,
    onStartUnitVocabQuiz: (YemeniUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unit.titleArabic,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${unit.pupilBookPageRange} • التقدّم: $completedInUnit / $totalInUnit دروس",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonAqua
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onOpenBook(unit, YemeniBookType.PUPIL_BOOK) },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("الكتاب", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onStartUnitVocabQuiz(unit) },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Spellcheck, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("اختبار الكلمات والإملاء", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun LearningPathLessonNodeCard(
    node: LearningPathNode,
    showConnectorBelow: Boolean,
    onNodeClick: (LearningPathNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when (node.status) {
        LearningNodeStatus.COMPLETED -> ClueEmerald
        LearningNodeStatus.ACTIVE -> MagnifierGold
        LearningNodeStatus.LOCKED -> CosmicBorder.copy(alpha = 0.35f)
    }
    val containerColor = when (node.status) {
        LearningNodeStatus.COMPLETED -> CosmicSurfaceHigh
        LearningNodeStatus.ACTIVE -> ElectricBlue.copy(alpha = 0.22f)
        LearningNodeStatus.LOCKED -> CosmicSurface.copy(alpha = 0.65f)
    }
    val nodeCircleColor = when (node.status) {
        LearningNodeStatus.COMPLETED -> ClueEmerald
        LearningNodeStatus.ACTIVE -> MagnifierGold
        LearningNodeStatus.LOCKED -> CosmicBorder.copy(alpha = 0.45f)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(if (node.status == LearningNodeStatus.ACTIVE) 2.dp else 1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNodeClick(node) }
                .testTag("learning_path_node_${node.section.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(nodeCircleColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (node.status) {
                            LearningNodeStatus.COMPLETED -> Icons.Filled.CheckCircle
                            LearningNodeStatus.ACTIVE -> Icons.Filled.PlayArrow
                            LearningNodeStatus.LOCKED -> Icons.Filled.Lock
                        },
                        contentDescription = when (node.status) {
                            LearningNodeStatus.COMPLETED -> "مكتمل"
                            LearningNodeStatus.ACTIVE -> "الدرس الحالي المفتوح"
                            LearningNodeStatus.LOCKED -> "درس مقفل"
                        },
                        tint = if (node.status == LearningNodeStatus.ACTIVE) Color.Black else Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = node.section.titleArabic,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (node.isLocked) Color.White.copy(alpha = 0.55f) else Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (node.status) {
                            LearningNodeStatus.COMPLETED -> {
                                val score = node.record?.bestScore ?: 100
                                "مكتمل • أفضل نتيجة: $score%"
                            }
                            LearningNodeStatus.ACTIVE -> "مفتوح الآن • اضغط للبدء والتدريب"
                            LearningNodeStatus.LOCKED -> "مقفل — أتمّ الدرس السابق لفتحه"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when (node.status) {
                            LearningNodeStatus.COMPLETED -> ClueEmerald
                            LearningNodeStatus.ACTIVE -> MagnifierGold
                            LearningNodeStatus.LOCKED -> Color.White.copy(alpha = 0.5f)
                        }
                    )
                }
            }
        }

        if (showConnectorBelow) {
            Box(
                modifier = Modifier
                    .padding(start = 36.dp)
                    .width(3.dp)
                    .height(14.dp)
                    .background(
                        if (node.isCompleted) ClueEmerald.copy(alpha = 0.7f)
                        else CosmicBorder.copy(alpha = 0.4f)
                    )
            )
        }
    }
}
