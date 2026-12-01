package com.example.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.example.data.lexicon.OfflineLexicon
import com.example.domain.model.OcrExtractedWord
import com.example.domain.model.OcrKind
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max

data class OcrScanResult(
    val fullRecognizedText: String,
    val detectedObjects: List<OcrExtractedWord>,
    val extractedWords: List<OcrExtractedWord>
)

class OcrProcessor(private val context: Context) {

    private val textRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val imageLabeler by lazy {
        ImageLabeling.getClient(
            ImageLabelerOptions.Builder()
                .setConfidenceThreshold(0.62f)
                .build()
        )
    }

    suspend fun loadBitmapFromUri(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        val maxDim = max(bounds.outWidth, bounds.outHeight)
        val sampleSize = if (maxDim > 1400) (maxDim / 1024).coerceAtLeast(1) else 1

        val orientation = resolver.openInputStream(uri)?.use { stream ->
            runCatching {
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOptions)
        } ?: return@withContext null

        applyExifOrientation(decoded, orientation)
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.preScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.preScale(-1f, 1f)
            }
            else -> return bitmap
        }
        val transformed = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (transformed !== bitmap) {
            bitmap.recycle()
        }
        return transformed
    }

    suspend fun analyzeBitmap(bitmap: Bitmap): OcrScanResult = withContext(Dispatchers.Default) {
        val scaled = scaleBitmapIfNeeded(bitmap, maxSide = 1280)
        val inputImage = InputImage.fromBitmap(scaled, 0)

        val visionText = textRecognizer.process(inputImage).awaitTask()
        val labels = imageLabeler.process(inputImage).awaitTask()

        val rawText = visionText.text.trim()

        // 1. Map recognized text words to Arabic translations via OfflineLexicon
        val wordTokens = rawText
            .split(Regex("[^A-Za-z]+"))
            .map { it.trim() }
            .filter { it.length >= 2 }
            .distinctBy { it.lowercase() }
            .take(24)

        val extractedWords = wordTokens.map { token ->
            val entry = OfflineLexicon.lookup(token)
            if (entry != null) {
                OcrExtractedWord(
                    englishWord = entry.word.replaceFirstChar { it.uppercase() },
                    arabicTranslation = entry.arabic,
                    phonetic = entry.phonetic,
                    partOfSpeech = entry.partOfSpeech,
                    exampleEnglish = entry.exampleEnglish,
                    exampleArabic = entry.exampleArabic,
                    kind = OcrKind.TEXT_OCR,
                    confidence = 0.95f,
                    isDictionaryMatch = true
                )
            } else {
                OcrExtractedWord(
                    englishWord = token.replaceFirstChar { it.uppercase() },
                    arabicTranslation = "كلمة مستخرجة (تحتاج تفعيل الترجمة السحابية أو القاموس الموسع)",
                    phonetic = "/${token.lowercase()}/",
                    partOfSpeech = "كلمة نصية",
                    exampleEnglish = "Detected in text: $token",
                    exampleArabic = "تم استخراجها من النص في الصورة",
                    kind = OcrKind.TEXT_OCR,
                    confidence = 0.85f,
                    isDictionaryMatch = false
                )
            }
        }

        // 2. Map ML Kit detected physical objects to Arabic translations
        val objectWords = labels
            .sortedByDescending { it.confidence }
            .distinctBy { it.text.lowercase() }
            .take(8)
            .map { label ->
                val entry = OfflineLexicon.lookup(label.text)
                if (entry != null) {
                    OcrExtractedWord(
                        englishWord = label.text,
                        arabicTranslation = entry.arabic,
                        phonetic = entry.phonetic,
                        partOfSpeech = entry.partOfSpeech,
                        exampleEnglish = entry.exampleEnglish,
                        exampleArabic = entry.exampleArabic,
                        kind = OcrKind.OBJECT_LABEL,
                        confidence = label.confidence,
                        isDictionaryMatch = true
                    )
                } else {
                    OcrExtractedWord(
                        englishWord = label.text,
                        arabicTranslation = "جسم مكتشف (${(label.confidence * 100).toInt()}%)",
                        phonetic = "/${label.text.lowercase()}/",
                        partOfSpeech = "جسم",
                        exampleEnglish = "I see a ${label.text.lowercase()}.",
                        exampleArabic = "أرى ${label.text} في الصورة.",
                        kind = OcrKind.OBJECT_LABEL,
                        confidence = label.confidence,
                        isDictionaryMatch = false
                    )
                }
            }

        OcrScanResult(
            fullRecognizedText = rawText,
            detectedObjects = objectWords,
            extractedWords = extractedWords
        )
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxSide: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxSide) return bitmap
        val ratio = maxSide.toFloat() / largest.toFloat()
        val newW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val newH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}

private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { e ->
        if (cont.isActive) cont.resumeWithException(e)
    }
    addOnCanceledListener {
        cont.cancel()
    }
}
