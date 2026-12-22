package com.gujaratexam.quiz.domain.logic

import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.Subject

/**
 * Splits 100 daily questions (70 Math/Reasoning, 20 GK, 10 Current Affairs)
 * into 4 balanced sets of 25 questions with zero duplicates.
 *
 * Distribution:
 * - Set 1: 18 Math + 5 GK + 2 CA = 25
 * - Set 2: 18 Math + 5 GK + 2 CA = 25
 * - Set 3: 17 Math + 5 GK + 3 CA = 25
 * - Set 4: 17 Math + 5 GK + 3 CA = 25
 */
object DailySetBuilder {
    const val SET_SIZE = 25
    const val SET_COUNT = 4
    const val TOTAL_MATH = 70
    const val TOTAL_GK = 20
    const val TOTAL_CA = 10

    private val mathPerSet = listOf(18, 18, 17, 17)
    private val gkPerSet = listOf(5, 5, 5, 5)
    private val caPerSet = listOf(2, 2, 3, 3)

    fun buildSets(questions: List<Question>): List<List<Question>> {
        val unique = questions.distinctBy { it.id }
        val math = unique.filter { it.subject == Subject.MATH_REASONING }
        val gk = unique.filter { it.subject == Subject.GK }
        val ca = unique.filter { it.subject == Subject.CURRENT_AFFAIRS }

        require(math.size >= TOTAL_MATH) { "Need at least $TOTAL_MATH math questions, got ${math.size}" }
        require(gk.size >= TOTAL_GK) { "Need at least $TOTAL_GK GK questions, got ${gk.size}" }
        require(ca.size >= TOTAL_CA) { "Need at least $TOTAL_CA current affairs questions, got ${ca.size}" }

        var mathIdx = 0
        var gkIdx = 0
        var caIdx = 0

        return (0 until SET_COUNT).map { setIndex ->
            val setMath = math.subList(mathIdx, mathIdx + mathPerSet[setIndex])
            mathIdx += mathPerSet[setIndex]

            val setGk = gk.subList(gkIdx, gkIdx + gkPerSet[setIndex])
            gkIdx += gkPerSet[setIndex]

            val setCa = ca.subList(caIdx, caIdx + caPerSet[setIndex])
            caIdx += caPerSet[setIndex]

            setMath + setGk + setCa
        }
    }
}
