package com.shimu.ai.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GeminiProvider(private val apiKey: String, model: String) : AiProvider {
    private val modelName = model.lowercase().removePrefix("models/").filter { it in "abcdefghijklmnopqrstuvwxyz0123456789-." }.ifEmpty { "gemini-flash-latest" }

    override suspend fun reply(history: List<ChatMessage>): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val contents = JSONArray()
                history.forEach { m ->
                    contents.put(
                        JSONObject()
                            .put("role", if (m.fromUser) "user" else "model")
                            .put("parts", JSONArray().put(JSONObject().put("text", m.text)))
                    )
                }
                val body = JSONObject()
                    .put("contents", contents)
                    .put(
                        "systemInstruction",
                        JSONObject().put("parts", JSONArray().put(JSONObject().put("text", Persona.SYSTEM)))
                    )

                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.connectTimeout = 15000
                conn.readTimeout = 60000
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("x-goog-api-key", apiKey)
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toString().toByteArray()) }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
                if (code !in 200..299) {
                    return@withContext Result.failure(Exception("HTTP $code: " + text.take(300)))
                }

                val parts = JSONObject(text).getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts")
                val sb = StringBuilder()
                for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
                val out = sb.toString().trim()
                if (out.isEmpty()) Result.failure(Exception("খালি উত্তর এসেছে")) else Result.success(out)
            } catch (e: Exception) {
                Result.failure(Exception(e.message ?: "ইন্টারনেট বা অজানা সমস্যা"))
            }
        }
}
