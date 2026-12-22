package com.gujaratexam.quiz

import com.gujaratexam.quiz.data.sample.ExtendedGkBank
import com.gujaratexam.quiz.data.sample.SampleQuestionBank
import com.gujaratexam.quiz.domain.logic.QuizScorer
import com.gujaratexam.quiz.domain.mathgen.MathReasoningEngine
import com.gujaratexam.quiz.domain.model.MathTopic
import com.gujaratexam.quiz.domain.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExtendedFeaturesTest {

    @Test
    fun negativeMarkingCalculatesExactNetScore() {
        val score = QuizScorer.score(
            totalQuestions = 10,
            answers = mapOf(0 to true, 1 to true, 2 to true, 3 to true, 4 to false, 5 to false),
            negativeMarkPerWrong = 0.25
        )
        assertEquals(4, score.correct)
        assertEquals(2, score.wrong)
        assertEquals(4, score.skipped)
        assertEquals(3.5, score.netScore, 0.001)

        val third = QuizScorer.score(
            totalQuestions = 6,
            answers = mapOf(0 to true, 1 to true, 2 to false, 3 to false, 4 to false),
            negativeMarkPerWrong = 0.33
        )
        assertEquals(1.01, third.netScore, 0.001)
    }

    @Test
    fun extendedGkBankHasSixtyValidUniqueQuestions() {
        val extra = ExtendedGkBank.toQuestions("2026-12-22")
        assertEquals(60, extra.size)
        assertEquals(60, extra.map { it.id }.toSet().size)
        assertEquals(60, extra.map { it.questionText }.toSet().size)
        for (q in extra) {
            assertEquals(Subject.GK, q.subject)
            assertEquals(4, q.options.size)
            assertEquals("Duplicate options in ${q.id}", 4, q.options.toSet().size)
            assertTrue(q.correctIndex in 0..3)
            assertTrue(q.explanation.isNotBlank())
        }
    }

    @Test
    fun dailyGkRotationDiffersAcrossDates() {
        val d1 = SampleQuestionBank.buildGkAndCaSamples("2026-12-22")
            .filter { it.subject == Subject.GK }.map { it.questionText }
        val d2 = SampleQuestionBank.buildGkAndCaSamples("2026-12-23")
            .filter { it.subject == Subject.GK }.map { it.questionText }
        assertEquals(20, d1.size)
        assertEquals(20, d2.size)
        assertNotEquals(d1, d2)
    }

    @Test
    fun allFiveMathTopicsGenerateFifteenValidUniqueQuestions() {
        val date = LocalDate.of(2026, 12, 22)
        for (topic in MathTopic.entries) {
            val list = MathReasoningEngine.generateByTopic(topic, date, count = 15)
            assertEquals("Topic $topic count", 15, list.size)
            assertEquals("Topic $topic unique text", 15, list.map { it.questionText }.toSet().size)
            for (q in list) {
                assertEquals(4, q.options.size)
                assertEquals(4, q.options.toSet().size)
                assertTrue(q.correctIndex in 0..3)
            }
        }
    }
}
