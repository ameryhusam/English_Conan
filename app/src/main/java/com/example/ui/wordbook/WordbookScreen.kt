package com.example.ui.wordbook

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.lexicon.LexiconEntry
import com.example.data.local.WordEntity
import com.example.domain.model.WordSource
import com.example.ui.components.CosmicBackdrop
import com.example.ui.theme.ClueEmerald
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily

@Composable
fun WordbookScreen(
    viewModel: WordbookViewModel,
    onPracticeWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showFlashcards by remember { mutableStateOf(false) }
    var showQuiz by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingWord by remember { mutableStateOf<WordEntity?>(null) }

    CosmicBackdrop(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            border = BorderStroke(1.dp, CosmicBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.wordbook_title),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "أضف مفرداتك الخاصة وتدرّب على نطقها وإتقانها محلياً",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = CosmicSurfaceHigh,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "${state.masteredCount}/${state.totalWordsCount}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = ClueEmerald
                                            )
                                            Text(
                                                text = "مُتقنة",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(
                                        onClick = { showAddDialog = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("wordbook_add_custom_button")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("إضافة كلمة")
                                    }
                                    if (state.words.isNotEmpty()) {
                                        OutlinedButton(
                                            onClick = { showFlashcards = true },
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("wordbook_flashcards_button")
                                        ) {
                                            Icon(Icons.Filled.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("بطاقات")
                                        }
                                        OutlinedButton(
                                            onClick = { showQuiz = true },
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("wordbook_quiz_button")
                                        ) {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("اختبار مرئي")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = { Text(stringResource(R.string.search_words_hint)) },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wordbook_search_input")
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = state.activeFilter == WordbookFilter.ALL,
                                    onClick = { viewModel.selectFilter(WordbookFilter.ALL) },
                                    label = { Text(stringResource(R.string.filter_all)) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.activeFilter == WordbookFilter.PERSONAL,
                                    onClick = { viewModel.selectFilter(WordbookFilter.PERSONAL) },
                                    label = { Text(stringResource(R.string.filter_personal)) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.activeFilter == WordbookFilter.CAMERA_AND_GALLERY,
                                    onClick = { viewModel.selectFilter(WordbookFilter.CAMERA_AND_GALLERY) },
                                    label = { Text(stringResource(R.string.filter_camera)) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.activeFilter == WordbookFilter.LESSON,
                                    onClick = { viewModel.selectFilter(WordbookFilter.LESSON) },
                                    label = { Text(stringResource(R.string.filter_lessons)) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.activeFilter == WordbookFilter.MASTERED,
                                    onClick = { viewModel.selectFilter(WordbookFilter.MASTERED) },
                                    label = { Text(stringResource(R.string.filter_mastered)) }
                                )
                            }
                        }
                    }

                    if (state.words.isEmpty()) {
                        item {
                            Surface(
                                color = CosmicSurface.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, CosmicBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Book,
                                        contentDescription = null,
                                        tint = MagnifierGold,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.empty_wordbook_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = stringResource(R.string.empty_wordbook_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(state.words, key = { it.id }) { word ->
                            SavedWordCard(
                                word = word,
                                onListen = { viewModel.speakWord(word.englishWord, slow = false) },
                                onListenSlow = { viewModel.speakWord(word.englishWord, slow = true) },
                                onEdit = { editingWord = word },
                                onPractice = { onPracticeWord(word.englishWord) },
                                onToggleMastered = { viewModel.toggleMastered(word) },
                                onDelete = { viewModel.deleteWord(word) }
                            )
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ElectricBlue,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("wordbook_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_custom_word)
                )
            }
        }
    }

    if (showAddDialog) {
        AddOrEditWordDialog(
            initialWord = null,
            onLookupSuggestion = { viewModel.lookupLexiconSuggestion(it) },
            onDismiss = { showAddDialog = false },
            onSave = { en, ar, ph, pos, exEn, exAr ->
                viewModel.addCustomWord(en, ar, ph, pos, exEn, exAr)
                showAddDialog = false
            }
        )
    }

    editingWord?.let { target ->
        AddOrEditWordDialog(
            initialWord = target,
            onLookupSuggestion = { viewModel.lookupLexiconSuggestion(it) },
            onDismiss = { editingWord = null },
            onSave = { en, ar, ph, pos, exEn, exAr ->
                viewModel.updateCustomWord(target.id, en, ar, ph, pos, exEn, exAr)
                editingWord = null
            }
        )
    }

    if (showFlashcards && state.words.isNotEmpty()) {
        FlashcardReviewDialog(
            words = state.words,
            onListen = { viewModel.speakWord(it) },
            onToggleMastered = { viewModel.toggleMastered(it) },
            onDismiss = { showFlashcards = false }
        )
    }

    if (showQuiz) {
        VocabularyQuizDialog(
            words = state.words,
            onListen = { viewModel.speakWord(it) },
            onToggleMastered = { viewModel.toggleMastered(it) },
            onDismiss = { showQuiz = false }
        )
    }
}

@Composable
private fun AddOrEditWordDialog(
    initialWord: WordEntity?,
    onLookupSuggestion: (String) -> LexiconEntry?,
    onDismiss: () -> Unit,
    onSave: (en: String, ar: String, ph: String, pos: String, exEn: String, exAr: String) -> Unit
) {
    var english by remember(initialWord) { mutableStateOf(initialWord?.englishWord.orEmpty()) }
    var arabic by remember(initialWord) { mutableStateOf(initialWord?.arabicTranslation.orEmpty()) }
    var phonetic by remember(initialWord) { mutableStateOf(initialWord?.phonetic.orEmpty()) }
    var partOfSpeech by remember(initialWord) { mutableStateOf(initialWord?.partOfSpeech ?: "مفردة خاصة") }
    var exampleEn by remember(initialWord) { mutableStateOf(initialWord?.exampleEnglish.orEmpty()) }
    var exampleAr by remember(initialWord) { mutableStateOf(initialWord?.exampleArabic.orEmpty()) }

    val suggestion = remember(english) {
        if (english.trim().length >= 2) onLookupSuggestion(english.trim()) else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialWord == null) stringResource(R.string.add_custom_word) else "تعديل المفردة")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("الكلمة أو الجملة بالإنجليزية *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_word_english_input")
                )

                if (suggestion != null) {
                    TextButton(
                        onClick = {
                            arabic = suggestion.arabic
                            phonetic = suggestion.phonetic
                            partOfSpeech = suggestion.partOfSpeech
                            exampleEn = suggestion.exampleEnglish
                            exampleAr = suggestion.exampleArabic
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تعبئة تلقائية من القاموس المحلي: ${suggestion.arabic}")
                    }
                }

                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text("الترجمة العربية *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_word_arabic_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phonetic,
                        onValueChange = { phonetic = it },
                        label = { Text("النطق (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = partOfSpeech,
                        onValueChange = { partOfSpeech = it },
                        label = { Text("التصنيف") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = exampleEn,
                    onValueChange = { exampleEn = it },
                    label = { Text("جملة مثال بالإنجليزية (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(english, arabic, phonetic, partOfSpeech, exampleEn, exampleAr)
                },
                enabled = english.isNotBlank() && arabic.isNotBlank(),
                modifier = Modifier.testTag("custom_word_save_button")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun FlashcardReviewDialog(
    words: List<WordEntity>,
    onListen: (String) -> Unit,
    onToggleMastered: (WordEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val safeIndex = index.coerceIn(0, words.lastIndex)
    val word = words[safeIndex]

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("بطاقة ${safeIndex + 1} من ${words.size}")
                IconButton(onClick = { onListen(word.englishWord) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "استماع للكلمة"
                    )
                }
            }
        },
        text = {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (flipped) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { flipped = !flipped }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!flipped) {
                        Text(
                            text = word.englishWord,
                            style = MaterialTheme.typography.displaySmall,
                            fontFamily = PlusJakartaFontFamily,
                            color = NeonAqua,
                            textAlign = TextAlign.Center
                        )
                        if (word.phonetic.isNotBlank()) {
                            Text(
                                text = word.phonetic,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = PlusJakartaFontFamily
                            )
                        }
                    } else {
                        Text(
                            text = word.arabicTranslation,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        if (word.exampleEnglish.isNotBlank()) {
                            Text(
                                text = word.exampleEnglish,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = PlusJakartaFontFamily,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flip,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "اضغط لقلب البطاقة",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onToggleMastered(word) }) {
                    Text(if (word.mastered) "مُتقنة ✓" else "تحديد كمُتقنة")
                }
                Button(
                    onClick = {
                        flipped = false
                        index = (safeIndex + 1) % words.size
                    }
                ) {
                    Text("التالية")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun SavedWordCard(
    word: WordEntity,
    onListen: () -> Unit,
    onListenSlow: () -> Unit,
    onEdit: () -> Unit,
    onPractice: () -> Unit,
    onToggleMastered: () -> Unit,
    onDelete: () -> Unit
) {
    val sourceLabel = runCatching { WordSource.valueOf(word.source).labelArabic }.getOrDefault("محلي")

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface.copy(alpha = 0.88f)),
        border = BorderStroke(
            width = 1.dp,
            color = if (word.mastered) ClueEmerald.copy(alpha = 0.6f) else CosmicBorder.copy(alpha = 0.6f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                        Text(
                            text = word.englishWord,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = NeonAqua
                        )
                        Surface(
                            color = CosmicSurfaceHigh,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = sourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (word.phonetic.isNotBlank()) {
                        Text(
                            text = word.phonetic,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = PlusJakartaFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onListen,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "استماع",
                            tint = NeonAqua
                        )
                    }
                    IconButton(
                        onClick = onListenSlow,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SlowMotionVideo,
                            contentDescription = "نطق بطيء",
                            tint = MagnifierGold
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "تعديل",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleMastered,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (word.mastered) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = stringResource(R.string.mark_mastered),
                            tint = if (word.mastered) ClueEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "حذف",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = word.arabicTranslation,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            if (word.exampleEnglish.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = word.exampleEnglish,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = PlusJakartaFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (word.practiceCount > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "عدد التدريبات: ${word.practiceCount} • أعلى دقة نطق: ${word.bestScore}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = ClueEmerald
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onPractice,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.practice_word))
            }
        }
    }
}
