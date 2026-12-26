package com.gujaratexam.quiz.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        QuestionEntity::class,
        DailySetEntity::class,
        AttemptEntity::class,
        QuestionStateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun dailySetDao(): DailySetDao
    abstract fun attemptDao(): AttemptDao
    abstract fun questionStateDao(): QuestionStateDao

    companion object {
        const val DB_NAME = "quiz_app.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE questions ADD COLUMN questionTextEn TEXT")
                db.execSQL("ALTER TABLE questions ADD COLUMN optionAEn TEXT")
                db.execSQL("ALTER TABLE questions ADD COLUMN optionBEn TEXT")
                db.execSQL("ALTER TABLE questions ADD COLUMN optionCEn TEXT")
                db.execSQL("ALTER TABLE questions ADD COLUMN optionDEn TEXT")
                db.execSQL("ALTER TABLE questions ADD COLUMN explanationEn TEXT")
            }
        }

        @Volatile
        private var instance: QuizDatabase? = null

        fun getInstance(context: Context): QuizDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuizDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
