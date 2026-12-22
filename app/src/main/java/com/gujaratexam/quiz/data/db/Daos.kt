package com.gujaratexam.quiz.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class DateCountRow(
    val questionDate: String,
    val cnt: Int
)

@Dao
interface QuestionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(questions: List<QuestionEntity>)

    @Upsert
    suspend fun upsertAll(questions: List<QuestionEntity>)

    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE questionDate = :date ORDER BY id ASC")
    suspend fun getByDate(date: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE subject = :subject ORDER BY questionDate DESC, id ASC")
    suspend fun getBySubject(subject: String): List<QuestionEntity>

    @Query("SELECT * FROM questions ORDER BY questionDate DESC, id ASC")
    suspend fun getAll(): List<QuestionEntity>

    @Query("SELECT COUNT(*) FROM questions WHERE questionDate = :date")
    suspend fun countByDate(date: String): Int

    @Query("SELECT COUNT(*) FROM questions WHERE subject = :subject")
    fun observeCountBySubject(subject: String): Flow<Int>

    @Query("SELECT questionDate, COUNT(*) AS cnt FROM questions GROUP BY questionDate ORDER BY questionDate DESC")
    fun observeDatesWithCounts(): Flow<List<DateCountRow>>
}

@Dao
interface DailySetDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(sets: List<DailySetEntity>)

    @Upsert
    suspend fun upsert(dailySet: DailySetEntity)

    @Query("SELECT * FROM daily_sets WHERE date = :date ORDER BY setNumber ASC")
    fun observeByDate(date: String): Flow<List<DailySetEntity>>

    @Query("SELECT * FROM daily_sets WHERE date = :date AND setNumber = :setNumber LIMIT 1")
    suspend fun getSet(date: String, setNumber: Int): DailySetEntity?

    @Query("SELECT DISTINCT date FROM daily_sets WHERE completedAtMillis IS NOT NULL ORDER BY date DESC")
    fun observeCompletedDates(): Flow<List<String>>

    @Query("SELECT DISTINCT date FROM daily_sets WHERE completedAtMillis IS NOT NULL ORDER BY date DESC")
    suspend fun getCompletedDates(): List<String>
}

@Dao
interface AttemptDao {
    @Insert
    suspend fun insert(attempt: AttemptEntity)

    @Query("SELECT COUNT(*) FROM attempts")
    suspend fun countAll(): Int
}

@Dao
interface QuestionStateDao {
    @Query("SELECT * FROM question_state WHERE questionId = :questionId LIMIT 1")
    suspend fun get(questionId: String): QuestionStateEntity?

    @Query("SELECT * FROM question_state WHERE questionId IN (:questionIds)")
    suspend fun getByIds(questionIds: List<String>): List<QuestionStateEntity>

    @Upsert
    suspend fun upsert(state: QuestionStateEntity)

    @Query("SELECT * FROM question_state WHERE isBookmarked = 1")
    suspend fun getBookmarked(): List<QuestionStateEntity>

    @Query("SELECT * FROM question_state WHERE wrongCount > 0 OR reviewStage IN (1, 2, 3)")
    suspend fun getWrongHistory(): List<QuestionStateEntity>

    @Query("SELECT * FROM question_state WHERE nextReviewDate IS NOT NULL AND nextReviewDate <= :today ORDER BY nextReviewDate ASC")
    suspend fun getDueForReview(today: String): List<QuestionStateEntity>

    @Query("SELECT COUNT(*) FROM question_state WHERE isBookmarked = 1")
    fun observeBookmarkCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM question_state WHERE wrongCount > 0 OR reviewStage IN (1, 2, 3)")
    fun observeWrongCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM question_state WHERE nextReviewDate IS NOT NULL AND nextReviewDate <= :today")
    fun observeDueReviewCount(today: String): Flow<Int>
}
