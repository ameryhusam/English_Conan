package com.example.ui.scanner

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.WordEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.OcrExtractedWord
import com.example.domain.model.WordSource
import com.example.ocr.OcrProcessor
import com.example.ocr.OcrScanResult
import com.example.speech.VoiceCoachManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ScannerUiState {
    data object Idle : ScannerUiState
    data class Scanning(val previewBitmap: Bitmap?) : ScannerUiState
    data class Success(
        val previewBitmap: Bitmap?,
        val fullText: String,
        val detectedObjects: List<OcrExtractedWord>,
        val extractedWords: List<OcrExtractedWord>,
        val source: WordSource
    ) : ScannerUiState
    data class Error(val messageArabic: String) : ScannerUiState
}

class ScannerViewModel(
    private val ocrProcessor: OcrProcessor,
    private val repository: LearningRepository,
    private val voiceCoach: VoiceCoachManager
) : ViewModel() {

    private data class RawScanState(
        val isScanning: Boolean = false,
        val bitmap: Bitmap? = null,
        val result: OcrScanResult? = null,
        val source: WordSource = WordSource.GALLERY,
        val error: String? = null
    )

    private val _rawState = MutableStateFlow(RawScanState())

    val uiState: StateFlow<ScannerUiState> = combine(
        _rawState,
        repository.savedWords
    ) { raw, savedWords ->
        val savedSet = savedWords.map { it.englishWord.lowercase() }.toSet()
        when {
            raw.isScanning -> ScannerUiState.Scanning(raw.bitmap)
            raw.error != null -> ScannerUiState.Error(raw.error)
            raw.result != null -> {
                val objectsWithSave = raw.result.detectedObjects.map {
                    it.copy(isSaved = it.englishWord.lowercase() in savedSet)
                }
                val wordsWithSave = raw.result.extractedWords.map {
                    it.copy(isSaved = it.englishWord.lowercase() in savedSet)
                }
                ScannerUiState.Success(
                    previewBitmap = raw.bitmap,
                    fullText = raw.result.fullRecognizedText,
                    detectedObjects = objectsWithSave,
                    extractedWords = wordsWithSave,
                    source = raw.source
                )
            }
            else -> ScannerUiState.Idle
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ScannerUiState.Idle
    )

    fun analyzeManualText(inputText: String) {
        val trimmed = inputText.trim()
        if (trimmed.isBlank()) return
        val translated = com.example.data.lexicon.OfflineLexicon.translateWordsFromText(trimmed)
        val extracted = translated.map { (token, entry) ->
            if (entry != null) {
                OcrExtractedWord(
                    englishWord = entry.word.replaceFirstChar { it.uppercase() },
                    arabicTranslation = entry.arabic,
                    phonetic = entry.phonetic,
                    partOfSpeech = entry.partOfSpeech,
                    exampleEnglish = entry.exampleEnglish,
                    exampleArabic = entry.exampleArabic,
                    kind = com.example.domain.model.OcrKind.TEXT_OCR,
                    confidence = 1.0f,
                    isDictionaryMatch = true
                )
            } else {
                OcrExtractedWord(
                    englishWord = token.replaceFirstChar { it.uppercase() },
                    arabicTranslation = "كلمة مكتوبة (تحتاج تفعيل الترجمة السحابية أو القاموس الموسع)",
                    phonetic = "/${token.lowercase()}/",
                    partOfSpeech = "كلمة",
                    exampleEnglish = "Typed text: $token",
                    exampleArabic = "تمت كتابتها في الباحث الفوري",
                    kind = com.example.domain.model.OcrKind.TEXT_OCR,
                    confidence = 1.0f,
                    isDictionaryMatch = false
                )
            }
        }
        _rawState.value = RawScanState(
            isScanning = false,
            bitmap = null,
            result = OcrScanResult(
                fullRecognizedText = trimmed,
                detectedObjects = emptyList(),
                extractedWords = extracted
            ),
            source = WordSource.LESSON
        )
    }

    fun analyzeGalleryUri(uri: Uri) {
        viewModelScope.launch {
            _rawState.value = RawScanState(isScanning = true, source = WordSource.GALLERY)
            try {
                val bitmap = ocrProcessor.loadBitmapFromUri(uri)
                if (bitmap == null) {
                    _rawState.value = RawScanState(error = "تعذّر قراءة الصورة المختارة، حاول اختيار صورة أخرى.")
                    return@launch
                }
                _rawState.value = RawScanState(isScanning = true, bitmap = bitmap, source = WordSource.GALLERY)
                val result = ocrProcessor.analyzeBitmap(bitmap)
                _rawState.value = RawScanState(
                    isScanning = false,
                    bitmap = bitmap,
                    result = result,
                    source = WordSource.GALLERY
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _rawState.value = RawScanState(
                    error = "حدث خطأ أثناء تحليل الصورة: ${e.localizedMessage ?: "خطأ غير معروف"}"
                )
            }
        }
    }

    fun analyzeCapturedBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            _rawState.value = RawScanState(isScanning = true, bitmap = bitmap, source = WordSource.CAMERA)
            try {
                val result = ocrProcessor.analyzeBitmap(bitmap)
                _rawState.value = RawScanState(
                    isScanning = false,
                    bitmap = bitmap,
                    result = result,
                    source = WordSource.CAMERA
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _rawState.value = RawScanState(
                    error = "تعذّر تحليل لقطة الكاميرا: ${e.localizedMessage ?: "خطأ غير معروف"}"
                )
            }
        }
    }

    fun toggleSaveWord(word: OcrExtractedWord, source: WordSource) {
        viewModelScope.launch {
            if (word.isSaved) {
                repository.removeSavedWordByEnglish(word.englishWord)
            } else {
                repository.saveOcrWord(word, source)
            }
        }
    }

    fun saveWord(word: OcrExtractedWord, source: WordSource) {
        viewModelScope.launch {
            repository.saveOcrWord(word, source)
        }
    }

    fun speakWord(word: String) {
        voiceCoach.speakEnglish(word, slow = false)
    }

    fun clearResult() {
        _rawState.value = RawScanState()
    }

    class Factory(
        private val ocrProcessor: OcrProcessor,
        private val repository: LearningRepository,
        private val voiceCoach: VoiceCoachManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ScannerViewModel(ocrProcessor, repository, voiceCoach) as T
        }
    }
}
