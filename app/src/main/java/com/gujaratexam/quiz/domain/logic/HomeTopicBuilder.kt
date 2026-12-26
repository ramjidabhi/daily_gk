package com.gujaratexam.quiz.domain.logic

import com.gujaratexam.quiz.domain.mathgen.MathQuestionType
import com.gujaratexam.quiz.domain.mathgen.MathReasoningEngine
import com.gujaratexam.quiz.domain.model.MathTopic
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.Subject

enum class HomeTopicId {
    ARITHMETIC,
    PERCENT_INTEREST,
    RATIO_WORK_AREA,
    REASONING,
    GENERAL_KNOWLEDGE,
    CURRENT_AFFAIRS
}

data class HomeTopicBucket(
    val id: HomeTopicId,
    val questionIds: List<String>
) {
    val count: Int get() = questionIds.size
}

/**
 * Groups the 100 daily questions into 6 clear Topic-Wise cards on Home
 * (replacing generic "Set 1, Set 2, Set 3, Set 4" labels) with zero duplicates.
 */
object HomeTopicBuilder {

    private val arithmeticKeys = MathReasoningEngine.typesForTopic(MathTopic.ARITHMETIC)
        .map { it.name.lowercase() }.toSet()
    private val percentKeys = MathReasoningEngine.typesForTopic(MathTopic.PERCENTAGE_INTEREST)
        .map { it.name.lowercase() }.toSet()
    private val reasoningKeys = MathReasoningEngine.typesForTopic(MathTopic.REASONING)
        .map { it.name.lowercase() }.toSet()

    private fun extractTypeSuffix(questionId: String): String {
        val parts = questionId.split("-")
        // Format: math-YYYY-MM-DD-slot-type_name
        return if (parts.size >= 6) parts.last().lowercase() else ""
    }

    fun buildBuckets(questions: List<Question>): List<HomeTopicBucket> {
        val unique = questions.distinctBy { it.id }

        val arithmetic = mutableListOf<String>()
        val percent = mutableListOf<String>()
        val ratioWorkArea = mutableListOf<String>()
        val reasoning = mutableListOf<String>()
        val gk = mutableListOf<String>()
        val ca = mutableListOf<String>()

        for (q in unique) {
            when (q.subject) {
                Subject.GK -> gk.add(q.id)
                Subject.CURRENT_AFFAIRS -> ca.add(q.id)
                Subject.MATH_REASONING -> {
                    val key = extractTypeSuffix(q.id)
                    when {
                        key in arithmeticKeys -> arithmetic.add(q.id)
                        key in percentKeys -> percent.add(q.id)
                        key in reasoningKeys -> reasoning.add(q.id)
                        else -> ratioWorkArea.add(q.id)
                    }
                }
            }
        }

        return listOf(
            HomeTopicBucket(HomeTopicId.ARITHMETIC, arithmetic),
            HomeTopicBucket(HomeTopicId.PERCENT_INTEREST, percent),
            HomeTopicBucket(HomeTopicId.RATIO_WORK_AREA, ratioWorkArea),
            HomeTopicBucket(HomeTopicId.REASONING, reasoning),
            HomeTopicBucket(HomeTopicId.GENERAL_KNOWLEDGE, gk),
            HomeTopicBucket(HomeTopicId.CURRENT_AFFAIRS, ca)
        ).filter { it.questionIds.isNotEmpty() }
    }
}
