package com.example.ui.yemen7

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.YemeniBookType
import com.example.ui.theme.BowtieCrimson
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceHigh
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MagnifierGold
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.PlusJakartaFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YemeniBookBrowserPane(
    state: YemeniTutorUiState,
    onSwitchBook: (YemeniBookType) -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onJumpToPage: (Int) -> Unit,
    onSpeakEnglish: (String) -> Unit,
    onPracticeEnglish: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var zoomed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Book Switcher: Pupil's Book 1 vs Workbook 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YemeniBookType.entries.forEach { bookType ->
                FilterChip(
                    selected = state.selectedBookType == bookType,
                    onClick = { onSwitchBook(bookType) },
                    label = {
                        Text(
                            text = if (bookType == YemeniBookType.PUPIL_BOOK) "كتاب الطالب" else "كتاب النشاط",
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("book_switch_${bookType.name.lowercase()}")
                )
            }
        }

        // Page Navigation Controls
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CosmicSurface,
            border = BorderStroke(1.dp, CosmicBorder.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onPreviousPage,
                        enabled = state.currentPdfPage > 1,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("book_prev_page_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "السابق")
                        Text("السابق")
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "صفحة ${state.currentPdfPage} من ${state.totalPdfPages}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MagnifierGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الوحدة ${state.currentPageGuide.unitNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAqua
                        )
                    }

                    OutlinedButton(
                        onClick = onNextPage,
                        enabled = state.currentPdfPage < state.totalPdfPages,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("book_next_page_button")
                    ) {
                        Text("التالي")
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "التالي")
                    }
                }

                // Quick Jump to Any Unit's Exact Page
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { zoomed = !zoomed },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (zoomed) Icons.Filled.ZoomOut else Icons.Filled.ZoomIn,
                            contentDescription = if (zoomed) "تصغير الصفحة" else "تكبير الصفحة",
                            tint = NeonAqua
                        )
                    }
                    state.units.forEach { u ->
                        val targetPage = if (state.selectedBookType == YemeniBookType.PUPIL_BOOK) {
                            u.pupilStartPdfPage
                        } else {
                            u.workbookStartPdfPage
                        }
                        AssistChip(
                            onClick = { onJumpToPage(targetPage) },
                            label = { Text("وحدة ${u.unitNumber}") }
                        )
                    }
                }
            }
        }

        // Native PdfRenderer Book Page Canvas
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, MagnifierGold.copy(alpha = 0.65f)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            when {
                state.isLoadingPage -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = BowtieCrimson)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "جاري فتح الصفحة من مجلد books…",
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                state.pageError != null -> {
                    Text(
                        text = state.pageError,
                        color = BowtieCrimson,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
                state.pageBitmap != null -> {
                    val bmp = state.pageBitmap
                    val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (zoomed) Modifier.horizontalScroll(rememberScrollState()) else Modifier
                            )
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "صفحة ${state.currentPdfPage} من الكتاب",
                            contentScale = ContentScale.Fit,
                            modifier = if (zoomed) {
                                Modifier
                                    .width(580.dp)
                                    .aspectRatio(aspect)
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(aspect)
                            }
                        )
                    }
                }
            }
        }

        // Conan Live Private Tutor Explanation for This Exact Page
        val guide = state.currentPageGuide
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CosmicSurfaceHigh),
            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("conan_page_tutor_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.conan_mentor_avatar_1796055548900),
                        contentDescription = "شرح الأستاذ كونان لهذه الصفحة",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF8EE))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MagnifierGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "شرح الأستاذ كونان للصفحة",
                                style = MaterialTheme.typography.labelLarge,
                                color = MagnifierGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = guide.pageTitleArabic,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = guide.tutorExplanationArabic,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (guide.keyWords.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        guide.keyWords.forEach { (en, ar) ->
                            AssistChip(
                                onClick = { onSpeakEnglish(en) },
                                label = {
                                    Text(
                                        text = "$en = $ar",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            )
                        }
                    }
                }

                if (guide.spokenExamples.isNotEmpty()) {
                    Text(
                        text = "أمثلة من هذه الصفحة للتدرب:",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonAqua
                    )
                    guide.spokenExamples.forEach { example ->
                        Surface(
                            color = CosmicSurface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = example,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = PlusJakartaFontFamily,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onSpeakEnglish(example) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "استماع للمثال",
                                        tint = NeonAqua
                                    )
                                }
                                Button(
                                    onClick = { onPracticeEnglish(example) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Mic,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("انطق")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
