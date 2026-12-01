package com.example.data.ai

import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

sealed interface GeminiResult {
    data class Success(val text: String) : GeminiResult
    data class Failure(val reason: FailureReason, val messageArabic: String) : GeminiResult
}

enum class FailureReason {
    NOT_CONFIGURED,
    UNAUTHORIZED,
    RATE_LIMITED,
    TIMEOUT,
    NETWORK,
    MALFORMED_RESPONSE,
    PROVIDER_ERROR
}

class GeminiApiClient(
    private val apiKeyProvider: () -> String = { BuildConfig.GEMINI_API_KEY },
    private val endpointBaseUrl: String = DEFAULT_ENDPOINT,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()
) {

    companion object {
        const val MODEL_NAME = "gemini-2.5-flash"
        const val DEFAULT_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }

    fun isConfigured(): Boolean {
        val key = apiKeyProvider().trim()
        return key.isNotEmpty() &&
            key != "MY_GEMINI_API_KEY" &&
            !key.contains("YOUR_GEMINI_API_KEY", ignoreCase = true) &&
            !key.contains("PLACEHOLDER", ignoreCase = true)
    }

    suspend fun generateJsonContent(
        systemPrompt: String,
        userPrompt: String,
        audioWavBytes: ByteArray? = null,
        temperature: Double = 0.45
    ): GeminiResult = withContext(Dispatchers.IO) {
        val apiKey = apiKeyProvider().trim()
        if (!isConfigured()) {
            return@withContext GeminiResult.Failure(
                FailureReason.NOT_CONFIGURED,
                "مفتاح Gemini API غير مضاف بعد؛ يعمل التطبيق بالمحرك المحلي."
            )
        }

        try {
            val parts = JSONArray().apply {
                put(JSONObject().put("text", userPrompt))
                if (audioWavBytes != null && audioWavBytes.isNotEmpty()) {
                    val encodedAudio = Base64.encodeToString(audioWavBytes, Base64.NO_WRAP)
                    put(
                        JSONObject().put(
                            "inline_data",
                            JSONObject()
                                .put("mime_type", "audio/wav")
                                .put("data", encodedAudio)
                        )
                    )
                }
            }

            val payload = JSONObject().apply {
                put(
                    "system_instruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", systemPrompt))
                    )
                )
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject()
                            .put("role", "user")
                            .put("parts", parts)
                    )
                )
                put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", temperature)
                        .put("responseMimeType", "application/json")
                )
            }

            val request = Request.Builder()
                .url(endpointBaseUrl)
                .addHeader("x-goog-api-key", apiKey)
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext mapHttpError(response.code, rawBody)
                }
                val extracted = extractCandidateText(rawBody)
                    ?: return@withContext GeminiResult.Failure(
                        FailureReason.MALFORMED_RESPONSE,
                        "استلم التطبيق رداً غير مكتمل من Gemini؛ تم التبديل للرد المحلي."
                    )
                GeminiResult.Success(extracted)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SocketTimeoutException) {
            GeminiResult.Failure(
                FailureReason.TIMEOUT,
                "انتهت مهلة الاتصال بـ Gemini؛ تم استخدام الرد المحلي السريع."
            )
        } catch (_: UnknownHostException) {
            GeminiResult.Failure(
                FailureReason.NETWORK,
                "لا يوجد اتصال بالإنترنت حالياً؛ يعمل كونان بالوضع المحلي."
            )
        } catch (_: IOException) {
            GeminiResult.Failure(
                FailureReason.NETWORK,
                "تعذّر الوصول لخدمة Gemini بسبب الشبكة؛ تم استخدام المحرك المحلي."
            )
        } catch (_: Exception) {
            GeminiResult.Failure(
                FailureReason.PROVIDER_ERROR,
                "حدث خطأ غير متوقع مع Gemini؛ تم تفعيل الرد المحلي الاحتياطي."
            )
        }
    }

    private fun mapHttpError(code: Int, rawBody: String): GeminiResult.Failure {
        val apiMessage = runCatching {
            JSONObject(rawBody).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
        return when (code) {
            401, 403 -> GeminiResult.Failure(
                FailureReason.UNAUTHORIZED,
                "مفتاح Gemini API غير صالح أو يحتاج صلاحيات في لوحة الأسرار."
            )
            429 -> GeminiResult.Failure(
                FailureReason.RATE_LIMITED,
                "تم تجاوز حد الطلبات المؤقت على Gemini؛ تم التبديل للوضع المحلي."
            )
            in 500..599 -> GeminiResult.Failure(
                FailureReason.PROVIDER_ERROR,
                "خدمة Gemini مشغولة مؤقتاً ($code)؛ تم استخدام المساعد المحلي."
            )
            else -> GeminiResult.Failure(
                FailureReason.PROVIDER_ERROR,
                "تعذّر تنفيذ طلب Gemini ($code)${if (apiMessage.isNotBlank()) ": $apiMessage" else ""}."
            )
        }
    }

    internal fun extractCandidateText(rawJson: String): String? {
        return runCatching {
            val root = JSONObject(rawJson)
            val candidates = root.optJSONArray("candidates") ?: return null
            if (candidates.length() == 0) return null
            val content = candidates.getJSONObject(0).optJSONObject("content") ?: return null
            val parts = content.optJSONArray("parts") ?: return null
            for (i in 0 until parts.length()) {
                val text = parts.getJSONObject(i).optString("text").trim()
                if (text.isNotBlank()) return stripJsonCodeFences(text)
            }
            null
        }.getOrNull()
    }

    internal fun stripJsonCodeFences(text: String): String {
        val trimmed = text.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val firstNewline = trimmed.indexOf('\n')
        val lastFence = trimmed.lastIndexOf("```")
        return if (firstNewline in 1 until lastFence) {
            trimmed.substring(firstNewline + 1, lastFence).trim()
        } else {
            trimmed.replace("```json", "").replace("```", "").trim()
        }
    }
}
