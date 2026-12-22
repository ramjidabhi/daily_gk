package com.gujaratexam.quiz.domain.logic

import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.Subject

/**
 * Selects daily GK (20) and Current Affairs (10) questions:
 * - Always ordered NEWEST FIRST (`questionDate` descending).
 * - Prefers live verified questions (`isSample == false`) over offline samples.
 * - If fewer than 10 new Current Affairs exist for today, fills the gap using
 *   the most recent previous Current Affairs while preserving each item's original date.
 */
object CurrentAffairsSelector {

    fun selectNewestWithGapFill(
        subject: Subject,
        targetCount: Int,
        pool: List<Question>,
        fallbackSamples: List<Question>
    ): List<Question> {
        val verifiedNewestFirst = pool
            .asSequence()
            .filter { it.subject == subject && !it.isSample }
            .distinctBy { it.id }
            .sortedWith(compareByDescending<Question> { it.questionDate }.thenBy { it.id })
            .toList()

        val chosen = mutableListOf<Question>()
        val usedIds = mutableSetOf<String>()

        for (q in verifiedNewestFirst) {
            if (chosen.size >= targetCount) break
            if (usedIds.add(q.id)) chosen.add(q)
        }

        if (chosen.size < targetCount) {
            val samples = (pool + fallbackSamples)
                .asSequence()
                .filter { it.subject == subject && it.isSample }
                .distinctBy { it.id }
                .sortedWith(compareByDescending<Question> { it.questionDate }.thenBy { it.id })
                .toList()

            for (q in samples) {
                if (chosen.size >= targetCount) break
                if (usedIds.add(q.id)) chosen.add(q)
            }
        }

        return chosen
    }
}
