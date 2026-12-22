package com.gujaratexam.quiz

import com.gujaratexam.quiz.data.sample.SampleQuestionBank
import com.gujaratexam.quiz.domain.logic.DailySetBuilder
import com.gujaratexam.quiz.domain.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Test

class DailySetBuilderTest {

    @Test
    fun buildsFourBalancedSetsOfTwentyFiveWithNoDuplicates() {
        val sample = SampleQuestionBank.buildDailySample("2026-12-22")
        val sets = DailySetBuilder.buildSets(sample)

        assertEquals(4, sets.size)
        sets.forEach { set -> assertEquals(25, set.size) }

        val flat = sets.flatten()
        assertEquals(100, flat.size)
        assertEquals(100, flat.map { it.id }.toSet().size)
        assertEquals(70, flat.count { it.subject == Subject.MATH_REASONING })
        assertEquals(20, flat.count { it.subject == Subject.GK })
        assertEquals(10, flat.count { it.subject == Subject.CURRENT_AFFAIRS })
    }

    @Test(expected = IllegalArgumentException::class)
    fun failsWhenNotEnoughQuestions() {
        DailySetBuilder.buildSets(emptyList())
    }
}
