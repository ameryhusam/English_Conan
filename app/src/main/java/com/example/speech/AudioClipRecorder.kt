package com.example.speech

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Lightweight PCM-to-WAV recorder for capturing short student speech clips (up to 10s at 16 kHz)
 * so Gemini can analyze genuine vocal tone, intonation, stress, and pronunciation errors.
 */
class AudioClipRecorder(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _rmsDb = MutableStateFlow(0f)
    val rmsDb: StateFlow<Float> = _rmsDb.asStateFlow()

    @Volatile
    private var activeOwner: String = ""
    val currentOwner: String get() = activeOwner

    private var recordJob: Job? = null
    private var audioRecord: AudioRecord? = null
    private var pcmBuffer = ByteArrayOutputStream()

    fun hasRecordPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun startRecording(owner: String, onError: (String) -> Unit = {}): Boolean {
        if (!hasRecordPermission()) {
            onError("يرجى منح إذن الميكروفون أولاً لتسجيل الصوت وتحليل النبرة.")
            return false
        }

        stopRecordingInternal()

        val sampleRate = 16000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val minBufSize = runCatching {
            AudioRecord.getMinBufferSize(sampleRate, channelConfig, encoding)
        }.getOrDefault(-1)

        if (minBufSize <= 0) {
            onError("جهاز التسجيل غير متاح على هذا الهاتف؛ استخدم الميكروفون السريع أو الكتابة.")
            return false
        }

        val bufferSize = maxOf(minBufSize * 2, 4096)
        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                encoding,
                bufferSize
            )
        } catch (_: Throwable) {
            null
        }

        if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
            runCatching { recorder?.release() }
            onError("تعذّر فتح الميكروفون للتسجيل الصوتي؛ استخدم زر التحدث السريع أو اكتب الجملة.")
            return false
        }

        audioRecord = recorder
        pcmBuffer = ByteArrayOutputStream()
        activeOwner = owner
        _isRecording.value = true
        _rmsDb.value = 0f

        recordJob = scope.launch {
            val readBuf = ByteArray(bufferSize)
            val maxBytes = sampleRate * 2 * 10 // cap at ~10 seconds (320 KB PCM)
            try {
                recorder.startRecording()
                while (isActive && _isRecording.value && pcmBuffer.size() < maxBytes) {
                    val read = recorder.read(readBuf, 0, readBuf.size)
                    if (read > 0) {
                        synchronized(pcmBuffer) {
                            pcmBuffer.write(readBuf, 0, read)
                        }
                        _rmsDb.value = computeRmsDb(readBuf, read)
                    } else if (read < 0) {
                        break
                    }
                }
            } catch (_: Throwable) {
                // Stop safely on OEM audio interrupt
            }
        }
        return true
    }

    suspend fun stopAndGetWav(): ByteArray? = withContext(Dispatchers.IO) {
        val hadRecording = _isRecording.value
        _isRecording.value = false
        _rmsDb.value = 0f
        activeOwner = ""

        runCatching { recordJob?.join() }
        recordJob = null
        stopRecorderHardwareOnly()

        if (!hadRecording) return@withContext null
        val pcmBytes = synchronized(pcmBuffer) {
            pcmBuffer.toByteArray()
        }
        if (pcmBytes.size < 1600) { // < 50ms silence/tap
            return@withContext null
        }
        wrapPcmAsWav(pcmBytes, sampleRate = 16000, channels = 1, bitsPerSample = 16)
    }

    fun cancelRecording() {
        _isRecording.value = false
        _rmsDb.value = 0f
        activeOwner = ""
        recordJob?.cancel()
        recordJob = null
        stopRecorderHardwareOnly()
        synchronized(pcmBuffer) {
            pcmBuffer.reset()
        }
    }

    private fun stopRecordingInternal() {
        _isRecording.value = false
        _rmsDb.value = 0f
        recordJob?.cancel()
        recordJob = null
        stopRecorderHardwareOnly()
    }

    private fun stopRecorderHardwareOnly() {
        val recorder = audioRecord
        audioRecord = null
        if (recorder != null) {
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
        }
    }

    private fun computeRmsDb(pcm: ByteArray, length: Int): Float {
        if (length < 2) return 0f
        var sumSq = 0.0
        var samples = 0
        var i = 0
        while (i + 1 < length) {
            val lo = pcm[i].toInt() and 0xFF
            val hi = pcm[i + 1].toInt()
            val sample = ((hi shl 8) or lo).toShort().toDouble()
            sumSq += sample * sample
            samples++
            i += 2
        }
        if (samples == 0) return 0f
        val rms = sqrt(sumSq / samples)
        if (rms <= 1.0) return 0f
        val db = (20.0 * log10(rms / 32768.0)).toFloat()
        return ((db + 55f) / 4.5f).coerceIn(0f, 12f)
    }

    internal fun wrapPcmAsWav(
        pcmData: ByteArray,
        sampleRate: Int = 16000,
        channels: Int = 1,
        bitsPerSample: Int = 16
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val totalAudioLen = pcmData.size
        val totalDataLen = totalAudioLen + 36
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1.toShort()) // PCM format
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(totalAudioLen)
        }.array()

        return header + pcmData
    }
}
