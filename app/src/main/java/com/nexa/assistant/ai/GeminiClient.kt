package com.nexa.assistant.ai

import com.nexa.assistant.data.ModelOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class RateLimitedException(message: String) : Exception(message)
class InvalidKeyException(message: String) : Exception(message)
class ModelNotFoundException(message: String) : Exception(message)
class ThinkingUnsupportedException(message: String) : Exception(message)
class GeminiException(message: String) : Exception(message)

data class FunctionCall(val name: String, val args: JSONObject)

/**
 * [content] is the model's reply exactly as Gemini sent it (including any hidden "thought signatures"),
 * so it can be sent back untouched during multi-step tool use.
 */
data class RawResult(
    val content: JSONObject,
    val text: String,
    val calls: List<FunctionCall>,
    val totalTokens: Int
)

/** Talks to the Google AI Studio (Gemini) REST API directly - no extra libraries needed. */
class GeminiClient {

    companion object {
        private const val BASE = "https://generativelanguage.googleapis.com/v1beta"

        fun textContent(role: String, text: String): JSONObject =
            JSONObject()
                .put("role", role)
                .put("parts", JSONArray().put(JSONObject().put("text", text)))
    }

    /**
     * [thinkingLevel] is "low" / "high" or null (model default). If a model does not understand it,
     * the request is repeated automatically without it.
     */
    suspend fun generate(
        apiKey: String,
        model: String,
        systemPrompt: String,
        contents: JSONArray,
        tools: JSONArray?,
        temperature: Float,
        thinkingLevel: String?
    ): RawResult {
        return try {
            call(apiKey, model, systemPrompt, contents, tools, temperature, thinkingLevel)
        } catch (e: ThinkingUnsupportedException) {
            call(apiKey, model, systemPrompt, contents, tools, temperature, null)
        }
    }

    private suspend fun call(
        apiKey: String,
        model: String,
        systemPrompt: String,
        contents: JSONArray,
        tools: JSONArray?,
        temperature: Float,
        thinkingLevel: String?
    ): RawResult = withContext(Dispatchers.IO) {
        val gen = JSONObject().put("temperature", temperature.toDouble())
        if (thinkingLevel != null) {
            gen.put("thinkingConfig", JSONObject().put("thinkingLevel", thinkingLevel))
        }
        val body = JSONObject()
            .put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            )
            .put("contents", contents)
            .put("generationConfig", gen)
        if (tools != null && tools.length() > 0) body.put("tools", tools)

