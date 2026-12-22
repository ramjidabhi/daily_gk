package com.gujaratexam.quiz

import com.gujaratexam.quiz.domain.logic.SpacedRepetition
import com.gujaratexam.quiz.domain.model.ReviewScheduleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SpacedRepetitionTest {

    private val day0 = LocalDate.of(2026, 12, 22)

    @Test
    fun wrongAnswerSchedulesOneDayLater() {
        val initial = ReviewScheduleState(reviewStage = 0, nextReviewDate = null, wrongCount = 0)
        val after = SpacedRepetition.nextState(initial, answeredCorrect = false, today = day0)

        assertEquals(SpacedRepetition.STAGE_1_DAY, after.reviewStage)
        assertEquals("2026-12-23", after.nextReviewDate)
        assertEquals(1, after.wrongCount)
    }

    @Test
    fun correctProgressionIsOneThenSevenThenThirtyThenGraduated() {
        val start = ReviewScheduleState(reviewStage = 0, nextReviewDate = null, wrongCount = 0)
        val wrong = SpacedRepetition.nextState(start, answeredCorrect = false, today = day0)
        assertEquals("2026-12-23", wrong.nextReviewDate)

        val day1 = day0.plusDays(1)
        val stage2 = SpacedRepetition.nextState(wrong, answeredCorrect = true, today = day1)
        assertEquals(SpacedRepetition.STAGE_7_DAYS, stage2.reviewStage)
        assertEquals(day1.plusDays(7).toString(), stage2.nextReviewDate)

        val day8 = day1.plusDays(7)
        val stage3 = SpacedRepetition.nextState(stage2, answeredCorrect = true, today = day8)
        assertEquals(SpacedRepetition.STAGE_30_DAYS, stage3.reviewStage)
        assertEquals(day8.plusDays(30).toString(), stage3.nextReviewDate)

        val day38 = day8.plusDays(30)
        val done = SpacedRepetition.nextState(stage3, answeredCorrect = true, today = day38)
        assertEquals(SpacedRepetition.STAGE_GRADUATED, done.reviewStage)
        assertNull(done.nextReviewDate)
    }

    @Test
    fun wrongAgainAtStageTwoOrThreeRestartsAtOneDay() {
        val stage2 = ReviewScheduleState(reviewStage = 2, nextReviewDate = "2026-12-29", wrongCount = 1)
        val resetFrom2 = SpacedRepetition.nextState(stage2, answeredCorrect = false, today = day0)
        assertEquals(SpacedRepetition.STAGE_1_DAY, resetFrom2.reviewStage)
        assertEquals("2026-12-23", resetFrom2.nextReviewDate)
        assertEquals(2, resetFrom2.wrongCount)

        val stage3 = ReviewScheduleState(reviewStage = 3, nextReviewDate = "2027-01-21", wrongCount = 1)
        val resetFrom3 = SpacedRepetition.nextState(stage3, answeredCorrect = false, today = day0)
        assertEquals(SpacedRepetition.STAGE_1_DAY, resetFrom3.reviewStage)
        assertEquals("2026-12-23", resetFrom3.nextReviewDate)
        assertEquals(2, resetFrom3.wrongCount)
    }

    @Test
    fun correctOnNewQuestionDoesNotEnterReviewCycle() {
        val initial = ReviewScheduleState(reviewStage = 0, nextReviewDate = null, wrongCount = 0)
        val after = SpacedRepetition.nextState(initial, answeredCorrect = true, today = day0)
        assertEquals(0, after.reviewStage)
        assertNull(after.nextReviewDate)
        assertEquals(0, after.wrongCount)
    }

    @Test
    fun isDueChecksDateProperly() {
        assertFalse(SpacedRepetition.isDue(null, day0))
        assertFalse(SpacedRepetition.isDue("2026-12-23", day0))
        assertTrue(SpacedRepetition.isDue("2026-12-22", day0))
        assertTrue(SpacedRepetition.isDue("2026-12-20", day0))
    }
}
