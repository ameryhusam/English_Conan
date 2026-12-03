package com.example.ui.yemen7

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.YemeniExercise
import com.example.domain.model.YemeniExerciseEvaluator
import com.example.domain.model.YemeniExerciseType
import com.example.domain.model.YemeniUnit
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

@Composable
fun YemeniExamHeaderAndFilters(
    unit: YemeniUnit,
    visibleExercises: List<YemeniExercise>,
    state: YemeniTutorUiState,
    onSelectLessonFilter: (String?) -> Unit,
    onSelectTypeFilter: (YemeniExerciseType?) -> Unit,
    onGradeAll: () -> Unit,
    onResetExam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val checkedCount = visibleExercises.count { it.id in state.checkedExerciseIds }
    val correctCount = visibleExercises.count { ex ->
        ex.id in state.checkedExerciseIds && YemeniExerciseEvaluator.isAnswerCorrect(
            ex,
            state.selectedAnswers[ex.id],
            state.typedMissingAnswers[ex.id]
        )
    }
    val pct = if (visibleExercises.isNotEmpty()) (correctCount * 100) / visibleExercises.size else 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = CosmicSurfaceHigh,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MagnifierGold.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, tint = MagnifierGold)
                    Text(
                        text = "تمارين الوحدة ${unit.unitNumber} (كتاب النشاط ${unit.workbookPageRange})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MagnifierGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "النتيجة الحالية: $correctCount / ${visibleExercises.size} ($pct%) • تم تصحيح $checkedCount سؤال",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onGradeAll,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("exam_grade_all_button")
                    ) {
                        Text("تصحيح الأسئلة المجابة")
                    }
                    OutlinedButton(
                        onClick = onResetExam,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("exam_reset_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إعادة")
                    }
                }
            }
        }

        // Lesson Scope Filter: Full Unit or Specific Lesson
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "exam_scope_all") {
                FilterChip(
                    selected = state.selectedExamLessonId == null,
                    onClick = { onSelectLessonFilter(null) },
                    label = { Text("تمارين شاملة للوحدة (${unit.workbookExercises.size})") },
                    modifier = Modifier.testTag("exam_scope_all_chip")
                )
            }
            items(unit.sections, key = { it.id }) { section ->
                FilterChip(
                    selected = state.selectedExamLessonId == section.id,
                    onClick = { onSelectLessonFilter(section.id) },
                    label = { Text(section.titleArabic.substringBefore(":")) },
                    modifier = Modifier.testTag("exam_scope_${section.id}")
                )
            }
        }

        // Question Type Filter: All / Grammar / Missing Letters / Dialogue / Vocab
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item(key = "type_all") {
                FilterChip(
                    selected = state.selectedExerciseTypeFilter == null,
                    onClick = { onSelectTypeFilter(null) },
                    label = { Text("جميع الأنواع") }
                )
            }
            items(YemeniExerciseType.entries, key = { it.name }) { type ->
                FilterChip(
                    selected = state.selectedExerciseTypeFilter == type,
                    onClick = { onSelectTypeFilter(type) },
                    label = { Text(type.labelArabic) },
                    modifier = Modifier.testTag("exam_type_${type.name.lowercase()}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveExamExerciseCard(
    exercise: YemeniExercise,
    selectedOption: String?,
    typedMissingAnswer: String?,
    isChecked: Boolean,
    onSelectOption: (String) -> Unit,
    onTypedMissingChange: (String) -> Unit,
    onCheck: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val isCorrect = isChecked && YemeniExerciseEvaluator.isAnswerCorrect(
        exercise,
        selectedOption,
        typedMissingAnswer
    )
    val hasAttempt = YemeniExerciseEvaluator.hasAttempt(exercise, selectedOption, typedMissingAnswer)
    val borderColor = when {
        !isChecked -> CosmicBorder.copy(alpha = 0.6f)
        isCorrect -> ClueEmerald
        else -> ClueRed
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workbook_exercise_${exercise.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ElectricBlue.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = exercise.type.badgeArabic,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonAqua,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = { onSpeak(exercise.correctAnswer) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "نطق الإجابة", tint = NeonAqua)
                }
            }

            Text(
                text = exercise.promptArabic,
                style = MaterialTheme.typography.labelLarge,
                color = MagnifierGold
            )
            Text(
                text = exercise.questionEnglish,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = PlusJakartaFontFamily,
                color = Color.White
            )

            // Complete-the-Conversation Dialogue Box
            if (exercise.dialogueLines.isNotEmpty()) {
                Surface(
                    color = CosmicSurfaceHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        exercise.dialogueLines.forEach { (speaker, line) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "$speaker:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MagnifierGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = PlusJakartaFontFamily,
                                    color = if (line.contains("____")) NeonAqua else Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!line.contains("____")) {
                                    IconButton(
                                        onClick = { onSpeak(line) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "سماع السطر",
                                            tint = NeonAqua,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Missing Letters Interactive Spelling Area
            if (exercise.type == YemeniExerciseType.MISSING_LETTERS) {
                Surface(
                    color = CosmicSurfaceHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MagnifierGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = exercise.letterMask,
                            style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 3.sp),
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonAqua,
                            textAlign = TextAlign.Center
                        )
                        if (exercise.missingLettersHint.isNotBlank()) {
                            Text(
                                text = exercise.missingLettersHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = typedMissingAnswer.orEmpty(),
                    onValueChange = onTypedMissingChange,
                    label = { Text("اكتب الكلمة كاملة أو الحروف الناقصة فقط") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("missing_letters_input_${exercise.id}")
                )

                Text(
                    text = "أو اختر الإملاء الصحيح السريع:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    exercise.options.forEach { option ->
                        val active = (typedMissingAnswer ?: selectedOption)
                            ?.equals(option, ignoreCase = true) == true
                        AssistChip(
                            onClick = { onSelectOption(option) },
                            label = {
                                Text(
                                    text = option,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    color = if (active) NeonAqua else Color.White
                                )
                            }
                        )
                    }
                }
            } else {
                // Standard Grammar / Dialogue / Vocab Multiple Choice
                exercise.options.forEach { option ->
                    val chosen = selectedOption == option
                    Surface(
                        onClick = { onSelectOption(option) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (chosen) ElectricBlue.copy(alpha = 0.25f) else CosmicSurfaceHigh,
                        border = BorderStroke(1.dp, if (chosen) NeonAqua else CosmicBorder.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = chosen, onClick = { onSelectOption(option) })
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                fontFamily = PlusJakartaFontFamily,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onCheck,
                enabled = hasAttempt,
                colors = ButtonDefaults.buttonColors(containerColor = BowtieCrimson),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("check_exercise_${exercise.id}")
            ) {
                Text("تحقق من الإجابة")
            }

            if (isChecked) {
                Surface(
                    color = if (isCorrect) ClueEmeraldContainer else ClueRedContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (isCorrect) ClueEmerald else ClueRed
                        )
                        Text(
                            text = if (isCorrect) {
                                "أحسنت! الإجابة صحيحة (${exercise.correctAnswer}) — ${exercise.explanationArabic}"
                            } else {
                                "الإجابة الصحيحة: ${exercise.correctAnswer} — ${exercise.explanationArabic}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCorrect) ClueEmerald else ClueRed
                        )
                    }
                }
            }
        }
    }
}
