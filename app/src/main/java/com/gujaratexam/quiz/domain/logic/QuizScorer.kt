package com.gujaratexam.quiz.domain.logic

import com.gujaratexam.quiz.domain.model.QuizScore
import kotlin.math.roundToInt

object QuizScorer {
    fun score(totalQuestions: Int, answers: Map<Int, Boolean>): QuizScore {
        val safeTotal = totalQuestions.coerceAtLeast(0)
        val correct = answers.values.count { it }
        val wrong = answers.values.count { !it }
        val skipped = (safeTotal - answers.size).coerceAtLeast(0)
        val percentage = if (safeTotal == 0) 0 else ((correct.toDouble() / safeTotal) * 100.0).roundToInt()

        return QuizScore(
            total = safeTotal,
            correct = correct,
            wrong = wrong,
            skipped = skipped,
            percentage = percentage
        )
    }
}
