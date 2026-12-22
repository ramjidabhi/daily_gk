package com.gujaratexam.quiz.data.sync

/**
 * Set this URL to your real GitHub Pages URL once your repo is published.
 * Example: "https://yourusername.github.io/gujarat-exam-quiz/"
 */
object FeedConfig {
    const val BASE_URL: String = "https://ramjidabhi.github.io/daily_gk/"
    val isConfigured: Boolean get() = BASE_URL.startsWith("https://")
}
