package com.gujaratexam.quiz.domain.logic

import com.gujaratexam.quiz.domain.model.ReviewScheduleState
import java.time.LocalDate

/**
 * Spaced repetition schedule for wrong questions:
 * - First wrong answer: repeat after 1 day (stage 1)
 * - Correct on stage 1: repeat after 7 days (stage 2)
 * - Correct on stage 2: repeat after 30 days (stage 3)
 * - Correct on stage 3: graduated (stage 4, no next review date)
 * - Wrong at ANY stage: restart at 1 day (stage 1)
 */
object SpacedRepetition {
    const val STAGE_NONE = 0
    const val STAGE_1_DAY = 1
    const val STAGE_7_DAYS = 2
    const val STAGE_30_DAYS = 3
    const val STAGE_GRADUATED = 4

    fun nextState(
        current: ReviewScheduleState,
        answeredCorrect: Boolean,
        today: LocalDate
    ): ReviewScheduleState {
        if (!answeredCorrect) {
            return ReviewScheduleState(
                reviewStage = STAGE_1_DAY,
                nextReviewDate = today.plusDays(1).toString(),
                wrongCount = current.wrongCount + 1
            )
        }

        return when (current.reviewStage) {
            STAGE_1_DAY -> current.copy(
                reviewStage = STAGE_7_DAYS,
                nextReviewDate = today.plusDays(7).toString()
            )
            STAGE_7_DAYS -> current.copy(
                reviewStage = STAGE_30_DAYS,
                nextReviewDate = today.plusDays(30).toString()
            )
            STAGE_30_DAYS -> current.copy(
                reviewStage = STAGE_GRADUATED,
                nextReviewDate = null
            )
            else -> current.copy(nextReviewDate = null)
        }
    }

    fun isDue(nextReviewDate: String?, today: LocalDate): Boolean {
        if (nextReviewDate.isNullOrBlank()) return false
        return nextReviewDate <= today.toString()
    }
}