        val modelId = URLEncoder.encode(model.trim().removePrefix("models/"), "UTF-8")
        val conn = URL("$BASE/models/$modelId:generateContent").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20_000
            conn.readTimeout = 120_000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("x-goog-api-key", apiKey)
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code in 200..299) parse(text) else throw mapError(code, text, thinkingLevel != null)
        } catch (e: IOException) {
            throw GeminiException("No internet or the server could not be reached. Please check your connection.")
        } finally {
            conn.disconnect()
        }
    }

    /** Sends one picture (JPEG, base64) with a question and returns the model's text answer. */
    suspend fun describeImage(apiKey: String, model: String, prompt: String, jpegBase64: String): String =
        withContext(Dispatchers.IO) {
            val parts = JSONArray()
                .put(JSONObject().put("text", prompt))
                .put(JSONObject().put("inlineData", JSONObject().put("mimeType", "image/jpeg").put("data", jpegBase64)))
            val body = JSONObject()
                .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", parts)))
                .put("generationConfig", JSONObject().put("temperature", 0.4))
            val modelId = URLEncoder.encode(model.trim().removePrefix("models/"), "UTF-8")
            val conn = URL("$BASE/models/$modelId:generateContent").openConnection() as HttpURLConnection
            try {
                conn.requestMethod = "POST"
                conn.connectTimeout = 20_000
                conn.readTimeout = 120_000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("x-goog-api-key", apiKey)
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                if (code !in 200..299) throw mapError(code, text, false)
                parse(text).text
            } catch (e: IOException) {
                throw GeminiException("No internet or the server could not be reached.")
            } finally {
                conn.disconnect()
            }
        }

    /** Every model this key can use for chat (used by "Fetch all models" in Settings). */
    suspend fun listModels(apiKey: String): List<ModelOption> = withContext(Dispatchers.IO) {
        val out = mutableListOf<ModelOption>()
        var pageToken: String? = null
        var pages = 0
        do {
            val url = "$BASE/models?pageSize=100" + (pageToken?.let { "&pageToken=" + URLEncoder.encode(it, "UTF-8") } ?: "")
            val conn = URL(url).openConnection() as HttpURLConnection
            try {
                conn.connectTimeout = 20_000
                conn.readTimeout = 30_000
                conn.setRequestProperty("x-goog-api-key", apiKey)
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                if (code !in 200..299) throw mapError(code, text, false)
                val root = JSONObject(text)
                val arr = root.optJSONArray("models")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val m = arr.getJSONObject(i)
                        val id = m.optString("name").removePrefix("models/")
                        val methods = m.optJSONArray("supportedGenerationMethods")
                        var canChat = false
                        if (methods != null) {
                            for (j in 0 until methods.length()) if (methods.optString(j) == "generateContent") canChat = true
                        }
                        val lower = id.lowercase()
                        val wanted = (lower.startsWith("gemini") || lower.startsWith("gemma")) &&
                            !lower.contains("embedding") && !lower.contains("image") &&
                            !lower.contains("tts") && !lower.contains("live") && !lower.contains("audio") &&
                            !lower.contains("robotics") && !lower.contains("computer-use")
                        if (canChat && wanted) {
                            out.add(
                                ModelOption(
                                    id,
                                    m.optString("displayName").ifBlank { id },
                                    m.optString("description").take(80)
                                )
                            )
                        }
                    }
                }
                pageToken = root.optString("nextPageToken").ifBlank { null }
            } catch (e: IOException) {
                throw GeminiException("No internet or the server could not be reached.")
            } finally {
                conn.disconnect()
            }
            pages++
        } while (pageToken != null && pages < 5)
        out.distinctBy { it.id }.sortedByDescending { it.id }
    }

    private fun parse(text: String): RawResult {
        val root = JSONObject(text)
        val total = root.optJSONObject("usageMetadata")?.optInt("totalTokenCount", 0) ?: 0
        val candidates = root.optJSONArray("candidates")
        val content = if (candidates != null && candidates.length() > 0) {
            candidates.getJSONObject(0).optJSONObject("content")
        } else null

        val sb = StringBuilder()
        val calls = mutableListOf<FunctionCall>()
        val parts = content?.optJSONArray("parts")
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val p = parts.getJSONObject(i)
                val fc = p.optJSONObject("functionCall")
                if (fc != null) {
                    calls.add(FunctionCall(fc.optString("name"), fc.optJSONObject("args") ?: JSONObject()))
                } else if (!p.optBoolean("thought", false)) {
                    sb.append(p.optString("text", ""))
                }
            }
        }
        if (content == null || (sb.isBlank() && calls.isEmpty())) {
            val reason = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            throw GeminiException(
                if (reason.isNotBlank()) "The request was blocked ($reason)." else "The model returned an empty reply."
            )
        }
        content.put("role", "model")
        return RawResult(content, sb.toString().trim(), calls, total)
    }

    private fun mapError(code: Int, text: String, usedThinking: Boolean): Exception {
        val msg = try {
            JSONObject(text).optJSONObject("error")?.optString("message").orEmpty()
        } catch (e: Exception) {
            ""
        }
        return when {
            code == 429 -> RateLimitedException(msg.ifBlank { "Rate limit reached." })
            code == 401 || code == 403 -> InvalidKeyException(msg.ifBlank { "The API key was rejected." })
            code == 400 && msg.contains("API key", ignoreCase = true) -> InvalidKeyException(msg)
            code == 400 && usedThinking && msg.contains("think", ignoreCase = true) -> ThinkingUnsupportedException(msg)
            code == 404 -> ModelNotFoundException("Model not found. ($msg)")
            else -> GeminiException("Error $code: ${msg.ifBlank { "Something went wrong." }}")
        }
    }
}
