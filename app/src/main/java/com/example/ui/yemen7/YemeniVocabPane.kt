package com.example.ui.yemen7

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.domain.model.YemeniUnit
import com.example.domain.model.YemeniVocabItem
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
fun YemeniVocabHeaderControls(
    unit: YemeniUnit,
    filteredCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSaveAllUnitVocab: () -> Unit,
    onStartVocabMasteryQuiz: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        color = CosmicSurfaceHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "قائمة مفردات الوحدة ${unit.unitNumber} ($filteredCount / ${unit.vocabulary.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MagnifierGold,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = onSaveAllUnitVocab,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("save_all_unit_vocab_button")
                ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("حفظ الكل")
                }
            }
            Button(
                onClick = onStartVocabMasteryQuiz,
                colors = ButtonDefaults.buttonColors(containerColor = ClueEmerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("vocab_spelling_mastery_quiz_button")
            ) {
                Icon(Icons.Filled.Spellcheck, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("اختبار الكلمات: الفهم، الإملاء (Spelling)، الترجمة، والنطق", fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("ابحث في مفردات الوحدة بالإنجليزية أو العربية…") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("yemen_vocab_search_input")
            )
        }
    }
}

@Composable
fun YemeniVocabCard(
    item: YemeniVocabItem,
    isSaved: Boolean,
    onSpeak: (Boolean) -> Unit,
    onPractice: () -> Unit,
    onSave: () -> Unit
) {
    val visual = YemeniCurriculumCatalog.visualCueForVocab(item)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = visual, fontSize = 22.sp)
                        Text(
                            text = item.english,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonAqua
                        )
                        if (item.categoryArabic.isNotBlank()) {
                            Surface(
                                color = ElectricBlue.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = item.categoryArabic,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MagnifierGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${item.arabic}  •  ${item.phonetic}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
                IconButton(
                    onClick = onSave,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("save_yemen_vocab_${item.english.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkAdd,
                        contentDescription = "حفظ الكلمة في القاموس",
                        tint = if (isSaved) BowtieCrimson else MagnifierGold
                    )
                }
            }
            Text(
                text = "${item.exampleEnglish}\n${item.exampleArabic}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onSpeak(false) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("استماع")
                }
                OutlinedButton(onClick = { onSpeak(true) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("بطيء")
                }
                Button(onClick = onPractice, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تقييم النطق")
                }
            }
        }
    }
}
