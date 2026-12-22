package com.gujaratexam.quiz

import com.gujaratexam.quiz.domain.logic.QuizScorer
import org.junit.Assert.assertEquals
import org.junit.Test

class QuizScorerTest {

    @Test
    fun calculatesScoreCorrectly() {
        val score = QuizScorer.score(
            totalQuestions = 10,
            answers = mapOf(0 to true, 1 to false, 2 to true, 3 to true)
        )
        assertEquals(10, score.total)
        assertEquals(3, score.correct)
        assertEquals(1, score.wrong)
        assertEquals(6, score.skipped)
        assertEquals(30, score.percentage)
    }

    @Test
    fun handlesEmptyQuizSafely() {
        val score = QuizScorer.score(totalQuestions = 0, answers = emptyMap())
        assertEquals(0, score.percentage)
        assertEquals(0, score.skipped)
    }
}
