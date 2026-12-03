package com.example

import android.app.Application
import com.example.books.PdfBookPageRenderer
import com.example.data.ai.AiTutorRepository
import com.example.data.ai.GeminiApiClient
import com.example.data.ai.HybridGeminiAiTutorRepository
import com.example.data.local.AppDatabase
import com.example.data.repository.LearningRepository
import com.example.data.repository.SharedPreferencesLearningPathSkillStore
import com.example.data.repository.SharedPreferencesPracticedPhraseStore
import com.example.ocr.OcrProcessor
import com.example.speech.AudioClipRecorder
import com.example.speech.VoiceCoachManager

class ConanAppContainer(application: Application) {
    private val appContext = application.applicationContext

    val database: AppDatabase by lazy { AppDatabase.getInstance(appContext) }
    val phraseStore by lazy { SharedPreferencesPracticedPhraseStore(appContext) }
    val skillStore by lazy { SharedPreferencesLearningPathSkillStore(appContext) }
    val repository: LearningRepository by lazy {
        LearningRepository(
            database.wordDao(),
            database.lessonProgressDao(),
            phraseStore,
            skillStore
        )
    }
    val geminiApiClient: GeminiApiClient by lazy { GeminiApiClient() }
    val aiTutorRepository: AiTutorRepository by lazy {
        HybridGeminiAiTutorRepository(geminiApiClient)
    }
    val ocrProcessor: OcrProcessor by lazy { OcrProcessor(appContext) }
    val pdfRenderer: PdfBookPageRenderer by lazy { PdfBookPageRenderer(appContext) }
    val voiceCoach: VoiceCoachManager by lazy { VoiceCoachManager(appContext) }
    val audioRecorder: AudioClipRecorder by lazy { AudioClipRecorder(appContext) }
}

class ConanApplication : Application() {
    lateinit var container: ConanAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = ConanAppContainer(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        runCatching {
            if (::container.isInitialized) {
                container.voiceCoach.release()
                container.audioRecorder.cancelRecording()
                container.pdfRenderer.clearMemoryCache()
            }
        }
    }
}
