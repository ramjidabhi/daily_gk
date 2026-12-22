package com.gujaratexam.quiz

import com.gujaratexam.quiz.data.sample.SampleQuestionBank
import com.gujaratexam.quiz.domain.logic.DailySetBuilder
import com.gujaratexam.quiz.domain.mathgen.MathQuestionType
import com.gujaratexam.quiz.domain.mathgen.MathReasoningEngine
import com.gujaratexam.quiz.domain.model.Difficulty
import com.gujaratexam.quiz.domain.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.math.sqrt

class MathReasoningEngineTest {

    @Test
    fun hasAtLeastFortyDistinctTypesAcrossAllDifficulties() {
        val types = MathReasoningEngine.allTypes
        assertTrue("Expected 40+ types, found ${types.size}", types.size >= 40)
        assertTrue("Need EASY types", types.any { it.difficulty == Difficulty.EASY })
        assertTrue("Need MEDIUM types", types.any { it.difficulty == Difficulty.MEDIUM })
        assertTrue("Need HARD types", types.any { it.difficulty == Difficulty.HARD })
    }

    @Test
    fun thousandDaysGenerateValidDeterministicQuestionsWithNoDuplicateOptions() {
        val startDate = LocalDate.of(2025, 1, 1)
        val seenTypes = mutableSetOf<String>()

        for (dayOffset in 0L until 1000L) {
            val date = startDate.plusDays(dayOffset)
            val list = MathReasoningEngine.generateForDate(date)

            assertEquals("Day $date must have 70 questions", 70, list.size)
            assertEquals("Day $date has duplicate IDs", 70, list.map { it.id }.toSet().size)
            assertEquals("Day $date has duplicate question text", 70, list.map { it.questionText }.toSet().size)

            for (q in list) {
                assertEquals(Subject.MATH_REASONING, q.subject)
                assertEquals("Options count for ${q.id}", 4, q.options.size)
                assertEquals("Duplicate options in ${q.id}: ${q.options}", 4, q.options.toSet().size)
                assertTrue("Blank option in ${q.id}: ${q.options}", q.options.all { it.isNotBlank() })
                assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in 0..3)
                assertTrue("Blank question for ${q.id}", q.questionText.isNotBlank())
                assertTrue("Blank explanation for ${q.id}", q.explanation.isNotBlank())
                assertEquals(date.toString(), q.questionDate)

                val typeKey = q.id.substringAfter("-${q.questionDate}-").substringAfter("-")
                seenTypes.add(typeKey)
            }
        }

        // Verify ALL 48 generator types appeared across the 1,000 days
        assertEquals(
            "Expected all ${MathQuestionType.entries.size} types to appear",
            MathQuestionType.entries.size,
            seenTypes.size
        )
    }

    @Test
    fun sameDateAlwaysProducesIdenticalQuestionsAndDifferentDatesDiffer() {
        val d1 = LocalDate.of(2026, 12, 22)
        val d2 = LocalDate.of(2026, 12, 23)

        val runA = MathReasoningEngine.generateForDate(d1)
        val runB = MathReasoningEngine.generateForDate(d1)
        val nextDay = MathReasoningEngine.generateForDate(d2)

        assertEquals(runA, runB)
        assertNotEquals(
            runA.map { it.questionText },
            nextDay.map { it.questionText }
        )
    }

    @Test
    fun generatedMathAnswersAreIndependentlyVerifiedAcrossHundredDays() {
        val addRegex = Regex("^(\\d+) \\+ (\\d+) = \\?$")
        val subRegex = Regex("^(\\d+) - (\\d+) = \\?$")
        val mulRegex = Regex("^(\\d+) × (\\d+) = \\?$")
        val divRegex = Regex("^(\\d+) ÷ (\\d+) = \\?$")
        val sqrtRegex = Regex("^√(\\d+) = \\?$")
        val cbrtRegex = Regex("^∛(\\d+) = \\?$")
        val pctRegex = Regex("^(\\d+) ના (\\d+)% કેટલા થાય\\?$")

        var verifiedCount = 0
        val start = LocalDate.of(2026, 1, 1)

        for (day in 0L until 100L) {
            val questions = MathReasoningEngine.generateForDate(start.plusDays(day))
            for (q in questions) {
                val chosen = q.options[q.correctIndex]
                addRegex.matchEntire(q.questionText)?.let { m ->
                    assertEquals((m.groupValues[1].toInt() + m.groupValues[2].toInt()).toString(), chosen)
                    verifiedCount++
                }
                subRegex.matchEntire(q.questionText)?.let { m ->
                    assertEquals((m.groupValues[1].toInt() - m.groupValues[2].toInt()).toString(), chosen)
                    verifiedCount++
                }
                mulRegex.matchEntire(q.questionText)?.let { m ->
                    assertEquals((m.groupValues[1].toInt() * m.groupValues[2].toInt()).toString(), chosen)
                    verifiedCount++
                }
                divRegex.matchEntire(q.questionText)?.let { m ->
                    assertEquals((m.groupValues[1].toInt() / m.groupValues[2].toInt()).toString(), chosen)
                    verifiedCount++
                }
                sqrtRegex.matchEntire(q.questionText)?.let { m ->
                    val expected = sqrt(m.groupValues[1].toDouble()).toInt()
                    assertEquals(expected.toString(), chosen)
                    verifiedCount++
                }
                cbrtRegex.matchEntire(q.questionText)?.let { m ->
                    val expected = Math.round(Math.cbrt(m.groupValues[1].toDouble())).toInt()
                    assertEquals(expected.toString(), chosen)
                    verifiedCount++
                }
                pctRegex.matchEntire(q.questionText)?.let { m ->
                    val expected = (m.groupValues[1].toInt() * m.groupValues[2].toInt()) / 100
                    assertEquals(expected.toString(), chosen)
                    verifiedCount++
                }
            }
        }

        assertTrue("Expected hundreds of verified answers, got $verifiedCount", verifiedCount >= 500)
    }

    @Test
    fun workAndTimePairsDivideToExactIntegers() {
        val workRegex = Regex("A એક કામ (\\d+) દિવસમાં અને B તે જ કામ (\\d+) દિવસમાં")
        var checked = 0
        val start = LocalDate.of(2026, 1, 1)
        for (day in 0L until 100L) {
            val questions = MathReasoningEngine.generateForDate(start.plusDays(day))
            for (q in questions) {
                workRegex.find(q.questionText)?.let { m ->
                    val a = m.groupValues[1].toInt()
                    val b = m.groupValues[2].toInt()
                    assertEquals("Pair ($a, $b) must divide evenly", 0, (a * b) % (a + b))
                    val expected = (a * b) / (a + b)
                    assertEquals("$expected દિવસ", q.options[q.correctIndex])
                    checked++
                }
            }
        }
        assertTrue("Expected work & time questions to be checked", checked >= 100)
    }

    @Test
    fun engineIntegratesCleanlyWithDailySetBuilder() {
        val date = LocalDate.of(2026, 12, 22)
        val combined = MathReasoningEngine.generateForDate(date) +
            SampleQuestionBank.buildGkAndCaSamples(date.toString())
        val sets = DailySetBuilder.buildSets(combined)
        assertEquals(4, sets.size)
        sets.forEach { assertEquals(25, it.size) }
        assertEquals(100, sets.flatten().map { it.id }.toSet().size)
    }
}
