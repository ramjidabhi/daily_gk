package com.gujaratexam.quiz.domain.model

enum class Subject {
    MATH_REASONING,
    GK,
    CURRENT_AFFAIRS
}

enum class MathTopic {
    ARITHMETIC,
    PERCENTAGE_INTEREST,
    AVERAGE_RATIO_WORK,
    MENSURATION,
    REASONING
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
    BY_SUBJECT,
    MATH_TOPIC
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppLanguage(val tag: String) {
    GUJARATI("gu"),
    ENGLISH("en"),
    BILINGUAL("gu")
}

enum class SyncStatus {
    IDLE,
    LOADING,
    SUCCESS,
    ERROR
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
    val nextReviewDate: String? = null,
    val questionTextEn: String? = null,
    val optionsEn: List<String>? = null,
    val explanationEn: String? = null
) {
    init {
        require(options.size == 4) { "Question $id must have exactly 4 options" }
        require(correctIndex in 0..3) { "Question $id has invalid correctIndex $correctIndex" }
    }

    fun displayQuestionText(isEnglish: Boolean): String =
        if (isEnglish && !questionTextEn.isNullOrBlank()) questionTextEn else questionText

    fun displayQuestionText(language: AppLanguage): String = when (language) {
        AppLanguage.GUJARATI -> questionText
        AppLanguage.ENGLISH -> questionTextEn?.takeIf { it.isNotBlank() } ?: questionText
        AppLanguage.BILINGUAL -> if (!questionTextEn.isNullOrBlank() && questionTextEn != questionText) {
            "$questionText\n$questionTextEn"
        } else {
            questionText
        }
    }

    fun displayOptions(isEnglish: Boolean): List<String> =
        if (isEnglish && optionsEn != null && optionsEn.size == 4 && optionsEn.all { it.isNotBlank() }) {
            optionsEn
        } else {
            options
        }

    fun displayOptions(language: AppLanguage): List<String> = when (language) {
        AppLanguage.GUJARATI -> options
        AppLanguage.ENGLISH -> displayOptions(isEnglish = true)
        AppLanguage.BILINGUAL -> if (optionsEn != null && optionsEn.size == 4 && optionsEn.all { it.isNotBlank() }) {
            options.zip(optionsEn) { gu, en -> if (gu == en) gu else "$gu / $en" }
        } else {
            options
        }
    }

    fun displayExplanation(isEnglish: Boolean): String =
        if (isEnglish && !explanationEn.isNullOrBlank()) explanationEn else explanation

    fun displayExplanation(language: AppLanguage): String = when (language) {
        AppLanguage.GUJARATI -> explanation
        AppLanguage.ENGLISH -> explanationEn?.takeIf { it.isNotBlank() } ?: explanation
        AppLanguage.BILINGUAL -> if (!explanationEn.isNullOrBlank() && explanationEn != explanation) {
            "$explanation\n$explanationEn"
        } else {
            explanation
        }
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
    val todayDone: Boolean,
    val recentActiveDates: Set<String> = emptySet()
)

data class QuizScore(
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val percentage: Int,
    val negativeMarkPerWrong: Double = 0.0,
    val netScore: Double = correct.toDouble()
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
    val title: String = "",
    val setNumber: Int?,
    val score: QuizScore,
    val updatedStreak: StreakInfo,
    val elapsedSeconds: Int = 0,
    val wasMockMode: Boolean = false,
    val reviewedQuestions: List<Question> = emptyList(),
    val selectedOptions: Map<Int, Int> = emptyMap()
)

data class SavedQuizProgress(
    val title: String,
    val sessionType: SessionType,
    val sessionDate: String,
    val setNumber: Int?,
    val questionIds: List<String>,
    val currentIndex: Int,
    val selectedOptions: Map<Int, Int>,
    val answersCorrect: Map<Int, Boolean>,
    val elapsedSeconds: Int,
    val mockMode: Boolean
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
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val appLanguage: AppLanguage = AppLanguage.GUJARATI,
    val hasSelectedLanguage: Boolean = false,
    val largeText: Boolean = false,
    val reminderEnabled: Boolean = false,
    val morningReminderEnabled: Boolean = true,
    val morningHour: Int = 6,
    val morningMinute: Int = 0,
    val afternoonReminderEnabled: Boolean = true,
    val reminderHour: Int = 13,
    val reminderMinute: Int = 30,
    val nightReminderEnabled: Boolean = true,
    val nightHour: Int = 21,
    val nightMinute: Int = 15,
    val lastUpdatedIst: String? = null,
    val mockMode: Boolean = false,
    val negativeMarking: Double = 0.25,
    val timerEnabled: Boolean = false,
    val studentName: String = "",
    val mobileNumber: String = ""
)
