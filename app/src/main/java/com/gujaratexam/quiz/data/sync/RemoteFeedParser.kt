package com.gujaratexam.quiz.data.sync

import com.gujaratexam.quiz.domain.model.Difficulty
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.Subject
import org.json.JSONObject

data class RemoteFeedIndex(
    val lastUpdatedIst: String,
    val latestDate: String,
    val dates: List<String>
)

data class RemoteDayFeed(
    val date: String,
    val lastUpdatedIst: String,
    val questions: List<Question>
)

object RemoteFeedParser {

    fun parseIndex(json: String): RemoteFeedIndex {
        val obj = JSONObject(json)
        val datesArr = obj.optJSONArray("dates")
        val dates = mutableListOf<String>()
        if (datesArr != null) {
            for (i in 0 until datesArr.length()) {
                val d = datesArr.optString(i).trim()
                if (d.isNotEmpty()) dates.add(d)
            }
        }
        return RemoteFeedIndex(
            lastUpdatedIst = obj.optString("last_updated_ist", ""),
            latestDate = obj.optString("latest_date", dates.firstOrNull().orEmpty()),
            dates = dates
        )
    }

    /**
     * Strictly parses a daily JSON file.
     * Drops any question that is missing source_url, missing source_quote,
     * or does not have 4 unique non-blank options.
     */
    fun parseDay(json: String): RemoteDayFeed {
        val obj = JSONObject(json)
        val feedDate = obj.optString("date", "")
        val lastUpdated = obj.optString("last_updated_ist", "")
        val arr = obj.optJSONArray("questions")
        val valid = mutableListOf<Question>()

        if (arr != null) {
            for (i in 0 until arr.length()) {
                val qObj = arr.optJSONObject(i) ?: continue
                val sourceUrl = qObj.optString("source_url", "").trim()
                val sourceQuote = qObj.optString("source_quote", "").trim()
                if (!sourceUrl.startsWith("http://") && !sourceUrl.startsWith("https://")) continue
                if (sourceQuote.isBlank()) continue

                val id = qObj.optString("id", "").trim()
                val text = qObj.optString("question", "").trim()
                val explanation = qObj.optString("explanation", "").trim()
                val optsArr = qObj.optJSONArray("options") ?: continue
                if (optsArr.length() != 4) continue
                val opts = List(4) { idx -> optsArr.optString(idx, "").trim() }
                if (opts.any { it.isBlank() } || opts.toSet().size != 4) continue

                val correctIndex = qObj.optInt("correct_index", -1)
                if (correctIndex !in 0..3 || id.isBlank() || text.isBlank()) continue

                val subject = when (qObj.optString("subject", "").uppercase()) {
                    "CURRENT_AFFAIRS" -> Subject.CURRENT_AFFAIRS
                    "GK" -> Subject.GK
                    else -> continue
                }
                val difficulty = runCatching {
                    Difficulty.valueOf(qObj.optString("difficulty", "MEDIUM").uppercase())
                }.getOrDefault(Difficulty.MEDIUM)

                val qEn = qObj.optString("question_en", "").trim().ifBlank { null }
                val expEn = qObj.optString("explanation_en", "").trim().ifBlank { null }
                val optsEnArr = qObj.optJSONArray("options_en")
                val optsEn = if (optsEnArr != null && optsEnArr.length() == 4) {
                    List(4) { idx -> optsEnArr.optString(idx, "").trim() }
                        .takeIf { list -> list.all { it.isNotBlank() } && list.toSet().size == 4 }
                } else {
                    null
                }

                valid.add(
                    Question(
                        id = id,
                        subject = subject,
                        difficulty = difficulty,
                        questionText = text,
                        options = opts,
                        correctIndex = correctIndex,
                        explanation = explanation,
                        questionDate = qObj.optString("question_date", feedDate).ifBlank { feedDate },
                        sourceName = qObj.optString("source_name", "").ifBlank { null },
                        sourceUrl = sourceUrl,
                        sourceQuote = sourceQuote,
                        isSample = false,
                        questionTextEn = qEn,
                        optionsEn = optsEn,
                        explanationEn = expEn
                    )
                )
            }
        }

        return RemoteDayFeed(
            date = feedDate,
            lastUpdatedIst = lastUpdated,
            questions = valid
        )
    }
}
