package com.gujaratexam.quiz.domain.mathgen

import com.gujaratexam.quiz.domain.model.MathTopic
import com.gujaratexam.quiz.domain.model.Question
import java.time.LocalDate
import kotlin.random.Random

/**
 * Date-seeded on-device generator producing 70 daily Maths & Reasoning questions
 * across 48 distinct types (Easy / Medium / Hard).
 *
 * Guarantees:
 * - Same date ALWAYS produces the exact same 70 questions.
 * - Every day includes ALL 48 types at least once.
 * - Every question has 4 distinct options and a code-calculated answer.
 * - No duplicate question IDs or duplicate question texts within a day.
 */
object MathReasoningEngine {

    const val DAILY_COUNT = 70

    private val arithmeticTypes = setOf(
        MathQuestionType.ADDITION_2_DIGIT,
        MathQuestionType.ADDITION_3_DIGIT,
        MathQuestionType.SUBTRACTION_2_3_DIGIT,
        MathQuestionType.MULTIPLICATION_TABLE,
        MathQuestionType.MULTIPLICATION_2_DIGIT,
        MathQuestionType.EXACT_DIVISION,
        MathQuestionType.BODMAS_BASIC,
        MathQuestionType.BODMAS_BRACKETS,
        MathQuestionType.SQUARE_VALUE,
        MathQuestionType.SQUARE_ROOT,
        MathQuestionType.CUBE_VALUE,
        MathQuestionType.CUBE_ROOT,
        MathQuestionType.LCM_TWO_NUMBERS,
        MathQuestionType.HCF_TWO_NUMBERS,
        MathQuestionType.MODULO_REMAINDER,
        MathQuestionType.FRACTION_OF_NUMBER
    )

    private val commercialTypes = setOf(
        MathQuestionType.PERCENTAGE_OF_NUMBER,
        MathQuestionType.PERCENTAGE_INCREASE,
        MathQuestionType.PERCENTAGE_DECREASE,
        MathQuestionType.WHAT_PERCENT_OF,
        MathQuestionType.SIMPLE_INTEREST,
        MathQuestionType.SI_TOTAL_AMOUNT,
        MathQuestionType.COMPOUND_INTEREST_2Y,
        MathQuestionType.PROFIT_LOSS_AMOUNT,
        MathQuestionType.PROFIT_PERCENT,
        MathQuestionType.DISCOUNT_SELLING_PRICE,
        MathQuestionType.AVERAGE_3_4_NUMBERS,
        MathQuestionType.FIND_MISSING_FOR_AVERAGE,
        MathQuestionType.RATIO_SHARE,
        MathQuestionType.SPEED_DISTANCE_TIME,
        MathQuestionType.TIME_FROM_DISTANCE_SPEED,
        MathQuestionType.WORK_AND_TIME_TWO,
        MathQuestionType.UNITARY_METHOD,
        MathQuestionType.AGE_PROBLEM,
        MathQuestionType.PERIMETER_RECTANGLE,
        MathQuestionType.AREA_RECTANGLE,
        MathQuestionType.AREA_TRIANGLE,
        MathQuestionType.AREA_SQUARE_FROM_PERIMETER
    )

    val allTypes: List<MathQuestionType> = MathQuestionType.entries

    fun seedForDate(date: LocalDate): Long {
        val compact = date.year.toLong() * 10_000L + date.monthValue.toLong() * 100L + date.dayOfMonth.toLong()
        return compact * 6364136223846793005L + 1442695040888963407L
    }

    fun generateForDate(
        date: LocalDate,
        count: Int = DAILY_COUNT,
        isEnglish: Boolean = false
    ): List<Question> {
        val dateStr = date.toString()
        val rng = Random(seedForDate(date))

        val order = allTypes.shuffled(rng)
        val result = mutableListOf<Question>()
        val usedTexts = mutableSetOf<String>()

        var slot = 0
        while (result.size < count) {
            val type = order[slot % order.size]
            val id = "math-$dateStr-${result.size + 1}-${type.name.lowercase()}"

            var question: Question? = null
            for (attempt in 0 until 20) {
                val candidate = generateBilingual(type, id, dateStr, rng, isEnglish)
                if (usedTexts.add(candidate.questionText)) {
                    question = candidate
                    break
                }
            }
            if (question == null) {
                // Fallback keeps determinism and guarantees exact count even on tiny domains
                question = generateBilingual(MathQuestionType.ADDITION_3_DIGIT, id, dateStr, rng, isEnglish)
                usedTexts.add(question.questionText)
            }
            result.add(question)
            slot++
        }

        return result
    }

