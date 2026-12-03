package com.example.ui.curriculum

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.BasicsCurriculum
import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.domain.model.BasicsLesson
import com.example.domain.model.CefrLevel
import com.example.domain.model.LearningNodeStatus
import com.example.domain.model.LearningPathCalculator
import com.example.domain.model.LessonSkillRecord
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniLessonSection
import com.example.domain.model.YemeniSemester
import com.example.domain.model.YemeniUnit
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.SemesterSwitcherBar
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily
import kotlinx.coroutines.launch

enum class CurriculumTrack(val titleArabic: String) {
    YEMENI_7TH("منهج الصف السابع (اليمني)"),
    BASICS_ACADEMY("أكاديمية القواعد (A1–C)")
}

@Composable
fun CurriculumHubScreen(
    onOpenYemeniBookReader: (unitNumber: Int, bookType: YemeniBookType) -> Unit,
    onStartYemeniInteractiveLesson: (YemeniUnit) -> Unit,
    onStartBasicsLesson: (BasicsLesson) -> Unit,
    onOpenYemeniUnitOverview: (unitNumber: Int) -> Unit = { _ -> },
    onStartYemeniSectionDuolingo: (YemeniLessonSection, Int) -> Unit = { _, _ -> },
    learningPathSkills: Map<String, LessonSkillRecord> = emptyMap(),
    roomProgressBestScores: Map<String, Int> = emptyMap(),
    onStartVocabMasteryQuiz: (YemeniUnit) -> Unit = { _ -> },
    modifier: Modifier = Modifier
) {
    var activeTrack by rememberSaveable { mutableStateOf(CurriculumTrack.YEMENI_7TH) }
    var selectedSemester by rememberSaveable { mutableStateOf(YemeniSemester.FIRST) }
    var selectedCefrLevel by rememberSaveable { mutableStateOf(CefrLevel.A1) }
    var expandedUnitNumber by rememberSaveable { mutableStateOf<Int?>(1) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val semesterSummary = remember(selectedSemester, learningPathSkills, roomProgressBestScores) {
        LearningPathCalculator.buildSemesterPath(
            semester = selectedSemester,
            skillMap = learningPathSkills,
            roomProgressBestScores = roomProgressBestScores
        )
    }
    val semesterUnits = remember(selectedSemester) {
        YemeniCurriculumCatalog.unitsForSemester(selectedSemester)
    }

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
                // Track Switcher Segment
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CurriculumTrack.entries.forEach { track ->
                            val selected = activeTrack == track
                            FilterChip(
                                selected = selected,
                                onClick = { activeTrack = track },
                                label = {
                                    Text(
                                        text = track.titleArabic,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            )
                        }
                    }
                }

                if (activeTrack == CurriculumTrack.YEMENI_7TH) {
                    item {
                        SemesterSwitcherBar(
                            selectedSemester = selectedSemester,
                            onSelectSemester = { semester ->
                                selectedSemester = semester
                                expandedUnitNumber = if (semester == YemeniSemester.FIRST) 1 else 5
                            }
                        )
                    }

                    item {
                        Text(
                            text = "فهرس ${selectedSemester.titleArabic} (${selectedSemester.unitRangeArabic}) • منجز ${semesterSummary.completedCount} من ${semesterSummary.totalCount} درس",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(semesterUnits, key = { it.unitNumber }) { unit ->
                        val isExpanded = expandedUnitNumber == unit.unitNumber
                        val unitNodes = semesterSummary.nodes.filter { it.unit.unitNumber == unit.unitNumber }
                        YemeniUnitAccordionCard(
                            unit = unit,
                            isExpanded = isExpanded,
                            sectionNodesById = unitNodes.associateBy { it.section.id },
                            onToggleExpand = {
                                expandedUnitNumber = if (isExpanded) null else unit.unitNumber
                            },
                            onOpenBook = { bookType ->
                                onOpenYemeniBookReader(unit.unitNumber, bookType)
                            },
                            onOpenUnitOverview = {
                                onOpenYemeniUnitOverview(unit.unitNumber)
                            },
                            onStartSectionDuolingo = { section, isLocked ->
                                if (isLocked) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("هذا الدرس مقفل حالياً — أتمّ الدرس السابق بنسبة 60% لفتحه.")
                                    }
                                } else {
                                    onStartYemeniSectionDuolingo(section, unit.unitNumber)
                                }
                            },
                            onStartVocabQuiz = {
                                onStartVocabMasteryQuiz(unit)
                            },
                            onStartInteractive = {
                                onStartYemeniInteractiveLesson(unit)
                            }
                        )
                    }
                } else {
                    // Basics CEFR Level Selector
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(CefrLevel.entries, key = { it.code }) { level ->
                                val selected = selectedCefrLevel == level
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedCefrLevel = level },
                                    label = { Text(level.code, fontWeight = FontWeight.Bold) }
                                )
                            }
                        }
                    }

                    val lessons = BasicsCurriculum.lessons.filter { it.cefrLevel == selectedCefrLevel }
                    items(lessons, key = { it.id }) { lesson ->
                        BasicsLessonCard(
                            lesson = lesson,
                            onClick = { onStartBasicsLesson(lesson) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YemeniUnitAccordionCard(
    unit: YemeniUnit,
    isExpanded: Boolean,
    sectionNodesById: Map<String, com.example.domain.model.LearningPathNode>,
    onToggleExpand: () -> Unit,
    onOpenBook: (YemeniBookType) -> Unit,
    onOpenUnitOverview: () -> Unit,
    onStartSectionDuolingo: (YemeniLessonSection, Boolean) -> Unit,
    onStartVocabQuiz: () -> Unit,
    onStartInteractive: () -> Unit
) {
    val completedCount = sectionNodesById.values.count { it.isCompleted }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, if (isExpanded) NeonAqua.copy(alpha = 0.7f) else CosmicBorder.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = ElectricBlue.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "وحدة ${unit.unitNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonAqua,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = unit.titleArabic, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${unit.titleEnglish} • مكتمل $completedCount/${unit.sections.size} دروس • ${unit.vocabulary.size} مفردة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = unit.tutorIntroArabic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenBook(YemeniBookType.PUPIL_BOOK) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("كتاب الطالب (${unit.pupilBookPageRange})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onOpenBook(YemeniBookType.WORKBOOK) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("كتاب النشاط (${unit.workbookPageRange})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenUnitOverview,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("دروس، قاموس مفردات، وتمارين الوحدة (${unit.workbookExercises.size} تمرين)")
                    }

                    OutlinedButton(
                        onClick = onStartVocabQuiz,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("unit_vocab_quiz_btn_${unit.unitNumber}")
                    ) {
                        Icon(Icons.Filled.Spellcheck, contentDescription = null, tint = MagnifierGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("اختبار الكلمات والإملاء والنطق للوحدة ${unit.unitNumber}", color = MagnifierGold, fontWeight = FontWeight.Bold)
                    }

                    // Individual lessons in this unit with sequential Lock / Active / Completed states
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        unit.sections.forEach { section ->
                            val node = sectionNodesById[section.id]
                            val status = node?.status ?: LearningNodeStatus.ACTIVE
                            val isLocked = status == LearningNodeStatus.LOCKED
                            val isCompleted = status == LearningNodeStatus.COMPLETED
                            Surface(
                                color = if (isLocked) CosmicSurface.copy(alpha = 0.7f) else CosmicSurfaceHigh,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (status == LearningNodeStatus.ACTIVE) 1.5.dp else 1.dp,
                                    color = when (status) {
                                        LearningNodeStatus.COMPLETED -> ClueEmerald.copy(alpha = 0.7f)
                                        LearningNodeStatus.ACTIVE -> MagnifierGold.copy(alpha = 0.8f)
                                        LearningNodeStatus.LOCKED -> CosmicBorder.copy(alpha = 0.3f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onStartSectionDuolingo(section, isLocked) }
                                    .testTag("curriculum_lesson_${section.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = section.titleArabic,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isLocked) Color.White.copy(alpha = 0.55f) else Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = when (status) {
                                                LearningNodeStatus.COMPLETED -> "${section.pageLabel} • مكتمل (${node?.record?.bestScore ?: 100}%)"
                                                LearningNodeStatus.ACTIVE -> "${section.pageLabel} • متاح الآن"
                                                LearningNodeStatus.LOCKED -> "${section.pageLabel} • مقفل (أتمّ الدرس السابق)"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (status) {
                                                LearningNodeStatus.COMPLETED -> ClueEmerald
                                                LearningNodeStatus.ACTIVE -> MagnifierGold
                                                LearningNodeStatus.LOCKED -> Color.White.copy(alpha = 0.45f)
                                            }
                                        )
                                    }
                                    Icon(
                                        imageVector = when (status) {
                                            LearningNodeStatus.COMPLETED -> Icons.Filled.CheckCircle
                                            LearningNodeStatus.ACTIVE -> Icons.Filled.PlayCircle
                                            LearningNodeStatus.LOCKED -> Icons.Filled.Lock
                                        },
                                        contentDescription = when (status) {
                                            LearningNodeStatus.COMPLETED -> "مكتمل"
                                            LearningNodeStatus.ACTIVE -> "تشغيل الدرس"
                                            LearningNodeStatus.LOCKED -> "درس مقفل"
                                        },
                                        tint = when (status) {
                                            LearningNodeStatus.COMPLETED -> ClueEmerald
                                            LearningNodeStatus.ACTIVE -> MagnifierGold
                                            LearningNodeStatus.LOCKED -> Color.White.copy(alpha = 0.45f)
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onStartInteractive,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize(),
                        colors = ButtonDefaults.buttonColors(containerColor = ClueEmerald)
                    ) {
                        Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("مراجعة تفاعلية شاملة للوحدة ${unit.unitNumber}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BasicsLessonCard(
    lesson: BasicsLesson,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CosmicSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PlayCircle, contentDescription = null, tint = NeonAqua, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = lesson.titleEnglish, style = MaterialTheme.typography.titleMedium, fontFamily = PlusJakartaFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = lesson.titleArabic, style = MaterialTheme.typography.bodyMedium, color = NeonAqua)
                Text(text = "${lesson.phrases.size} عبارة تدريبية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White)
        }
    }
}
