package com.gujaratexam.quiz.data.repository

import com.gujaratexam.quiz.data.db.AttemptEntity
import com.gujaratexam.quiz.data.db.DailySetEntity
import com.gujaratexam.quiz.data.db.QuestionEntity
import com.gujaratexam.quiz.data.db.QuestionStateEntity
import com.gujaratexam.quiz.data.db.QuizDatabase
import com.gujaratexam.quiz.data.sample.SampleQuestionBank
import com.gujaratexam.quiz.data.sync.RemoteFeedSync
import com.gujaratexam.quiz.domain.logic.CurrentAffairsSelector
import com.gujaratexam.quiz.domain.logic.DailySetBuilder
import com.gujaratexam.quiz.domain.logic.SpacedRepetition
import com.gujaratexam.quiz.domain.logic.StreakCalculator
import com.gujaratexam.quiz.domain.mathgen.MathReasoningEngine
import com.gujaratexam.quiz.domain.model.DailySetSummary
import com.gujaratexam.quiz.domain.model.DateQuestionCount
import com.gujaratexam.quiz.domain.model.Difficulty
import com.gujaratexam.quiz.domain.model.MathTopic
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.ReviewScheduleState
import com.gujaratexam.quiz.domain.model.RevisionOverview
import com.gujaratexam.quiz.domain.model.SessionType
import com.gujaratexam.quiz.domain.model.StreakInfo
import com.gujaratexam.quiz.domain.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class QuizRepository(private val db: QuizDatabase) {

    private val questionDao = db.questionDao()
    private val dailySetDao = db.dailySetDao()
    private val attemptDao = db.attemptDao()
    private val stateDao = db.questionStateDao()

    suspend fun ensureTodaySeeded(today: LocalDate = LocalDate.now()) {
        val dateStr = today.toString()
        val existingSet1 = dailySetDao.getSet(dateStr, 1)
        if (existingSet1 != null) return

        val mathQuestions = MathReasoningEngine.generateForDate(today)
        val fallback = SampleQuestionBank.buildGkAndCaSamples(dateStr)

        val storedGk = questionDao.getBySubject(Subject.GK.name).map { it.toDomain(null) }
        val storedCa = questionDao.getBySubject(Subject.CURRENT_AFFAIRS.name).map { it.toDomain(null) }

        val chosenGk = CurrentAffairsSelector.selectNewestWithGapFill(
            subject = Subject.GK,
            targetCount = DailySetBuilder.TOTAL_GK,
            pool = storedGk,
            fallbackSamples = fallback
        )
        val chosenCa = CurrentAffairsSelector.selectNewestWithGapFill(
            subject = Subject.CURRENT_AFFAIRS,
            targetCount = DailySetBuilder.TOTAL_CA,
            pool = storedCa,
            fallbackSamples = fallback
        )

        val allToday = mathQuestions + chosenGk + chosenCa
        questionDao.insertAllIgnore(allToday.map { it.toEntity() })

        val sets = DailySetBuilder.buildSets(allToday)
        val entities = sets.mapIndexed { index, list ->
            DailySetEntity(
                date = dateStr,
                setNumber = index + 1,
                questionIdsCsv = list.joinToString(",") { it.id }
            )
        }
        dailySetDao.insertAllIgnore(entities)
    }

    /**
     * Fetches the latest verified GK & Current Affairs JSON from GitHub Pages.
     * Saves them into Room and refreshes any of TODAY's UNSTARTED daily sets
     * so students immediately see fresh live questions instead of offline samples.
     */
    suspend fun syncLatestFromRemote(today: LocalDate = LocalDate.now()): Pair<String?, Int> {
        val result = RemoteFeedSync.fetchLatest()
        if (!result.synced) return null to -1
        if (result.fetchedQuestions.isNotEmpty()) {
            questionDao.upsertAll(result.fetchedQuestions.map { it.toEntity() })
            rebuildUnstartedDailySets(today)
        }
        return result.lastUpdatedIst to result.fetchedQuestions.size
    }

    suspend fun rebuildUnstartedDailySets(today: LocalDate = LocalDate.now()) {
        val dateStr = today.toString()
        val existingSets = (1..DailySetBuilder.SET_COUNT).mapNotNull { dailySetDao.getSet(dateStr, it) }
        if (existingSets.isEmpty()) {
            ensureTodaySeeded(today)
            return
        }
        // Only rebuild if NO set has been completed yet so student history stays untouched
        if (existingSets.any { it.completedAtMillis != null }) return

        val mathQuestions = MathReasoningEngine.generateForDate(today)
        val fallback = SampleQuestionBank.buildGkAndCaSamples(dateStr)
        val storedGk = questionDao.getBySubject(Subject.GK.name).map { it.toDomain(null) }
        val storedCa = questionDao.getBySubject(Subject.CURRENT_AFFAIRS.name).map { it.toDomain(null) }

        val chosenGk = CurrentAffairsSelector.selectNewestWithGapFill(
            subject = Subject.GK,
            targetCount = DailySetBuilder.TOTAL_GK,
            pool = storedGk,
            fallbackSamples = fallback
        )
        val chosenCa = CurrentAffairsSelector.selectNewestWithGapFill(
            subject = Subject.CURRENT_AFFAIRS,
            targetCount = DailySetBuilder.TOTAL_CA,
            pool = storedCa,
            fallbackSamples = fallback
        )

        val allToday = mathQuestions + chosenGk + chosenCa
        questionDao.insertAllIgnore(allToday.map { it.toEntity() })
        val sets = DailySetBuilder.buildSets(allToday)
        val entities = sets.mapIndexed { index, list ->
            DailySetEntity(
                date = dateStr,
                setNumber = index + 1,
                questionIdsCsv = list.joinToString(",") { it.id }
            )
        }
        entities.forEach { dailySetDao.upsert(it) }
    }

    suspend fun getMathTopicQuestions(topic: MathTopic, today: LocalDate = LocalDate.now(), count: Int = 15): List<Question> {
        val generated = MathReasoningEngine.generateByTopic(topic, today, count)
        questionDao.insertAllIgnore(generated.map { it.toEntity() })
        return attachStates(generated.map { it.toEntity() })
    }

    suspend fun getQuestionsByOrderedIds(ids: List<String>): List<Question> = loadOrderedQuestions(ids)

    fun observeDailySets(today: LocalDate = LocalDate.now()): Flow<List<DailySetSummary>> {
        val dateStr = today.toString()
        return dailySetDao.observeByDate(dateStr).map { rows ->
            rows.map { row ->
                val count = if (row.questionIdsCsv.isBlank()) 0 else row.questionIdsCsv.split(",").size
                DailySetSummary(
                    date = row.date,
                    setNumber = row.setNumber,
                    totalQuestions = count,
                    completedAtMillis = row.completedAtMillis,
                    bestScore = row.bestScore,
                    lastScore = row.lastScore
                )
            }
        }
    }

    fun observeStreak(today: LocalDate = LocalDate.now()): Flow<StreakInfo> {
        return dailySetDao.observeCompletedDates().map { dates ->
            StreakCalculator.calculate(dates.toSet(), today)
        }
    }

    suspend fun getStreakSnapshot(today: LocalDate = LocalDate.now()): StreakInfo {
        val completed = dailySetDao.getCompletedDates().toSet()
        return StreakCalculator.calculate(completed, today)
    }

    suspend fun isTodayAnySetCompleted(today: LocalDate = LocalDate.now()): Boolean {
        return getStreakSnapshot(today).todayDone
    }

    fun observeRevisionOverview(today: LocalDate = LocalDate.now()): Flow<RevisionOverview> {
        val dateStr = today.toString()
        return combine(
            stateDao.observeDueReviewCount(dateStr),
            stateDao.observeWrongCount(),
            stateDao.observeBookmarkCount(),
            questionDao.observeCountBySubject(Subject.MATH_REASONING.name),
            questionDao.observeCountBySubject(Subject.GK.name),
            questionDao.observeCountBySubject(Subject.CURRENT_AFFAIRS.name),
            questionDao.observeDatesWithCounts()
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val dateRows = values[6] as List<com.gujaratexam.quiz.data.db.DateCountRow>
            RevisionOverview(
                dueReviewCount = values[0] as Int,
                wrongCount = values[1] as Int,
                bookmarkCount = values[2] as Int,
                mathCount = values[3] as Int,
                gkCount = values[4] as Int,
                caCount = values[5] as Int,
                availableDates = dateRows.map { DateQuestionCount(it.questionDate, it.cnt) }
            )
        }
    }

    suspend fun getDailySetQuestions(date: String, setNumber: Int): List<Question> {
        val set = dailySetDao.getSet(date, setNumber) ?: return emptyList()
        val ids = set.questionIdsCsv.split(",").filter { it.isNotBlank() }
        return loadOrderedQuestions(ids)
    }

    suspend fun getQuickQuizQuestions(count: Int): List<Question> {
        val all = questionDao.getAll()
        val picked = all.shuffled().take(count)
        return attachStates(picked)
    }

    suspend fun getDueReviewQuestions(today: LocalDate = LocalDate.now()): List<Question> {
        val dueStates = stateDao.getDueForReview(today.toString())
        return loadOrderedQuestions(dueStates.map { it.questionId })
    }

    suspend fun getWrongQuestions(): List<Question> {
        val wrongStates = stateDao.getWrongHistory()
        return loadOrderedQuestions(wrongStates.map { it.questionId })
    }

    suspend fun getBookmarkedQuestions(): List<Question> {
        val bookmarked = stateDao.getBookmarked()
        return loadOrderedQuestions(bookmarked.map { it.questionId })
    }

    suspend fun getQuestionsByDate(date: String): List<Question> {
        return attachStates(questionDao.getByDate(date))
    }

    suspend fun getQuestionsBySubject(subject: Subject): List<Question> {
        return attachStates(questionDao.getBySubject(subject.name))
    }

    suspend fun recordAnswer(
        questionId: String,
        selectedIndex: Int,
        isCorrect: Boolean,
        sessionType: SessionType,
        today: LocalDate = LocalDate.now(),
        nowMillis: Long = System.currentTimeMillis()
    ) {
        attemptDao.insert(
            AttemptEntity(
                questionId = questionId,
                sessionDate = today.toString(),
                sessionType = sessionType.name,
                selectedIndex = selectedIndex,
                isCorrect = isCorrect,
                answeredAtMillis = nowMillis
            )
        )

        val current = stateDao.get(questionId) ?: QuestionStateEntity(questionId = questionId)
        val nextSchedule = SpacedRepetition.nextState(
            current = ReviewScheduleState(
                reviewStage = current.reviewStage,
                nextReviewDate = current.nextReviewDate,
                wrongCount = current.wrongCount
            ),
            answeredCorrect = isCorrect,
            today = today
        )

        stateDao.upsert(
            current.copy(
                lastAnsweredCorrect = isCorrect,
                wrongCount = nextSchedule.wrongCount,
                reviewStage = nextSchedule.reviewStage,
                nextReviewDate = nextSchedule.nextReviewDate,
                lastAnsweredAtMillis = nowMillis
            )
        )
    }

    suspend fun markDailySetCompleted(
        date: String,
        setNumber: Int,
        score: Int,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val existing = dailySetDao.getSet(date, setNumber) ?: return
        val newBest = maxOf(existing.bestScore ?: 0, score)
        dailySetDao.upsert(
            existing.copy(
                completedAtMillis = existing.completedAtMillis ?: nowMillis,
                lastScore = score,
                bestScore = newBest
            )
        )
    }

    suspend fun toggleBookmark(questionId: String): Boolean {
        val current = stateDao.get(questionId) ?: QuestionStateEntity(questionId = questionId)
        val newValue = !current.isBookmarked
        stateDao.upsert(current.copy(isBookmarked = newValue))
        return newValue
    }

    private suspend fun loadOrderedQuestions(ids: List<String>): List<Question> {
        if (ids.isEmpty()) return emptyList()
        val entitiesById = questionDao.getByIds(ids).associateBy { it.id }
        val statesById = stateDao.getByIds(ids).associateBy { it.questionId }
        return ids.mapNotNull { id ->
            entitiesById[id]?.toDomain(statesById[id])
        }
    }

    private suspend fun attachStates(entities: List<QuestionEntity>): List<Question> {
        if (entities.isEmpty()) return emptyList()
        val statesById = stateDao.getByIds(entities.map { it.id }).associateBy { it.questionId }
        return entities.map { it.toDomain(statesById[it.id]) }
    }

    private fun Question.toEntity(): QuestionEntity = QuestionEntity(
        id = id,
        subject = subject.name,
        difficulty = difficulty.name,
        questionText = questionText,
        optionA = options[0],
        optionB = options[1],
        optionC = options[2],
        optionD = options[3],
        correctIndex = correctIndex,
        explanation = explanation,
        questionDate = questionDate,
        sourceName = sourceName,
        sourceUrl = sourceUrl,
        sourceQuote = sourceQuote,
        isSample = isSample
    )

    private fun QuestionEntity.toDomain(state: QuestionStateEntity?): Question = Question(
        id = id,
        subject = runCatching { Subject.valueOf(subject) }.getOrDefault(Subject.GK),
        difficulty = runCatching { Difficulty.valueOf(difficulty) }.getOrDefault(Difficulty.EASY),
        questionText = questionText,
        options = listOf(optionA, optionB, optionC, optionD),
        correctIndex = correctIndex,
        explanation = explanation,
        questionDate = questionDate,
        sourceName = sourceName,
        sourceUrl = sourceUrl,
        sourceQuote = sourceQuote,
        isSample = isSample,
        isBookmarked = state?.isBookmarked ?: false,
        reviewStage = state?.reviewStage ?: 0,
        nextReviewDate = state?.nextReviewDate
    )
}