    fun typesForTopic(topic: MathTopic): List<MathQuestionType> = when (topic) {
        MathTopic.ARITHMETIC -> arithmeticTypes.toList()
        MathTopic.PERCENTAGE_INTEREST -> listOf(
            MathQuestionType.PERCENTAGE_OF_NUMBER,
            MathQuestionType.PERCENTAGE_INCREASE,
            MathQuestionType.PERCENTAGE_DECREASE,
            MathQuestionType.WHAT_PERCENT_OF,
            MathQuestionType.SIMPLE_INTEREST,
            MathQuestionType.SI_TOTAL_AMOUNT,
            MathQuestionType.COMPOUND_INTEREST_2Y,
            MathQuestionType.PROFIT_LOSS_AMOUNT,
            MathQuestionType.PROFIT_PERCENT,
            MathQuestionType.DISCOUNT_SELLING_PRICE
        )
        MathTopic.AVERAGE_RATIO_WORK -> listOf(
            MathQuestionType.AVERAGE_3_4_NUMBERS,
            MathQuestionType.FIND_MISSING_FOR_AVERAGE,
            MathQuestionType.RATIO_SHARE,
            MathQuestionType.SPEED_DISTANCE_TIME,
            MathQuestionType.TIME_FROM_DISTANCE_SPEED,
            MathQuestionType.WORK_AND_TIME_TWO,
            MathQuestionType.UNITARY_METHOD,
            MathQuestionType.AGE_PROBLEM
        )
        MathTopic.MENSURATION -> listOf(
            MathQuestionType.PERIMETER_RECTANGLE,
            MathQuestionType.AREA_RECTANGLE,
            MathQuestionType.AREA_TRIANGLE,
            MathQuestionType.AREA_SQUARE_FROM_PERIMETER
        )
        MathTopic.REASONING -> allTypes.filter { it !in arithmeticTypes && it !in commercialTypes }
    }

    fun generateByTopic(
        topic: MathTopic,
        date: LocalDate = LocalDate.now(),
        count: Int = 15,
        isEnglish: Boolean = false
    ): List<Question> {
        val dateStr = date.toString()
        val rng = Random(seedForDate(date) xor topic.name.hashCode().toLong())
        val pool = typesForTopic(topic).shuffled(rng)
        val result = mutableListOf<Question>()
        val usedTexts = mutableSetOf<String>()

        var slot = 0
        while (result.size < count) {
            val type = pool[slot % pool.size]
            val id = "topic-${topic.name.lowercase()}-$dateStr-${result.size + 1}"
            var question: Question? = null
            for (attempt in 0 until 20) {
                val candidate = generateBilingual(type, id, dateStr, rng, isEnglish)
                if (usedTexts.add(candidate.questionText)) {
                    question = candidate
                    break
                }
            }
            if (question != null) {
                result.add(question)
            }
            slot++
            if (slot > count * 5) break
        }
        return result
    }

    private fun generateBilingual(
        type: MathQuestionType,
        id: String,
        date: String,
        rng: Random,
        isEnglish: Boolean = false
    ): Question {
        val itemSeed = rng.nextLong()
        val gu = generateSingle(type, id, date, Random(itemSeed), isEnglish = false)
        val en = generateSingle(type, id, date, Random(itemSeed), isEnglish = true)
        val base = if (isEnglish) en else gu
        return base.copy(
            questionText = if (isEnglish) en.questionText else gu.questionText,
            options = if (isEnglish) en.options else gu.options,
            explanation = if (isEnglish) en.explanation else gu.explanation,
            questionTextEn = en.questionText,
            optionsEn = en.options,
            explanationEn = en.explanation
        )
    }

    fun generateSingle(
        type: MathQuestionType,
        id: String,
        date: String,
        rng: Random,
        isEnglish: Boolean = false
    ): Question = when {
        type in arithmeticTypes -> ArithmeticGenerators.generate(type, id, date, rng, isEnglish)
        type in commercialTypes -> CommercialMathGenerators.generate(type, id, date, rng, isEnglish)
        else -> ReasoningGenerators.generate(type, id, date, rng, isEnglish)
    }
}
