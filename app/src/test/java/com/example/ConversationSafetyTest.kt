package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.LocalFallbackAiTutorRepository
import com.example.data.local.AppDatabase
import com.example.data.repository.LearningRepository
import com.example.speech.SpeechListenState
import com.example.speech.VoiceCoachManager
import com.example.ui.conversation.ConversationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ConversationSafetyTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `voiceCoachManager handles missing permission and missing SpeechRecognizer safely without crashing`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val voiceCoach = VoiceCoachManager(app)

        // Denied permission should emit Error instead of throwing SecurityException
        voiceCoach.startListening("conversation")
        val deniedState = voiceCoach.listenState.value
        assertTrue(deniedState is SpeechListenState.Error)

        // Grant permission via Robolectric shadow; missing RecognitionService still must not crash
        shadowOf(app).grantPermissions(Manifest.permission.RECORD_AUDIO)
        voiceCoach.startListening("conversation")
        voiceCoach.stopListening()
        voiceCoach.cancelListening()
        voiceCoach.speakEnglish("Hello Conan")
        voiceCoach.stopSpeaking()
        voiceCoach.release()
    }

    @Test
    fun `conversationViewModel assigns unique IDs across rapid consecutive messages`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val voiceCoach = VoiceCoachManager(context)
        try {
            val repo = LearningRepository(db.wordDao(), db.lessonProgressDao())
            val vm = ConversationViewModel(repo, LocalFallbackAiTutorRepository(), voiceCoach)

            val collectJob = backgroundScope.launch {
                vm.uiState.collect { }
            }

            vm.enableFreeChatMode()
            vm.submitTextAttempt("Hello Conan")
            vm.submitTextAttempt("I like coffee")
            advanceUntilIdle()

            val messages = vm.uiState.value.messages
            val ids = messages.map { it.id }
            assertTrue("Expected at least 5 messages, got ${messages.size}", messages.size >= 5)
            assertEquals("Duplicate ChatMessage IDs would crash LazyColumn!", ids.size, ids.toSet().size)
            collectJob.cancel()
        } finally {
            voiceCoach.release()
            db.close()
        }
    }

    @Test
    fun `audioClipRecorder wraps PCM as valid WAV and handles denied permission without crashing`() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val recorder = com.example.speech.AudioClipRecorder(app)

        var errorText: String? = null
        val started = recorder.startRecording("conversation") { errorText = it }
        assertTrue("Recording without permission must return false", !started)
        assertTrue("Expected clear Arabic permission error", !errorText.isNullOrBlank())

        val pcmSample = ByteArray(3200) { 1 }
        val wav = recorder.wrapPcmAsWav(pcmSample)
        assertEquals(44 + pcmSample.size, wav.size)
        assertEquals("RIFF", String(wav.copyOfRange(0, 4), Charsets.US_ASCII))
        assertEquals("WAVE", String(wav.copyOfRange(8, 12), Charsets.US_ASCII))
        assertEquals("fmt ", String(wav.copyOfRange(12, 16), Charsets.US_ASCII))
        assertEquals("data", String(wav.copyOfRange(36, 40), Charsets.US_ASCII))
    }

    @Test
    fun `conversationViewModel tone recording toggles safely when permission denied`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val voiceCoach = VoiceCoachManager(context)
        val recorder = com.example.speech.AudioClipRecorder(context)
        try {
            val repo = LearningRepository(db.wordDao(), db.lessonProgressDao())
            val vm = ConversationViewModel(repo, LocalFallbackAiTutorRepository(), voiceCoach, recorder)

            val collectJob = backgroundScope.launch {
                vm.uiState.collect { }
            }

            vm.toggleAudioClipRecording()
            advanceUntilIdle()

            assertTrue("Expected Arabic notice when mic permission is denied", !vm.uiState.value.aiStatusNotice.isNullOrBlank())
            assertTrue(!vm.uiState.value.isRecordingAudioClip)
            collectJob.cancel()
        } finally {
            recorder.cancelRecording()
            voiceCoach.release()
            db.close()
        }
    }
}
