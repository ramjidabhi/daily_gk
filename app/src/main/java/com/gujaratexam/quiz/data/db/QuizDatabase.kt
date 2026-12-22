package com.gujaratexam.quiz.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuestionEntity::class,
        DailySetEntity::class,
        AttemptEntity::class,
        QuestionStateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun dailySetDao(): DailySetDao
    abstract fun attemptDao(): AttemptDao
    abstract fun questionStateDao(): QuestionStateDao

    companion object {
        const val DB_NAME = "quiz_app.db"

        @Volatile
        private var instance: QuizDatabase? = null

        fun getInstance(context: Context): QuizDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuizDatabase::class.java,
                    DB_NAME
                ).build().also { instance = it }
            }
        }
    }
}
