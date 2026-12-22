package com.gujaratexam.quiz

import com.gujaratexam.quiz.domain.logic.CurrentAffairsSelector
import com.gujaratexam.quiz.domain.model.Difficulty
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrentAffairsSelectorTest {

    private fun makeCa(id: String, date: String, isSample: Boolean = false) = Question(
        id = id,
        subject = Subject.CURRENT_AFFAIRS,
        difficulty = Difficulty.EASY,
        questionText = "પ્રશ્ન $id",
        options = listOf("A", "B", "C", "D"),
        correctIndex = 0,
        explanation = "સમજૂતી",
        questionDate = date,
        sourceName = if (isSample) null else "PIB",
        sourceUrl = if (isSample) null else "https://www.pib.gov.in/test",
        sourceQuote = if (isSample) null else "exact quote here in article",
        isSample = isSample
    )

    @Test
    fun sortsNewestFirstAndFillsGapWithRecentDates() {
        val pool = listOf(
            makeCa("old-1", "2026-12-19"),
            makeCa("old-2", "2026-12-19"),
            makeCa("old-3", "2026-12-20"),
            makeCa("old-4", "2026-12-20"),
            makeCa("old-5", "2026-12-21"),
            makeCa("old-6", "2026-12-21"),
            makeCa("new-1", "2026-12-22"),
            makeCa("new-2", "2026-12-22"),
            makeCa("new-3", "2026-12-22"),
            makeCa("new-4", "2026-12-22")
        )
        val fallback = listOf(makeCa("sample-1", "2026-12-22", isSample = true))

        val picked = CurrentAffairsSelector.selectNewestWithGapFill(
            subject = Subject.CURRENT_AFFAIRS,
            targetCount = 10,
            pool = pool,
            fallbackSamples = fallback
        )

        assertEquals(10, picked.size)
        // Newest date comes first
        assertEquals("2026-12-22", picked[0].questionDate)
        assertEquals("2026-12-22", picked[3].questionDate)
        // Gap filled with recent previous dates preserved
        assertEquals("2026-12-21", picked[4].questionDate)
        assertEquals("2026-12-20", picked[6].questionDate)
        assertEquals("2026-12-19", picked[8].questionDate)
        // No sample needed because 10 verified existed
        assertEquals(0, picked.count { it.isSample })
    }

    @Test
    fun fillsWithSamplesWhenFewerThanTenVerifiedExist() {
        val pool = listOf(makeCa("live-1", "2026-12-22"), makeCa("live-2", "2026-12-22"))
        val samples = (1..10).map { makeCa("sample-$it", "2026-12-22", isSample = true) }

        val picked = CurrentAffairsSelector.selectNewestWithGapFill(
            subject = Subject.CURRENT_AFFAIRS,
            targetCount = 10,
            pool = pool,
            fallbackSamples = samples
        )

        assertEquals(10, picked.size)
        assertEquals(2, picked.count { !it.isSample })
        assertEquals(8, picked.count { it.isSample })
    }
}
