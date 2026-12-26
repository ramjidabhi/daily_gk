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
    val downloadedDates: Set<String> = emptySet(),
    val alreadyUpToDate: Boolean = false,
    val error: String? = null
)

object RemoteFeedSync {

    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 12_000
    private const val MAX_DAYS_TO_FETCH = 30

    /**
     * Pure helper: chooses ONLY dates not yet downloaded into Room.
     * If GitHub Pages reports a newer `lastUpdatedIst` timestamp than what we
     * saved locally, we also re-check `latestDate` (for example, if the 7:47 AM
     * retry published additional questions for today).
     */
    fun selectDatesToDownload(
        remoteDates: List<String>,
        latestDate: String,
        remoteLastUpdatedIst: String?,
        localLastUpdatedIst: String?,
        alreadySyncedDates: Set<String>
    ): List<String> {
        val newestFirst = remoteDates.distinct().sortedDescending().take(MAX_DAYS_TO_FETCH)
        val missing = newestFirst.filter { it !in alreadySyncedDates }.toMutableList()
        val timestampChanged = !remoteLastUpdatedIst.isNullOrBlank() &&
            remoteLastUpdatedIst != localLastUpdatedIst
        if (timestampChanged && latestDate.isNotBlank() && latestDate !in missing) {
            missing.add(0, latestDate)
        }
        return missing
    }

    suspend fun fetchLatest(
        baseUrl: String = FeedConfig.BASE_URL,
        alreadySyncedDates: Set<String> = emptySet(),
        localLastUpdatedIst: String? = null
    ): SyncResult = withContext(Dispatchers.IO) {
        if (!baseUrl.startsWith("https://")) {
            return@withContext SyncResult(synced = false, error = "Feed URL not configured")
        }

        val normalizedBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        try {
            val indexJson = httpGet("${normalizedBase}index.json")
            val index = RemoteFeedParser.parseIndex(indexJson)

            val datesToDownload = selectDatesToDownload(
                remoteDates = index.dates,
                latestDate = index.latestDate,
                remoteLastUpdatedIst = index.lastUpdatedIst.ifBlank { null },
                localLastUpdatedIst = localLastUpdatedIst,
                alreadySyncedDates = alreadySyncedDates
            )

            if (datesToDownload.isEmpty()) {
                return@withContext SyncResult(
                    synced = true,
                    lastUpdatedIst = index.lastUpdatedIst.ifBlank { null },
                    fetchedQuestions = emptyList(),
                    downloadedDates = emptySet(),
                    alreadyUpToDate = true
                )
            }

            val allQuestions = mutableListOf<Question>()
            val completedDates = mutableSetOf<String>()
            for (day in datesToDownload) {
                runCatching {
                    val dayJson = httpGet("${normalizedBase}days/$day.json")
                    val parsed = RemoteFeedParser.parseDay(dayJson)
                    allQuestions.addAll(parsed.questions)
                    completedDates.add(day)
                }
            }

            SyncResult(
                synced = true,
                lastUpdatedIst = index.lastUpdatedIst.ifBlank { null },
                fetchedQuestions = allQuestions.distinctBy { it.id },
                downloadedDates = completedDates,
                alreadyUpToDate = false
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
