package com.gujaratexam.quiz.data.sync

import com.gujaratexam.quiz.domain.model.Question
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class SyncResult(
    val synced: Boolean,
    val lastUpdatedIst: String? = null,
    val fetchedQuestions: List<Question> = emptyList(),
    val error: String? = null
)

object RemoteFeedSync {

    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 12_000
    private const val MAX_DAYS_TO_FETCH = 7

    suspend fun fetchLatest(baseUrl: String = FeedConfig.BASE_URL): SyncResult = withContext(Dispatchers.IO) {
        if (!baseUrl.startsWith("https://")) {
            return@withContext SyncResult(synced = false, error = "Feed URL not configured")
        }

        val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        try {
            val indexJson = httpGet("${normalizedBase}index.json")
            val index = RemoteFeedParser.parseIndex(indexJson)

            val allQuestions = mutableListOf<Question>()
            val recentDates = index.dates.sortedDescending().take(MAX_DAYS_TO_FETCH)
            for (day in recentDates) {
                runCatching {
                    val dayJson = httpGet("${normalizedBase}days/$day.json")
                    val parsed = RemoteFeedParser.parseDay(dayJson)
                    allQuestions.addAll(parsed.questions)
                }
            }

            SyncResult(
                synced = true,
                lastUpdatedIst = index.lastUpdatedIst.ifBlank { null },
                fetchedQuestions = allQuestions.distinctBy { it.id }
            )
        } catch (exc: Exception) {
            SyncResult(synced = false, error = exc.message ?: "Network error")
        }
    }

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                error("HTTP $code for $urlStr")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
