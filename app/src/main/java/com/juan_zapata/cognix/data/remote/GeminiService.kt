package com.juan_zapata.cognix.data.remote

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor


class GeminiService {

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .build()

    private val gson = Gson()

    suspend fun generateDeck(
        apiKey: String,
        topic: String,
        count: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey"
            
            val prompt = """
                Generate a learning deck about "$topic".
                Return ONLY valid JSON.
                Format:
                {
                  "deck": { "name": "...", "description": "..." },
                  "cards": [
                    {
                      "templateId": "simple_qa_v1",
                      "content": { "front": "...", "back": "..." }
                    },
                    {
                      "templateId": "cloze_v1",
                      "content": { "text": "The {{c1::atom}} is basic unit." }
                    }
                  ]
                }
                Current count: $count cards.
                Rules:
                1. Only use templates: "simple_qa_v1" or "cloze_v1".
                2. If cloze, MUST contain {{c1::...}}.
                3. Content keys must match template.
                4. No markdown blocks, just raw JSON.
            """.trimIndent()


            
            val rawJsonBody = """
                {
                  "contents": [{
                    "parts":[{
                      "text": "${prompt.replace("\n", "\\n").replace("\"", "\\\"")}"
                    }]
                  }]
                }
            """.trimIndent()

            val request = Request.Builder()
                .url(url)
                .post(rawJsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("API Error: ${response.code} - $responseBody"))
            }

            if (responseBody.isEmpty()) return@withContext Result.failure(Exception("Empty Response"))
            val parsed = JsonParser.parseString(responseBody).asJsonObject
            
            val candidates = parsed.getAsJsonArray("candidates")
            if (candidates == null || candidates.size() == 0) {
                 return@withContext Result.failure(Exception("No candidates returned"))
            }
            
            val text = candidates[0].asJsonObject
                .getAsJsonObject("content")
                .getAsJsonArray("parts")[0].asJsonObject
                .get("text").asString

            // Clean Markdown code blocks if present
            val cleanJson = text.replace("```json", "").replace("```", "").trim()
            
            // STRICT VALIDATION
            validateJson(cleanJson)
            
            Result.success(cleanJson)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun validateJson(json: String) {
        val root = JsonParser.parseString(json).asJsonObject
        if (!root.has("deck") || !root.has("cards")) throw Exception("Missing deck or cards/root")
        
        val cards = root.getAsJsonArray("cards")
        cards.forEach { element ->
            val card = element.asJsonObject
            val templateId = card.get("templateId").asString
            val content = card.getAsJsonObject("content")

            when (templateId) {
                "simple_qa_v1" -> {
                    if (!content.has("front") || !content.has("back")) {
                        throw Exception("Invalid Simple QA structure")
                    }
                }
                "cloze_v1" -> {
                    if (!content.has("text")) throw Exception("Invalid Cloze structure")
                    val text = content.get("text").asString
                    if (!text.contains("{{c")) throw Exception("Cloze missing {{cX::...}}")
                }
                else -> throw Exception("Forbidden template: $templateId")
            }
        }
    }
}
