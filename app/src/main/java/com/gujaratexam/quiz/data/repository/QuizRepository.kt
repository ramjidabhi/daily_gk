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
import com.gujaratexam.quiz.domain.logic.HomeTopicBucket
import com.gujaratexam.quiz.domain.logic.HomeTopicBuilder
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

    suspend fun ensureTodaySeeded(today: LocalDate = LocalDate.now(), isEnglish: Boolean = false) {
        val dateStr = today.toString()
        val existingSet1 = dailySetDao.getSet(dateStr, 1)
        if (existingSet1 != null) return

        val mathQuestions = MathReasoningEngine.generateForDate(today, isEnglish = isEnglish)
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
     * Download-once sync:
     * Fetches the tiny `index.json`, downloads ONLY new/updated day JSON files
     * not already stored in Room, saves them permanently offline, and refreshes
     * today's unstarted daily sets.
     */
    suspend fun syncLatestFromRemote(
        today: LocalDate = LocalDate.now(),
        alreadySyncedDates: Set<String> = emptySet(),
        localLastUpdatedIst: String? = null,
        isEnglish: Boolean = false
    ): com.gujaratexam.quiz.data.sync.SyncResult {
        val result = RemoteFeedSync.fetchLatest(
            alreadySyncedDates = alreadySyncedDates,
            localLastUpdatedIst = localLastUpdatedIst
        )
        if (result.synced && result.fetchedQuestions.isNotEmpty()) {
            questionDao.upsertAll(result.fetchedQuestions.map { it.toEntity() })
            rebuildUnstartedDailySets(today, isEnglish = isEnglish)
        }
        return result
    }

    suspend fun getRecentDaysQuestions(days: Int = 7, today: LocalDate = LocalDate.now()): List<Question> {
        val cutoff = today.minusDays(days.toLong()).toString()
        val recent = questionDao.getAll().filter { it.questionDate >= cutoff }
        return attachStates(recent)
    }

    suspend fun getYesterdayQuestions(today: LocalDate = LocalDate.now()): List<Question> {
        val yesterday = today.minusDays(1).toString()
        return attachStates(questionDao.getByDate(yesterday))
    }

    suspend fun rebuildUnstartedDailySets(
        today: LocalDate = LocalDate.now(),
        isEnglish: Boolean = false,
        forceMathLanguageRefresh: Boolean = false
    ) {
        val dateStr = today.toString()
        val existingSets = (1..DailySetBuilder.SET_COUNT).mapNotNull { dailySetDao.getSet(dateStr, it) }
        if (existingSets.isEmpty()) {
            ensureTodaySeeded(today, isEnglish = isEnglish)
            return
        }
        val anyCompleted = existingSets.any { it.completedAtMillis != null }
        if (anyCompleted && !forceMathLanguageRefresh) return

        val mathQuestions = MathReasoningEngine.generateForDate(today, isEnglish = isEnglish)
        questionDao.upsertAll(mathQuestions.map { it.toEntity() })
        if (anyCompleted) return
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
        questionDao.upsertAll(mathQuestions.map { it.toEntity() })
        questionDao.insertAllIgnore((chosenGk + chosenCa).map { it.toEntity() })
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

    suspend fun getMathTopicQuestions(
        topic: MathTopic,
        today: LocalDate = LocalDate.now(),
        count: Int = 15,
        isEnglish: Boolean = false
    ): List<Question> {
        val generated = MathReasoningEngine.generateByTopic(topic, today, count, isEnglish = isEnglish)
        questionDao.upsertAll(generated.map { it.toEntity() })
        return attachStates(generated.map { it.toEntity() })
    }

    suspend fun getHomeTopicBuckets(today: LocalDate = LocalDate.now()): List<HomeTopicBucket> {
        val dateStr = today.toString()
        val ids = (1..DailySetBuilder.SET_COUNT)
            .mapNotNull { dailySetDao.getSet(dateStr, it) }
            .flatMap { it.questionIdsCsv.split(",") }
            .filter { it.isNotBlank() }
            .distinct()
        val questions = loadOrderedQuestions(ids)
        return HomeTopicBuilder.buildBuckets(questions)
    }

    suspend fun getAllDailyQuestions(today: LocalDate = LocalDate.now()): List<Question> {
        val dateStr = today.toString()
        val ids = (1..DailySetBuilder.SET_COUNT)
            .mapNotNull { dailySetDao.getSet(dateStr, it) }
            .flatMap { it.questionIdsCsv.split(",") }
            .filter { it.isNotBlank() }
            .distinct()
        return loadOrderedQuestions(ids)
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

    suspend fun getQuestionsBySubject(subject: Subject, limit: Int = 50): List<Question> {
        val rows = questionDao.getBySubject(subject.name).shuffled().take(limit)
        return attachStates(rows)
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
        isSample = isSample,
        questionTextEn = questionTextEn,
        optionAEn = optionsEn?.getOrNull(0),
        optionBEn = optionsEn?.getOrNull(1),
        optionCEn = optionsEn?.getOrNull(2),
        optionDEn = optionsEn?.getOrNull(3),
        explanationEn = explanationEn
    )

    private fun QuestionEntity.toDomain(state: QuestionStateEntity?): Question {
        val enOpts = if (optionAEn != null && optionBEn != null && optionCEn != null && optionDEn != null) {
            listOf(optionAEn, optionBEn, optionCEn, optionDEn)
        } else {
            null
        }
        return Question(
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
            nextReviewDate = state?.nextReviewDate,
            questionTextEn = questionTextEn,
            optionsEn = enOpts,
            explanationEn = explanationEn
        )
    }
}
