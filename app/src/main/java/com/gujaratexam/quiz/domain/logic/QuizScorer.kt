package com.gujaratexam.quiz.domain.logic

import com.gujaratexam.quiz.domain.model.QuizScore
import kotlin.math.roundToInt

object QuizScorer {
    fun score(
        totalQuestions: Int,
        answers: Map<Int, Boolean>,
        negativeMarkPerWrong: Double = 0.0
    ): QuizScore {
        val safeTotal = totalQuestions.coerceAtLeast(0)
        val correct = answers.values.count { it }
        val wrong = answers.values.count { !it }
        val skipped = (safeTotal - answers.size).coerceAtLeast(0)
        val percentage = if (safeTotal == 0) 0 else ((correct.toDouble() / safeTotal) * 100.0).roundToInt()
        val safePenalty = negativeMarkPerWrong.coerceAtLeast(0.0)
        val rawNet = correct.toDouble() - (wrong.toDouble() * safePenalty)
        val netScore = (rawNet * 100.0).roundToInt() / 100.0

        return QuizScore(
            total = safeTotal,
            correct = correct,
            wrong = wrong,
            skipped = skipped,
            percentage = percentage,
            negativeMarkPerWrong = safePenalty,
            netScore = netScore
        )
    }
}
