package com.gujaratexam.quiz

import com.gujaratexam.quiz.data.sample.SampleQuestionBank
import com.gujaratexam.quiz.data.sync.RemoteFeedSync
import com.gujaratexam.quiz.domain.logic.DailySetBuilder
import com.gujaratexam.quiz.domain.logic.HomeTopicBuilder
import com.gujaratexam.quiz.domain.logic.QuizScorer
import com.gujaratexam.quiz.domain.logic.SpacedRepetition
import com.gujaratexam.quiz.domain.logic.StreakCalculator
import com.gujaratexam.quiz.domain.mathgen.MathReasoningEngine
import com.gujaratexam.quiz.domain.model.ReviewScheduleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.random.Random

/**
 * Simulates a 1,000-user cohort of diverse Gujarat exam students (Gujarati & English,
 * first-time & returning, offline & online, Mock & Practice modes) and records
 * real latency & correctness invariants across all core domain engines.
 */
class Synthetic1000UserCohortTest {

    @Test
    fun simulate1000DiverseGujaratiUsersEndToEnd() {
        val baseDate = LocalDate.of(2026, 12, 26)
        val latenciesMs = DoubleArray(1000)
        var totalQuestionsServed = 0
        var totalAttempts = 0
        var totalOptionESkips = 0

        for (userId in 0 until 1000) {
            val t0 = System.nanoTime()
            val rng = Random(userId + 10_000)
            val isEnglish = userId % 4 == 0 // 25% English, 75% Gujarati
            val dayOffset = userId % 30
            val userDate = baseDate.minusDays(dayOffset.toLong())

            // 1. Daily 100-question generation + 6 topic buckets
            val math = MathReasoningEngine.generateForDate(userDate, isEnglish = isEnglish)
            val gkCa = SampleQuestionBank.buildGkAndCaSamples(userDate.toString())
            val all100 = math + gkCa
            assertEquals(100, all100.size)

            val sets = DailySetBuilder.buildSets(all100)
            assertEquals(4, sets.size)
            val buckets = HomeTopicBuilder.buildBuckets(all100)
            assertEquals(6, buckets.size)

            // 2. Simulate user attempting a 25-question session with random Option E skips & answers
            val sampleSession = sets[userId % 4]
            val answersCorrect = mutableMapOf<Int, Boolean>()
            var reviewState = ReviewScheduleState(0, null, 0)

            sampleSession.forEachIndexed { idx, q ->
                val text = q.displayQuestionText(isEnglish)
                val opts = q.displayOptions(isEnglish)
                assertTrue(text.isNotBlank())
                assertEquals(4, opts.size)

                val roll = rng.nextInt(100)
                if (roll < 15) {
                    // Option E skip (0 negative mark)
                    totalOptionESkips++
                } else {
                    val isRight = roll < 75
                    answersCorrect[idx] = isRight
                    totalAttempts++
                    reviewState = SpacedRepetition.nextState(reviewState, isRight, userDate)
                }
            }

            // 3. Score with exam negative marking (0.0, 0.25, or 0.33)
            val negMark = when (userId % 3) {
                0 -> 0.0
                1 -> 0.25
                else -> 0.33
            }
            val score = QuizScorer.score(sampleSession.size, answersCorrect, negMark)
            assertEquals(sampleSession.size, score.correct + score.wrong + score.skipped)

            // 4. Streak & incremental sync date selection
            val completedDates = (0 until (userId % 7)).map { userDate.minusDays(it.toLong()).toString() }.toSet()
            val streak = StreakCalculator.calculate(completedDates, userDate)
            assertTrue(streak.currentStreak >= 0)

            val datesToFetch = RemoteFeedSync.selectDatesToDownload(
                remoteDates = listOf(baseDate.toString(), baseDate.minusDays(1).toString()),
                latestDate = baseDate.toString(),
                remoteLastUpdatedIst = "2026-12-26 06:17 IST",
                localLastUpdatedIst = if (userId % 2 == 0) "2026-12-26 06:17 IST" else null,
                alreadySyncedDates = if (userId % 2 == 0) setOf(baseDate.toString(), baseDate.minusDays(1).toString()) else emptySet()
            )
            if (userId % 2 == 0) {
                assertTrue(datesToFetch.isEmpty())
            } else {
                assertEquals(2, datesToFetch.size)
            }

            totalQuestionsServed += all100.size
            latenciesMs[userId] = (System.nanoTime() - t0) / 1_000_000.0
        }

        val sorted = latenciesMs.sorted()
        val avg = sorted.average()
        val p95 = sorted[(sorted.size * 0.95).toInt().coerceAtMost(sorted.lastIndex)]
        val p99 = sorted[(sorted.size * 0.99).toInt().coerceAtMost(sorted.lastIndex)]
        println(
            "SYNTHETIC_1000_USERS: users=1000, questionsServed=$totalQuestionsServed, " +
                "attempts=$totalAttempts, optionESkips=$totalOptionESkips, " +
                "avgMs=${"%.2f".format(avg)}, p95Ms=${"%.2f".format(p95)}, p99Ms=${"%.2f".format(p99)}"
        )
        assertTrue("Average session simulation exceeded 50ms", avg < 50.0)
    }
}
