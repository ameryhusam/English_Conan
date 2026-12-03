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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.LearningPathCalculator
import com.example.domain.model.LessonSkillRecord
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniSemester
import com.example.domain.model.YemeniUnit
import com.example.ui.components.ConanHeroCard
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.LearningPathLessonNodeCard
import com.example.ui.components.LearningPathUnitHeader
import com.example.ui.components.LocalModeNoticeBanner
import com.example.ui.components.SemesterProgressSummaryCard
import com.example.ui.components.SemesterSwitcherBar
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    wordsSavedCount: Int,
    casesSolvedCount: Int,
    isCloudAiActive: Boolean,
    learningPathSkills: Map<String, LessonSkillRecord> = emptyMap(),
    roomProgressBestScores: Map<String, Int> = emptyMap(),
    onNavigateToCurriculum: (YemeniSemester) -> Unit,
    onNavigateToSpeak: () -> Unit,
    onNavigateToDictionary: () -> Unit,
    onStartYemeniLesson: (YemeniLessonSection, Int) -> Unit = { _, _ -> },
    onOpenUnitBook: (Int, YemeniBookType) -> Unit = { _, _ -> },
    onStartUnitVocabQuiz: (YemeniUnit) -> Unit = { _ -> },
    onStartQuickLesson: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSemester by rememberSaveable { mutableStateOf(YemeniSemester.FIRST) }
    val semesterSummary = remember(selectedSemester, learningPathSkills, roomProgressBestScores) {
        LearningPathCalculator.buildSemesterPath(
            semester = selectedSemester,
            skillMap = learningPathSkills,
            roomProgressBestScores = roomProgressBestScores
        )
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val totalSolved = semesterSummary.completedCount.coerceAtLeast(casesSolvedCount)

    CosmicBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SnackbarHost(hostState = snackbarHostState)
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 740.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "hero") {
                    ConanHeroCard(
                        title = stringResource(R.string.home_greeting_title),
                        subtitle = stringResource(R.string.home_greeting_subtitle),
                        rankLabel = if (totalSolved >= 5) stringResource(R.string.rank_master) else stringResource(R.string.rank_silver),
                        wordsSavedCount = wordsSavedCount,
                        casesSolvedCount = totalSolved,
                        totalLessonsCount = 30
                    )
                }

                item(key = "notice") {
                    LocalModeNoticeBanner(compact = true, isCloudAiActive = isCloudAiActive)
                }

                // Semester Switcher directly on the Home Screen (Term 1: Units 1-4 | Term 2: Units 5-8)
                item(key = "semester_switcher") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "اختر الفصل الدراسي ومسار التعلّم:",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        SemesterSwitcherBar(
                            selectedSemester = selectedSemester,
                            onSelectSemester = { selectedSemester = it }
                        )
                    }
                }

                // Active Semester Progress + Quick Continue CTA
                item(key = "semester_summary_${selectedSemester.termNumber}") {
                    SemesterProgressSummaryCard(
                        summary = semesterSummary,
                        onContinueActiveLesson = { node ->
                            onStartYemeniLesson(node.section, node.unit.unitNumber)
                        }
                    )
                }

                // Interactive Semester Learning Path grouped by Unit with Lock/Unlock Progression
                val nodesByUnit = semesterSummary.nodes.groupBy { it.unit }
                nodesByUnit.forEach { (unit, unitNodes) ->
                    item(key = "path_unit_header_${unit.id}") {
                        LearningPathUnitHeader(
                            unit = unit,
                            completedInUnit = unitNodes.count { it.isCompleted },
                            totalInUnit = unitNodes.size,
                            onOpenBook = { u, bookType -> onOpenUnitBook(u.unitNumber, bookType) },
                            onStartUnitVocabQuiz = onStartUnitVocabQuiz
                        )
                    }

                    unitNodes.forEachIndexed { idx, node ->
                        item(key = "path_node_${node.section.id}") {
                            LearningPathLessonNodeCard(
                                node = node,
                                showConnectorBelow = idx < unitNodes.lastIndex,
                                onNodeClick = { clicked ->
                                    if (clicked.isLocked) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("هذا الدرس مقفل — أكمل الدرس السابق بنسبة 60% فأكثر لفتحه.")
                                        }
                                    } else {
                                        onStartYemeniLesson(clicked.section, clicked.unit.unitNumber)
                                    }
                                }
                            )
                        }
                    }
                }

                // Quick Academy Shortcuts
                item(key = "academy_shortcuts_title") {
                    Text(
                        text = "أدوات المذاكرة السريعة",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                item(key = "shortcuts_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardFeatureCard(
                            title = "تصفح المنهج والكتاب",
                            subtitle = selectedSemester.titleArabic,
                            icon = Icons.Filled.School,
                            tint = MagnifierGold,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToCurriculum(selectedSemester) }
                        )
                        DashboardFeatureCard(
                            title = "المحادثة الفورية",
                            subtitle = "تدرّب على الحوار والنطق",
                            icon = Icons.Filled.RecordVoiceOver,
                            tint = NeonAqua,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToSpeak
                        )
                    }
                }

                item(key = "shortcuts_row_2") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardFeatureCard(
                            title = "قاموسي والعدسة",
                            subtitle = "$wordsSavedCount كلمة محفوظة",
                            icon = Icons.Filled.CameraAlt,
                            tint = ClueEmerald,
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToDictionary
                        )
                        DashboardFeatureCard(
                            title = "تحدي القواعد A1–C",
                            subtitle = "تدريب تفاعلي إضافي",
                            icon = Icons.Filled.School,
                            tint = MagnifierGold,
                            modifier = Modifier.weight(1f),
                            onClick = onStartQuickLesson
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(72.dp))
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
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
