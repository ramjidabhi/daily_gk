package com.gujaratexam.quiz.domain.model

enum class Subject {
    MATH_REASONING,
    GK,
    CURRENT_AFFAIRS
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}

enum class SessionType {
    DAILY_SET,
    QUICK_10,
    QUICK_25,
    QUICK_50,
    DUE_REVIEW,
    WRONG_REVIEW,
    BOOKMARKS,
    BY_DATE,
    BY_SUBJECT
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class Question(
    val id: String,
    val subject: Subject,
    val difficulty: Difficulty,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val questionDate: String,
    val sourceName: String? = null,
    val sourceUrl: String? = null,
    val sourceQuote: String? = null,
    val isSample: Boolean = false,
    val isBookmarked: Boolean = false,
    val reviewStage: Int = 0,
    val nextReviewDate: String? = null
) {
    init {
        require(options.size == 4) { "Question $id must have exactly 4 options" }
        require(correctIndex in 0..3) { "Question $id has invalid correctIndex $correctIndex" }
    }
}

data class DailySetSummary(
    val date: String,
    val setNumber: Int,
    val totalQuestions: Int,
    val completedAtMillis: Long?,
    val bestScore: Int?,
    val lastScore: Int?
) {
    val isCompleted: Boolean get() = completedAtMillis != null
}

data class StreakInfo(
    val currentStreak: Int,
    val longestStreak: Int,
    val todayDone: Boolean
)

data class QuizScore(
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val percentage: Int
)

data class DateQuestionCount(
    val date: String,
    val count: Int
)

data class ReviewScheduleState(
    val reviewStage: Int,
    val nextReviewDate: String?,
    val wrongCount: Int
)

data class QuizResultSummary(
    val sessionType: SessionType,
    val setNumber: Int?,
    val score: QuizScore,
    val updatedStreak: StreakInfo
)

data class RevisionOverview(
    val dueReviewCount: Int,
    val wrongCount: Int,
    val bookmarkCount: Int,
    val mathCount: Int,
    val gkCount: Int,
    val caCount: Int,
    val availableDates: List<DateQuestionCount>
)

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val largeText: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 30,
    val lastUpdatedIst: String? = null
)
