package com.gujaratexam.quiz

import android.app.Application
import com.gujaratexam.quiz.data.db.QuizDatabase
import com.gujaratexam.quiz.data.prefs.UserPreferences
import com.gujaratexam.quiz.data.repository.QuizRepository

class QuizApp : Application() {
    val database: QuizDatabase by lazy { QuizDatabase.getInstance(this) }
    val repository: QuizRepository by lazy { QuizRepository(database) }
    val preferences: UserPreferences by lazy { UserPreferences(this) }
}
