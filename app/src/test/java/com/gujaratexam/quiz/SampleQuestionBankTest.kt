package com.gujaratexam.quiz

import com.gujaratexam.quiz.data.sample.SampleQuestionBank
import com.gujaratexam.quiz.domain.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleQuestionBankTest {

    @Test
    fun sampleBankHasExactCountsAndUniqueOptions() {
        val questions = SampleQuestionBank.buildDailySample("2026-12-22")

        assertEquals(100, questions.size)
        assertEquals(100, questions.map { it.id }.toSet().size)
        assertEquals(70, questions.count { it.subject == Subject.MATH_REASONING })
        assertEquals(20, questions.count { it.subject == Subject.GK })
        assertEquals(10, questions.count { it.subject == Subject.CURRENT_AFFAIRS })

        for (q in questions) {
            assertEquals("Options size for ${q.id}", 4, q.options.size)
            assertEquals("Duplicate options in ${q.id}: ${q.options}", 4, q.options.toSet().size)
            assertTrue("Correct index invalid for ${q.id}", q.correctIndex in 0..3)
            assertTrue("Blank question ${q.id}", q.questionText.isNotBlank())
            assertTrue("Blank explanation ${q.id}", q.explanation.isNotBlank())
            assertTrue("Sample flag missing for ${q.id}", q.isSample)
        }
    }

    @Test
    fun sampleAdditionAndSubtractionAnswersMatchMath() {
        val questions = SampleQuestionBank.buildDailySample("2026-12-22")
        val addRegex = Regex("^(\\d+) \\+ (\\d+) = \\?$")
        val subRegex = Regex("^(\\d+) - (\\d+) = \\?$")

        var checked = 0
        for (q in questions) {
            addRegex.matchEntire(q.questionText)?.let { m ->
                val expected = m.groupValues[1].toInt() + m.groupValues[2].toInt()
                assertEquals(expected.toString(), q.options[q.correctIndex])
                checked++
            }
            subRegex.matchEntire(q.questionText)?.let { m ->
                val expected = m.groupValues[1].toInt() - m.groupValues[2].toInt()
                assertEquals(expected.toString(), q.options[q.correctIndex])
                checked++
            }
        }
        assertEquals(30, checked)
    }
}
