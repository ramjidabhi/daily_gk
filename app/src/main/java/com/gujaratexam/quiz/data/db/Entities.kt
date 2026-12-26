package com.gujaratexam.quiz.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "questions",
    indices = [
        Index("subject"),
        Index("questionDate")
    ]
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val difficulty: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanation: String,
    val questionDate: String,
    val sourceName: String? = null,
    val sourceUrl: String? = null,
    val sourceQuote: String? = null,
    val isSample: Boolean = false,
    val questionTextEn: String? = null,
    val optionAEn: String? = null,
    val optionBEn: String? = null,
    val optionCEn: String? = null,
    val optionDEn: String? = null,
    val explanationEn: String? = null
)

@Entity(
    tableName = "daily_sets",
    primaryKeys = ["date", "setNumber"]
)
data class DailySetEntity(
    val date: String,
    val setNumber: Int,
    val questionIdsCsv: String,
    val completedAtMillis: Long? = null,
    val bestScore: Int? = null,
    val lastScore: Int? = null
)

@Entity(
    tableName = "attempts",
    indices = [
        Index("questionId"),
        Index("sessionDate")
    ]
)
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: String,
    val sessionDate: String,
    val sessionType: String,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val answeredAtMillis: Long
)

@Entity(tableName = "question_state")
data class QuestionStateEntity(
    @PrimaryKey val questionId: String,
    val isBookmarked: Boolean = false,
    val lastAnsweredCorrect: Boolean? = null,
    val wrongCount: Int = 0,
    val reviewStage: Int = 0,
    val nextReviewDate: String? = null,
    val lastAnsweredAtMillis: Long? = null
)
