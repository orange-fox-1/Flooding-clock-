package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class TranslationResult(
    val translatedText: String,
    val detectedSourceLang: String
)

object GoogleTranslateClient {

    suspend fun translate(
        text: String,
        sourceLang: String = "auto",
        targetLang: String = "ar"
    ): Result<TranslationResult> = withContext(Dispatchers.IO) {
        val clean = text.trim().take(1500)
        if (clean.isEmpty()) {
            return@withContext Result.success(TranslationResult("", sourceLang))
        }

        runCatching {
            val encodedText = URLEncoder.encode(clean, StandardCharsets.UTF_8.name())
            val sl = URLEncoder.encode(sourceLang, StandardCharsets.UTF_8.name())
            val tl = URLEncoder.encode(targetLang, StandardCharsets.UTF_8.name())
            val endpoint =
                "https://translate.googleapis.com/translate_a/single?client=gtx&sl=$sl&tl=$tl&dt=t&q=$encodedText"

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android) FloatingClock/1.0")
            }

            try {
                val status = conn.responseCode
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val raw = BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use {
                    it.readText()
                }
                if (status !in 200..299) {
                    error("HTTP $status")
                }

                val root = JSONArray(raw)
                val sentences = root.optJSONArray(0)
                val outBuilder = StringBuilder()
                if (sentences != null) {
                    for (i in 0 until sentences.length()) {
                        val segment = sentences.optJSONArray(i)
                        val chunk = segment?.optString(0).orEmpty()
                        outBuilder.append(chunk)
                    }
                }
                val detected = root.optString(2).takeIf { it.isNotBlank() } ?: sourceLang
                TranslationResult(
                    translatedText = outBuilder.toString().trim(),
                    detectedSourceLang = detected
                )
            } finally {
                conn.disconnect()
            }
        }
    }
}
